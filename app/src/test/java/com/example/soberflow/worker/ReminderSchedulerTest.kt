package com.example.soberflow.worker

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class ReminderSchedulerTest {

    private fun at(hour: Int, minute: Int): Calendar =
        Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 18, hour, minute, 0)
            set(Calendar.MILLISECOND, 0)
        }

    @Test
    fun delayIsUntilTodayWhenTimeIsStillAhead() {
        assertEquals(2 * 3_600_000L, ReminderScheduler.initialDelayMillis(21, 0, at(19, 0)))
    }

    @Test
    fun delayRollsToTomorrowWhenTimeHasPassed() {
        assertEquals(23 * 3_600_000L, ReminderScheduler.initialDelayMillis(21, 0, at(22, 0)))
    }

    @Test
    fun delayIsOneDayWhenTimeIsExactlyNow() {
        assertEquals(24 * 3_600_000L, ReminderScheduler.initialDelayMillis(21, 0, at(21, 0)))
    }
}