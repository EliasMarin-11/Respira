# Respira — Aplicación Nativa de Seguimiento de Sobriedad y Hábitos

Respira es una solución tecnológica móvil desarrollada de forma nativa para la plataforma Android bajo el principio *offline-first*. La aplicación ha sido concebida para la gestión, cuantificación y acompañamiento en procesos de superación de conductas adictivas o hábitos desfavorables, tales como el consumo de alcohol, tabaco, vapeo, exceso de azúcar o uso desmedido de redes sociales, así como para el establecimiento de metas personalizadas de autorregulación.

El desarrollo del proyecto se alinea explícitamente con el Objetivo de Desarrollo Sostenible 3 (ODS 3: Salud y Bienestar) de la Agenda 2030, y se enmarca en la asignatura Programación de Aplicaciones Móviles Nativas (PAMN) perteneciente al Grado en Ingeniería Informática de la Universidad de Las Palmas de Gran Canaria (ULPGC).

Mediante la implementación de directrices modernas de desarrollo en el ecosistema Android —incluyendo Material Design 3, Clean Architecture, el patrón Model-View-ViewModel (MVVM) y Flujo Unidireccional de Datos (UDF)— Respira proporciona herramientas cuantitativas y cualitativas avanzadas. Entre sus capacidades destacan la medición en tiempo real del tiempo sobrio, la estimación financiera del ahorro económico acumulado, la cuantificación de tiempo de vida recuperado, la gestión de hábitos positivos de reemplazo con evaluación de constancia y la protección de la privacidad del usuario mediante autenticación biométrica nativa.

---

## Funcionalidades Principales

La aplicación estructura su propuesta de valor a través de módulos funcionales interconectados que responden a las Historias de Usuario (HU) definidas en el análisis de requisitos del sistema.

La gestión multi-contador permite registrar, consultar, editar y eliminar de forma individualizada distintos objetivos de sobriedad. Cada contador garantiza la inmutabilidad de su fecha y hora de inicio, aplicando formateadores nativos en español mediante la clase de utilidad `DateUtils`. Paralelamente, el motor de cálculo asíncrono ejecuta algoritmos optimizados en corrutinas de Kotlin sobre el despachador de entrada y salida (`Dispatchers.IO`), computando segundo a segundo el tiempo transcurrido en días, horas, minutos y segundos, así como el dinero acumulado en euros y las horas recuperadas. La interfaz permite alternar dinámicamente el contador activo a través de un selector desplegable centralizado en la cabecera principal.

Con el propósito de adaptar la visualización a las preferencias del usuario, el sistema incluye una funcionalidad de personalización visual del temporizador (`TimerStyle`), ofreciendo tres alternativas configurables desde la pantalla de Ajustes: el modo Digital Estándar con barras inclinadas de progreso (`SlantedProgressBar`), el modo Anillo Circular de Progreso con representación concéntrica animada, y el modo Minimalista enfocado en una tipografía sobria de alto contraste.

En momentos de recaída, el sistema despliega una pantalla de reflexión empática y progresiva (`RelapseReflectionScreen`). Este flujo ejecuta una transición cronológica estructurada en cuatro fases diferenciadas: un fundido inicial a pantalla blanca de 1400 ms, la posterior aparición gradual de elementos visuales con escalado proporcional (`RelapseImages`) durante 1000 ms, una pausa de reflexión de 2000 ms que expone una frase motivacional seleccionada aleatoriamente desde un catálogo de 22 expresiones (`RelapseQuotes`), y finalmente la activación del botón de reinicio para poner el contador a cero en la base de datos Room y almacenar la nota explicativa en el historial reflexivo.

Para optimizar la interacción táctil y evitar la fragmentación de diálogos del sistema operativo, se han diseñado componentes propios en Jetpack Compose. El selector de hora `CustomTimePicker` ofrece preajustes de acceso rápido a horas clave junto con ajustadores de precisión, mientras que el selector de fecha `CustomDatePicker` presenta una vista de calendario mensual en cuadrícula interactiva con accesos directos a rangos temporales habituales.

La formación de hábitos saludables se gestiona mediante un módulo de control diario donde el usuario puede registrar rutinas de reemplazo vinculadas a cada contador. Las marcas de cumplimiento activan animaciones en tiempo real que recalculan el porcentaje de la barra de progreso del día. Adicionalmente, la tarjeta de constancia semanal evalúa la evolución de los siete días de la semana actual y computa las rachas consecutivas alcanzadas.

La seguridad y la privacidad se garantizan mediante un esquema *offline-first*. El acceso a la aplicación puede ser protegido opcionalmente mediante el Portón Biométrico (`BiometricLockScreen`), el cual invoca la API nativa `BiometricPrompt` de AndroidX para requerir la autenticación por huella dactilar o rostro antes de exponer la información sensible. La persistencia de notificaciones y recordatorios diarios se delega en Jetpack WorkManager a través de las clases `DailyReminderWorker` y `ReminderScheduler`, asegurando la ejecución oportuna de alertas locales de alta prioridad según el horario fijado en la configuración.

---

## Arquitectura del Sistema

El diseño del software se fundamenta en los principios de Clean Architecture, organizando el código fuente en tres capas estrictamente desacopladas para maximizar la mantenibilidad, la escalabilidad y la facilidad de realización de pruebas unitarias.

```mermaid
graph TD
    subgraph UI ["1. Capa de Presentación (UI / MVVM / UDF)"]
        MainActivity --> AppNavigation
        AppNavigation --> MainScreen
        AppNavigation --> SettingsScreen
        MainScreen --> CounterViewModel
        MainScreen --> DashboardViewModel
        SettingsScreen --> SettingsViewModel
    end

    subgraph Domain ["2. Capa de Dominio (Casos de Uso & Modelos)"]
        CounterViewModel --> GetCountersUseCase
        CounterViewModel --> AddCounterUseCase
        CounterViewModel --> UpdateCounterUseCase
        CounterViewModel --> DeleteCounterUseCase
        CounterViewModel --> RecordRelapseUseCase
        CounterViewModel --> CalculateSobrietyStatsUseCase
    end

    subgraph Data ["3. Capa de Datos (Repositorios & Persistencia Local)"]
        GetCountersUseCase --> CounterRepositoryImpl
        RecordRelapseUseCase --> RelapseRepositoryImpl
        CounterRepositoryImpl --> CounterDao
        HabitRepositoryImpl --> HabitDao
        RelapseRepositoryImpl --> RelapseDao
        CounterDao --> AppDatabase[(Room SQLite Database)]
        SettingsViewModel --> UserPreferencesRepository
        UserPreferencesRepository --> DataStore[(Preferences DataStore)]
    end
```

La capa de datos (`data`) administra la persistencia local de la aplicación. La información relacional estructurada correspondiente a contadores, hábitos, registros diarios y recaídas se almacena en una base de datos local SQLite administrada por Room (`AppDatabase`). El procesamiento de anotaciones se realiza mediante KSP (*Kotlin Symbol Processing*), generando código Kotlin puro. Por su parte, la persistencia ligera de preferencias de usuario (divisa seleccionada, activación de biometría, estilo del temporizador y horario de avisos) se gestiona asíncronamente mediante Jetpack DataStore Preferences (`UserPreferencesRepository`).

La capa de dominio (`domain`) contiene la lógica de negocio pura de la aplicación, independiente de cualquier framework de infraestructura o interfaz de usuario. Define los modelos inmutables del sistema (`Counter`, `Habit`, `Relapse`, `SobrietyStats`, `TimerStyle`) y encapsula las operaciones en casos de uso atómicos (`GetCountersUseCase`, `AddCounterUseCase`, `CalculateSobrietyStatsUseCase`, `RecordRelapseUseCase`).

La capa de presentación (`ui`) adopta el patrón MVVM junto con Flujo Unidireccional de Datos (UDF). Los componentes `@Composable` de Jetpack Compose observan los estados expuestos como `StateFlow` desde los `ViewModel` (`CounterViewModel`, `DashboardViewModel`, `SettingsViewModel`). Las interacciones del usuario se envían como eventos hacia los ViewModels, los cuales procesan la lógica a través de la capa de dominio y emiten un nuevo estado inmutable que redibuja la interfaz de manera eficiente a 60 FPS.

```text
com.example.soberflow
├── SoberFlowApp.kt                     # Clase de aplicación para inicialización global
├── MainActivity.kt                     # Actividad principal y control biométrico
│
├── data                                # CAPA DE DATOS
│   ├── local
│   │   ├── AppDatabase.kt              # Base de datos Room (tablas: counters, habits, relapses, habit_logs)
│   │   ├── Converters.kt               # Conversores de tipo para Room
│   │   ├── dao
│   │   │   ├── CounterDao.kt           # Acceso a datos para contadores
│   │   │   ├── HabitDao.kt             # Acceso a datos para hábitos
│   │   │   └── RelapseDao.kt           # Acceso a datos para recaídas
│   │   ├── entity
│   │   │   ├── CounterEntity.kt        # Entidad Room para la tabla counters
│   │   │   ├── HabitEntity.kt          # Entidad Room para la tabla habits
│   │   │   ├── HabitLogEntity.kt       # Entidad Room para el registro de hábitos
│   │   │   ├── RelapseEntity.kt        # Entidad Room para la tabla relapses
│   │   │   └── TrackingType.kt         # Enumeración de tipos de seguimiento
│   │   └── preferences
│   │       ├── CurrencySymbol.kt       # Enumeración de divisas de ahorro
│   │       ├── UserPreferences.kt     # Clase de datos de preferencias
│   │       └── UserPreferencesRepository.kt # Gestor de Jetpack DataStore
│   └── repository
│       ├── CounterRepositoryImpl.kt    # Implementación del repositorio de contadores
│       ├── HabitRepositoryImpl.kt      # Implementación del repositorio de hábitos
│       ├── OnboardingRepositoryImpl.kt # Implementación del repositorio de bienvenida
│       └── RelapseRepositoryImpl.kt    # Implementación del repositorio de recaídas
│
├── domain                              # CAPA DE DOMINIO
│   ├── model
│   │   ├── CalendarDayInfo.kt          # Modelo para información de días del calendario
│   │   ├── Counter.kt                  # Modelo de dominio para contadores
│   │   ├── Habit.kt                    # Modelo de dominio para hábitos
│   │   ├── Relapse.kt                  # Modelo de dominio para recaídas
│   │   ├── RelapseQuotes.kt            # Catálogo de frases motivacionales
│   │   ├── SobrietyStats.kt            # Modelo de estadísticas calculadas
│   │   ├── TimerStyle.kt               # Enumeración de estilos de temporizador
│   │   └── WeeklyHabitSummary.kt       # Modelo de resumen semanal de hábitos
│   ├── repository
│   │   ├── CounterRepository.kt        # Interfaz de repositorio de contadores
│   │   ├── HabitRepository.kt          # Interfaz de repositorio de hábitos
│   │   ├── OnboardingRepository.kt     # Interfaz de repositorio de bienvenida
│   │   └── RelapseRepository.kt        # Interfaz de repositorio de recaídas
│   └── usecase
│       ├── AddCounterUseCase.kt        # Caso de uso para añadir contador
│       ├── CalculateSobrietyStatsUseCase.kt # Caso de uso para cálculo de estadísticas
│       ├── DeleteCounterUseCase.kt     # Caso de uso para eliminar contador
│       ├── GetCountersUseCase.kt       # Caso de uso para obtener contadores
│       ├── RecordRelapseUseCase.kt     # Caso de uso para registrar recaídas
│       └── UpdateCounterUseCase.kt     # Caso de uso para actualizar contador
│
├── security                            # SEGURIDAD BIOMÉTRICA
│   ├── BiometricAuthManager.kt         # Gestión de la API BiometricPrompt
│   └── BiometricAuthStatus.kt          # Enumeración de estados de autenticación
│
├── ui                                  # CAPA DE PRESENTACIÓN
│   ├── components
│   │   ├── AddEditCounterDialog.kt     # Diálogo de creación y edición de contadores
│   │   ├── BottomNavigationBar.kt     # Barra de navegación inferior
│   │   ├── CustomDatePicker.kt         # Selector de fecha personalizado
│   │   ├── CustomTimePicker.kt         # Selector de hora personalizado
│   │   ├── RecordRelapseDialog.kt      # Diálogo de registro de recaídas
│   │   ├── RelapseImages.kt            # Helper de imágenes para la pantalla de reflexión
│   │   ├── SobrietyProgressCard.kt     # Tarjeta principal del reloj de sobriedad
│   │   └── WeeklyHabitsCard.kt         # Tarjeta de resumen semanal de hábitos
│   ├── navigation
│   │   ├── AppNavigation.kt            # Grafo de navegación centralizado
│   │   └── Screen.kt                   # Definición de rutas de navegación
│   ├── screens
│   │   ├── RelapseReflectionScreen.kt  # Pantalla de reflexión ante recaídas
│   │   ├── biometric
│   │   │   ├── BiometricLockScreen.kt  # Pantalla de bloqueo biométrico
│   │   │   └── BiometricLockViewModel.kt # ViewModel de bloqueo biométrico
│   │   ├── counter
│   │   │   ├── CounterUiState.kt       # Estado de la interfaz de contadores
│   │   │   └── CounterViewModel.kt     # ViewModel principal de contadores
│   │   ├── dashboard
│   │   │   ├── DashboardScreen.kt      # Pantalla de panel general
│   │   │   └── DashboardViewModel.kt   # ViewModel del panel general
│   │   ├── main
│   │   │   └── MainScreen.kt           # Pantalla contenedora de la vista principal
│   │   ├── onboarding
│   │   │   ├── OnboardingScreen.kt     # Pantalla del asistente de inicio
│   │   │   └── OnboardingViewModel.kt  # ViewModel del asistente de inicio
│   │   ├── settings
│   │   │   ├── SettingsScreen.kt       # Pantalla de configuración
│   │   │   ├── SettingsUiState.kt      # Estado de la interfaz de configuración
│   │   │   └── SettingsViewModel.kt    # ViewModel de configuración
│   │   └── splash
│   │       └── SplashScreen.kt         # Pantalla de inicio de la aplicación
│   └── theme
│       ├── Color.kt                    # Definición de colores del tema
│       ├── Theme.kt                    # Configuración del tema Material 3
│       └── Type.kt                     # Definición de estilos tipográficos
│
├── util                                # UTILIDADES
│   └── DateUtils.kt                    # Utilidades de cálculo y formateo de fechas
│
└── worker                              # TAREAS EN SEGUNDO PLANO
    ├── DailyReminderWorker.kt          # Worker para emisión de notificaciones
    └── ReminderScheduler.kt            # Programador de notificaciones con WorkManager
```

---

## Stack Tecnológico y Dependencias

| Componente | Librería / Tecnología | Versión | Descripción |
| :--- | :--- | :--- | :--- |
| **Lenguaje** | Kotlin | `2.x` | Lenguaje de programación nativo |
| **UI Framework** | Jetpack Compose | `Material Design 3` | Framework declarativo de interfaz gráfica |
| **Arquitectura** | Clean Architecture + MVVM + UDF | - | Patrón de separación de capas y estado reactivo |
| **Base de Datos** | Room Database | `2.6+` | Persistencia relacional local con soporte para `Flow` |
| **Procesador de Anotaciones** | KSP (Kotlin Symbol Processing) | `2.x` | Generación de código de compilación en Kotlin puro |
| **Preferencias** | Preferences DataStore | `1.1+` | Almacenamiento asíncrono de preferencias clave-valor |
| **Concurrencia** | Kotlin Coroutines & Flow | `1.10+` | Gestión de trabajo asíncrono no bloqueante |
| **Tareas en Segundo Plano** | Jetpack WorkManager | `2.9+` | Programación persistente de notificaciones locales |
| **Seguridad** | AndroidX Biometric | `1.1+` | Autenticación biométrica mediante huella dactilar o rostro |
| **Navegación** | Navigation Compose | `2.7+` | Gestión de rutas de navegación declarativa |
| **CI / CD** | GitHub Actions | `v4` | Automatización de compilación y pruebas unitarias (`./gradlew test`) |

---

## Muestra de Interfaz de Usuario

| Dashboard de Sobriedad (Modo Claro) | Historial & Calendario | Gestor de Hábitos | Ajustes & Configuración | Dashboard (Modo Oscuro) |
| :---: | :---: | :---: | :---: | :---: |
| ![Dashboard Claro](docs/screenshots/pantalla_modo_claro.png) | ![Calendario](docs/screenshots/pantalla_calendario.png) | ![Hábitos](docs/screenshots/pantalla_habitos.png) | ![Ajustes](docs/screenshots/pantalla_ajustes.png) | ![Dashboard Oscuro](docs/screenshots/pantalla_modo_oscuro.png) |

---

## Requisitos e Instrucciones de Compilación

Para compilar y ejecutar el proyecto localmente, se requiere contar con las siguientes herramientas de entorno:

- **Android Studio:** Versión Jellyfish, Koala o posterior.
- **JDK:** Java Development Kit 17 (distribución Temurin recomendada).
- **SDK Mínimo:** API Level 26 (Android 8.0 Oreo).
- **SDK Objetivo:** API Level 34 o 37 (Android 14/15).

El procedimiento de obtención de código, compilación y ejecución en emulador o dispositivo se realiza mediante la ejecución secuencial de las siguientes sentencias:

```bash
# 1. Clonar el repositorio remoto
git clone https://github.com/EliasMarin-11/Respira.git

# 2. Acceder al directorio raíz del proyecto
cd Respira

# 3. Asignar permisos de ejecución al script ejecutor de Gradle (Linux/macOS)
chmod +x gradlew

# 4. Compilar la aplicación en modalidad de depuración
./gradlew assembleDebug

# 5. Ejecutar la suite de pruebas unitarias locales
./gradlew test

# 6. Importar en Android Studio y ejecutar mediante la acción Run (Shift + F10)
```

---

## Integrantes del Equipo y Créditos Académicos

El proyecto ha sido elaborado mediante una metodología de desarrollo colaborativo continuo entre los tres integrantes del equipo para la asignatura Programación de Aplicaciones Móviles Nativas (PAMN) del Grado en Ingeniería Informática de la Universidad de Las Palmas de Gran Canaria (ULPGC).

A lo largo de todo el ciclo de vida del software, los tres desarrolladores (Miguel Alonso Corimanya Rojas, Elías Marín Otero y Alejandro José Mentado García) participaron de manera conjunta en la definición de requisitos, sesiones de programación en pareja (*pair programming*), revisiones de código cruzadas y diseño transversal de las distintas Historias de Usuario (HU) y tareas técnicas (TECH).

La distribución del liderazgo técnico e implementación principal por módulos se estructuró de la siguiente forma:

- **Miguel Alonso Corimanya Rojas** (`@AlonsoCR05`) — Liderazgo de la capa de datos (`TECH-01`), persistencia relacional con Room Database, definición de DAOs y entidades, desarrollo del almacén de preferencias en Jetpack DataStore (`TECH-04`), modelos de dominio y casos de uso (`HU-01` a `HU-06`), soporte de divisas (`HU-11`), diseño de los componentes táctiles personalizados (`HU-28`) y redacción de la documentación técnica.
- **Elías Marín Otero** (`@EliasMarin-11`) — Liderazgo de la capa de presentación (`TECH-02`), arquitectura MVVM/UDF con `StateFlow`, navegación centralizada (`HU-12`, `HU-14`, `HU-16`), asistente modal de tarjetas (`HU-17`), presets y diálogos de borrado (`HU-19`), pulido visual de componentes M3 (`HU-20`, `HU-21`), pantalla de reflexión empática post-recaída (`HU-23`), rediseño de cabecera activa (`HU-24`), inmutabilidad de fechas (`HU-25`), personalización visual del temporizador (`HU-27`) y gestión de Pull Requests.
- **Alejandro José Mentado García** (`@Alejajadro05`) — Liderazgo de la integración de componentes nativos de seguridad biométrica `BiometricPrompt` (`HU-08`), tareas en segundo plano con Jetpack WorkManager (`HU-09`, `HU-10`), tematización global de Modo Oscuro accesible (`HU-07`, `HU-22`), pantalla de inicio (`HU-13`), constancia semanal de hábitos (`HU-15`) y configuración de CI/CD en GitHub Actions.

### Nota Técnica sobre la Autoría de Commits y Trabajo Colaborativo en Git

El desarrollo del proyecto se caracterizó por un trabajo en equipo dinámico y estrecho entre los tres integrantes. Durante la fase intermedia del proyecto, el ordenador portátil de Elías Marín Otero presentó un fallo de hardware que le impidió continuar trabajando desde su propio equipo. Para evitar cualquier interrupción en el calendario de entregas, Elías continuó el desarrollo de las historias de usuario trabajando presencialmente en sesión conjunta desde el ordenador de su compañero Alejandro José Mentado García.

Como consecuencia de este trabajo colaborativo directo desde una misma estación de trabajo, diversas contribuciones, integraciones de código y firmas de commits figuran registradas bajo el perfil `@Alejajadro05` (Alejandro José Mentado García), correspondiendo en realidad a desarrollo conjunto en pareja (*pair programming*) realizado por Elías Marín Otero y Alejandro José Mentado García, en coordinación continua con Miguel Alonso Corimanya Rojas.
