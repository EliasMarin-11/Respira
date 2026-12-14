package com.example.soberflow.domain.repository

import com.example.soberflow.data.local.entity.HabitEntity
import com.example.soberflow.data.local.entity.HabitLogEntity
import com.example.soberflow.util.DateUtils
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun getAllHabits(): Flow<List<HabitEntity>>
    fun getHabitsByCounter(counterId: Long): Flow<List<HabitEntity>>
    fun getHabitLogsByCounter(counterId: Long): Flow<List<HabitLogEntity>>
    fun getAllHabitLogs(): Flow<List<HabitLogEntity>>
    suspend fun toggleHabitCompletion(
        habitId: Long,
        currentStatus: Boolean,
        dateEpochDay: Long = DateUtils.currentEpochDay()
    )
    suspend fun insertHabit(habit: HabitEntity): Long
    suspend fun deleteHabit(habitId: Long)
}
