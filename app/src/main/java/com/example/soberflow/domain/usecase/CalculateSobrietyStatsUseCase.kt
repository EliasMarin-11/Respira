package com.example.soberflow.domain.usecase

import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.Relapse
import com.example.soberflow.domain.model.SobrietyStats
import com.example.soberflow.domain.model.TimeElapsed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Motor de cálculo para estadísticas de sobriedad.
 * Mide el tiempo transcurrido para la racha activa actual a partir de la última recaída,
 * manteniendo el acumulado de ahorro financiero y tiempo ganado.
 */
class CalculateSobrietyStatsUseCase {

    suspend operator fun invoke(
        counter: Counter,
        relapses: List<Relapse> = emptyList(),
        currentTimeMillis: Long = System.currentTimeMillis()
    ): SobrietyStats = withContext(Dispatchers.IO) {
        val sortedRelapses = relapses.filter { it.counterId == counter.id }.sortedBy { it.timestamp }
        val currentStreakStart = sortedRelapses.lastOrNull()?.timestamp ?: counter.startDate

        val diffMillis = (currentTimeMillis - currentStreakStart).coerceAtLeast(0L)

        val seconds = (diffMillis / 1000) % 60
        val minutes = (diffMillis / (1000 * 60)) % 60
        val hours = (diffMillis / (1000 * 60 * 60)) % 24
        val days = diffMillis / (1000 * 60 * 60 * 24)

        val timeElapsed = TimeElapsed(
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds
        )

        val earliestStart = (sortedRelapses.map { it.timestamp } + counter.startDate).minOrNull() ?: counter.startDate
        val totalSpanMillis = (currentTimeMillis - earliestStart).coerceAtLeast(0L)
        val totalDaysFraction = totalSpanMillis.toDouble() / (1000.0 * 60.0 * 60.0 * 24.0)

        val dailyCost = counter.monthlyCost?.let { it / 30.4375 } ?: 0.0
        val moneySaved = totalDaysFraction * dailyCost

        val minutesSaved = (totalDaysFraction * (counter.dailyMinutes ?: 0)).toLong()

        SobrietyStats(
            counterId = counter.id,
            counterName = counter.name,
            timeElapsed = timeElapsed,
            totalMoneySaved = moneySaved,
            totalMinutesSaved = minutesSaved
        )
    }
}
