package com.screendistance.app

import com.screendistance.app.domain.AlertPolicy
import com.screendistance.app.domain.AlertStateMachine
import com.screendistance.app.domain.AlertTransition
import com.screendistance.app.domain.CameraIntrinsics
import com.screendistance.app.domain.DailyRecordSummary
import com.screendistance.app.domain.DistanceEstimator
import com.screendistance.app.domain.ScheduleEvaluator
import com.screendistance.app.domain.StatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class ScreenDistanceDomainTest {

    @Test
    fun distanceEstimator_pinholeModelComputesAccurateDistance() {
        val estimator = DistanceEstimator()
        // Portrait 480x640, focal 3.6mm, sensor short edge 3.6mm -> focalPx = 480px
        // With IPD = 6.3cm and eye distance = 100.8px -> expected distance = (480 * 6.3) / 100.8 = 30.0cm
        val intrinsics = CameraIntrinsics(
            focalLengthMm = 3.6f,
            sensorWidthMm = 4.8f,
            sensorHeightMm = 3.6f
        )

        val estimated = estimator.estimateRawDistanceCm(
            imageWidthPx = 480,
            imageHeightPx = 640,
            intrinsics = intrinsics,
            leftEyeX = 190f,
            leftEyeY = 300f,
            rightEyeX = 290.8f,
            rightEyeY = 300f,
            faceBoxWidthPx = null,
            calibrationFactor = 1.0f
        )

        assertNotNull(estimated)
        assertEquals(30.0f, estimated!!, 0.2f)
    }

    @Test
    fun distanceEstimator_calibrationFactorScalesCorrectly() {
        val factor = DistanceEstimator.computeCalibrationFactor(
            knownDistanceCm = 30f,
            measuredUnscaledCm = 24f
        )
        assertEquals(1.25f, factor, 0.001f)
    }

    @Test
    fun distanceEstimator_medianAndEmaRejectSingleOutlier() {
        val estimator = DistanceEstimator(emaAlpha = 0.4f, medianWindowSize = 3)
        val first = estimator.smooth(35f)
        val second = estimator.smooth(120f) // spike outlier
        val third = estimator.smooth(36f)

        assertEquals(35f, first, 0.1f)
        // Median of [35, 120, 36] is 36, so spike is completely rejected
        assertTrue("Expected smoothed reading near 35-45cm, got $third", third < 60f)
        assertTrue(second >= 35f)
    }

    @Test
    fun alertStateMachine_enforcesSustainDebounceCooldownAndAutoDismiss() {
        val machine = AlertStateMachine()
        val policy = AlertPolicy(
            alertDistanceCm = 30,
            alertCooldownSec = 20,
            popupDurationSec = 3,
            sustainDurationMs = 1_800L,
            safeHysteresisCm = 3
        )

        // Initial close reading starts debounce timer, does not trigger yet
        assertEquals(AlertTransition.NONE, machine.onDistanceReading(24, 1_000L, policy))
        assertEquals(AlertTransition.NONE, machine.onDistanceReading(23, 2_000L, policy))

        // Sustained past 1800ms -> triggers alert!
        assertEquals(AlertTransition.TRIGGER_ALERT, machine.onDistanceReading(22, 2_900L, policy))
        assertTrue(machine.isAlertVisible)

        // Moving back past threshold + hysteresis (>= 33cm) auto-dismisses immediately
        assertEquals(AlertTransition.DISMISS_ALERT, machine.onDistanceReading(35, 3_500L, policy))
        assertFalse(machine.isAlertVisible)

        // Too close again within 20s cooldown -> suppressed
        assertEquals(AlertTransition.NONE, machine.onDistanceReading(20, 10_000L, policy))
        assertEquals(AlertTransition.NONE, machine.onDistanceReading(20, 15_000L, policy))

        // After cooldown expires (> 23_500ms) + sustain -> triggers again
        assertEquals(AlertTransition.NONE, machine.onDistanceReading(20, 24_000L, policy))
        assertEquals(AlertTransition.TRIGGER_ALERT, machine.onDistanceReading(20, 26_000L, policy))

        // Popup duration (3s) expires even if still close -> auto-dismisses
        assertEquals(AlertTransition.DISMISS_ALERT, machine.onDistanceReading(20, 29_100L, policy))
        assertFalse(machine.isAlertVisible)
    }

    @Test
    fun scheduleEvaluator_handlesDaytimeAndOvernightWindows() {
        val mondayNoon = LocalDateTime.of(2026, 12, 21, 12, 0) // Monday
        val sundayNoon = LocalDateTime.of(2026, 12, 27, 12, 0) // Sunday

        assertTrue(
            ScheduleEvaluator.isWithinMonitoringSchedule(
                scheduleEnabled = true,
                daysOfWeek = setOf(1, 2, 3, 4, 5),
                startMinutes = 9 * 60,
                endMinutes = 22 * 60,
                dateTime = mondayNoon
            )
        )
        assertFalse(
            ScheduleEvaluator.isWithinMonitoringSchedule(
                scheduleEnabled = true,
                daysOfWeek = setOf(1, 2, 3, 4, 5),
                startMinutes = 9 * 60,
                endMinutes = 22 * 60,
                dateTime = sundayNoon
            )
        )

        val lateNight = LocalDateTime.of(2026, 12, 21, 23, 30)
        val earlyMorning = LocalDateTime.of(2026, 12, 22, 6, 15)
        val afternoon = LocalDateTime.of(2026, 12, 22, 15, 0)

        assertTrue(ScheduleEvaluator.isInNightModeWindow(true, 23 * 60, 7 * 60, lateNight))
        assertTrue(ScheduleEvaluator.isInNightModeWindow(true, 23 * 60, 7 * 60, earlyMorning))
        assertFalse(ScheduleEvaluator.isInNightModeWindow(true, 23 * 60, 7 * 60, afternoon))
    }

    @Test
    fun statsCalculator_builds30DayHeatmapAndWeekComparison() {
        val today = LocalDate.of(2026, 12, 26)
        val records = listOf(
            DailyRecordSummary(today.format(StatsCalculator.DATE_FORMATTER), alertCount = 5, avgDistanceCm = 29, monitoringSeconds = 180),
            DailyRecordSummary(today.minusDays(8).format(StatsCalculator.DATE_FORMATTER), alertCount = 10, avgDistanceCm = 31, monitoringSeconds = 600)
        )

        val overview = StatsCalculator.buildOverview(records, targetDistanceCm = 30, today = today)

        assertEquals(30, overview.heatmapDays.size)
        assertEquals(5, overview.weekComparison.thisWeekAlerts)
        assertEquals(10, overview.weekComparison.lastWeekAlerts)
        assertEquals(true, overview.weekComparison.isImproved)
        assertTrue(overview.eyeHealthScore in 0..100)
    }
}
