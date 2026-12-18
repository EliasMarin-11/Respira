package com.example.soberflow

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.soberflow.data.local.AppDatabase
import com.example.soberflow.data.repository.CounterRepositoryImpl
import com.example.soberflow.data.repository.DailyRecordRepositoryImpl
import com.example.soberflow.data.repository.HabitRepositoryImpl
import com.example.soberflow.data.repository.RelapseRepositoryImpl
import com.example.soberflow.domain.usecase.AddCounterUseCase
import com.example.soberflow.domain.usecase.CalculateSobrietyStatsUseCase
import com.example.soberflow.domain.usecase.DeleteCounterUseCase
import com.example.soberflow.domain.usecase.GetCountersUseCase
import com.example.soberflow.domain.usecase.RecordRelapseUseCase
import com.example.soberflow.domain.usecase.UpdateCounterUseCase
import com.example.soberflow.security.BiometricAuthManager
import com.example.soberflow.security.BiometricAuthResult
import com.example.soberflow.security.BiometricAuthStatus
import com.example.soberflow.ui.navigation.AppNavigation
import com.example.soberflow.ui.screens.RelapseReflectionScreen
import com.example.soberflow.ui.screens.biometric.BiometricGateState
import com.example.soberflow.ui.screens.biometric.BiometricLockScreen
import com.example.soberflow.ui.screens.biometric.BiometricLockViewModel
import com.example.soberflow.ui.screens.biometric.BiometricLockViewModelFactory
import com.example.soberflow.ui.screens.counter.CounterViewModel
import com.example.soberflow.ui.screens.counter.CounterViewModelFactory
import com.example.soberflow.ui.screens.dashboard.DashboardViewModel
import com.example.soberflow.ui.screens.dashboard.DashboardViewModelFactory
import com.example.soberflow.ui.screens.onboarding.OnboardingScreen
import com.example.soberflow.ui.screens.onboarding.OnboardingViewModel
import com.example.soberflow.ui.screens.onboarding.OnboardingViewModelFactory
import com.example.soberflow.ui.screens.settings.SettingsViewModel
import com.example.soberflow.ui.screens.settings.SettingsViewModelFactory
import com.example.soberflow.ui.screens.splash.SplashScreen
import com.example.soberflow.ui.theme.EmeraldAccent
import com.example.soberflow.ui.theme.MyApplicationCloneTheme
import com.example.soberflow.worker.ReminderScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Actividad principal de Respira.
 * Gestiona el ciclo de vida, el portón biométrico (HU-08) y la navegación (TECH-02).
 */
class MainActivity : FragmentActivity() {

    private var isBiometricPromptActive = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val notificationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                scheduleDailyReminderForStoredTime()
            } else {
                ReminderScheduler.cancelDailyReminder(applicationContext)
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                scheduleDailyReminderForStoredTime()
            } else {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            scheduleDailyReminderForStoredTime()
        }

        // 1. Instancia del gestor biométrico nativo
        val biometricAuthManager = BiometricAuthManager(this)

        // 2. Base de datos Room y repositorios
        val database = AppDatabase.getDatabase(applicationContext)

        val counterRepository = CounterRepositoryImpl(database.counterDao())
        val dailyRecordRepository = DailyRecordRepositoryImpl(database.dailyRecordDao())
        val relapseRepository = RelapseRepositoryImpl(database.relapseDao())
        val habitRepository = HabitRepositoryImpl(database.habitDao())

        setContent {
            val respiraApp = application as? SoberFlowApp
                ?: error("La clase de aplicación no está configurada en AndroidManifest.xml")
            val userPreferences by respiraApp.userPreferencesRepository.userPreferencesFlow
                .collectAsState(initial = null)

            MyApplicationCloneTheme(
                darkTheme = userPreferences?.isDarkThemeEnabled ?: isSystemInDarkTheme()
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var isSplashFinished by remember { mutableStateOf(false) }

                    if (!isSplashFinished) {
                        SplashScreen(
                            onSplashFinished = {
                                isSplashFinished = true
                            }
                        )
                    } else {
                        val prefs = userPreferences
                        if (prefs == null) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = EmeraldAccent)
                            }
                        } else if (prefs.isFirstLaunch) {
                            val onboardingViewModel: OnboardingViewModel = viewModel(
                                factory = OnboardingViewModelFactory(
                                    counterRepository = counterRepository,
                                    habitRepository = habitRepository,
                                    userPreferencesRepository = respiraApp.userPreferencesRepository
                                )
                            )

                            val onboardingUiState by onboardingViewModel.uiState.collectAsState()

                            OnboardingScreen(
                                uiState = onboardingUiState,
                                onReasonChanged = onboardingViewModel::onReasonChanged,
                                onCounterNameChanged = onboardingViewModel::onCounterNameChanged,
                                onMonthlyCostChanged = onboardingViewModel::onMonthlyCostChanged,
                                onDailyMinutesChanged = onboardingViewModel::onDailyMinutesChanged,
                                onHabitToggled = onboardingViewModel::onHabitToggled,
                                onCustomHabitInputChanged = onboardingViewModel::onCustomHabitInputChanged,
                                onAddCustomHabit = onboardingViewModel::addCustomHabit,
                                onNextStep = onboardingViewModel::nextStep,
                                onPreviousStep = onboardingViewModel::previousStep,
                                onFinishOnboarding = onboardingViewModel::finishOnboarding
                            )
                        } else {
                            // 3. ViewModel de bloqueo biométrico (parámetro: preferencesRepository)
                            val biometricLockViewModel: BiometricLockViewModel = viewModel(
                                factory = BiometricLockViewModelFactory(
                                    preferencesRepository = respiraApp.userPreferencesRepository
                                )
                            )

                            val biometricState by biometricLockViewModel.state.collectAsState()
                            var isActivityResumed by remember {
                                mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
                            }
                            var shouldAuthenticateAutomatically by remember { mutableStateOf(true) }

                            DisposableEffect(biometricLockViewModel) {
                                val observer = LifecycleEventObserver { _, event ->
                                    when (event) {
                                        Lifecycle.Event.ON_RESUME -> isActivityResumed = true
                                        Lifecycle.Event.ON_STOP -> {
                                            isActivityResumed = false
                                            if (!isBiometricPromptActive) {
                                                shouldAuthenticateAutomatically = true
                                                biometricLockViewModel.lockIfEnabled()
                                            }
                                        }
                                        else -> Unit
                                    }
                                }
                                lifecycle.addObserver(observer)
                                onDispose { lifecycle.removeObserver(observer) }
                            }

                            // 4. ViewModel principal de Contadores y Recaídas
                            val counterViewModel: CounterViewModel = viewModel(
                                factory = CounterViewModelFactory(
                                    getCountersUseCase = GetCountersUseCase(counterRepository),
                                    addCounterUseCase = AddCounterUseCase(counterRepository),
                                    updateCounterUseCase = UpdateCounterUseCase(counterRepository),
                                    deleteCounterUseCase = DeleteCounterUseCase(counterRepository),
                                    calculateSobrietyStatsUseCase = CalculateSobrietyStatsUseCase(),
                                    recordRelapseUseCase = RecordRelapseUseCase(
                                        relapseRepository = relapseRepository,
                                        counterRepository = counterRepository
                                    ),
                                    habitRepository = habitRepository,
                                    relapseRepository = relapseRepository,
                                    dailyRecordRepository = dailyRecordRepository,
                                    userPreferencesRepository = respiraApp.userPreferencesRepository
                                )
                            )

                            // 5. ViewModel de Dashboard (HU-04)
                            val dashboardViewModel: DashboardViewModel = viewModel(
                                factory = DashboardViewModelFactory(
                                    counterRepository = counterRepository,
                                    relapseRepository = relapseRepository,
                                    userPreferencesRepository = respiraApp.userPreferencesRepository
                                )
                            )

                            // 6. ViewModel de Ajustes (parámetro: userPreferencesRepository)
                            val settingsViewModel: SettingsViewModel = viewModel(
                                factory = SettingsViewModelFactory(
                                    preferencesRepository = respiraApp.userPreferencesRepository,
                                    onNotificationTimeChanged = { hour, minute ->
                                        ReminderScheduler.scheduleDailyReminder(
                                            applicationContext,
                                            hour,
                                            minute
                                        )
                                    }
                                )
                            )

                            // 7. Control de flujo del portón biométrico
                            when (val state = biometricState) {

                                is BiometricGateState.Loading -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(color = EmeraldAccent)
                                    }
                                }

                                is BiometricGateState.Locked -> {
                                    LaunchedEffect(
                                        isActivityResumed,
                                        shouldAuthenticateAutomatically
                                    ) {
                                        if (
                                            isActivityResumed &&
                                            shouldAuthenticateAutomatically &&
                                            biometricAuthManager.canAuthenticate() ==
                                            BiometricAuthStatus.AVAILABLE
                                        ) {
                                            shouldAuthenticateAutomatically = false
                                            authenticateForUnlock(biometricAuthManager) { result ->
                                                biometricLockViewModel.onAuthResult(result)
                                            }
                                        }
                                    }

                                    BiometricLockScreen(
                                        errorMessage = state.errorMessage,
                                        onUnlockClick = {
                                            shouldAuthenticateAutomatically = false
                                            authenticateForUnlock(biometricAuthManager) { result ->
                                                biometricLockViewModel.onAuthResult(result)
                                            }
                                        }
                                    )
                                }

                                is BiometricGateState.Unlocked -> {
                                    val counterUiState by counterViewModel.uiState.collectAsState()

                                    Box(modifier = Modifier.fillMaxSize()) {
                                        // Carga la navegación principal con barra de pestañas inferior
                                        AppNavigation(
                                            counterViewModel = counterViewModel,
                                            dashboardViewModel = dashboardViewModel,
                                            settingsViewModel = settingsViewModel,
                                            biometricAuthStatus = biometricAuthManager.canAuthenticate()
                                        )

                                        if (counterUiState.isRelapseReflectionActive) {
                                            RelapseReflectionScreen(
                                                onRestartJourney = {
                                                    counterViewModel.restartJourney()
                                                },
                                                isDarkTheme = userPreferences?.isDarkThemeEnabled
                                                    ?: isSystemInDarkTheme()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun scheduleDailyReminderForStoredTime() {
        val preferencesRepository = (application as SoberFlowApp).userPreferencesRepository
        lifecycleScope.launch {
            val preferences = preferencesRepository.userPreferencesFlow.first()
            ReminderScheduler.scheduleDailyReminder(
                applicationContext,
                preferences.notificationHour,
                preferences.notificationMinute
            )
        }
    }

    private fun authenticateForUnlock(
        biometricAuthManager: BiometricAuthManager,
        onResult: (BiometricAuthResult) -> Unit
    ) {
        if (isBiometricPromptActive) return

        isBiometricPromptActive = true
        try {
            biometricAuthManager.authenticate(
                title = "Respira - Verificación Biométrica",
                subtitle = "Escanea tu huella dactilar para desbloquear la aplicación",
                negativeButtonText = "Cancelar",
                onResult = { result ->
                    isBiometricPromptActive = false
                    onResult(result)
                }
            )
        } catch (exception: RuntimeException) {
            isBiometricPromptActive = false
            throw exception
        }
    }
}
