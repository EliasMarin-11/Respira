package com.example.soberflow.domain.repository

import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.Habit

interface OnboardingRepository {
    suspend fun saveInitialSetup(counter: Counter, habits: List<Habit>): Long
}
