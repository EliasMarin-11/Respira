package com.example.soberflow.util

import java.util.TimeZone

object DateUtils {
    /**
     * Retorna el número de día consecutivo en la zona horaria local.
     * Días consecutivos en el tiempo local tienen números enteros consecutivos (N, N+1, N+2...).
     * Totalmente compatible con minSdk 24.
     */
    fun currentEpochDay(timeMillis: Long = System.currentTimeMillis()): Long {
        val offset = TimeZone.getDefault().getOffset(timeMillis)
        return (timeMillis + offset) / 86_400_000L
    }

    /**
     * Devuelve la lista de los 7 días de la semana actual (de Lunes a Domingo) en epoch days.
     * El día 0 de Epoch (1970-01-01) fue Jueves (offset 3 respecto a Lunes=0).
     */
    fun getCurrentWeekEpochDays(todayEpochDay: Long = currentEpochDay()): List<Long> {
        val mondayOffset = ((todayEpochDay + 3) % 7 + 7) % 7
        val mondayEpochDay = todayEpochDay - mondayOffset
        return (0..6).map { mondayEpochDay + it }
    }
}
