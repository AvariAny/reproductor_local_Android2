# Arquitectura de SONIQ para Android

**Estado · arquitectura aprobada, etapas 1 a 4 implementadas.** La arquitectura espejo de Reproductor_Local_iOS es el criterio principal para mantener ambos proyectos. La referencia es el commit `35552f75e306ffefc939609d7c697998f6716a61`. Kotlin, Jetpack Compose, MVVM ligero, Media3, Room, DataStore y SAF son las tecnologías aprobadas.

## Regla del espejo

Cada archivo Swift aplicable tiene un archivo Kotlin independiente. Se conserva el nombre base con sus mayúsculas y sufijos. Los segmentos de carpeta pasan a minúsculas como paquetes Kotlin. `Library/Components/Song/SoniqSongRow.swift` corresponde a `library/components/song/SoniqSongRow.kt`. Se conservan los nombres de clases, composables, funciones y propiedades cuando conservan el mismo contrato y son viables en Kotlin. El [inventario de equivalencias](IOS_ANDROID_PARITY.md#matriz-swiftkotlin) registra excepciones, incluidos los casos donde Android cambia el reparto de responsabilidades.

`ContentView.kt` se mantiene en la raíz y compone biblioteca, destinos y tema. `MainActivity.kt` es la entrada nativa equivalente a `MyApp.swift`. `library/`, `player/` y `themes/` siguen la organización de iOS. `library/components/`, `library/sections/` y `player/soniq/` mantienen sus subdivisiones. Los auxiliares de Android viven bajo `platform/`, con `LibraryViewModel.kt` junto a la biblioteca para que la frontera de presentación se localice fácilmente.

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

`SongLibrary.kt` conserva catálogo, importación, favoritos, listas y resúmenes como frontera pública. Implementa sus operaciones y delega el acceso técnico a DAO de Room, SAF y archivos privados. `Song.kt` y `LibraryModels.kt` siguen identificando los modelos. Las entidades Room representan el almacenamiento, con IDs de canción propios, identidad de documento por proveedor, duración y etiquetas opcionales, membresías únicas y orden persistente. `SongNameParser.kt` y `FLACMetadataReader.kt` conservan sus responsabilidades. El lector de plataforma expone etiquetas comunes y duración. El lector FLAC acotado conserva comentarios múltiples y prioriza la portada frontal. Room migra de 1 a 4 mediante tres migraciones aditivas. La versión 4 añade `favoritedAt` a `songs` y crea `playlists` y `playlist_songs`. Conserva UUID, URI, disponibilidad, portadas, huella y etiquetas. La clave de membresía impide duplicados y el índice por posición fija el orden de incorporación. Borrar una lista elimina sus relaciones. Borrar una pista de la biblioteca elimina sus membresías y conserva el documento externo. La búsqueda y la verificación SAF consumen el catálogo reactivo. [Informe de etapa 2](STAGE_2_REPORT.md). [Formatos de ExoPlayer](https://developer.android.com/media/media3/exoplayer/supported-formats).

SAF conserva permiso de lectura donde lo conceda el proveedor. Si el documento deja de abrirse, se conserva su registro y sus relaciones. Al reimportar, la comparación de identidad del archivo regular permite reconocer alias del mismo documento en Descargas. Se abre cada alias con su autorización SAF y no se guardan números de inodo. Si se pierde el permiso y el usuario recupera una fila, una URI alternativa solo se vincula por coincidencia de SHA-256 completo con el contenido previo. El cálculo se limita a archivos de hasta 64 MiB. La ruta de procedencia se limita a lo que exponga el proveedor. La selección persistente de una raíz y las exclusiones de reescaneo son un alcance pendiente. [Acceso a documentos de Android](https://developer.android.com/training/data-storage/shared/documents-files).

`ThemeStore.kt` resuelve el tema y las variantes. `LocalProfileStore.kt` guarda nombre y avatar. Ambos usan el auxiliar de DataStore o los archivos privados según el dato. La posición de reanudación en milisegundos se guarda en DataStore junto al UUID de la pista y el contexto. Los modos y la cola editada pertenecen a la sesión viva. Las portadas se almacenan fuera de Room. Las listas copian el resultado del selector nativo a una imagen privada acotada y conservan su nombre de archivo en Room. La referencia a la imagen se confirma antes de retirar la antigua. [Selector de fotos de Android](https://developer.android.com/training/data-storage/shared/photo-picker).

### Reproducción y cola

`AudioPlayerService.kt` extiende MediaSessionService y controla el ciclo de vida de un ExoPlayer y una MediaSession. El servicio es la única autoridad sobre la selección activa, el transporte, el contexto y la cola. La instancia privada de `PlaybackQueue.kt` resuelve reglas deterministas que Swift sitúa en su ViewModel. ExoPlayer abre la pista actual. El servicio recibe UUID ordenados, contexto y modo al iniciar una colección. La cola captura las pistas disponibles de ese momento y se conserva al editar favoritos o membresías. Si se elimina una canción del catálogo, se retira de la cola. Cuando se elimina la pista seleccionada, el servicio selecciona una disponible y la deja en pausa. El servicio resuelve anterior, siguiente y fin natural y expone el transporte a Android mediante `ForwardingSimpleBasePlayer`. `NowPlayingController.kt` publica metadatos y concede los comandos de edición de cola al cliente de la app. `MediaSessionConnection.kt` observa MediaController, incluidos IDs de cola y contexto en los extras de sesión. `PlayerViewModel.kt` reenvía las acciones de ambos reproductores y la cola. En Android2, un arranque en frío restaura pista, contexto y posición en pausa. El servicio guarda la posición al seleccionar, hacer un salto temporal, pausar, terminar la pista y retirar la tarea. También la guarda cada cinco segundos mientras suena. La operación final usa el alcance de la app y se encola antes de limpiar el medio. El servicio pausa y retira la sesión y su notificación mientras espera la escritura. ExoPlayer valida la posición contra la duración del medio preparado. [Informe de etapa 3.2](STAGE_3_2_REPORT.md) · [Sesión de Media3 en segundo plano](https://developer.android.com/media/media3/session/background-playback) · [Comandos de MediaSession](https://developer.android.com/media/media3/session/control-playback).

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

Árbol planificado con namespace y application ID `mx.musicalesdoris.soniq` y Android mínimo API 26. Consulta el [informe de etapa 4](STAGE_4_REPORT.md#árbol-actualizado) para ver el árbol implementado. El árbol incluye los documentos, los archivos de soporte y pruebas previstos y los archivos con equivalente Swift. Se materializa por etapa según la funcionalidad autorizada. La selección de salida de audio depende de la versión y del dispositivo.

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
