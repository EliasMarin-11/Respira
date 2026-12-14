# Documentación Técnica de Arquitectura e Implementación: Gestión de Contadores, Borrado Seguro de Hábitos y Rediseño de Constancia Semanal (HU-19 / Issue #65) en SoberFlow

La Historia de Usuario 19 (**HU-19** / **Issue #65**) aborda el perfeccionamiento del flujo de experiencia de usuario (UX), la prevención de pérdida accidental de datos y el rediseño del seguimiento visual de hábitos en **SoberFlow**. Se introducen mecanismos de borrado seguro mediante diálogos de confirmación modal para contadores y hábitos, un selector de categorías con preajustes predefinidos y edición asistida, el componente accesible `EmptyStateLock` para el bloqueo elegante de secciones cuando no existen contadores activos, y la arquitectura de constancia semanal respaldada por un historial diario relacional en **Room** (`habit_logs`).

Siguiendo la arquitectura del proyecto, la implementación mantiene el patrón **MVVM** (*Model-View-ViewModel*), **UDF** (*Unidirectional Data Flow*), **Material Design 3** y el cumplimiento de las directrices internacionales de accesibilidad **WCAG 2.1 AA**, garantizando la retrocompatibilidad con `minSdk = 24`.

---

## 1. Visión General, Contexto y Objetivos (HU-19 / Issue #65)

El propósito de la **HU-19 / Issue #65** es resolver puntos de fricción en la interacción con la aplicación, protegiendo los datos del usuario y proporcionando una visualización de constancia semanal clara y motivadora sin saturación de elementos gráficos redundantes.

### Objetivos Clave de Ingeniería y UX:
* **Borrado Seguro de Contadores**: Incorporación de un diálogo de confirmación modal (`AlertDialog`) en `MainScreen.kt` antes de eliminar definitivamente un contador y su historial relacional de recaídas.
* **Selector con 6 Preajustes y Edición**: Actualización de `AddEditCounterDialog.kt` para ofrecer 6 categorías predefinidas (*Alcohol*, *Tabaco*, *Vapeo*, *Azúcar*, *Redes Sociales*, *Personalizado*), donde el campo de texto `OutlinedTextField` se habilita únicamente al seleccionar *Personalizado*, manteniendo soporte completo para la edición de contadores existentes.
* **Componente `EmptyStateLock`**: Creación del componente `EmptyStateLock.kt` en la capa de UI para presentar pantallas de estado bloqueado accesibles en Hábitos y Calendario cuando existen 0 contadores, manteniendo visibles y operativos el contenedor de pestañas (`HorizontalPager`) y la barra de navegación inferior (`BottomNavigationBar`).
* **Borrado Confirmado de Hábitos**: Implementación de la capa completa de borrado de hábitos de reemplazo con botón de papelera accesible en `HabitItem.kt`, diálogo modal de confirmación y canalización a través de `DeleteHabitUseCase`, `HabitDao`, `HabitRepository`, `CounterViewModel` y `HabitsViewModel`.
* **Rediseño de Constancia Semanal**: Eliminación de la insignia de racha con el icono de fuego (`🔥 ${habit.streakDays}d`) en `HabitItem.kt` y creación de la tarjeta minimalista `WeeklyHabitsCard.kt` en `PageInicio` (`MainScreen.kt`), respaldada por la nueva tabla `habit_logs` en **Room** (versión 2 de la base de datos) y la utilidad `DateUtils.kt`. La tarjeta muestra los 7 días de la semana (`L`, `M`, `X`, `J`, `V`, `S`, `D`) y el progreso diario (`Hoy: X/Y`), sin exponer texto de racha en la cabecera.

---

## 2. Arquitectura de UI, MVVM y Flujo Unidireccional de Datos (UDF)

La arquitectura de la solución se estructura en capas desacopladas donde los datos fluyen de forma unidireccional y reactiva desde la base de datos SQLite administrada por Room hasta los componentes de Jetpack Compose:

```
[ Room Database (SQLite) ]
   ├── habits (HabitEntity)
   └── habit_logs (HabitLogEntity - Versión 2)
          │
          ▼ (Flow<List<HabitEntity>>, Flow<List<HabitLogEntity>>)
[ HabitDao & HabitRepositoryImpl ]
          │
          ▼ (Flow<List<Habit>>, Flow<List<HabitLogEntity>>)
[ CounterViewModel ] ──► calculateWeeklySummary() ──► [ CounterUiState ]
                                                             │
                                            (StateFlow / collectAsState)
                                                             ▼
                                                     [ MainScreen.kt ]
                                                             │
                         ┌───────────────────────────────────┼───────────────────────────────────┐
                         ▼                                   ▼                                   ▼
                 [ PageInicio ]                      [ PageHabits ]                      [ PageCalendario ]
                         │                                   │                                   │
               [ WeeklyHabitsCard ]                 [ EmptyStateLock /                  [ EmptyStateLock /
                                                     HabitItem + Confirm]                CalendarGrid ]
```

---

## 3. Desglose de Funcionalidades e Implementación Técnica

### 3.1. Gestión de Contadores y Diálogo de Confirmación de Borrado
Se optimiza la gestión de contadores evitando acciones destructivas accidentales y facilitando la creación mediante preajustes:

1. **Preajustes de Categoría**: En `AddEditCounterDialog.kt`, la selección de vicios ofrece 6 opciones visuales con títulos e iconos predefinidos:
   * 🍺 **Alcohol**: *"Sin Alcohol"*
   * 🚬 **Tabaco**: *"Sin Tabaco"*
   * 💨 **Vapeo**: *"Sin Vapeo"*
   * 🍬 **Azúcar**: *"Sin Azúcar"*
   * 📱 **Redes Sociales**: *"Desconexión Digital"*
   * 💡 **Personalizado**: Muestra un campo `OutlinedTextField` habilitado exclusivamente para ingresar un nombre propio.
2. **Confirmación de Borrado de Contador**: Al pulsar en *"Eliminar"* dentro de `PageInicio`, se despliega un `AlertDialog` modal en `MainScreen.kt` que requiere confirmación explícita antes de ejecutar `counterViewModel.deleteCounter(targetCounter)`, eliminando de forma atómica el contador y sus recaídas asociadas.

### 3.2. Bloqueo Elegante de Secciones con `EmptyStateLock`
Para resolver la experiencia de usuario cuando el sistema no posee ningún contador activo:
* El componente reusable `EmptyStateLock.kt` renderiza una tarjeta con esquinas redondeadas, un icono representativo en contenedor verde menta (`MintaContainer`), un título explicativo, texto descriptivo amigable y un botón primario para crear el primer contador.
* Se integra en `PageHabits` ("*Hábitos Bloqueados*") y `PageCalendario` ("*Calendario Bloqueado*").
* **Preservación de Navegación**: A diferencia de bloqueos de pantalla completa, `EmptyStateLock` se ubica dentro del área de contenido de cada página, manteniendo el `HorizontalPager` deslizable y la `BottomNavigationBar` completamente visibles e interactivos.

### 3.3. Capa Completa de Borrado Confirmado de Hábitos
Se implementa la arquitectura de borrado de hábitos desde la UI hasta la capa de persistencia:

* **UI & Accesibilidad**: `HabitItem.kt` incluye un `IconButton` con el icono `Icons.Outlined.Delete` e incluye la semántica `contentDescription = "Eliminar hábito ${habit.title}"` con un target táctil mínimo de 48x48 dp.
* **Diálogo de Confirmación**: Tanto en `HabitsScreen.kt` como en `PageHabits` (`MainScreen.kt`), la acción de borrado activa un diálogo de confirmación que solicita validación antes de proceder.
* **Capa de Dominio y Datos**:
  * `DeleteHabitUseCase.kt`: Caso de uso que encapsula la regla de negocio para eliminar hábitos por ID.
  * `HabitRepository.kt` & `HabitRepositoryImpl.kt`: Invocan `habitDao.deleteHabitById(habitId)`.
  * `HabitDao.kt`: Ejecuta la consulta `@Query("DELETE FROM habits WHERE id = :habitId")`.
  * `CounterViewModel.kt` & `HabitsViewModel.kt`: Exponen las funciones `deleteHabit(habitId)` ejecutadas en corrutinas vinculadas a `viewModelScope`.

### 3.4. Rediseño de Constancia Semanal e Historial Diario en Room
Se elimina la dependencia de una racha estática por hábito para reemplazarla por una vista semanal basada en registros históricos reales:

1. **Entidad `HabitLogEntity.kt` (Tabla `habit_logs`)**:
   ```kotlin
   @Entity(
       tableName = "habit_logs",
       primaryKeys = ["habitId", "dateEpochDay"],
       foreignKeys = [
           ForeignKey(
               entity = HabitEntity::class,
               parentColumns = ["id"],
               childColumns = ["habitId"],
               onDelete = ForeignKey.CASCADE
           )
       ],
       indices = [Index(value = ["habitId"])]
   )
   data class HabitLogEntity(
       val habitId: Long,
       val dateEpochDay: Long
   )
   ```
2. **Actualización de Base de Datos (Room v2)**:
   Se registra `HabitLogEntity` en `AppDatabase.kt` (y `SoberFlowDatabase.kt`), se incrementa la versión de la base de datos a `2` y se configura `.fallbackToDestructiveMigration(dropAllTables = true)` para prevenir crashes durante la actualización de versión.
3. **Utilidad Temporal (`DateUtils.kt`)**:
   Proporciona funciones para calcular el día consecutivo en la zona horaria local (`currentEpochDay()`) y la lista de los 7 días de la semana actual de Lunes a Domingo (`getCurrentWeekEpochDays()`), garantizando compatibilidad total con `minSdk = 24`.
4. **Resumen Semanal (`WeeklyHabitSummary.kt`) & `CounterViewModel`**:
   * `DayHabitStatus`: Enum con los estados `ALL_COMPLETED` (todos los hábitos completados en el día), `PARTIAL` (al menos 1 hábito completado), `NONE` (0 hábitos) y `FUTURE` (días posteriores a hoy).
   * Algoritmo `calculateWeeklySummary`: Evalúa los hábitos y los logs históricos del contador activo para calcular el progreso de cada día de la semana actual y la racha de días consecutivos.
5. **Tarjeta Minimalista `WeeklyHabitsCard.kt`**:
   * **Cabecera**: Título "*CONSTANCIA SEMANAL*" y texto de progreso diario `"Hoy: X/Y"` cuando existen hábitos (`summary.hasHabits == true`). Se omite la visualización de texto de racha en la interfaz para mantener una apariencia limpia.
   * **Cuadrícula de 7 Días**: Muestra los días `L`, `M`, `X`, `J`, `V`, `S`, `D` con círculos minimalistas:
     * `ALL_COMPLETED`: Relleno verde esmeralda (`EmeraldAccent`) con icono de check blanco.
     * `PARTIAL`: Fondo verde menta (`MintaContainer`) con borde verde esmeralda e icono de check.
     * `NONE` / `FUTURE`: Bordes sutiles transparentes.
     * `isToday`: Resaltado con un borde distintivo en color primario (`PrimaryDeep`).
   * **Interactividad y Accesibilidad**: Toda la tarjeta es clicable e incluye `semantics { role = Role.Button; contentDescription = "..." }`. Al pulsar sobre ella, navega suavemente a la pestaña de Hábitos (`pagerState.animateScrollToPage(1)`).

---

## 4. Accesibilidad (WCAG 2.1 AA) y Experiencia de Usuario

Para dar cumplimiento a los estándares internacionales de accesibilidad **WCAG 2.1 AA**:

* **Relación de Contraste**: Se aplican combinaciones de colores con ratios de contraste superiores a 4.5:1 (texto `TextPrimary` sobre blanco, `EmeraldAccent` sobre blanco/oscuro, y contenedores `MintaContainer`).
* **Lectores de Pantalla (TalkBack)**:
  * El componente `EmptyStateLock` agrupa sus textos e incluye descripciones claras para el botón de acción principal.
  * `WeeklyHabitsCard` incluye la etiqueta semántica `contentDescription = "Constancia semanal de hábitos: Hoy X de Y hábitos completados. Toca para ver y gestionar hábitos."`.
  * Los botones de borrado de hábitos en `HabitItem.kt` incluyen la descripción contextual con el nombre específico del hábito a eliminar.
* **Dimensiones de Objetivos Táctiles**: Todos los botones e iconos interactivos (`IconButton`, tarjetas clicables, botones de acción) cumplen con el tamaño mínimo de 48x48 dp exigido por WCAG 2.1 AA.

---

## 5. Estrategia de Pruebas, Verificación y CI/CD

La implementación de la **HU-19 / Issue #65** ha sido verificada mediante compilación nativa y la suite automatizada de pruebas unitarias sobre la JVM:

1. **Compilación de Código**:
   * Comando: `./gradlew assembleDebug`
   * Resultado: Compilación exitosa sin errores ni fallos de enlace.
2. **Suite de Pruebas Unitarias**:
   * Comando: `./gradlew test`
   * Resultado: **29 de 29 pruebas unitarias aprobadas con éxito (100% de efectividad)**.
   * Incluye la nueva suite `WeeklyHabitSummaryTest.kt` que valida la clasificación de estados diarios (`ALL_COMPLETED`, `PARTIAL`, `NONE`, `FUTURE`) y la continuidad del cálculo de rachas históricas.

```text
> Task :app:testDebugUnitTest

com.example.soberflow.data.local.preferences.UserPreferencesRepositoryTest > defaultValuesWhenDataStoreIsEmpty PASSED
com.example.soberflow.domain.model.WeeklyHabitSummaryTest > testWeeklySummaryDayStatuses_AllCompleted_Partial_None_Future PASSED
com.example.soberflow.domain.model.WeeklyHabitSummaryTest > testWeeklySummaryStreakCalculation_ConsecutiveDaysUpToToday PASSED
com.example.soberflow.domain.model.WeeklyHabitSummaryTest > testWeeklySummaryStreakCalculation_PreservesYesterdayStreakWhenTodayNotCompletedYet PASSED
com.example.soberflow.ui.screens.counter.CounterViewModelTest > initialStateSelectsFirstCounterByDefault PASSED
...
BUILD SUCCESSFUL in 9s
29 actionable tasks: 29 executed
```

---

## 6. Resumen de Componentes y Matriz de Arquitectura

La siguiente tabla resume los componentes creados y modificados para la Historia de Usuario **HU-19 / Issue #65**:

| Componente | Archivo / Ruta | Capa / Patrón | Responsabilidad Principal |
| :--- | :--- | :--- | :--- |
| **Entidad Historial** | `data/local/entity/HabitLogEntity.kt` | Persistencia (Room) | Tabla `habit_logs` con clave primaria compuesta y relación `CASCADE` con hábitos. |
| **Base de Datos v2** | `data/local/AppDatabase.kt` | Persistencia (Room) | Incrementa la versión a `2`, añade `HabitLogEntity` y define la estrategia de migración. |
| **DAO de Hábitos** | `data/local/dao/HabitDao.kt` | Datos (Room DAO) | Consultas para inserción/borrado de logs, borrado de hábitos y actualización de rachas. |
| **Utilidad de Fechas** | `util/DateUtils.kt` | Utilidad (Core) | Cálculo de días consecutivos y rango de la semana actual (L a D) compatible con API 24. |
| **Modelos Resumen** | `domain/model/WeeklyHabitSummary.kt` | Dominio | Representa los estados `DayHabitStatus`, `WeeklyDayProgress` y el resumen `WeeklyHabitSummary`. |
| **Caso de Uso Borrado**| `domain/usecase/DeleteHabitUseCase.kt` | Dominio (UseCase) | Encapsula la regla de negocio para la eliminación de un hábito por ID. |
| **Componente Bloqueo**| `ui/components/EmptyStateLock.kt` | UI (Componente M3) | Pantalla accesible de estado bloqueado para Hábitos y Calendario con 0 contadores. |
| **Tarjeta Semanal** | `ui/components/WeeklyHabitsCard.kt` | UI (Componente M3) | Tarjeta minimalista de constancia semanal con los 7 días (L M X J V S D) y progreso `"Hoy: X/Y"`. |
| **Tarjeta de Hábito** | `ui/components/HabitItem.kt` | UI (Componente M3) | Tarjeta limpia con checkbox animado, detalles y botón accesible de borrado. |
| **Gestor de Estado** | `ui/screens/counter/CounterViewModel.kt` | Presentación (MVVM) | Coordina de forma reactiva contadores, recaídas, hábitos, logs y resumen semanal. |
| **Contenedor Principal**| `ui/screens/main/MainScreen.kt` | UI (Pantalla) | Integra diálogos de borrado, `WeeklyHabitsCard` en Inicio y `EmptyStateLock` en subpáginas. |
| **Pruebas Unitarias** | `test/.../WeeklyHabitSummaryTest.kt` | Testing (JUnit) | Verifica el cálculo de los 4 estados semanales y la continuidad de rachas. |

---

## Conclusión

La implementación de la Historia de Usuario **HU-19 / Issue #65** dota a **SoberFlow** de una experiencia de usuario robusta, segura y elegante. Se garantiza la integridad de los datos mediante diálogos de confirmación modal de borrado, se simplifica el alta de contadores mediante preajustes ilustrados y se introduce una visualización minimalista de la constancia semanal respaldada por un historial relacional real en **Room**, cumpliendo con los estándares de arquitectura Android, accesibilidad **WCAG 2.1 AA** y validación automatizada mediante pruebas unitarias.
