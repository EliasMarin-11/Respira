package com.example.soberflow.domain.usecase

import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.Relapse
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class CalculateSobrietyStatsUseCaseTest {

    private val useCase = CalculateSobrietyStatsUseCase()

    @Test
    fun testUnderOneYear_ReturnsHasReachedOneYearFalse() = runTest {
        val startMs = 1700000000000L
        val diffMs = (23L * 86400 + 8L * 3600 + 30L * 60 + 15L) * 1000L
        val endMs = startMs + diffMs

        val counter = Counter(id = 1L, name = "Alcohol", startDate = startMs)
        val stats = useCase(counter = counter, relapses = emptyList(), currentTimeMillis = endMs)

        assertFalse(stats.timeElapsed.hasReachedOneYear)
        assertEquals(0, stats.timeElapsed.years)
        assertEquals(23L, stats.timeElapsed.days)
        assertEquals(8L, stats.timeElapsed.hours)
        assertEquals(30L, stats.timeElapsed.minutes)
        assertEquals(15L, stats.timeElapsed.seconds)
    }

    @Test
    fun testOverOneYearWithLeapYear_ReturnsHasReachedOneYearTrue() = runTest {
        val tz = TimeZone.getDefault()
        val startCal = Calendar.getInstance(tz).apply {
            set(2024, Calendar.JANUARY, 1, 10, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endCal = Calendar.getInstance(tz).apply {
            set(2025, Calendar.MARCH, 15, 14, 20, 10)
            set(Calendar.MILLISECOND, 0)
        }

        val counter = Counter(id = 2L, name = "Tabaco", startDate = startCal.timeInMillis)
        val stats = useCase(counter = counter, relapses = emptyList(), currentTimeMillis = endCal.timeInMillis)

        assertTrue(stats.timeElapsed.hasReachedOneYear)
        assertEquals(1, stats.timeElapsed.years)
        assertEquals(2, stats.timeElapsed.months)
        assertEquals(14, stats.timeElapsed.remainingDays)
        assertEquals(31, stats.timeElapsed.daysInCurrentMonth)
        assertEquals(4, stats.timeElapsed.hours)
        assertEquals(20, stats.timeElapsed.minutes)
        assertEquals(10, stats.timeElapsed.seconds)
    }

    @Test
    fun testCurrentStreakUsesLastRelapse() = runTest {
        val startMs = 1000000000000L
        val relapseMs = startMs + (10L * 86400 * 1000L)
        val endMs = relapseMs + (5L * 86400 * 1000L)

        val counter = Counter(id = 3L, name = "Redes", startDate = startMs)
        val relapses = listOf(Relapse(id = 1L, counterId = 3L, timestamp = relapseMs, trigger = "Estrés", note = ""))

        val stats = useCase(counter = counter, relapses = relapses, currentTimeMillis = endMs)

        assertEquals(5L, stats.timeElapsed.days)
    }
}
