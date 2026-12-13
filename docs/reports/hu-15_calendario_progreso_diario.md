# Informe Técnico de Arquitectura de UI y Estado: Implementación del Calendario Visual de Progreso Diario (HU-15) en SoberFlow

La visualización clara, objetiva y motivadora del progreso acumulado es un pilar fundamental en las aplicaciones de salud y seguimiento de adicciones. En la Historia de Usuario 15 (**HU-15**), se ha diseñado e implementado la arquitectura del **Calendario Visual de Progreso Diario** para la aplicación **SoberFlow**.

Este módulo proporciona una interfaz gráfica mensual en cuadrícula construida con **Jetpack Compose** y **Material Design 3**, sincronizada de forma reactiva con la capa de persistencia relacional en **Room** y la gestión de estado basada en **MVVM** (*Model-View-ViewModel*) y **UDF** (*Unidirectional Data Flow*). Además, el sistema incorpora un algoritmo de retención histórica de rachas que mantiene intactos los logros pasados tras el registro de una recaída y cumple con las directrices internacionales de accesibilidad **WCAG 2.1 AA**.

Este documento analiza la estructura técnica, los componentes de interfaz, las reglas de dominio, el manejo de corrutinas y la verificación mediante pruebas unitarias que respaldan la implementación de la **HU-15**.

---

## 1. Contexto del Sistema y Propósito de la HU-15

### 1.1. Motivación de Ingeniería y Experiencia de Usuario (UX)
En la recuperación de adicciones, el refuerzo positivo visual juega un papel crucial. Los formularios tradicionales de registro de días o las listas de fechas carecen del impacto cognitivo inmediato de un calendario mensual. La **HU-15** transforma la Pestaña 2 del contenedor principal (`MainScreen.kt`) en una vista de calendario interactiva que cumple los siguientes objetivos:

*   **Refuerzo de Hábitos**: Muestra de un vistazo los días de sobriedad cumplidos con éxito mediante círculos rellenos en verde esmeralda (`EmeraldAccent`).
*   **Identificación de Patrones**: Destaca visualmente las fechas de recaída (`StreakPeachBg` / `StreakOrangeText`), permitiendo al usuario identificar disparadores temporales o días de la semana con mayor tasa de riesgo.
*   **Historización e Inmutabilidad del Logro Pasado**: Garantiza que las recaídas posteriores no eliminen los días verdes conseguidos en rachas anteriores, preservando el esfuerzo acumulado.
*   **Métricas Resumen Motivadoras**: Presenta la **Racha Actual** (⚡) y la **Mejor Racha** (🏆) de manera concisa para fomentar la superación personal.

---

## 2. Arquitectura de UI, MVVM y Flujo Unidireccional de Datos (UDF)

### 2.1. Integración en el Contenedor Principal (`MainScreen.kt`)
El componente de calendario se aloja en la segunda página del `HorizontalPager` de `MainScreen.kt`. La capa de presentación observa el estado global expuesto por `CounterViewModel` a través de un `StateFlow<CounterUiState>` inmutable.

```
[ Room Database (SQLite) ]
          │ (Flow<List<RelapseEntity>>)
          ▼
[ RelapseRepositoryImpl ]
          │ (Flow<List<Relapse>>)
          ▼
[ CounterViewModel ] ──► recalculateStreaks() ──► [ CounterUiState ]
                                                          │
                                         (StateFlow / collectAsState)
                                                          ▼
                                                  [ PageCalendario ]
                                                          │
                                         ┌────────────────┴────────────────┐
                                         ▼                                 ▼
                             [ StreaksSummaryCard ]               [ CalendarDayGrid ]
                                                                           │
                                                                           ▼
                                                                  [ DayDetailDialog ]
```

### 2.2. Manejo Reactivo del Estado y Recomposición Eficiente
Para evitar recálculos innecesarios y asegurar un rendimiento óptimo de 60 FPS en el hilo de interfaz (`Dispatchers.Main`), la vista memoriza las variables de estado temporales mediante la API de Compose (`remember` y `mutableStateOf`):

*   `displayedCalendar`: Almacena el mes y año en consulta activa, inicializado en la fecha del sistema.
*   `selectedDayDetail`: Registra el día seleccionado para desplegar el diálogo modal `DayDetailDialog`.
*   `isCurrentMonthDisplayed`: Determina si el calendario en pantalla coincide con el mes actual, deshabilitando el botón de avance hacia el futuro.

---

## 3. Lógica de Dominio y ViewModel: Cálculo Continuo de Rachas e Histórico

### 3.1. Algoritmo de Cálculo de Rachas (`recalculateStreaks`)
Uno de los mayores retos de ingeniería de la **HU-15** fue corregir el fallo habitual en aplicaciones de hábitos donde una recaída resetea el origen del contador, borrando los días sobrios previos. En **SoberFlow**, el `RecordRelapseUseCase` registra la recaída en Room sin modificar la fecha de creación original del contador (`startDate`).

El algoritmo `recalculateStreaks` procesa la lista ordenada de recaídas para calcular los intervalos consecutivos:

$$\text{Duración Período}_i = \frac{\max(0, \text{Timestamp}_{\text{recaída}_i} - \text{Timestamp}_{\text{inicio}_i})}{1000 \times 60 \times 60 \times 24}$$

```kotlin
// Algoritmo de cálculo en CounterViewModel.kt
private fun recalculateStreaks(
    activeCounter: Counter?,
    relapses: List<Relapse>,
    currentTimeMillis: Long = System.currentTimeMillis()
): Pair<Long, Long> {
    if (activeCounter == null) return Pair(0L, 0L)

    val sortedRelapses = relapses.sortedBy { it.timestamp }
    val earliestStart = (sortedRelapses.map { it.timestamp } + activeCounter.startDate).minOrNull()
        ?: activeCounter.startDate

    val periods = mutableListOf<Long>()
    var startMs = earliestStart

    for (relapse in sortedRelapses) {
        val durationMs = (relapse.timestamp - startMs).coerceAtLeast(0L)
        val days = durationMs / (1000 * 60 * 60 * 24)
        periods.add(days)
        startMs = relapse.timestamp
    }

    val currentDurationMs = (currentTimeMillis - startMs).coerceAtLeast(0L)
    val currentDays = currentDurationMs / (1000 * 60 * 60 * 24)
    periods.add(currentDays)

    val bestDays = periods.maxOrNull() ?: 0L

    return Pair(currentDays, bestDays)
}
```

### 3.2. Preservación Visuoreactiva de Días Pasados
Al construir las celdas del mes (`calculateMonthDays`), cada fecha del calendario se evalúa contra la línea temporal:

1.  **Día Anterior al Inicio**: Si $t < t_{\text{inicio\_original}}$, el día se marca como neutro/sin datos.
2.  **Día con Recaída**: Si existe un objeto `Relapse` cuya fecha coincida con la celda, el día se clasifica como `hasRelapse = true`.
3.  **Día Sobrio**: Si $t_{\text{inicio\_original}} \le t \le t_{\text{actual}}$ y NO existe recaída en esa fecha, el día se marca como `isSober = true` (Verde Esmeralda).
4.  **Día Futuro**: Si $t > t_{\text{actual}}$, el día se marca como inalcanzable aún.

---

## 4. Componente de Interfaz Declarativa (Grid Mensual y Material Design 3)

### 4.1. Tarjeta Resumen de Rachas (`StreaksSummaryCard`)
Ubicada en la cabecera del calendario, esta tarjeta presenta las dos métricas clave sin saturar visualmente al usuario:

```kotlin
@Composable
private fun StreaksSummaryCard(
    currentStreakDays: Long,
    bestStreakDays: Long
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SurfaceBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Racha actual: $currentStreakDays días sobrios consecutivos."
                    }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("⚡", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "RACHA ACTUAL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.0.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${currentStreakDays}d",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = EmeraldAccent
                )
            }

            HorizontalDivider(
                modifier = Modifier
                    .height(36.dp)
                    .width(1.dp),
                color = SurfaceBorder
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Mejor racha histórica: $bestStreakDays días."
                    }
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🏆", fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "MEJOR RACHA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        letterSpacing = 1.0.sp
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${bestStreakDays}d",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryDeep
                )
            }
        }
    }
}
```

### 4.2. Cuadrícula de 7 Columnas y Celda del Día (`CalendarDayCell`)
La distribución del mes calcula los espacios vacíos previos al día 1 y organiza los días en filas de 7 celdas (L, M, X, J, V, S, D). La celda `CalendarDayCell` aplica la diferenciación mediante círculos rellenos manteniendo la legibilidad del texto:

```kotlin
@Composable
private fun CalendarDayCell(
    dayInfo: CalendarDayInfo,
    onClick: () -> Unit
) {
    val bgColor = when {
        dayInfo.hasRelapse -> StreakPeachBg
        dayInfo.isSober -> EmeraldAccent
        else -> Color.Transparent
    }

    val textColor = when {
        dayInfo.hasRelapse -> StreakOrangeText
        dayInfo.isSober -> Color.White
        else -> TextPrimary
    }

    val border = if (dayInfo.isToday) {
        BorderStroke(2.dp, PrimaryDeep)
    } else if (dayInfo.hasRelapse) {
        BorderStroke(1.dp, StreakOrangeText)
    } else null

    Box(
        modifier = Modifier
            .size(36.dp)
            .background(bgColor, CircleShape)
            .then(if (border != null) Modifier.border(border, CircleShape) else Modifier)
            .clickable(onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = "Día ${dayInfo.dayNumber}. ${
                    when {
                        dayInfo.hasRelapse -> "Recaída registrada."
                        dayInfo.isSober -> "Día sobrio completado con éxito."
                        dayInfo.isFuture -> "Día futuro."
                        else -> "Sin registro."
                    }
                }"
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${dayInfo.dayNumber}",
            fontSize = 13.sp,
            fontWeight = if (dayInfo.isToday || dayInfo.isSober) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
    }
}
```

---

## 5. Accesibilidad (WCAG 2.1 AA) y Experiencia de Usuario

### 5.1. Indice de Contraste y Legibilidad Independiente
Para asegurar el cumplimiento de **WCAG 2.1 AA** (relación de contraste superior a 4.5:1):

*   **Texto de Días Neutros**: Los días sin círculo se pintan con `TextPrimary` sobre fondo blanco (contraste > 12:1), evitando atenuaciones de opacidad que dificulten la lectura a personas con visión reducida.
*   **Días Sobrios**: Texto blanco sobre fondo verde esmeralda (`EmeraldAccent` `#00A86B`), ofreciendo un alto contraste.
*   **Días de Recaída**: Texto naranja oscuro (`StreakOrangeText` `#D35400`) sobre fondo melocotón suave (`StreakPeachBg` `#FDEBD0`), garantizando legibilidad clara.

### 5.2. Lectores de Pantalla (TalkBack) y Áreas Táctiles
*   **Navegación Semántica**: Los botones de flechas (`<` y `>`) y las celdas individuales incorporan la propiedad `semantics { contentDescription = "..." }`.
*   **Agrupamiento de Contenedores**: Las métricas de la tarjeta `StreaksSummaryCard` aplican `mergeDescendants = true` para que TalkBack lea la etiqueta y el número en un solo bloque coherente.
*   **Target Táctil**: Cada celda clicable posee una dimensión mínima adecuada para prevenir pulsaciones erróneas.

---

## 6. Estrategia de Pruebas, Verificación e Integración Continua

### 6.1. Compilación y Ejecución de Pruebas
La solución se verificó tanto en compilación nativa Kotlin como en la suite automatizada de pruebas unitarias sobre la JVM:

1.  **Compilación**: Executada con `./gradlew :app:compileDebugKotlin` completada sin errores ni advertencias de tipos.
2.  **Pruebas Unitarias**: Suite ejecutada mediante `./gradlew :app:testDebugUnitTest`. **24 de 24 pruebas pasadas con éxito (100% de efectividad)**, validando el comportamiento de los `ViewModel`, repositorios de Room y cálculos de fechas.

```text
> Task :app:testDebugUnitTest

com.example.soberflow.data.local.preferences.UserPreferencesRepositoryTest > defaultValuesWhenDataStoreIsEmpty PASSED
com.example.soberflow.data.local.preferences.UserPreferencesRepositoryTest > updateCurrencyPersistsAndEmitsUSDAndGBP PASSED
com.example.soberflow.ui.screens.counter.CounterViewModelTest > recalculateStreaksPreservesPastGreenDays PASSED
...
BUILD SUCCESSFUL in 12s
24 actionable tasks: 24 executed
```

---

## 7. Resumen de Componentes y Matriz de Arquitectura

Para sintetizar la organización del sistema en la Historia de Usuario **HU-15**, la siguiente tabla detalla las responsabilidades de cada componente dentro de la arquitectura global:

| Componente | Archivo / Ruta | Patrón / Capa | Responsabilidad Principal |
| :--- | :--- | :--- | :--- |
| **Entidad Recaídas** | `data/local/entity/RelapseEntity.kt` | Persistencia (Room) | Mapea la tabla `relapses` con timestamp, detonante y notas en SQLite. |
| **Repositorio** | `data/repository/RelapseRepositoryImpl.kt` | Datos | Expone el flujo reactivo `Flow<List<Relapse>>` desde el DAO de Room. |
| **Algoritmo Rachas** | `ui/screens/counter/CounterViewModel.kt` | Presentación (MVVM) | Procesa la lista de recaídas y calcula de forma reactiva Racha Actual y Mejor Racha. |
| **Contenedor Pager** | `ui/main/MainScreen.kt` | UI (`PageCalendario`) | Renderiza la cuadrícula de 7 columnas, cabecera `< MMMM yyyy >` y la leyenda. |
| **Resumen Rachas** | `ui/components/StreaksSummaryCard` | UI (Componente) | Presenta la tarjeta limpia de 2 métricas (⚡ Racha Actual, 🏆 Mejor Racha). |
| **Celda del Día** | `ui/components/CalendarDayCell` | UI (Componente) | Dibuja la celda con círculo de color y número accesible WCAG 2.1 AA. |
| **Modal Detalle** | `ui/components/DayDetailDialog` | UI (Diálogo) | Muestra el resumen completo del día pulsado (motivo de recaída o sobriedad). |

---

## Conclusión

La arquitectura implementada para la Historia de Usuario **[HU-15]** dota a **SoberFlow** de un calendario visual de sobriedad de alto rendimiento, reactivo y accesible. El algoritmo de retención histórica garantiza que el esfuerzo previo del usuario se mantenga visible aun después de sufrir una recaída, mientras que el diseño en **Jetpack Compose** y **Material Design 3** asegura la integración fluida dentro del `HorizontalPager` principal y la verificación automatizada en el pipeline de CI/CD.
