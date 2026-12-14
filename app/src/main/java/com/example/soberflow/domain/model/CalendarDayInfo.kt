package com.example.soberflow.domain.model

import java.util.Date

data class CalendarDayInfo(
    val dayNumber: Int,
    val date: Date,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isFuture: Boolean,
    val isBeforeStart: Boolean,
    val isDayCompleted: Boolean,
    val isSober: Boolean,
    val hasRelapse: Boolean,
    val relapses: List<Relapse> = emptyList()
)
