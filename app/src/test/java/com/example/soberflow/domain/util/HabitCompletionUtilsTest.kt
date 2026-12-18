package com.example.soberflow.domain.util

import com.example.soberflow.data.local.entity.HabitEntity
import com.example.soberflow.data.local.entity.HabitLogEntity
import com.example.soberflow.domain.model.toDomain
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitCompletionUtilsTest {

    @Test
    fun completedStatusUsesTodayLogInsteadOfPersistedYesterdayFlag() {
        val todayEpochDay = 20_000L
        val habit = HabitEntity(
            id = 1L,
            counterId = 1L,
            title = "Caminar",
            description = "",
            frequencyDays = "1,2,3,4,5,6,7",
            isCompletedToday = true
        )
        val logs = listOf(HabitLogEntity(habitId = habit.id, dateEpochDay = todayEpochDay - 1))

        val completedTodayIds = HabitCompletionUtils.completedHabitIdsOn(logs, todayEpochDay)

        assertFalse(habit.toDomain(isCompletedToday = habit.id in completedTodayIds).isCompletedToday)
    }

    @Test
    fun completedStatusIsTrueWhenHabitHasLogForToday() {
        val todayEpochDay = 20_000L
        val habitId = 1L
        val logs = listOf(HabitLogEntity(habitId = habitId, dateEpochDay = todayEpochDay))

        assertTrue(habitId in HabitCompletionUtils.completedHabitIdsOn(logs, todayEpochDay))
    }
}
