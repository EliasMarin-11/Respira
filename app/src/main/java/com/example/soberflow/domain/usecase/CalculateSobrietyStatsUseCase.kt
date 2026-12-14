package com.example.soberflow.domain.usecase

import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.Relapse
import com.example.soberflow.domain.model.SobrietyStats
import com.example.soberflow.domain.model.TimeElapsed
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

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

        var years = 0
        var months = 0
        var remainingDays = 0
        var daysInCurrentMonth = 30

        if (currentTimeMillis > currentStreakStart) {
            val startCal = Calendar.getInstance().apply { timeInMillis = currentStreakStart }
            val endCal = Calendar.getInstance().apply { timeInMillis = currentTimeMillis }

            val tempCal = (startCal.clone() as Calendar)

            val yearTestCal = (tempCal.clone() as Calendar).apply { add(Calendar.YEAR, 1) }
            while (!yearTestCal.after(endCal)) {
                years++
                tempCal.add(Calendar.YEAR, 1)
                yearTestCal.add(Calendar.YEAR, 1)
            }

            val monthTestCal = (tempCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
            while (!monthTestCal.after(endCal)) {
                months++
                tempCal.add(Calendar.MONTH, 1)
                monthTestCal.add(Calendar.MONTH, 1)
            }

            val remMillis = (endCal.timeInMillis - tempCal.timeInMillis).coerceAtLeast(0L)
            remainingDays = (remMillis / (1000 * 60 * 60 * 24)).toInt()

            daysInCurrentMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        val timeElapsed = TimeElapsed(
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            years = years,
            months = months,
            remainingDays = remainingDays,
            daysInCurrentMonth = daysInCurrentMonth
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
