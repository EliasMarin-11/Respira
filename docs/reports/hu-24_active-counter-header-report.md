# Informe de Tarea: [HU-24] Rediseño del Header del Contador Activo

## 1. Objetivo de la Tarea
Rediseñar la cabecera del contador activo en el dashboard de **SoberFlow** para dar mayor protagonismo al hábito seleccionado y sustituir el selector genérico por un menú desplegable coherente con **Material Design 3**.

## 2. Componentes y Diseño
- **Cabecera (`MainScreen.kt`):**
  - Nombre del contador con tipografía `headlineMedium`, peso `ExtraBold` y colores adaptados al tema.
  - Indicador desplegable integrado en el área interactiva de selección.
- **Selector personalizado:**
  - Menú con esquinas redondeadas de 16 dp, elevación tonal y de sombra sutiles, y colores de superficie del tema.
  - Iconografía para distinguir el contador activo, otros contadores y la acción para añadir uno nuevo.
  - Opción activa resaltada con `primaryContainer` y marca de selección.
- **Tarjeta de progreso (`SobrietyProgressCard.kt`):**
  - Nombre del hábito destacado con tipografía `headlineMedium` y peso `ExtraBold`, en blanco sobre la tarjeta oscura.
  - Etiqueta «LIBRE DE» separada del nombre para reforzar la jerarquía tipográfica y legibilidad.

## 3. Verificación
- Compilación y pruebas unitarias completadas correctamente con `testDebugUnitTest`.
- Sincronización de los cambios en la rama `feature/HU-24-counter-header-redesign`.
