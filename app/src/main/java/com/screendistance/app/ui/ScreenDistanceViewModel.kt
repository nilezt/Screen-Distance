package com.screendistance.app.ui

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.screendistance.app.ScreenDistanceApp
import com.screendistance.app.data.db.DailyStatsEntity
import com.screendistance.app.data.db.EyeTestResultEntity
import com.screendistance.app.data.prefs.UserSettings
import com.screendistance.app.domain.DistanceEstimator
import com.screendistance.app.domain.StatsCalculator
import com.screendistance.app.domain.StatsOverview
import com.screendistance.app.service.ActiveAlertState
import com.screendistance.app.service.DistanceMonitorService
import com.screendistance.app.service.LiveMonitoringState
import com.screendistance.app.service.MonitoringStateHolder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val settings: UserSettings = UserSettings(),
    val live: LiveMonitoringState = LiveMonitoringState(),
    val todayStats: DailyStatsEntity = DailyStatsEntity(dateKey = StatsCalculator.todayKey()),
    val statsOverview: StatsOverview = StatsCalculator.buildOverview(emptyList()),
    val eyeTestResults: List<EyeTestResultEntity> = emptyList()
)

class ScreenDistanceViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as ScreenDistanceApp
    private val prefs = app.preferences
    private val repo = app.repository

    private val refreshNonce = MutableStateFlow(0)

    val uiState: StateFlow<MainUiState> = combine(
        prefs.settingsFlow,
        MonitoringStateHolder.state,
        repo.observeTodayStats(),
        repo.observeLast30Days(),
        repo.observeEyeTestResults(),
        refreshNonce
    ) { values ->
        val settings = values[0] as UserSettings
        val live = values[1] as LiveMonitoringState
        val today = values[2] as DailyStatsEntity
        @Suppress("UNCHECKED_CAST")
        val last30 = values[3] as List<com.screendistance.app.domain.DailyRecordSummary>
        @Suppress("UNCHECKED_CAST")
        val eyeResults = values[4] as List<EyeTestResultEntity>

        val overview = StatsCalculator.buildOverview(
            records = last30,
            targetDistanceCm = settings.alertDistanceCm
        )

        MainUiState(
            settings = settings,
            live = live,
            todayStats = today,
            statsOverview = overview,
            eyeTestResults = eyeResults
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    fun setMonitoringActive(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setMonitoringEnabled(enabled)
            if (enabled) {
                DistanceMonitorService.start(app)
            } else {
                DistanceMonitorService.stop(app)
            }
        }
    }

    fun updateAlertDistance(cm: Int) {
        viewModelScope.launch { prefs.setAlertDistanceCm(cm) }
    }

    fun updateAlertCooldown(sec: Int) {
        viewModelScope.launch { prefs.setAlertCooldownSec(sec) }
    }

    fun updatePopupDuration(sec: Int) {
        viewModelScope.launch { prefs.setPopupDurationSec(sec) }
    }

    fun updateVibrationAlert(enabled: Boolean) {
        viewModelScope.launch { prefs.setVibrationAlertEnabled(enabled) }
    }

    fun updateSoundAlert(enabled: Boolean) {
        viewModelScope.launch { prefs.setSoundAlertEnabled(enabled) }
    }

    fun updateSchedule(enabled: Boolean, days: Set<Int>, startMin: Int, endMin: Int) {
        viewModelScope.launch {
            prefs.updateSchedule(enabled, days, startMin, endMin)
        }
    }

    fun updateNightMode(enabled: Boolean, startMin: Int, endMin: Int) {
        viewModelScope.launch {
            prefs.updateNightMode(enabled, startMin, endMin)
        }
    }

    fun calibrateAtKnownDistance(knownDistanceCm: Float = 30f): Boolean {
        val raw = MonitoringStateHolder.state.value.unscaledDistanceCm ?: return false
        val newFactor = DistanceEstimator.computeCalibrationFactor(knownDistanceCm, raw)
        viewModelScope.launch {
            prefs.setCalibrationFactor(newFactor)
        }
        return true
    }

    fun resetCalibration() {
        viewModelScope.launch {
            prefs.setCalibrationFactor(1.0f)
        }
    }

    fun previewTooCloseAlert() {
        val settings = uiState.value.settings
        val previewCm = (settings.alertDistanceCm - 8).coerceAtLeast(15)
        if (MonitoringStateHolder.state.value.isServiceRunning && Settings.canDrawOverlays(app)) {
            DistanceMonitorService.previewAlert(app)
        } else {
            MonitoringStateHolder.update {
                it.copy(
                    activeAlert = ActiveAlertState(
                        distanceCm = previewCm,
                        thresholdCm = settings.alertDistanceCm,
                        triggeredAtMs = System.currentTimeMillis(),
                        isPreview = true
                    )
                )
            }
        }
    }

    fun dismissActiveAlert() {
        if (MonitoringStateHolder.state.value.isServiceRunning) {
            DistanceMonitorService.dismissAlert(app)
        }
        MonitoringStateHolder.update { it.copy(activeAlert = null) }
    }

    fun saveEyeTestResult(testType: String, score: Int, summary: String) {
        viewModelScope.launch {
            repo.saveEyeTestResult(testType, score, summary)
        }
    }

    fun refreshStats() {
        refreshNonce.value += 1
    }

    fun clearAllStats() {
        viewModelScope.launch {
            repo.resetAllStats()
        }
    }
}
