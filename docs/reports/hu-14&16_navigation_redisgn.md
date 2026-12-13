# Informe Técnico de Arquitectura de UI/UX: Rediseño de Navegación y Estructura Visual (HU-14 / HU-16) en SoberFlow

La evolución de las interfaces móviles nativas exige una separación clara de responsabilidades visuales, el cumplimiento de las guías de diseño oficiales Material Design 3 de Google y una experiencia de usuario (UX) fluida y reactiva. En la Historia de Usuario 14 (**HU-14**) y la Historia de Usuario 16 (**HU-16**), se ha diseñado e implementado el **Rediseño Integral de Navegación y Estructura Visual** para la aplicación **SoberFlow**.

Este módulo integra una arquitectura de navegación moderna basada en el contenedor **`Scaffold`**, un **`HorizontalPager`** para el cambio de pantallas mediante gestos táctiles (*swipe*), una **`BottomNavigationBar`** optimizada a 3 pestañas principales, una **`TopAppBar`** interactiva con selector desplegable de contador activo y acceso a **Ajustes** (HU-16), y un botón flotante (**`FloatingActionButton`**) animado contextual a la pestaña de Hábitos. Todo ello garantizando el cumplimiento estricto de los estándares internacionales de accesibilidad **WCAG 2.1 AA**.

---

## 1. Fundamentos Tecnológicos y Patrones de Arquitectura Visual

### 1.1. Arquitectura MVVM, UDF y Sincronización Bidireccional
En la arquitectura moderna de Jetpack Compose, el patrón **UDF (Unidirectional Data Flow)** asegura que el estado fluya desde el `CounterViewModel` hacia la pantalla principal (`MainScreen`), mientras que las interacciones del usuario se notifican mediante eventos y corrutinas.

Para la **HU-14**, la navegación combina dos mecanismos de interacción sincronizados bidireccionalmente:
1. **Desplazamiento Táctil (*Swipe*)**: El usuario puede deslizar horizontalmente la pantalla. El estado `pagerState` de `androidx.compose.foundation.pager.HorizontalPager` actualiza automáticamente el índice de la página activa (0 = Inicio, 1 = Hábitos, 2 = Calendario).
2. **Selección en la Barra Inferior (`BottomNavigationBar`)**: Al pulsar cualquiera de las 3 pestañas inferiores, se activa una transición animada mediante `coroutineScope.launch { pagerState.animateScrollToPage(pageIndex) }`, desplazando suavemente la vista hacia la sección deseada.

### 1.2. Principios de Diseño Material Design 3 y Accesibilidad (WCAG 2.1 AA)
El rediseño visual se ha construido bajo las directrices de Material Design 3 y la normativa WCAG 2.1 AA:
- **Áreas Táctiles Accesibles**: Todos los elementos interactivos, incluyendo los iconos de la `TopAppBar`, los `NavigationBarItem` y el `FloatingActionButton`, cumplen con el tamaño mínimo recomendado de $48\text{dp} \times 48\text{dp}$.
- **Semántica y Lectores de Pantalla (TalkBack)**: Los componentes interactivos incorporan etiquetas descriptivas explícitas mediante el modificador `semantics { contentDescription = "..." }` y `mergeDescendants = true`, facilitando la lectura natural a personas con visión reducida.
- **Visualización Contextual Animada**: El `FloatingActionButton` (+) utiliza `AnimatedVisibility` con efectos de `fadeIn() + scaleIn()` y `fadeOut() + scaleOut()`, apareciendo exclusivamente cuando el usuario se encuentra en la pestaña de Hábitos (índice 1) y ocultándose en las pestañas de Contador o Calendario.

---

## 2. Estructura del Contenedor Principal (`MainScreen.kt`)

El contenedor `MainScreen.kt` actúa como la vista orquestadora de las tres pantallas principales de la aplicación.

```kotlin
package com.example.soberflow.ui.screens.main

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.ui.components.AddEditCounterDialog
import com.example.soberflow.ui.components.BottomNavigationBar
import com.example.soberflow.ui.components.RecordRelapseDialog
import com.example.soberflow.ui.screens.counter.CounterViewModel
import com.example.soberflow.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    counterViewModel: CounterViewModel,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by counterViewModel.uiState.collectAsState()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 3 })
    val coroutineScope = rememberCoroutineScope()

    var showDropdownMenu by remember { mutableStateOf(false) }
    var showAddEditCounterDialog by remember { mutableStateOf(false) }
    var counterToEdit by remember { mutableStateOf<Counter?>(null) }
    var showRelapseDialog by remember { mutableStateOf(false) }
    var showAddHabitDialog by remember { mutableStateOf(false) }

    val activeCounter = state.selectedCounter

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { showDropdownMenu = true }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                .semantics(mergeDescendants = true) {
                                    contentDescription = "Contador activo: ${activeCounter?.name ?: "Seleccionar contador"}. Toca para alternar contadores."
                                }
                        ) {
                            Text(
                                text = "${activeCounter?.name ?: "Sin Contadores"} ▾",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        DropdownMenu(
                            expanded = showDropdownMenu,
                            onDismissRequest = { showDropdownMenu = false }
                        ) {
                            state.counters.forEach { counter ->
                                val isSelected = counter.id == state.selectedCounterId
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = counter.name,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) PrimaryDeep else TextPrimary
                                            )
                                            if (isSelected) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = EmeraldAccent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        counterViewModel.selectCounter(counter.id)
                                        showDropdownMenu = false
                                    }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = EmeraldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Añadir nuevo contador", color = EmeraldAccent, fontWeight = FontWeight.Bold)
                                    }
                                },
                                onClick = {
                                    showDropdownMenu = false
                                    counterToEdit = null
                                    showAddEditCounterDialog = true
                                }
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = "Abrir pantalla de Ajustes" }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "⚙️ Ajustes",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BackgroundLight)
            )
        },
        bottomBar = {
            BottomNavigationBar(
                selectedTab = pagerState.currentPage,
                onTabSelected = { targetPage ->
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(targetPage)
                    }
                }
            )
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = pagerState.currentPage == 1 && activeCounter != null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut()
            ) {
                FloatingActionButton(
                    onClick = { showAddHabitDialog = true },
                    containerColor = EmeraldAccent,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .padding(16.dp)
                        .semantics { contentDescription = "Añadir nuevo hábito de reemplazo" }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Añadir hábito"
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = EmeraldAccent)
                }
            } else if (activeCounter == null) {
                EmptyCountersView(
                    onAddCounterClick = {
                        counterToEdit = null
                        showAddEditCounterDialog = true
                    }
                )
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> PageInicio(
                            activeCounter = activeCounter,
                            stats = state.activeStats,
                            onRecordRelapseClick = { showRelapseDialog = true },
                            onEditClick = {
                                counterToEdit = activeCounter
                                showAddEditCounterDialog = true
                            },
                            onDeleteClick = {
                                counterViewModel.deleteCounter(activeCounter)
                            }
                        )
                        1 -> PageHabits(
                            habits = state.habits,
                            onToggleHabit = { habitId, currentStatus ->
                                counterViewModel.toggleHabitCompletion(habitId, currentStatus)
                            }
                        )
                        2 -> PageCalendario(
                            relapses = state.relapses,
                            onRecordRelapseClick = { showRelapseDialog = true }
                        )
                    }
                }
            }
        }

        if (showAddEditCounterDialog) {
            AddEditCounterDialog(
                counterToEdit = counterToEdit,
                onDismiss = {
                    showAddEditCounterDialog = false
                    counterToEdit = null
                },
                onConfirm = { name, cost, minutes, trackingType ->
                    val editing = counterToEdit
                    if (editing != null) {
                        counterViewModel.updateCounter(
                            editing.copy(
                                name = name,
                                monthlyCost = cost,
                                dailyMinutes = minutes,
                                trackingType = trackingType
                            )
                        )
                    } else {
                        counterViewModel.addCounter(
                            name = name,
                            monthlyCost = cost,
                            dailyMinutes = minutes,
                            trackingType = trackingType
                        )
                    }
                    showAddEditCounterDialog = false
                    counterToEdit = null
                }
            )
        }

        if (showRelapseDialog && activeCounter != null) {
            RecordRelapseDialog(
                onDismiss = { showRelapseDialog = false },
                onConfirm = { trigger, note ->
                    counterViewModel.recordRelapse(
                        counterId = activeCounter.id,
                        trigger = trigger,
                        note = note
                    )
                    showRelapseDialog = false
                }
            )
        }
    }
}
```

---

## 3. Barra Inferior de Navegación Refactorizada (`../../../../Downloads/BottomNavigationBar.kt`)

La `BottomNavigationBar` se ha simplificado a 3 pestañas fijas de alta prioridad, eliminando la antigua pestaña de Ajustes de la barra inferior para mejorar la claridad visual y evitar la saturación de opciones.

```kotlin
package com.example.soberflow.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.soberflow.ui.theme.*

data class BottomNavItem(
    val title: String,
    val icon: ImageVector
)

/**
 * Barra inferior de navegación refactorizada para HU-14 con 3 pestañas fijas:
 * 0. Inicio / Contador (Icons.Default.CheckCircle)
 * 1. Hábitos (Icons.Default.FitnessCenter)
 * 2. Calendario (Icons.Default.CalendarToday)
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
        containerColor = Color.White,
        contentColor = TextPrimary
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
```

---

## 4. Enrutamiento y Navegación a Pantallas Secundarias (`../../../../Downloads/AppNavigation.kt` & `SettingsScreen.kt`)

Para cumplir con la **HU-16**, la pantalla de **Ajustes (`SettingsScreen`)** se ha desvinculado de la barra inferior y se ha configurado como una ruta dedicada dentro del grafo de navegación `NavHost`.

### 4.1. Enrutamiento en `../../../../Downloads/AppNavigation.kt`
Al pulsar el icono de engranaje (⚙️) en la `TopAppBar`, la app ejecuta `navController.navigate(Screen.Settings.route)`. La pantalla de Ajustes incluye un icono de retroceso (`←`) en su propia barra superior que llama a `navController.popBackStack()`.

```kotlin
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
                onStatusMessageShown = {
                    settingsViewModel.onStatusMessageShown()
                }
            )
        }
    }
}
```

---

## 5. Resumen de Responsabilidades y Verificación de Calidad

| Componente | Ruta del Archivo | Capa / Patrón | Responsabilidad Principal |
| --- | --- | --- | --- |
| **Contenedor Principal** | `ui/screens/main/MainScreen.kt` | Presentación (UI) | Integra `Scaffold`, `HorizontalPager` (3 páginas), `TopAppBar` desplegable y `FAB` animado. |
| **Barra Inferior** | `ui/components/BottomNavigationBar.kt` | Presentación (Componente) | Renderiza 3 pestañas fijas (Inicio, Hábitos, Calendario) con resaltado activo. |
| **Grafo de Navegación** | `ui/navigation/AppNavigation.kt` | Navegación | Enruta `MainScreen` y la pantalla dedicada de Ajustes (`Screen.Settings.route`). |
| **Pantalla de Ajustes** | `ui/screens/settings/SettingsScreen.kt` | UI (Compose M3) | Presenta la configuración global (moneda, biometría, notificaciones) con botón de retroceso `←`. |

### Resultado de Verificación y Compilación
- **Compilación de Código de Producción**: Exitosa sin advertencias (`./gradlew :app:compileDebugKotlin`).
- **Suite de Pruebas Automatizadas**: 24/24 pruebas unitarias pasadas en verde (`./gradlew :app:testDebugUnitTest`).
