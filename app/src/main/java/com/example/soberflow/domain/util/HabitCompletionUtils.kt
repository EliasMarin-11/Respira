package com.example.soberflow.domain.util

import com.example.soberflow.data.local.entity.HabitLogEntity

object HabitCompletionUtils {
    fun completedHabitIdsOn(
        logs: Iterable<HabitLogEntity>,
        dateEpochDay: Long
    ): Set<Long> = logs.asSequence()
        .filter { it.dateEpochDay == dateEpochDay }
        .map { it.habitId }
        .toSet()
}
