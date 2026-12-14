package com.example.soberflow.domain.model

enum class DayHabitStatus {
    NONE,
    PARTIAL,
    ALL_COMPLETED,
    FUTURE
}

data class WeeklyDayProgress(
    val label: String,
    val status: DayHabitStatus,
    val isToday: Boolean
)

data class WeeklyHabitSummary(
    val days: List<WeeklyDayProgress> = emptyList(),
    val currentStreakDays: Int = 0,
    val hasHabits: Boolean = false,
    val completedTodayCount: Int = 0,
    val totalHabitsCount: Int = 0
)
