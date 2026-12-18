package com.example.soberflow.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soberflow.data.local.entity.TrackingType
import com.example.soberflow.data.local.preferences.CurrencySymbol
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.ui.theme.EmeraldAccent
import com.example.soberflow.ui.theme.MintaContainer
import com.example.soberflow.ui.theme.PrimaryDeep
import com.example.soberflow.ui.theme.SurfaceBorder
import com.example.soberflow.ui.theme.TextPrimary
import com.example.soberflow.ui.theme.TextSecondary
import com.example.soberflow.util.DateUtils
import java.util.Calendar

private data class ViceCategoryOption(
    val id: String,
    val title: String,
    val emoji: String,
    val defaultCounterName: String
)

/**
 * Asistente visual con tarjetas para alta y edición de contadores/vicios (HU-17 / HU-19 / HU-25).
 * En creación: 3 pasos (Categoría -> Fecha/Hora -> Métricas).
 * En edición: 2 pasos (Fecha/Hora -> Métricas), omitiendo el motivo por inmutabilidad.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCounterDialog(
    counterToEdit: Counter? = null,
    currency: CurrencySymbol,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        monthlyCost: Double?,
        dailyMinutes: Int?,
        trackingType: TrackingType,
        startDate: Long
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = counterToEdit != null
    val totalSteps = if (isEditing) 2 else 3
    var currentStep by remember { mutableIntStateOf(0) }

    val viceCategories = remember {
        listOf(
            ViceCategoryOption("alcohol", "Alcohol", "🍺", "Alcohol"),
            ViceCategoryOption("tobacco", "Tabaco", "🚬", "Tabaco"),
            ViceCategoryOption("vaping", "Vapeo", "💨", "Vapeo"),
            ViceCategoryOption("sugar", "Azúcar", "🍬", "Azúcar"),
            ViceCategoryOption("social", "Redes Sociales", "📱", "Redes Sociales"),
            ViceCategoryOption("custom", "Personalizado", "💡", "")
        )
    }

    val matchingOption = remember(counterToEdit) {
        if (counterToEdit == null) null
        else viceCategories.find { it.id != "custom" && it.title.equals(counterToEdit.name.trim(), ignoreCase = true) }
    }

    var selectedCategoryId by remember {
        mutableStateOf(
            when {
                counterToEdit == null -> "alcohol"
                matchingOption != null -> matchingOption.id
                else -> "custom"
            }
        )
    }

    var customName by remember {
        mutableStateOf(
            when {
                counterToEdit == null -> ""
                matchingOption != null -> ""
                else -> counterToEdit.name
            }
        )
    }
    var isNameError by remember { mutableStateOf(false) }

    var selectedTimestamp by remember { mutableLongStateOf(counterToEdit?.startDate ?: System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    var monthlyCostStr by remember { mutableStateOf(counterToEdit?.monthlyCost?.toString() ?: "") }
    var dailyMinutesStr by remember { mutableStateOf(counterToEdit?.dailyMinutes?.toString() ?: "") }

    val scrollState = rememberScrollState()

    val getEffectiveName = {
        if (counterToEdit != null) {
            counterToEdit.name
        } else {
            val selectedOption = viceCategories.find { it.id == selectedCategoryId }
            if (selectedOption != null && selectedOption.id != "custom") {
                selectedOption.title
            } else {
                customName.trim()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (counterToEdit != null) "Editar · ${counterToEdit.name}" else "Nuevo Contador",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Paso ${currentStep + 1} de $totalSteps",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldAccent
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cerrar asistente",
                                tint = TextSecondary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LinearProgressIndicator(
                    progress = { (currentStep + 1) / totalSteps.toFloat() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = PrimaryDeep,
                    trackColor = MintaContainer
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                if (isEditing) {
                    when (currentStep) {
                        0 -> StepDateTimeSelection(
                            selectedTimestamp = selectedTimestamp,
                            onSetNowClick = { selectedTimestamp = System.currentTimeMillis() },
                            onOpenDatePicker = { showDatePicker = true },
                            onOpenTimePicker = { showTimePicker = true }
                        )

                        1 -> StepMetrics(
                            currencySymbol = currency.symbol,
                            monthlyCostStr = monthlyCostStr,
                            dailyMinutesStr = dailyMinutesStr,
                            onMonthlyCostChanged = { monthlyCostStr = it },
                            onDailyMinutesChanged = { dailyMinutesStr = it }
                        )
                    }
                } else {
                    when (currentStep) {
                        0 -> StepCategorySelection(
                            categories = viceCategories,
                            selectedCategoryId = selectedCategoryId,
                            customName = customName,
                            isError = isNameError,
                            onCategorySelected = { cat ->
                                selectedCategoryId = cat.id
                                if (cat.id != "custom") {
                                    customName = ""
                                }
                                if (isNameError) isNameError = false
                            },
                            onCustomNameChanged = {
                                customName = it
                                if (isNameError && it.isNotBlank()) isNameError = false
                            }
                        )

                        1 -> StepDateTimeSelection(
                            selectedTimestamp = selectedTimestamp,
                            onSetNowClick = { selectedTimestamp = System.currentTimeMillis() },
                            onOpenDatePicker = { showDatePicker = true },
                            onOpenTimePicker = { showTimePicker = true }
                        )

                        2 -> StepMetrics(
                            currencySymbol = currency.symbol,
                            monthlyCostStr = monthlyCostStr,
                            dailyMinutesStr = dailyMinutesStr,
                            onMonthlyCostChanged = { monthlyCostStr = it },
                            onDailyMinutesChanged = { dailyMinutesStr = it }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = if (currentStep == 0) Arrangement.End else Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 0) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Anterior")
                    }
                }

                if (currentStep < totalSteps - 1) {
                    Button(
                        onClick = {
                            val name = getEffectiveName()
                            if (!isEditing && currentStep == 0 && selectedCategoryId == "custom" && name.isBlank()) {
                                isNameError = true
                            } else {
                                isNameError = false
                                currentStep++
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryDeep),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Siguiente", color = Color.White, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            val name = getEffectiveName()
                            if (!isEditing && selectedCategoryId == "custom" && name.isBlank()) {
                                currentStep = 0
                                isNameError = true
                            } else {
                                val cost = monthlyCostStr.toDoubleOrNull()
                                val minutes = dailyMinutesStr.toIntOrNull()
                                onConfirm(
                                    name,
                                    cost,
                                    minutes,
                                    TrackingType.BOTH,
                                    selectedTimestamp
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEditing) "Actualizar" else "Crear",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedTimestamp
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { dateMillis ->
                            val calendar = Calendar.getInstance()
                            val currentCal = Calendar.getInstance().apply { timeInMillis = selectedTimestamp }
                            calendar.timeInMillis = dateMillis
                            calendar.set(Calendar.HOUR_OF_DAY, currentCal.get(Calendar.HOUR_OF_DAY))
                            calendar.set(Calendar.MINUTE, currentCal.get(Calendar.MINUTE))
                            selectedTimestamp = calendar.timeInMillis
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val cal = Calendar.getInstance().apply { timeInMillis = selectedTimestamp }
        val timePickerState = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val calendar = Calendar.getInstance().apply { timeInMillis = selectedTimestamp }
                        calendar.set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                        calendar.set(Calendar.MINUTE, timePickerState.minute)
                        selectedTimestamp = calendar.timeInMillis
                        showTimePicker = false
                    }
                ) {
                    Text("Aceptar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancelar")
                }
            },
            text = {
                TimePicker(state = timePickerState)
            }
        )
    }
}

@Composable
private fun StepCategorySelection(
    categories: List<ViceCategoryOption>,
    selectedCategoryId: String,
    customName: String,
    isError: Boolean,
    onCategorySelected: (ViceCategoryOption) -> Unit,
    onCustomNameChanged: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Selecciona el hábito o vicio:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            categories.forEach { cat ->
                val isSelected = cat.id == selectedCategoryId

                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) MintaContainer else Color.White,
                    label = "cardBg"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) EmeraldAccent else SurfaceBorder,
                    label = "cardBorder"
                )

                OutlinedCard(
                    onClick = { onCategorySelected(cat) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.outlinedCardColors(containerColor = containerColor),
                    border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .semantics {
                            contentDescription = "Categoría ${cat.title}. ${if (isSelected) "Seleccionada" else "No seleccionada"}"
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = cat.emoji, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = cat.title,
                            fontSize = 15.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = EmeraldAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        if (selectedCategoryId == "custom") {
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = customName,
                onValueChange = onCustomNameChanged,
                label = { Text("Nombre del contador *") },
                placeholder = { Text("Ej. Sin Cafeína, Comida Basura") },
                isError = isError,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldAccent,
                    focusedLabelColor = EmeraldAccent
                )
            )

            if (isError) {
                Text(
                    text = "El nombre del contador no puede estar vacío",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun StepDateTimeSelection(
    selectedTimestamp: Long,
    onSetNowClick: () -> Unit,
    onOpenDatePicker: () -> Unit,
    onOpenTimePicker: () -> Unit
) {
    val dateStr = DateUtils.formatFullDateEs(selectedTimestamp)
    val timeStr = DateUtils.formatTimeEs(selectedTimestamp)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Momento de Inicio de Sobriedad:",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onSetNowClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Icon(Icons.Default.FlashOn, contentDescription = null, tint = EmeraldAccent)
            Spacer(modifier = Modifier.width(8.dp))
            Text("⚡ Registrar Ahora Mismo", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MintaContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDatePicker() }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimaryDeep)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Fecha de inicio", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Text(dateStr, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenTimePicker() }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = PrimaryDeep)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hora de inicio", fontSize = 11.sp, color = TextSecondary, fontWeight = FontWeight.Bold)
                        Text(timeStr, fontSize = 14.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun StepMetrics(
    currencySymbol: String,
    monthlyCostStr: String,
    dailyMinutesStr: String,
    onMonthlyCostChanged: (String) -> Unit,
    onDailyMinutesChanged: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Métricas estimadas (opcional):",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = monthlyCostStr,
            onValueChange = onMonthlyCostChanged,
            label = { Text("Gasto mensual estimado", style = MaterialTheme.typography.bodyMedium) },
            placeholder = { Text("Ej. 120.00") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.AttachMoney,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            suffix = {
                Text("$currencySymbol/mes", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor = MaterialTheme.colorScheme.primary
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = dailyMinutesStr,
            onValueChange = onDailyMinutesChanged,
            label = { Text("Minutos diarios ahorrados", style = MaterialTheme.typography.bodyMedium) },
            placeholder = { Text("Ej. 45") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            suffix = {
                Text("min/día", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
