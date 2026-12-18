package com.example.soberflow.domain.util

import com.example.soberflow.domain.model.CalendarDayInfo
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.DailyRecord
import com.example.soberflow.domain.model.DailyRecordStatus
import com.example.soberflow.domain.model.Relapse
import com.example.soberflow.util.DateUtils
import java.util.Calendar

object CalendarMonthUtils {

    /**
     * Calcula la lista de celdas (días) para la vista del mes en el calendario.
     * Regla estricta de las 00:00: Un día solo se considera completado (`isDayCompleted`)
     * cuando `currentTimeMillis >= nextDayStartMillis` (las 00:00:00.000 del día siguiente).
     */
    fun calculateMonthDays(
        displayedCalendar: Calendar,
        activeCounter: Counter?,
        relapses: List<Relapse>,
        currentTimeMillis: Long,
        dailyRecords: List<DailyRecord> = emptyList()
    ): List<CalendarDayInfo> {
        if (activeCounter == null) return emptyList()

        val cal = (displayedCalendar.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val firstDayOfWeek = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7

        val result = mutableListOf<CalendarDayInfo>()

        // 1. Celdas de relleno del mes anterior
        val prevMonthCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
        val daysInPrevMonth = prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val prevMonthStartDay = daysInPrevMonth - firstDayOfWeek + 1

        for (d in prevMonthStartDay..daysInPrevMonth) {
            val prevDayCal = (prevMonthCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, d) }
            result.add(
                CalendarDayInfo(
                    dayNumber = d,
                    date = prevDayCal.time,
                    isCurrentMonth = false,
                    isToday = false,
                    isFuture = true,
                    isBeforeStart = true,
                    isDayCompleted = false,
                    isSober = false,
                    hasRelapse = false,
                    relapses = emptyList()
                )
            )
        }

        // 2. Días del mes actual
        val todayCal = Calendar.getInstance().apply { timeInMillis = currentTimeMillis }

        val earliestStart = (relapses.map { it.timestamp } + activeCounter.startDate).minOrNull()
            ?: activeCounter.startDate
        val recordsByDay = dailyRecords.associateBy { it.dateEpochDay }

        for (day in 1..daysInMonth) {
            val dayStartCal = (cal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val dayEndCal = (cal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }

            val nextDayStartCal = (dayStartCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }
            val nextDayStartMillis = nextDayStartCal.timeInMillis

            val isToday = dayStartCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                    dayStartCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)

            val isFuture = dayStartCal.timeInMillis > currentTimeMillis

            val epochDay = DateUtils.currentEpochDay(dayStartCal.timeInMillis)
            val dailyRecord = recordsByDay[epochDay]
            val isBeforeStart = dailyRecord == null && dayEndCal.timeInMillis < earliestStart

            val relapsesOnDay = relapses.filter { relapse ->
                relapse.timestamp in dayStartCal.timeInMillis..dayEndCal.timeInMillis
            }

            val isDayCompleted = dailyRecord != null || currentTimeMillis >= nextDayStartMillis
            val hasRelapse = relapsesOnDay.isNotEmpty() ||
                    dailyRecord?.status == DailyRecordStatus.HAS_RELAPSE
            val isSober = when {
                isFuture -> false
                dailyRecord != null -> dailyRecord.status == DailyRecordStatus.IS_SOBER
                else -> !isBeforeStart && isDayCompleted && !hasRelapse
            }

            result.add(
                CalendarDayInfo(
                    dayNumber = day,
                    date = dayStartCal.time,
                    isCurrentMonth = true,
                    isToday = isToday,
                    isFuture = isFuture,
                    isBeforeStart = isBeforeStart,
                    isDayCompleted = isDayCompleted,
                    isSober = isSober,
                    hasRelapse = hasRelapse,
                    relapses = relapsesOnDay
                )
            )
        }

        // 3. Celdas de relleno del mes siguiente
        val remainingCells = (7 - (result.size % 7)) % 7
        val nextMonthCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }

        for (d in 1..remainingCells) {
            val nextDayCal = (nextMonthCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, d) }
            result.add(
                CalendarDayInfo(
                    dayNumber = d,
                    date = nextDayCal.time,
                    isCurrentMonth = false,
                    isToday = false,
                    isFuture = true,
                    isBeforeStart = true,
                    isDayCompleted = false,
                    isSober = false,
                    hasRelapse = false,
                    relapses = emptyList()
                )
            )
        }

        return result
    }
}
