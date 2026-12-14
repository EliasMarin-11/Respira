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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.domain.model.Habit
import com.example.soberflow.domain.model.Relapse
import com.example.soberflow.domain.model.SobrietyStats
import com.example.soberflow.domain.model.WeeklyHabitSummary
import com.example.soberflow.ui.components.AddEditCounterDialog
import com.example.soberflow.ui.components.SoberFlowTextField
import com.example.soberflow.ui.components.BottomNavigationBar
import com.example.soberflow.ui.components.EmptyStateLock
import com.example.soberflow.ui.components.HabitItem
import com.example.soberflow.ui.components.HabitProgressBar
import com.example.soberflow.ui.components.RecordRelapseDialog
import com.example.soberflow.ui.components.WeeklyHabitsCard
import com.example.soberflow.ui.screens.counter.CounterViewModel
import com.example.soberflow.ui.theme.BackgroundLight
import com.example.soberflow.ui.theme.EmeraldAccent
import com.example.soberflow.ui.theme.MintaContainer
import com.example.soberflow.ui.theme.PrimaryDeep
import com.example.soberflow.ui.theme.StreakOrangeText
import com.example.soberflow.ui.theme.StreakPeachBg
import com.example.soberflow.ui.theme.SurfaceBorder
import com.example.soberflow.ui.theme.TextPrimary
import com.example.soberflow.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class CalendarDayInfo(
    val dayNumber: Int,
    val date: Date,
    val isCurrentMonth: Boolean = true,
    val isToday: Boolean,
    val isFuture: Boolean,
    val isBeforeStart: Boolean,
    val isSober: Boolean,
    val hasRelapse: Boolean,
    val relapses: List<Relapse>
)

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
                                    currentStreakDays = state.currentStreakDays,
                                    bestStreakDays = state.bestStreakDays,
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
                onDismiss = {
                    showAddEditCounterDialog = false
                    counterToEdit = null
                },
                onConfirm = { name, cost, minutes, trackingType, startDate ->
                    val editing = counterToEdit
                    if (editing != null) {
                        counterViewModel.updateCounter(
                            editing.copy(
                                name = name,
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
                containerColor = Color.White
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
    weeklyHabitSummary: WeeklyHabitSummary,
    onWeeklyCardClick: () -> Unit,
    onRecordRelapseClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val timeElapsed = stats?.timeElapsed

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Reloj de sobriedad en tiempo real: ${timeElapsed?.days ?: 0} días, ${timeElapsed?.hours ?: 0} horas, ${timeElapsed?.minutes ?: 0} minutos, ${timeElapsed?.seconds ?: 0} segundos."
                    },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryDeep),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TIEMPO EN SOBRIEDAD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.8f),
                        letterSpacing = 1.4.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TimeBlock(value = "${timeElapsed?.days ?: 0}", label = "Días")
                        Text(":", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        TimeBlock(value = String.format(Locale.getDefault(), "%02d", timeElapsed?.hours ?: 0), label = "Horas")
                        Text(":", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        TimeBlock(value = String.format(Locale.getDefault(), "%02d", timeElapsed?.minutes ?: 0), label = "Min")
                        Text(":", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        TimeBlock(value = String.format(Locale.getDefault(), "%02d", timeElapsed?.seconds ?: 0), label = "Seg")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                            text = Formatters.formatCurrency(stats?.totalMoneySaved ?: 0.0),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    colors = ButtonDefaults.buttonColors(containerColor = StreakPeachBg, contentColor = StreakOrangeText),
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
private fun TimeBlock(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )
        Text(
            text = label.uppercase(),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.75f)
        )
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
            containerColor = Color.White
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
    currentStreakDays: Long,
    bestStreakDays: Long,
    onRecordRelapseClick: () -> Unit
) {
    var displayedCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDayDetail by remember { mutableStateOf<CalendarDayInfo?>(null) }

    val todayCal = remember { Calendar.getInstance() }
    val isCurrentMonthDisplayed = remember(displayedCalendar) {
        displayedCalendar.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                displayedCalendar.get(Calendar.MONTH) == todayCal.get(Calendar.MONTH)
    }

    val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    val formattedMonthYear = monthYearFormat.format(displayedCalendar.time).replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
    }

    val daysInMonth = remember(displayedCalendar, relapses, activeCounter) {
        calculateMonthDays(displayedCalendar, activeCounter, relapses)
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
                    color = TextPrimary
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
                colors = CardDefaults.cardColors(containerColor = Color.White),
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
                            color = TextPrimary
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
                                tint = if (!isCurrentMonthDisplayed) PrimaryDeep else TextSecondary.copy(alpha = 0.3f)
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
                                color = TextSecondary,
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

                    // Leyenda de diferenciación visual
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LegendItem(color = EmeraldAccent, label = "Sobrio")
                        LegendItem(color = StreakOrangeText, label = "Recaída")
                        LegendItem(color = TextSecondary.copy(alpha = 0.3f), label = "Sin datos")
                    }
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
                        color = TextPrimary
                    )

                    Button(
                        onClick = onRecordRelapseClick,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryDeep),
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
        colors = CardDefaults.cardColors(containerColor = Color.White),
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
                    Text("⚡", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(4.dp))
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
                    color = EmeraldAccent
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
                    Text("🏆", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(4.dp))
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
                    color = PrimaryDeep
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
    val bgColor = when {
        dayInfo.hasRelapse -> StreakPeachBg
        dayInfo.isSober -> EmeraldAccent
        else -> Color.Transparent
    }

    // Legibilidad alta para los números. La diferenciación visual es el círculo.
    val textColor = when {
        dayInfo.hasRelapse -> StreakOrangeText
        dayInfo.isSober -> Color.White
        else -> TextPrimary
    }

    val border = if (dayInfo.isToday) {
        BorderStroke(2.dp, PrimaryDeep)
    } else if (dayInfo.hasRelapse) {
        BorderStroke(1.dp, StreakOrangeText)
    } else null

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

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(color, CircleShape)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = label, fontSize = 11.sp, color = TextSecondary)
    }
}

@Composable
private fun DayDetailDialog(
    dayInfo: CalendarDayInfo,
    onDismiss: () -> Unit
) {
    val dateFormat = remember { SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", Locale.getDefault()) }
    val formattedDate = dateFormat.format(dayInfo.date).replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = formattedDate,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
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
                                color = StreakOrangeText
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        dayInfo.relapses.forEach { relapse ->
                            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
                            val formattedTime = timeFormat.format(Date(relapse.timestamp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = StreakPeachBg)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = "Hora: $formattedTime - Detonante: ${relapse.trigger}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = StreakOrangeText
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
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryDeep)
            ) {
                Text("Cerrar")
            }
        }
    )
}

private fun calculateMonthDays(
    displayedCalendar: Calendar,
    activeCounter: Counter?,
    relapses: List<Relapse>
): List<CalendarDayInfo> {
    if (activeCounter == null) return emptyList()

    val cal = (displayedCalendar.clone() as Calendar).apply {
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7

    val result = mutableListOf<CalendarDayInfo>()

    val prevMonthCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
    val daysInPrevMonth = prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val prevMonthStartDay = daysInPrevMonth - firstDayOfWeek + 1

    for (d in prevMonthStartDay..daysInPrevMonth) {
        val prevDayCal = (prevMonthCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, d) }
        result.add(
            CalendarDayInfo(
                dayNumber = d,
                date = prevDayCal.time,
                isCurrentMonth = false,
                isToday = false,
                isFuture = true,
                isBeforeStart = true,
                isSober = false,
                hasRelapse = false,
                relapses = emptyList()
            )
        )
    }

    val todayCal = Calendar.getInstance()

    val earliestStart = (relapses.map { it.timestamp } + activeCounter.startDate).minOrNull()
        ?: activeCounter.startDate

    for (day in 1..daysInMonth) {
        val dayStartCal = (cal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val dayEndCal = (cal.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        val isToday = dayStartCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                dayStartCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)

        val isFuture = dayStartCal.timeInMillis > System.currentTimeMillis()

        val isBeforeStart = dayEndCal.timeInMillis < earliestStart

        val relapsesOnDay = relapses.filter { relapse ->
            relapse.timestamp in dayStartCal.timeInMillis..dayEndCal.timeInMillis
        }

        val hasRelapse = relapsesOnDay.isNotEmpty()
        val isSober = !isBeforeStart && !isFuture && !hasRelapse

        result.add(
            CalendarDayInfo(
                dayNumber = day,
                date = dayStartCal.time,
                isCurrentMonth = true,
                isToday = isToday,
                isFuture = isFuture,
                isBeforeStart = isBeforeStart,
                isSober = isSober,
                hasRelapse = hasRelapse,
                relapses = relapsesOnDay
            )
        )
    }

    val remainingCells = (7 - (result.size % 7)) % 7
    val nextMonthCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }

    for (d in 1..remainingCells) {
        val nextDayCal = (nextMonthCal.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, d) }
        result.add(
            CalendarDayInfo(
                dayNumber = d,
                date = nextDayCal.time,
                isCurrentMonth = false,
                isToday = false,
                isFuture = true,
                isBeforeStart = true,
                isSober = false,
                hasRelapse = false,
                relapses = emptyList()
            )
        )
    }

    return result
}

@Composable
private fun RelapseItemCard(relapse: Relapse) {
    val dateFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val formattedDate = dateFormat.format(Date(relapse.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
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
                    color = StreakOrangeText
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
