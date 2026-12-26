package com.screendistance.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ScreenDistanceDao {

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey LIMIT 1")
    fun observeDay(dateKey: String): Flow<DailyStatsEntity?>

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDay(dateKey: String): DailyStatsEntity?

    @Query("SELECT * FROM daily_stats WHERE dateKey >= :fromDateKey ORDER BY dateKey ASC")
    fun observeDaysSince(fromDateKey: String): Flow<List<DailyStatsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(entity: DailyStatsEntity)

    @Insert
    suspend fun insertAlertEvent(event: AlertEventEntity)

    @Query("SELECT * FROM alert_events ORDER BY timestampMs DESC LIMIT :limit")
    fun observeRecentAlerts(limit: Int = 50): Flow<List<AlertEventEntity>>

    @Insert
    suspend fun insertEyeTestResult(result: EyeTestResultEntity)

    @Query("SELECT * FROM eye_test_results ORDER BY timestampMs DESC")
    fun observeEyeTestResults(): Flow<List<EyeTestResultEntity>>

    @Query("DELETE FROM daily_stats")
    suspend fun clearDailyStats()

    @Query("DELETE FROM alert_events")
    suspend fun clearAlertEvents()
}
