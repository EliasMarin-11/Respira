package com.example.soberflow.domain.model

import com.example.soberflow.data.local.entity.HabitLogEntity
import com.example.soberflow.ui.screens.counter.CounterViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyHabitSummaryTest {

    @Test
    fun testWeeklySummaryDayStatuses_AllCompleted_Partial_None_Future() {
        val habit1 = Habit(id = 1L, title = "Hábito 1")
        val habit2 = Habit(id = 2L, title = "Hábito 2")
        val habits = listOf(habit1, habit2)

        // Epoch day 1003L es un Sábado
        val todayEpochDay = 1003L

        val logs = listOf(
            // Lunes (today - 5): Todos completados (2/2)
            HabitLogEntity(1L, todayEpochDay - 5),
            HabitLogEntity(2L, todayEpochDay - 5),
            // Martes (today - 4): Parcial (1/2)
            HabitLogEntity(1L, todayEpochDay - 4),
            // Miércoles (today - 3): Ninguno (0/2)
            // Jueves (today - 2): Todos completados (2/2)
            HabitLogEntity(1L, todayEpochDay - 2),
            HabitLogEntity(2L, todayEpochDay - 2),
            // Viernes (today - 1): Parcial (1/2)
            HabitLogEntity(2L, todayEpochDay - 1),
            // Sábado (today): Todos completados (2/2)
            HabitLogEntity(1L, todayEpochDay),
            HabitLogEntity(2L, todayEpochDay)
        )

        val summary = CounterViewModel.calculateWeeklySummary(
            habits = habits,
            logs = logs,
            todayEpochDay = todayEpochDay
        )

        assertTrue(summary.hasHabits)
        assertEquals(7, summary.days.size)

        // Lunes
        assertEquals("L", summary.days[0].label)
        assertEquals(DayHabitStatus.ALL_COMPLETED, summary.days[0].status)
        assertFalse(summary.days[0].isToday)

        // Martes
        assertEquals("M", summary.days[1].label)
        assertEquals(DayHabitStatus.PARTIAL, summary.days[1].status)
        assertFalse(summary.days[1].isToday)

        // Miércoles
        assertEquals("X", summary.days[2].label)
        assertEquals(DayHabitStatus.NONE, summary.days[2].status)
        assertFalse(summary.days[2].isToday)

        // Jueves
        assertEquals("J", summary.days[3].label)
        assertEquals(DayHabitStatus.ALL_COMPLETED, summary.days[3].status)

        // Viernes
        assertEquals("V", summary.days[4].label)
        assertEquals(DayHabitStatus.PARTIAL, summary.days[4].status)

        // Sábado (hoy)
        assertEquals("S", summary.days[5].label)
        assertEquals(DayHabitStatus.ALL_COMPLETED, summary.days[5].status)
        assertTrue(summary.days[5].isToday)

        // Domingo (futuro)
        assertEquals("D", summary.days[6].label)
        assertEquals(DayHabitStatus.FUTURE, summary.days[6].status)
        assertFalse(summary.days[6].isToday)
    }

    @Test
    fun testWeeklySummaryStreakCalculation_ConsecutiveDaysUpToToday() {
        val habit = Habit(id = 1L, title = "Meditar")
        val habits = listOf(habit)
        val todayEpochDay = 1000L

        // Logs de 4 días consecutivos: today - 3, today - 2, today - 1, today
        val logs = listOf(
            HabitLogEntity(1L, todayEpochDay - 3),
            HabitLogEntity(1L, todayEpochDay - 2),
            HabitLogEntity(1L, todayEpochDay - 1),
            HabitLogEntity(1L, todayEpochDay)
        )

        val summary = CounterViewModel.calculateWeeklySummary(
            habits = habits,
            logs = logs,
            todayEpochDay = todayEpochDay
        )

        assertEquals(4, summary.currentStreakDays)
    }

    @Test
    fun testWeeklySummaryStreakCalculation_PreservesYesterdayStreakWhenTodayNotCompletedYet() {
        val habit = Habit(id = 1L, title = "Caminar")
        val habits = listOf(habit)
        val todayEpochDay = 1000L

        // Logs de 3 días consecutivos terminando ayer (today - 3, today - 2, today - 1). Hoy (today) aún no completado.
        val logs = listOf(
            HabitLogEntity(1L, todayEpochDay - 3),
            HabitLogEntity(1L, todayEpochDay - 2),
            HabitLogEntity(1L, todayEpochDay - 1)
        )

        val summary = CounterViewModel.calculateWeeklySummary(
            habits = habits,
            logs = logs,
            todayEpochDay = todayEpochDay
        )

        assertEquals(3, summary.currentStreakDays)
    }
}
