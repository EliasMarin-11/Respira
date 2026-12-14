package com.example.soberflow.data.repository

import com.example.soberflow.data.local.dao.HabitDao
import com.example.soberflow.data.local.entity.HabitEntity
import com.example.soberflow.data.local.entity.HabitLogEntity
import com.example.soberflow.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow

class HabitRepositoryImpl(
    private val habitDao: HabitDao
) : HabitRepository {

    override fun getAllHabits(): Flow<List<HabitEntity>> = habitDao.getAllHabits()

    override fun getHabitsByCounter(counterId: Long): Flow<List<HabitEntity>> = habitDao.getHabitsByCounter(counterId)

    override fun getHabitLogsByCounter(counterId: Long): Flow<List<HabitLogEntity>> = habitDao.getHabitLogsByCounter(counterId)

    override fun getAllHabitLogs(): Flow<List<HabitLogEntity>> = habitDao.getAllHabitLogs()

    override suspend fun toggleHabitCompletion(
        habitId: Long,
        currentStatus: Boolean,
        dateEpochDay: Long
    ) {
        val newStatus = !currentStatus
        habitDao.updateHabitCompletion(habitId, newStatus)
        if (newStatus) {
            habitDao.insertHabitLog(HabitLogEntity(habitId = habitId, dateEpochDay = dateEpochDay))
        } else {
            habitDao.deleteHabitLog(habitId = habitId, dateEpochDay = dateEpochDay)
        }

        val logDates = habitDao.getLogDatesForHabit(habitId).toSet()
        val streak = calculateStreak(logDates, dateEpochDay)
        habitDao.updateHabitStreak(habitId, streak)
    }

    override suspend fun insertHabit(habit: HabitEntity): Long {
        return habitDao.insertHabit(habit)
    }

    override suspend fun deleteHabit(habitId: Long) {
        habitDao.deleteHabitById(habitId)
    }

    companion object {
        fun calculateStreak(completedEpochDays: Set<Long>, todayEpochDay: Long): Int {
            var checkDay = todayEpochDay
            if (!completedEpochDays.contains(checkDay)) {
                checkDay = todayEpochDay - 1
            }
            var streak = 0
            while (completedEpochDays.contains(checkDay)) {
                streak++
                checkDay--
            }
            return streak
        }
    }
}
