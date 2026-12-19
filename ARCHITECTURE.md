# Arquitectura de SONIQ para Android

**Estado · arquitectura aprobada, etapa 5.3 incorporada.** La arquitectura espejo de Reproductor_Local_iOS es el criterio principal para mantener ambos proyectos. La referencia es el commit `35552f75e306ffefc939609d7c697998f6716a61`. Kotlin, Jetpack Compose, MVVM ligero, Media3, Room, DataStore y SAF son las tecnologías aprobadas.

## Regla del espejo

Cada archivo Swift aplicable tiene un archivo Kotlin independiente. Se conserva el nombre base con sus mayúsculas y sufijos. Los segmentos de carpeta pasan a minúsculas como paquetes Kotlin. `Library/Components/Song/SoniqSongRow.swift` corresponde a `library/components/song/SoniqSongRow.kt`. Se conservan los nombres de clases, composables, funciones y propiedades cuando conservan el mismo contrato y son viables en Kotlin. El [inventario de equivalencias](IOS_ANDROID_PARITY.md#matriz-swiftkotlin) registra excepciones, incluidos los casos donde Android cambia el reparto de responsabilidades.

`ContentView.kt` se mantiene en la raíz y compone biblioteca, destinos y tema. `MainActivity.kt` es la entrada nativa equivalente a `MyApp.swift`. `library/`, `player/` y `themes/` siguen la organización de iOS. `library/components/`, `library/sections/` y `player/soniq/` mantienen sus subdivisiones. Los auxiliares de Android viven bajo `platform/`, con `LibraryViewModel.kt` junto a la biblioteca para que la frontera de presentación se localice fácilmente.

El objetivo permanente es conservar el 100 % de los componentes aplicables de iOS con sus nombres, jerarquías, responsabilidades, dependencias y puntos de extensión. Android puede usar APIs nativas equivalentes. Las variantes Standard, Neón, Aurora y Segmentada pendientes permanecen en la [matriz](FINAL_ARCHITECTURE_MATRIX.md). Las demostraciones Neón y Aurora conservan su alcance actual.

En B.1, `AlbumCard`, `ArtistRow`, `LibrarySectionNavigation`, `SongRow`, `FavoritesView` y `SongsView` resuelven la variante de cada componente desde `PlayerTheme`, con SONIQ como representación operativa disponible. `AlbumCoverImage` posee el recorte y la presentación del bitmap. `EmbeddedArtworkView` conserva la carga de imágenes musicales. La cola consume el mismo punto de entrada de fila y mantiene sus propios eventos de arrastre.

`LibraryView` conserva el `PagerState` de las siete raíces. La cabecera y el minirreproductor se componen fuera del pager. El título y la pestaña seleccionada se proyectan del desplazamiento real del pager con histéresis alrededor del punto medio. Las operaciones que requieren la sección confirmada consultan la página asentada. Cada raíz guarda su estado por clave. La pila de detalles y el perfil conservan sus rutas. MainActivity usa adjustResize para recibir los insets del teclado y el pager deshabilita el gesto horizontal mientras el teclado está visible. `LocalProfileStore` mantiene una foto decodificada por referencia de archivo y publica estados de carga e invalidez. El perfil se observa desde la raíz de biblioteca. `PlayerVerticalDrag` controla únicamente la presentación del reproductor. La expansión interactiva de SONIQ se presenta en la ventana de la biblioteca con el minirreproductor anclado. La misma superficie recibe la minimización desde los límites visibles de la portada. La cola conserva su diálogo. [Informe B.1](STAGE_6_1_B_1_REPORT.md) · [Informe B.2](STAGE_6_1_B_2_REPORT.md).

## Presentación adaptable, rendimiento y privacidad

LibraryView conserva el pager y observa el UUID activo y los errores. MiniPlayer observa el reloj de reproducción. CatalogSnapshot guarda las claves normalizadas de la búsqueda por título y las claves de agrupación de la misma instantánea Room. SoniqPageSheet redistribuye título y comandos cuando el ancho de ventana y el escalado necesitan más espacio. [Fidelidad y accesibilidad](STAGE_6_1_C_REPORT.md) · [Rendimiento](STAGE_6_2_OPTIMIZATION_REPORT.md).

NowPlayingController conserva el transporte de Android y envía datos de cola al cliente interno. El controlador de notificaciones de Media3 comparte el UID de la aplicación y se excluye de los extras internos para respetar cómo Media3 refleja sus datos en la sesión nativa. Los dos XML de backup cubren datos privados, preferencias y bases de datos según versión Android. [Seguridad](STAGE_6_3_SECURITY_REPORT.md).

## Responsabilidades y dependencias

```mermaid
flowchart TD
  A["MainActivity.kt"] --> C["ContentView.kt"]
  C --> L["library/LibraryView.kt y secciones"]
  C --> T["themes/ThemeStore.kt"]
  C --> P["player/PlayerView.kt y variantes"]
  L --> V["library/LibraryViewModel.kt"]
  V --> S["library/SongLibrary.kt"]
  S --> R["platform/storage · Room y archivos"]
  S --> D["platform/documents · SAF"]
  S --> M["platform/media · etiquetas"]
  T --> F["platform/storage/SoniqPreferences.kt"]
  P --> X["player/PlayerViewModel.kt"]
  L --> X
  X --> Y["platform/media/MediaSessionConnection.kt"]
  Y --> B["player/AudioPlayerService.kt"]
  N["player/NowPlayingController.kt · única MediaSession"] <--> B
  E["Controles del sistema"] --> N
  B --> S
```

La UI recibe estado inmutable y emite acciones. Los ViewModels de AndroidX exponen StateFlow y Compose lo recoge con el ciclo de vida. `ContentView.kt` compone la pantalla raíz. `LibraryView.kt` y `ThemedPlayerView.kt` presentan reproductor y cola con diálogos de Compose y estado de apertura guardable. La biblioteca guarda la sección y una pila de IDs de detalles. Las siete secciones comparten el minirreproductor fuera del contenido desplazable. El reproductor completo observa el mismo catálogo y la misma sesión. `platform/AppContainer.kt` monta manualmente dependencias compartidas en el proceso de app. [Guía de arquitectura de Android](https://developer.android.com/topic/architecture/recommendations).

### Biblioteca y persistencia

`SongLibrary.kt` conserva catálogo, importación, favoritos, listas y resúmenes como frontera pública. Mantiene las operaciones de catálogo y delega ingesta y recuperación a `SongDocumentImporter.kt`. `FolderImportCoordinator.kt` coordina la raíz y reutiliza la misma ingesta. Ambos auxiliares corresponden a métodos de `SongLibrary.swift`. `Song.kt` y `LibraryModels.kt` siguen identificando los modelos. Las entidades Room representan el almacenamiento, con IDs de canción propios, identidad de documento por proveedor, duración y etiquetas opcionales, membresías únicas y orden persistente. `SongNameParser.kt` y `FLACMetadataReader.kt` conservan sus responsabilidades. El lector de plataforma expone etiquetas comunes y duración. El lector FLAC acotado conserva comentarios múltiples y prioriza la portada frontal. Room migra de 1 a 6 mediante cinco migraciones aditivas. La versión 4 añade `favoritedAt` a `songs` y crea `playlists` y `playlist_songs`. La versión 5 registra el grant de lectura por canción, la raíz activa y el índice de documentos SAF con exclusiones. La versión 6 añade el índice de accesos MediaStore vinculados a las mismas canciones. Las migraciones conservan UUID, URI, disponibilidad, portadas, huella, etiquetas, favoritos y membresías. La clave de membresía impide duplicados y el índice por posición fija el orden de incorporación. Borrar una lista elimina sus relaciones. Borrar una pista de la biblioteca elimina sus membresías y conserva el documento externo. La búsqueda y la verificación SAF consumen el catálogo reactivo. [Informe de etapa 2](STAGE_2_REPORT.md). [Formatos de ExoPlayer](https://developer.android.com/media/media3/exoplayer/supported-formats).

SAF mantiene permisos de lectura según la capacidad del proveedor. Si un documento deja de abrirse, el catálogo conserva su registro y relaciones. La aplicación abre el archivo original por su URI. Solo el arte derivado usa almacenamiento privado. [Acceso a documentos de Android](https://developer.android.com/training/data-storage/shared/documents-files).

`ThemeStore.kt` resuelve SONIQ como tema predeterminado y operativo. `LibraryComponent.kt` conserva IDs de componentes. Las fichas de Neón y Aurora en `ThemePickerView.kt` abren una vista previa en la misma hoja. `ThemeArtworkView.kt` carga el arte del tema y `LibraryComponent.playerScreen` identifica la variante ilustrada. Standard queda diferido. `LocalProfileStore.kt` conserva el nombre y la referencia al JPEG de perfil mediante las mismas preferencias DataStore. La posición de reanudación en milisegundos se guarda en DataStore junto al UUID de la pista y el contexto. El checkpoint guarda la secuencia efectiva, una copia del orden secuencial, el historial de la última permutación por colección y los modos de aleatorio y repetición. Las portadas se almacenan fuera de Room. Las listas copian el resultado del selector nativo a una imagen privada acotada y conservan su nombre de archivo en Room. La referencia a la imagen se confirma antes de retirar la antigua. [Selector de fotos de Android](https://developer.android.com/training/data-storage/shared/photo-picker).

### Demostraciones de temas

`ThemePickerView.kt` guarda el ID de la vista previa en estado de navegación de Compose. La preferencia de tema se escribe mediante `ThemeStore.kt` al seleccionar SONIQ. `ThemePreviewView.kt` recibe el descriptor visual `PlayerTheme`. Adapta la portada, composición y transporte de `PlayerView.swift` con una muestra estática que usa recursos locales. Atrás vuelve al selector y recupera su desplazamiento. La vista se presenta en la misma hoja de Compose y comparte los iconos existentes. El transporte ilustrado carece de acciones y de dependencias de Media3, perfil o catálogo. [Informe de etapa 5.3](STAGE_5_3_REPORT.md).

### Perfil y configuración

`LocalProfileView.kt` coordina editor, Temas y Acerca de SONIQ. `SoniqProfileView.kt` recibe el mismo `CatalogSnapshot` que las secciones y usa sus agrupaciones, duración y tamaño. `LibraryView.kt` conserva la navegación y monta una sola instancia del minirreproductor para ambas rutas. El menú SONIQ enlaza perfil, ecualizador informativo y los flujos aprobados de importación. El player y su cola se administran desde la misma sesión.

`ProfilePhotoAccess.kt` lee la URI entregada por Photo Picker o por el selector de documentos del sistema. Decodifica la región central con muestreo, corrige la orientación EXIF y produce 512 × 512 px fuera del hilo principal. El store escribe y confirma un archivo privado nuevo antes de publicar nombre y referencia en la misma edición de DataStore. Después retira el JPEG sustituido o eliminado. [Informe 5.2](STAGE_5_2_REPORT.md) · [Photo Picker](https://developer.android.com/training/data-storage/shared/photo-picker).

### Identidad, permisos y reescaneo SAF

- Un UUID identifica la canción en Room y en Media3. La clave de proveedor y document ID identifica un documento SAF. La misma URI por dos vías se reconoce por la clave o por dispositivo e inodo de un archivo regular accesible. Nombre y tamaño orientan consultas y estadísticas.
- Si cambia el document ID, la recuperación parte de una selección explícita del usuario y coteja SHA-256 completo. Se lee hasta EOF en bloques de 64 KiB, fuera del hilo principal y con cancelación entre bloques. El total observado reemplaza el tamaño declarado. Si una pista histórica carece de huella y su documento original sigue accesible, se puede calcular durante la recuperación. Si no puede verificarse, se conserva la fila original y su estado.
- La URI reproducible puede depender del permiso individual o de un grant de árbol compartido. La app adquiere el permiso antes de confirmar la relación de Room. Después del commit libera solo permisos sin referencia desde canciones o raíz activa. Desvincular conserva catálogo, exclusiones, archivos originales y los grants que siguen prestando acceso. Los bookmarks iOS se corresponden con grants SAF de solo lectura.
- El selector de Android puede restringir determinadas raíces. `AudioTreeAccess.kt` recorre IDs y deriva la procedencia del padre visitado. Se vuelve a recorrer el árbol en un reescaneo. Se omite la lectura de contenido de entradas confirmadas cuando coinciden ID, nombre, fecha y tamaño observables. Cuando falta fecha se vuelve a leer. Una enumeración incompleta o un error de E/S conserva las canciones. El usuario puede reintentar tras una cancelación y las entradas confirmadas se reutilizan.
- Géneros y Carpetas comparten una lista ordenada por ruta entre cabecera, botones y filas. Media3 sigue resolviendo disponibilidad, cola y transporte. [Evidencia de etapa 5.1](STAGE_5_1_REPORT.md).

### Descubrimiento de música del dispositivo

`MediaStoreAudioAccess.kt` consulta el índice de audio y los volúmenes accesibles en Android. `DeviceMusicDiscovery.kt` delimita el observador y la reconciliación a la UI en primer plano, con agrupación de eventos y comprobación de generación cuando está disponible. `MediaCatalogReconciler.kt` asocia las URIs a canciones Room y usa el lector y el contrato de huellas de `SongDocumentImporter.kt`. El índice conserva la versión del proveedor, la revisión del documento y las exclusiones. Los archivos identificados se abren mediante URIs de contenido. Las ubicaciones denegadas o desmontadas afectan disponibilidad y conservan filas, favoritos y membresías. La relación entre alcance SAF y acceso MediaStore se registra aunque cambie la URI de reproducción. La solicitud de permiso es nativa con una explicación SONIQ de primera apertura. [API MediaStore](https://developer.android.com/reference/android/provider/MediaStore) · [Informe 5.1.1](STAGE_5_1_1_REPORT.md).

### Reproducción y cola

`AudioPlayerService.kt` extiende MediaSessionService y controla el ciclo de vida de un ExoPlayer y una MediaSession. El servicio es la única autoridad sobre la selección activa, el transporte, el contexto y la cola. La instancia privada de `PlaybackQueue.kt` resuelve reglas deterministas que Swift sitúa en su ViewModel. ExoPlayer abre la pista actual. El servicio recibe UUID ordenados, contexto y modo al iniciar una colección. La cola captura las pistas disponibles de ese momento y se conserva al editar favoritos o membresías. Aleatorio desde la colección publica una sola permutación y comienza en su primera pista. El selector durante la reproducción reordena el sufijo futuro. Al apagarlo se mantiene el prefijo y el sufijo recupera el orden secuencial con las operaciones de arrastre aplicadas. La repetición de una pista tiene prioridad en el final natural. Siguiente sigue la pista visible y se deshabilita al agotarse la cola. Si se elimina una canción del catálogo, se retira de la cola. Cuando se elimina la pista seleccionada, el servicio selecciona una disponible y la deja en pausa. El servicio resuelve anterior, siguiente y fin natural y expone el transporte a Android mediante `ForwardingSimpleBasePlayer`. `NowPlayingController.kt` publica metadatos y concede los comandos de edición de cola al cliente de la app. `MediaSessionConnection.kt` observa MediaController, incluidos IDs de cola y contexto en los extras de sesión. `PlayerViewModel.kt` reenvía las acciones de ambos reproductores y la cola. En Android2, un arranque en frío restaura pista, contexto y posición en pausa. El servicio guarda la posición al seleccionar, hacer un salto temporal, pausar, terminar la pista y retirar la tarea. También la guarda cada cinco segundos mientras suena. La operación final usa el alcance de la app y se encola antes de limpiar el medio. El servicio pausa y retira la sesión y su notificación mientras espera la escritura. ExoPlayer valida la posición contra la duración del medio preparado. [Informe de etapa 3.2](STAGE_3_2_REPORT.md) · [Sesión de Media3 en segundo plano](https://developer.android.com/media/media3/session/background-playback) · [Comandos de MediaSession](https://developer.android.com/media/media3/session/control-playback).

En 7.1, `platform/media/AudioOutputMonitor.kt` observa la ruta del `AudioTrack` que crea el sink de ExoPlayer. `AudioPlayerService.kt` lo enlaza a su ciclo de vida y la cabecera SONIQ consume el estado del mismo monitor. La capa de plataforma conserva el selector nativo y puede mostrar una etiqueta genérica cuando Android no informa una ruta activa. `ArtworkFiles.kt` reutiliza la caché de bitmaps para preparar la portada de la sesión fuera del hilo principal. `NowPlayingController.kt` publica esa representación con un límite de 192 KiB y mantiene los demás metadatos del medio. La sesión de compatibilidad reutiliza el bitmap preparado y evita otra decodificación asíncrona al cambiar de pista. [AudioRouting](https://developer.android.com/reference/android/media/AudioRouting) · [DefaultAudioSink de Media3 1.7.1](https://github.com/androidx/media/blob/1.7.1/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/audio/DefaultAudioSink.java).

`platform/ui/SoniqTitleMarquee.kt` concentra el desplazamiento de títulos SONIQ y respeta el ciclo de vida de la pantalla y la preferencia de animaciones de Android. Los componentes espejo conservan la composición y estilos de sus propios títulos. El catálogo mantiene una sola proyección de géneros en `LibraryModels.kt`. Los valores ausentes se presentan como «Desconocido» al proyectar, sin escrituras en Room. [basicMarquee de Compose](https://developer.android.com/reference/kotlin/androidx/compose/foundation/basicMarquee.modifier).
### Contratos de nombres

| Swift | Kotlin propuesto | Alcance |
|---|---|---|
| `SongLibrary.songs`, `playlists`, `totalBytes`, `unavailableSongIDs` | Mismos nombres | Flujos o valores observables, con estado de acceso derivado |
| `SongLibrary.importSongs`, `playbackSource`, `artworkURL`, `toggleFavorite`, `addSong`, `removeSong` | `importSongs`, `playbackSource`, `artworkUri`, `toggleFavorite`, `addSong`, `removeSong` | SAF opera con URI. Receptores y argumentos se ajustan a Kotlin sin perder las operaciones |
| `ThemeStore.selectedID`, `selectedTheme`, `select`, `variant(for:)` | `selectedID`, `selectedTheme`, `select`, `variant(component)` | Mismo contrato, sin necesidad de migrar claves privadas de iOS |
| `PlayerViewModel.selectedSongID`, `playbackContextTitle`, `togglePlayback`, `seek`, `nextSong`, `previousSong`, `playCollection` | Mismos nombres para el estado y acciones equivalentes | UI y controles externos observan/procesan comandos de la misma sesión. Convertir el tiempo a milisegundos en el límite con Media3 |
| `PlayerViewModel.moveUpcoming`, `clearUpcomingQueue` | Mismos verbos en el servicio y en las acciones públicas del ViewModel | El ViewModel envía comandos, el servicio realiza la mutación |
| `LocalProfileStore.name`, `avatar`, `saveName`, `saveAvatar` | Mismos nombres | DataStore y archivo JPEG privado, con imagen apta para Compose |

## Auxiliares y archivos nativos

Los auxiliares Kotlin de producción quedan en la [tabla de archivos exclusivos](IOS_ANDROID_PARITY.md#archivos-adicionales-de-android). El manifiesto sustituye Info.plist para declarar Activity y servicio multimedia. Gradle y su wrapper sustituyen la configuración y workspace de Xcode. `res/` contiene cadenas, arte y el icono adaptativo previstos. La copia o adaptación de arte está sujeta a la confirmación de los recursos redistribuibles. `src/test/` y `src/androidTest/` muestran los archivos de prueba previstos por la hoja de ruta.

## Árbol objetivo de Android

Árbol planificado con namespace y application ID `mx.musicalesdoris.soniq` y Android mínimo API 26. Consulta el [informe de etapa 4](STAGE_4_REPORT.md#árbol-actualizado) para ver el árbol implementado. El árbol conserva el inventario de rutas de la etapa 0 como referencia histórica. El alcance vigente de [FINAL_ROADMAP.md](FINAL_ROADMAP.md) limita Neón y Aurora a demostraciones y difiere Standard. Los auxiliares de carpeta incorporados en 5.1 constan en la [matriz de paridad](IOS_ANDROID_PARITY.md#correspondencias-y-auxiliares-incorporados-en-51). La selección de salida de audio depende de la versión y del dispositivo.

```text
reproductor_local_Android2/
├── .gitattributes
├── .gitignore
├── AGENTS.md
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── androidTest/
│       │   └── java/
│       │       └── mx/
│       │           └── musicalesdoris/
│       │               └── soniq/
│       │                   ├── library/
│       │                   │   └── CatalogPersistenceTest.kt
│       │                   ├── player/
│       │                   │   └── MediaSessionPlaybackTest.kt
│       │                   └── SoniqNavigationTest.kt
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
│       │   │               │   │   │   ├── AlbumCard.kt
│       │   │               │   │   │   ├── AlbumCoverImage.kt
│       │   │               │   │   │   ├── AuroraAlbumCard.kt
│       │   │               │   │   │   ├── EmbeddedArtworkView.kt
│       │   │               │   │   │   ├── NeonAlbumCard.kt
│       │   │               │   │   │   ├── SoniqAlbumArtwork.kt
│       │   │               │   │   │   └── SoniqAlbumCard.kt
│       │   │               │   │   ├── artist/
│       │   │               │   │   │   ├── ArtistAvatar.kt
│       │   │               │   │   │   ├── ArtistRow.kt
│       │   │               │   │   │   ├── AuroraArtistRow.kt
│       │   │               │   │   │   ├── NeonArtistRow.kt
│       │   │               │   │   │   └── SoniqArtistRow.kt
│       │   │               │   │   ├── folder/
│       │   │               │   │   │   ├── AuroraFolderRow.kt
│       │   │               │   │   │   ├── FolderRow.kt
│       │   │               │   │   │   ├── NeonFolderRow.kt
│       │   │               │   │   │   └── SoniqFolderRow.kt
│       │   │               │   │   ├── genre/
│       │   │               │   │   │   ├── AuroraGenreRow.kt
│       │   │               │   │   │   ├── GenreRow.kt
│       │   │               │   │   │   ├── NeonGenreRow.kt
│       │   │               │   │   │   └── SoniqGenreRow.kt
│       │   │               │   │   ├── header/
│       │   │               │   │   │   ├── AppHeader.kt
│       │   │               │   │   │   ├── AuroraAppHeader.kt
│       │   │               │   │   │   ├── LibraryHeaderMenu.kt
│       │   │               │   │   │   ├── NeonAppHeader.kt
│       │   │               │   │   │   ├── SoniqAppHeader.kt
│       │   │               │   │   │   └── SoniqSettingsMenu.kt
│       │   │               │   │   ├── miniplayer/
│       │   │               │   │   │   ├── AuroraMiniPlayer.kt
│       │   │               │   │   │   ├── MiniPlayer.kt
│       │   │               │   │   │   ├── MiniPlayerContent.kt
│       │   │               │   │   │   ├── NeonMiniPlayer.kt
│       │   │               │   │   │   └── SoniqMiniPlayer.kt
│       │   │               │   │   ├── navigation/
│       │   │               │   │   │   ├── AuroraSectionNavigation.kt
│       │   │               │   │   │   ├── LibrarySectionNavigation.kt
│       │   │               │   │   │   ├── NeonSectionNavigation.kt
│       │   │               │   │   │   ├── SegmentedSectionNavigation.kt
│       │   │               │   │   │   └── SoniqSectionNavigation.kt
│       │   │               │   │   ├── playlist/
│       │   │               │   │   │   ├── AuroraPlaylistRow.kt
│       │   │               │   │   │   ├── NeonPlaylistRow.kt
│       │   │               │   │   │   ├── PlaylistCoverImage.kt
│       │   │               │   │   │   ├── PlaylistRow.kt
│       │   │               │   │   │   ├── SoniqPlaylistArtwork.kt
│       │   │               │   │   │   └── SoniqPlaylistRow.kt
│       │   │               │   │   └── song/
│       │   │               │   │       ├── AuroraSongRow.kt
│       │   │               │   │       ├── NeonSongRow.kt
│       │   │               │   │       ├── SongRow.kt
│       │   │               │   │       ├── SongRowActions.kt
│       │   │               │   │       ├── SoniqSongArtwork.kt
│       │   │               │   │       └── SoniqSongRow.kt
│       │   │               │   ├── FLACMetadataReader.kt
│       │   │               │   ├── LibraryModels.kt
│       │   │               │   ├── LibraryView.kt
│       │   │               │   ├── LibraryViewModel.kt
│       │   │               │   ├── sections/
│       │   │               │   │   ├── albums/
│       │   │               │   │   │   ├── AlbumDetailView.kt
│       │   │               │   │   │   ├── AlbumsView.kt
│       │   │               │   │   │   ├── SoniqAlbumDetailView.kt
│       │   │               │   │   │   ├── SoniqAlbumsView.kt
│       │   │               │   │   │   ├── StandardAlbumDetailView.kt
│       │   │               │   │   │   └── StandardAlbumsView.kt
│       │   │               │   │   ├── artists/
│       │   │               │   │   │   ├── ArtistDetailView.kt
│       │   │               │   │   │   ├── ArtistsView.kt
│       │   │               │   │   │   ├── SoniqArtistDetailView.kt
│       │   │               │   │   │   ├── SoniqArtistsView.kt
│       │   │               │   │   │   ├── StandardArtistDetailView.kt
│       │   │               │   │   │   └── StandardArtistsView.kt
│       │   │               │   │   ├── EqualizerInfoView.kt
│       │   │               │   │   ├── favorites/
│       │   │               │   │   │   ├── FavoritesView.kt
│       │   │               │   │   │   ├── SoniqFavoritesActions.kt
│       │   │               │   │   │   ├── SoniqFavoritesCover.kt
│       │   │               │   │   │   ├── SoniqFavoritesHeading.kt
│       │   │               │   │   │   ├── SoniqFavoritesHero.kt
│       │   │               │   │   │   ├── SoniqFavoritesView.kt
│       │   │               │   │   │   └── StandardFavoritesView.kt
│       │   │               │   │   ├── folders/
│       │   │               │   │   │   ├── FolderDetailView.kt
│       │   │               │   │   │   ├── FoldersView.kt
│       │   │               │   │   │   ├── SoniqFolderDetailView.kt
│       │   │               │   │   │   ├── SoniqFoldersView.kt
│       │   │               │   │   │   ├── StandardFolderDetailView.kt
│       │   │               │   │   │   └── StandardFoldersView.kt
│       │   │               │   │   ├── genres/
│       │   │               │   │   │   ├── GenreDetailView.kt
│       │   │               │   │   │   ├── GenresView.kt
│       │   │               │   │   │   ├── SoniqGenreDetailView.kt
│       │   │               │   │   │   ├── SoniqGenresView.kt
│       │   │               │   │   │   ├── StandardGenreDetailView.kt
│       │   │               │   │   │   └── StandardGenresView.kt
│       │   │               │   │   ├── LibraryEmptySectionView.kt
│       │   │               │   │   ├── LocalProfileView.kt
│       │   │               │   │   ├── playlists/
│       │   │               │   │   │   ├── PlaylistDetailView.kt
│       │   │               │   │   │   ├── PlaylistEditorView.kt
│       │   │               │   │   │   ├── PlaylistsView.kt
│       │   │               │   │   │   ├── SoniqPlaylistDetailView.kt
│       │   │               │   │   │   ├── SoniqPlaylistEditorView.kt
│       │   │               │   │   │   ├── SoniqPlaylistsView.kt
│       │   │               │   │   │   ├── StandardPlaylistDetailView.kt
│       │   │               │   │   │   ├── StandardPlaylistEditorView.kt
│       │   │               │   │   │   └── StandardPlaylistsView.kt
│       │   │               │   │   ├── profile/
│       │   │               │   │   │   ├── LocalProfileStore.kt
│       │   │               │   │   │   ├── ProfileAvatar.kt
│       │   │               │   │   │   ├── ProfileEditorView.kt
│       │   │               │   │   │   ├── SoniqProfileView.kt
│       │   │               │   │   │   └── StandardProfileView.kt
│       │   │               │   │   └── songs/
│       │   │               │   │       ├── SongsView.kt
│       │   │               │   │       ├── SoniqCollectionHeading.kt
│       │   │               │   │       ├── SoniqLibraryStatsCard.kt
│       │   │               │   │       ├── SoniqSongSearchField.kt
│       │   │               │   │       ├── SoniqSongsView.kt
│       │   │               │   │       └── StandardSongsView.kt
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
│       │   │               │       ├── PlaylistDao.kt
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
│       │   │                   ├── LibraryComponent.kt
│       │   │                   ├── PlayerTheme.kt
│       │   │                   ├── ThemeArtworkView.kt
│       │   │                   ├── ThemePickerView.kt
│       │   │                   └── ThemeStore.kt
│       │   └── res/
│       │       ├── drawable/
│       │       │   └── ic_launcher_foreground.xml
│       │       ├── drawable-nodpi/
│       │       │   ├── neon_sunset.png
│       │       │   └── soniq_orbit.png
│       │       ├── mipmap-anydpi-v26/
│       │       │   └── ic_launcher.xml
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
├── ARCHITECTURE.md
├── build.gradle.kts
├── CONTRIBUTING.md
├── DESIGN_SYSTEM.md
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── gradle.properties
├── gradlew
├── gradlew.bat
├── IOS_ANDROID_PARITY.md
├── IOS_AUDIT_REPORT.md
├── ROADMAP.md
└── settings.gradle.kts
```

[Árbol actual de iOS](IOS_AUDIT_REPORT.md#árbol-actual-de-ios) · [Comparación de estructuras](IOS_ANDROID_PARITY.md#comparación-de-árboles) · [Etapas y pruebas](ROADMAP.md) · [Sistema de diseño](DESIGN_SYSTEM.md)
