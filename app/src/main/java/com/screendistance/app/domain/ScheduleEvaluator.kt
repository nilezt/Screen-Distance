package com.screendistance.app.domain

import java.time.LocalDateTime

/**
 * Evaluates whether monitoring should be active based on Monitoring Schedule
 * and Night Mode quiet hours.
 */
object ScheduleEvaluator {

    /**
     * Checks whether [dateTime] falls inside the configured Monitoring Schedule.
     * Days use ISO-8601 values (1 = Monday ... 7 = Sunday).
     */
    fun isWithinMonitoringSchedule(
        scheduleEnabled: Boolean,
        daysOfWeek: Set<Int>,
        startMinutes: Int,
        endMinutes: Int,
        dateTime: LocalDateTime
    ): Boolean {
        if (!scheduleEnabled) return true
        if (daysOfWeek.isEmpty()) return false

        val dayValue = dateTime.dayOfWeek.value
        val currentMinutes = dateTime.hour * 60 + dateTime.minute

        return if (startMinutes <= endMinutes) {
            dayValue in daysOfWeek && currentMinutes in startMinutes until endMinutes
        } else {
            // Overnight range (e.g., 21:00 to 07:00)
            val prevDayValue = if (dayValue == 1) 7 else dayValue - 1
            (dayValue in daysOfWeek && currentMinutes >= startMinutes) ||
                (prevDayValue in daysOfWeek && currentMinutes < endMinutes)
        }
    }

    /**
     * Checks whether [dateTime] falls inside Night Mode quiet hours.
     */
    fun isInNightModeWindow(
        nightModeEnabled: Boolean,
        nightStartMinutes: Int,
        nightEndMinutes: Int,
        dateTime: LocalDateTime
    ): Boolean {
        if (!nightModeEnabled) return false
        val currentMinutes = dateTime.hour * 60 + dateTime.minute
        return if (nightStartMinutes <= nightEndMinutes) {
            currentMinutes in nightStartMinutes until nightEndMinutes
        } else {
            currentMinutes >= nightStartMinutes || currentMinutes < nightEndMinutes
        }
    }

    fun formatMinutes(minutesOfDay: Int): String {
        val clamped = ((minutesOfDay % 1440) + 1440) % 1440
        val h = clamped / 60
        val m = clamped % 60
        return String.format("%02d:%02d", h, m)
    }

    fun formatScheduleSummary(
        enabled: Boolean,
        daysOfWeek: Set<Int>,
        startMinutes: Int,
        endMinutes: Int
    ): String {
        if (!enabled || daysOfWeek.isEmpty()) return "Not set"
        val dayPart = when {
            daysOfWeek.size == 7 -> "Every day"
            daysOfWeek == setOf(1, 2, 3, 4, 5) -> "Mon–Fri"
            daysOfWeek == setOf(6, 7) -> "Sat–Sun"
            else -> daysOfWeek.sorted().joinToString(",") { shortDayLabel(it) }
        }
        return "$dayPart • ${formatMinutes(startMinutes)}–${formatMinutes(endMinutes)}"
    }

    fun shortDayLabel(isoDay: Int): String = when (isoDay) {
        1 -> "Mon"
        2 -> "Tue"
        3 -> "Wed"
        4 -> "Thu"
        5 -> "Fri"
        6 -> "Sat"
        7 -> "Sun"
        else -> ""
    }
}
