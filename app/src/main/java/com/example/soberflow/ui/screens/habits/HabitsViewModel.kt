package com.example.soberflow.ui.screens.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.soberflow.domain.model.Habit
import com.example.soberflow.domain.model.toDomain
import com.example.soberflow.domain.repository.HabitRepository
import com.example.soberflow.domain.util.HabitCompletionUtils
import com.example.soberflow.util.DateUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HabitsUiState(
    val habits: List<Habit> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val progressFraction: Float = 0f,
    val isLoading: Boolean = false,
)

class HabitsViewModel(
    private val habitRepository: HabitRepository,
    currentEpochDayFlow: Flow<Long> = DateUtils.currentEpochDayFlow(),
) : ViewModel() {

    val uiState: StateFlow<HabitsUiState> = combine(
        habitRepository.getAllHabits(),
        habitRepository.getAllHabitLogs(),
        currentEpochDayFlow
    ) { entities, logs, todayEpochDay ->
        val completedTodayIds = HabitCompletionUtils.completedHabitIdsOn(
            logs = logs,
            dateEpochDay = todayEpochDay
        )
        val habitsList = entities.map { entity ->
            entity.toDomain(isCompletedToday = entity.id in completedTodayIds)
        }
        val completed = habitsList.count { it.isCompletedToday }
        val total = habitsList.size
        val fraction = if (total > 0) completed.toFloat() / total.toFloat() else 0f

        HabitsUiState(
            habits = habitsList,
            completedCount = completed,
            totalCount = total,
            progressFraction = fraction,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitsUiState(isLoading = true),
    )

    fun onHabitCheckedChange(habitId: Long, currentStatus: Boolean) {
        viewModelScope.launch {
            habitRepository.toggleHabitCompletion(habitId, currentStatus)
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            habitRepository.deleteHabit(habitId)
        }
    }
}

class HabitsViewModelFactory(
    private val habitRepository: HabitRepository,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HabitsViewModel::class.java)) {
            return HabitsViewModel(habitRepository) as T
        }
        throw IllegalArgumentException("Clase ViewModel desconocida: ${modelClass.name}")
    }
}
