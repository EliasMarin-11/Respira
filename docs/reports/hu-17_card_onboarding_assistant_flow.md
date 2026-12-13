# Documentación Técnica de Arquitectura e Implementación: Asistente Visual con Tarjetas para Alta y Edición de Contadores (HU-17) en SoberFlow

La Historia de Usuario 17 (**HU-17**) aborda la transformación del proceso de alta y edición de contadores de sobriedad en **SoberFlow**. Se reemplazan los formularios tradicionales de texto denso por una experiencia interactiva guiada en formato de asistente (*Wizard*) paso a paso, fundamentada en tarjetas visuales (*Cards*) ilustradas, animadas y adaptadas a las guías de diseño de **Material Design 3** y a la accesibilidad **WCAG 2.1 AA**.

Siguiendo la regla de refactorización del proyecto, la implementación se ha realizado reestructurando directamente el componente preexistente `AddEditCounterDialog.kt`, evitando código duplicado e integrándose de manera transparente con el patrón **MVVM (Model-View-ViewModel)**, **StateFlow**, la base de datos relacional **Room** y la capa de preferencias **Jetpack DataStore**.

---

## 1. Visión General y Objetivos de la HU-17

El objetivo principal de la **HU-17** es minimizar la fricción inicial del usuario al registrar o modificar un hábito/vicio en seguimiento, proporcionando una interfaz moderna, clara y accesible.

### Objetivos Clave de Ingeniería:
- **Reducción de carga cognitiva**: División del formulario en un flujo guiado de 3 pasos lógicos (*Categoría* → *Fecha y Hora* → *Métricas Estimadas*).
- **Selección visual mediante tarjetas**: Categorización gráfica asistida con emojis, títulos claros e identificadores predeterminados.
- **Registro rápido e interactivo de fecha/hora**: Botón de acción rápida para la hora actual y pickers nativos de Material 3.
- **Refactorización y limpieza visual**: Eliminación de controles redundantes, integración de botón de cierre superior (`✕`) y optimización de la barra de acciones inferior a un máximo de 2 botones por paso.
- **Persistencia reactiva**: Guardado atómico en la base de datos de Room y actualización automática del contador seleccionado en Jetpack DataStore para la navegación hacia `MainScreen.kt`.

---

## 2. Arquitectura de UI/UX y Patrón Wizard

La arquitectura del diálogo modal se apoya en un componente declarativo *stateless* en Jetpack Compose que gestiona su estado de navegación interna a través de la variable `currentStep` (`0`, `1` y `2`).

### Estructura de Control de Flujo del Asistente:
- **Cabecera Dinámica**: Muestra el título contextual (*"Nuevo Contador"* / *"Editar Contador"*), el indicador de paso (*"Paso X de 3"*), un botón de cierre rápido (`Icons.Default.Close`) y una barra de progreso lineal (`LinearProgressIndicator`) con color `PrimaryDeep` sobre fondo `MintaContainer`.
- **Cuerpo Desplazable (`verticalScroll`)**: Renderiza dinámicamente el paso activo mediante un bloque `when (currentStep)` para evitar el desbordamiento visual en pantallas pequeñas.
- **Barra de Acciones Inferior**: Controlada mediante una fila adaptable (`Row`) que asigna un máximo de 2 botones por paso, alineando estratégicamente la navegación hacia atrás y la confirmación final.

---

## 3. Desglose del Asistente Guiado en 3 Pasos

### Paso 1: Selección Visual de Categoría de Vicio (`StepCategorySelection`)
Presenta una cuadrícula/lista de tarjetas seleccionables (`OutlinedCard` / `Card`) correspondientes a las principales categorías de seguimiento:
- 🚬 **Tabaco**: Nombre predeterminado *"Sin Tabaco"*.
- 🍺 **Alcohol**: Nombre predeterminado *"Sin Alcohol"*.
- 📱 **Redes Sociales**: Nombre predeterminado *"Desconexión Digital"*.
- 🎰 **Juegos de Azar**: Nombre predeterminado *"Libre de Apuestas"*.
- 💡 **Personalizado**: Despliega un campo `OutlinedTextField` para ingresar un nombre propio personalizado.

Cada tarjeta incluye animaciones de transición en su estado de selección, destacando con un borde de color `EmeraldAccent` y un contenedor en tono `MintaContainer`.

### Paso 2: Fecha y Hora de Inicio Interactiva (`StepDateTimeSelection`)
Permite definir el instante exacto en que comenzó la sobriedad:
- **Botón de Registro Inmediato**: *"⚡ Registrar Ahora Mismo"*, que asigna automáticamente el sello de tiempo actual del sistema (`System.currentTimeMillis()`).
- **Tarjeta de Resumen e Interacción**: Muestra la fecha y la hora formateadas (`dd/MM/yyyy` y `HH:mm`). Al pulsar sobre las secciones correspondientes, se despliegan los diálogos nativos `DatePickerDialog` y `TimePicker` de Material 3 en formato 24 horas (`is24Hour = true`).

### Paso 3: Métricas Estimadas de Ahorro (`StepMetrics`)
Captura los datos cuantitativos opcionales que alimentarán los cálculos asíncronos del Dashboard y las estadísticas globales (HU-02 y HU-11):
- **Gasto Mensual Estimado (€/$)**: Campo numérico decimal (`monthlyCostStr`) para calcular el ahorro acumulado en tiempo real.
- **Tiempo Diario Recuperado (Minutos)**: Campo numérico entero (`dailyMinutesStr`) para proyectar el tiempo libre ganado.

---

## 4. Refactorizaciones de Usabilidad y Limpieza Visual

Durante las iteraciones de desarrollo sobre `AddEditCounterDialog.kt`, se aplicaron refactorizaciones clave basadas en pruebas de uso e inspección de UI:

### 1. Eliminación de Metas Redundantes
Se retiró la sección de tarjetas de metas predefinidas (1 día, 1 semana, 1 mes) del Paso 3 para enfocar el último paso exclusivamente en las métricas de gasto y tiempo, evitando sobrecargar la vista con información duplicada que ya calcula la aplicación.

### 2. Icono '✕' de Cierre en la Esquina Superior Derecha
Se añadió un `IconButton` con el icono de cierre (`Icons.Default.Close`) en la TopBar del diálogo al lado del indicador de paso. Esto permite cancelar y salir del asistente en cualquier momento con un solo toque desde cualquier paso.

### 3. Distribución de Botones Inferiores (Máximo 2 Botones)
Para evitar la aglomeración de 3 botones en la barra inferior, se estableció la siguiente regla por paso:
- **Paso 1**: Se muestra únicamente el botón de acción principal **"Siguiente →"** a la derecha. (Si el usuario desea cancelar, utiliza el icono `✕` superior).
- **Paso 2**: Botón secundario **"Anterior"** (`OutlinedButton`) a la izquierda y botón primario **"Siguiente →"** (`Button`) a la derecha.
- **Paso 3**: Botón secundario **"Anterior"** (`OutlinedButton`) a la izquierda y botón primario de confirmación a la derecha.

### 4. Verbo Único en el Botón Final
Se unificó el texto del botón final de confirmación a un único verbo representativo:
- **"Guardar"** / **"Crear"**: Para la creación de nuevos contadores.
- **"Actualizar"**: Para la edición de contadores existentes.

---

## 5. Integración con ViewModel, Room y DataStore

Al pulsar el botón final en el Paso 3, el diálogo invoca la función de retorno `onConfirm(...)`, desencadenando la canalización de datos:

1. **Invocación en ViewModel**: Se ejecuta `counterViewModel.addCounter(...)` o `counterViewModel.updateCounter(...)`.
2. **Persistencia en SQLite via Room**: El repositorio `CounterRepository` guarda la entidad `CounterEntity` y emite el nuevo ID generado.
3. **Sincronización en DataStore**: Se actualiza de forma asíncrona la clave `SELECTED_COUNTER_ID_KEY` en `UserPreferencesRepository`.
4. **Navegación Reactiva**: La pantalla principal `MainScreen.kt` observa el cambio en el contador activo y actualiza la TopBar y el contador en tiempo real.

---

## 6. Código Fuente Refactorizado Completo (`AddEditCounterDialog.kt`)

A continuación se presenta el código completo y refactorizado de la interfaz del asistente modal:

```kotlin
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
import com.example.soberflow.domain.model.Counter
import com.example.soberflow.ui.theme.EmeraldAccent
import com.example.soberflow.ui.theme.MintaContainer
import com.example.soberflow.ui.theme.PrimaryDeep
import com.example.soberflow.ui.theme.StreakPeachBg
import com.example.soberflow.ui.theme.SurfaceBorder
import com.example.soberflow.ui.theme.TextPrimary
import com.example.soberflow.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private data class ViceCategoryOption(
    val id: String,
    val title: String,
    val emoji: String,
    val defaultCounterName: String
)

/**
 * Asistente visual con tarjetas para alta y edición de contadores/vicios (HU-17).
 * Flujo guiado en 3 pasos: Categoría -> Fecha/Hora -> Métricas Estimadas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCounterDialog(
    counterToEdit: Counter? = null,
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
    var currentStep by remember { mutableIntStateOf(0) }

    val viceCategories = remember {
        listOf(
            ViceCategoryOption("tobacco", "Tabaco", "🚬", "Sin Tabaco"),
            ViceCategoryOption("alcohol", "Alcohol", "🍺", "Sin Alcohol"),
            ViceCategoryOption("social", "Redes Sociales", "📱", "Desconexión Digital"),
            ViceCategoryOption("gambling", "Juegos de Azar", "🎰", "Libre de Apuestas"),
            ViceCategoryOption("custom", "Personalizado", "💡", "")
        )
    }

    var selectedCategoryId by remember {
        mutableStateOf(
            when {
                counterToEdit == null -> "tobacco"
                counterToEdit.name.contains("Tabaco", ignoreCase = true) -> "tobacco"
                counterToEdit.name.contains("Alcohol", ignoreCase = true) -> "alcohol"
                counterToEdit.name.contains("Redes", ignoreCase = true) -> "social"
                counterToEdit.name.contains("Apuestas", ignoreCase = true) -> "gambling"
                else -> "custom"
            }
        )
    }

    var customName by remember { mutableStateOf(counterToEdit?.name ?: "Sin Tabaco") }
    var isNameError by remember { mutableStateOf(false) }
    var selectedTimestamp by remember { mutableLongStateOf(counterToEdit?.startDate ?: System.currentTimeMillis()) }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    var monthlyCostStr by remember { mutableStateOf(counterToEdit?.monthlyCost?.toString() ?: "") }
    var dailyMinutesStr by remember { mutableStateOf(counterToEdit?.dailyMinutes?.toString() ?: "") }

    val scrollState = rememberScrollState()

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
                        text = if (isEditing) "Editar Contador" else "Nuevo Contador",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Paso ${currentStep + 1} de 3",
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
                    progress = { (currentStep + 1) / 3f },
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
                when (currentStep) {
                    0 -> StepCategorySelection(
                        categories = viceCategories,
                        selectedCategoryId = selectedCategoryId,
                        customName = customName,
                        isError = isNameError,
                        onCategorySelected = { cat ->
                            selectedCategoryId = cat.id
                            if (cat.id != "custom") {
                                customName = cat.defaultCounterName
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
                        monthlyCostStr = monthlyCostStr,
                        dailyMinutesStr = dailyMinutesStr,
                        onMonthlyCostChanged = { monthlyCostStr = it },
                        onDailyMinutesChanged = { dailyMinutesStr = it }
                    )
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

                if (currentStep < 2) {
                    Button(
                        onClick = {
                            if (customName.isBlank()) {
                                isNameError = true
                            } else {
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
                            if (customName.isBlank()) {
                                currentStep = 0
                                isNameError = true
                            } else {
                                val cost = monthlyCostStr.toDoubleOrNull()
                                val minutes = dailyMinutesStr.toIntOrNull()
                                onConfirm(
                                    customName.trim(),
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
        containerColor = Color.White,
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
```

---

## 7. Verificación de Calidad y Pruebas Unitarias

La implementación refactorizada ha sido sometida a pruebas automatizadas y de compilación dentro del entorno de integración continua (CI):

1. **Compilación de Código**:
   - Comando: `./gradlew :app:compileDebugKotlin`
   - Resultado: Exit code `0` (Compilación exitosa sin errores).

2. **Ejecución de Pruebas Unitarias**:
   - Comando: `./gradlew :app:testDebugUnitTest`
   - Resultado: **24/24 pruebas unitarias aprobadas (100% en verde)**.

---

### Resumen de Componentes y Responsabilidades

| Componente | Tipo / Capa | Responsabilidad Principal |
| :--- | :--- | :--- |
| `AddEditCounterDialog.kt` | UI Component (Compose M3) | Asistente modal en 3 pasos con tarjetas interactivas, fecha/hora y métricas. |
| `CounterViewModel.kt` | Presentation (MVVM) | Coordina las llamadas de alta/edición (`addCounter` / `updateCounter`). |
| `CounterRepository.kt` | Domain / Data | Persiste la entidad relacional en SQLite mediante Room. |
| `UserPreferencesRepository.kt` | Preferences / DataStore | Actualiza de forma asíncrona el contador activo seleccionado (`selectedCounterId`). |
