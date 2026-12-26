package com.screendistance.app

import android.app.Application
import com.screendistance.app.data.ScreenDistanceRepository
import com.screendistance.app.data.db.ScreenDistanceDatabase
import com.screendistance.app.data.prefs.UserPreferencesRepository
import com.screendistance.app.service.ScheduleWorker

class ScreenDistanceApp : Application() {

    lateinit var database: ScreenDistanceDatabase
        private set

    lateinit var repository: ScreenDistanceRepository
        private set

    lateinit var preferences: UserPreferencesRepository
        private set

    override fun onCreate() {
        super.onCreate()
        database = ScreenDistanceDatabase.getInstance(this)
        repository = ScreenDistanceRepository(database.dao())
        preferences = UserPreferencesRepository(this)
        ScheduleWorker.enqueuePeriodicCheck(this)
    }
}
