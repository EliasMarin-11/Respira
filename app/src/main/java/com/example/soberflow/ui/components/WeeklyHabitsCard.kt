package com.example.soberflow.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soberflow.domain.model.DayHabitStatus
import com.example.soberflow.domain.model.WeeklyDayProgress
import com.example.soberflow.domain.model.WeeklyHabitSummary
import com.example.soberflow.ui.theme.EmeraldAccent
import com.example.soberflow.ui.theme.MintaContainer
import com.example.soberflow.ui.theme.PrimaryDeep
import com.example.soberflow.ui.theme.SurfaceBorder
import com.example.soberflow.ui.theme.TextSecondary

@Composable
fun WeeklyHabitsCard(
    summary: WeeklyHabitSummary,
    onClickCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val todayProgressText = if (summary.hasHabits) {
        "Hoy: ${summary.completedTodayCount}/${summary.totalHabitsCount}"
    } else {
        ""
    }

    val accessibilityDescription = if (summary.hasHabits) {
        "Constancia semanal de hábitos: Hoy ${summary.completedTodayCount} de ${summary.totalHabitsCount} hábitos completados. Toca para ver y gestionar hábitos."
    } else {
        "Constancia semanal: Aún no tienes hábitos registrados para este contador. Toca para añadir el primero."
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                onClick = onClickCard,
                onClickLabel = "Ir a la sección de hábitos"
            )
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = accessibilityDescription
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, SurfaceBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CONSTANCIA SEMANAL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.2.sp
                )
                Spacer(modifier = Modifier.weight(1f))
                if (todayProgressText.isNotEmpty()) {
                    Text(
                        text = todayProgressText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body
            if (summary.hasHabits) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    summary.days.forEach { dayProgress ->
                        DayCircleItem(dayProgress = dayProgress)
                    }
                }
            } else {
                Text(
                    text = "Aún no has añadido hábitos de reemplazo para este contador. Toca aquí para crear el primero.",
                    fontSize = 13.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun DayCircleItem(
    dayProgress: WeeklyDayProgress,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .then(
                    when (dayProgress.status) {
                        DayHabitStatus.ALL_COMPLETED -> Modifier.background(EmeraldAccent)
                        DayHabitStatus.PARTIAL -> Modifier
                            .background(MintaContainer)
                            .border(1.5.dp, EmeraldAccent, CircleShape)
                        DayHabitStatus.NONE -> Modifier
                            .background(Color.Transparent)
                            .border(1.dp, SurfaceBorder, CircleShape)
                        DayHabitStatus.FUTURE -> Modifier
                            .background(Color.Transparent)
                            .border(1.dp, SurfaceBorder.copy(alpha = 0.4f), CircleShape)
                    }
                )
                .then(
                    if (dayProgress.isToday && dayProgress.status != DayHabitStatus.ALL_COMPLETED) {
                        Modifier.border(2.dp, PrimaryDeep, CircleShape)
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when (dayProgress.status) {
                DayHabitStatus.ALL_COMPLETED -> {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                DayHabitStatus.PARTIAL -> {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = EmeraldAccent,
                        modifier = Modifier.size(14.dp)
                    )
                }
                DayHabitStatus.NONE, DayHabitStatus.FUTURE -> {
                    // Empty inside
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = dayProgress.label,
            fontSize = 12.sp,
            fontWeight = if (dayProgress.isToday) FontWeight.ExtraBold else FontWeight.Medium,
            color = if (dayProgress.isToday) PrimaryDeep else TextSecondary
        )
    }
}
