package com.example.soberflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.example.soberflow.util.DateUtils
import com.example.soberflow.ui.theme.PrimaryDeep
import com.example.soberflow.ui.theme.EmeraldAccent

/**
 * Selector mensual de SoberFlow con días grandes y navegación directa entre meses.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomDatePicker(
    initialTimestampMillis: Long,
    onDismiss: () -> Unit,
    onDateSelected: (dateMillis: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val locale = DateUtils.SPANISH_LOCALE
    val initialLocalDate = remember(initialTimestampMillis) {
        Calendar.getInstance().apply { timeInMillis = initialTimestampMillis }
    }
    var selectedDateMillis by remember(initialTimestampMillis) {
        mutableLongStateOf(localDateAsUtcMillis(initialTimestampMillis))
    }
    var displayedYear by remember(initialTimestampMillis) {
        mutableIntStateOf(initialLocalDate.get(Calendar.YEAR))
    }
    var displayedMonth by remember(initialTimestampMillis) {
        mutableIntStateOf(initialLocalDate.get(Calendar.MONTH))
    }
    val today = remember { Calendar.getInstance() }
    val firstDayOfWeek = remember(locale) { Calendar.getInstance(locale).firstDayOfWeek }
    val monthCalendar = Calendar.getInstance().apply {
        clear()
        set(displayedYear, displayedMonth, 1)
    }
    val dayOffset = (
        monthCalendar.get(Calendar.DAY_OF_WEEK) - firstDayOfWeek + 7
    ) % 7
    val daysInMonth = monthCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val numberOfWeeks = (dayOffset + daysInMonth + 6) / 7
    val weekdayNames = listOf("L", "M", "X", "J", "V", "S", "D")
    val accentColor = if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
        EmeraldAccent
    } else {
        PrimaryDeep
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.padding(11.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 12.dp)
                ) {
                    Text(
                        text = "Fecha de inicio",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatUtcDate(selectedDateMillis, "EEEE d 'de' MMMM", locale)
                            .replaceFirstChar { it.titlecase(locale) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TextButton(
                    onClick = {
                        val now = Calendar.getInstance()
                        onDateSelected(localDateAsUtcMillis(now.timeInMillis))
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = accentColor),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Hoy")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        val previous = (monthCalendar.clone() as Calendar).apply {
                            add(Calendar.MONTH, -1)
                        }
                        displayedYear = previous.get(Calendar.YEAR)
                        displayedMonth = previous.get(Calendar.MONTH)
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Mes anterior",
                        tint = accentColor
                    )
                }
                Text(
                    text = formatUtcDate(
                        utcDateMillis(displayedYear, displayedMonth, 1),
                        "LLLL yyyy",
                        locale
                    ).replaceFirstChar { it.titlecase(locale) },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(
                    onClick = {
                        val next = (monthCalendar.clone() as Calendar).apply {
                            add(Calendar.MONTH, 1)
                        }
                        displayedYear = next.get(Calendar.YEAR)
                        displayedMonth = next.get(Calendar.MONTH)
                    },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Mes siguiente",
                        tint = accentColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                weekdayNames.forEach { dayName ->
                    Text(
                        text = dayName,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            repeat(numberOfWeeks) { week ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    repeat(7) { weekday ->
                        val day = week * 7 + weekday - dayOffset + 1
                        if (day in 1..daysInMonth) {
                            val dayMillis = utcDateMillis(displayedYear, displayedMonth, day)
                            val isSelected = selectedDateMillis == dayMillis
                            val isToday = day == today.get(Calendar.DAY_OF_MONTH) &&
                                displayedMonth == today.get(Calendar.MONTH) &&
                                displayedYear == today.get(Calendar.YEAR)
                            CalendarDateCell(
                                day = day,
                                isSelected = isSelected,
                                isToday = isToday,
                                accentColor = accentColor,
                                onClick = { onDateSelected(dayMillis) },
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f).height(42.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDateCell(
    day: Int,
    isSelected: Boolean,
    isToday: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = CircleShape
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .padding(vertical = 2.dp)
            .height(42.dp)
            .semantics { contentDescription = "Día $day" }
            .clickable(onClick = onClick),
        shape = shape,
        color = if (isSelected) PrimaryDeep else colorScheme.surface,
        border = when {
            isSelected -> null
            isToday -> BorderStroke(1.dp, accentColor)
            else -> null
        }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = day.toString(),
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) Color.White else colorScheme.onSurface,
                fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

private fun localDateAsUtcMillis(timestampMillis: Long): Long {
    val localDate = Calendar.getInstance().apply { timeInMillis = timestampMillis }
    return utcDateMillis(
        localDate.get(Calendar.YEAR),
        localDate.get(Calendar.MONTH),
        localDate.get(Calendar.DAY_OF_MONTH)
    )
}

private fun utcDateMillis(year: Int, month: Int, day: Int): Long =
    Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(year, month, day)
    }.timeInMillis

private fun formatUtcDate(timestampMillis: Long, pattern: String, locale: Locale): String =
    SimpleDateFormat(pattern, locale).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(timestampMillis))
