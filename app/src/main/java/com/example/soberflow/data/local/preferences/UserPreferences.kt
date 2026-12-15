package com.example.soberflow.data.local.preferences

import com.example.soberflow.domain.model.TimerStyle

data class UserPreferences(
    val currency: CurrencySymbol = CurrencySymbol.EUR,
    val isBiometricEnabled: Boolean = false,
    val notificationHour: Int = 21,
    val notificationMinute: Int = 0,
    val isDarkThemeEnabled: Boolean? = null,
    val isFirstLaunch: Boolean = true,
    val selectedCounterId: Long? = null,
    val timerStyle: TimerStyle = TimerStyle.DIGITAL_STANDARD
)
