# Informe de Tarea: Rediseño de la Pantalla de Ajustes (Settings Screen)

## 1. Objetivo de la Tarea
El objetivo principal de esta tarea en la rama `feature/redesign-settings-screen` es el **rediseño integral de la pantalla de ajustes (`SettingsScreen`)** de la aplicación **SoberFlow**. 

Esta evolución visual y funcional busca:
- Adaptar la interfaz a las guías modernas de **Material Design 3**.
- Mejorar la experiencia de usuario (UX) mediante secciones organizadas para las preferencias de la aplicación (gestión de biometría, hora de recordatorio con WorkManager y selector de moneda).
- Mantener la arquitectura **MVVM + UDF (Unidirectional Data Flow)** utilizando `StateFlow` y persistencia con `Jetpack DataStore`.
- Garantizar el cumplimiento de los estándares de accesibilidad **WCAG 2.1 AA** (contrastes de color, áreas táctiles de mínimo 48dp y etiquetas descriptivas).

## 2. Componentes y Arquitectura
- **Vista (`SettingsScreen.kt`):** Interfaz declarativa en Jetpack Compose con componentes modernos y tarjetas de configuración interactivas.
- **ViewModel (`SettingsViewModel.kt`):** Gestión del estado de preferencias mediante `StateFlow` y reactividad no bloqueante.
- **Modelo y Persistencia (`UserPreferencesRepository.kt`):** Almacenamiento local seguro basado en Jetpack DataStore (*offline-first*).

## 3. Verificación
- Verificación mediante compilación exitosa del módulo y pruebas unitarias de ViewModel.
