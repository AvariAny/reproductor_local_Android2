# SONIQ Android2 — Informe de etapa 3

## Reproductor y cola

`AudioPlayerService.kt` conserva una instancia de ExoPlayer y una sesión Media3. Abre la pista actual y usa `PlaybackQueue.kt` para decidir transportes y transiciones. `PlayerViewModel.kt` y `MediaSessionConnection.kt` exponen la misma selección, estado de reproducción, duración, posición, modos y cola al minirreproductor, al reproductor modal y a la hoja de cola. `NowPlayingController.kt` publica a Android título, artista, álbum y arte cuando existe. Usa portadas privadas muestreadas y conserva la posición al actualizar su metadata.

- **Anterior** vuelve a la pista anterior a los 2.900 y 3.000 ms. A los 3.100 ms, o en la primera pista, reinicia la actual. Avanzar manualmente respeta el modo aleatorio. El final natural da prioridad a repetir canción, luego al aleatorio y después al avance secuencial.
- **Cola** muestra contexto, actual, próximas y un historial expandible. Seleccionar desde la cola mantiene su orden. Solo las siguientes admiten reordenamiento. Las acciones de accesibilidad permiten subir o bajar una posición. La acción de eliminación que ofrece Swift en esta hoja es **Limpiar cola**, que conserva la pista actual y el prefijo. En aleatorio todavía pueden salir pistas de ese prefijo, como en Swift.
- **Restauración** usa el mismo UUID de la etapa 2 y añade el contexto a DataStore. Al arrancar en frío se reconstruye la cola de Canciones y se prepara la pista en pausa desde el inicio. Los modos y las ediciones pertenecen a la sesión viva, como en Swift. Room conserva su esquema 3.
- **Interrupciones** usa la gestión nativa de foco de ExoPlayer y el aviso de desconexión de salida. Ante pérdida transitoria de foco, el servicio pausa y espera reanudación manual. Los comandos de transporte del sistema entran por la misma autoridad.
- **Salida** usa el selector nativo desde API 34. Para una versión anterior o cuando el sistema rechaza la apertura, el botón puede abrir los ajustes Bluetooth. Android decide qué rutas reales ofrece. [MediaRouter2](https://developer.android.com/reference/android/media/MediaRouter2#showSystemOutputSwitcher()).
- **Favoritos** conserva el botón visible en SONIQ, deshabilitado hasta conectar la persistencia de la etapa 4. El catálogo y el tema SONIQ de la etapa 2 siguen como recorrido principal.

## Verificación inicial

Android2 inició limpio en `e36b0e176e39c408cf22323e3f6fda8349fdea06`. iOS estaba limpio en `35552f75e306ffefc939609d7c697998f6716a61`. El directorio del Android original no estaba en el workspace. Se revisaron ambos informes anteriores y la documentación de arquitectura, diseño, hoja de ruta y matriz.

Pasaron `assembleDebug`, `testDebugUnitTest`, `lintDebug` y `assembleDebugAndroidTest` sobre el estado inicial con JDK 21. El emulador ejecutó siete pruebas de catálogo y reprodujo y pausó el FLAC del APK de etapa 2. [Gradle base](build/stage3/baseline-gradle.log) · [Instrumentación base](build/stage3/baseline-instrumentation.log) · [Audio base](build/stage3/baseline-playback.log).

## Correspondencias Swift–Kotlin

Las rutas Swift parten de `ReproductorLocal/`. Las rutas Kotlin parten del paquete `mx.musicalesdoris.soniq`. Las equivalencias estructurales contabilizan el archivo y su responsabilidad principal. La activación visual de Neón y Aurora pertenece a su etapa.

| Swift | Kotlin | Estado en etapa 3 |
|---|---|---|
| `Player/AudioPlayerService.swift` | `player/AudioPlayerService.kt` | Modificado · parcial, aloja el motor y las reglas de transporte y cola |
| `Player/NowPlayingController.swift` | `player/NowPlayingController.kt` | Modificado · parcial, configura MediaSession, metadatos y transporte externo |
| `Player/PlayerViewModel.swift` | `player/PlayerViewModel.kt` | Modificado · parcial, publica y delega en el servicio |
| `Player/PlayerView.swift` | `player/PlayerView.kt` | Creado · entrada estándar; validación de las variantes en etapa 5 |
| `Player/ThemedPlayerView.swift` | `player/ThemedPlayerView.kt` | Creado · selector y presentación modal |
| `Player/PlaybackProgressSlider.swift` | `player/PlaybackProgressSlider.kt` | Creado · slider continuo y accesible |
| `Player/Soniq/SoniqPlayerView.swift` | `player/soniq/SoniqPlayerView.kt` | Creado · composición del reproductor |
| `Player/Soniq/SoniqPlayerArtwork.swift` | `player/soniq/SoniqPlayerArtwork.kt` | Creado · portada cuadrada y distintivo |
| `Player/Soniq/SoniqPlayerHeader.swift` | `player/soniq/SoniqPlayerHeader.kt` | Creado · contexto, cierre y estilo cromado |
| `Player/Soniq/SoniqTransportControls.swift` | `player/soniq/SoniqTransportControls.kt` | Creado · transporte y modos |
| `Player/Soniq/SoniqQueueCard.swift` | `player/soniq/SoniqQueueCard.kt` | Creado · entrada y contador |
| `Player/Soniq/SoniqQueueView.swift` | `player/soniq/SoniqQueueView.kt` | Creado · cola reactiva con actuales, futuras e historial |
| `Library/Components/MiniPlayer/SoniqMiniPlayer.swift` | `library/components/miniplayer/SoniqMiniPlayer.kt` | Modificado · pantalla digital SONIQ |
| `Library/Components/MiniPlayer/MiniPlayer.swift` | `library/components/miniplayer/MiniPlayer.kt` | Creado · selector del minirreproductor |
| `Library/Components/MiniPlayer/MiniPlayerContent.swift` | `library/components/miniplayer/MiniPlayerContent.kt` | Creado · contenido compartido entre contenedores estándar |
| `Library/Components/MiniPlayer/NeonMiniPlayer.swift` | `library/components/miniplayer/NeonMiniPlayer.kt` | Creado · contenedor del minirreproductor, activación visual en etapa 5 |
| `Library/Components/MiniPlayer/AuroraMiniPlayer.swift` | `library/components/miniplayer/AuroraMiniPlayer.kt` | Creado · contenedor del minirreproductor, activación visual en etapa 5 |
| `Library/LibraryView.swift` | `library/LibraryView.kt` | Modificado · abre la hoja y mantiene el minirreproductor |
| `Library/Components/Song/SoniqSongRow.swift` | `library/components/song/SoniqSongRow.kt` | Modificado · fila de cola compacta |
| `Library/Components/Album/EmbeddedArtworkView.swift` | `library/components/album/EmbeddedArtworkView.kt` | Modificado · escala de portada completa y miniatura |
| `Themes/PlayerTheme.swift` | `themes/PlayerTheme.kt` | Modificado · degradado inferior de SONIQ |

Hay 36 de 127 equivalentes Swift incorporados acumulados, 13 nuevos en esta etapa. Treinta y cinco conservan la ruta y el nombre previstos. `MainActivity.kt` es la excepción aprobada. Los 48 Kotlin de producción incluyen 12 auxiliares Android. Los siete Kotlin de pruebas elevan el total a 55. [Matriz completa](IOS_ANDROID_PARITY.md).

Los auxiliares nuevos son `player/PlaybackQueue.kt`, con las reglas puras que Swift coloca en su ViewModel, y `platform/media/AudioOutputAction.kt`, que sustituye la integración de salida de iOS. Los auxiliares modificados son `platform/media/MediaSessionConnection.kt` y `platform/storage/SoniqPreferences.kt`. `strings.xml` incorpora etiquetas y accesibilidad. Las pruebas nuevas están en `PlaybackQueueTest.kt` y `PlaybackSessionTest.kt`.

## Árbol actualizado

El árbol muestra los paquetes que cambian en esta etapa y su relación con biblioteca, plataforma y temas. El [informe anterior](STAGE_2_REPORT.md#árbol-de-android2) contiene el árbol del catálogo.

```text
reproductor_local_Android2/
├── AGENTS.md
├── app/
│   └── src/
│       ├── androidTest/
│       │   └── java/
│       │       └── mx/
│       │           └── musicalesdoris/
│       │               └── soniq/
│       │                   ├── library/
│       │                   │   ├── CatalogMetadataTest.kt
│       │                   │   ├── CatalogMigrationTest.kt
│       │                   │   ├── CatalogPersistenceTest.kt
│       │                   │   └── SafRecoveryTest.kt
│       │                   └── player/
│       │                       └── PlaybackSessionTest.kt
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/
│       │   │   └── mx/
│       │   │       └── musicalesdoris/
│       │   │           └── soniq/
│       │   │               ├── ContentView.kt
│       │   │               ├── library/
│       │   │               │   ├── components/
│       │   │               │   │   ├── album/
│       │   │               │   │   │   └── EmbeddedArtworkView.kt
│       │   │               │   │   ├── header/
│       │   │               │   │   │   └── SoniqAppHeader.kt
│       │   │               │   │   ├── miniplayer/
│       │   │               │   │   │   ├── AuroraMiniPlayer.kt
│       │   │               │   │   │   ├── MiniPlayer.kt
│       │   │               │   │   │   ├── MiniPlayerContent.kt
│       │   │               │   │   │   ├── NeonMiniPlayer.kt
│       │   │               │   │   │   └── SoniqMiniPlayer.kt
│       │   │               │   │   └── song/
│       │   │               │   │       ├── SoniqSongArtwork.kt
│       │   │               │   │       └── SoniqSongRow.kt
│       │   │               │   ├── FLACMetadataReader.kt
│       │   │               │   ├── LibraryModels.kt
│       │   │               │   ├── LibraryView.kt
│       │   │               │   ├── LibraryViewModel.kt
│       │   │               │   ├── sections/
│       │   │               │   │   ├── LibraryEmptySectionView.kt
│       │   │               │   │   └── songs/
│       │   │               │   │       ├── SoniqCollectionHeading.kt
│       │   │               │   │       ├── SoniqLibraryStatsCard.kt
│       │   │               │   │       ├── SoniqSongSearchField.kt
│       │   │               │   │       └── SoniqSongsView.kt
│       │   │               │   ├── Song.kt
│       │   │               │   ├── SongLibrary.kt
│       │   │               │   └── SongNameParser.kt
│       │   │               ├── MainActivity.kt
│       │   │               ├── platform/
│       │   │               │   ├── AppContainer.kt
│       │   │               │   ├── documents/
│       │   │               │   │   └── AudioDocumentAccess.kt
│       │   │               │   ├── media/
│       │   │               │   │   ├── AudioMetadataAccess.kt
│       │   │               │   │   ├── AudioOutputAction.kt
│       │   │               │   │   └── MediaSessionConnection.kt
│       │   │               │   └── storage/
│       │   │               │       ├── ArtworkFiles.kt
│       │   │               │       ├── CatalogDao.kt
│       │   │               │       ├── CatalogEntities.kt
│       │   │               │       ├── SoniqDatabase.kt
│       │   │               │       └── SoniqPreferences.kt
│       │   │               ├── player/
│       │   │               │   ├── AudioPlayerService.kt
│       │   │               │   ├── NowPlayingController.kt
│       │   │               │   ├── PlaybackProgressSlider.kt
│       │   │               │   ├── PlaybackQueue.kt
│       │   │               │   ├── PlayerView.kt
│       │   │               │   ├── PlayerViewModel.kt
│       │   │               │   ├── soniq/
│       │   │               │   │   ├── SoniqPlayerArtwork.kt
│       │   │               │   │   ├── SoniqPlayerHeader.kt
│       │   │               │   │   ├── SoniqPlayerView.kt
│       │   │               │   │   ├── SoniqQueueCard.kt
│       │   │               │   │   ├── SoniqQueueView.kt
│       │   │               │   │   └── SoniqTransportControls.kt
│       │   │               │   └── ThemedPlayerView.kt
│       │   │               └── themes/
│       │   │                   ├── PlayerTheme.kt
│       │   │                   └── ThemeStore.kt
│       │   └── res/
│       │       ├── mipmap-xxxhdpi/
│       │       │   └── ic_launcher.png
│       │       └── values/
│       │           └── strings.xml
│       └── test/
│           └── java/
│               └── mx/
│                   └── musicalesdoris/
│                       └── soniq/
│                           ├── library/
│                           │   └── SongNameParserTest.kt
│                           └── player/
│                               └── PlaybackQueueTest.kt
├── DESIGN_SYSTEM.md
└── STAGE_3_REPORT.md
```

## Pruebas de etapa 3

| Prueba | Resultado |
|---|---|
| JVM y empaquetado | Cuatro pruebas de cola y tres existentes del catálogo. Gradle generó los APK de la app y de las pruebas. [Gradle](build/stage3/gradle-final.log). |
| Instrumentación | Siete pruebas de catálogo y tres de reproducción. Verificaron MP3, FLAC y M4A reales, posición, pausa, reanudación, anterior en 2.900/3.000/3.100 ms, avance, fin natural, repetición antes del aleatorio, edición y selección en cola, limpieza con prefijo y pérdida transitoria de foco. `ActivityScenario` comprobó que la reproducción siguió avanzando con `MainActivity` destruida y conservó la selección al abrir una instancia nueva. [Instrumentación](build/stage3/instrumentation-final.log). |
| Importación M4A | Un AAC de 28 s, sintetizado con un tono, se importó desde Downloads por SAF y se reprodujo. Android publicó sus etiquetas y duración en la sesión. [Importación](build/stage3/import-m4a.log). |
| Interfaz y controles externos | El minirreproductor abrió el reproductor en la misma selección. El arrastre movió una próxima y dejó intacta la pista actual. Los controles del sistema pausaron, reanudaron y cambiaron de pista con la pantalla apagada. Android también confirmó el bloqueo activo al pausar y reanudar el FLAC. Rotar a 1170 × 540 y volver de segundo plano mantuvo la sesión. También se actualizó el catálogo mientras seguía el FLAC. [Capturas y sesión](build/stage3/capture.log) · [Arrastre](build/stage3/drag-queue.log) · [Ciclo de vida](build/stage3/lifecycle.log) · [Bloqueo](build/stage3/keyguard.log). |
| Slider y sincronización | Un toque en el centro del slider llevó el FLAC de 1:35 a la posición 47.500 ms mientras seguía en pausa. Al cerrar la hoja, el minirreproductor mostró la misma posición. [Prueba del slider](build/stage3/slider.log) · [Captura de la posición](build/stage3/08-minirreproductor-tras-busqueda-temporal.png). |
| Reinicio y SAF | Tras cambiar el identificador del kernel, Room conservó exactamente los 13 registros. El FLAC seleccionado arrancó en pausa y se reprodujo desde el minirreproductor. La instrumentación confirmó el permiso persistente de la URI recuperada en etapa 2. [Reinicio](build/stage3/reboot.log) · [Permiso SAF](build/stage3/saf-postboot.log). |
| Lint | 0 errores y 13 avisos existentes. Diez de versiones disponibles, uno de icono, uno de reglas de copia/transferencia y uno de servicio exportado. La MediaSession confirma que los clientes de Android son de confianza y reserva la edición de cola al UID de SONIQ. [Informe de lint](app/build/reports/lint-results-debug.html). |

## Comparación visual

Se verificaron las 15 capturas de diseño en `design-reference/ios/soniq/` y se consultaron las cinco de esta etapa. Son referencias externas al APK. La prueba usa tonos de desarrollo y sus portadas sintéticas. Las pistas comerciales de las capturas iOS solo están representadas por las imágenes proporcionadas.

| Referencia iOS | Resultado Android | Diferencia, causa y corrección |
|---|---|---|
| [01 · Reproductor](design-reference/ios/soniq/01-player.webp) | [Pausa](build/stage3/02-reproductor-pausa.png) · [Reproduciendo](build/stage3/03-reproductor-reproduciendo.png) | Conserva hoja, degradado, controles 57/78 dp, formato y acceso a cola. El espacio vertical limita la portada a 323 dp en este emulador para que la tarjeta quede visible. La referencia usa una portada musical y la prueba muestra el arte orbital de reserva. El tamaño se adapta en `SoniqPlayerView.kt`; el arte depende de los datos y `SoniqPlayerArtwork.kt`. Los símbolos son trazos propios y la tipografía redondeada de iOS se representa con la fuente del sistema de Android. |
| [02 · Minirreproductor](design-reference/ios/soniq/02-mini-player.webp) · [04 · Canciones](design-reference/ios/soniq/04-songs.webp) | [Biblioteca y minirreproductor](build/stage3/01-biblioteca-minirreproductor.png) | Reproduce la carcasa metálica, el panel de 77 dp, la letra monoespaciada, los botones, el formato real y las estrellas inferiores. `SoniqMiniPlayer.kt` reserva al siguiente un objetivo táctil de al menos 48 dp. La cabecera, el importador y el buscador siguen siendo los de la etapa 2. Las pestañas y controles adicionales de biblioteca corresponden a las etapas de colecciones y diseño. |
| [03 · Salida](design-reference/ios/soniq/03-audio-output.webp) | [Selector real en Android API 37](build/stage3/05-selector-salida.png) | Android muestra el diálogo de System UI y la salida local disponible. `AudioOutputAction.kt` delega el listado, el volumen y la apariencia al sistema. La apariencia de AirPlay y los niveles de batería de la captura iOS son propios del sistema de referencia. |
| [11 · Cola](design-reference/ios/soniq/11-queue.webp) | [Cola Android](build/stage3/04-cola.png) | Conserva portada de la actual, progreso, botones de modo, filas con tipo y asa, y pie fijo. El contador refleja el catálogo reproducible de prueba. `SoniqQueueView.kt` usa lista perezosa y el menú emergente nativo de Compose; los separadores, símbolos y textos se ajustan al renderizado Android. |

Las barras de estado y navegación usan insets y superficies nativas. El primer recorrido mostró una tarjeta de cola recortada porque la altura de línea por defecto aumentaba los indicadores monoespaciados. Se ajustó esa altura y se acotó el cuadrado de portada según el alto disponible. Las capturas finales incluyen la tarjeta y el pie de cola visibles.

[Rotación](build/stage3/06-rotacion.png) · [Cola tras arrastrar](build/stage3/07-cola-reordenada.png).

## Limitaciones y Git

- API 26 sigue pendiente. El emulador local tiene una imagen API 37.
- Quedan pendientes un proveedor SAF que omita el tamaño y la recuperación por contenido de archivos mayores de 64 MiB. A esos archivos se les puede recuperar acceso con una clave SAF coincidente, conforme al catálogo previo.
- El teléfono conectado ya tenía una app con el mismo identificador. Se verificó la presencia del paquete y la API sin instalar ni sustituir ese APK. La conexión de auriculares y la conmutación Bluetooth real quedan pendientes.
- En el arranque frío, el comando multimedia global de prueba llegó antes de que Android eligiera la sesión para botones multimedia. Se comprobó la restauración en pausa y se inició desde el minirreproductor. El transporte externo se verificó con la sesión ya activa.
- La cobertura visual se limita al recorrido SONIQ. Favoritos, contenidos de colecciones y activación completa de los temas restantes conservan sus etapas.
- Todos los cambios de la etapa quedaron en Android2. Git registró 16 archivos modificados y 18 nuevos. El repositorio iOS conservó el mismo HEAD y un árbol de trabajo limpio. Las 15 referencias WebP y el ZIP quedaron sin cambios y se verificó que el APK excluye sus archivos. El HEAD de Android2 siguió en el commit inicial de la etapa.

[APK de depuración](app/build/outputs/apk/debug/app-debug.apk) con SHA-256 `EFE7A8460C2075D6C94A278691B2D16986F6D8D083447D428A35DACF51AAA2B6`.
