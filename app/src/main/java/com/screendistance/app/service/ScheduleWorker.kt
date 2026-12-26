package com.screendistance.app.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.screendistance.app.ScreenDistanceApp
import com.screendistance.app.domain.ScheduleEvaluator
import kotlinx.coroutines.flow.first
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Periodic worker evaluating the user's Monitoring Schedule to automatically
 * activate or pause screen distance detection during configured days and times.
 */
class ScheduleWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? ScreenDistanceApp ?: return Result.success()
        val settings = app.preferences.settingsFlow.first()
        if (!settings.scheduleEnabled) return Result.success()

        val hasCamera = ContextCompat.checkSelfPermission(
            applicationContext,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasCamera) return Result.success()

        val shouldBeActive = ScheduleEvaluator.isWithinMonitoringSchedule(
            scheduleEnabled = true,
            daysOfWeek = settings.scheduleDays,
            startMinutes = settings.scheduleStartMinutes,
            endMinutes = settings.scheduleEndMinutes,
            dateTime = LocalDateTime.now()
        )

        val isRunning = MonitoringStateHolder.state.value.isServiceRunning
        if (shouldBeActive && !isRunning) {
            try {
                app.preferences.setMonitoringEnabled(true)
                DistanceMonitorService.start(applicationContext)
            } catch (_: Exception) {
                // Android 14+ restricts camera FGS start from background; will activate on next app open
            }
        } else if (!shouldBeActive && isRunning) {
            DistanceMonitorService.stop(applicationContext)
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "screen_distance_schedule_check"

        fun enqueuePeriodicCheck(context: Context) {
            val request = PeriodicWorkRequestBuilder<ScheduleWorker>(
                15,
                TimeUnit.MINUTES
            ).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
