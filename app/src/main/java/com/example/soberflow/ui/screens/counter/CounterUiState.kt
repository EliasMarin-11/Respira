package com.example.soberflow.ui.screens.counter

import com.example.soberflow.data.local.preferences.CurrencySymbol
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.Habit
import com.example.soberflow.domain.model.Relapse
import com.example.soberflow.domain.model.SobrietyStats
import com.example.soberflow.domain.model.TimerStyle
import com.example.soberflow.domain.model.WeeklyHabitSummary

/**
 * Estado inmutable de la UI para la navegación centrada en Contador Activo (HU-11 y HU-15).
 *
 * @property counters Lista de todos los contadores disponibles para el selector.
 * @property selectedCounterId ID del contador activo actualmente seleccionado.
 * @property selectedCounter Objeto del contador activo actual.
 * @property activeStats Estadísticas y reloj de sobriedad en tiempo real del contador activo.
 * @property habits Lista de hábitos de reemplazo asociados al contador activo.
 * @property relapses Historial de recaídas registradas para el contador activo.
 * @property currentStreakDays Días sobrios transcurridos en la racha activa actual.
 * @property bestStreakDays Máximo histórico de días sobrios alcanzado en este contador.
 * @property selectedTab Índice de la pestaña activa (0: Principal, 1: Hábitos, 2: Calendario).
 * @property isLoading Indica si el estado inicial está en proceso de carga.
 * @property statsMap Mapa de estadísticas de todos los contadores.
 * @property weeklyHabitSummary Resumen de hábitos de la semana actual y racha acumulada.
 * @property currentEpochDay Número de día consecutivo actual para refresco automático a las 00:00.
 * @property isRelapseReflectionActive Indica si la pantalla de reflexión de recaída está activa (HU-23).
 * @property timerStyle Estilo visual seleccionado para el temporizador/reloj (HU-27).
 * @property currency Símbolo de moneda actual.
 */
data class CounterUiState(
    val counters: List<Counter> = emptyList(),
    val selectedCounterId: Long? = null,
    val selectedCounter: Counter? = null,
    val activeStats: SobrietyStats? = null,
    val habits: List<Habit> = emptyList(),
    val relapses: List<Relapse> = emptyList(),
    val currentStreakDays: Long = 0L,
    val bestStreakDays: Long = 0L,
    val selectedTab: Int = 0,
    val isLoading: Boolean = false,
    val statsMap: Map<Long, SobrietyStats> = emptyMap(),
    val weeklyHabitSummary: WeeklyHabitSummary = WeeklyHabitSummary(),
    val currentEpochDay: Long = 0L,
    val isRelapseReflectionActive: Boolean = false,
    val timerStyle: TimerStyle = TimerStyle.DIGITAL_STANDARD,
    val currency: CurrencySymbol = CurrencySymbol.EUR
)
