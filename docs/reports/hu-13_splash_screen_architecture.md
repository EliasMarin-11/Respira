# Arquitectura e Implementación Técnica: Pantalla de Carga y Transición Motivacional (HU-13) en SoberFlow

## 1. Introducción y Objetivos
La **Pantalla de Carga (Splash Screen)** de SoberFlow (HU-13) tiene como objetivo transformar el proceso de inicialización y carga asíncrona de datos (DataStore y Room) en una experiencia de usuario (UX) relajada, estética e inspiradora desde el primer segundo de interacción.

### Objetivos Clave:
* **Identidad de Marca Minimalista**: Presentación del logo vectorizado de SoberFlow sin distracciones tipográficas secundarias, tintado con el color primario de sobriedad (`EmeraldAccent`).
* **Feedback de Carga Animado**: Barra de progreso horizontal fluida que avanza de 0% a 100% garantizando un tiempo mínimo de visualización (~3.0 segundos) para evitar parpadeos visuales al recuperar datos locales.
* **Refuerzo Psicológico Positivo**: Exposición rotativa de citas motivacionales y de disciplina personal de autores históricos y filosóficos.

---

## 2. Arquitectura de UI en Jetpack Compose

La pantalla de carga está encapsulada en el composable modular `SplashScreen.kt`, ubicado en el paquete `com.example.soberflow.ui.screens.splash`.

### 2.1 Componentes y Distribución

```
+-------------------------------------------------------+
|                                                       |
|                                                       |
|                  [ Logo Minimalista ]                 |
|                       (170.dp)                        |
|                                                       |
|             [==== LinearProgress =================]   |
|                                                       |
|                                                       |
|                                                       |
|         "Un viaje de mil millas comienza con..."       |
|                       — Lao Tsé                       |
+-------------------------------------------------------+
```

1. **Sección Central (Logo & Barra)**:
   * **Logo**: Renderizado mediante `Image` con `painterResource(R.drawable.ic_soberflow_logo)`, aplicando `ColorFilter.tint(EmeraldAccent)` y un tamaño destacado de `170.dp`.
   * **Barra de Progreso**: Implementada con `LinearProgressIndicator` con esquinas redondeadas (`RoundedCornerShape(3.dp)`) y un ancho del `65%` de la pantalla.

2. **Sección Inferior (Cita Motivacional)**:
   * **Modelo de Datos**: Estructura inmutable `data class Quote(val text: String, val author: String)`.
   * **Selección Aleatoria**: Al instanciarse el composable, se evalúa `val selectedQuote = remember { motivationalQuotes.random() }`, garantizando una cita distinta en cada arranque sin recomposiciones innecesarias.
   * **Tipografía**: Cita en cursiva (`15.sp`, `lineHeight = 22.sp`) y autor destacado en negrita (`13.sp`, `EmeraldAccent`).

---

## 3. Manejo de Estado y Animación de Carga

### 3.1 Animación del Progreso (`Animatable`)

La animación de la barra utiliza `Animatable` dentro de un `LaunchedEffect(Unit)` para asegurar una progresión determinista y suave:

```kotlin
val progress = remember { Animatable(0f) }

LaunchedEffect(Unit) {
    progress.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 2700)
    )
    delay(300) // Pausa de estabilización previa a la transición
    onSplashFinished()
}
```

### 3.2 Integración en `MainActivity.kt` (Orquestación del Flujo)

En `MainActivity`, la pantalla de carga se gestiona a través de un estado local reactivo (`remember { mutableStateOf(false) }`) que actúa como puerta de enlace antes de evaluar la biometría (`BiometricGateState`) o la navegación principal (`CounterScreen`):

```kotlin
var isSplashFinished by remember { mutableStateOf(false) }

if (!isSplashFinished) {
    SplashScreen(
        onSplashFinished = {
            isSplashFinished = true
        }
    )
} else {
    when (val state = biometricState) {
        is BiometricGateState.Loading -> { /* ... */ }
        is BiometricGateState.Locked  -> { /* ... */ }
        is BiometricGateState.Unlocked -> { CounterScreen(viewModel = counterViewModel) }
    }
}
```

---

## 4. Guía de Verificación y Pruebas Unitarias

### 4.1 Pruebas de Interfaz (Compose UI Tests)
* Verificar que la `SplashScreen` renderiza el logo y la cita sin desbordamientos de texto.
* Comprobar que `onSplashFinished` se invoca exactamente una vez tras completarse la animación.

### 4.2 Verificación de Sincronización Gradle y Build
Asegurar que las importaciones de Compose State se encuentren presentes en `MainActivity.kt`:
* `androidx.compose.runtime.getValue`
* `androidx.compose.runtime.setValue`
* `androidx.compose.runtime.remember`
* `androidx.compose.runtime.mutableStateOf`

---

## 5. Resumen de Archivos Modificados y Creados

| Archivo | Ubicación | Descripción |
| :--- | :--- | :--- |
| `SplashScreen.kt` | `ui/screens/splash/` | Componente de pantalla de carga con logo, animación y citas. |
| `ic_soberflow_logo.xml` / `.png` | `res/drawable/` | Recurso vectorial del logo minimalista de la app. |
| `MainActivity.kt` | Raíz del paquete | Orquestación de la vista Splash previa a la biometría y navegación. |
