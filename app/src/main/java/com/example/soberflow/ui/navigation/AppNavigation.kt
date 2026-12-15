package com.example.soberflow.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.soberflow.security.BiometricAuthStatus
import com.example.soberflow.ui.screens.counter.CounterViewModel
import com.example.soberflow.ui.screens.dashboard.DashboardViewModel
import com.example.soberflow.ui.screens.main.MainScreen
import com.example.soberflow.ui.screens.settings.SettingsScreen
import com.example.soberflow.ui.screens.settings.SettingsViewModel

/**
 * Contenedor principal de navegación de SoberFlow.
 * Enruta la pantalla principal MainScreen (HU-14) y la pantalla dedicada de Ajustes (HU-07).
 */
@Composable
fun AppNavigation(
    counterViewModel: CounterViewModel,
    dashboardViewModel: DashboardViewModel,
    settingsViewModel: SettingsViewModel,
    biometricAuthStatus: BiometricAuthStatus,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Counter.route
    ) {
        composable(Screen.Counter.route) {
            MainScreen(
                counterViewModel = counterViewModel,
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                }
            )
        }

        composable(Screen.Settings.route) {
            val settingsUiState by settingsViewModel.uiState.collectAsState()

            SettingsScreen(
                uiState = settingsUiState,
                biometricStatus = biometricAuthStatus,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onCurrencySelected = { currency ->
                    settingsViewModel.onCurrencySelected(currency)
                },
                onBiometricToggled = { enabled, status ->
                    settingsViewModel.onBiometricToggled(enabled, status)
                },
                onNotificationTimeSelected = { hour, minute ->
                    settingsViewModel.onNotificationTimeSelected(hour, minute)
                },
                onDarkThemeToggled = settingsViewModel::onDarkThemeToggled,
                onTimerStyleSelected = settingsViewModel::onTimerStyleSelected,
                onStatusMessageShown = {
                    settingsViewModel.onStatusMessageShown()
                }
            )
        }
    }
}
