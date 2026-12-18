package com.example.soberflow.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import com.example.soberflow.domain.model.RelapseQuotes
import com.example.soberflow.ui.components.RelapseImages
import com.example.soberflow.ui.theme.EmeraldAccent
import kotlinx.coroutines.delay

/**
 * Pantalla de reflexión empática post-recaída con secuencia cronológica estricta y refinada (HU-23).
 * Fases:
 * 1. Fundido inicial lento a blanco (1400ms).
 * 2. Aparición suave y pausada de la imagen (con escala dinámica) y la frase más fina.
 * 3. Aparición del botón más grande "Volver a empezar" tras 2000ms de pausa.
 * 4. Salida y reinicio al pulsar el botón.
 */
@Composable
fun RelapseReflectionScreen(
    onRestartJourney: () -> Unit,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    modifier: Modifier = Modifier
) {
    val quote = remember { RelapseQuotes.getRandomQuote() }
    val leafInfo = remember { RelapseImages.getRandomLeaf() }
    val imageRes = if (isDarkTheme) leafInfo.darkDrawableRes else leafInfo.drawableRes

    // Imagen base más grande (200.dp) multiplicada por el factor de escala de la hoja elegida
    val baseImageSize = 200.dp
    val actualImageSize = baseImageSize * leafInfo.sizeMultiplier

    val screenAlpha = remember { Animatable(0f) }
    val contentAlpha = remember { Animatable(0f) }
    val buttonAlpha = remember { Animatable(0f) }

    var isClosing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        // Fase 1: Fundido inicial lento y pausado (1400 ms)
        screenAlpha.animateTo(1f, animationSpec = tween(1400))

        // Fase 2: Aparición gradual de la imagen y la frase (1000 ms)
        contentAlpha.animateTo(1f, animationSpec = tween(1000))

        // Fase 3: Pausa de 2000 ms para reflexión
        delay(2000)

        // Fase 4: Aparición suave del botón principal (800 ms)
        buttonAlpha.animateTo(1f, animationSpec = tween(800))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .alpha(screenAlpha.value),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.alpha(contentAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Imagen de hoja más grande con escalado dinámico (hoja cayendo y muchas hojas ocupan más espacio)
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = "Hoja reflexiva",
                    modifier = Modifier.size(actualImageSize)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Frase más pequeña y con tipografía más fina (Light, 16.sp)
                Text(
                    text = quote,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp
                )
            }

            Spacer(modifier = Modifier.height(64.dp))

            // Botón "Volver a empezar" más grande y destacado
            Box(modifier = Modifier.alpha(buttonAlpha.value)) {
                Button(
                    onClick = {
                        if (!isClosing) {
                            isClosing = true
                            onRestartJourney()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 60.dp)
                ) {
                    Text(
                        text = "Volver a empezar",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}
