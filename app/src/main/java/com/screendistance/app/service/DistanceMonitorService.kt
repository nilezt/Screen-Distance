package com.screendistance.app.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.util.Size
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import com.screendistance.app.MainActivity
import com.screendistance.app.R
import com.screendistance.app.ScreenDistanceApp
import com.screendistance.app.data.prefs.UserSettings
import com.screendistance.app.domain.AlertPolicy
import com.screendistance.app.domain.AlertStateMachine
import com.screendistance.app.domain.AlertTransition
import com.screendistance.app.domain.CameraIntrinsics
import com.screendistance.app.domain.DistanceEstimator
import com.screendistance.app.domain.ScheduleEvaluator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt

/**
 * Foreground camera service that continuously measures eye-to-screen distance on-device
 * using CameraX + ML Kit Face Detection, records daily stats in Room, and displays the
 * system-wide "Too close!" popup whenever the user stays closer than the configured threshold.
 */
class DistanceMonitorService : LifecycleService() {

    private lateinit var app: ScreenDistanceApp
    private lateinit var overlayController: AlertOverlayController
    private lateinit var faceDetector: FaceDetector
    private lateinit var cameraExecutor: ExecutorService

    private val distanceEstimator = DistanceEstimator()
    private val alertStateMachine = AlertStateMachine()
    private var cameraProvider: ProcessCameraProvider? = null
    private var cameraIntrinsics: CameraIntrinsics = CameraIntrinsics.DEFAULT_FRONT

    @Volatile
    private var currentSettings: UserSettings = UserSettings()

    @Volatile
    private var isScreenInteractive: Boolean = true

    private val isProcessingFrame = AtomicBoolean(false)
    private var lastFrameAnalyzedMs: Long = 0L
    private var lastStatsSamplePersistedMs: Long = 0L
    private var monitoringTickerJob: Job? = null

    private val screenStateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    isScreenInteractive = false
                    unbindCamera()
                    overlayController.dismiss()
                    MonitoringStateHolder.update {
                        it.copy(
                            isPausedByScreenOff = true,
                            isFaceDetected = false,
                            activeAlert = null
                        )
                    }
                    updateNotification("Paused while screen is off")
                }
                Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                    isScreenInteractive = true
                    MonitoringStateHolder.update { it.copy(isPausedByScreenOff = false) }
                    bindFrontCameraIfEligible()
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        app = application as ScreenDistanceApp
        cameraExecutor = Executors.newSingleThreadExecutor()
        cameraIntrinsics = readFrontCameraIntrinsics()

        val detectorOptions = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setMinFaceSize(0.15f)
            .build()
        faceDetector = FaceDetection.getClient(detectorOptions)

        overlayController = AlertOverlayController(this) {
            alertStateMachine.onManualDismiss(System.currentTimeMillis())
            MonitoringStateHolder.update { it.copy(activeAlert = null) }
        }

        createNotificationChannel()
        registerScreenReceiver()

        lifecycleScope.launch {
            app.preferences.settingsFlow.collectLatest { settings ->
                currentSettings = settings
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_STOP -> {
                stopMonitoringAndSelf()
                return START_NOT_STICKY
            }
            ACTION_DISMISS_ALERT -> {
                overlayController.dismiss()
                alertStateMachine.onManualDismiss(System.currentTimeMillis())
                MonitoringStateHolder.update { it.copy(activeAlert = null) }
                return START_STICKY
            }
            ACTION_PREVIEW_ALERT -> {
                triggerPreviewAlert()
                return START_STICKY
            }
        }

        if (!hasCameraPermission()) {
            MonitoringStateHolder.update {
                it.copy(
                    isServiceRunning = false,
                    errorMessage = "Camera permission is required to measure screen distance."
                )
            }
            stopSelf()
            return START_NOT_STICKY
        }

        startAsForeground()
        MonitoringStateHolder.update {
            it.copy(
                isServiceRunning = true,
                isPausedByScreenOff = false,
                errorMessage = null
            )
        }

        bindFrontCameraIfEligible()
        startMonitoringTicker()

        return START_STICKY
    }

    private fun startAsForeground() {
        val notification = buildNotification("Monitoring your viewing distance…")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startMonitoringTicker() {
        monitoringTickerJob?.cancel()
        monitoringTickerJob = lifecycleScope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(MONITORING_TICK_SECONDS * 1_000L)
                val settings = currentSettings
                val inNightMode = ScheduleEvaluator.isInNightModeWindow(
                    nightModeEnabled = settings.nightModeEnabled,
                    nightStartMinutes = settings.nightStartMinutes,
                    nightEndMinutes = settings.nightEndMinutes,
                    dateTime = LocalDateTime.now()
                )
                MonitoringStateHolder.update { it.copy(isPausedByNightMode = inNightMode) }

                if (isScreenInteractive && !inNightMode) {
                    app.repository.addMonitoringSeconds(MONITORING_TICK_SECONDS)
                }
            }
        }
    }

    private fun bindFrontCameraIfEligible() {
        if (!hasCameraPermission() || !isScreenInteractive) return

        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider

                val selector = when {
                    provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    else -> {
                        MonitoringStateHolder.update {
                            it.copy(errorMessage = "No front-facing camera found on this device.")
                        }
                        return@addListener
                    }
                }

                val resolutionSelector = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(480, 640),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    )
                    .build()

                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(resolutionSelector)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(cameraExecutor) { imageProxy ->
                    analyzeFrame(imageProxy)
                }

                provider.unbindAll()
                provider.bindToLifecycle(this, selector, analysis)
            } catch (e: Exception) {
                MonitoringStateHolder.update {
                    it.copy(errorMessage = "Unable to access front camera: ${e.localizedMessage}")
                }
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun unbindCamera() {
        try {
            cameraProvider?.unbindAll()
        } catch (_: Exception) {
            // Safe cleanup
        }
    }

    @OptIn(ExperimentalGetImage::class)
    private fun analyzeFrame(imageProxy: ImageProxy) {
        val now = System.currentTimeMillis()
        if (!isScreenInteractive ||
            (now - lastFrameAnalyzedMs) < ANALYSIS_INTERVAL_MS ||
            !isProcessingFrame.compareAndSet(false, true)
        ) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            isProcessingFrame.set(false)
            imageProxy.close()
            return
        }

        lastFrameAnalyzedMs = now
        val rotation = imageProxy.imageInfo.rotationDegrees
        val uprightWidth = if (rotation == 90 || rotation == 270) imageProxy.height else imageProxy.width
        val uprightHeight = if (rotation == 90 || rotation == 270) imageProxy.width else imageProxy.height

        val inputImage = InputImage.fromMediaImage(mediaImage, rotation)

        faceDetector.process(inputImage)
            .addOnSuccessListener { faces ->
                handleDetectedFaces(faces, uprightWidth, uprightHeight, now)
            }
            .addOnFailureListener {
                // Keep monitoring gracefully on transient frame errors
            }
            .addOnCompleteListener {
                isProcessingFrame.set(false)
                imageProxy.close()
            }
    }

    private fun handleDetectedFaces(
        faces: List<com.google.mlkit.vision.face.Face>,
        uprightWidth: Int,
        uprightHeight: Int,
        nowMs: Long
    ) {
        val settings = currentSettings
        val inNightMode = ScheduleEvaluator.isInNightModeWindow(
            nightModeEnabled = settings.nightModeEnabled,
            nightStartMinutes = settings.nightStartMinutes,
            nightEndMinutes = settings.nightEndMinutes,
            dateTime = LocalDateTime.now()
        )

        val policy = AlertPolicy(
            alertDistanceCm = settings.alertDistanceCm,
            alertCooldownSec = settings.alertCooldownSec,
            popupDurationSec = settings.popupDurationSec
        )

        if (faces.isEmpty()) {
            val transition = alertStateMachine.onNoFaceDetected(nowMs, policy)
            if (transition == AlertTransition.DISMISS_ALERT) {
                overlayController.dismiss()
                MonitoringStateHolder.update { it.copy(activeAlert = null) }
            }
            MonitoringStateHolder.update {
                it.copy(
                    isFaceDetected = false,
                    isTooClose = false,
                    isPausedByNightMode = inNightMode
                )
            }
            return
        }

        // Select the largest / closest face in the frame
        val primaryFace = faces.maxByOrNull { it.boundingBox.width() * it.boundingBox.height() }
            ?: return

        val leftEye = primaryFace.getLandmark(FaceLandmark.LEFT_EYE)?.position
        val rightEye = primaryFace.getLandmark(FaceLandmark.RIGHT_EYE)?.position

        val unscaledRaw = distanceEstimator.estimateRawDistanceCm(
            imageWidthPx = uprightWidth,
            imageHeightPx = uprightHeight,
            intrinsics = cameraIntrinsics,
            leftEyeX = leftEye?.x,
            leftEyeY = leftEye?.y,
            rightEyeX = rightEye?.x,
            rightEyeY = rightEye?.y,
            faceBoxWidthPx = primaryFace.boundingBox.width().toFloat(),
            calibrationFactor = 1.0f
        ) ?: return

        val calibratedRaw = (unscaledRaw * settings.calibrationFactor)
            .coerceIn(DistanceEstimator.MIN_DISTANCE_CM, DistanceEstimator.MAX_DISTANCE_CM)
        val smoothed = distanceEstimator.smooth(calibratedRaw).roundToInt()
        val tooClose = smoothed < settings.alertDistanceCm

        MonitoringStateHolder.update {
            it.copy(
                isFaceDetected = true,
                currentDistanceCm = smoothed,
                unscaledDistanceCm = unscaledRaw,
                isTooClose = tooClose,
                isPausedByNightMode = inNightMode
            )
        }

        updateNotification(
            if (inNightMode) {
                "Night Mode quiet hours • ${smoothed}cm"
            } else {
                "Distance: ${smoothed}cm (Alert < ${settings.alertDistanceCm}cm)"
            }
        )

        // Persist distance samples periodically to compute accurate daily average
        if ((nowMs - lastStatsSamplePersistedMs) >= STATS_SAMPLE_INTERVAL_MS) {
            lastStatsSamplePersistedMs = nowMs
            lifecycleScope.launch(Dispatchers.IO) {
                app.repository.recordDistanceSample(smoothed)
            }
        }

        if (inNightMode) {
            if (alertStateMachine.isAlertVisible) {
                overlayController.dismiss()
                alertStateMachine.onManualDismiss(nowMs)
                MonitoringStateHolder.update { it.copy(activeAlert = null) }
            }
            return
        }

        val transition = alertStateMachine.onDistanceReading(smoothed, nowMs, policy)
        when (transition) {
            AlertTransition.TRIGGER_ALERT -> {
                MonitoringStateHolder.update {
                    it.copy(
                        activeAlert = ActiveAlertState(
                            distanceCm = smoothed,
                            thresholdCm = settings.alertDistanceCm,
                            triggeredAtMs = nowMs
                        )
                    )
                }
                overlayController.showAlert(
                    distanceCm = smoothed,
                    thresholdCm = settings.alertDistanceCm,
                    popupDurationSec = settings.popupDurationSec,
                    vibrate = settings.vibrationAlertEnabled,
                    playSound = settings.soundAlertEnabled
                )
                lifecycleScope.launch(Dispatchers.IO) {
                    app.repository.recordAlertTriggered(smoothed, settings.alertDistanceCm)
                }
            }
            AlertTransition.DISMISS_ALERT -> {
                overlayController.dismiss()
                MonitoringStateHolder.update { it.copy(activeAlert = null) }
            }
            AlertTransition.NONE -> {
                if (alertStateMachine.isAlertVisible) {
                    overlayController.updateLiveDistance(smoothed, settings.alertDistanceCm)
                }
            }
        }
    }

    private fun triggerPreviewAlert() {
        val settings = currentSettings
        val previewDistance = (settings.alertDistanceCm - 8).coerceAtLeast(15)
        MonitoringStateHolder.update {
            it.copy(
                activeAlert = ActiveAlertState(
                    distanceCm = previewDistance,
                    thresholdCm = settings.alertDistanceCm,
                    triggeredAtMs = System.currentTimeMillis(),
                    isPreview = true
                )
            )
        }
        overlayController.showAlert(
            distanceCm = previewDistance,
            thresholdCm = settings.alertDistanceCm,
            popupDurationSec = settings.popupDurationSec.coerceAtLeast(4),
            vibrate = settings.vibrationAlertEnabled,
            playSound = settings.soundAlertEnabled
        )
    }

    private fun stopMonitoringAndSelf() {
        monitoringTickerJob?.cancel()
        unbindCamera()
        overlayController.dismiss()
        distanceEstimator.reset()
        alertStateMachine.reset()
        MonitoringStateHolder.reset()
        lifecycleScope.launch {
            app.preferences.setMonitoringEnabled(false)
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun readFrontCameraIntrinsics(): CameraIntrinsics {
        return try {
            val manager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val frontId = manager.cameraIdList.firstOrNull { id ->
                val chars = manager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_FRONT
            } ?: return CameraIntrinsics.DEFAULT_FRONT

            val chars = manager.getCameraCharacteristics(frontId)
            val focalLengths = chars.get(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
            val sensorSize = chars.get(CameraCharacteristics.SENSOR_INFO_PHYSICAL_SIZE)

            if (focalLengths != null && focalLengths.isNotEmpty() && sensorSize != null) {
                CameraIntrinsics(
                    focalLengthMm = focalLengths[0],
                    sensorWidthMm = sensorSize.width,
                    sensorHeightMm = sensorSize.height
                )
            } else {
                CameraIntrinsics.DEFAULT_FRONT
            }
        } catch (_: Exception) {
            CameraIntrinsics.DEFAULT_FRONT
        }
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun registerScreenReceiver() {
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(
            this,
            screenStateReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_desc)
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(contentText: String): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, DistanceMonitorService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_eye_notification)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(contentText)
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setSilent(true)
            .addAction(0, "Pause", stopIntent)
            .build()
    }

    private fun updateNotification(contentText: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification(contentText))
    }

    override fun onDestroy() {
        monitoringTickerJob?.cancel()
        try {
            unregisterReceiver(screenStateReceiver)
        } catch (_: Exception) {
            // Safe ignore
        }
        unbindCamera()
        overlayController.dismiss()
        faceDetector.close()
        cameraExecutor.shutdown()
        MonitoringStateHolder.update {
            it.copy(
                isServiceRunning = false,
                isFaceDetected = false,
                activeAlert = null
            )
        }
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "screen_distance_monitoring"
        private const val NOTIFICATION_ID = 1042
        private const val ANALYSIS_INTERVAL_MS = 900L
        private const val STATS_SAMPLE_INTERVAL_MS = 5_000L
        private const val MONITORING_TICK_SECONDS = 10L

        const val ACTION_START = "com.screendistance.app.ACTION_START"
        const val ACTION_STOP = "com.screendistance.app.ACTION_STOP"
        const val ACTION_DISMISS_ALERT = "com.screendistance.app.ACTION_DISMISS_ALERT"
        const val ACTION_PREVIEW_ALERT = "com.screendistance.app.ACTION_PREVIEW_ALERT"

        fun start(context: Context) {
            val intent = Intent(context, DistanceMonitorService::class.java).apply {
                action = ACTION_START
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, DistanceMonitorService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }

        fun dismissAlert(context: Context) {
            val intent = Intent(context, DistanceMonitorService::class.java).apply {
                action = ACTION_DISMISS_ALERT
            }
            context.startService(intent)
        }

        fun previewAlert(context: Context) {
            val intent = Intent(context, DistanceMonitorService::class.java).apply {
                action = ACTION_PREVIEW_ALERT
            }
            context.startService(intent)
        }
    }
}
