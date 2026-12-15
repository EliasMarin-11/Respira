package com.example.soberflow.ui.screens.settings

import com.example.soberflow.data.local.preferences.CurrencySymbol
import com.example.soberflow.domain.model.TimerStyle

data class SettingsUiState(
    val currency: CurrencySymbol = CurrencySymbol.EUR,
    val isBiometricEnabled: Boolean = false,
    val notificationHour: Int = 21,
    val notificationMinute: Int = 0,
    val isDarkThemeEnabled: Boolean? = null,
    val timerStyle: TimerStyle = TimerStyle.DIGITAL_STANDARD,
    val isLoading: Boolean = true,
    val statusMessage: String? = null
)
