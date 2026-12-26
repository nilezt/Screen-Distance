package com.screendistance.app.domain

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

data class DailyRecordSummary(
    val dateKey: String,
    val alertCount: Int,
    val avgDistanceCm: Int,
    val monitoringSeconds: Long
)

data class HeatmapDay(
    val date: LocalDate,
    val dateKey: String,
    val dayOfWeekShort: String,
    val dayOfMonth: Int,
    val alertCount: Int,
    val avgDistanceCm: Int,
    val monitoringMinutes: Int,
    /** Intensity level 0 (none) to 4 (many warnings). */
    val intensityLevel: Int
)

data class WeekComparison(
    val thisWeekAlerts: Int,
    val lastWeekAlerts: Int,
    val summaryText: String,
    val isImproved: Boolean?
)

data class StatsOverview(
    val totalMonitoringHours: Float,
    val totalMonitoringMinutes: Long,
    val eyeHealthScore: Int,
    val weekComparison: WeekComparison,
    val heatmapDays: List<HeatmapDay>,
    val totalAlerts30Days: Int,
    val overallAvgDistanceCm: Int
)

object StatsCalculator {
    val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun todayKey(today: LocalDate = LocalDate.now()): String = today.format(DATE_FORMATTER)

    fun buildOverview(
        records: List<DailyRecordSummary>,
        targetDistanceCm: Int = 30,
        today: LocalDate = LocalDate.now()
    ): StatsOverview {
        val byDate = records.associateBy { it.dateKey }
        val startDate = today.minusDays(29)

        val heatmap = (0L..29L).map { offset ->
            val date = startDate.plusDays(offset)
            val key = date.format(DATE_FORMATTER)
            val rec = byDate[key]
            val alerts = rec?.alertCount ?: 0
            HeatmapDay(
                date = date,
                dateKey = key,
                dayOfWeekShort = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                dayOfMonth = date.dayOfMonth,
                alertCount = alerts,
                avgDistanceCm = rec?.avgDistanceCm ?: 0,
                monitoringMinutes = ((rec?.monitoringSeconds ?: 0L) / 60L).toInt(),
                intensityLevel = alertIntensity(alerts)
            )
        }

        val totalSeconds = records.sumOf { it.monitoringSeconds }
        val totalMinutes = totalSeconds / 60L
        val totalHours = totalSeconds / 3600f
        val totalAlerts = heatmap.sumOf { it.alertCount }

        val validDistances = records.filter { it.avgDistanceCm > 0 }
        val avgDistance = if (validDistances.isEmpty()) {
            0
        } else {
            validDistances.map { it.avgDistanceCm }.average().roundToInt()
        }

        val thisWeekAlerts = heatmap.takeLast(7).sumOf { it.alertCount }
        val lastWeekAlerts = heatmap.dropLast(7).takeLast(7).sumOf { it.alertCount }

        val comparison = computeWeekComparison(thisWeekAlerts, lastWeekAlerts)
        val score = computeEyeHealthScore(
            avgDistanceCm = avgDistance,
            targetDistanceCm = targetDistanceCm,
            totalAlerts = totalAlerts,
            totalMonitoringMinutes = totalMinutes
        )

        return StatsOverview(
            totalMonitoringHours = totalHours,
            totalMonitoringMinutes = totalMinutes,
            eyeHealthScore = score,
            weekComparison = comparison,
            heatmapDays = heatmap,
            totalAlerts30Days = totalAlerts,
            overallAvgDistanceCm = avgDistance
        )
    }

    fun alertIntensity(alertCount: Int): Int = when {
        alertCount <= 0 -> 0
        alertCount <= 2 -> 1
        alertCount <= 5 -> 2
        alertCount <= 10 -> 3
        else -> 4
    }

    fun computeWeekComparison(thisWeekAlerts: Int, lastWeekAlerts: Int): WeekComparison {
        if (thisWeekAlerts == 0 && lastWeekAlerts == 0) {
            return WeekComparison(
                thisWeekAlerts = 0,
                lastWeekAlerts = 0,
                summaryText = "Similar to last week",
                isImproved = null
            )
        }
        if (lastWeekAlerts == 0) {
            return WeekComparison(
                thisWeekAlerts = thisWeekAlerts,
                lastWeekAlerts = 0,
                summaryText = "$thisWeekAlerts warnings recorded this week",
                isImproved = false
            )
        }

        val delta = thisWeekAlerts - lastWeekAlerts
        val pct = ((delta.toFloat() / lastWeekAlerts.toFloat()) * 100f).roundToInt()
        return when {
            pct <= -10 -> WeekComparison(
                thisWeekAlerts = thisWeekAlerts,
                lastWeekAlerts = lastWeekAlerts,
                summaryText = "${-pct}% fewer warnings than last week",
                isImproved = true
            )
            pct >= 10 -> WeekComparison(
                thisWeekAlerts = thisWeekAlerts,
                lastWeekAlerts = lastWeekAlerts,
                summaryText = "$pct% more warnings than last week",
                isImproved = false
            )
            else -> WeekComparison(
                thisWeekAlerts = thisWeekAlerts,
                lastWeekAlerts = lastWeekAlerts,
                summaryText = "Similar to last week",
                isImproved = null
            )
        }
    }

    /**
     * Computes a 0–100 Eye Health Score combining average viewing distance vs. target
     * and frequency of too-close warnings.
     */
    fun computeEyeHealthScore(
        avgDistanceCm: Int,
        targetDistanceCm: Int,
        totalAlerts: Int,
        totalMonitoringMinutes: Long
    ): Int {
        if (avgDistanceCm <= 0 && totalAlerts == 0 && totalMonitoringMinutes == 0L) {
            return 100
        }

        // Distance component (up to 65 points)
        val distanceRatio = if (avgDistanceCm > 0) {
            avgDistanceCm.toFloat() / targetDistanceCm.coerceAtLeast(20).toFloat()
        } else {
            1.0f
        }
        val distanceScore = (distanceRatio.coerceIn(0.4f, 1.15f) / 1.15f * 65f)

        // Warning frequency component (up to 35 points)
        val hours = (totalMonitoringMinutes.coerceAtLeast(10L) / 60f)
        val alertsPerHour = totalAlerts / hours
        val alertPenalty = (alertsPerHour * 4.5f).coerceAtMost(35f)
        val alertScore = 35f - alertPenalty

        return (distanceScore + alertScore).roundToInt().coerceIn(0, 100)
    }
}
