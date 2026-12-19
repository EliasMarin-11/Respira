package com.example.soberflow.data.repository

import androidx.room.withTransaction
import com.example.soberflow.data.local.AppDatabase
import com.example.soberflow.data.local.entity.HabitEntity
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.Habit
import com.example.soberflow.domain.model.toEntity
import com.example.soberflow.domain.repository.OnboardingRepository

class OnboardingRepositoryImpl(
    private val database: AppDatabase
) : OnboardingRepository {
    override suspend fun saveInitialSetup(counter: Counter, habits: List<Habit>): Long =
        database.withTransaction {
            val counterId = counter.id
            require(counterId > 0) { "Initial onboarding counter must have a stable ID" }
            if (database.counterDao().getCounterById(counterId) != null) {
                return@withTransaction counterId
            }

            database.counterDao().insertCounter(counter.toEntity())
            habits.forEach { habit ->
                database.habitDao().insertHabit(
                    HabitEntity(
                        counterId = counterId,
                        title = habit.title,
                        description = habit.description,
                        frequencyDays = habit.frequencyDays,
                        isCompletedToday = habit.isCompletedToday,
                        streakDays = habit.streakDays
                    )
                )
            }
            counterId
        }
}
