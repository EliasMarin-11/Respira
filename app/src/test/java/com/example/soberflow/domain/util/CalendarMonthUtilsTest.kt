package com.example.soberflow.domain.util

import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.DailyRecord
import com.example.soberflow.domain.model.DailyRecordStatus
import com.example.soberflow.domain.model.Relapse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class CalendarMonthUtilsTest {

    @Test
    fun testStrictMidnightRule_TodayNotFilledAt2359_FilledAt0000NextDay() {
        val tz = TimeZone.getDefault()

        // Counter started 10 days ago
        val startCal = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val counter = Counter(id = 1L, name = "Alcohol", startDate = startCal.timeInMillis)

        // Today is May 10, 2025 at 23:59:59.999
        val todayAt2359 = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 10, 23, 59, 59)
            set(Calendar.MILLISECOND, 999)
        }

        val displayedCal = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val monthDaysAt2359 = CalendarMonthUtils.calculateMonthDays(
            displayedCalendar = displayedCal,
            activeCounter = counter,
            relapses = emptyList(),
            currentTimeMillis = todayAt2359.timeInMillis
        )

        val day10At2359 = monthDaysAt2359.first { it.isCurrentMonth && it.dayNumber == 10 }
        assertTrue(day10At2359.isToday)
        assertFalse(day10At2359.isDayCompleted)
        assertFalse(day10At2359.isSober) // NUNCA verde mientras esté en curso

        val day9At2359 = monthDaysAt2359.first { it.isCurrentMonth && it.dayNumber == 9 }
        assertFalse(day9At2359.isToday)
        assertTrue(day9At2359.isDayCompleted)
        assertTrue(day9At2359.isSober) // Pasado ya completado a las 00:00 del día 10

        // Ahora avanzamos 1 milisegundo a las 00:00:00.000 del día 11 de Mayo
        val midnightMay11 = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 11, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val monthDaysAt0000 = CalendarMonthUtils.calculateMonthDays(
            displayedCalendar = displayedCal,
            activeCounter = counter,
            relapses = emptyList(),
            currentTimeMillis = midnightMay11.timeInMillis
        )

        val day10At0000 = monthDaysAt0000.first { it.isCurrentMonth && it.dayNumber == 10 }
        assertFalse(day10At0000.isToday) // Ya no es hoy, hoy es 11
        assertTrue(day10At0000.isDayCompleted) // Completado exactamente a las 00:00:00
        assertTrue(day10At0000.isSober) // Ahora SÍ se rellena de verde

        val day11At0000 = monthDaysAt0000.first { it.isCurrentMonth && it.dayNumber == 11 }
        assertTrue(day11At0000.isToday) // Nuevo día actual
        assertFalse(day11At0000.isDayCompleted) // En curso (00:00), no completado aún
        assertFalse(day11At0000.isSober)
    }

    @Test
    fun testDayWithRelapse_ShowsHasRelapseTrueAndIsSoberFalse() {
        val tz = TimeZone.getDefault()
        val startCal = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val counter = Counter(id = 1L, name = "Tabaco", startDate = startCal.timeInMillis)

        val relapseCal = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 5, 15, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val relapses = listOf(
            Relapse(id = 1L, counterId = 1L, timestamp = relapseCal.timeInMillis, trigger = "Ansiedad", note = "")
        )

        val checkTime = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 10, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val monthDays = CalendarMonthUtils.calculateMonthDays(
            displayedCalendar = startCal,
            activeCounter = counter,
            relapses = relapses,
            currentTimeMillis = checkTime.timeInMillis
        )

        val day5 = monthDays.first { it.isCurrentMonth && it.dayNumber == 5 }
        assertTrue(day5.hasRelapse)
        assertFalse(day5.isSober)
        assertEquals(1, day5.relapses.size)
    }

    @Test
    fun testDaysBeforeStartAndFutureDays_ReturnIsSoberFalse() {
        val tz = TimeZone.getDefault()
        val startCal = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 5, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val counter = Counter(id = 1L, name = "Vapeo", startDate = startCal.timeInMillis)

        val checkTime = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 10, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val monthDays = CalendarMonthUtils.calculateMonthDays(
            displayedCalendar = startCal,
            activeCounter = counter,
            relapses = emptyList(),
            currentTimeMillis = checkTime.timeInMillis
        )

        // Día 2 (antes del inicio del contador el día 5)
        val day2 = monthDays.first { it.isCurrentMonth && it.dayNumber == 2 }
        assertTrue(day2.isBeforeStart)
        assertFalse(day2.isSober)

        // Día 15 (futuro)
        val day15 = monthDays.first { it.isCurrentMonth && it.dayNumber == 15 }
        assertTrue(day15.isFuture)
        assertFalse(day15.isSober)
    }

    @Test
    fun persistedDailyRecordsKeepHistoricalColorsAfterCounterRestart() {
        val tz = TimeZone.getDefault()
        val restartedStart = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 8, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val counter = Counter(
            id = 1L,
            name = "Tabaco",
            startDate = restartedStart.timeInMillis
        )
        val dailyRecords = listOf(
            DailyRecord(
                counterId = 1L,
                dateEpochDay = epochDay(tz, 2025, Calendar.MAY, 3),
                status = DailyRecordStatus.IS_SOBER
            ),
            DailyRecord(
                counterId = 1L,
                dateEpochDay = epochDay(tz, 2025, Calendar.MAY, 5),
                status = DailyRecordStatus.HAS_RELAPSE
            )
        )
        val checkTime = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MAY, 10, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val days = CalendarMonthUtils.calculateMonthDays(
            displayedCalendar = restartedStart,
            activeCounter = counter,
            relapses = emptyList(),
            currentTimeMillis = checkTime.timeInMillis,
            dailyRecords = dailyRecords
        )

        val persistedSoberDay = days.first { it.dayNumber == 3 && it.isCurrentMonth }
        assertTrue(persistedSoberDay.isSober)
        assertFalse(persistedSoberDay.isBeforeStart)

        val persistedRelapseDay = days.first { it.dayNumber == 5 && it.isCurrentMonth }
        assertTrue(persistedRelapseDay.hasRelapse)
        assertFalse(persistedRelapseDay.isSober)
    }

    private fun epochDay(timeZone: TimeZone, year: Int, month: Int, day: Int): Long {
        val date = Calendar.getInstance(timeZone).apply {
            set(year, month, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val offset = timeZone.getOffset(date)
        return (date + offset) / 86_400_000L
    }
}
