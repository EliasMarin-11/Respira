# Respira

> Aplicación móvil nativa para Android (Kotlin) para el seguimiento de la sobriedad, la gestión de hábitos saludables y el control del ahorro personal.

Proyecto de la asignatura **Programación de Aplicaciones Móviles Nativas (PAMN)** del Grado en Ingeniería Informática (ULPGC). **Grupo 20.**

## Descripción

Respira ayuda a hacer un seguimiento del tiempo transcurrido sin una conducta que se quiere abandonar (alcohol, tabaco, apuestas, redes sociales…). Calcula en tiempo real el dinero ahorrado y el tiempo ganado, y propone hábitos saludables de reemplazo. Las recaídas no se tratan como un fracaso: se registran con su detonante y una nota, y se muestra una pantalla de reflexión empática.

El proyecto se alinea con el **ODS 3 (Salud y Bienestar)** de la Agenda 2030.

La aplicación es **offline-first**: no declara el permiso de Internet y todos los datos se guardan únicamente en el dispositivo.

## Funcionalidades

- **Contadores:** varios contadores, con selector del contador activo. Cada uno mide dinero, tiempo o ambos (`MONEY_ONLY`, `TIME_ONLY`, `BOTH`) y el nombre no se puede editar una vez creado.
- **Métricas en tiempo real:** tiempo sobrio (años, meses, días, horas, minutos y segundos), dinero ahorrado y tiempo ganado, con moneda configurable (€, $, £). La racha se mide desde la última recaída; el ahorro, desde el inicio del seguimiento.
- **Recaídas:** registro con detonante y nota, y pantalla de reflexión con una transición animada y una frase elegida de un catálogo de 22.
- **Hábitos de reemplazo:** lista diaria por contador con barra de progreso, resumen semanal y racha. El estado se reinicia a las 00:00 porque se calcula a partir del día actual, sin ninguna tarea programada.
- **Calendario mensual:** días sobrios, recaídas y hoy. Un día solo cuenta como completado al pasar de las 00:00, y los días pasados se guardan de forma consolidada.
- **Onboarding** por tarjetas en el primer arranque y pantalla de carga (*splash*).
- **Bloqueo biométrico** con `BiometricPrompt` (huella). Se vuelve a pedir al volver desde segundo plano, no al rotar la pantalla.
- **Recordatorio diario** a la hora elegida en Ajustes (`WorkManager` con notificación local y permiso de notificaciones en Android 13+).
- **Modo claro y oscuro**, paleta propia en verde esmeralda e icono adaptativo con capa monocromática.

## Arquitectura

MVVM con flujo unidireccional de datos (UDF), organizada en tres capas:

- **Presentación (`ui`):** pantallas en Jetpack Compose sin estado propio, un `UiState` inmutable y un `ViewModel` que lo expone como `StateFlow`.
- **Dominio (`domain`):** modelos, casos de uso y utilidades puras (racha, calendario, hábitos). Los repositorios se definen como interfaces.
- **Datos (`data`):** implementaciones de los repositorios, Room (SQLite) y DataStore.

La inyección de dependencias es **manual**: `MainActivity` crea la base de datos, los repositorios y los casos de uso, y los entrega a los ViewModels con `ViewModelProvider.Factory`.

```text
app/src/main/java/com/example/soberflow
├── data
│   ├── local        # Room: entidades, DAOs, migraciones; DataStore: preferencias
│   └── repository   # Implementaciones de los repositorios
├── domain
│   ├── model        # Counter, Habit, Relapse, DailyRecord, SobrietyStats…
│   ├── repository   # Interfaces de los repositorios
│   ├── usecase      # Casos de uso (contadores, recaídas, estadísticas)
│   └── util         # Racha, calendario mensual, hábitos completados
├── ui
│   ├── components   # Tarjetas, diálogos y componentes reutilizables
│   ├── navigation   # NavHost y rutas
│   ├── screens      # Contador, calendario, hábitos, ajustes, onboarding, bloqueo…
│   └── theme        # Colores, tipografía y tema Material 3
├── security         # BiometricAuthManager
└── worker           # DailyReminderWorker y ReminderScheduler
```

## Persistencia

- **Room** (base de datos versión 3), con cinco tablas: `counters`, `habits`, `habit_logs`, `relapses` y `daily_records`. Las migraciones 1→2 y 2→3 están escritas en SQL. Al borrar un contador se eliminan en una única transacción sus hábitos, recaídas y registros diarios.
- **DataStore Preferences:** moneda, biometría activada, hora del recordatorio, tema oscuro, primer arranque y contador seleccionado.

## Stack tecnológico

| Área | Tecnología | Versión |
| :--- | :--- | :--- |
| Lenguaje | Kotlin | 2.2.10 |
| Interfaz | Jetpack Compose + Material Design 3 | BOM 2026.02.01 |
| Persistencia | Room (con KSP) | 2.8.5 |
| Preferencias | DataStore Preferences | 1.1.7 |
| Concurrencia | Corrutinas, `Flow` y `StateFlow` | — |
| Segundo plano | WorkManager | 2.9.0 |
| Seguridad | AndroidX Biometric | 1.1.0 |
| Navegación | Navigation Compose | 2.8.5 |
| Pruebas | JUnit 4 y `kotlinx-coroutines-test` | 4.13.2 / 1.10.1 |
| SDK | `minSdk` 24 (Android 7.0), `targetSdk` y `compileSdk` 37 | — |

## Compilación y ejecución

Requisitos: Android Studio reciente y JDK 17.

```bash
git clone https://github.com/EliasMarin-11/Respira.git
cd Respira
./gradlew assembleDebug          # genera app/build/outputs/apk/debug/app-debug.apk
./gradlew testDebugUnitTest      # ejecuta las pruebas unitarias
```

También se puede abrir la carpeta en Android Studio y ejecutarla en un emulador o dispositivo con Android 7.0 o superior.

> El producto se llama **Respira**, pero el paquete interno (`com.example.soberflow`) y algunos nombres de clase conservan el nombre anterior del proyecto.

## Pruebas y calidad

- **48 pruebas unitarias** (47 propias y la de plantilla de Android Studio) sobre ViewModels, casos de uso, utilidades de dominio, preferencias y cálculo del recordatorio. Se ejecutan en JVM, con repositorios falsos en memoria.
- **Integración continua:** un workflow compila la variante *debug* y ejecuta las pruebas en cada *pull request* hacia `main`.
- **Pruebas manuales** en un emulador (perfil *Medium Phone*, API 37) de biometría, recordatorio, tema, moneda y flujo completo de la aplicación.
- Cada historia de usuario dispone de un informe técnico en `docs/reports`.

## Limitaciones conocidas

- Se mantiene `fallbackToDestructiveMigration` y no se exporta el esquema de Room; habría que sustituirlo por migraciones verificadas antes de publicar.
- Las tablas `habits`, `relapses` y `daily_records` referencian al contador por `counterId` sin clave foránea; el borrado en cascada se hace por código.
- `HabitRepository` expone entidades de Room en lugar de modelos de dominio.
- No hay pruebas instrumentadas de interfaz ni de los DAO.
- Las pruebas manuales se hicieron solo en Android API 37, aunque `minSdk` es 24.
- El recordatorio de WorkManager puede retrasarse unos segundos, porque no garantiza puntualidad exacta.

## Integrantes del Equipo y Créditos Académicos

El proyecto ha sido elaborado mediante una metodología de desarrollo colaborativo continuo entre los tres integrantes del equipo para la asignatura Programación de Aplicaciones Móviles Nativas (PAMN) del Grado en Ingeniería Informática de la Universidad de Las Palmas de Gran Canaria (ULPGC).

A lo largo de todo el ciclo de vida del software, los tres desarrolladores (Miguel Alonso Corimanya Rojas, Elías Marín Otero y Alejandro José Mentado García) participaron de manera conjunta en la definición de requisitos, sesiones de programación en pareja (*pair programming*), revisiones de código cruzadas y diseño transversal de las distintas Historias de Usuario (HU) y tareas técnicas (TECH).

La distribución del liderazgo técnico e implementación principal por módulos se estructuró de la siguiente forma:

- **Miguel Alonso Corimanya Rojas** (`@AlonsoCR05`) — Liderazgo de la capa de datos (`TECH-01`), persistencia relacional con Room Database, definición de DAOs y entidades, desarrollo del almacén de preferencias en Jetpack DataStore (`TECH-04`), modelos de dominio y casos de uso (`HU-01` a `HU-06`), soporte de divisas (`HU-11`), y redacción de la documentación técnica.
- **Elías Marín Otero** (`@EliasMarin-11`) — Liderazgo de la capa de presentación (`TECH-02`), arquitectura MVVM/UDF con `StateFlow`, navegación centralizada (`HU-12`, `HU-14`, `HU-16`), asistente modal de tarjetas (`HU-17`), presets y diálogos de borrado (`HU-19`), pulido visual de componentes M3 (`HU-20`, `HU-21`), pantalla de reflexión empática post-recaída (`HU-23`), rediseño de cabecera activa (`HU-24`), inmutabilidad de fechas (`HU-25`) y gestión de Pull Requests.
- **Alejandro José Mentado García** (`@Alejajadro05`) — Liderazgo de la integración de componentes nativos de seguridad biométrica `BiometricPrompt` (`HU-08`), tareas en segundo plano con Jetpack WorkManager (`HU-09`, `HU-10`), tematización global de Modo Oscuro accesible (`HU-07`, `HU-22`), pantalla de inicio (`HU-13`), constancia semanal de hábitos (`HU-15`) y configuración de CI/CD en GitHub Actions.

> **Nota sobre la autoría de los commits:** algunos commits figuran a nombre de Alejandro José Mentado García porque Elías Marín Otero los realizó desde el ordenador de su compañero, con la sesión de Git de este sin cambiar.

## Documentación
 
- `docs/reports`: un informe técnico por historia de usuario.
- La memoria final del proyecto se entrega en PDF aparte.
