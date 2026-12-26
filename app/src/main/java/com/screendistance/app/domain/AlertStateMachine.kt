package com.screendistance.app.domain

/**
 * Configuration driving too-close alert triggering, cooldown, and popup dismissal.
 */
data class AlertPolicy(
    val alertDistanceCm: Int = 30,
    val alertCooldownSec: Int = 20,
    val popupDurationSec: Int = 3, // 0 = keep open until moved away
    val sustainDurationMs: Long = 1_800L,
    val safeHysteresisCm: Int = 3
)

enum class AlertTransition {
    NONE,
    TRIGGER_ALERT,
    DISMISS_ALERT
}

/**
 * Pure state machine deciding when to trigger or dismiss the "Too close!" reminder.
 * Prevents alert spam via sustain debounce, hysteresis, and configurable cooldown.
 */
class AlertStateMachine {
    private var closeSinceMs: Long? = null
    private var alertShownAtMs: Long? = null
    private var lastDismissedAtMs: Long = Long.MIN_VALUE / 4
    var isAlertVisible: Boolean = false
        private set

    fun onDistanceReading(
        distanceCm: Int,
        nowMs: Long,
        policy: AlertPolicy
    ): AlertTransition {
        val isTooClose = distanceCm < policy.alertDistanceCm
        val isSafelyFar = distanceCm >= policy.alertDistanceCm + policy.safeHysteresisCm

        if (isAlertVisible) {
            val shownAt = alertShownAtMs ?: nowMs
            val durationExpired = policy.popupDurationSec > 0 &&
                (nowMs - shownAt) >= policy.popupDurationSec * 1_000L

            if (isSafelyFar || durationExpired) {
                isAlertVisible = false
                alertShownAtMs = null
                closeSinceMs = null
                lastDismissedAtMs = nowMs
                return AlertTransition.DISMISS_ALERT
            }
            return AlertTransition.NONE
        }

        if (!isTooClose) {
            closeSinceMs = null
            return AlertTransition.NONE
        }

        // Respect cooldown since last dismissal
        val cooldownMs = policy.alertCooldownSec * 1_000L
        if ((nowMs - lastDismissedAtMs) < cooldownMs) {
            closeSinceMs = null
            return AlertTransition.NONE
        }

        val startedClose = closeSinceMs
        if (startedClose == null) {
            closeSinceMs = nowMs
            return AlertTransition.NONE
        }

        if ((nowMs - startedClose) >= policy.sustainDurationMs) {
            isAlertVisible = true
            alertShownAtMs = nowMs
            closeSinceMs = null
            return AlertTransition.TRIGGER_ALERT
        }

        return AlertTransition.NONE
    }

    fun onNoFaceDetected(nowMs: Long, policy: AlertPolicy): AlertTransition {
        closeSinceMs = null
        if (isAlertVisible && policy.popupDurationSec > 0) {
            val shownAt = alertShownAtMs ?: nowMs
            if ((nowMs - shownAt) >= policy.popupDurationSec * 1_000L) {
                isAlertVisible = false
                alertShownAtMs = null
                lastDismissedAtMs = nowMs
                return AlertTransition.DISMISS_ALERT
            }
        }
        return AlertTransition.NONE
    }

    fun onManualDismiss(nowMs: Long) {
        isAlertVisible = false
        alertShownAtMs = null
        closeSinceMs = null
        lastDismissedAtMs = nowMs
    }

    fun reset() {
        closeSinceMs = null
        alertShownAtMs = null
        lastDismissedAtMs = Long.MIN_VALUE / 4
        isAlertVisible = false
    }
}
