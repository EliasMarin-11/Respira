package com.example.soberflow.data.local.dao

import androidx.room.*
import com.example.soberflow.data.local.entity.HabitEntity
import com.example.soberflow.data.local.entity.HabitLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

    @Query("SELECT * FROM habits WHERE counterId = :counterId")
    fun getHabitsByCounter(counterId: Long): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits")
    fun getAllHabits(): Flow<List<HabitEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Update
    suspend fun updateHabit(habit: HabitEntity): Int

    @Query("UPDATE habits SET isCompletedToday = :isCompleted WHERE id = :habitId")
    suspend fun updateHabitCompletion(habitId: Long, isCompleted: Boolean)

    @Query("UPDATE habits SET streakDays = :streakDays WHERE id = :habitId")
    suspend fun updateHabitStreak(habitId: Long, streakDays: Int)

    @Delete
    suspend fun deleteHabit(habit: HabitEntity): Int

    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabitById(habitId: Long): Int

    // Habit Log queries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabitLog(log: HabitLogEntity)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND dateEpochDay = :dateEpochDay")
    suspend fun deleteHabitLog(habitId: Long, dateEpochDay: Long)

    @Query("SELECT dateEpochDay FROM habit_logs WHERE habitId = :habitId ORDER BY dateEpochDay DESC")
    suspend fun getLogDatesForHabit(habitId: Long): List<Long>

    @Query("SELECT habit_logs.* FROM habit_logs INNER JOIN habits ON habit_logs.habitId = habits.id WHERE habits.counterId = :counterId")
    fun getHabitLogsByCounter(counterId: Long): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs")
    fun getAllHabitLogs(): Flow<List<HabitLogEntity>>
}
