package com.screendistance.app.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_stats")
data class DailyStatsEntity(
    @PrimaryKey
    val dateKey: String, // ISO YYYY-MM-DD
    val alertCount: Int = 0,
    val distanceSumCm: Long = 0L,
    val distanceSampleCount: Int = 0,
    val monitoringSeconds: Long = 0L
) {
    val averageDistanceCm: Int
        get() = if (distanceSampleCount > 0) (distanceSumCm / distanceSampleCount).toInt() else 0
}

@Entity(tableName = "alert_events")
data class AlertEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val timestampMs: Long,
    val dateKey: String,
    val distanceCm: Int,
    val thresholdCm: Int
)

@Entity(tableName = "eye_test_results")
data class EyeTestResultEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val timestampMs: Long,
    val testType: String, // AMSLER, DRY_EYE, EYE_FATIGUE
    val score: Int,
    val summary: String
)
