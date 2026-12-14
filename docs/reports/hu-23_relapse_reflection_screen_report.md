# Informe de Tarea: [HU-23] Pantalla de Reflexión Empática y Animación de Recaída

## 1. Objetivo de la Tarea
Implementar de manera íntegra y con transiciones cronológicas estipuladas la **pantalla de reflexión empática post-recaída (`RelapseReflectionScreen`)** en la aplicación **SoberFlow**. Su propósito es ofrecer apoyo emocional y resiliencia tras registrar una recaída, mostrando de forma secuencial fundidos a blanco, imágenes aleatorias de hojas con escalado dinámico (`hoja_2`, `hoja_3`, `hoja_cayendo`, `hoja_arbol`, `muchas_hojas`), una frase motivacional de un catálogo de 22 citas y un botón destacado de reinicio ("Volver a empezar").

## 2. Componentes y Arquitectura
- **Capa de Dominio (`RelapseQuotes.kt`):** Catálogo con 22 frases empáticas y función `getRandomQuote()`.
- **Componentes de UI y Helper (`RelapseImages.kt` & `RelapseReflectionScreen.kt`):**
  - Carga aleatoria de recursos gráficos de hojas con factores de escala diferenciados para dar mayor protagonismo visual a elementos como "hojas cayendo" o "muchas hojas".
  - Secuencia de animación en 4 fases (`Animatable` y `LaunchedEffect`):
    1. Fundido inicial lento a blanco (1400ms).
    2. Aparición gradual de la imagen y la frase (1000ms).
    3. Pausa de reflexión (2000ms).
    4. Aparición suave del botón principal "Volver a empezar" (800ms).
- **Integración (`CounterViewModel.kt` & `MainActivity.kt`):**
  - Gestión del estado UDF con `isRelapseReflectionActive`.
  - Reseteo asíncrono del contador a 0 en `Dispatchers.IO` y navegación de retorno al dashboard.

## 3. Verificación
- Compilación exitosa del proyecto (`Build finished successfully`).
- Sincronización completa con el repositorio remoto mediante Git.
