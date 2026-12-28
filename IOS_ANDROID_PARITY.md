# Paridad iOS–Android de SONIQ

Referencia estática del commit `35552f75e306ffefc939609d7c697998f6716a61`. El inventario se obtuvo de los archivos reales, se contrastó con el árbol de trabajo y se cruzó con la auditoría Swift. Los destinos se aprobaron en etapa 0. La columna de estado identifica el alcance implementado. En la etapa 4 hay **69 equivalentes Swift incorporados** y **85 archivos Kotlin de producción**. Los **16 auxiliares** se registran en su tabla. Las cifras describen la estructura presente, con las adaptaciones funcionales de cada fila. La implementación del reproductor y la validación visual se documentan por alcance. [Etapa 1](STAGE_1_REPORT.md) · [Etapa 2](STAGE_2_REPORT.md) · [Etapa 3](STAGE_3_REPORT.md) · [Etapa 4](STAGE_4_REPORT.md).


La [matriz 6.1 B.1](FINAL_ARCHITECTURE_MATRIX.md) contiene el cotejo vigente contra el árbol real y las métricas verificadas. Las cifras prospectivas de esta tabla pertenecen al plan de la etapa 0.

Los cambios posteriores de iOS en e6cdf0ac (letras LRC y Enhanced LRC) quedan fuera de los tres bloques autorizados. Para las cifras de 92/92 y 96/127 se conserva el inventario de 35552f7. Las adaptaciones de texto grande, foco y hojas siguen en los componentes espejo, con SoniqPageSheet como auxiliar Android. [Diferencias y referencias](STAGE_6_1_C_REPORT.md).

## Comparación de árboles

[Árbol completo de iOS](IOS_AUDIT_REPORT.md#árbol-actual-de-ios) · [Árbol objetivo de Android](ARCHITECTURE.md#árbol-objetivo-de-android).

| Grupo de origen | Swift | Directas | Parciales | Exclusiones | Grupo Android |
|---|---:|---:|---:|---:|---|
| Raíz | 2 | 1 | 1 | 0 | `paquete base` |
| Library | 108 | 106 | 2 | 0 | `library/` |
| Player | 13 | 9 | 3 | 1 | `player/` |
| Themes | 5 | 5 | 0 | 0 | `themes/` |
| **Total** | **128** | **121** | **6** | **1** | |

**Equivalencias directas 1:1 · 121 de 128, 94,53 %.** Una fila es directa cuando conserva archivo individual, nombre base, jerarquía equivalente y responsabilidad principal. Usar una API nativa, StateFlow o Compose es compatible con esa definición. Una fila es parcial si cambia el nombre o una parte relevante de la responsabilidad se mueve, se delega o queda fuera. Las categorías son excluyentes.

**Correspondencia de nombre y jerarquía · 126 de 128, 98,44 %.** Incluye cinco equivalencias parciales con nombre y ubicación exactos. **Archivos Kotlin de producción con contraparte iOS · 127.** Las seis equivalencias parciales tienen destino individual. `MyApp.swift` adopta el nombre nativo `MainActivity.kt`. `AirPlayRoutePicker.swift` es la única exclusión de archivo. `SegmentedSectionNavigation.swift` conserva su equivalente individual sin incorporar una opción nueva de tema.

Los 141 archivos del árbol iOS incluyen 13 archivos de recursos, documentación y configuración fuera de Swift. El árbol Android planificado incluye 169 entradas, con 127 archivos Kotlin con origen Swift, 13 auxiliares Kotlin de producción y 29 entradas de documentación, configuración, recursos y pruebas. Estas últimas se cuentan fuera de la métrica Swift–Kotlin.

## Cambios respecto a la propuesta anterior

| Propuesta inicial | Revisión aprobada |
|---|---|
| Árbol `ui/library`, `ui/player`, `ui/components`, `data/model` y `playback` | Espejo directo bajo `library/`, `player/` y `themes/`, con auxiliares en `platform/` y ViewModel junto a biblioteca |
| `LibraryScreen.kt`, `PlayerScreen.kt` y nombres terminados en `Content` por convención | `LibraryView.kt`, `PlayerView.kt`, `ThemedPlayerView.kt` y los nombres base observados en Swift |
| Convergencia de variantes en archivos compartidos | Un archivo por variante, con estado y callbacks compartidos. `SongRow.kt` conserva las variantes en el mismo paquete y en archivos distintos |
| `LibraryRepository.kt`, `PlaylistRepository.kt` y `PlaybackService.kt` como puntos principales | `SongLibrary.kt` conserva su entrada pública, `AudioPlayerService.kt` aloja Media3 y `NowPlayingController.kt` integra esa sesión con el sistema |

## Matriz funcional

| Capacidad | iOS observado | Equivalencia Android y diferencia justificada | Etapa |
|---|---|---|---|
| MVVM ligero y navegación | Raíz SwiftUI, objetos compartidos, selector superior y modales | MainActivity y ContentView. ViewModels ligeros, stores compartidos y navegación por ID. Atrás e insets propios de Android | 1, 4, 5 |
| Selección múltiple de audio | File importer, alcance de seguridad y bookmarks | SAF de archivos y lectura persistente donde el proveedor la autorice. URI de contenido en lugar de rutas de sandbox. [SAF](https://developer.android.com/training/data-storage/shared/documents-files) | 1 |
| Referencias y disponibilidad | No disponible si falta permiso o archivo. Deduplicación por ruta resoluble | Identidad por proveedor y documento, con URI como respaldo. Mantener IDs y relaciones aunque el acceso falle. La recuperación explícita de una fila acepta la misma clave SAF o una coincidencia del contenido por SHA-256 para una URI alternativa. Las reglas de movilidad dependen del proveedor | 2 |
| Selección de una raíz | Parcial. Escaneo y refresco existen, la selección no tiene entrada de UI | Posible selector SAF de árbol con restricciones del sistema y recursión sobre documentos. Su inclusión requiere confirmación. La agrupación de Carpetas mantiene valor propio | 2, 4 |
| Catálogo y etiquetas | Archivo JSON, AVFoundation, lector FLAC, anotaciones opcionales y pistas legadas | Room, lectura vía ContentResolver y lector validado con corpus. Portadas privadas. La migración de librerías instaladas en iOS queda fuera de la paridad base | 2 |
| Reproducción local y externa | AVPlayer, Now Playing y delegación a botones del sistema | ExoPlayer, MediaSessionService, MediaController. Controles externos renderizados por Android. [Media3](https://developer.android.com/media/media3/session/background-playback) | 1, 3 |
| Cola y modos | Cola global o contextual, editar próximas en SONIQ, repetir una y aleatorio | Reglas compartidas en el servicio. Validar anterior a 3 s y aleatorio sin pista actual, con posibilidad de repetir pistas ya recorridas | 3 |
| Salida de audio | Selector AirPlay de iOS | Conservar controles de rutas locales soportadas por Android. AirPlay no tiene equivalencia directa y Google Cast requiere validación de acceso del receptor a archivos locales | 3 |
| Favoritos | Fecha en catálogo, orden SONIQ y búsqueda estándar | Room y sección con variantes. Reproducción limitada a favoritos | 4 |
| Listas | Portada opcional, membresías y orden por incorporación | Room con transacción y orden persistente, Photo Picker para portada. Borrar membresía conserva el audio. [Photo Picker](https://developer.android.com/training/data-storage/shared/photo-picker) | 4 |
| Álbumes, Artistas, Géneros y Carpetas | Resúmenes derivados. Álbum/género solo a partir de etiquetas. Artista admite respaldo en código. Carpeta muestra procedencia | Consultas o agregaciones compartidas. Al no existir ruta absoluta para muchos URI, mostrar el padre disponible y una etiqueta neutral si falta. Validar discrepancia de artista antes de cerrar reglas | 4 |
| Perfil, tema y Ecualizador | Perfil local con avatar, selector de tema completo y aviso de ecualizador pendiente | DataStore, JPEG privado, Photo Picker y modal informativo. Variantes Compose con acciones comunes | 5 |
| Widgets, DSP y transferencia | Widget mencionado como futuro, sin DSP funcional ni migración entre teléfonos localizada | Sin equivalencia en el alcance base; confirmar como mejoras si se necesitan | Separado |


## Archivos adicionales de Android

Las rutas Kotlin de producción de esta tabla y de la matriz se resuelven desde `app/src/main/java/mx/musicalesdoris/soniq/`. Las entradas de infraestructura y prueba tienen su ruta completa en el árbol objetivo.

| Ruta exclusiva | Motivo | Responsabilidad | Etapa inicial | Estado de implementación |
|---|---|---|---|---|
| `library/LibraryViewModel.kt` | MVVM Android | Expone estado observable de la biblioteca y acciones sobre SongLibrary. El análogo iOS combina @ObservedObject con estado de SwiftUI. | 1 | Implementado |
| `platform/AppContainer.kt` | Composición de dependencias | Instancias de Room, DataStore y stores compartidas por la Activity y el servicio en el mismo proceso. | 1 | Implementado |
| `platform/documents/AudioDocumentAccess.kt` | SAF | Selector a través de su contrato, permiso persistente de lectura, identidad de documento, apertura con ContentResolver y metadatos de procedencia. | 1 | Implementado |
| `platform/media/MediaSessionConnection.kt` | Media3 | Conexión MediaController del cliente Compose con ciclo de vida. Libera la conexión propia, confirma el reordenamiento y envía selecciones por colección. | 1 | Ampliado en etapa 4 |
| `platform/media/AudioMetadataAccess.kt` | Lectores Android | Lector nativo de duración, título, artista, álbum, género, pista y portada común. | 1 | Ampliado en etapa 2 |
| `platform/media/AudioOutputAction.kt` | Rutas de salida Android | Selector del sistema desde API 34 y ajustes Bluetooth como respaldo. | 3 | Implementado |
| `platform/storage/SoniqDatabase.kt` | Room | Instancia y esquema. Versión 4. La migración explícita incorpora listas, membresías y fecha de favoritos. | 1 | Implementado |
| `platform/storage/CatalogEntities.kt` | Room | Entidades de pista, lista y membresía con posiciones únicas y claves externas en cascada. Conserva Song y Playlist como modelos del espejo. | 1 | Implementado |
| `platform/storage/CatalogDao.kt` | Room | Consultas, escritura y observación de pistas. | 1 | Implementado |
| `platform/storage/PlaylistDao.kt` | Room | Consultas y mutaciones transaccionales de listas y membresías. | 4 | Implementado |
| `platform/storage/SoniqPreferences.kt` | DataStore | Una instancia y sus claves. Guarda UUID, contexto y posición Long en milisegundos en una transacción. El alcance de la app completa la escritura aunque se destruya el servicio. ThemeStore y LocalProfileStore conservan la lógica de sus preferencias. | 1 | Ampliado en etapa 3.2 |
| `platform/storage/ArtworkFiles.kt` | Archivos privados Android | Escritura atómica y caché acotada de portadas muestreadas. Complementa EmbeddedArtworkView.swift y la publicación de arte en NowPlayingController.swift. | 2 | Ampliado en etapa 4 |
| `platform/ui/SoniqClickable.kt` | Interacción Compose | Aplica la opacidad de pulsación de los estilos Swift en SoniqPlayerHeader.swift, SoniqTransportControls.swift y SoniqMiniPlayer.swift, y añade un indicador de foco para teclado. | 3.1 | Implementado |
| `player/PlaybackQueue.kt` | Reglas del servicio | Orden, anterior, aleatorio, repetición, edición e inicio de colecciones. Las reglas proceden de PlayerViewModel.swift y la instancia pertenece a AudioPlayerService. | 3 | Implementado |
| `library/sections/LibraryCollectionContent.kt` | Composición Android | Comparte cabecera y listado de canciones. Delega reproducción y escritura a los ViewModels existentes. | 4 | Implementado |
| `platform/ui/SoniqLibraryControls.kt` | Controles Compose | Aplica el tratamiento SONIQ compartido a menús, botones, orden y leyendas. Reutiliza `SoniqClickable.kt`. | 4 | Implementado |

## Matriz Swift–Kotlin

El origen es relativo a `Reproductor_Local_iOS/ReproductorLocal/`. Cada destino de la tabla, concatenado con `app/src/main/java/mx/musicalesdoris/soniq/`, es la ruta Kotlin exacta del plan. Las referencias internas son identificadores extraídos del archivo Swift que ayudan a localizar clases y componentes dependientes.

### Raíz y catálogo

| Archivo Swift | Archivo Kotlin | Tipo | Referencias internas en Swift | Adaptación particular | Estado de implementación |
|---|---|---|---|---|---|
| `ContentView.swift` | `ContentView.kt` | Directa | LibraryView, PlayerViewModel, SongLibrary, ThemeStore | — | Implementado en alcance de etapa 1 |
| `Library/FLACMetadataReader.swift` | `library/FLACMetadataReader.kt` | Parcial | — | Lector acotado de bloques FLAC. Complementa el lector nativo y conserva comentarios múltiples, respaldo ALBUMARTIST y orden de imágenes. | Implementado en alcance de etapa 2 |
| `Library/LibraryModels.swift` | `library/LibraryModels.kt` | Directa | — | — | Implementado en alcance de etapa 4 |
| `Library/LibraryView.swift` | `library/LibraryView.kt` | Directa | AlbumsView, AppHeader, ArtistsView, EqualizerInfoView, FavoritesView, FoldersView, GenresView, LibrarySection, LibrarySectionNavigation, LocalProfileView, MiniPlayer, PlayerTheme, PlayerViewModel, PlaylistsView, SongLibrary, SongsView, ThemedPlayerView, ThemePickerView, ThemeStore | Pila de detalles y minirreproductor únicos en Compose. Perfil y vistas de variantes completas pendientes. | Ampliado en 5.1 |
| `Library/Song.swift` | `library/Song.kt` | Directa | — | — | Implementado en alcance de etapa 4 |
| `Library/SongLibrary.swift` | `library/SongLibrary.kt` | Parcial | AlbumSummary, ArtistSummary, FLACMetadataReader, FolderSummary, GenreSummary, Playlist, PlaylistSummary, Song, SongNameParser | Punto de entrada de catálogo, importación, favoritos y listas. La ingesta y el árbol SAF se delegan a los auxiliares de 5.1. La migración de copias antiguas de iOS queda fuera del alta inicial Android. | Ampliado en 5.1 |
| `Library/SongNameParser.swift` | `library/SongNameParser.kt` | Directa | — | — | Implementado en alcance de etapa 1 |
| `MyApp.swift` | `MainActivity.kt` | Parcial | ContentView | Entrada nativa y ciclo de vida de Activity. ContentView.kt conserva la raíz Compose. El manifiesto declara orientación vertical. | Implementado en alcance de etapa 1, orientación en 3.1 |

### Componentes de biblioteca

| Archivo Swift | Archivo Kotlin | Tipo | Referencias internas en Swift | Adaptación particular | Estado de implementación |
|---|---|---|---|---|---|
| `Library/Components/Album/AlbumCard.swift` | `library/components/album/AlbumCard.kt` | Directa | AlbumSummary, AuroraAlbumCard, ComponentVariantID, NeonAlbumCard, PlayerTheme, SoniqAlbumCard | — | Recuperado en 6.1 B.1 · variantes operativas pendientes |
| `Library/Components/Album/AlbumCoverImage.swift` | `library/components/album/AlbumCoverImage.kt` | Directa | — | — | Recuperado en 6.1 B.1 |
| `Library/Components/Album/AuroraAlbumCard.swift` | `library/components/album/AuroraAlbumCard.kt` | Directa | AlbumCoverImage, AlbumSummary, PlayerTheme | — | Pendiente |
| `Library/Components/Album/EmbeddedArtworkView.swift` | `library/components/album/EmbeddedArtworkView.kt` | Directa | AlbumCoverImage | La lectura asíncrona usa la caché de ArtworkFiles y distingue carga, ausencia y error. | Ajustado en etapa 3.1 |
| `Library/Components/Album/NeonAlbumCard.swift` | `library/components/album/NeonAlbumCard.kt` | Directa | AlbumCoverImage, AlbumSummary, PlayerTheme | — | Pendiente |
| `Library/Components/Album/SoniqAlbumArtwork.swift` | `library/components/album/SoniqAlbumArtwork.kt` | Directa | AlbumSummary, EmbeddedArtworkView | — | Implementado en alcance de etapa 4 |
| `Library/Components/Album/SoniqAlbumCard.swift` | `library/components/album/SoniqAlbumCard.kt` | Directa | AlbumSummary, PlayerTheme, SoniqAlbumArtwork | — | Implementado en alcance de etapa 4 |
| `Library/Components/Artist/ArtistAvatar.swift` | `library/components/artist/ArtistAvatar.kt` | Directa | ArtistSummary, PlayerTheme | — | Implementado en alcance de etapa 4 |
| `Library/Components/Artist/ArtistRow.swift` | `library/components/artist/ArtistRow.kt` | Directa | ArtistSummary, AuroraArtistRow, ComponentVariantID, NeonArtistRow, PlayerTheme, SoniqArtistRow | — | Recuperado en 6.1 B.1 · variantes operativas pendientes |
| `Library/Components/Artist/AuroraArtistRow.swift` | `library/components/artist/AuroraArtistRow.kt` | Directa | ArtistAvatar, ArtistSummary, PlayerTheme | — | Pendiente |
| `Library/Components/Artist/NeonArtistRow.swift` | `library/components/artist/NeonArtistRow.kt` | Directa | ArtistAvatar, ArtistSummary, PlayerTheme | — | Pendiente |
| `Library/Components/Artist/SoniqArtistRow.swift` | `library/components/artist/SoniqArtistRow.kt` | Directa | ArtistAvatar, ArtistSummary, PlayerTheme | — | Implementado en alcance de etapa 4 |
| `Library/Components/Folder/AuroraFolderRow.swift` | `library/components/folder/AuroraFolderRow.kt` | Directa | FolderSummary, PlayerTheme | — | Pendiente |
| `Library/Components/Folder/FolderRow.swift` | `library/components/folder/FolderRow.kt` | Directa | AuroraFolderRow, ComponentVariantID, FolderSummary, NeonFolderRow, PlayerTheme, SoniqFolderRow | Presenta SONIQ. Variantes adicionales pendientes. | Implementado en alcance de etapa 4 |
| `Library/Components/Folder/NeonFolderRow.swift` | `library/components/folder/NeonFolderRow.kt` | Directa | FolderSummary, PlayerTheme | — | Pendiente |
| `Library/Components/Folder/SoniqFolderRow.swift` | `library/components/folder/SoniqFolderRow.kt` | Directa | FolderSummary, PlayerTheme | Muestra etiqueta verificable de SAF y conteo. La ruta absoluta depende del proveedor. | Implementado en alcance de etapa 4 |
| `Library/Components/Genre/AuroraGenreRow.swift` | `library/components/genre/AuroraGenreRow.kt` | Directa | GenreSummary, PlayerTheme | — | Pendiente |
| `Library/Components/Genre/GenreRow.swift` | `library/components/genre/GenreRow.kt` | Directa | AuroraGenreRow, ComponentVariantID, GenreSummary, NeonGenreRow, PlayerTheme, SoniqGenreRow | Presenta SONIQ. Variantes adicionales pendientes. | Implementado en alcance de etapa 4 |
| `Library/Components/Genre/NeonGenreRow.swift` | `library/components/genre/NeonGenreRow.kt` | Directa | GenreSummary, PlayerTheme | — | Pendiente |
| `Library/Components/Genre/SoniqGenreRow.swift` | `library/components/genre/SoniqGenreRow.kt` | Directa | GenreSummary, PlayerTheme | — | Implementado en alcance de etapa 4 |
| `Library/Components/Header/AppHeader.swift` | `library/components/header/AppHeader.kt` | Directa | AuroraAppHeader, ComponentVariantID, NeonAppHeader, PlayerTheme, SoniqAppHeader | — | Pendiente |
| `Library/Components/Header/AuroraAppHeader.swift` | `library/components/header/AuroraAppHeader.kt` | Directa | ComponentVariantID, LibraryHeaderMenu, PlayerTheme | — | Pendiente |
| `Library/Components/Header/LibraryHeaderMenu.swift` | `library/components/header/LibraryHeaderMenu.kt` | Directa | ComponentVariantID, PlayerTheme, SoniqSettingsMenu | — | Pendiente |
| `Library/Components/Header/NeonAppHeader.swift` | `library/components/header/NeonAppHeader.kt` | Directa | ComponentVariantID, LibraryHeaderMenu, PlayerTheme | — | Pendiente |
| `Library/Components/Header/SoniqAppHeader.swift` | `library/components/header/SoniqAppHeader.kt` | Directa | ComponentVariantID, LibraryHeaderMenu, PlayerTheme | — | Implementado en alcance de etapa 4 |
| `Library/Components/Header/SoniqSettingsMenu.swift` | `library/components/header/SoniqSettingsMenu.kt` | Directa | PlayerTheme | Desde 10.3 muestra Perfil, Ecualizador e Importar audio. Las operaciones internas de Android se conservan. | Implementado en 5.2 |
| `Library/Components/MiniPlayer/AuroraMiniPlayer.swift` | `library/components/miniplayer/AuroraMiniPlayer.kt` | Directa | MiniPlayerContent, PlayerTheme, PlayerViewModel | — | Etapa 3 · portátil; activación visual de temas en etapa 5 |
| `Library/Components/MiniPlayer/MiniPlayer.swift` | `library/components/miniplayer/MiniPlayer.kt` | Directa | AuroraMiniPlayer, ComponentVariantID, NeonMiniPlayer, PlayerTheme, PlayerViewModel, SoniqMiniPlayer | — | Etapa 3 · implementado en SONIQ |
| `Library/Components/MiniPlayer/MiniPlayerContent.swift` | `library/components/miniplayer/MiniPlayerContent.kt` | Directa | PlayerTheme, PlayerViewModel | — | Etapa 3 · portátil; activación visual de temas en etapa 5 |
| `Library/Components/MiniPlayer/NeonMiniPlayer.swift` | `library/components/miniplayer/NeonMiniPlayer.kt` | Directa | MiniPlayerContent, PlayerTheme, PlayerViewModel | — | Etapa 3 · portátil; activación visual de temas en etapa 5 |
| `Library/Components/MiniPlayer/SoniqMiniPlayer.swift` | `library/components/miniplayer/SoniqMiniPlayer.kt` | Directa | PlayerTheme, PlayerViewModel | — | Etapa 3 · implementado en SONIQ |
| `Library/Components/Navigation/AuroraSectionNavigation.swift` | `library/components/navigation/AuroraSectionNavigation.kt` | Directa | LibrarySection, PlayerTheme | — | Pendiente |
| `Library/Components/Navigation/LibrarySectionNavigation.swift` | `library/components/navigation/LibrarySectionNavigation.kt` | Directa | AuroraSectionNavigation, ComponentVariantID, LibrarySection, NeonSectionNavigation, PlayerTheme, SegmentedSectionNavigation, SoniqSectionNavigation | — | Recuperado en 6.1 B.1 · variantes operativas pendientes |
| `Library/Components/Navigation/NeonSectionNavigation.swift` | `library/components/navigation/NeonSectionNavigation.kt` | Directa | LibrarySection, PlayerTheme | — | Pendiente |
| `Library/Components/Navigation/SegmentedSectionNavigation.swift` | `library/components/navigation/SegmentedSectionNavigation.kt` | Directa | LibrarySection, PlayerTheme | Variante existente con selector interno. Queda en su propio archivo y conserva la falta de asignación en los tres temas. | Pendiente |
| `Library/Components/Navigation/SoniqSectionNavigation.swift` | `library/components/navigation/SoniqSectionNavigation.kt` | Directa | LibrarySection, PlayerTheme | — | Implementado en alcance de etapa 4 |
| `Library/Components/Playlist/AuroraPlaylistRow.swift` | `library/components/playlist/AuroraPlaylistRow.kt` | Directa | PlayerTheme, PlaylistCoverImage, PlaylistSummary | — | Pendiente |
| `Library/Components/Playlist/NeonPlaylistRow.swift` | `library/components/playlist/NeonPlaylistRow.kt` | Directa | PlayerTheme, PlaylistCoverImage, PlaylistSummary | — | Pendiente |
| `Library/Components/Playlist/PlaylistCoverImage.swift` | `library/components/playlist/PlaylistCoverImage.kt` | Directa | — | — | Implementado en alcance de etapa 4 |
| `Library/Components/Playlist/PlaylistRow.swift` | `library/components/playlist/PlaylistRow.kt` | Directa | AuroraPlaylistRow, ComponentVariantID, NeonPlaylistRow, PlayerTheme, PlaylistSummary, SoniqPlaylistRow | Presenta SONIQ. Variantes adicionales pendientes. | Implementado en alcance de etapa 4 |
| `Library/Components/Playlist/SoniqPlaylistArtwork.swift` | `library/components/playlist/SoniqPlaylistArtwork.kt` | Directa | PlaylistCoverImage | — | Implementado en alcance de etapa 4 |
| `Library/Components/Playlist/SoniqPlaylistRow.swift` | `library/components/playlist/SoniqPlaylistRow.kt` | Directa | PlayerTheme, PlaylistSummary, SoniqPlaylistArtwork | — | Implementado en alcance de etapa 4 |
| `Library/Components/Song/AuroraSongRow.swift` | `library/components/song/AuroraSongRow.kt` | Directa | EmbeddedArtworkView, PlayerTheme, Song, SongRowActions | — | Pendiente |
| `Library/Components/Song/NeonSongRow.swift` | `library/components/song/NeonSongRow.kt` | Directa | EmbeddedArtworkView, PlayerTheme, Song, SongRowActions | — | Pendiente |
| `Library/Components/Song/SongRow.swift` | `library/components/song/SongRow.kt` | Directa | AuroraSongRow, ComponentVariantID, NeonSongRow, PlayerTheme, Song, SoniqSongRow | — | Recuperado en 6.1 B.1 · variantes operativas pendientes |
| `Library/Components/Song/SongRowActions.swift` | `library/components/song/SongRowActions.kt` | Directa | PlayerTheme, Song | Las acciones de favoritos y eliminación se presentan dentro del menú SONIQ. | Implementado en alcance de etapa 4 |
| `Library/Components/Song/SoniqSongArtwork.swift` | `library/components/song/SoniqSongArtwork.kt` | Directa | EmbeddedArtworkView, Song | — | Implementado en alcance de etapa 4 |
| `Library/Components/Song/SoniqSongRow.swift` | `library/components/song/SoniqSongRow.kt` | Directa | PlayerTheme, Song, SoniqSongArtwork | — | Implementado en alcance de etapa 4 |

### Secciones y detalles

| Archivo Swift | Archivo Kotlin | Tipo | Referencias internas en Swift | Adaptación particular | Estado de implementación |
|---|---|---|---|---|---|
| `Library/Sections/Albums/AlbumDetailView.swift` | `library/sections/albums/AlbumDetailView.kt` | Directa | AlbumSummary, ComponentVariantID, MiniPlayer, PlayerTheme, PlayerViewModel, Song, SongLibrary, SoniqAlbumDetailView, StandardAlbumDetailView, ThemedPlayerView | — | Pendiente |
| `Library/Sections/Albums/AlbumsView.swift` | `library/sections/albums/AlbumsView.kt` | Directa | AlbumDetailView, AlbumSummary, ComponentVariantID, PlayerTheme, PlayerViewModel, SongLibrary, SoniqAlbumsView, StandardAlbumsView | — | Pendiente |
| `Library/Sections/Albums/SoniqAlbumDetailView.swift` | `library/sections/albums/SoniqAlbumDetailView.kt` | Directa | AlbumSummary, ComponentVariantID, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow, SoniqAlbumArtwork, SoniqFavoritesActions | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Albums/SoniqAlbumsView.swift` | `library/sections/albums/SoniqAlbumsView.kt` | Directa | AlbumCard, AlbumSummary, ComponentVariantID, LibraryEmptySectionView, PlayerTheme, SongLibrary | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Albums/StandardAlbumDetailView.swift` | `library/sections/albums/StandardAlbumDetailView.kt` | Directa | AlbumCoverImage, AlbumSummary, ComponentVariantID, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow | — | Pendiente |
| `Library/Sections/Albums/StandardAlbumsView.swift` | `library/sections/albums/StandardAlbumsView.kt` | Directa | AlbumCard, AlbumSummary, ComponentVariantID, LibraryEmptySectionView, PlayerTheme, SongLibrary | — | Pendiente |
| `Library/Sections/Artists/ArtistDetailView.swift` | `library/sections/artists/ArtistDetailView.kt` | Directa | AlbumDetailView, AlbumSummary, ArtistSummary, ComponentVariantID, MiniPlayer, PlayerTheme, PlayerViewModel, Song, SongLibrary, SoniqArtistDetailView, StandardArtistDetailView, ThemedPlayerView | — | Pendiente |
| `Library/Sections/Artists/ArtistsView.swift` | `library/sections/artists/ArtistsView.kt` | Directa | ArtistDetailView, ArtistSummary, ComponentVariantID, PlayerTheme, PlayerViewModel, SongLibrary, SoniqArtistsView, StandardArtistsView | — | Pendiente |
| `Library/Sections/Artists/SoniqArtistDetailView.swift` | `library/sections/artists/SoniqArtistDetailView.kt` | Directa | AlbumCard, AlbumSummary, ArtistAvatar, ArtistSummary, ComponentVariantID, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, Song | Conserva avatar y cuadrícula. Desde 10.3 la vista omite las filas de canciones y conserva el transporte. | Implementado en alcance de etapa 4 |
| `Library/Sections/Artists/SoniqArtistsView.swift` | `library/sections/artists/SoniqArtistsView.kt` | Directa | ArtistRow, ArtistSummary, ComponentVariantID, LibraryEmptySectionView, PlayerTheme, SongLibrary | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Artists/StandardArtistDetailView.swift` | `library/sections/artists/StandardArtistDetailView.kt` | Directa | AlbumCard, AlbumSummary, ArtistAvatar, ArtistSummary, ComponentVariantID, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow | — | Pendiente |
| `Library/Sections/Artists/StandardArtistsView.swift` | `library/sections/artists/StandardArtistsView.kt` | Directa | ArtistRow, ArtistSummary, ComponentVariantID, LibraryEmptySectionView, PlayerTheme, SongLibrary | — | Pendiente |
| `Library/Sections/EqualizerInfoView.swift` | `library/sections/EqualizerInfoView.kt` | Directa | PlayerTheme | Mismo mensaje informativo de Swift y cierre del diálogo. | Implementado en 5.2 |
| `Library/Sections/Favorites/FavoritesView.swift` | `library/sections/favorites/FavoritesView.kt` | Directa | ComponentVariantID, PlayerTheme, PlayerViewModel, SongLibrary, SoniqFavoritesView, StandardFavoritesView | — | Recuperado en 6.1 B.1 · variantes operativas pendientes |
| `Library/Sections/Favorites/SoniqFavoritesActions.swift` | `library/sections/favorites/SoniqFavoritesActions.kt` | Directa | — | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Favorites/SoniqFavoritesCover.swift` | `library/sections/favorites/SoniqFavoritesCover.kt` | Directa | — | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Favorites/SoniqFavoritesHeading.swift` | `library/sections/favorites/SoniqFavoritesHeading.kt` | Directa | — | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Favorites/SoniqFavoritesHero.swift` | `library/sections/favorites/SoniqFavoritesHero.kt` | Directa | Song, SoniqFavoritesCover | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Favorites/SoniqFavoritesView.swift` | `library/sections/favorites/SoniqFavoritesView.kt` | Directa | ComponentVariantID, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow, SoniqFavoritesActions, SoniqFavoritesHeading, SoniqFavoritesHero | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Favorites/StandardFavoritesView.swift` | `library/sections/favorites/StandardFavoritesView.kt` | Directa | ComponentVariantID, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow | — | Pendiente |
| `Library/Sections/Folders/FolderDetailView.swift` | `library/sections/folders/FolderDetailView.kt` | Directa | ComponentVariantID, FolderSummary, MiniPlayer, PlayerTheme, PlayerViewModel, Song, SongLibrary, SoniqFolderDetailView, StandardFolderDetailView, ThemedPlayerView | — | Pendiente |
| `Library/Sections/Folders/FoldersView.swift` | `library/sections/folders/FoldersView.kt` | Directa | ComponentVariantID, FolderDetailView, FolderSummary, PlayerTheme, PlayerViewModel, SongLibrary, SoniqFoldersView, StandardFoldersView | — | Pendiente |
| `Library/Sections/Folders/SoniqFolderDetailView.swift` | `library/sections/folders/SoniqFolderDetailView.kt` | Directa | ComponentVariantID, FolderSummary, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow, SoniqFavoritesActions | — | Ampliado en 5.1 |
| `Library/Sections/Folders/SoniqFoldersView.swift` | `library/sections/folders/SoniqFoldersView.kt` | Directa | ComponentVariantID, FolderRow, FolderSummary, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, SongLibrary | Agrupa por proveedor y documento de origen e indica procedencia desconocida. | Implementado en alcance de etapa 4 |
| `Library/Sections/Folders/StandardFolderDetailView.swift` | `library/sections/folders/StandardFolderDetailView.kt` | Directa | ComponentVariantID, FolderSummary, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow | — | Pendiente |
| `Library/Sections/Folders/StandardFoldersView.swift` | `library/sections/folders/StandardFoldersView.kt` | Directa | ComponentVariantID, FolderRow, FolderSummary, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, SongLibrary | — | Pendiente |
| `Library/Sections/Genres/GenreDetailView.swift` | `library/sections/genres/GenreDetailView.kt` | Directa | ComponentVariantID, GenreSummary, MiniPlayer, PlayerTheme, PlayerViewModel, Song, SongLibrary, SoniqGenreDetailView, StandardGenreDetailView, ThemedPlayerView | — | Pendiente |
| `Library/Sections/Genres/GenresView.swift` | `library/sections/genres/GenresView.kt` | Directa | ComponentVariantID, GenreDetailView, GenreSummary, PlayerTheme, PlayerViewModel, SongLibrary, SoniqGenresView, StandardGenresView | — | Pendiente |
| `Library/Sections/Genres/SoniqGenreDetailView.swift` | `library/sections/genres/SoniqGenreDetailView.kt` | Directa | ComponentVariantID, GenreSummary, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow, SoniqFavoritesActions | — | Ampliado en 5.1 |
| `Library/Sections/Genres/SoniqGenresView.swift` | `library/sections/genres/SoniqGenresView.kt` | Directa | ComponentVariantID, GenreRow, GenreSummary, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, SongLibrary | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Genres/StandardGenreDetailView.swift` | `library/sections/genres/StandardGenreDetailView.kt` | Directa | ComponentVariantID, GenreSummary, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow | — | Pendiente |
| `Library/Sections/Genres/StandardGenresView.swift` | `library/sections/genres/StandardGenresView.kt` | Directa | ComponentVariantID, GenreRow, GenreSummary, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, SongLibrary | — | Pendiente |
| `Library/Sections/LibraryEmptySectionView.swift` | `library/sections/LibraryEmptySectionView.kt` | Directa | PlayerTheme | — | Implementado en alcance de etapa 1 |
| `Library/Sections/LocalProfileView.swift` | `library/sections/LocalProfileView.kt` | Directa | LibrarySection, LocalProfileStore, MiniPlayer, PlayerTheme, PlayerViewModel, ProfileEditorView, SongLibrary, SoniqProfileView, StandardProfileView, ThemedPlayerView, ThemePickerView, ThemeStore | Coordina perfil SONIQ, editor, temas, información y regreso a la biblioteca. | Implementado en 5.2 |
| `Library/Sections/Playlists/PlaylistDetailView.swift` | `library/sections/playlists/PlaylistDetailView.kt` | Directa | ComponentVariantID, MiniPlayer, PlayerTheme, PlayerViewModel, Playlist, PlaylistEditorView, Song, SongLibrary, SoniqPlaylistDetailView, StandardPlaylistDetailView, ThemedPlayerView | Detalle SONIQ y selector Compose de canciones. Variantes adicionales pendientes. | Implementado en alcance de etapa 4 |
| `Library/Sections/Playlists/PlaylistEditorView.swift` | `library/sections/playlists/PlaylistEditorView.kt` | Directa | ComponentVariantID, PlayerTheme, Playlist, SongLibrary, SoniqPlaylistEditorView, StandardPlaylistEditorView | Selector nativo de fotos, imagen privada y validación por grafemas. Variantes adicionales pendientes. | Implementado en alcance de etapa 4 |
| `Library/Sections/Playlists/PlaylistsView.swift` | `library/sections/playlists/PlaylistsView.kt` | Directa | ComponentVariantID, PlayerTheme, PlayerViewModel, Playlist, PlaylistDetailView, PlaylistEditorView, SongLibrary, SoniqPlaylistsView, StandardPlaylistsView | — | Pendiente |
| `Library/Sections/Playlists/SoniqPlaylistDetailView.swift` | `library/sections/playlists/SoniqPlaylistDetailView.kt` | Directa | ComponentVariantID, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, Playlist, Song, SongLibrary, SongRow, SoniqFavoritesActions, SoniqPlaylistArtwork | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Playlists/SoniqPlaylistEditorView.swift` | `library/sections/playlists/SoniqPlaylistEditorView.kt` | Directa | PlaylistCoverImage | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Playlists/SoniqPlaylistsView.swift` | `library/sections/playlists/SoniqPlaylistsView.kt` | Directa | ComponentVariantID, LibraryEmptySectionView, PlayerTheme, Playlist, PlaylistRow, SongLibrary | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Playlists/StandardPlaylistDetailView.swift` | `library/sections/playlists/StandardPlaylistDetailView.kt` | Directa | ComponentVariantID, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, Playlist, PlaylistCoverImage, Song, SongLibrary, SongRow | — | Pendiente |
| `Library/Sections/Playlists/StandardPlaylistEditorView.swift` | `library/sections/playlists/StandardPlaylistEditorView.kt` | Directa | PlaylistEditorCoverPreview | — | Pendiente |
| `Library/Sections/Playlists/StandardPlaylistsView.swift` | `library/sections/playlists/StandardPlaylistsView.kt` | Directa | ComponentVariantID, LibraryEmptySectionView, PlayerTheme, Playlist, PlaylistRow, SongLibrary | — | Pendiente |
| `Library/Sections/Profile/LocalProfileStore.swift` | `library/sections/profile/LocalProfileStore.kt` | Directa | — | Nombre y JPEG de 512 × 512 px. DataStore registra ambos valores en la misma edición. | Implementado en 5.2 |
| `Library/Sections/Profile/ProfileAvatar.swift` | `library/sections/profile/ProfileAvatar.kt` | Directa | PlayerTheme | Foto circular o silueta predeterminada con etiqueta accesible. | Implementado en 5.2 |
| `Library/Sections/Profile/ProfileEditorView.swift` | `library/sections/profile/ProfileEditorView.kt` | Directa | LocalProfileStore, PlayerTheme, ProfileAvatar | Edición con límite de grafemas, Photo Picker, vista previa centrada, sustitución y retirada. | Implementado en 5.2 |
| `Library/Sections/Profile/SoniqProfileView.swift` | `library/sections/profile/SoniqProfileView.kt` | Directa | LocalProfileStore, PlayerTheme, ProfileAvatar | Estadísticas y accesos reales desde CatalogSnapshot, avatar y navegación SONIQ. | Implementado en 5.2 |
| `Library/Sections/Profile/StandardProfileView.swift` | `library/sections/profile/StandardProfileView.kt` | Directa | LocalProfileStore, PlayerTheme, ProfileAvatar | — | Pendiente |
| `Library/Sections/Songs/SongsView.swift` | `library/sections/songs/SongsView.kt` | Directa | ComponentVariantID, PlayerTheme, PlayerViewModel, SongLibrary, SoniqSongsView, StandardSongsView | — | Recuperado en 6.1 B.1 · variantes operativas pendientes |
| `Library/Sections/Songs/SoniqCollectionHeading.swift` | `library/sections/songs/SoniqCollectionHeading.kt` | Directa | — | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Songs/SoniqLibraryStatsCard.swift` | `library/sections/songs/SoniqLibraryStatsCard.kt` | Directa | Song | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Songs/SoniqSongSearchField.swift` | `library/sections/songs/SoniqSongSearchField.kt` | Directa | — | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Songs/SoniqSongsView.swift` | `library/sections/songs/SoniqSongsView.kt` | Directa | ComponentVariantID, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow, SoniqCollectionHeading, SoniqLibraryStatsCard, SoniqSongSearchField | — | Implementado en alcance de etapa 4 |
| `Library/Sections/Songs/StandardSongsView.swift` | `library/sections/songs/StandardSongsView.kt` | Directa | ComponentVariantID, LibraryEmptySectionView, PlayerTheme, PlayerViewModel, Song, SongLibrary, SongRow | — | Pendiente |

### Reproducción

| Archivo Swift | Archivo Kotlin | Tipo | Referencias internas en Swift | Adaptación particular | Estado de implementación |
|---|---|---|---|---|---|
| `Player/AirPlayRoutePicker.swift` | — | Excluida | — | AVRoutePickerView y receptores AirPlay son específicos de iOS. Las salidas disponibles en Android van por platform/media/AudioOutputAction.kt. | Fuera de alcance |
| `Player/AudioPlayerService.swift` | `player/AudioPlayerService.kt` | Parcial | — | El equivalente Android es el MediaSessionService. Recibe las reglas de cola y transporte que iOS coloca en PlayerViewModel y cierra la sesión al quitar la tarea de Recientes. Android2 restaura la pista en pausa desde la posición guardada. Swift restaura pista y contexto desde el inicio. | Implementado en alcance de etapa 4 |
| `Player/NowPlayingController.swift` | `player/NowPlayingController.kt` | Parcial | PlayerViewModel, Song | Construye y configura la única sesión por encargo del servicio. Publica metadatos y conecta los comandos externos con el mismo transporte. Android dibuja los controles. | Implementado en alcance de etapa 4 |
| `Player/PlaybackProgressSlider.swift` | `player/PlaybackProgressSlider.kt` | Directa | — | — | Etapa 3 · implementado en SONIQ |
| `Player/PlayerView.swift` | `player/PlayerView.kt` | Directa | AirPlayRoutePicker, EmbeddedArtworkView, PlaybackProgressSlider, PlayerTheme, PlayerViewModel, SongLibrary, ThemeArtworkView | — | Etapa 3 · base estándar; validación visual de temas en etapa 5 |
| `Player/PlayerViewModel.swift` | `player/PlayerViewModel.kt` | Parcial | AudioPlayerService, NowPlayingController, Song, SongLibrary | Delega la selección contextual al servicio. El catálogo aplica el cambio de favorito. | Implementado en alcance de etapa 4 |
| `Player/Soniq/SoniqPlayerArtwork.swift` | `player/soniq/SoniqPlayerArtwork.kt` | Directa | EmbeddedArtworkView, Song | — | Etapa 3 · implementado en SONIQ |
| `Player/Soniq/SoniqPlayerHeader.swift` | `player/soniq/SoniqPlayerHeader.kt` | Directa | PlayerTheme | — | Implementado en alcance de etapa 4 |
| `Player/Soniq/SoniqPlayerView.swift` | `player/soniq/SoniqPlayerView.kt` | Directa | AirPlayRoutePicker, PlaybackProgressSlider, PlayerTheme, PlayerViewModel, SoniqPlayerArtwork, SoniqPlayerHeader, SoniqQueueCard, SoniqQueueView, SoniqTransportControls | El corazón observa la misma pista de Room que el catálogo y Favoritos. | Implementado en alcance de etapa 4 |
| `Player/Soniq/SoniqQueueCard.swift` | `player/soniq/SoniqQueueCard.kt` | Directa | — | — | Etapa 3 · implementado en SONIQ |
| `Player/Soniq/SoniqQueueView.swift` | `player/soniq/SoniqQueueView.kt` | Directa | EmbeddedArtworkView, PlayerTheme, PlayerViewModel, Song, SongRow, SoniqChromeButtonStyle | El asa inicia el arrastre en el contenedor de Compose y confirma el movimiento entre IDs en AudioPlayerService. | Ajustado en etapa 3.1 |
| `Player/Soniq/SoniqTransportControls.swift` | `player/soniq/SoniqTransportControls.kt` | Directa | PlayerTheme, PlayerViewModel | — | Etapa 3 · implementado en SONIQ |
| `Player/ThemedPlayerView.swift` | `player/ThemedPlayerView.kt` | Directa | ComponentVariantID, PlayerTheme, PlayerView, PlayerViewModel, SoniqPlayerView | — | Implementado en alcance de etapa 4 |

### Temas

| Archivo Swift | Archivo Kotlin | Tipo | Referencias internas en Swift | Adaptación particular | Estado de implementación |
|---|---|---|---|---|---|
| `Themes/LibraryComponent.swift` | `themes/LibraryComponent.kt` | Directa | — | El registro de playerScreen identifica las dos variantes ilustrativas. | Vigente en 5.3 |
| `Themes/PlayerTheme.swift` | `themes/PlayerTheme.kt` | Directa | ComponentVariantID, LibraryComponent | Paletas originales, disposiciones inmersiva/compacta y radios de portada para las muestras. | Vigente en 5.3 |
| `Themes/ThemeArtworkView.swift` | `themes/ThemeArtworkView.kt` | Directa | PlayerTheme | Miniaturas compartidas y portadas de muestra. Neón reutiliza NeonSunset y Aurora la onda sobre gradiente. | Vigente en 5.3 |
| `Themes/ThemePickerView.swift` | `themes/ThemePickerView.kt` | Directa | PlayerTheme, ThemeArtworkView, ThemeStore | Selector SONIQ y navegación hacia dos demostraciones en la misma hoja, con retorno y desplazamiento guardados. | Vigente en 5.3 |
| `Themes/ThemeStore.swift` | `themes/ThemeStore.kt` | Directa | ComponentVariantID, LibraryComponent, PlayerTheme, PlayerThemeID | SONIQ conserva el registro de preferencia y las únicas opciones operativas. | Vigente en 5.3 |

## Correspondencias y auxiliares incorporados en 5.1

| Kotlin | Swift de referencia | Razón |
|---|---|---|
| `library/SongDocumentImporter.kt` | `SongLibrary.importSongs`, `resolveSourceURL` | Comparte validación, identidad, etiquetas y recuperación entre archivo individual y árbol. |
| `library/FolderImportCoordinator.kt` | `SongLibrary.chooseMusicFolder`, `scanMusicFolder` | Coordina raíz, recorrido y reintento con el mismo catálogo y los grants SAF. |
| `library/SoniqFolderImport.kt` | `LibraryView.swift`, `SoniqSettingsMenu.swift` | Aísla el selector SAF de árbol, progreso y resumen. |
| `platform/documents/AudioTreeAccess.kt` | `SongLibrary.scanMusicFolder` | Adapta IDs, proveedores y listado nativo de Android. |
| `platform/documents/SafGrants.kt`, `platform/storage/SafTreeDao.kt` | Bookmarks y exclusiones de `SongLibrary.swift` | Registra y conserva permisos compartidos, identidad de árbol y exclusiones en Room v5. |
| `library/sections/{genres,folders}/Soniq*DetailView.kt` | `SoniqGenreDetailView.swift`, `SoniqFolderDetailView.swift` | Recibe de la ruta el orden compartido con las acciones de cabecera. |

[Validación y excepciones de la etapa 5.1](STAGE_5_1_REPORT.md).


## Corrección 5.1.1

| Kotlin | Referencia Swift y responsabilidad |
|---|---|
| `AudioPlayerService.kt`, `PlayerViewModel.kt`, `PlaybackQueue.kt`, `SoniqPreferences.kt` | `AudioPlayerService.swift` y `PlayerViewModel.swift`. Android corrige el salto aleatorio por pista del comportamiento anterior y persiste una secuencia visible con Media3. `PlaybackQueue` es auxiliar sin motor propio. |
| `SoniqQueueView.kt`, `SoniqQueueCard.kt` | Equivalentes homónimos. La UI consume la secuencia efectiva publicada por el servicio y conserva el arrastre por UUID. |
| `SoniqAppHeader.kt`, `SoniqSettingsMenu.kt`, `LibraryView.kt` | `SoniqAppHeader.swift`, `SoniqSettingsMenu.swift` y `LibraryView.swift`. La navegación Android comparte la altura Swift de la fila principal y adapta Atrás a su pila. Canciones comparte el comando de Aleatorio con los detalles. |
| `SoniqPlayerHeader.kt`, `SoniqTransportControls.kt`, `SoniqMiniPlayer.kt` | `SoniqTransportControls.swift`, `SoniqMiniPlayer.swift` y los estilos circulares Swift. El estado deshabilitado comparte un tratamiento circular y semántico. |
| `MediaStoreAudioAccess.kt`, `DeviceMusicDiscovery.kt`, `MediaCatalogReconciler.kt`, `MediaCatalogDao.kt`, `SoniqDeviceMusicPermission.kt` | Adaptación funcional exclusiva de Android. `SongLibrary.swift` es referencia para el catálogo y la ingesta. El observador Android sincroniza rutas del mismo catálogo mediante Room y el lector común. |

[Contrato y resultados](STAGE_5_1_1_REPORT.md).

## Corrección 5.2

| Kotlin | Swift o adaptación |
|---|---|
| `platform/media/ProfilePhotoAccess.kt` | Adapta la selección y el recorte de `ProfileEditorView.swift` y `LocalProfileStore.swift`. Lee URIs del selector Android, aplica EXIF y entrega un bitmap acotado. |
| `platform/ui/SoniqPageSheet.kt` | Presentación de las hojas SwiftUI de perfil, Temas y Ecualizador mediante un diálogo Compose, con cierre y tratamiento de insets del teclado. |
| `platform/storage/SoniqPreferences.kt` y `platform/AppContainer.kt` | Guardan claves en una instancia DataStore y comparten un store local en el proceso. Sustituyen la composición de `UserDefaults` de iOS. |
| `LibraryView.kt` y `SoniqAppHeader.kt` | Comparten la geometría de 80 dp entre biblioteca y perfil. El perfil conserva el minirreproductor de la sesión existente. |
| `SoniqSettingsMenu.kt` y `SoniqPlayerHeader.kt` | Menú equivalente con extensiones SAF y MediaStore. La segunda ruta añade símbolos a la galería de iconos existente. |
| `theme_soniq_orbit.jpg` y `theme_neon_sunset.jpg` | Miniaturas de `SoniqOrbit.imageset` y `NeonSunset.imageset`. Aurora conserva el símbolo de onda de Swift. |

[Informe 5.2](STAGE_5_2_REPORT.md) · [Evidencia por criterio](PENDING_TASKS.md#seguimiento-de-la-etapa-52).

## Etapa 5.3

| Android | Swift y alcance |
|---|---|
| `themes/ThemePickerView.kt` y `ThemeStore.kt` | `Themes/ThemePickerView.swift` y `ThemeStore.swift`. El selector abre muestras locales y mantiene el contrato operativo de SONIQ. |
| `themes/PlayerTheme.kt`, `LibraryComponent.kt` y `ThemeArtworkView.kt` | Archivos homónimos de `Themes/`. Solo `playerScreen` se registra como muestra para Neón y Aurora. La portada y los tokens se reutilizan entre ficha y muestra. |
| `themes/ThemePreviewView.kt` y `platform/ui/SoniqPageSheet.kt` | Auxiliares Android que presentan un extracto estático de `Player/PlayerView.swift` dentro de la hoja de temas. `PlayerView.kt` conserva su ubicación como base estándar diferida. |
| `theme_neon_sunset_preview.jpg` | Derivación de 768 × 768 px de `NeonSunset.imageset`, usada en la muestra. Aurora reproduce la onda sobre su gradiente. |
| `SoniqNavigationTest.kt` y `LocalProfileStoreTest.kt` | Verifican navegación, accesibilidad semántica, reproducción y reinicio en Android. |

Los 35 Swift excluidos por alcance en 4.1 conservan esa clasificación. Incluyen cabeceras y navegación de Neón y Aurora, sus filas y tarjetas de canciones, álbumes, artistas, listas, géneros y carpetas, los minirreproductores alternos y las composiciones Standard. Los cuatro Kotlin de ese grupo ya presentes corresponden al reproductor estándar y a los tres archivos del minirreproductor alterno (dos contenedores y contenido compartido). La muestra de `PlayerView.swift` carece de responsabilidad de reproducción y se contabiliza como auxiliar de presentación. [Informe de etapa 5.3](STAGE_5_3_REPORT.md).

Cobertura estructural vigente de 5.3, **78/127 (61,4 %)** para el alcance original y **74/92 (80,4 %)** para el alcance reducido. El cálculo usa rutas existentes y conserva la tabla histórica como inventario de planificación. [Método y denominadores](IOS_ANDROID_PARITY_FINAL_AUDIT.md#recuento-estructural-en-53).


## Extensiones de 10.3

SongLibrary, LRCLyrics y LyricsView incorporan letras incrustadas y texto plano. EmbeddedLyricsReader.kt cubre etiquetas ID3 y MP4 como auxiliar Android. FLACMetadataReader.kt conserva su correspondencia y reutiliza los comentarios Vorbis. SongLyricsStore y Room conservan procedencia, supresión y UUID. El árbol iOS e6cdf0a permanece como referencia. [Matriz de 10.3](build/stage10.3/UPDATED_ARCHITECTURE_MATRIX.md).
