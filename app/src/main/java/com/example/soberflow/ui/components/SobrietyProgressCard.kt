package com.example.soberflow.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soberflow.domain.model.SobrietyStats
import com.example.soberflow.domain.model.TimerStyle
import com.example.soberflow.ui.theme.PrimaryDeep
import java.util.Locale

@Composable
fun SobrietyProgressCard(
    stats: SobrietyStats,
    timerStyle: TimerStyle = TimerStyle.DIGITAL_STANDARD,
    modifier: Modifier = Modifier
) {
    val timeElapsed = stats.timeElapsed
    val hasReachedOneYear = timeElapsed.hasReachedOneYear

    val accessibilityDesc = if (hasReachedOneYear) {
        "Tiempo en sobriedad: ${formatUnit(timeElapsed.years.toLong(), "año", "años")}, " +
                "${formatUnit(timeElapsed.months.toLong(), "mes", "meses")}, " +
                "${formatUnit(timeElapsed.remainingDays.toLong(), "día", "días")}, " +
                "${formatUnit(timeElapsed.hours, "hora", "horas")}, " +
                "${formatUnit(timeElapsed.minutes, "minuto", "minutos")} y " +
                "${formatUnit(timeElapsed.seconds, "segundo", "segundos")}."
    } else {
        "Tiempo en sobriedad: ${formatUnit(timeElapsed.days, "día", "días")}, " +
                "${formatUnit(timeElapsed.hours, "hora", "horas")}, " +
                "${formatUnit(timeElapsed.minutes, "minuto", "minutos")} y " +
                "${formatUnit(timeElapsed.seconds, "segundo", "segundos")}."
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = accessibilityDesc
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
            val titleText = if (stats.counterName.isNotBlank()) {
                stats.counterName.uppercase()
            } else {
                "TIEMPO EN SOBRIEDAD"
            }

            Text(
                text = if (stats.counterName.isNotBlank()) "LIBRE DE" else "",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.8f),
                letterSpacing = 1.4.sp
            )
            if (stats.counterName.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = titleText,
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Render according to selected TimerStyle (HU-27)
            when (timerStyle) {
                TimerStyle.DIGITAL_STANDARD -> {
                    DigitalStandardTimer(stats = stats, hasReachedOneYear = hasReachedOneYear)
                }
                TimerStyle.CIRCULAR_PROGRESS -> {
                    CircularProgressTimer(stats = stats)
                }
                TimerStyle.MINIMALIST -> {
                    MinimalistTimer(stats = stats)
                }
            }
        }
    }
}

@Composable
private fun DigitalStandardTimer(stats: SobrietyStats, hasReachedOneYear: Boolean) {
    val timeElapsed = stats.timeElapsed
    val emeraldGradient = listOf(Color(0xFF147A5E), Color(0xFF24A884))
    val turquoiseGradient = listOf(Color(0xFF136F82), Color(0xFF219BB3))
    val ceruleanGradient = listOf(Color(0xFF225E96), Color(0xFF3482C7))
    val indigoGradient = listOf(Color(0xFF454F96), Color(0xFF6572C4))
    val goldenAmberGradient = listOf(Color(0xFF8F6518), Color(0xFFC2902E))

    if (!hasReachedOneYear) {
        val days = timeElapsed.days
        val daysFraction = if (days < 30) (days / 30f) else (days / 365f)
        val hoursFraction = timeElapsed.hours / 24f
        val minutesFraction = timeElapsed.minutes / 60f
        val secondsFraction = timeElapsed.seconds / 60f

        SlantedProgressBar(
            label = formatUnit(days, "día", "días"),
            fraction = daysFraction,
            gradientColors = emeraldGradient
        )
        Spacer(modifier = Modifier.height(8.dp))

        SlantedProgressBar(
            label = formatUnit(timeElapsed.hours, "hora", "horas"),
            fraction = hoursFraction,
            gradientColors = turquoiseGradient
        )
        Spacer(modifier = Modifier.height(8.dp))

        SlantedProgressBar(
            label = formatUnit(timeElapsed.minutes, "minuto", "minutos"),
            fraction = minutesFraction,
            gradientColors = ceruleanGradient
        )
        Spacer(modifier = Modifier.height(8.dp))

        SlantedProgressBar(
            label = formatUnit(timeElapsed.seconds, "segundo", "segundos"),
            fraction = secondsFraction,
            gradientColors = indigoGradient
        )
    } else {
        val yearsVal = timeElapsed.years
        val monthsVal = timeElapsed.months
        val remDaysVal = timeElapsed.remainingDays
        val hoursVal = timeElapsed.hours

        val yearProgressFraction = ((monthsVal * 30 + remDaysVal) / 365f).coerceIn(0.15f, 1.0f)
        val monthFraction = monthsVal / 12f
        val dayFraction = remDaysVal / timeElapsed.daysInCurrentMonth.toFloat()
        val hourFraction = hoursVal / 24f

        SlantedProgressBar(
            label = formatUnit(yearsVal.toLong(), "año", "años"),
            fraction = yearProgressFraction,
            gradientColors = goldenAmberGradient
        )
        Spacer(modifier = Modifier.height(8.dp))

        SlantedProgressBar(
            label = formatUnit(monthsVal.toLong(), "mes", "meses"),
            fraction = monthFraction,
            gradientColors = emeraldGradient
        )
        Spacer(modifier = Modifier.height(8.dp))

        SlantedProgressBar(
            label = formatUnit(remDaysVal.toLong(), "día", "días"),
            fraction = dayFraction,
            gradientColors = turquoiseGradient
        )
        Spacer(modifier = Modifier.height(8.dp))

        SlantedProgressBar(
            label = formatUnit(hoursVal, "hora", "horas"),
            fraction = hourFraction,
            gradientColors = ceruleanGradient
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "${timeElapsed.minutes} min · ${timeElapsed.seconds} seg",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun CircularProgressTimer(stats: SobrietyStats) {
    val timeElapsed = stats.timeElapsed
    val totalSecondsToday = timeElapsed.seconds + timeElapsed.minutes * 60 + timeElapsed.hours * 3600
    val progress = (totalSecondsToday % 60) / 60f

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(500),
        label = "circularProgress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(140.dp)) {
            drawCircle(
                color = Color.White.copy(alpha = 0.2f),
                radius = size.minDimension / 2f,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 12.dp.toPx())
            )
            drawArc(
                color = Color(0xFF56D6C2),
                startAngle = -90f,
                sweepAngle = animatedProgress * 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = 12.dp.toPx(),
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${timeElapsed.days}d ${timeElapsed.hours}h",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "${timeElapsed.minutes}m ${timeElapsed.seconds}s",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun MinimalistTimer(stats: SobrietyStats) {
    val timeElapsed = stats.timeElapsed
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${timeElapsed.days} DÍAS",
            fontSize = 40.sp,
            fontWeight = FontWeight.Black,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = String.format(Locale.getDefault(), "%02d:%02d:%02d", timeElapsed.hours, timeElapsed.minutes, timeElapsed.seconds),
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White.copy(alpha = 0.85f)
        )
    }
}

@Composable
private fun SlantedProgressBar(
    label: String,
    fraction: Float,
    gradientColors: List<Color>,
    modifier: Modifier = Modifier
) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "slantedBarAnimation"
    )

    val trackColor = Color.Black.copy(alpha = 0.30f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val slopeOffsetPx = 16.dp.toPx()
            val cornerRadiusPx = 12.dp.toPx()

            val trackPath = buildSlantedPath(
                size = size,
                slopeOffsetPx = slopeOffsetPx,
                cornerRadiusPx = cornerRadiusPx
            )
            drawPath(path = trackPath, color = trackColor)

            if (animatedFraction > 0f) {
                val fillWidth = (size.width * animatedFraction).coerceAtLeast(slopeOffsetPx + cornerRadiusPx)
                val fillSize = Size(fillWidth, size.height)
                val fillPath = buildSlantedPath(
                    size = fillSize,
                    slopeOffsetPx = slopeOffsetPx,
                    cornerRadiusPx = cornerRadiusPx
                )
                val brush = Brush.horizontalGradient(
                    colors = gradientColors,
                    startX = 0f,
                    endX = fillWidth
                )
                drawPath(path = fillPath, brush = brush)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic,
                    color = Color.White,
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.35f),
                        offset = Offset(0f, 2f),
                        blurRadius = 4f
                    )
                )
            )
        }
    }
}

private fun buildSlantedPath(
    size: Size,
    slopeOffsetPx: Float,
    cornerRadiusPx: Float
): Path {
    val path = Path()
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return path

    val r = cornerRadiusPx.coerceAtMost(h / 2f).coerceAtMost(w / 2f)
    val slope = slopeOffsetPx.coerceAtMost(w / 3f)

    path.moveTo(r, 0f)
    path.lineTo((w - slope).coerceAtLeast(r), 0f)
    path.lineTo(w, h)
    path.lineTo(r, h)
    path.arcTo(
        rect = Rect(0f, h - 2 * r, 2 * r, h),
        startAngleDegrees = 90f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false
    )
    path.lineTo(0f, r)
    path.arcTo(
        rect = Rect(0f, 0f, 2 * r, 2 * r),
        startAngleDegrees = 180f,
        sweepAngleDegrees = 90f,
        forceMoveTo = false
    )
    path.close()
    return path
}

private fun formatUnit(value: Long, singular: String, plural: String): String {
    return "$value ${if (value == 1L) singular else plural}"
}
