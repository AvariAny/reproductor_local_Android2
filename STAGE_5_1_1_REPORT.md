# SONIQ Android2 · Corrección 5.1.1

Rama `develop`, base `f4fc313`, con iOS como referencia de solo lectura en `35552f75e306ffefc939609d7c697998f6716a61`. El checklist original de 14 etapas conserva la referencia del producto. Esta corrección interviene en importación, transporte, navegación y reproductores. [Plan definitivo](FINAL_ROADMAP.md) · [Pendientes](PENDING_TASKS.md).

## Decisiones y correspondencias

| Alcance | Implementación |
|---|---|
| Cola y transporte, RP-02 | `PlaybackQueue.kt` es el auxiliar del único `AudioPlayerService.kt`. Las acciones de Canciones, Favoritos, Listas, Álbumes, Artistas, Géneros y Carpetas llegan a la misma orden de colección. La cola muestra una permutación completa, comienza en su primera pista y avanza por posición. Si una nueva permutación coincide con la anterior para el mismo contexto y conjunto de UUID, se rota una posición. Se guarda la firma de la última permutación de cada colección con el checkpoint. |
| Activación dentro de una sesión | Se preservan la pista, la posición y el prefijo visible. El modo aleatorio permuta el sufijo. Al desactivarlo, el sufijo vuelve al orden de la colección con las operaciones de arrastre aplicadas. Siguiente es secuencial en la cola efectiva y la repetición de una pista tiene prioridad al finalizar naturalmente. La nueva música disponible entra en la biblioteca y se incorpora a una cola cuando el usuario la selecciona o inicia de nuevo la colección. Aleatorio de Canciones usa el catálogo completo. |
| Checkpoint | DataStore conserva UUID, posición, contexto, orden efectivo, orden de referencia y modos en la misma escritura. Una selección anterior sin datos de cola sigue restaurando desde el catálogo. La secuencia activa se restaura al volver a abrir SONIQ en pausa. |
| Cabecera, VS-01 | `SoniqAppHeader.kt` comparte un alto de 80 dp, márgenes laterales de 18 dp, bandas verticales de 18 y 15 dp y botón de 47 dp. Los títulos se truncan a una línea dentro de la cabecera. El botón Atrás usa el mismo eje vertical. Los insets siguen a cargo de la pantalla. Las portadas y los títulos informativos siguen en sus detalles. |
| Siguiente, QA-02 | El reproductor completo y el mini comparten el botón circular. Su estado deshabilitado usa opacidad de borde, gradiente y símbolo, conserva los límites y expone el estado a accesibilidad. El modo sin siguiente excluye la acción y su capa de pulsación. Los controles activos conservan sus indicaciones. |
| MediaStore, IM-06 | El permiso es `READ_MEDIA_AUDIO` en API 33+ y `READ_EXTERNAL_STORAGE` hasta API 32. La primera solicitud se acompaña de explicación. El rechazo deja operativos catálogo y SAF, y Configuración permite conceder el permiso más tarde. La consulta y lectura se ejecutan fuera del hilo principal. |
| Descubrimiento y actualización | `MediaStoreAudioAccess.kt` consulta volúmenes externos accesibles. Acepta MIME de audio o extensiones soportadas y excluye las categorías de tonos, alarma, notificación y grabación disponibles en el proveedor, además de sus carpetas estándar. El código nativo valida que cada alta contenga audio. El observador vive en primer plano y agrupa cambios con una ventana de 350 ms. Cada reapertura comprueba el índice. Cada versión y revisión de documento permite omitir la lectura completa de registros sin cambios. |
| Relación SAF y MediaStore | Room v6 añade un índice de rutas MediaStore que conserva los UUID de la tabla `songs`. Se cotejan IDs canónicos del proveedor u objetos regulares accesibles por dispositivo e inodo. La huella SHA-256 vuelve a cotejarse cuando una ruta pierde su registro y se intenta asociar de nuevo por identidad física. Archivos físicamente distintos pueden coexistir aunque tengan igual nombre o contenido. Cada mecanismo respeta las exclusiones que puede identificar. La invalidación de una ruta o la revocación del permiso conserva las filas y relaciones. Las referencias SAF coexisten con la URI MediaStore y se liberan según el contrato de 5.1. |

MediaStore y el permiso nativo son adaptaciones exclusivas de Android. `SongLibrary.swift` sigue siendo la referencia de catálogo e ingesta. Las vistas Swift de cabecera, detalles, cola y transporte conservaron sus equivalentes Kotlin. El auxiliar de detección y el reconciliador reutilizan la ingesta de documentos y Room. [Matriz de paridad](IOS_ANDROID_PARITY.md#corrección-511) · [MediaStore en Android](https://developer.android.com/reference/android/provider/MediaStore) · [Reproductor delegado de Media3](https://developer.android.com/reference/androidx/media3/common/ForwardingSimpleBasePlayer).

## Validación

- Gradle registró **16 pruebas JVM y 0 fallos**. Pasaron `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest` y `lintDebug`. Lint registró 0 errores y 7 avisos. [Registro Gradle](build/stage5.1.1/gradle-entrega.log) · [HTML de lint](app/build/reports/lint-results-debug.html).
- [APK de depuración](app/build/outputs/apk/debug/app-debug.apk). Firma v2 verificada. SHA-256 `1e0fe9a70b39b1ab59d75655702993c1866caab42bc40c35527af12fca2062de`.
- Instrumentación de API 37 con **25 aprobadas, 0 fallos y 7 supuestos condicionados**. [Salida original](build/stage5.1.1/instrumentacion-entrega.log).
- La suite general excluye por argumento escenarios dedicados que modifican permisos o necesitan un reinicio y fixtures de escala. Los resultados de esas fases se registran por separado.
- Dos permutaciones distintas en Media3, siguiente visible, arrastre y restauración tras cerrar y volver a abrir. [Secuencias y cambios de modo](build/stage5.1.1/cola-y-geometria.log).
- Se verificaron un identificador de arranque nuevo, la misma secuencia aleatoria, el contexto y los 21.543 ms en pausa. [Reinicio controlado](build/stage5.1.1/reinicio.log).
- Siguiente en reproductor completo y mini. [Reproductor completo](build/stage5.1.1/siguiente-completo-511.png) · [Minirreproductor](build/stage5.1.1/siguiente-mini-511.png).

### Cabecera en la misma pantalla de prueba

Se midió el icono principal y el de detalle en el AVD con 540 × 1170 píxeles. Cada celda contiene los límites de accesibilidad del icono, con coordenadas izquierda, arriba, derecha y abajo.

| Ruta | Antes | Después |
|---|---|---|
| Canciones | [(450, 93, 516, 159)](build/stage5.1.1/antes-01-canciones.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-01-canciones.png) |
| Favoritos | [(450, 93, 516, 159)](build/stage5.1.1/antes-02-principal.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-02-principal.png) |
| Listas | [(450, 93, 516, 159)](build/stage5.1.1/antes-03-principal.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-03-principal.png) |
| Álbumes | [(450, 93, 516, 159)](build/stage5.1.1/antes-04-principal.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-04-principal.png) |
| Artistas | [(450, 93, 516, 159)](build/stage5.1.1/antes-05-principal.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-05-principal.png) |
| Géneros | [(450, 93, 516, 159)](build/stage5.1.1/antes-06-principal.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-06-principal.png) |
| Carpetas | [(450, 93, 516, 159)](build/stage5.1.1/antes-07-principal.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-07-principal.png) |
| Detalle de lista | [(453, 81, 519, 147)](build/stage5.1.1/antes-03-detalle.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-03-detalle.png) |
| Detalle de álbum | [(453, 81, 519, 147)](build/stage5.1.1/antes-04-detalle.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-04-detalle.png) |
| Detalle de artista | [(453, 81, 519, 147)](build/stage5.1.1/antes-05-detalle.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-05-detalle.png) |
| Detalle de género | [(453, 81, 519, 147)](build/stage5.1.1/antes-06-detalle.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-06-detalle.png) |
| Detalle de carpeta | [(453, 81, 519, 147)](build/stage5.1.1/antes-07-detalle.png) | [(450, 92, 516, 158)](build/stage5.1.1/despues-07-detalle.png) |

[Mediciones antes](build/stage5.1.1/header-antes.log) · [Mediciones después](build/stage5.1.1/header-despues.log).

### MediaStore, permiso y coexistencia

- La denegación en el primer arranque de 5.1.1 dejó el catálogo SAF visible y el diálogo no volvió a aparecer al reabrir. [Explicación](build/stage5.1.1/permiso-explicacion.png) · [Permiso nativo](build/stage5.1.1/permiso-android.png) · [Catálogo tras rechazar](build/stage5.1.1/permiso-rechazado.png).
- Tras conceder el permiso, se detectó el FLAC preexistente. La pista SAF comparada conservó un solo registro, el UUID y el grant. [Detección](build/stage5.1.1/media-catalogo.png) · [Concesión](build/stage5.1.1/permiso-android-aceptar.png).
- En una instalación limpia se concedió el permiso y se comprobó que el catálogo Room vacío seguía utilizable. [Biblioteca vacía](build/stage5.1.1/media-vacio-con-permiso.png) · [Permiso nativo](build/stage5.1.1/media-vacio-android.png).
- Un FLAC copiado con el proceso detenido se incorporó una sola vez al volver a abrir SONIQ. [Apertura y reconciliación](build/stage5.1.1/media-primera-apertura.log) · [Pista detectada](build/stage5.1.1/media-deteccion.png).
- La prueba instrumentada con acceso real a MediaStore cubrió homónimos físicos, traslado y renombrado con UUID y relaciones preservados, exclusión y ausencia del archivo. Incluyó una exclusión SAF anterior del proveedor Descargas. [Prueba de MediaStore](build/stage5.1.1/mediastore-entrega.log).
- Tras revocar el permiso, la aplicación y el catálogo SAF siguieron disponibles. La fila MediaStore conservó el UUID y su disponibilidad pasó a falsa. [Revocación de permiso](build/stage5.1.1/media-revocacion.log).
- El observador detectó un FLAC nuevo durante la reproducción activa. La sesión mantuvo pista, estado y orden. La reconciliación inicial también detectó otro FLAC incorporado durante la pausa del observador. [Prueba de observación](build/stage5.1.1/observer-instrumentado.log).
- En el primer guion de interfaz falló la selección de una fila para iniciar audio. La prueba instrumentada del observador cubre el audio activo. [Registro de la primera automatización](build/stage5.1.1/mediastore-ui.log).
- La raíz SAF conservó las altas tras cancelar y reescanear. Pasaron exclusión, desvinculación y el permiso compartido que seguía en uso. [Regresión SAF](build/stage5.1.1/saf-regresion.log).
- Se importó y recuperó un M4A de 68.409.241 bytes tras renombrarlo. Conservó UUID, favorito y listas, y se liberó el permiso anterior. [Prueba de recuperación](build/stage5.1.1/recuperacion-grande.log) · [Recuperación en el selector](build/stage5.1.1/07-recuperacion.png).
- La actualización se hizo sobre el APK anterior en un AVD nuevo y con un catálogo sintético preexistente. Se registraron 540 × 1170 píxeles antes y después. `git diff --check` pasó y el repositorio iOS terminó limpio.

## Límites de aceptación

- Solo se dispone localmente de la imagen API 37, Android 17. API 26, 32 y 33 quedan sin ejecución. El teléfono conserva su instalación anterior.
- Cuando un proveedor asigna un nuevo ID y cambia la identidad física durante un traslado, la detección automática no puede demostrar que el archivo sea el anterior con solo su nombre, duración o contenido idéntico. La fila histórica y sus relaciones quedan disponibles para recuperación explícita con el contrato SAF. Las pruebas con volúmenes extraíbles y proveedores de terceros quedan abiertas.
- La auditoría formal de rendimiento permanece en PF-01. La documentación preserva los límites de aceptación física y los informes anteriores.

La etapa 5.2 requiere autorización explícita.
