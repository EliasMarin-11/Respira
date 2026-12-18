package com.example.soberflow.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.soberflow.ui.theme.BackgroundLight
import com.example.soberflow.ui.theme.EmeraldAccent
import com.example.soberflow.ui.theme.TextPrimary
import com.example.soberflow.ui.theme.TextSecondary

data class BottomNavItem(
    val title: String,
    val icon: ImageVector
)

/**
 * Barra inferior de navegación refactorizada para HU-14 con 3 pestañas fijas:
 * 0. Inicio / Contador
 * 1. Hábitos
 * 2. Calendario
 */
@Composable
fun BottomNavigationBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        BottomNavItem("Inicio", Icons.Default.CheckCircle),
        BottomNavItem("Hábitos", Icons.Default.FitnessCenter),
        BottomNavItem("Calendario", Icons.Default.CalendarToday)
    )

    NavigationBar(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        items.forEachIndexed { index, item ->
            val selected = selectedTab == index

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = { Text(text = item.title) },
                selected = selected,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = EmeraldAccent,
                    selectedTextColor = EmeraldAccent,
                    indicatorColor = BackgroundLight,
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                ),
                onClick = {
                    onTabSelected(index)
                }
            )
        }
    }
}
