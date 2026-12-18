package com.example.soberflow.ui.screens.counter

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.lifecycle.viewModelScope
import com.example.soberflow.data.local.entity.HabitEntity
import com.example.soberflow.data.local.entity.HabitLogEntity
import com.example.soberflow.data.local.preferences.CurrencySymbol
import com.example.soberflow.data.local.preferences.UserPreferencesRepository
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.DailyRecord
import com.example.soberflow.domain.model.DailyRecordStatus
import com.example.soberflow.domain.model.Relapse
import com.example.soberflow.domain.repository.CounterRepository
import com.example.soberflow.domain.repository.DailyRecordRepository
import com.example.soberflow.domain.repository.HabitRepository
import com.example.soberflow.domain.repository.RelapseRepository
import com.example.soberflow.domain.usecase.AddCounterUseCase
import com.example.soberflow.domain.usecase.CalculateSobrietyStatsUseCase
import com.example.soberflow.domain.usecase.DeleteCounterUseCase
import com.example.soberflow.domain.usecase.GetCountersUseCase
import com.example.soberflow.domain.usecase.RecordRelapseUseCase
import com.example.soberflow.domain.usecase.UpdateCounterUseCase
import com.example.soberflow.util.MainDispatcherRule
import com.example.soberflow.util.DateUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class CounterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @get:Rule
    val tempFolder = TemporaryFolder()
    private val viewModels = mutableListOf<CounterViewModel>()

    @After
    fun cancelViewModelScopes() {
        viewModels.forEach { it.viewModelScope.cancel() }
    }

    private class FakeCounterRepository : CounterRepository {
        val countersFlow = MutableStateFlow<List<Counter>>(emptyList())
        override fun getAllCounters(): Flow<List<Counter>> = countersFlow
        override suspend fun getCounterById(id: Long): Counter? = countersFlow.value.find { it.id == id }
        override suspend fun insertCounter(counter: Counter): Long {
            val id = (countersFlow.value.size + 1).toLong()
            countersFlow.value = countersFlow.value + counter.copy(id = id)
            return id
        }
        override suspend fun updateCounter(counter: Counter) {
            countersFlow.value = countersFlow.value.map { if (it.id == counter.id) counter else it }
        }
        override suspend fun deleteCounter(counter: Counter) {
            countersFlow.value = countersFlow.value.filter { it.id != counter.id }
        }
    }

    private class FakeHabitRepository : HabitRepository {
        val habitsFlow = MutableStateFlow<List<HabitEntity>>(emptyList())
        val logsFlow = MutableStateFlow<List<HabitLogEntity>>(emptyList())
        val deletedHabitIds = mutableListOf<Long>()
        override fun getAllHabits(): Flow<List<HabitEntity>> = habitsFlow
        override fun getHabitsByCounter(counterId: Long): Flow<List<HabitEntity>> = habitsFlow
        override fun getHabitLogsByCounter(counterId: Long): Flow<List<HabitLogEntity>> = logsFlow
        override fun getAllHabitLogs(): Flow<List<HabitLogEntity>> = logsFlow
        override suspend fun toggleHabitCompletion(habitId: Long, currentStatus: Boolean, dateEpochDay: Long) {}
        override suspend fun insertHabit(habit: HabitEntity): Long = 1L
        override suspend fun deleteHabit(habitId: Long) {
            deletedHabitIds.add(habitId)
            habitsFlow.value = habitsFlow.value.filter { it.id != habitId }
        }
    }

    private class FakeRelapseRepository : RelapseRepository {
        val relapsesFlow = MutableStateFlow<List<Relapse>>(emptyList())
        override fun getRelapsesByCounter(counterId: Long): Flow<List<Relapse>> = relapsesFlow
        override fun getAllRelapses(): Flow<List<Relapse>> = relapsesFlow
        override suspend fun insertRelapse(relapse: Relapse): Long = 1L
    }

    private class FakeDailyRecordRepository : DailyRecordRepository {
        val recordsFlow = MutableStateFlow<List<DailyRecord>>(emptyList())
        override fun getRecordsByCounter(counterId: Long): Flow<List<DailyRecord>> = recordsFlow
        override suspend fun saveRecords(records: List<DailyRecord>) {
            recordsFlow.value = (recordsFlow.value + records).associateBy { it.dateEpochDay }
                .values
                .sortedBy { it.dateEpochDay }
        }
    }

    private fun createPreferencesRepository(scope: CoroutineScope): UserPreferencesRepository {
        val testFile = tempFolder.newFile("test_prefs_${System.nanoTime()}.preferences_pb")
        val dataStore = PreferenceDataStoreFactory.create(
            scope = scope,
            produceFile = { testFile }
        )
        return UserPreferencesRepository(dataStore)
    }

    @Test
    fun initialStateSelectsFirstCounterByDefault() = runTest {
        val counterRepo = FakeCounterRepository()
        val habitRepo = FakeHabitRepository()
        val relapseRepo = FakeRelapseRepository()
        val dailyRecordRepo = FakeDailyRecordRepository()
        val prefsRepo = createPreferencesRepository(backgroundScope)

        counterRepo.countersFlow.value = listOf(
            Counter(id = 1, name = "Alcohol", startDate = System.currentTimeMillis() - 86400000),
            Counter(id = 2, name = "Tabaco", startDate = System.currentTimeMillis() - 86400000)
        )

        val now = System.currentTimeMillis()

        val viewModel = CounterViewModel(
            getCountersUseCase = GetCountersUseCase(counterRepo),
            addCounterUseCase = AddCounterUseCase(counterRepo),
            updateCounterUseCase = UpdateCounterUseCase(counterRepo),
            deleteCounterUseCase = DeleteCounterUseCase(counterRepo),
            calculateSobrietyStatsUseCase = CalculateSobrietyStatsUseCase(),
            recordRelapseUseCase = RecordRelapseUseCase(relapseRepo, counterRepo),
            habitRepository = habitRepo,
            relapseRepository = relapseRepo,
            dailyRecordRepository = dailyRecordRepo,
            userPreferencesRepository = prefsRepo,
            tickerFlow = flowOf(now)
        )
        viewModels += viewModel

        val state = viewModel.uiState.first { !it.isLoading }

        assertFalse(state.isLoading)
        assertEquals(2, state.counters.size)
        assertEquals(1L, state.selectedCounterId)
        assertNotNull(state.selectedCounter)
        assertEquals("Alcohol", state.selectedCounter?.name)
    }

    @Test
    fun persistsPastDaysAndCalculatesStreaksWithoutResettingCounterStart() = runTest {
        val counterRepo = FakeCounterRepository()
        val habitRepo = FakeHabitRepository()
        val relapseRepo = FakeRelapseRepository()
        val dailyRecordRepo = FakeDailyRecordRepository()
        val prefsRepo = createPreferencesRepository(backgroundScope)
        val startDate = localDate(2025, Calendar.MAY, 10, 9)
        val relapseDate = localDate(2025, Calendar.MAY, 12, 12)
        val now = localDate(2025, Calendar.MAY, 15, 12)
        counterRepo.countersFlow.value = listOf(
            Counter(id = 1, name = "Alcohol", startDate = startDate)
        )
        relapseRepo.relapsesFlow.value = listOf(
            Relapse(
                id = 1,
                counterId = 1,
                timestamp = relapseDate,
                trigger = "Estrés",
                note = ""
            )
        )

        val viewModel = CounterViewModel(
            getCountersUseCase = GetCountersUseCase(counterRepo),
            addCounterUseCase = AddCounterUseCase(counterRepo),
            updateCounterUseCase = UpdateCounterUseCase(counterRepo),
            deleteCounterUseCase = DeleteCounterUseCase(counterRepo),
            calculateSobrietyStatsUseCase = CalculateSobrietyStatsUseCase(),
            recordRelapseUseCase = RecordRelapseUseCase(relapseRepo, counterRepo),
            habitRepository = habitRepo,
            relapseRepository = relapseRepo,
            dailyRecordRepository = dailyRecordRepo,
            userPreferencesRepository = prefsRepo,
            tickerFlow = flowOf(now)
        )
        viewModels += viewModel

        val state = viewModel.uiState.first { it.dailyRecords.size == 5 }

        assertEquals(
            DailyRecordStatus.HAS_RELAPSE,
            state.dailyRecords.single {
                it.dateEpochDay == DateUtils.currentEpochDay(relapseDate)
            }.status
        )
        assertEquals(2L, state.currentStreakDays)
        assertEquals(2L, state.bestStreakDays)

        viewModel.restartJourney()
        assertEquals(startDate, counterRepo.countersFlow.value.single().startDate)
    }

    @Test
    fun currencyPreferenceChangesAreReflectedInCounterState() = runTest {
        val counterRepo = FakeCounterRepository()
        val habitRepo = FakeHabitRepository()
        val relapseRepo = FakeRelapseRepository()
        val dailyRecordRepo = FakeDailyRecordRepository()
        val prefsRepo = createPreferencesRepository(backgroundScope)

        val viewModel = CounterViewModel(
            getCountersUseCase = GetCountersUseCase(counterRepo),
            addCounterUseCase = AddCounterUseCase(counterRepo),
            updateCounterUseCase = UpdateCounterUseCase(counterRepo),
            deleteCounterUseCase = DeleteCounterUseCase(counterRepo),
            calculateSobrietyStatsUseCase = CalculateSobrietyStatsUseCase(),
            recordRelapseUseCase = RecordRelapseUseCase(relapseRepo, counterRepo),
            habitRepository = habitRepo,
            relapseRepository = relapseRepo,
            dailyRecordRepository = dailyRecordRepo,
            userPreferencesRepository = prefsRepo,
            tickerFlow = flowOf(System.currentTimeMillis())
        )
        viewModels += viewModel

        viewModel.uiState.first { !it.isLoading }
        prefsRepo.updateCurrency(CurrencySymbol.GBP)

        val updatedState = viewModel.uiState.first { it.currency == CurrencySymbol.GBP }
        assertEquals(CurrencySymbol.GBP, updatedState.currency)
    }

    @Test
    fun selectCounterUpdatesSelectedCounterIdAndPersistsInPreferences() = runTest {
        val counterRepo = FakeCounterRepository()
        val habitRepo = FakeHabitRepository()
        val relapseRepo = FakeRelapseRepository()
        val dailyRecordRepo = FakeDailyRecordRepository()
        val prefsRepo = createPreferencesRepository(backgroundScope)

        counterRepo.countersFlow.value = listOf(
            Counter(id = 1, name = "Alcohol", startDate = System.currentTimeMillis()),
            Counter(id = 2, name = "Tabaco", startDate = System.currentTimeMillis())
        )

        val now = System.currentTimeMillis()

        val viewModel = CounterViewModel(
            getCountersUseCase = GetCountersUseCase(counterRepo),
            addCounterUseCase = AddCounterUseCase(counterRepo),
            updateCounterUseCase = UpdateCounterUseCase(counterRepo),
            deleteCounterUseCase = DeleteCounterUseCase(counterRepo),
            calculateSobrietyStatsUseCase = CalculateSobrietyStatsUseCase(),
            recordRelapseUseCase = RecordRelapseUseCase(relapseRepo, counterRepo),
            habitRepository = habitRepo,
            relapseRepository = relapseRepo,
            dailyRecordRepository = dailyRecordRepo,
            userPreferencesRepository = prefsRepo,
            tickerFlow = flowOf(now)
        )
        viewModels += viewModel

        viewModel.uiState.first { !it.isLoading }

        viewModel.selectCounter(2L)

        val updatedState = viewModel.uiState.first { it.selectedCounterId == 2L }
        assertEquals("Tabaco", updatedState.selectedCounter?.name)
    }

    @Test
    fun selectTabUpdatesSelectedTabIndex() = runTest {
        val counterRepo = FakeCounterRepository()
        val habitRepo = FakeHabitRepository()
        val relapseRepo = FakeRelapseRepository()
        val dailyRecordRepo = FakeDailyRecordRepository()
        val prefsRepo = createPreferencesRepository(backgroundScope)

        val now = System.currentTimeMillis()

        val viewModel = CounterViewModel(
            getCountersUseCase = GetCountersUseCase(counterRepo),
            addCounterUseCase = AddCounterUseCase(counterRepo),
            updateCounterUseCase = UpdateCounterUseCase(counterRepo),
            deleteCounterUseCase = DeleteCounterUseCase(counterRepo),
            calculateSobrietyStatsUseCase = CalculateSobrietyStatsUseCase(),
            recordRelapseUseCase = RecordRelapseUseCase(relapseRepo, counterRepo),
            habitRepository = habitRepo,
            relapseRepository = relapseRepo,
            dailyRecordRepository = dailyRecordRepo,
            userPreferencesRepository = prefsRepo,
            tickerFlow = flowOf(now)
        )
        viewModels += viewModel

        viewModel.selectTab(1)
        assertEquals(1, viewModel.uiState.value.selectedTab)

        viewModel.selectTab(2)
        assertEquals(2, viewModel.uiState.value.selectedTab)
    }

    @Test
    fun deleteHabitCallsRepositoryToDelete() = runTest {
        val counterRepo = FakeCounterRepository()
        val habitRepo = FakeHabitRepository()
        val relapseRepo = FakeRelapseRepository()
        val dailyRecordRepo = FakeDailyRecordRepository()
        val prefsRepo = createPreferencesRepository(backgroundScope)

        habitRepo.habitsFlow.value = listOf(
            HabitEntity(id = 10L, counterId = 1L, title = "Ejercicio", description = "", frequencyDays = "1,2,3", isCompletedToday = false, streakDays = 0)
        )

        val now = System.currentTimeMillis()

        val viewModel = CounterViewModel(
            getCountersUseCase = GetCountersUseCase(counterRepo),
            addCounterUseCase = AddCounterUseCase(counterRepo),
            updateCounterUseCase = UpdateCounterUseCase(counterRepo),
            deleteCounterUseCase = DeleteCounterUseCase(counterRepo),
            calculateSobrietyStatsUseCase = CalculateSobrietyStatsUseCase(),
            recordRelapseUseCase = RecordRelapseUseCase(relapseRepo, counterRepo),
            habitRepository = habitRepo,
            relapseRepository = relapseRepo,
            dailyRecordRepository = dailyRecordRepo,
            userPreferencesRepository = prefsRepo,
            tickerFlow = flowOf(now)
        )
        viewModels += viewModel

        viewModel.deleteHabit(10L)
        assertEquals(listOf(10L), habitRepo.deletedHabitIds)
    }

    @Test
    fun updateCounterPreservesOriginalNameWhenEditing() = runTest {
        val counterRepo = FakeCounterRepository()
        val habitRepo = FakeHabitRepository()
        val relapseRepo = FakeRelapseRepository()
        val dailyRecordRepo = FakeDailyRecordRepository()
        val prefsRepo = createPreferencesRepository(backgroundScope)

        val originalStartDate = System.currentTimeMillis() - 86400000L
        counterRepo.countersFlow.value = listOf(
            Counter(
                id = 1L,
                name = "Alcohol",
                startDate = originalStartDate,
                monthlyCost = 50.0,
                dailyMinutes = 20
            )
        )

        val now = System.currentTimeMillis()

        val viewModel = CounterViewModel(
            getCountersUseCase = GetCountersUseCase(counterRepo),
            addCounterUseCase = AddCounterUseCase(counterRepo),
            updateCounterUseCase = UpdateCounterUseCase(counterRepo),
            deleteCounterUseCase = DeleteCounterUseCase(counterRepo),
            calculateSobrietyStatsUseCase = CalculateSobrietyStatsUseCase(),
            recordRelapseUseCase = RecordRelapseUseCase(relapseRepo, counterRepo),
            habitRepository = habitRepo,
            relapseRepository = relapseRepo,
            dailyRecordRepository = dailyRecordRepo,
            userPreferencesRepository = prefsRepo,
            tickerFlow = flowOf(now)
        )
        viewModels += viewModel

        viewModel.uiState.first { !it.isLoading }

        val newStartDate = System.currentTimeMillis() - 172800000L
        val updateAttempt = Counter(
            id = 1L,
            name = "IntentoDeCambiarNombre",
            startDate = newStartDate,
            monthlyCost = 150.0,
            dailyMinutes = 60
        )

        viewModel.updateCounter(updateAttempt)

        val updatedCounter = counterRepo.getCounterById(1L)
        assertNotNull(updatedCounter)
        assertEquals("Alcohol", updatedCounter?.name)
        assertEquals(newStartDate, updatedCounter?.startDate)
        assertEquals(150.0, updatedCounter?.monthlyCost ?: 0.0, 0.01)
        assertEquals(60, updatedCounter?.dailyMinutes)
    }

    private fun localDate(year: Int, month: Int, day: Int, hour: Int): Long =
        Calendar.getInstance().apply {
            set(year, month, day, hour, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
}
