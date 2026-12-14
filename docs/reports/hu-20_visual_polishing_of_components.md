# Informe Técnico de Arquitectura de UI/UX: Refactorización Visual y Componentes M3 (HU-20) en SoberFlow

La evolución de una aplicación móvil nativa orientada a la salud y la sobriedad como **SoberFlow** requiere trascender la mera funcionalidad técnica para ofrecer una experiencia de usuario refinada, empática y visualmente coherente. En la Historia de Usuario 20 (**HU-20**), se ha llevado a cabo una refactorización integral del acabado visual de los componentes de entrada, las tarjetas de reflexión, el formateo de métricas y la estructura cuadriculada del calendario, adoptando los estándares de **Material Design 3** y las pautas de accesibilidad **WCAG 2.1 AA** en **Jetpack Compose**.

Este documento detalla la arquitectura de componentes, las decisiones de diseño gráfico, las funciones de extensión para el formateo de métricas y la estructuración modular de la interfaz en Kotlin.

---

## 1. Objetivos de Refactorización y Principios de Diseño Visual

La refactorización desarrollada en la **HU-20** responde a la necesidad de profesionalizar la interfaz de SoberFlow sin alterar la lógica de negocio ni duplicar componentes existentes. Se han priorizado cuatro pilares fundamentales:

* **Jerarquía Tipográfica y Espaciado Suave**: Incorporación de contenedores con bordes redondeados (`RoundedCornerShape(16.dp)` y `24.dp`), tonos de superficie sutiles de Material 3 y elevaciones tonales armónicas.
* **Componentes de Entrada Estandarizados**: Creación de la caja de texto reutilizable `SoberFlowTextField` con soporte para icono principal (*leadingIcon*), indicadores de unidad (*suffix*), botón automático de limpieza y estados de enfoque/error.
* **Diálogo Empático de Reflexión de Recaídas**: Transformación de la pantalla de registro de recaídas (`RecordRelapseDialog`) en una interfaz de acompañamiento emocional con selecciones rápidas (*FilterChip*) y textos motivadores.
* **Consistencia en la Presentación de Datos**: Implementación de utilidades puras de formateo en `Formatters.kt` para renderizar importes financieros en euros (€) y desgloses de tiempo compuestos (días, horas y minutos).

---

## 2. Componentes de Entrada Personalizados (`SoberFlowTextField.kt`)

Para eliminar la inconsistencia de los campos de texto estándar de la plataforma, se diseñó la función composable `SoberFlowTextField`. Este componente encapsula `OutlinedTextField` aplicando bordes suaves de 16 dp, iluminación dinámica en el borde al enfocar y gestión de mensajes de error o sugerencias flotantes.

```kotlin
package com.example.soberflow.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun SoberFlowTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    suffix: @Composable (() -> Unit)? = null,
    showClearButton: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    hintMessage: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 5,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            label = label?.let {
                { Text(text = it, style = MaterialTheme.typography.bodyMedium) }
            },
            placeholder = placeholder?.let {
                { Text(text = it, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)) }
            },
            leadingIcon = leadingIcon,
            trailingIcon = {
                if (trailingIcon != null) {
                    trailingIcon()
                } else if (showClearButton && value.isNotEmpty()) {
                    IconButton(
                        onClick = { onValueChange("") },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Limpiar texto",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            suffix = suffix,
            isError = isError,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.1f)
            ),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        )

        if (isError && !errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
            )
        } else if (!hintMessage.isNullOrBlank()) {
            Text(
                text = hintMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp)
            )
        }
    }
}
```

---

## 3. Diario de Reflexión de Recaídas (`RecordRelapseDialog.kt`)

El registro de recaídas se ha rediseñado para erradicar cualquier lenguaje o tono punitivo, sustituyéndolo por un diálogo modal de reflexión guiada. El componente utiliza una tarjeta elevada `ElevatedCard` con un mensaje inspirador, chips interactivos `FilterChip` con emojis para seleccionar detonantes emocionales rápidos (Estrés, Ansiedad, Cansancio, etc.) y campos de texto multilínea espaciosos.

```kotlin
package com.example.soberflow.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private data class TriggerPreset(val title: String, val emoji: String)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecordRelapseDialog(
    onDismiss: () -> Unit,
    onConfirm: (trigger: String, note: String) -> Unit
) {
    var trigger by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }

    val presetTriggers = remember {
        listOf(
            TriggerPreset("Estrés", "⚡"),
            TriggerPreset("Ansiedad", "🌧️"),
            TriggerPreset("Presión Social", "👥"),
            TriggerPreset("Cansancio", "😴"),
            TriggerPreset("Tristeza", "😔"),
            TriggerPreset("Aburrimiento", "🌀")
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
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Diario de Reflexión",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Registro honesto y consciente",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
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
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "¿Qué detonante o emoción experimentaste?",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    presetTriggers.forEach { preset ->
                        val isSelected = trigger == preset.title
                        FilterChip(
                            selected = isSelected,
                            onClick = { trigger = if (isSelected) "" else preset.title },
                            label = { Text("${preset.emoji} ${preset.title}") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }

                SoberFlowTextField(
                    value = trigger,
                    onValueChange = { trigger = it },
                    label = "Motivo / Desencadenante *",
                    placeholder = "Ej. Estrés laboral, reunión social",
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Reflexión personal (opcional):",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )

                SoberFlowTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = "Describe lo sucedido y cómo te sientes. Cada tropiezo es una lección para fortalecer tu camino hacia la sobriedad.",
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    },
                    singleLine = false,
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (trigger.isNotBlank()) onConfirm(trigger.trim(), note.trim()) },
                enabled = trigger.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Registrar y Continuar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text("Cancelar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}
```

---

## 4. Motor de Formateo de Métricas (`Formatters.kt`)

Las métricas financieras y temporales requieren un tratamiento homogéneo en el Dashboard, la pantalla de hábitos y las tarjetas del contador activo. Se implementaron dos funciones utilitarias puras en `Formatters.kt` que transforman números crudos en cadenas legibles y adaptadas a la configuración regional.

```kotlin
package com.example.soberflow.util

import java.util.Locale

object Formatters {
    fun formatCurrency(amount: Double, currencySymbol: String = "€"): String {
        val formattedNumber = String.format(Locale.getDefault(), "%.2f", amount)
        return "$formattedNumber $currencySymbol"
    }

    fun formatMinutes(totalMinutes: Long): String {
        if (totalMinutes <= 0) return "0m"
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val mins = totalMinutes % 60

        return when {
            days > 0 -> "${days}d ${hours}h ${mins}m"
            hours > 0 -> "${hours}h ${mins}m"
            else -> "${mins}m"
        }
    }
}
```

---

## 5. Selector de Hora Modal y Calendario de 7 Columnas Fijas

### 5.1. Selector de Hora para Notificaciones (`SoberFlowTimePickerDialog.kt`)
Se encapsuló el `TimePicker` de Material 3 en un `AlertDialog` personalizado que permite al usuario programar su recordatorio diario con formato de 24 horas y botones adaptados a áreas táctiles de 48 dp.

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoberFlowTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onTimeSelected: (hour: Int, minute: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(10.dp))
                Text("Hora del Recordatorio", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                TimePicker(state = timePickerState)
            }
        },
        confirmButton = {
            Button(
                onClick = { onTimeSelected(timePickerState.hour, timePickerState.minute) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Guardar Hora", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                Text("Cancelar")
            }
        },
        shape = RoundedCornerShape(24.dp)
    )
}
```

### 5.2. Cuadrícula de Calendario Fija (7 Columnas L-D)
Para evitar descuadres visuales en la pestaña de calendario, la cuadrícula se estructuró en filas fijas de 7 celdas alineadas con los días de la semana. Los días correspondientes al mes anterior o posterior que completan la vista se muestran en un tono gris tenue (`alpha = 0.25f`) sin círculo de estado, manteniendo perfecta simetría.

| Estado del Día | Renderizado Visual | Accesibilidad Semántica |
| :--- | :--- | :--- |
| **Días fuera del mes activo** | Texto numérico en gris tenue (`alpha = 0.25f`), celda sin fondo. | Deshabilitado en TalkBack para preservar foco en el mes actual. |
| **Día sobrio activo** | Círculo verde esmeralda con número en blanco y negrita. | *"Día X. Día sobrio completado con éxito."* |
| **Día con recaída** | Círculo melocotón/naranja con contorno e icono de aviso. | *"Día X. Recaída registrada."* |
| **Día actual (Hoy)** | Anillo de contorno primario sobre la celda activa. | Identificado como la fecha en curso. |

---

## 6. Resumen de Archivos y Cobertura de Pruebas

La arquitectura refactorizada en la **HU-20** se distribuye en los siguientes archivos clave dentro del proyecto:

| Componente | Ruta del Archivo | Responsabilidad Principal |
| :--- | :--- | :--- |
| **Caja de Texto Reutilizable** | `ui/components/SoberFlowTextField.kt` | Campo de entrada M3 con esquinas redondeadas (16.dp), iconos y validaciones. |
| **Diálogo de Recaídas** | `ui/components/RecordRelapseDialog.kt` | Formulario empático de reflexión con chips de detonantes y textos de apoyo. |
| **Formateador de Métricas** | `util/Formatters.kt` | Funciones puras para formatear moneda (€) y minutos compuestos (Xh Ym). |
| **Selector de Hora** | `ui/components/SoberFlowTimePickerDialog.kt` | Diálogo modal con `TimePicker` M3 de 24 horas para notificaciones. |
| **Cuadrícula de Calendario** | `ui/screens/main/MainScreen.kt` | Renderizado de 7 columnas fijas con días de meses adyacentes en gris tenue. |

### Verificación de Compilación y Calidad
* **Compilación en Kotlin**: Ejecutándose con éxito vía `./gradlew :app:compileDebugKotlin`.
* **Pruebas Unitarias**: Suite de 25/25 pruebas aprobadas mediante `./gradlew :app:testDebugUnitTest`.

Con esta refactorización, **SoberFlow** consolida una interfaz moderna, profesional y accesible alineada con las guías oficiales de Google Material Design 3.
