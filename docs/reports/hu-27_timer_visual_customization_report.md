# Informe de Tarea: [HU-27] Personalización visual del temporizador y reloj de sobriedad

## 1. Objetivo de la Tarea
Permitir al usuario seleccionar y personalizar el estilo visual del reloj/temporizador principal de sobriedad en la aplicación **SoberFlow**. Se ofrecen tres variantes estéticas adaptadas a Material Design 3 (M3):
- **Digital Estándar:** Barras inclinadas de progreso (`SlantedProgressBar`).
- **Anillo Circular:** Indicador circular animado con conteo en tiempo real.
- **Minimalista:** Tipografía limpia y grande centrada.

## 2. Implementación Realizada
- **Capa de Dominio (`TimerStyle.kt`):** Definición del `enum class TimerStyle` con los valores `DIGITAL_STANDARD`, `CIRCULAR_PROGRESS` y `MINIMALIST`.
- **Capa de Datos (`UserPreferences.kt` & `UserPreferencesRepository.kt`):** Persistencia asíncrona de la preferencia de estilo mediante Jetpack DataStore.
- **Capa de Presentación (`SettingsScreen.kt`, `SettingsViewModel.kt`, `CounterViewModel.kt`, `MainScreen.kt`):**
  - Selector interactivo mediante `FilterChip` en la pantalla de Ajustes.
  - Suministro del estilo activo en `CounterUiState` hacia el componente visual.
- **Componentes UI (`SobrietyProgressCard.kt`):** Renderizado condicional segundo a segundo adaptado perfectamente a Modo Claro y Modo Oscuro.

## 3. Verificación
- Compilación exitosa del proyecto (`Build finished successfully`).
- Verificación del cumplimiento de los criterios de aceptación y funcionamiento en tiempo real.
