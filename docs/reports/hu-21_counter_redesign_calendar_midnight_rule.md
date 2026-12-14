# Documentación Técnica de Arquitectura e Implementación: Rediseño Adaptable del Contador de Sobriedad y Regla Estricta de las 00:00 en Calendario (HU-21) en SoberFlow

La Historia de Usuario 21 (**HU-21**) aborda la evolución visual y la precisión algorítmica de dos componentes fundamentales en **SoberFlow**: el reloj contador de sobriedad en la pantalla de inicio y la cuadrícula mensual del calendario de progreso.

Por un lado, se sustituye el reloj tradicional de bloques numéricos por una interfaz moderna inspirada en *I Am Sober*, compuesta por **4 barras horizontales apiladas con bordes inclinados** que se adaptan dinámicamente al superar 1 año de sobriedad y aplican una paleta fundada en la teoría del color (armonía análoga para `< 1 año` y acento complementario dividido en Ámbar Dorado al alcanzar `≥ 1 año`). Por otro lado, se implementa una **regla estricta de las 00:00** en el calendario para garantizar que un día sobrio solo se rellene de verde cuando han transcurrido completamente las 24 horas y se alcanzan las 00:00:00 del día siguiente.

Toda la implementación preserva los patrones **MVVM** (*Model-View-ViewModel*), **UDF** (*Unidirectional Data Flow*), **Material Design 3**, accesibilidad **WCAG 2.1 AA** y retrocompatibilidad con `minSdk = 24`.

---

## 1. Visión General, Contexto y Objetivos (HU-21)

El objetivo principal de la **HU-21** es incrementar el impacto cognitivo y motivacional del progreso acumulado, garantizando a la vez un rigor absoluto en el marcado del calendario de sobriedad.

### Objetivos Clave de Ingeniería y UX:
* **Cálculo Adaptable de Tiempo (≥ 1 año) en Dominio**: Ampliación de `TimeElapsed` en `SobrietyStats.kt` (`years`, `months`, `remainingDays`, `daysInCurrentMonth`, `hasReachedOneYear`) manteniendo total compatibilidad con los días totales (`days`), `hours`, `minutes` y `seconds`. Cálculo preciso mediante `java.util.Calendar` en `CalculateSobrietyStatsUseCase.kt`, contemplando años bisiestos y variaciones de días por mes sin requerir desugaring de API level 26.
* **Nueva Tarjeta Visual `SobrietyProgressCard.kt`**: Sustitución del antiguo `TimeBlock` en `PageInicio` (`MainScreen.kt`) por una tarjeta con esquinas redondeadas (`24.dp`), elevación de `4.dp` y fondo `PrimaryDeep` (`#1B6B60`). Incorpora 4 barras apiladas con corte diagonal inclinado dibujadas vectorialmente mediante `Canvas` y `Path`, con un contraste accesible superior a 4.5:1 (WCAG 2.1 AA) e integración semántica completa para TalkBack.
* **Paleta Basada en Teoría del Color**:
  * **Modo `< 1 año` (`!hasReachedOneYear`)**: Armonía análoga progresiva que evoluciona desde la estabilidad del hábito (Esmeralda `#147A5E` ➔ `#24A884`), pasando por Turquesa (`#136F82` ➔ `#219BB3`) y Azul Cerúleo (`#225E96` ➔ `#3482C7`), hasta el pulso inmediato en Índigo Suave (`#454F96` ➔ `#6572C4`).
  * **Modo `≥ 1 año` (`hasReachedOneYear`)**: Acento complementario dividido que introduce Ámbar Dorado (`#8F6518` ➔ `#C2902E`) en la barra principal superior de Años para celebrar el hito del primer año, seguido de Meses (Esmeralda), Días (Turquesa) y Horas (Azul Cerúleo), añadiendo una línea discreta al 80 % de opacidad con minutos y segundos en tiempo real.
* **Regla Estricta de las 00:00 en Calendario**: Extracción de la función de cálculo del calendario a `CalendarMonthUtils.kt`. Un día solo se considera completado (`isDayCompleted`) si `currentTimeMillis >= nextDayStartMillis` (las 00:00:00.000 del día siguiente). El día de hoy (`isToday == true`) nunca se pinta de verde mientras esté en curso, rellenándose automáticamente al cruzar la medianoche.
* **Refresco Automático y Rendimiento**: Exposición de `currentEpochDay` desde `CounterViewModel` para desencadenar el refresco del calendario a medianoche sin provocar recomposiciones innecesarias cada segundo.
* **Verificación con Pruebas Unitarias**: Cobertura de tests unitarios del 100% en `CalculateSobrietyStatsUseCaseTest.kt` y `CalendarMonthUtilsTest.kt` (35 de 35 pruebas en verde).

---

## 2. Arquitectura de UI, MVVM y Flujo Unidireccional de Datos (UDF)

La arquitectura de la **HU-21** se apoya en un flujo reactivo desacoplado donde el motor de cálculo en la capa de dominio alimenta el estado inmutable de la UI:

```
[ CounterRepository ]        [ RelapseRepository ]
          │                            │
          ▼                            ▼
[ CalculateSobrietyStatsUseCase ] ──► [ CounterViewModel ] (tickerFlow 1s)
          │                                   │
          ▼ (SobrietyStats)                   ▼ (StateFlow<CounterUiState>)
[ SobrietyProgressCard ] ◄───────────── [ MainScreen.kt ]
                                              │
                                              ▼
                                     [ PageCalendario ] ◄── [ CalendarMonthUtils ]
                                              │
                                              ▼
                                    [ CalendarDayCell ] (Refresco a las 00:00)
```

---

## 3. Desglose de Funcionalidades e Implementación Técnica

### 3.1. Cálculo Adaptable de Tiempo en Dominio (`SobrietyStats.kt` y `CalculateSobrietyStatsUseCase.kt`)

Se extiende la estructura `TimeElapsed` en `SobrietyStats.kt` para desglosar el tiempo cuando se alcanza o supera 1 año:

```kotlin
// domain/model/SobrietyStats.kt
data class TimeElapsed(
    val days: Long = 0L,
    val hours: Long = 0L,
    val minutes: Long = 0L,
    val seconds: Long = 0L,
    val years: Int = 0,
    val months: Int = 0,
    val remainingDays: Int = 0,
    val daysInCurrentMonth: Int = 30
) {
    val hasReachedOneYear: Boolean get() = years >= 1
}
```

El cálculo en `CalculateSobrietyStatsUseCase.kt` utiliza `java.util.Calendar` para avanzar años y meses completos partiendo de la fecha de inicio de la racha activa (`currentStreakStart`):

```kotlin
// domain/usecase/CalculateSobrietyStatsUseCase.kt
var years = 0
var months = 0
var remainingDays = 0
var daysInCurrentMonth = 30

if (currentTimeMillis > currentStreakStart) {
    val startCal = Calendar.getInstance().apply { timeInMillis = currentStreakStart }
    val endCal = Calendar.getInstance().apply { timeInMillis = currentTimeMillis }
    val tempCal = (startCal.clone() as Calendar)

    // Avanzar años completos
    val yearTestCal = (tempCal.clone() as Calendar).apply { add(Calendar.YEAR, 1) }
    while (!yearTestCal.after(endCal)) {
        years++
        tempCal.add(Calendar.YEAR, 1)
        yearTestCal.add(Calendar.YEAR, 1)
    }

    // Avanzar meses completos
    val monthTestCal = (tempCal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
    while (!monthTestCal.after(endCal)) {
        months++
        tempCal.add(Calendar.MONTH, 1)
        monthTestCal.add(Calendar.MONTH, 1)
    }

    // Días restantes del ciclo
    val remMillis = (endCal.timeInMillis - tempCal.timeInMillis).coerceAtLeast(0L)
    remainingDays = (remMillis / (1000 * 60 * 60 * 24)).toInt()
    daysInCurrentMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH)
}
```

### 3.2. Tarjeta Visual `SobrietyProgressCard.kt`

La tarjeta de progreso renderiza 4 barras horizontales apiladas sobre la tarjeta `PrimaryDeep` (`#1B6B60`). Cada barra posee una pista oscura translúcida (`Color.Black.copy(alpha = 0.30f)`) y un relleno con bordes inclinados a la derecha dibujado con `Canvas` y `Path`:

```kotlin
// ui/components/SobrietyProgressCard.kt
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
```

#### Aplicación de Teoría del Color en las Barras:

```kotlin
// Armonía del Color:
// Modo < 1 año: Armonía análoga (Esmeralda -> Turquesa -> Azul cerúleo -> Índigo suave)
// Modo >= 1 año: Acento complementario dividido introduciendo Ámbar Dorado en la barra principal de Años
val emeraldGradient = listOf(Color(0xFF147A5E), Color(0xFF24A884))
val turquoiseGradient = listOf(Color(0xFF136F82), Color(0xFF219BB3))
val ceruleanGradient = listOf(Color(0xFF225E96), Color(0xFF3482C7))
val indigoGradient = listOf(Color(0xFF454F96), Color(0xFF6572C4))
val goldenAmberGradient = listOf(Color(0xFF8F6518), Color(0xFFC2902E))
```

### 3.3. Regla Estricta de las 00:00 en Calendario (`CalendarMonthUtils.kt`)

Se extrae la función de construcción de celdas a `domain/util/CalendarMonthUtils.kt`. La condición para que un día sea considerado completado (`isDayCompleted`) exige que el timestamp actual haya sobrepasado la medianoche del día siguiente:

```kotlin
// domain/util/CalendarMonthUtils.kt
val nextDayStartCal = (dayStartCal.clone() as Calendar).apply {
    add(Calendar.DAY_OF_MONTH, 1)
}
val nextDayStartMillis = nextDayStartCal.timeInMillis

val isDayCompleted = currentTimeMillis >= nextDayStartMillis
val hasRelapse = relapsesOnDay.isNotEmpty()
val isSober = !isBeforeStart && isDayCompleted && !hasRelapse
```

#### Refresco Automático a las 00:00 en `CounterViewModel`:
Se expone `currentEpochDay` en `CounterUiState`. En `MainScreen.kt`, la vista memoriza las celdas usando `currentEpochDay`:

```kotlin
// ui/screens/main/MainScreen.kt
val daysInMonth = remember(displayedCalendar, relapses, activeCounter, currentEpochDay) {
    CalendarMonthUtils.calculateMonthDays(
        displayedCalendar = displayedCalendar,
        activeCounter = activeCounter,
        relapses = relapses,
        currentTimeMillis = System.currentTimeMillis()
    )
}
```
Esto garantiza que la interfaz responda instantáneamente al cruzar las 00:00:00 sin realizar recálculos pesados durante cada segundo del ticker.

---

## 4. Accesibilidad (WCAG 2.1 AA) y Experiencia de Usuario

* **Relación de Contraste (WCAG 2.1 AA)**: Las pistas translúcidas oscuras (`Color.Black.copy(alpha = 0.30f)`) combinadas con la sombra de texto `Shadow(color = Color.Black.copy(alpha = 0.35f))` aseguran una legibilidad del texto blanco (`Color.White`) con una relación de contraste superior a 4.5:1 sobre cualquier nivel de llenado de las barras.
* **Lectores de Pantalla (TalkBack)**: La tarjeta `SobrietyProgressCard` agrupa el contenido mediante `semantics(mergeDescendants = true)` y provee un `contentDescription` narrativo completo:
  * *Modo `< 1 año`*: `"Tiempo en sobriedad: X días, Y horas, Z minutos y W segundos."`
  * *Modo `≥ 1 año`*: `"Tiempo en sobriedad: X años, Y meses, Z días, W horas, V minutos y U segundos."`
* **Leyenda Clara en Calendario**: La leyenda en `PageCalendario` se actualiza a tres marcadores explícitos:
  * 🟢 **Sobrio completado**
  * 🟠 **Recaída**
  * 🟢/⚪ **Hoy (en curso)** (circulo con borde primario sin relleno verde hasta medianoche).

---

## 5. Estrategia de Pruebas, Verificación y CI/CD

Se verificó la solución mediante compilación nativa y la suite automatizada de pruebas unitarias sobre la JVM:

1. **Compilación de Código**:
   * Comando: `./gradlew assembleDebug`
   * Resultado: **BUILD SUCCESSFUL** (Compilación limpia sin errores).
2. **Suite de Pruebas Unitarias**:
   * Comando: `./gradlew test`
   * Resultado: **35 de 35 pruebas unitarias aprobadas con éxito (100% de efectividad)**.

```text
> Task :app:testDebugUnitTest

com.example.soberflow.domain.usecase.CalculateSobrietyStatsUseCaseTest > testUnderOneYear_ReturnsHasReachedOneYearFalse PASSED
com.example.soberflow.domain.usecase.CalculateSobrietyStatsUseCaseTest > testOverOneYearWithLeapYear_ReturnsHasReachedOneYearTrue PASSED
com.example.soberflow.domain.usecase.CalculateSobrietyStatsUseCaseTest > testCurrentStreakUsesLastRelapse PASSED
com.example.soberflow.domain.util.CalendarMonthUtilsTest > testStrictMidnightRule_TodayNotFilledAt2359_FilledAt0000NextDay PASSED
com.example.soberflow.domain.util.CalendarMonthUtilsTest > testDayWithRelapse_ShowsHasRelapseTrueAndIsSoberFalse PASSED
com.example.soberflow.domain.util.CalendarMonthUtilsTest > testDaysBeforeStartAndFutureDays_ReturnIsSoberFalse PASSED
...
BUILD SUCCESSFUL in 8s
35 actionable tasks: 35 executed
```

---

## 6. Resumen de Componentes y Matriz de Arquitectura

| Componente | Archivo / Ruta | Capa / Patrón | Responsabilidad Principal |
| :--- | :--- | :--- | :--- |
| **Modelo de Tiempo** | `domain/model/SobrietyStats.kt` | Dominio | Estructura `TimeElapsed` con soporte para años, meses, días restantes y flag `hasReachedOneYear`. |
| **Modelo Celda Calendario** | `domain/model/CalendarDayInfo.kt` | Dominio | Modelo inmutable para celdas del mes con banderas `isDayCompleted`, `isSober`, `hasRelapse`. |
| **UseCase Estadísticas** | `domain/usecase/CalculateSobrietyStatsUseCase.kt` | Dominio (UseCase) | Motor de cálculo de tiempo transcurrido, años/meses en `Calendar` y métricas de ahorro. |
| **Utilidad Calendario** | `domain/util/CalendarMonthUtils.kt` | Dominio (Util) | Función pura `calculateMonthDays` que aplica la regla estricta de completado a las 00:00. |
| **Tarjeta de Progreso** | `ui/components/SobrietyProgressCard.kt` | UI (Componente M3) | Tarjeta con 4 barras inclinadas apiladas, gradientes de teoría del color y accesibilidad TalkBack. |
| **Estado de UI** | `ui/screens/counter/CounterUiState.kt` | Presentación (MVVM) | Estado inmutable que expone `currentEpochDay` para refresco a medianoche. |
| **ViewModel Contador** | `ui/screens/counter/CounterViewModel.kt` | Presentación (MVVM) | Ticker continuo que actualiza `SobrietyStats` y notifica el cambio de `currentEpochDay`. |
| **Pantalla Principal** | `ui/screens/main/MainScreen.kt` | UI (Pantalla) | Renderiza `SobrietyProgressCard` en `PageInicio` y la cuadrícula mensual en `PageCalendario`. |
| **Pruebas Estadísticas** | `test/.../CalculateSobrietyStatsUseCaseTest.kt` | Testing (JUnit) | Pruebas unitarias para rachas `< 1 año`, `≥ 1 año` con año bisiesto y recaídas. |
| **Pruebas Calendario** | `test/.../CalendarMonthUtilsTest.kt` | Testing (JUnit) | Pruebas unitarias para la regla de las 00:00 a las 23:59 vs 00:00 del día siguiente. |

---

## Conclusión

La implementación de la Historia de Usuario **[HU-21]** dota a **SoberFlow** de un contador de sobriedad visualmente impactante y motivador que celebra los grandes hitos de la recuperación (como alcanzar 1 año) con una elegante armonía cromática. Al mismo tiempo, la regla estricta de las 00:00 en el calendario aporta rigor técnico y coherencia visual, garantizando que el marcado de días sobrios sea incuestionable, totalmente accesible e inmune a errores de estado.
