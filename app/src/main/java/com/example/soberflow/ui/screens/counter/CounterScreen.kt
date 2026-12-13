package com.example.soberflow.ui.screens.counter

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.soberflow.ui.screens.main.MainScreen

/**
 * Pantalla principal del contador.
 * Delega a MainScreen para la estructura paginada con TopBar, BottomBar y Pager (HU-14).
 */
@Composable
fun CounterScreen(
    viewModel: CounterViewModel,
    onNavigateToSettings: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    MainScreen(
        counterViewModel = viewModel,
        onNavigateToSettings = onNavigateToSettings,
        modifier = modifier
    )
}
