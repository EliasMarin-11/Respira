package com.example.soberflow.worker

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

object ReminderScheduler {

    private const val WORK_NAME = "RespiraDailyReminder"
    private const val LEGACY_WORK_NAME = "SoberFlowDailyReminder"

    fun scheduleDailyReminder(
        context: Context,
        hour: Int,
        minute: Int,
        now: Calendar = Calendar.getInstance()
    ) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(LEGACY_WORK_NAME)
        if (!hasNotificationPermission(context)) {
            cancelDailyReminder(context)
            return
        }

        val reminderWorkRequest = PeriodicWorkRequestBuilder<DailyReminderWorker>(
            24,
            TimeUnit.HOURS
        )
            .setInitialDelay(calculateInitialDelay(hour, minute, now), TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            reminderWorkRequest
        )
    }

    fun cancelDailyReminder(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }

    internal fun calculateInitialDelay(
        hour: Int,
        minute: Int,
        now: Calendar = Calendar.getInstance()
    ): Long {
        require(hour in 0..23) { "Hour must be in 0..23" }
        require(minute in 0..59) { "Minute must be in 0..59" }

        val currentTime = now.clone() as Calendar
        val nextOccurrence = now.clone() as Calendar
        nextOccurrence.set(Calendar.HOUR_OF_DAY, hour)
        nextOccurrence.set(Calendar.MINUTE, minute)
        nextOccurrence.set(Calendar.SECOND, 0)
        nextOccurrence.set(Calendar.MILLISECOND, 0)

        if (!nextOccurrence.after(currentTime)) {
            nextOccurrence.add(Calendar.DAY_OF_YEAR, 1)
        }

        return nextOccurrence.timeInMillis - currentTime.timeInMillis
    }

    private fun hasNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
}
