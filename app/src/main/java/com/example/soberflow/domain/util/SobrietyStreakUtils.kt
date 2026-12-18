package com.example.soberflow.domain.util

import com.example.soberflow.domain.model.DailyRecord
import com.example.soberflow.domain.model.DailyRecordStatus

object SobrietyStreakUtils {

    fun calculateStreaks(
        records: List<DailyRecord>,
        todayEpochDay: Long,
        hasRelapseToday: Boolean
    ): Pair<Long, Long> {
        val recordsByDay = records.associateBy { it.dateEpochDay }

        var currentStreak = 0L
        var day = todayEpochDay - 1
        if (!hasRelapseToday) {
            while (recordsByDay[day]?.status == DailyRecordStatus.IS_SOBER) {
                currentStreak++
                day--
            }
        }

        var bestStreak = 0L
        var consecutiveDays = 0L
        var previousDay: Long? = null
        records.sortedBy { it.dateEpochDay }.forEach { record ->
            if (record.status == DailyRecordStatus.IS_SOBER) {
                consecutiveDays = if (previousDay == record.dateEpochDay - 1) {
                    consecutiveDays + 1
                } else {
                    1
                }
                bestStreak = maxOf(bestStreak, consecutiveDays)
            } else {
                consecutiveDays = 0
            }
            previousDay = record.dateEpochDay
        }

        return currentStreak to bestStreak
    }
}
