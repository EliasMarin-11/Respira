package com.example.soberflow.util

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object DateUtils {
    val SPANISH_LOCALE: Locale = Locale.forLanguageTag("es-ES")

    /**
     * Retorna el número de día consecutivo en la zona horaria local.
     * Días consecutivos en el tiempo local tienen números enteros consecutivos (N, N+1, N+2...).
     * Totalmente compatible con minSdk 24.
     */
    fun currentEpochDay(timeMillis: Long = System.currentTimeMillis()): Long {
        val offset = TimeZone.getDefault().getOffset(timeMillis)
        return (timeMillis + offset) / 86_400_000L
    }

    fun currentEpochDayFlow() = flow {
        while (true) {
            val now = System.currentTimeMillis()
            emit(currentEpochDay(now))
            delay((nextLocalDayStartMillis(now) - now).coerceAtLeast(1L))
        }
    }.distinctUntilChanged()

    fun nextLocalDayStartMillis(timeMillis: Long): Long =
        Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_MONTH, 1)
        }.timeInMillis

    /**
     * Devuelve la lista de los 7 días de la semana actual (de Lunes a Domingo) en epoch days.
     * El día 0 de Epoch (1970-01-01) fue Jueves (offset 3 respecto a Lunes=0).
     */
    fun getCurrentWeekEpochDays(todayEpochDay: Long = currentEpochDay()): List<Long> {
        val mondayOffset = ((todayEpochDay + 3) % 7 + 7) % 7
        val mondayEpochDay = todayEpochDay - mondayOffset
        return (0..6).map { mondayEpochDay + it }
    }

    /**
     * Formatea una fecha en formato completo en español.
     * Ejemplo: "Lunes, 14 de diciembre de 2026"
     */
    fun formatFullDateEs(timeMillis: Long): String {
        val sdf = SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", SPANISH_LOCALE)
        val formatted = sdf.format(Date(timeMillis))
        return formatted.replaceFirstChar { if (it.isLowerCase()) it.titlecase(SPANISH_LOCALE) else it.toString() }
    }

    /**
     * Formatea mes y año en español.
     * Ejemplo: "Diciembre 2026"
     */
    fun formatMonthYearEs(timeMillis: Long): String {
        val sdf = SimpleDateFormat("MMMM yyyy", SPANISH_LOCALE)
        val formatted = sdf.format(Date(timeMillis))
        return formatted.replaceFirstChar { if (it.isLowerCase()) it.titlecase(SPANISH_LOCALE) else it.toString() }
    }

    /**
     * Formatea fecha corta en español.
     * Ejemplo: "14 dic 2026"
     */
    fun formatShortDateEs(timeMillis: Long): String {
        val sdf = SimpleDateFormat("d MMM yyyy", SPANISH_LOCALE)
        return sdf.format(Date(timeMillis))
    }

    /**
     * Formatea fecha y hora en español.
     * Ejemplo: "14/12/2026 14:30"
     */
    fun formatDateTimeEs(timeMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", SPANISH_LOCALE)
        return sdf.format(Date(timeMillis))
    }

    /**
     * Formatea solo hora y minutos.
     * Ejemplo: "14:30"
     */
    fun formatTimeEs(timeMillis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", SPANISH_LOCALE)
        return sdf.format(Date(timeMillis))
    }
}
