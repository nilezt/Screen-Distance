package com.screendistance.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "screen_distance_prefs")

data class UserSettings(
    val monitoringEnabled: Boolean = false,
    val alertDistanceCm: Int = 30,
    val alertCooldownSec: Int = 20,
    val popupDurationSec: Int = 3, // 0 = Until moved away
    val vibrationAlertEnabled: Boolean = true,
    val soundAlertEnabled: Boolean = false,
    val scheduleEnabled: Boolean = false,
    val scheduleDays: Set<Int> = setOf(1, 2, 3, 4, 5), // Mon-Fri
    val scheduleStartMinutes: Int = 9 * 60, // 09:00
    val scheduleEndMinutes: Int = 22 * 60,  // 22:00
    val nightModeEnabled: Boolean = false,
    val nightStartMinutes: Int = 23 * 60,   // 23:00
    val nightEndMinutes: Int = 7 * 60,      // 07:00
    val calibrationFactor: Float = 1.0f
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val MONITORING_ENABLED = booleanPreferencesKey("monitoring_enabled")
        val ALERT_DISTANCE_CM = intPreferencesKey("alert_distance_cm")
        val ALERT_COOLDOWN_SEC = intPreferencesKey("alert_cooldown_sec")
        val POPUP_DURATION_SEC = intPreferencesKey("popup_duration_sec")
        val VIBRATION_ALERT = booleanPreferencesKey("vibration_alert")
        val SOUND_ALERT = booleanPreferencesKey("sound_alert")
        val SCHEDULE_ENABLED = booleanPreferencesKey("schedule_enabled")
        val SCHEDULE_DAYS = stringPreferencesKey("schedule_days")
        val SCHEDULE_START_MIN = intPreferencesKey("schedule_start_min")
        val SCHEDULE_END_MIN = intPreferencesKey("schedule_end_min")
        val NIGHT_MODE_ENABLED = booleanPreferencesKey("night_mode_enabled")
        val NIGHT_START_MIN = intPreferencesKey("night_start_min")
        val NIGHT_END_MIN = intPreferencesKey("night_end_min")
        val CALIBRATION_FACTOR = floatPreferencesKey("calibration_factor")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val daysString = prefs[Keys.SCHEDULE_DAYS] ?: "1,2,3,4,5"
        val parsedDays = daysString
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { it in 1..7 }
            .toSet()

        UserSettings(
            monitoringEnabled = prefs[Keys.MONITORING_ENABLED] ?: false,
            alertDistanceCm = prefs[Keys.ALERT_DISTANCE_CM] ?: 30,
            alertCooldownSec = prefs[Keys.ALERT_COOLDOWN_SEC] ?: 20,
            popupDurationSec = prefs[Keys.POPUP_DURATION_SEC] ?: 3,
            vibrationAlertEnabled = prefs[Keys.VIBRATION_ALERT] ?: true,
            soundAlertEnabled = prefs[Keys.SOUND_ALERT] ?: false,
            scheduleEnabled = prefs[Keys.SCHEDULE_ENABLED] ?: false,
            scheduleDays = parsedDays,
            scheduleStartMinutes = prefs[Keys.SCHEDULE_START_MIN] ?: (9 * 60),
            scheduleEndMinutes = prefs[Keys.SCHEDULE_END_MIN] ?: (22 * 60),
            nightModeEnabled = prefs[Keys.NIGHT_MODE_ENABLED] ?: false,
            nightStartMinutes = prefs[Keys.NIGHT_START_MIN] ?: (23 * 60),
            nightEndMinutes = prefs[Keys.NIGHT_END_MIN] ?: (7 * 60),
            calibrationFactor = prefs[Keys.CALIBRATION_FACTOR] ?: 1.0f
        )
    }

    suspend fun setMonitoringEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MONITORING_ENABLED] = enabled }
    }

    suspend fun setAlertDistanceCm(cm: Int) {
        context.dataStore.edit { it[Keys.ALERT_DISTANCE_CM] = cm.coerceIn(20, 60) }
    }

    suspend fun setAlertCooldownSec(sec: Int) {
        context.dataStore.edit { it[Keys.ALERT_COOLDOWN_SEC] = sec.coerceIn(5, 600) }
    }

    suspend fun setPopupDurationSec(sec: Int) {
        context.dataStore.edit { it[Keys.POPUP_DURATION_SEC] = sec.coerceIn(0, 30) }
    }

    suspend fun setVibrationAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ALERT] = enabled }
    }

    suspend fun setSoundAlertEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ALERT] = enabled }
    }

    suspend fun updateSchedule(
        enabled: Boolean,
        days: Set<Int>,
        startMinutes: Int,
        endMinutes: Int
    ) {
        context.dataStore.edit {
            it[Keys.SCHEDULE_ENABLED] = enabled
            it[Keys.SCHEDULE_DAYS] = days.sorted().joinToString(",")
            it[Keys.SCHEDULE_START_MIN] = startMinutes.coerceIn(0, 1439)
            it[Keys.SCHEDULE_END_MIN] = endMinutes.coerceIn(0, 1439)
        }
    }

    suspend fun updateNightMode(
        enabled: Boolean,
        startMinutes: Int,
        endMinutes: Int
    ) {
        context.dataStore.edit {
            it[Keys.NIGHT_MODE_ENABLED] = enabled
            it[Keys.NIGHT_START_MIN] = startMinutes.coerceIn(0, 1439)
            it[Keys.NIGHT_END_MIN] = endMinutes.coerceIn(0, 1439)
        }
    }

    suspend fun setCalibrationFactor(factor: Float) {
        context.dataStore.edit { it[Keys.CALIBRATION_FACTOR] = factor.coerceIn(0.5f, 2.0f) }
    }
}
