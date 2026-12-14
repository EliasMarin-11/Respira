package com.example.soberflow.domain.usecase

import com.example.soberflow.domain.repository.HabitRepository

class DeleteHabitUseCase(
    private val habitRepository: HabitRepository
) {
    suspend operator fun invoke(habitId: Long) {
        habitRepository.deleteHabit(habitId)
    }
}
