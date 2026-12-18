package com.example.soberflow.ui.screens.counter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.soberflow.data.local.entity.HabitLogEntity
import com.example.soberflow.data.local.entity.TrackingType
import com.example.soberflow.data.local.preferences.UserPreferencesRepository
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.DailyRecord
import com.example.soberflow.domain.model.DailyRecordStatus
import com.example.soberflow.domain.model.DayHabitStatus
import com.example.soberflow.domain.model.Habit
import com.example.soberflow.domain.model.Relapse
import com.example.soberflow.domain.model.WeeklyDayProgress
import com.example.soberflow.domain.model.WeeklyHabitSummary
import com.example.soberflow.domain.model.toDomain
import com.example.soberflow.domain.repository.CounterRepository
import com.example.soberflow.domain.repository.DailyRecordRepository
import com.example.soberflow.domain.repository.HabitRepository
import com.example.soberflow.domain.repository.RelapseRepository
import com.example.soberflow.domain.util.HabitCompletionUtils
import com.example.soberflow.domain.util.SobrietyStreakUtils
import com.example.soberflow.domain.usecase.AddCounterUseCase
import com.example.soberflow.domain.usecase.CalculateSobrietyStatsUseCase
import com.example.soberflow.domain.usecase.DeleteCounterUseCase
import com.example.soberflow.domain.usecase.GetCountersUseCase
import com.example.soberflow.domain.usecase.RecordRelapseUseCase
import com.example.soberflow.domain.usecase.UpdateCounterUseCase
import com.example.soberflow.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel que gestiona la navegación centrada en el Contador Activo (HU-11).
 * Mantiene un reloj en tiempo real (segundos, minutos, horas, días) y vincula
 * los hábitos y recaídas específicos del contador seleccionado.
 */
class CounterViewModel(
    private val getCountersUseCase: GetCountersUseCase,
    private val addCounterUseCase: AddCounterUseCase,
    private val updateCounterUseCase: UpdateCounterUseCase,
    private val deleteCounterUseCase: DeleteCounterUseCase,
    private val calculateSobrietyStatsUseCase: CalculateSobrietyStatsUseCase,
    private val recordRelapseUseCase: RecordRelapseUseCase,
    private val habitRepository: HabitRepository,
    private val relapseRepository: RelapseRepository,
    private val dailyRecordRepository: DailyRecordRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    tickerFlow: Flow<Long> = flow {
        emit(System.currentTimeMillis())
        while (currentCoroutineContext().isActive) {
            delay(1000)
            emit(System.currentTimeMillis())
        }
    }
) : ViewModel() {

    private val _uiState = MutableStateFlow(CounterUiState(isLoading = true))
    val uiState: StateFlow<CounterUiState> = _uiState.asStateFlow()

    private var habitsJob: Job? = null
    private var relapsesJob: Job? = null
    private val currentEpochDayFlow = tickerFlow
        .map(DateUtils::currentEpochDay)
        .distinctUntilChanged()

    init {
        viewModelScope.launch {
            combine(
                getCountersUseCase(),
                userPreferencesRepository.userPreferencesFlow,
                tickerFlow
            ) { countersList, userPreferences, currentTimeMillis ->
                val savedSelectedId = userPreferences.selectedCounterId

                val activeCounter = countersList.find { it.id == savedSelectedId }
                    ?: countersList.firstOrNull()

                val activeCounterId = activeCounter?.id
                val currentEpochDay = DateUtils.currentEpochDay(currentTimeMillis)

                val activeStats = activeCounter?.let {
                    calculateSobrietyStatsUseCase(it, _uiState.value.relapses, currentTimeMillis)
                }

                val statsMap = countersList.associate { counter ->
                    counter.id to calculateSobrietyStatsUseCase(counter, _uiState.value.relapses, currentTimeMillis)
                }

                Triple(countersList, activeCounter, Triple(activeStats, statsMap, Triple(activeCounterId, currentTimeMillis, currentEpochDay))) to
                    userPreferences.currency
            }.collect { (counterData, currency) ->
                val (countersList, activeCounter, statsData) = counterData
                val (activeStats, statsMap, idAndTime) = statsData
                val (activeCounterId, currentTimeMillis, currentEpochDay) = idAndTime

                val previousSelectedId = _uiState.value.selectedCounterId
                _uiState.value = _uiState.value.copy(
                    counters = countersList,
                    selectedCounterId = activeCounterId,
                    selectedCounter = activeCounter,
                    activeStats = activeStats,
                    statsMap = statsMap,
                    currentEpochDay = currentEpochDay,
                    isLoading = false,
                    currency = currency
                )

                if (activeCounterId != null && activeCounterId != previousSelectedId) {
                    observeHabitsAndRelapses(activeCounterId)
                }
            }
        }
    }

    private fun observeHabitsAndRelapses(counterId: Long) {
        habitsJob?.cancel()
        habitsJob = viewModelScope.launch {
            combine(
                habitRepository.getHabitsByCounter(counterId),
                habitRepository.getHabitLogsByCounter(counterId),
                currentEpochDayFlow
            ) { habitEntities, logEntities, todayEpochDay ->
                val completedTodayIds = HabitCompletionUtils.completedHabitIdsOn(
                    logs = logEntities,
                    dateEpochDay = todayEpochDay
                )
                val habitsList = habitEntities.map { entity ->
                    entity.toDomain(isCompletedToday = entity.id in completedTodayIds)
                }
                val summary = calculateWeeklySummary(habitsList, logEntities, todayEpochDay)
                Pair(habitsList, summary)
            }.collect { (habitsList, summary) ->
                _uiState.value = _uiState.value.copy(
                    habits = habitsList,
                    weeklyHabitSummary = summary
                )
            }
        }

        relapsesJob?.cancel()
        relapsesJob = viewModelScope.launch {
            combine(
                relapseRepository.getRelapsesByCounter(counterId),
                dailyRecordRepository.getRecordsByCounter(counterId),
                getCountersUseCase(),
                currentEpochDayFlow
            ) { relapses, savedRecords, counters, todayEpochDay ->
                val counter = counters.firstOrNull { it.id == counterId }
                    ?: return@combine null
                val relapseEpochDays = relapses.map { DateUtils.currentEpochDay(it.timestamp) }.toSet()
                val firstRecordDay = listOfNotNull(
                    DateUtils.currentEpochDay(counter.startDate),
                    relapseEpochDays.minOrNull(),
                    savedRecords.minOfOrNull { it.dateEpochDay }
                ).minOrNull() ?: todayEpochDay
                val lastCompletedDay = todayEpochDay - 1
                val consolidatedRecords = if (firstRecordDay <= lastCompletedDay) {
                    (firstRecordDay..lastCompletedDay).map { epochDay ->
                        DailyRecord(
                            counterId = counterId,
                            dateEpochDay = epochDay,
                            status = if (epochDay in relapseEpochDays) {
                                DailyRecordStatus.HAS_RELAPSE
                            } else {
                                DailyRecordStatus.IS_SOBER
                            }
                        )
                    }
                } else {
                    emptyList()
                }
                val savedRecordsByDay = savedRecords.associateBy { it.dateEpochDay }
                dailyRecordRepository.saveRecords(
                    consolidatedRecords.filter { savedRecordsByDay[it.dateEpochDay] != it }
                )

                val recordsByDay = savedRecordsByDay.toMutableMap()
                consolidatedRecords.forEach { recordsByDay[it.dateEpochDay] = it }
                val dailyRecords = recordsByDay.values.sortedBy { it.dateEpochDay }
                val (currentStreak, bestStreak) = SobrietyStreakUtils.calculateStreaks(
                    records = dailyRecords,
                    todayEpochDay = todayEpochDay,
                    hasRelapseToday = todayEpochDay in relapseEpochDays
                )
                Triple(relapses, dailyRecords, currentStreak to bestStreak)
            }.collect { result ->
                val (relapses, dailyRecords, streaks) = result ?: return@collect
                _uiState.value = _uiState.value.copy(
                    relapses = relapses,
                    dailyRecords = dailyRecords,
                    currentStreakDays = streaks.first,
                    bestStreakDays = streaks.second
                )
            }
        }
    }

    fun selectCounter(counterId: Long) {
        viewModelScope.launch {
            userPreferencesRepository.updateSelectedCounterId(counterId)
            observeHabitsAndRelapses(counterId)
        }
    }

    fun selectTab(tabIndex: Int) {
        _uiState.value = _uiState.value.copy(selectedTab = tabIndex)
    }

    fun toggleHabitCompletion(habitId: Long, currentStatus: Boolean) {
        viewModelScope.launch {
            habitRepository.toggleHabitCompletion(habitId, currentStatus)
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            habitRepository.deleteHabit(habitId)
        }
    }

    fun addHabitForActiveCounter(title: String) {
        val activeId = _uiState.value.selectedCounterId ?: return
        if (title.isBlank()) return
        viewModelScope.launch {
            val habitEntity = com.example.soberflow.data.local.entity.HabitEntity(
                counterId = activeId,
                title = title.trim(),
                description = "Hábito de reemplazo de sobriedad",
                frequencyDays = "1,2,3,4,5,6,7",
                isCompletedToday = false,
                streakDays = 0
            )
            habitRepository.insertHabit(habitEntity)
        }
    }

    fun addCounter(
        name: String,
        startDate: Long = System.currentTimeMillis(),
        trackingType: TrackingType = TrackingType.BOTH,
        monthlyCost: Double? = null,
        dailyMinutes: Int? = null
    ) {
        viewModelScope.launch {
            val newCounter = Counter(
                name = name.trim(),
                startDate = startDate,
                trackingType = trackingType,
                monthlyCost = monthlyCost,
                dailyMinutes = dailyMinutes
            )
            val newId = addCounterUseCase(newCounter)
            if (newId > 0) {
                userPreferencesRepository.updateSelectedCounterId(newId)
            }
        }
    }

    fun updateCounter(counter: Counter) {
        viewModelScope.launch {
            val existing = _uiState.value.counters.find { it.id == counter.id }
            val finalCounter = if (existing != null) {
                counter.copy(name = existing.name)
            } else {
                counter
            }
            updateCounterUseCase(finalCounter)
        }
    }

    fun deleteCounter(counter: Counter) {
        viewModelScope.launch {
            deleteCounterUseCase(counter)
            val remaining = _uiState.value.counters.filter { it.id != counter.id }
            remaining.firstOrNull()?.let { nextCounter ->
                userPreferencesRepository.updateSelectedCounterId(nextCounter.id)
            }
        }
    }

    fun recordRelapse(counterId: Long, trigger: String, note: String) {
        _uiState.value = _uiState.value.copy(isRelapseReflectionActive = true)
        viewModelScope.launch(Dispatchers.IO) {
            recordRelapseUseCase(
                counterId = counterId,
                timestamp = System.currentTimeMillis(),
                trigger = trigger,
                note = note
            )
        }
    }

    fun restartJourney() {
        _uiState.value = _uiState.value.copy(isRelapseReflectionActive = false)
    }

    companion object {
        /**
         * Calcula el resumen de constancia semanal y racha actual para un conjunto de hábitos y sus logs.
         * Criterio de racha: Un día se considera exitoso si se completó al menos 1 hábito del contador activo.
         * La racha calcula días consecutivos hacia atrás a partir de hoy (o desde ayer si hoy aún no se ha completado ningún hábito).
         */
        fun calculateWeeklySummary(
            habits: List<Habit>,
            logs: List<HabitLogEntity>,
            todayEpochDay: Long = DateUtils.currentEpochDay()
        ): WeeklyHabitSummary {
            if (habits.isEmpty()) {
                return WeeklyHabitSummary(hasHabits = false)
            }

            val habitIds = habits.map { it.id }.toSet()
            val totalHabitsCount = habits.size
            val completedTodayCount = habits.count { it.isCompletedToday }

            val activeLogs = logs.filter { it.habitId in habitIds }
            val logsByDate = activeLogs.groupBy { it.dateEpochDay }

            val weekEpochDays = DateUtils.getCurrentWeekEpochDays(todayEpochDay)
            val dayLabels = listOf("L", "M", "X", "J", "V", "S", "D")

            val daysProgress = weekEpochDays.mapIndexed { index, dayEpochDay ->
                val isToday = (dayEpochDay == todayEpochDay)
                val status = when {
                    dayEpochDay > todayEpochDay -> DayHabitStatus.FUTURE
                    else -> {
                        val countForDay = logsByDate[dayEpochDay]?.size ?: 0
                        when {
                            countForDay == 0 -> DayHabitStatus.NONE
                            countForDay >= totalHabitsCount -> DayHabitStatus.ALL_COMPLETED
                            else -> DayHabitStatus.PARTIAL
                        }
                    }
                }
                WeeklyDayProgress(
                    label = dayLabels[index],
                    status = status,
                    isToday = isToday
                )
            }

            var checkDay = todayEpochDay
            if (logsByDate[checkDay].isNullOrEmpty()) {
                checkDay = todayEpochDay - 1
            }
            var streak = 0
            while (!logsByDate[checkDay].isNullOrEmpty()) {
                streak++
                checkDay--
            }

            return WeeklyHabitSummary(
                days = daysProgress,
                currentStreakDays = streak,
                hasHabits = true,
                completedTodayCount = completedTodayCount,
                totalHabitsCount = totalHabitsCount
            )
        }
    }
}

class CounterViewModelFactory(
    private val getCountersUseCase: GetCountersUseCase,
    private val addCounterUseCase: AddCounterUseCase,
    private val updateCounterUseCase: UpdateCounterUseCase,
    private val deleteCounterUseCase: DeleteCounterUseCase,
    private val calculateSobrietyStatsUseCase: CalculateSobrietyStatsUseCase,
    private val recordRelapseUseCase: RecordRelapseUseCase,
    private val habitRepository: HabitRepository,
    private val relapseRepository: RelapseRepository,
    private val dailyRecordRepository: DailyRecordRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CounterViewModel::class.java)) {
            return CounterViewModel(
                getCountersUseCase,
                addCounterUseCase,
                updateCounterUseCase,
                deleteCounterUseCase,
                calculateSobrietyStatsUseCase,
                recordRelapseUseCase,
                habitRepository,
                relapseRepository,
                dailyRecordRepository,
                userPreferencesRepository
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
