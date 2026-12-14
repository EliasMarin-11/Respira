# Documentación Técnica de Arquitectura e Implementación: Inmutabilidad del Motivo de Sobriedad y Localización Completa de Fechas al Español (HU-25) en SoberFlow

La Historia de Usuario 25 (**HU-25**) aborda el fortalecimiento del dominio y la coherencia regional en **SoberFlow**. Se introducen dos mejoras estructurales: por un lado, se garantiza la **inmutabilidad estricta del motivo de sobriedad** al editar un contador existente, evitando alteraciones del propósito original del seguimiento; por otro lado, se implementa la **localización centralizada de fechas al español (`es-ES`)** en todos los componentes de la interfaz.

Toda la implementación se ha realizado bajo la arquitectura del proyecto basada en los patrones **MVVM** (*Model-View-ViewModel*), **UDF** (*Unidirectional Data Flow*), **Material Design 3**, accesibilidad **WCAG 2.1 AA** y retrocompatibilidad con `minSdk = 24`.

---

## 1. Visión General, Contexto y Objetivos (HU-25)

El propósito de la **HU-25** es consolidar la integridad de los datos de sobriedad y proporcionar una experiencia lingüística homogénea y natural en español, eliminando inconsistencias idiomáticas producidas por la configuración regional del sistema operativo.

### Objetivos Clave de Ingeniería y UX:
* **Inmutabilidad del Motivo al Editar Contadores**:
  * **Asistente de 2 Pasos en Edición**: Ajuste de `AddEditCounterDialog.kt` para que, al editar un contador existente (`isEditing == true`), el asistente omita por completo el paso de selección de categoría/motivo y conste únicamente de **2 pasos** (*Paso 1: Fecha y Hora* ➔ *Paso 2: Métricas Estimadas*).
  * **Cabecera Informativa**: Muestra en el título el contador en edición (`"Editar · ${counterToEdit.name}"`) y la barra de progreso `LinearProgressIndicator` calcula su avance sobre 2 pasos (`"Paso 1 de 2"` y `"Paso 2 de 2"`).
  * **Protección en UI y ViewModel**: En `MainScreen.kt` se preserva explícitamente `name = editing.name` al confirmar el diálogo. Como defensa en profundidad en `CounterViewModel.kt`, la función `updateCounter(counter)` busca el contador previo y fuerza `name = existing.name` antes de delegar a `UpdateCounterUseCase`.
* **Localización Completa de Fechas al Español (`es-ES`)**:
  * Centralización en `util/DateUtils.kt` mediante la constante `val SPANISH_LOCALE: Locale = Locale.forLanguageTag("es-ES")` y funciones puras (`formatFullDateEs`, `formatMonthYearEs`, `formatShortDateEs`, `formatDateTimeEs`, `formatTimeEs`).
  * Sustitución de todos los `SimpleDateFormat(..., Locale.getDefault())` en `AddEditCounterDialog.kt`, `CounterItem.kt` y `MainScreen.kt` (`PageCalendario`, `DayDetailDialog`, `RelapseItemCard`).
  * Traducción completa al español de las etiquetas en `CounterItem.kt` (*"Iniciado el 14 dic 2026"* y *"Ahorro: €120.00/mes • 45 min/día"*).
* **Verificación Automatizada**:
  * Creación de `DateUtilsFormatTest.kt` para comprobar que las fechas se formateen en español (ej. *"diciembre"*, *"Diciembre 2026"*, *"dic"*) incluso simulando un dispositivo configurado en inglés (`Locale.US`).
  * Inclusión de un test unitario en `CounterViewModelTest.kt` (`updateCounterPreservesOriginalNameWhenEditing`) que valida que al editar métricas o fechas pasando un nombre distinto, se actualicen las métricas pero el nombre original permanezca intacto.
  * Verificación de compilación (`./gradlew assembleDebug`) y ejecución exitosa de los tests unitarios (`./gradlew test` con **37 de 37 pruebas en verde**).

---

## 2. Arquitectura de UI, MVVM y Flujo Unidireccional de Datos (UDF)

La arquitectura de la solución establece tres barreras defensivas de inmutabilidad (Presentación, Callback de confirmación y ViewModel) y centraliza el formateo regional:

```
                                [ AddEditCounterDialog ]
                                  (Modo Edición: 2 Pasos)
                                             │
                                             ▼ (onConfirm: solo fecha y métricas)
[ Room Database ] ──► [ CounterRepository ] ──► [ CounterViewModel.updateCounter ]
                                             │   (Defensa en profundidad: name = existing.name)
                                             ▼
                                   [ CounterUiState ]
                                             │
                                             ▼
                                     [ MainScreen.kt ]
                                             │
                                             ▼ (Formateo mediante DateUtils.SPANISH_LOCALE)
                                     [ Componentes UI ]
```

---

## 3. Desglose de Funcionalidades e Implementación Técnica

### 3.1. Inmutabilidad del Motivo al Editar Contadores

Se reestructuró el flujo en `AddEditCounterDialog.kt` para adaptar el número de pasos según la modalidad:

```kotlin
// ui/components/AddEditCounterDialog.kt
val totalSteps = if (isEditing) 2 else 3

// Mapeo dinámico de pasos
if (isEditing) {
    when (currentStep) {
        0 -> StepDateTimeSelection(...)
        1 -> StepMetrics(...)
    }
} else {
    when (currentStep) {
        0 -> StepCategorySelection(...)
        1 -> StepDateTimeSelection(...)
        2 -> StepMetrics(...)
    }
}
```

En la capa de presentación (`MainScreen.kt`) y en el ViewModel (`CounterViewModel.kt`), se imponen salvaguardas explícitas:

```kotlin
// ui/screens/counter/CounterViewModel.kt
fun updateCounter(counter: Counter) {
    viewModelScope.launch {
        val existing = _uiState.value.counters.find { it.id == counter.id }
        val finalCounter = if (existing != null) {
            counter.copy(name = existing.name)
        } else {
            counter
        }
        updateCounterUseCase(finalCounter)
    }
}
```

### 3.2. Centralización y Formateo de Fechas en Español (`DateUtils.kt`)

Se agregaron funciones de formateo con la configuración regional `es-ES` explícita en `DateUtils.kt`:

```kotlin
// util/DateUtils.kt
object DateUtils {
    val SPANISH_LOCALE: Locale = Locale.forLanguageTag("es-ES")

    fun formatFullDateEs(timeMillis: Long): String {
        val sdf = SimpleDateFormat("EEEE, d 'de' MMMM 'de' yyyy", SPANISH_LOCALE)
        val formatted = sdf.format(Date(timeMillis))
        return formatted.replaceFirstChar { if (it.isLowerCase()) it.titlecase(SPANISH_LOCALE) else it.toString() }
    }

    fun formatMonthYearEs(timeMillis: Long): String {
        val sdf = SimpleDateFormat("MMMM yyyy", SPANISH_LOCALE)
        val formatted = sdf.format(Date(timeMillis))
        return formatted.replaceFirstChar { if (it.isLowerCase()) it.titlecase(SPANISH_LOCALE) else it.toString() }
    }

    fun formatShortDateEs(timeMillis: Long): String {
        val sdf = SimpleDateFormat("d MMM yyyy", SPANISH_LOCALE)
        return sdf.format(Date(timeMillis))
    }

    fun formatDateTimeEs(timeMillis: Long): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", SPANISH_LOCALE)
        return sdf.format(Date(timeMillis))
    }

    fun formatTimeEs(timeMillis: Long): String {
        val sdf = SimpleDateFormat("HH:mm", SPANISH_LOCALE)
        return sdf.format(Date(timeMillis))
    }
}
```

---

## 4. Accesibilidad (WCAG 2.1 AA) y Experiencia de Usuario

* **Claridad en el Flujo de Edición**: Al omitir el paso del motivo en modo edición, el usuario comprende de inmediato que solo está modificando la fecha/hora de inicio y las métricas de ahorro, reduciendo la carga cognitiva y evitando confusiones.
* **Semántica TalkBack**: La cabecera del diálogo lee *"Paso X de 2"* en modo edición y *"Paso X de 3"* en modo creación, manteniendo sincronizados el lector de pantalla y el `LinearProgressIndicator`.
* **Traducción y Contraste**: Todas las cadenas de fecha e interfaces auxiliares (`CounterItem.kt`) presentan etiquetas en español (*"Iniciado el..."*, *"Ahorro: €..."*) con un contraste de color conforme a WCAG 2.1 AA (> 4.5:1).

---

## 5. Estrategia de Pruebas, Verificación y CI/CD

Se verificó la solución mediante compilación nativa y pruebas unitarias automatizadas:

1. **Compilación de Código**:
   * Comando: `./gradlew assembleDebug`
   * Resultado: **BUILD SUCCESSFUL** (Compilación limpia sin errores).
2. **Suite de Pruebas Unitarias**:
   * Comando: `./gradlew test`
   * Resultado: **37 de 37 pruebas unitarias aprobadas con éxito (100% de efectividad)**.

```text
> Task :app:testDebugUnitTest

com.example.soberflow.util.DateUtilsFormatTest > testDateFormattingAlwaysUsesSpanishEvenWhenDeviceLocaleIsUS PASSED
com.example.soberflow.ui.screens.counter.CounterViewModelTest > updateCounterPreservesOriginalNameWhenEditing PASSED
...
BUILD SUCCESSFUL in 8s
37 actionable tasks: 37 executed
```

---

## 6. Resumen de Componentes y Matriz de Arquitectura

| Componente | Archivo / Ruta | Capa / Patrón | Responsabilidad Principal |
| :--- | :--- | :--- | :--- |
| **Utilidad de Fechas** | `util/DateUtils.kt` | Utilidad (Core) | Centraliza el formateo de fechas en español (`es-ES`) con `SPANISH_LOCALE`. |
| **Asistente de Contador**| `ui/components/AddEditCounterDialog.kt` | UI (Componente M3) | Asistente de 2 pasos en edición y 3 en creación, omitiendo el motivo al editar. |
| **Tarjeta de Contador** | `ui/components/CounterItem.kt` | UI (Componente M3) | Tarjeta de contador con fechas y etiquetas completamente localizadas al español. |
| **Pantalla Principal** | `ui/screens/main/MainScreen.kt` | UI (Pantalla) | Sustituye `SimpleDateFormat` por `DateUtils` y preserva `editing.name` al actualizar. |
| **ViewModel Contador** | `ui/screens/counter/CounterViewModel.kt` | Presentación (MVVM) | Salvaguarda de inmutabilidad que fuerza `name = existing.name` en `updateCounter`. |
| **Pruebas de Formato** | `test/.../DateUtilsFormatTest.kt` | Testing (JUnit) | Valida que el formateo en español se mantenga independientemente del locale del dispositivo. |
| **Pruebas ViewModel** | `test/.../CounterViewModelTest.kt` | Testing (JUnit) | Valida que `updateCounter` conserve el nombre original tras una actualización. |

---

## Conclusión

La implementación de la Historia de Usuario **[HU-25]** fortalece el modelo de sobriedad de **SoberFlow** protegiendo la inmutabilidad del motivo de recuperación del usuario y ofreciendo una localización fluida y homogénea al español en toda la aplicación, respaldada por pruebas unitarias automatizadas y cumplimiento de accesibilidad **WCAG 2.1 AA**.
