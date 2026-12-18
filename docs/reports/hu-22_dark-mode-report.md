# Informe de Tarea: [HU-22] Implementación y Refinamiento del Modo Oscuro

## 1. Objetivo de la Tarea
Crear una experiencia consistente de modo oscuro en **SoberFlow**, con jerarquía visual Material 3, contenedores elevados, texto de alto contraste y conmutación dinámica de recursos gráficos.

## 2. Componentes y Diseño
- **Paleta (`Color.kt` y `Theme.kt`):**
  - Fondo principal `#0E1116`.
  - Superficies y tarjetas con niveles `surfaceContainer`, `surfaceContainerHigh` y `surfaceVariant`.
  - Texto principal `#E6E8EC`, texto secundario `#94A3B8` y acentos esmeralda/azulados.
  - Desactivación de color dinámico para mantener una identidad visual coherente.
- **Pantallas y componentes:**
  - Calendario con días normales en `onSurface`, estados seleccionados o sobrios con contenedores tonales y recarga en `secondary`.
  - Calendario, historial de recaídas y tarjetas de rachas usando la misma jerarquía de acento.
  - Diálogos y superficies de registro de recaída con `surfaceContainerHigh`.
  - Botones de registro con la paleta esmeralda/azulada y sin tonos naranjas.
- **Imágenes (`RelapseImages.kt` y `RelapseReflectionScreen.kt`):**
  - Selección automática de recursos `_modo_oscuro` según la preferencia global o el tema del sistema.
  - Mantención de las imágenes estándar cuando la aplicación usa modo claro.

## 3. Verificación
- Compilación exitosa de `:app:assembleDebug`.
- Sincronización prevista en la rama `feature/HU-22-dark-mode`.
