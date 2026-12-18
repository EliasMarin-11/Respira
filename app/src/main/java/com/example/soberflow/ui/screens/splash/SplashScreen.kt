package com.example.soberflow.ui.screens.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.soberflow.R
import com.example.soberflow.ui.theme.EmeraldAccent
import kotlinx.coroutines.delay

data class Quote(
    val text: String,
    val author: String
)

val motivationalQuotes = listOf(
    Quote("Un viaje de mil millas comienza con un solo paso.", "Lao Tsé"),
    Quote("No es que tengamos poco tiempo, sino que perdemos mucho.", "Séneca"),
    Quote("La libertad es lo que haces con lo que te han hecho.", "Jean-Paul Sartre"),
    Quote("La disciplina es el puente entre las metas y los logros.", "Jim Rohn"),
    Quote("El mejor momento para plantar un árbol fue hace 20 años. El segundo mejor es ahora.", "Proverbio Chino"),
    Quote("No puedes controlar lo que pasa fuera, pero sí cómo respondes por dentro.", "Marco Aurelio")
)

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Seleccionar cita aleatoria una sola vez al montar la pantalla
    val selectedQuote = remember { motivationalQuotes.random() }

    // Progreso animado de 0f a 1f (0% a 100%)
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Animación suave extendida a 2700 ms (2.7 segundos)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2700)
        )

        delay(300) // Pausa final para completar ~3 segundos en total

        onSplashFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
    ) {
        // 1. Centro — Únicamente el Logo minimalista y la Barra de Carga
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_soberflow_logo),
                contentDescription = "Logotipo de Respira",
                colorFilter = ColorFilter.tint(EmeraldAccent),
                modifier = Modifier.size(150.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))

            // Barra de carga animada
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .fillMaxWidth(0.65f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = EmeraldAccent,
                trackColor = EmeraldAccent.copy(alpha = 0.2f)
            )
        }

        // 2. Pie de página — Frase motivacional destacada
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "\"${selectedQuote.text}\"",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.fillMaxWidth(0.92f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "— ${selectedQuote.author}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldAccent
                )
            )
        }
    }
}