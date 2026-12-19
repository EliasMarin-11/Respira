package com.example.soberflow

import android.app.Application
import com.example.soberflow.data.local.preferences.UserPreferencesRepository
import com.example.soberflow.data.local.preferences.userPreferencesDataStore
import com.example.soberflow.worker.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class SoberFlowApp : Application() {

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(userPreferencesDataStore)
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            userPreferencesRepository.userPreferencesFlow
                .map { it.notificationHour to it.notificationMinute }
                .distinctUntilChanged()
                .collect { (hour, minute) ->
                    ReminderScheduler.schedule(this@SoberFlowApp, hour, minute)
                }
        }
    }
}