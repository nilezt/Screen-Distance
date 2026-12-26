package com.screendistance.app.service

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.screendistance.app.MainActivity
import com.screendistance.app.R

/**
 * Displays the dark rounded "Too close!" floating popup over any app using
 * Android's [WindowManager] system alert overlay (`SYSTEM_ALERT_WINDOW`),
 * closely matching the reference Screen Distance alert UI.
 */
class AlertOverlayController(
    private val context: Context,
    private val onDismissedByUser: () -> Unit
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())
    private var overlayView: View? = null
    private var distanceBadgeView: TextView? = null
    private var autoDismissRunnable: Runnable? = null

    fun canDrawOverlays(): Boolean = Settings.canDrawOverlays(context)

    fun showAlert(
        distanceCm: Int,
        thresholdCm: Int,
        popupDurationSec: Int,
        vibrate: Boolean,
        playSound: Boolean
    ) {
        if (vibrate) triggerVibration()
        if (playSound) triggerChime()

        if (!canDrawOverlays()) {
            // In-app fallback dialog observes MonitoringStateHolder.activeAlert
            return
        }

        mainHandler.post {
            if (overlayView != null) {
                distanceBadgeView?.text = "${distanceCm}cm • Target ${thresholdCm}cm+"
                scheduleAutoDismiss(popupDurationSec)
                return@post
            }

            val root = buildOverlayView(distanceCm, thresholdCm)
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
            }

            try {
                windowManager.addView(root, params)
                overlayView = root
                scheduleAutoDismiss(popupDurationSec)
            } catch (_: Exception) {
                overlayView = null
            }
        }
    }

    fun updateLiveDistance(distanceCm: Int, thresholdCm: Int) {
        mainHandler.post {
            distanceBadgeView?.text = "${distanceCm}cm • Target ${thresholdCm}cm+"
        }
    }

    fun dismiss() {
        mainHandler.post {
            autoDismissRunnable?.let { mainHandler.removeCallbacks(it) }
            autoDismissRunnable = null
            overlayView?.let { view ->
                try {
                    windowManager.removeView(view)
                } catch (_: Exception) {
                    // Already removed
                }
            }
            overlayView = null
            distanceBadgeView = null
        }
    }

    private fun scheduleAutoDismiss(popupDurationSec: Int) {
        autoDismissRunnable?.let { mainHandler.removeCallbacks(it) }
        autoDismissRunnable = null
        if (popupDurationSec > 0) {
            val runnable = Runnable {
                dismiss()
                onDismissedByUser()
            }
            autoDismissRunnable = runnable
            mainHandler.postDelayed(runnable, popupDurationSec * 1_000L)
        }
    }

    private fun buildOverlayView(distanceCm: Int, thresholdCm: Int): View {
        val density = context.resources.displayMetrics.density
        fun dp(value: Int): Int = (value * density).toInt()

        val outerContainer = FrameLayout(context).apply {
            setPadding(dp(20), dp(12), dp(20), dp(12))
            clipChildren = false
            clipToPadding = false
        }

        // Dark charcoal-navy card matching reference screenshot
        val cardBackground = GradientDrawable().apply {
            setColor(Color.parseColor("#252536"))
            cornerRadius = dp(26).toFloat()
        }

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            background = cardBackground
            elevation = dp(12).toFloat()
            setPadding(dp(24), dp(68), dp(24), dp(20))
        }

        val cardParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(52)
        }

        val titleView = TextView(context).apply {
            text = context.getString(R.string.alert_too_close_title)
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 23f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
        }

        val subtitleView = TextView(context).apply {
            text = context.getString(R.string.alert_too_close_subtitle)
            setTextColor(Color.parseColor("#B6B6C9"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(10))
        }

        val badgeBg = GradientDrawable().apply {
            setColor(Color.parseColor("#35354B"))
            cornerRadius = dp(16).toFloat()
        }
        val badgeView = TextView(context).apply {
            text = "${distanceCm}cm • Target ${thresholdCm}cm+"
            setTextColor(Color.parseColor("#B7B2FF"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            background = badgeBg
            setPadding(dp(14), dp(5), dp(14), dp(5))
        }
        distanceBadgeView = badgeView

        val actionsRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(22), 0, dp(4))
        }

        val settingsBtn = TextView(context).apply {
            text = context.getString(R.string.alert_action_settings)
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setOnClickListener {
                dismiss()
                onDismissedByUser()
                val intent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra(MainActivity.EXTRA_OPEN_TAB, MainActivity.TAB_SETTINGS)
                }
                context.startActivity(intent)
            }
        }

        val okBtn = TextView(context).apply {
            text = context.getString(R.string.alert_action_ok)
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(12), dp(16), dp(12))
            setOnClickListener {
                dismiss()
                onDismissedByUser()
            }
        }

        actionsRow.addView(
            settingsBtn,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )
        actionsRow.addView(
            okBtn,
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        )

        card.addView(titleView)
        card.addView(subtitleView)
        card.addView(
            badgeView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(2)
            }
        )
        card.addView(
            actionsRow,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        )

        // Protruding angry purple cloud mascot perched on top of the dark card
        val mascotView = ImageView(context).apply {
            setImageResource(R.drawable.ic_mascot_alert)
            elevation = dp(16).toFloat()
        }
        val mascotParams = FrameLayout.LayoutParams(dp(112), dp(112)).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        }

        outerContainer.addView(card, cardParams)
        outerContainer.addView(mascotView, mascotParams)

        return outerContainer
    }

    private fun triggerVibration() {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                manager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (vibrator.hasVibrator()) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 90, 70, 90), -1)
                )
            }
        } catch (_: Exception) {
            // Ignore vibration failures on devices without haptics
        }
    }

    private fun triggerChime() {
        try {
            val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 220)
            mainHandler.postDelayed({ tone.release() }, 400L)
        } catch (_: Exception) {
            // Ignore audio focus errors
        }
    }
}
