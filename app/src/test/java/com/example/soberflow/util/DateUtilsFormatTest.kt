package com.example.soberflow.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class DateUtilsFormatTest {

    @Test
    fun nextLocalDayStartAdvancesEpochDay() {
        val beforeMidnight = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 18, 23, 59, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        val nextDayStart = DateUtils.nextLocalDayStartMillis(beforeMidnight)

        assertEquals(
            DateUtils.currentEpochDay(beforeMidnight) + 1,
            DateUtils.currentEpochDay(nextDayStart)
        )
    }

    @Test
    fun testDateFormattingAlwaysUsesSpanishEvenWhenDeviceLocaleIsUS() {
        val originalLocale = Locale.getDefault()
        try {
            // Forzar el locale por defecto a EE.UU. (Inglés) para simular un dispositivo en inglés
            Locale.setDefault(Locale.US)

            val tz = TimeZone.getDefault()
            val cal = Calendar.getInstance(tz).apply {
                set(2026, Calendar.DECEMBER, 14, 14, 30, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val timeMillis = cal.timeInMillis

            // 1. Fecha completa
            val fullDateStr = DateUtils.formatFullDateEs(timeMillis)
            assertTrue("Debe contener 'diciembre' en español: $fullDateStr", fullDateStr.contains("diciembre"))
            assertFalse("NO debe contener 'December': $fullDateStr", fullDateStr.contains("December"))
            assertFalse("NO debe contener 'Monday': $fullDateStr", fullDateStr.contains("Monday"))

            // 2. Mes y año
            val monthYearStr = DateUtils.formatMonthYearEs(timeMillis)
            assertTrue("Debe ser 'Diciembre 2026': $monthYearStr", monthYearStr.contains("Diciembre 2026"))
            assertFalse("NO debe ser 'December 2026': $monthYearStr", monthYearStr.contains("December"))

            // 3. Fecha corta
            val shortDateStr = DateUtils.formatShortDateEs(timeMillis)
            assertTrue("Debe contener 'dic': $shortDateStr", shortDateStr.contains("dic"))
            assertFalse("NO debe contener 'Dec': $shortDateStr", shortDateStr.contains("Dec"))

            // 4. Fecha y hora
            val dateTimeStr = DateUtils.formatDateTimeEs(timeMillis)
            assertEquals("14/12/2026 14:30", dateTimeStr)

            // 5. Hora
            val timeStr = DateUtils.formatTimeEs(timeMillis)
            assertEquals("14:30", timeStr)

        } finally {
            // Restaurar el locale original
            Locale.setDefault(originalLocale)
        }
    }
}
