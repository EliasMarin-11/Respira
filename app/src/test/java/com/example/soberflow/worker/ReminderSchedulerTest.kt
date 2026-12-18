package com.example.soberflow.worker

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderSchedulerTest {

    @Test
    fun initialDelayUsesNextOccurrenceTodayWhenTargetIsStillAhead() {
        val now = calendarAt(20, 59, 30)

        val delay = ReminderScheduler.calculateInitialDelay(21, 0, now)

        assertEquals(30_000L, delay)
    }

    @Test
    fun initialDelayUsesTomorrowWhenTargetTimeHasPassed() {
        val now = calendarAt(21, 0, 1)

        val delay = ReminderScheduler.calculateInitialDelay(21, 0, now)

        assertEquals(24 * 60 * 60 * 1000L - 1_000L, delay)
    }

    @Test
    fun initialDelayUsesTomorrowWhenNowIsExactlyTheTargetTime() {
        val now = calendarAt(21, 0, 0)

        val delay = ReminderScheduler.calculateInitialDelay(21, 0, now)

        assertEquals(24 * 60 * 60 * 1000L, delay)
    }

    private fun calendarAt(hour: Int, minute: Int, second: Int): Calendar =
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.JUNE, 18, hour, minute, second)
        }
}
