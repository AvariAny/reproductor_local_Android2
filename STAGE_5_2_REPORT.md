# SONIQ Android2 · Etapa 5.2

Implementación en `develop`, base `2f382b5762dc4888a4cf5856d3faf166358c1da2`. Se usó el proyecto iOS como referencia en `35552f75e306ffefc939609d7c697998f6716a61`. El usuario aprobó 5.1.1 mediante 17 pruebas físicas satisfactorias al autorizar 5.2 el 16 de diciembre de 2026. Se registra el resultado agregado que comunicó el usuario. [Informe histórico de 5.1.1](STAGE_5_1_1_REPORT.md) · [Plan de 14 etapas](FINAL_ROADMAP.md).

## Entrega

- **Temas.** El selector muestra SONIQ primero como tema operativo. DataStore guarda su ID estable. Los intentos de aplicar Neón o Aurora desde el store se rechazan. Sus fichas muestran los colores y el arte de referencia con el rótulo «Demostración visual». Las demostraciones de la etapa original 12 y la variante Standard siguen pendientes.
- **Perfil.** «Mi perfil» es el nombre inicial. El editor recorta blancos exteriores al guardar, deshabilita nombres vacíos y limita la entrada a 60 grafemas mediante ICU. Photo Picker entrega la imagen elegida, con el selector de documentos como vía alternativa de AndroidX. El recorte centrado aplica la orientación EXIF a una región muestreada y guarda un JPEG privado de 512 × 512 px. La nueva referencia se confirma en DataStore antes de retirar la foto anterior. El botón Quitar foto devuelve el avatar predeterminado. [Photo Picker](https://developer.android.com/training/data-storage/shared/photo-picker) · [BitmapRegionDecoder](https://developer.android.com/reference/android/graphics/BitmapRegionDecoder).
- **Configuración y biblioteca.** El menú agrupa Perfil, Ecualizador e Importar y mantiene las acciones SAF, carpeta, permiso de MediaStore, refresco y reproducción. El perfil recibe el mismo `CatalogSnapshot` de biblioteca. Muestra canciones, listas y duración en sus tarjetas. «Tu espacio» contiene tamaño y accesos a álbumes, artistas, géneros y carpetas con sus recuentos reales. Los totales desconocidos se presentan como tales. La navegación usa una sola instancia del minirreproductor.
- **Ecualizador.** Abre el mensaje informativo de iOS sobre los controles de audio de una próxima versión. La superficie de Android es un diálogo de Compose.
- **Roadmap.** Se propone cierre funcional para las etapas originales 3 y 9, con compatibilidad, proveedores SAF y almacenamiento extraíble aún abiertos. En la etapa original 7, `SoniqSongsView.swift` muestra el orden del catálogo y filtra títulos, mientras `SoniqFavoritesView.swift` admite invertir el orden por fecha de favorito. Android conserva ese comportamiento. [Estado y criterios](PENDING_TASKS.md#seguimiento-de-la-etapa-52).

## Archivos y adaptaciones

| Archivos Kotlin | Referencia y responsabilidad |
|---|---|
| `themes/PlayerTheme.kt`, `ThemeStore.kt`, `LibraryComponent.kt`, `ThemeArtworkView.kt`, `ThemePickerView.kt` | Archivos homónimos de `Themes/` en Swift. Describen las piezas visuales, su arte y la preferencia operativa. Las dos miniaturas JPEG proceden de `SoniqOrbit` y `NeonSunset`. Aurora usa la onda del diseño. |
| `library/sections/LocalProfileView.kt`, `library/sections/profile/LocalProfileStore.kt`, `ProfileAvatar.kt`, `ProfileEditorView.kt`, `SoniqProfileView.kt` | Archivos homónimos de `Library/Sections/` y `Profile/`. El store usa JPEG y DataStore. La vista usa los recuentos de Room. |
| `library/sections/EqualizerInfoView.kt`, `library/components/header/SoniqSettingsMenu.kt`, `SoniqAppHeader.kt`, `library/LibraryView.kt` | Vistas homónimas de Swift. Se comparte la cabecera de 80 dp y la misma sesión. El perfil concentra edición y Temas en sus accesos visibles. Las operaciones de archivos y permisos aparecen una vez en Configuración. |
| `ContentView.kt`, `MainActivity.kt`, `platform/AppContainer.kt`, `platform/storage/SoniqPreferences.kt` | Composición nativa. La entrada equivale a `MyApp.swift` y la raíz a `ContentView.swift`. Los mismos archivos de preferencias conservan playback, perfil y tema. |
| `platform/media/ProfilePhotoAccess.kt`, `platform/ui/SoniqPageSheet.kt`, `player/soniq/SoniqPlayerHeader.kt` | Adaptaciones Android para decodificar la URI seleccionada, presentar equivalentes de hojas SwiftUI y añadir símbolos reutilizables al registro existente. `build.gradle.kts` declara AndroidX ExifInterface. |
| `LocalProfileStoreTest.kt`, `SoniqNavigationTest.kt` | Pruebas Android de perfil, grafemas, EXIF, tema y navegación con audio activo. |

Las referencias gráficas iOS existentes cubren biblioteca y minirreproductor. Para las vistas nuevas se comparó con la composición SwiftUI. Los diálogos, textos ampliados y el selector de fotos usan tratamientos nativos. [Diseño](DESIGN_SYSTEM.md) · [Matriz Swift–Kotlin](IOS_ANDROID_PARITY.md#corrección-52) · [Auditoría de equivalencias](IOS_ANDROID_PARITY_FINAL_AUDIT.md#corrección-52).

## Capturas

- [Perfil predeterminado](build/stage5.2/perfil-predeterminado.png) · [Perfil personalizado](build/stage5.2/perfil-personalizado.png) · [Editor de perfil](build/stage5.2/editor-perfil.png).
- [Selector nativo de foto](build/stage5.2/selector-avatar.png) · [Vista previa del recorte](build/stage5.2/recorte-avatar.png).
- [Configuración](build/stage5.2/configuracion.png) · [Selector de temas](build/stage5.2/temas.png) · [Ecualizador informativo](build/stage5.2/ecualizador.png).

## Validación

- [APK de depuración](build/stage5.2/SONIQ-5.2-debug.apk). Firma v2 verificada. SHA-256 `3f4f7e321276b61ea32da77bc47e2d7f4396c5b9ee5d5df98fe9a1f5524026d9`. [Verificación de firma](build/stage5.2/firma-apk.log).
- Pasaron `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest` y `lintDebug`. JVM registró **16 pruebas y 0 fallos**. Lint registró 0 errores y 7 avisos. [Registro de Gradle](build/stage5.2/gradle.log) · [Lint](app/build/reports/lint-results-debug.html).
- Suite general en API 37, Android 17. **29 aprobadas, 0 fallidas y 7 omitidas por condiciones del escenario**. Las fases de reinicio, MediaStore y SAF se ejecutan por separado. [Resultados instrumentados](build/stage5.2/instrumentacion.log).
- Las omisiones fueron dos escenarios de MediaStore, recuperación de cola por reinicio, fases del árbol SAF, identificación SAF con archivo movido, posición al perder una fuente y corpus de escala. MediaStore y el reinicio se repitieron como pruebas dedicadas. El árbol se verificó por la interfaz. El escenario de posición con pista indisponible, la recuperación SAF con cambio de URI y el corpus preliminar conservan su evidencia de 5.1 y 5.1.1.
- Recorrido repetido sobre el APK final, tras ajustar las tarjetas para texto ampliado. **7 aprobadas y 0 fallidas** en perfil y navegación. [Suite del APK final](build/stage5.2/instrumentacion-apk-final.log).
- Los dos recorridos iniciales del APK final buscaban la carpeta y el título del listado en la primera pantalla. La prueba ahora encuentra la carpeta desplazando el listado y comprueba que volver conserva esa posición. [Recorrido inicial](build/stage5.2/instrumentacion-reflujo-inicial.log) · [Segundo recorrido](build/stage5.2/instrumentacion-retorno-inicial.log).
- El selector nativo aceptó una imagen de 6000 × 3600 px. Se comprobó el JPEG privado de 512 × 512 px y la recuperación del nombre y la foto en un proceso nuevo. [Recorrido del perfil](build/stage5.2/perfil-foto.log) · [Dimensiones del JPEG](build/stage5.2/avatar-dimensiones.log) · [Vista previa](build/stage5.2/recorte-avatar.png).
- Cancelar el selector mantuvo la foto guardada y devolvió el control al editor.
- La segunda foto se confirmó con un JPEG privado diferente y se retiró el anterior. [Perfil con foto sustituida](build/stage5.2/perfil-foto-sustituida.png).
- El reinicio cambió el ID de arranque de Android. Media3 restauró la secuencia aleatoria, el contexto y 21.543 ms en pausa. [Reinicio controlado](build/stage5.2/reinicio.log).
- Tras el reinicio, el perfil conservó nombre y foto, y el selector mostró SONIQ. Quitar foto restableció el avatar inicial y retiró el JPEG. [Perfil tras reiniciar](build/stage5.2/perfil-tras-reinicio.png).
- La navegación por Perfil, Temas y Ecualizador mantuvo la pista activa, la cola y la geometría del minirreproductor. [Pruebas de reproducción y navegación](build/stage5.2/reproduccion-y-cabecera.log).
- La regresión reprodujo dos permutaciones diferentes de la misma colección y verificó la edición de cola, la restauración en pausa, Recientes, Siguiente y la cabecera de la biblioteca. [Permutaciones y medición de cabecera](build/stage5.2/reproduccion-y-cabecera.log).
- MediaStore conservó los UUID al trasladar y renombrar archivos, respetó la exclusión SAF previa y añadió nuevas canciones durante el audio activo. [Pruebas dedicadas de MediaStore](build/stage5.2/mediastore.log).
- La comprobación de Room encontró una sola entrada para la pista SAF de referencia, con el mismo UUID, permiso SAF y una ruta alternativa MediaStore. [Cruce de las dos vías](build/stage5.2/coexistencia.log).
- Se cotejaron los recuentos y la duración del perfil con Room. [Estadísticas de biblioteca](build/stage5.2/perfil-estadisticas.png) · [Comprobaciones de interfaz](build/stage5.2/comprobaciones-ui.log).
- El campo Nombre y Guardar quedaron accesibles con teclado a 1,3× y 2× en el APK final. Las tarjetas del perfil pasan a una columna cuando necesitan más ancho. [Perfil al 200 %](build/stage5.2/perfil-fuente-2.0.png) · [Editor con teclado](build/stage5.2/editor-teclado-fuente-2.0.png).
- El emulador conservó la composición vertical al solicitar giro de pantalla. [Captura de orientación](build/stage5.2/orientacion-apaisada-solicitada.png).
- El selector SAF importó una canción de raíz y otra a dos niveles. El reescaneo conservó los UUID. El menú seguía mostrando el acceso al permiso con la detección revocada. [Árbol SAF](build/stage5.2/saf.log) · [Configuración con permiso revocado](build/stage5.2/configuracion-permiso.png).
- La portada embebida y su geometría se comprobaron en Canciones antes y después de navegar al perfil. La evaluación de parpadeo cuadro a cuadro permanece en VS-01. [Portada antes](build/stage5.2/portada-antes-de-perfil.png) · [Portada al volver](build/stage5.2/portada-al-volver-del-perfil.png).
- `git diff --check` pasó. Android sigue sobre el mismo HEAD y el repositorio iOS permaneció limpio.

## Límites de aceptación

La validación de 5.2 se realizó en el emulador API 37. Quedan API 26, 32 y 33, aceptación física de las rutas nuevas y comprobación con otros proveedores de fotografías. La cobertura formal de TalkBack, teclado externo y escala pertenece a QA-02 y VS-02. La aceptación física comunicada por el usuario corresponde a 5.1.1.

Las pantallas de demostración de Neón y Aurora requieren autorización explícita.
