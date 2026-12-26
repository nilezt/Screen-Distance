package com.screendistance.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DailyStatsEntity::class,
        AlertEventEntity::class,
        EyeTestResultEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ScreenDistanceDatabase : RoomDatabase() {
    abstract fun dao(): ScreenDistanceDao

    companion object {
        @Volatile
        private var INSTANCE: ScreenDistanceDatabase? = null

        fun getInstance(context: Context): ScreenDistanceDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ScreenDistanceDatabase::class.java,
                    "screen_distance.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
