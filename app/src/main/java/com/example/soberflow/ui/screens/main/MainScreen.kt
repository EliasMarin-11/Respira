package com.example.soberflow.ui.screens.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import com.example.soberflow.util.Formatters
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soberflow.data.local.preferences.CurrencySymbol
import com.example.soberflow.domain.model.CalendarDayInfo
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.DailyRecord
import com.example.soberflow.domain.model.Habit
import com.example.soberflow.domain.model.Relapse
import com.example.soberflow.domain.model.SobrietyStats
import com.example.soberflow.domain.model.WeeklyHabitSummary
import com.example.soberflow.domain.util.CalendarMonthUtils
import com.example.soberflow.ui.components.AddEditCounterDialog
import com.example.soberflow.ui.components.SoberFlowTextField
import com.example.soberflow.ui.components.BottomNavigationBar
import com.example.soberflow.ui.components.EmptyStateLock
import com.example.soberflow.ui.components.HabitItem
import com.example.soberflow.ui.components.HabitProgressBar
import com.example.soberflow.ui.components.RecordRelapseDialog
import com.example.soberflow.ui.components.SobrietyProgressCard
import com.example.soberflow.ui.components.WeeklyHabitsCard
import com.example.soberflow.ui.screens.counter.CounterViewModel
import com.example.soberflow.ui.theme.BackgroundLight
import com.example.soberflow.ui.theme.EmeraldAccent
import com.example.soberflow.ui.theme.MintaContainer
import com.example.soberflow.ui.theme.PrimaryDeep
import com.example.soberflow.ui.theme.SurfaceBorder
import com.example.soberflow.ui.theme.TextPrimary
import com.example.soberflow.ui.theme.TextSecondary
import com.example.soberflow.util.DateUtils
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Contenedor principal refactorizado para HU-14 y HU-15:
 * Integra Scaffold con TopBar interactiva, HorizontalPager de 3 páginas (Inicio, Hábitos, Calendario),
 * BottomNavigationBar sincronizada bidireccionalmente, vista de calendario mensual interactiva con grid de 7 columnas,
 * tarjeta resumen de rachas (Racha Actual y Mejor Racha) y FAB flotante animado para la pestaña Hábitos.
 */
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
    var counterToDelete by remember { mutableStateOf<Counter?>(null) }
    var showRelapseDialog by remember { mutableStateOf(false) }
    var showAddHabitDialog by remember { mutableStateOf(false) }

    val activeCounter = state.selectedCounter

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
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
                                text = activeCounter?.name ?: "Sin Contadores",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = showDropdownMenu,
                            onDismissRequest = { showDropdownMenu = false },
                            modifier = Modifier.widthIn(min = 260.dp),
                            shape = RoundedCornerShape(16.dp),
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            tonalElevation = 3.dp,
                            shadowElevation = 8.dp
                        ) {
                            state.counters.forEach { counter ->
                                val isSelected = counter.id == state.selectedCounterId
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = counter.name,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                            if (isSelected) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (isSelected) Icons.Default.AccessTime else Icons.Default.Refresh,
                                            contentDescription = null,
                                            tint = if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            }
                                        )
                                    },
                                    modifier = if (isSelected) {
                                        Modifier
                                            .padding(horizontal = 8.dp)
                                            .background(
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                    } else {
                                        Modifier.padding(horizontal = 8.dp)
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
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "Añadir nuevo contador",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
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
            } else {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    when (page) {
                        0 -> {
                            if (activeCounter == null) {
                                EmptyCountersView(
                                    onAddCounterClick = {
                                        counterToEdit = null
                                        showAddEditCounterDialog = true
                                    }
                                )
                            } else {
                                PageInicio(
                                    activeCounter = activeCounter,
                                    stats = state.activeStats,
                                    currency = state.currency,
                                    weeklyHabitSummary = state.weeklyHabitSummary,
                                    onWeeklyCardClick = {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(1)
                                        }
                                    },
                                    onRecordRelapseClick = { showRelapseDialog = true },
                                    onEditClick = {
                                        counterToEdit = activeCounter
                                        showAddEditCounterDialog = true
                                    },
                                    onDeleteClick = {
                                        counterToDelete = activeCounter
                                    }
                                )
                            }
                        }
                        1 -> {
                            if (activeCounter == null) {
                                EmptyStateLock(
                                    title = "Hábitos Bloqueados",
                                    description = "Necesitas crear un contador activo para gestionar tus hábitos diarios de reemplazo.",
                                    buttonText = "Crear primer contador",
                                    onActionClick = {
                                        counterToEdit = null
                                        showAddEditCounterDialog = true
                                    },
                                    icon = Icons.Default.CheckCircle
                                )
                            } else {
                                PageHabits(
                                    habits = state.habits,
                                    onToggleHabit = { habitId, currentStatus ->
                                        counterViewModel.toggleHabitCompletion(habitId, currentStatus)
                                    },
                                    onDeleteHabit = { habitId ->
                                        counterViewModel.deleteHabit(habitId)
                                    }
                                )
                            }
                        }
                        2 -> {
                            if (activeCounter == null) {
                                EmptyStateLock(
                                    title = "Calendario Bloqueado",
                                    description = "Necesitas un contador activo para visualizar tu calendario de progreso y recaídas.",
                                    buttonText = "Crear primer contador",
                                    onActionClick = {
                                        counterToEdit = null
                                        showAddEditCounterDialog = true
                                    },
                                    icon = Icons.Default.DateRange
                                )
                            } else {
                                PageCalendario(
                                    activeCounter = activeCounter,
                                    relapses = state.relapses,
                                    dailyRecords = state.dailyRecords,
                                    currentStreakDays = state.currentStreakDays,
                                    bestStreakDays = state.bestStreakDays,
                                    currentEpochDay = state.currentEpochDay,
                                    onRecordRelapseClick = { showRelapseDialog = true }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Diálogo para Añadir/Editar Contador (HU-17)
        if (showAddEditCounterDialog) {
            AddEditCounterDialog(
                counterToEdit = counterToEdit,
                currency = state.currency,
                onDismiss = {
                    showAddEditCounterDialog = false
                    counterToEdit = null
                },
                onConfirm = { name, cost, minutes, trackingType, startDate ->
                    val editing = counterToEdit
                    if (editing != null) {
                        counterViewModel.updateCounter(
                            editing.copy(
                                name = editing.name,
                                monthlyCost = cost,
                                dailyMinutes = minutes,
                                trackingType = trackingType,
                                startDate = startDate
                            )
                        )
                    } else {
                        counterViewModel.addCounter(
                            name = name,
                            startDate = startDate,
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

        // Diálogo de Confirmación de Borrado de Contador (HU-19 / Issue #65)
        if (counterToDelete != null) {
            val targetCounter = counterToDelete
            AlertDialog(
                onDismissRequest = { counterToDelete = null },
                title = {
                    Text(
                        text = "Eliminar contador",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                },
                text = {
                    Text(
                        text = "«${targetCounter?.name}» se eliminará definitivamente junto con todo su historial de recaídas y progreso. ¿Estás seguro?",
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            targetCounter?.let { counterViewModel.deleteCounter(it) }
                            counterToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(
                            text = "Eliminar",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { counterToDelete = null },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Cancelar")
                    }
                },
                shape = RoundedCornerShape(24.dp),
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        }

        // Diálogo para Registrar Recaída (HU-03)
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

        // Diálogo para Añadir Hábito de Reemplazo
        if (showAddHabitDialog) {
            AddHabitDialog(
                onDismiss = { showAddHabitDialog = false },
                onConfirm = { title ->
                    counterViewModel.addHabitForActiveCounter(title)
                    showAddHabitDialog = false
                }
            )
        }
    }
}

@Composable
private fun PageInicio(
    activeCounter: Counter,
    stats: SobrietyStats?,
    currency: CurrencySymbol,
    weeklyHabitSummary: WeeklyHabitSummary,
    onWeeklyCardClick: () -> Unit,
    onRecordRelapseClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SobrietyProgressCard(
                stats = stats ?: SobrietyStats(counterName = activeCounter.name)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, SurfaceBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MintaContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AttachMoney, contentDescription = null, tint = PrimaryDeep)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("AHORRO TOTAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = Formatters.formatCurrency(stats?.totalMoneySaved ?: 0.0, currency.symbol),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, SurfaceBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MintaContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AccessTime, contentDescription = null, tint = PrimaryDeep)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("TIEMPO GANADO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = Formatters.formatMinutes(stats?.totalMinutesSaved ?: 0L),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item {
            WeeklyHabitsCard(
                summary = weeklyHabitSummary,
                onClickCard = onWeeklyCardClick
            )
        }

        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRecordRelapseClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Registrar Recaída", fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onEditClick,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Editar")
                    }

                    OutlinedButton(
                        onClick = onDeleteClick,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Eliminar")
                    }
                }
            }
        }
    }
}

@Composable
private fun PageHabits(
    habits: List<Habit>,
    onToggleHabit: (Long, Boolean) -> Unit,
    onDeleteHabit: (Long) -> Unit
) {
    val completedCount = habits.count { it.isCompletedToday }
    val totalCount = habits.size
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
    var habitToDelete by remember { mutableStateOf<Habit?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        HabitProgressBar(
            completedCount = completedCount,
            totalCount = totalCount,
            progressFraction = progressFraction
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (habits.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay hábitos de reemplazo vinculados a este contador.\nPulsa + para añadir uno.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(
                    items = habits,
                    key = { habit -> habit.id }
                ) { habit ->
                    HabitItem(
                        habit = habit,
                        onToggleCompletion = onToggleHabit,
                        onDeleteClick = { habitToDelete = habit }
                    )
                }
            }
        }
    }

    if (habitToDelete != null) {
        val targetHabit = habitToDelete
        AlertDialog(
            onDismissRequest = { habitToDelete = null },
            title = {
                Text(
                    text = "Eliminar hábito",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = "«${targetHabit?.title}» se eliminará de forma permanente. ¿Estás seguro?",
                    fontSize = 14.sp,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        targetHabit?.let { onDeleteHabit(it.id) }
                        habitToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(
                        text = "Eliminar",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { habitToDelete = null },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Cancelar")
                }
            },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    }
}

/**
 * Pestaña de Calendario refactorizada para HU-15:
 * Integra una cuadrícula de 7 columnas para el mes activo con legibilidad de números alta,
 * tarjeta de resumen de 2 métricas clave (Racha Actual y Mejor Racha) y modal de detalle.
 */
@Composable
private fun PageCalendario(
    activeCounter: Counter?,
    relapses: List<Relapse>,
    dailyRecords: List<DailyRecord>,
    currentStreakDays: Long,
    bestStreakDays: Long,
    currentEpochDay: Long,
    onRecordRelapseClick: () -> Unit
) {
    var displayedCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDayDetail by remember { mutableStateOf<CalendarDayInfo?>(null) }

    val todayCal = remember { Calendar.getInstance() }
    val isCurrentMonthDisplayed = remember(displayedCalendar) {
        displayedCalendar.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                displayedCalendar.get(Calendar.MONTH) == todayCal.get(Calendar.MONTH)
    }

    val formattedMonthYear = DateUtils.formatMonthYearEs(displayedCalendar.timeInMillis)

    val daysInMonth = remember(
        displayedCalendar,
        relapses,
        dailyRecords,
        activeCounter,
        currentEpochDay
    ) {
        CalendarMonthUtils.calculateMonthDays(
            displayedCalendar = displayedCalendar,
            activeCounter = activeCounter,
            relapses = relapses,
            currentTimeMillis = System.currentTimeMillis(),
            dailyRecords = dailyRecords
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "HISTORIAL DE SOBRIEDAD",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.2.sp
                )
                Text(
                    text = "Calendario de Progreso",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        item {
            // Tarjeta Resumen de Rachas (Limpia con únicamente 2 métricas clave)
            StreaksSummaryCard(
                currentStreakDays = currentStreakDays,
                bestStreakDays = bestStreakDays
            )
        }

        item {
            // Componente de Calendario Mensual (HU-15)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                border = BorderStroke(1.dp, SurfaceBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Cabecera interactiva con navegación de meses (< Mes Año >)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val prev = (displayedCalendar.clone() as Calendar).apply {
                                    add(Calendar.MONTH, -1)
                                }
                                displayedCalendar = prev
                            },
                            modifier = Modifier.semantics { contentDescription = "Mes anterior" }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = PrimaryDeep
                            )
                        }

                        Text(
                            text = formattedMonthYear,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        IconButton(
                            onClick = {
                                if (!isCurrentMonthDisplayed) {
                                    val next = (displayedCalendar.clone() as Calendar).apply {
                                        add(Calendar.MONTH, 1)
                                    }
                                    displayedCalendar = next
                                }
                            },
                            enabled = !isCurrentMonthDisplayed,
                            modifier = Modifier.semantics { contentDescription = "Mes siguiente" }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = if (!isCurrentMonthDisplayed) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Encabezado de los días de la semana (7 columnas: L, M, X, J, V, S, D)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        listOf("L", "M", "X", "J", "V", "S", "D").forEach { dayName ->
                            Text(
                                text = dayName,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Cuadrícula de 7 columnas para la distribución mensual
                    val chunkedDays = daysInMonth.chunked(7)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        chunkedDays.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                week.forEach { dayInfo ->
                                    CalendarDayCell(
                                        dayInfo = dayInfo,
                                        onClick = { selectedDayDetail = dayInfo }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    CalendarLegend()
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Historial de Recaídas (${relapses.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Button(
                        onClick = onRecordRelapseClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Registrar")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (relapses.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "¡Excelente! No hay recaídas registradas para este contador.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        items(
            items = relapses,
            key = { relapse -> relapse.id }
        ) { relapse ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                RelapseItemCard(relapse = relapse)
            }
        }
    }

    // Modal de Detalle del Día al pulsar
    selectedDayDetail?.let { dayInfo ->
        DayDetailDialog(
            dayInfo = dayInfo,
            onDismiss = { selectedDayDetail = null }
        )
    }
}

/**
 * Tarjeta limpia con 2 métricas clave: Racha Actual y Mejor Racha.
 */
@Composable
private fun StreaksSummaryCard(
    currentStreakDays: Long,
    bestStreakDays: Long
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, SurfaceBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Racha actual: $currentStreakDays días sobrios consecutivos."
                    }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "RACHA ACTUAL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.0.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${currentStreakDays}d",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            HorizontalDivider(
                modifier = Modifier
                    .height(36.dp)
                    .width(1.dp),
                color = SurfaceBorder
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Mejor racha histórica: $bestStreakDays días."
                    }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "MEJOR RACHA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.0.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${bestStreakDays}d",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayInfo: CalendarDayInfo,
    onClick: () -> Unit
) {
    val isOutsideCurrentMonth = !dayInfo.isCurrentMonth
    val colorScheme = MaterialTheme.colorScheme
    val isDarkTheme = colorScheme.background.luminance() < 0.5f
    val bgColor = when {
        isOutsideCurrentMonth -> Color.Transparent
        dayInfo.isToday || dayInfo.hasRelapse -> Color.Transparent
        dayInfo.isSober -> colorScheme.primary
        else -> Color.Transparent
    }

    val textColor = when {
        isOutsideCurrentMonth -> if (isDarkTheme) {
            colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        } else {
            colorScheme.onSurface.copy(alpha = 0.25f)
        }
        dayInfo.isSober && !dayInfo.isToday -> colorScheme.onPrimary
        else -> colorScheme.onSurface
    }

    val border = when {
        isOutsideCurrentMonth -> null
        dayInfo.hasRelapse -> BorderStroke(1.dp, CalendarRelapseColor)
        dayInfo.isToday -> BorderStroke(2.dp, colorScheme.primary)
        else -> null
    }

    Box(
        modifier = Modifier
            .size(36.dp)
            .background(bgColor, CircleShape)
            .then(if (border != null) Modifier.border(border, CircleShape) else Modifier)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = "Día ${dayInfo.dayNumber}. ${
                    when {
                        dayInfo.hasRelapse -> "Recaída registrada."
                        dayInfo.isSober -> "Día sobrio completado con éxito."
                        dayInfo.isFuture -> "Día futuro."
                        else -> "Sin registro."
                    }
                }"
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${dayInfo.dayNumber}",
            fontSize = 13.sp,
            fontWeight = if (dayInfo.isToday || dayInfo.isSober) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
    }
}

private val CalendarRelapseColor = Color(0xFFFF9800)

@Composable
private fun CalendarLegend() {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem(fillColor = colorScheme.primary, label = "Sobrio")
        LegendItem(borderColor = CalendarRelapseColor, label = "Recaída")
        LegendItem(borderColor = colorScheme.primary, label = "Hoy")
    }
}

@Composable
private fun LegendItem(
    label: String,
    fillColor: Color = Color.Transparent,
    borderColor: Color? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .background(fillColor, CircleShape)
                .then(
                    if (borderColor != null) {
                        Modifier.border(1.dp, borderColor, CircleShape)
                    } else {
                        Modifier
                    }
                )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
                text = label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DayDetailDialog(
    dayInfo: CalendarDayInfo,
    onDismiss: () -> Unit
) {
    val formattedDate = DateUtils.formatFullDateEs(dayInfo.date.time)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = formattedDate,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                when {
                    dayInfo.hasRelapse -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔥", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Recaída Registrada",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        dayInfo.relapses.forEach { relapse ->
                            val formattedTime = DateUtils.formatTimeEs(relapse.timestamp)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Hora: $formattedTime - Detonante: ${relapse.trigger}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    if (relapse.note.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = relapse.note,
                                            fontSize = 13.sp,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    dayInfo.isSober -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎉", fontSize = 24.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "¡Día sobrio completado con éxito!",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldAccent
                                )
                                Text(
                                    text = "Mantienes tu compromiso de sobriedad firmado este día.",
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    dayInfo.isBeforeStart -> {
                        Text(
                            text = "Este día es anterior a la fecha de inicio de tu contador de sobriedad.",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }

                    dayInfo.isFuture -> {
                        Text(
                            text = "Día futuro aún no alcanzado.",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }

                    else -> {
                        Text(
                            text = "Día sin registros especiales de sobriedad.",
                            fontSize = 14.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Cerrar")
            }
        },
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
private fun RelapseItemCard(relapse: Relapse) {
    val formattedDate = DateUtils.formatDateTimeEs(relapse.timestamp)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, SurfaceBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formattedDate,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )
                Text(
                    text = "Detonante: ${relapse.trigger}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (relapse.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = relapse.note,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
            }
        }
    }
}

@Composable
private fun EmptyCountersView(onAddCounterClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "No tienes ningún contador de sobriedad.",
                color = TextSecondary,
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddCounterClick,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryDeep),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Crear primer contador")
            }
        }
    }
}

private data class HabitPreset(
    val title: String,
    val emoji: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddHabitDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var habitTitle by remember { mutableStateOf("") }

    val presetHabits = remember {
        listOf(
            HabitPreset("Meditación (10 min)", "🧘"),
            HabitPreset("Caminar al aire libre", "🚶"),
            HabitPreset("Beber agua", "💧"),
            HabitPreset("Leer un libro", "📖"),
            HabitPreset("Ejercicio físico", "🏋️"),
            HabitPreset("Dibujar / Manualidades", "🎨")
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.SelfImprovement,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Nuevo Hábito",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Hábito de reemplazo saludable",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Sugerencias rápidas:",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetHabits.forEach { preset ->
                        val isSelected = habitTitle == preset.title
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                habitTitle = if (isSelected) "" else preset.title
                            },
                            label = { Text("${preset.emoji} ${preset.title}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                SoberFlowTextField(
                    value = habitTitle,
                    onValueChange = { habitTitle = it },
                    label = "Nombre del hábito *",
                    placeholder = "Ej. Meditación 10 min, Caminar",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.SelfImprovement,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (habitTitle.isNotBlank()) {
                        onConfirm(habitTitle.trim())
                    }
                },
                enabled = habitTitle.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Añadir Hábito", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}
