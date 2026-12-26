package com.screendistance.app.data

import com.screendistance.app.data.db.AlertEventEntity
import com.screendistance.app.data.db.DailyStatsEntity
import com.screendistance.app.data.db.EyeTestResultEntity
import com.screendistance.app.data.db.ScreenDistanceDao
import com.screendistance.app.domain.DailyRecordSummary
import com.screendistance.app.domain.StatsCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

class ScreenDistanceRepository(
    private val dao: ScreenDistanceDao
) {
    private val writeMutex = Mutex()

    fun observeTodayStats(): Flow<DailyStatsEntity> {
        val today = StatsCalculator.todayKey()
        return dao.observeDay(today).map { it ?: DailyStatsEntity(dateKey = today) }
    }

    fun observeLast30Days(): Flow<List<DailyRecordSummary>> {
        val fromKey = LocalDate.now().minusDays(29).format(StatsCalculator.DATE_FORMATTER)
        return dao.observeDaysSince(fromKey).map { list ->
            list.map {
                DailyRecordSummary(
                    dateKey = it.dateKey,
                    alertCount = it.alertCount,
                    avgDistanceCm = it.averageDistanceCm,
                    monitoringSeconds = it.monitoringSeconds
                )
            }
        }
    }

    fun observeEyeTestResults(): Flow<List<EyeTestResultEntity>> = dao.observeEyeTestResults()

    suspend fun recordDistanceSample(distanceCm: Int, elapsedSeconds: Long = 0L) {
        writeMutex.withLock {
            val key = StatsCalculator.todayKey()
            val existing = dao.getDay(key) ?: DailyStatsEntity(dateKey = key)
            dao.upsertDay(
                existing.copy(
                    distanceSumCm = existing.distanceSumCm + distanceCm.toLong(),
                    distanceSampleCount = existing.distanceSampleCount + 1,
                    monitoringSeconds = existing.monitoringSeconds + elapsedSeconds
                )
            )
        }
    }

    suspend fun addMonitoringSeconds(seconds: Long) {
        if (seconds <= 0L) return
        writeMutex.withLock {
            val key = StatsCalculator.todayKey()
            val existing = dao.getDay(key) ?: DailyStatsEntity(dateKey = key)
            dao.upsertDay(
                existing.copy(monitoringSeconds = existing.monitoringSeconds + seconds)
            )
        }
    }

    suspend fun recordAlertTriggered(distanceCm: Int, thresholdCm: Int) {
        writeMutex.withLock {
            val now = System.currentTimeMillis()
            val key = StatsCalculator.todayKey()
            val existing = dao.getDay(key) ?: DailyStatsEntity(dateKey = key)
            dao.upsertDay(existing.copy(alertCount = existing.alertCount + 1))
            dao.insertAlertEvent(
                AlertEventEntity(
                    timestampMs = now,
                    dateKey = key,
                    distanceCm = distanceCm,
                    thresholdCm = thresholdCm
                )
            )
        }
    }

    suspend fun saveEyeTestResult(testType: String, score: Int, summary: String) {
        dao.insertEyeTestResult(
            EyeTestResultEntity(
                timestampMs = System.currentTimeMillis(),
                testType = testType,
                score = score,
                summary = summary
            )
        )
    }

    suspend fun resetAllStats() {
        writeMutex.withLock {
            dao.clearDailyStats()
            dao.clearAlertEvents()
        }
    }
}
