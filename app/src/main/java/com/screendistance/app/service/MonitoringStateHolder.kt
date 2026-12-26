package com.screendistance.app.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ActiveAlertState(
    val distanceCm: Int,
    val thresholdCm: Int,
    val triggeredAtMs: Long,
    val isPreview: Boolean = false
)

data class LiveMonitoringState(
    val isServiceRunning: Boolean = false,
    val isPausedByScreenOff: Boolean = false,
    val isPausedByNightMode: Boolean = false,
    val isFaceDetected: Boolean = false,
    val currentDistanceCm: Int? = null,
    val unscaledDistanceCm: Float? = null,
    val isTooClose: Boolean = false,
    val activeAlert: ActiveAlertState? = null,
    val errorMessage: String? = null
)

/**
 * Shared in-process state bridge between [DistanceMonitorService] and the Compose UI.
 */
object MonitoringStateHolder {
    private val _state = MutableStateFlow(LiveMonitoringState())
    val state: StateFlow<LiveMonitoringState> = _state.asStateFlow()

    fun update(transform: (LiveMonitoringState) -> LiveMonitoringState) {
        _state.update(transform)
    }

    fun reset() {
        _state.value = LiveMonitoringState()
    }
}
