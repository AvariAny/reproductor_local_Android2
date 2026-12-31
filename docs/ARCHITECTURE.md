# Arquitectura

Android 12.7.0 · Referencia iOS `ReproductorLocal/ARCHITECTURE.md` en `09ae9902a148edb763c5a8b336520df69583cb14`. SHA-256 del documento de referencia con saltos LF `31febefeeef2146bd780549c4d267c5024c97a09fef9bacc5191f65ea711f233`.

La raíz de producción es `app/src/main/java/mx/musicalesdoris/soniq/`. Cada ruta se obtiene quitando ReproductorLocal/, pasando solo los paquetes a minúscula y cambiando Swift por Kotlin. MainActivity inicia la app y AudioOutputAction abre la ruta del sistema. Estas dos excepciones y las piezas de soporte están en [adaptaciones](PLATFORM_ADAPTATIONS.md).

```text
MainActivity → AppContainer → ContentView → LibraryView
├── AppHeader → menú del tema o acciones de detalle
├── LibrarySectionNavigation → HorizontalPager → secciones y detalle
├── LocalProfileView → edición / temas / almacenamiento / información
├── MiniPlayer → ThemedPlayerView → PlayerView o SoniqPlayerView
│   ├── SoniqQueueView → edición y repetición
│   └── LyricsView → LyricsModel
└── ErrorAlert → acuse sin desmontar la pantalla de origen

SAF / MediaStore → MusicImportService o MediaCatalogReconciler → Room
Room → SongLibrary → LibraryViewModel → LibraryQueries → Compose
Compose → PlayerViewModel → AudioPlaying → MediaSessionConnection
MediaSession → AudioPlayerService → ExoPlayer
               ├── PlaybackQueue → orden y contexto
               ├── PlaybackSessionCoordinator → DataStore
               └── NowPlayingController → sesión externa y arte
```


## Temas

PlayerThemeID identifica la experiencia completa. ThemeStore observa selectedPlayerTheme en DataStore. El primer arranque Android usa SONIQ, el iPhone usa Neon. Una selección válida prevalece. La vista elige por theme.id, sin otra tabla de componentes. Los tokens y la geometría viven en PlayerTheme y las vistas previas en ThemePickerView. Añadir un tema requiere revisar todas las ramas de presentación, mantener los ID previos y actualizar la matriz.

## Secciones de la biblioteca y temas completos

LibraryView mantiene la sección y el detalle por ID al entrar y volver de Perfil. AppHeader y la navegación quedan fuera de las listas. Cada pantalla elige Soniq o Standard. Dentro de Standard, Neon y Aurora tienen cabeceras, filas, barras y minirreproductores propios. El ancho útil, la visibilidad del teclado y los insets determinan el espacio de la lista. Deslizar horizontalmente cambia de sección salvo mientras se escribe. El mini permanece anclado y abre la misma hoja por toque o arrastre.

Canciones busca por título en el índice compartido con Favoritos Standard. La clave NFKD se construye una vez por catálogo y compara coincidencias parciales, sin modificar la identidad de cada pista. Favoritos ordena por fecha de favorito. Listas conserva membresía y posición. Álbumes identifica título y artista, con portada propia o de otro miembro. Artistas mantiene los álbumes de SONIQ y ofrece además canciones individuales en Standard. Géneros conserva Desconocido. Carpetas usa la clave de origen sin depender del texto visible. Cada destino de reproducción entrega UUID, colección, orden y contexto.

El menú SONIQ ofrece Perfil, Ecualizador e Importar. Neon y Aurora ofrecen Reproductor, Perfil, Temas e Importar. En esos dos temas se accede al ecualizador desde Perfil. El editor local permite cambiar el nombre, sustituir la foto o retirarla. ErrorAlert presenta los fallos pendientes sobre el destino activo. Una validación propia del editor permanece junto a la operación.

## Cola, sesión y recuperación

PlayerViewModel emite comandos. Una sola instancia de AudioPlayerService conserva la cola mientras la pantalla se recrea. El modo real se aplica a PlaybackQueue, que proyecta su valor a MediaSession. ExoPlayer recibe una sola pista y no repite de forma independiente. Media3 mantiene la intención durante una pérdida transitoria de foco. La fase de interrupción se observa por MediaSession y la pausa explícita cancela la reanudación. El reloj de posición llega a los controles temporales y a las letras. Las pantallas de transporte y biblioteca observan una proyección sin reloj.

El orden activo conserva una secuencia original y los UUID temporalmente inaccesibles. Repetir una pista actúa sobre fin natural. Repetir todo vuelve al inicio o baraja el orden evitando iniciar por la anterior cuando hay alternativas. Limpiar siguientes quita la vuelta completa. Un avance de recuperación descarta una pista de la sesión. Una pausa, una orden posterior o una supresión de audio impiden que el fallo inicie reproducción por su cuenta.

El coordinador espera la última escritura, lee posición y orden juntos y contrasta el UUID con todas las filas Room. Una espera no persiste una cola provisional. Un UUID que nunca reaparece queda pendiente de selección explícita. Tras observar una fila, su eliminación sí permite sustituirla. La posición se valida contra la duración del motor. Retirar de Recientes guarda y libera la sesión. Véase [reproducción](AUDIO_PLAYBACK.md).

## Mantenimiento de la biblioteca

SongLibrary comparte el bloqueo de mutaciones SAF con los importadores y la inspección de portadas. El diálogo de Almacenamiento confirma únicamente las portadas candidatas medidas y el borrado comprueba de nuevo las referencias de Room y sesión. La identidad se resuelve antes de insertar. LibraryImport conserva el orden de URI y clasifica resultados. La proyección de Room genera índices por UUID, álbum, artista, carpeta y género fuera del hilo de interfaz. SnapshotWriter ordena ediciones sin persistir otro catálogo. Las transacciones de Room protegen las relaciones y las escrituras de preferencias usan DataStore.

### Reglas que deben conservarse

- Mantener la referencia Swift sin escrituras y validar los cambios con [mantenimiento](MAINTENANCE.md).
- Preservar UUID, alias, permisos, letra manual, compensación, favoritos y listas durante pérdida de acceso. El audio original no se altera.
- Respetar las ediciones durante reescaneos. Una cancelación conserva los elementos ya confirmados. No sustituir datos fallidos por un catálogo vacío.
- Proteger el arte utilizado antes de limpiar, ajustar decodificación al destino y mantener portada externa de calidad.
- Evitar invalidar la biblioteca con el reloj. Las filas de cola y biblioteca se crean de forma diferida.
- Revisar el [modelo](DATA_MODELS.md), el [contrato](FUNCTIONAL_CONTRACT.md) y la [matriz](PARITY_MATRIX.md) al cambiar un flujo. Las pruebas físicas requieren autorización del propietario.

## Árbol de producción

```text
├── ContentView.kt
├── MainActivity.kt
├── library/
│   ├── DeviceMusicDiscovery.kt
│   ├── LibraryView.kt
│   ├── LibraryViewModel.kt
│   ├── MediaCatalogReconciler.kt
│   ├── SongLibrary.kt
│   ├── SoniqDeviceMusicPermission.kt
│   ├── SoniqFolderImport.kt
│   ├── cache/
│   │   └── ArtworkCache.kt
│   ├── components/
│   │   ├── ErrorAlert.kt
│   │   ├── album/
│   │   │   ├── AlbumCard.kt
│   │   │   ├── AlbumCoverImage.kt
│   │   │   ├── AuroraAlbumCard.kt
│   │   │   ├── EmbeddedArtworkView.kt
│   │   │   ├── NeonAlbumCard.kt
│   │   │   ├── SoniqAlbumArtwork.kt
│   │   │   └── SoniqAlbumCard.kt
│   │   ├── artist/
│   │   │   ├── ArtistAvatar.kt
│   │   │   ├── ArtistRow.kt
│   │   │   ├── AuroraArtistRow.kt
│   │   │   ├── NeonArtistRow.kt
│   │   │   └── SoniqArtistRow.kt
│   │   ├── folder/
│   │   │   ├── AuroraFolderRow.kt
│   │   │   ├── FolderRow.kt
│   │   │   ├── NeonFolderRow.kt
│   │   │   └── SoniqFolderRow.kt
│   │   ├── genre/
│   │   │   ├── AuroraGenreRow.kt
│   │   │   ├── GenreRow.kt
│   │   │   ├── NeonGenreRow.kt
│   │   │   └── SoniqGenreRow.kt
│   │   ├── header/
│   │   │   ├── AppHeader.kt
│   │   │   ├── AuroraAppHeader.kt
│   │   │   ├── LibraryHeaderMenu.kt
│   │   │   ├── NeonAppHeader.kt
│   │   │   ├── SoniqAppHeader.kt
│   │   │   └── SoniqSettingsMenu.kt
│   │   ├── miniplayer/
│   │   │   ├── AuroraMiniPlayer.kt
│   │   │   ├── MiniPlayer.kt
│   │   │   ├── MiniPlayerContent.kt
│   │   │   ├── NeonMiniPlayer.kt
│   │   │   └── SoniqMiniPlayer.kt
│   │   ├── navigation/
│   │   │   ├── AuroraSectionNavigation.kt
│   │   │   ├── LibrarySectionNavigation.kt
│   │   │   ├── NeonSectionNavigation.kt
│   │   │   └── SoniqSectionNavigation.kt
│   │   ├── playlist/
│   │   │   ├── AuroraPlaylistRow.kt
│   │   │   ├── NeonPlaylistRow.kt
│   │   │   ├── PlaylistCoverImage.kt
│   │   │   ├── PlaylistRow.kt
│   │   │   ├── SoniqPlaylistArtwork.kt
│   │   │   └── SoniqPlaylistRow.kt
│   │   └── song/
│   │       ├── AuroraSongRow.kt
│   │       ├── NeonSongRow.kt
│   │       ├── SongRow.kt
│   │       ├── SongRowActions.kt
│   │       ├── SoniqSongArtwork.kt
│   │       └── SoniqSongRow.kt
│   ├── models/
│   │   ├── DurationText.kt
│   │   ├── ImportModels.kt
│   │   ├── LibraryAvailability.kt
│   │   ├── LibraryErrors.kt
│   │   ├── LibraryModels.kt
│   │   └── Song.kt
│   ├── persistence/
│   │   ├── ArtworkStore.kt
│   │   ├── CatalogRepository.kt
│   │   ├── LibraryMigration.kt
│   │   ├── LibraryPersistence.kt
│   │   ├── PlaylistRepository.kt
│   │   └── SnapshotWriter.kt
│   ├── queries/
│   │   └── LibraryQueries.kt
│   ├── sections/
│   │   ├── EqualizerInfoView.kt
│   │   ├── LibraryCollectionContent.kt
│   │   ├── LibraryEmptySectionView.kt
│   │   ├── LibraryStorageView.kt
│   │   ├── LocalProfileView.kt
│   │   ├── albums/
│   │   │   ├── AlbumDetailView.kt
│   │   │   ├── AlbumsView.kt
│   │   │   ├── SoniqAlbumDetailView.kt
│   │   │   ├── SoniqAlbumsView.kt
│   │   │   ├── StandardAlbumDetailView.kt
│   │   │   └── StandardAlbumsView.kt
│   │   ├── artists/
│   │   │   ├── ArtistDetailView.kt
│   │   │   ├── ArtistsView.kt
│   │   │   ├── SoniqArtistDetailView.kt
│   │   │   ├── SoniqArtistsView.kt
│   │   │   ├── StandardArtistDetailView.kt
│   │   │   └── StandardArtistsView.kt
│   │   ├── favorites/
│   │   │   ├── FavoritesView.kt
│   │   │   ├── SoniqFavoritesActions.kt
│   │   │   ├── SoniqFavoritesCover.kt
│   │   │   ├── SoniqFavoritesHeading.kt
│   │   │   ├── SoniqFavoritesHero.kt
│   │   │   ├── SoniqFavoritesView.kt
│   │   │   └── StandardFavoritesView.kt
│   │   ├── folders/
│   │   │   ├── FolderDetailView.kt
│   │   │   ├── FoldersView.kt
│   │   │   ├── SoniqFolderDetailView.kt
│   │   │   ├── SoniqFoldersView.kt
│   │   │   ├── StandardFolderDetailView.kt
│   │   │   └── StandardFoldersView.kt
│   │   ├── genres/
│   │   │   ├── GenreDetailView.kt
│   │   │   ├── GenresView.kt
│   │   │   ├── SoniqGenreDetailView.kt
│   │   │   ├── SoniqGenresView.kt
│   │   │   ├── StandardGenreDetailView.kt
│   │   │   └── StandardGenresView.kt
│   │   ├── playlists/
│   │   │   ├── PlaylistDetailView.kt
│   │   │   ├── PlaylistEditorView.kt
│   │   │   ├── PlaylistsView.kt
│   │   │   ├── SoniqPlaylistDetailView.kt
│   │   │   ├── SoniqPlaylistEditorView.kt
│   │   │   ├── SoniqPlaylistsView.kt
│   │   │   ├── StandardPlaylistDetailView.kt
│   │   │   ├── StandardPlaylistEditorView.kt
│   │   │   └── StandardPlaylistsView.kt
│   │   ├── profile/
│   │   │   ├── LocalProfileStore.kt
│   │   │   ├── ProfileAvatar.kt
│   │   │   ├── ProfileEditorView.kt
│   │   │   ├── SoniqProfileView.kt
│   │   │   └── StandardProfileView.kt
│   │   └── songs/
│   │       ├── SongsView.kt
│   │       ├── SoniqCollectionHeading.kt
│   │       ├── SoniqLibraryStatsCard.kt
│   │       ├── SoniqSongSearchField.kt
│   │       ├── SoniqSongsView.kt
│   │       └── StandardSongsView.kt
│   └── services/
│       ├── EmbeddedLyricsReader.kt
│       ├── FLACMetadataReader.kt
│       ├── FileAccessService.kt
│       ├── LibraryImport.kt
│       ├── LibraryStorage.kt
│       ├── LyricsService.kt
│       ├── MetadataReader.kt
│       ├── MusicFolderService.kt
│       ├── MusicImportService.kt
│       ├── PlaylistService.kt
│       └── SongNameParser.kt
├── platform/
│   ├── AppContainer.kt
│   ├── documents/
│   │   ├── AudioTreeAccess.kt
│   │   └── SafGrants.kt
│   ├── media/
│   │   ├── AudioOutputAction.kt
│   │   ├── AudioOutputMonitor.kt
│   │   ├── MediaSessionConnection.kt
│   │   ├── MediaStoreAudioAccess.kt
│   │   └── ProfilePhotoAccess.kt
│   ├── storage/
│   │   ├── CatalogDao.kt
│   │   ├── CatalogEntities.kt
│   │   ├── LyricsDao.kt
│   │   ├── MediaCatalogDao.kt
│   │   ├── PlaylistDao.kt
│   │   ├── SafTreeDao.kt
│   │   ├── SoniqDatabase.kt
│   │   └── SoniqPreferences.kt
│   └── ui/
│       ├── PlayerVerticalDrag.kt
│       ├── SoniqClickable.kt
│       ├── SoniqLibraryControls.kt
│       ├── SoniqPageSheet.kt
│       ├── SoniqTitleMarquee.kt
│       └── SoniqUiTags.kt
├── player/
│   ├── PlayerViewModel.kt
│   ├── audio/
│   │   ├── AudioPlayerService.kt
│   │   ├── AudioPlaying.kt
│   │   ├── NowPlayingController.kt
│   │   ├── PlaybackProgress.kt
│   │   └── PlaybackState.kt
│   ├── lyrics/
│   │   ├── LRCLyrics.kt
│   │   ├── LyricsModel.kt
│   │   └── LyricsView.kt
│   ├── queue/
│   │   └── PlaybackQueue.kt
│   ├── session/
│   │   ├── PlaybackSession.kt
│   │   └── PlaybackSessionCoordinator.kt
│   └── views/
│       ├── PlaybackLabels.kt
│       ├── PlaybackProgressSlider.kt
│       ├── PlayerView.kt
│       ├── ThemedPlayerView.kt
│       └── soniq/
│           ├── SoniqPlayerArtwork.kt
│           ├── SoniqPlayerHeader.kt
│           ├── SoniqPlayerView.kt
│           ├── SoniqQueueCard.kt
│           ├── SoniqQueueView.kt
│           └── SoniqTransportControls.kt
└── themes/
    ├── PlayerTheme.kt
    ├── ThemeArtworkView.kt
    ├── ThemePickerView.kt
    ├── ThemePreviewView.kt
    └── ThemeStore.kt
```


## Responsabilidades por archivo

| Ruta Kotlin relativa | Responsabilidad |
| --- | --- |
| `ContentView.kt` | Aplica colores de sistema, inyecta tema y compone LibraryView, que hospeda las alertas. |
| `library/cache/ArtworkCache.kt` | Adapta el tamaño de decodificación y reutiliza portadas. Caché de imágenes acotada con objetos de imagen nativos |
| `library/components/album/AlbumCard.kt` | Selecciona tarjeta de álbum por variante. |
| `library/components/album/AlbumCoverImage.kt` | Recorta imagen para tarjeta de álbum. |
| `library/components/album/AuroraAlbumCard.kt` | Compone tarjeta de álbum para Aurora. |
| `library/components/album/EmbeddedArtworkView.kt` | Resuelve y presenta carátula local en múltiples tamaños. Swift usa variantes por destino y Android solicita borde de bitmap |
| `library/components/album/NeonAlbumCard.kt` | Compone tarjeta de álbum para Neon. |
| `library/components/album/SoniqAlbumArtwork.kt` | Compone AlbumArtwork para Soniq. |
| `library/components/album/SoniqAlbumCard.kt` | Tarjetas y portadas con límites de texto. Diferencias de espaciado y legibilidad pendientes de cotejo visual. |
| `library/components/artist/ArtistAvatar.kt` | Presenta portada o iniciales del artista. |
| `library/components/artist/ArtistRow.kt` | Selecciona fila de artista. |
| `library/components/artist/AuroraArtistRow.kt` | Compone fila de artista para Aurora. |
| `library/components/artist/NeonArtistRow.kt` | Compone fila de artista para Neon. |
| `library/components/artist/SoniqArtistRow.kt` | Compone fila de artista para Soniq. |
| `library/components/ErrorAlert.kt` | Diálogo modal con acuse explícito. LibraryView arbitra mensajes y conserva el destino Compose. |
| `library/components/folder/AuroraFolderRow.kt` | Compone fila de carpeta para Aurora. |
| `library/components/folder/FolderRow.kt` | Despacha fila de carpeta y sus acciones. |
| `library/components/folder/NeonFolderRow.kt` | Compone fila de carpeta para Neon. |
| `library/components/folder/SoniqFolderRow.kt` | Compone fila de carpeta para Soniq. |
| `library/components/genre/AuroraGenreRow.kt` | Compone fila de género para Aurora. |
| `library/components/genre/GenreRow.kt` | Despacha fila y acciones de género. |
| `library/components/genre/NeonGenreRow.kt` | Compone fila de género para Neon. |
| `library/components/genre/SoniqGenreRow.kt` | Compone fila de género para Soniq. |
| `library/components/header/AppHeader.kt` | Despacha la cabecera por variante. El encabezado pasa tres acciones al menú de cada variante |
| `library/components/header/AuroraAppHeader.kt` | Compone cabecera para Aurora. |
| `library/components/header/LibraryHeaderMenu.kt` | Menú emergente y cierre antes de la acción. SoniqSettingsMenu ofrece las opciones por tema. |
| `library/components/header/NeonAppHeader.kt` | Compone cabecera para Neon. |
| `library/components/header/SoniqAppHeader.kt` | Compone cabecera para Soniq. |
| `library/components/header/SoniqSettingsMenu.kt` | Tres accesos compartidos. Android Importar audio abre administración SAF. Swift abre selector y muestra gestión de carpeta en la biblioteca. |
| `library/components/miniplayer/AuroraMiniPlayer.kt` | Compone minirreproductor para Aurora. |
| `library/components/miniplayer/MiniPlayer.kt` | Despacha el minirreproductor por tema. |
| `library/components/miniplayer/MiniPlayerContent.kt` | Comparte presentación y transporte de variantes compactas. Consume el progreso de la autoridad activa |
| `library/components/miniplayer/NeonMiniPlayer.kt` | Compone minirreproductor para Neon. |
| `library/components/miniplayer/SoniqMiniPlayer.kt` | Presenta panel digital, progreso y transporte compacto. 77 pt de base en iOS y mínimo de 77 dp en Compose. Comprobar expansión |
| `library/components/navigation/AuroraSectionNavigation.kt` | Compone selector de sección para Aurora. |
| `library/components/navigation/LibrarySectionNavigation.kt` | Escoge directamente una de tres barras por PlayerThemeID. |
| `library/components/navigation/NeonSectionNavigation.kt` | Compone selector de sección para Neon. |
| `library/components/navigation/SoniqSectionNavigation.kt` | Compone selector de sección para Soniq. |
| `library/components/playlist/AuroraPlaylistRow.kt` | Compone fila de lista para Aurora. |
| `library/components/playlist/NeonPlaylistRow.kt` | Compone fila de lista para Neon. |
| `library/components/playlist/PlaylistCoverImage.kt` | Presenta carátula local de lista. |
| `library/components/playlist/PlaylistRow.kt` | Despacha fila de lista por variante. |
| `library/components/playlist/SoniqPlaylistArtwork.kt` | Compone PlaylistArtwork para Soniq. |
| `library/components/playlist/SoniqPlaylistRow.kt` | Compone fila de lista para Soniq. |
| `library/components/song/AuroraSongRow.kt` | Compone fila de canción para Aurora. |
| `library/components/song/NeonSongRow.kt` | Compone fila de canción para Neon. |
| `library/components/song/SongRow.kt` | Despacha fila de pista en secciones y detalles. |
| `library/components/song/SongRowActions.kt` | Presenta acciones contextuales de pista. |
| `library/components/song/SoniqSongArtwork.kt` | Muestra formato e imagen. Android conserva distintivo compacto de la entrega 10.3 y Swift el propio. |
| `library/components/song/SoniqSongRow.kt` | Compone fila de canción para Soniq. |
| `library/LibraryView.kt` | Siete secciones, guardado de detalle, búsqueda, perfil, hojas, mini anclado y errores. |
| `library/models/DurationText.kt` | Reloj, minutos, segundos y suma comprobada. Ausencias y desbordamiento devuelven duración desconocida. |
| `library/models/ImportModels.kt` | Declara sellos, entradas, resultados y progreso del importador. Tipos de lote y resultados. Document y Fingerprint siguen junto a ContentResolver |
| `library/models/LibraryAvailability.kt` | Calcula disponibilidad y tamaño por UUID y publica cambios. Swift calcula el diferencial de disponibilidad. Kotlin filtra la proyección reproducible y LibraryQueries suma bytes |
| `library/models/LibraryErrors.kt` | Centraliza conflicto de origen, acceso y errores de letras. Errores Swift y resultados tipados de importación y letras en Kotlin |
| `library/models/LibraryModels.kt` | Entidades y resúmenes de secciones. Resúmenes por sección. Kotlin proyecta colecciones y Swift resuelve miembros por ID |
| `library/models/Song.kt` | UUID y metadatos. iOS bookmark, fecha, segundos y sellos. Android URI, epoch, ms y estado de proveedor. |
| `library/persistence/ArtworkStore.kt` | Normaliza y escribe JPEG compartidos. JPEG y archivos privados. Android prepara también arte de MediaSession |
| `library/persistence/CatalogRepository.kt` | Carga y persiste catálogo, coordinando revisiones antes de reemplazar JSON. Atomicidad de JSON por revisión frente a Room y bloqueo de catálogo |
| `library/persistence/LibraryMigration.kt` | Migra una copia antigua sin rehacer identidades. Copia heredada en iOS y migraciones Room 1 a 8 en Android |
| `library/persistence/LibraryPersistence.kt` | Apertura y error inicial. Swift coordina dos JSON y reintenta revertir. Android aporta Room y sus transacciones. |
| `library/persistence/PlaylistRepository.kt` | Escritura de listas y membresías en DAO y gestión de las portadas privadas antes y después de la transacción. |
| `library/persistence/SnapshotWriter.kt` | Serializa mutaciones de usuario. La transacción DAO y la emisión Room son el límite durable. |
| `library/queries/LibraryQueries.kt` | Índices perezosos por catálogo. Android conserva grupo Desconocido y búsqueda plegada. Swift excluye género nulo y usa locale actual para grupos. |
| `library/sections/albums/AlbumDetailView.kt` | Coordina la presentación de AlbumDetail y despacha la variante o sus acciones. |
| `library/sections/albums/AlbumsView.kt` | Coordina la presentación de Albums y despacha la variante o sus acciones. |
| `library/sections/albums/SoniqAlbumDetailView.kt` | Ambos separan encabezado y pista. Android incluye ajuste 10.3.1 de título y artista. |
| `library/sections/albums/SoniqAlbumsView.kt` | Compone AlbumsView para Soniq. |
| `library/sections/albums/StandardAlbumDetailView.kt` | Presenta AlbumDetail en la variante compartida Standard. |
| `library/sections/albums/StandardAlbumsView.kt` | Presenta Albums en la variante compartida Standard. |
| `library/sections/artists/ArtistDetailView.kt` | Coordina la presentación de ArtistDetail y despacha la variante o sus acciones. |
| `library/sections/artists/ArtistsView.kt` | Coordina la presentación de Artists y despacha la variante o sus acciones. |
| `library/sections/artists/SoniqArtistDetailView.kt` | Presenta álbumes y acciones para reproducir artista. Álbumes y reproducción del artista incluso con discografía vacía |
| `library/sections/artists/SoniqArtistsView.kt` | Compone ArtistsView para Soniq. |
| `library/sections/artists/StandardArtistDetailView.kt` | Álbumes y canciones individuales con selección contextual en Neon y Aurora. |
| `library/sections/artists/StandardArtistsView.kt` | Presenta Artists en la variante compartida Standard. |
| `library/sections/EqualizerInfoView.kt` | Presenta información del ecualizador. |
| `library/sections/favorites/FavoritesView.kt` | Coordina la presentación de Favorites y despacha la variante o sus acciones. |
| `library/sections/favorites/SoniqFavoritesActions.kt` | Compone acciones de favoritos para Soniq. |
| `library/sections/favorites/SoniqFavoritesCover.kt` | Compone portada de favoritos para Soniq. |
| `library/sections/favorites/SoniqFavoritesHeading.kt` | Compone encabezado de favoritos para Soniq. |
| `library/sections/favorites/SoniqFavoritesHero.kt` | Compone resumen de favoritos para Soniq. |
| `library/sections/favorites/SoniqFavoritesView.kt` | Compone FavoritesView para Soniq. |
| `library/sections/favorites/StandardFavoritesView.kt` | Presenta Favorites en la variante compartida Standard. |
| `library/sections/folders/FolderDetailView.kt` | Coordina la presentación de FolderDetail y despacha la variante o sus acciones. |
| `library/sections/folders/FoldersView.kt` | Coordina la presentación de Folders y despacha la variante o sus acciones. |
| `library/sections/folders/SoniqFolderDetailView.kt` | Compone FolderDetailView para Soniq. |
| `library/sections/folders/SoniqFoldersView.kt` | Compone FoldersView para Soniq. |
| `library/sections/folders/StandardFolderDetailView.kt` | Presenta FolderDetail en la variante compartida Standard. |
| `library/sections/folders/StandardFoldersView.kt` | Presenta Folders en la variante compartida Standard. |
| `library/sections/genres/GenreDetailView.kt` | Coordina la presentación de GenreDetail y despacha la variante o sus acciones. |
| `library/sections/genres/GenresView.kt` | Coordina la presentación de Genres y despacha la variante o sus acciones. |
| `library/sections/genres/SoniqGenreDetailView.kt` | Compone GenreDetailView para Soniq. |
| `library/sections/genres/SoniqGenresView.kt` | Compone GenresView para Soniq. |
| `library/sections/genres/StandardGenreDetailView.kt` | Presenta GenreDetail en la variante compartida Standard. |
| `library/sections/genres/StandardGenresView.kt` | Presenta Genres en la variante compartida Standard. |
| `library/sections/LibraryEmptySectionView.kt` | Presenta ausencia de contenido de biblioteca. |
| `library/sections/LibraryStorageView.kt` | Desglose actualizable, confirmación de portadas elegibles y vaciado de RAM independiente. |
| `library/sections/LocalProfileView.kt` | Ambos conservan acceso al mini. Swift lo aloja en LocalProfileView con hojas propias. Android lo conserva como componente padre en LibraryWithAnchoredMiniPlayer. |
| `library/sections/playlists/PlaylistDetailView.kt` | Coordina la presentación de PlaylistDetail y despacha la variante o sus acciones. |
| `library/sections/playlists/PlaylistEditorView.kt` | Edición de nombre, descripción y portada. Pending status y ciclo modal con APIs nativas. |
| `library/sections/playlists/PlaylistsView.kt` | Coordina la presentación de Playlists y despacha la variante o sus acciones. |
| `library/sections/playlists/SoniqPlaylistDetailView.kt` | Compone PlaylistDetailView para Soniq. |
| `library/sections/playlists/SoniqPlaylistEditorView.kt` | Compone PlaylistEditorView para Soniq. |
| `library/sections/playlists/SoniqPlaylistsView.kt` | Compone PlaylistsView para Soniq. |
| `library/sections/playlists/StandardPlaylistDetailView.kt` | Presenta PlaylistDetail en la variante compartida Standard. |
| `library/sections/playlists/StandardPlaylistEditorView.kt` | Presenta PlaylistEditor en la variante compartida Standard. |
| `library/sections/playlists/StandardPlaylistsView.kt` | Presenta Playlists en la variante compartida Standard. |
| `library/sections/profile/LocalProfileStore.kt` | Persiste nombre y avatar locales. Archivo de avatar y nombre en preferencias nativas |
| `library/sections/profile/ProfileAvatar.kt` | Avatar local con reserva en ambas. Se usan adaptadores de imagen propios. |
| `library/sections/profile/ProfileEditorView.kt` | Ambos editan nombre y foto con selector nativo y reciben tema. Kotlin puede quitar avatar. Swift carga foto por tarea y presenta error local. |
| `library/sections/profile/SoniqProfileView.kt` | Perfil, nombre, avatar, estadísticas, acceso a temas, biblioteca y almacenamiento con mini común. |
| `library/sections/profile/StandardProfileView.kt` | Perfil común Neon y Aurora en ambas. Android incluye almacenamiento. Swift conserva mini en LocalProfileView. |
| `library/sections/songs/SongsView.kt` | Coordina la presentación de Songs y despacha la variante o sus acciones. |
| `library/sections/songs/SoniqCollectionHeading.kt` | Compone encabezado de colección para Soniq. |
| `library/sections/songs/SoniqLibraryStatsCard.kt` | Muestra conteo, tamaño y duración de la biblioteca. Bytes disponibles en iOS y total opcional de metadatos en Android |
| `library/sections/songs/SoniqSongSearchField.kt` | Compone campo de búsqueda para Soniq. |
| `library/sections/songs/SoniqSongsView.kt` | Conecta resumen, buscador, filas y estado vacío. La búsqueda pasa por LibraryQueries y preserva el orden del catálogo |
| `library/sections/songs/StandardSongsView.kt` | Presenta Songs en la variante compartida Standard. |
| `library/services/FLACMetadataReader.kt` | Ambos leen comentarios y etiquetas. Android aprovecha candidatos Vorbis de letras. Preservar. |
| `library/services/FileAccessService.kt` | Swift abre y libera bookmark. Android usa ContentResolver, acceso SAF, firma de contenido e identidad de origen. |
| `library/services/LibraryImport.kt` | Orden de URI únicas, clasificación por resultado y asociación LRC. MusicImportService realiza la lectura SAF. |
| `library/services/LibraryStorage.kt` | Mide Room, letras, portadas, avatar y preferencias sin contabilizar dos veces archivos privados. |
| `library/services/LyricsService.kt` | Swift guarda LRC UUID en disco y protege manual. Room admite procedencia incrustada, prioridad y supresión. Conservar extensión de Android. |
| `library/services/MetadataReader.kt` | AVFoundation y FLAC frente a MediaMetadataRetriever y FLAC. Letras incrustadas solo en Android. |
| `library/services/MusicFolderService.kt` | Swift usa bookmark y preferencias. Android persiste árbol, exclusiones y seguimiento de permisos con SAF. |
| `library/services/MusicImportService.kt` | Swift orquesta lotes y reintenta conflicto al persistir. Android comparte camino de lectura en archivos, árbol y conciliación con proveedores. |
| `library/services/PlaylistService.kt` | Título, descripción, sustitución de portada y candidatos de membresía. PlaylistDao comprueba las relaciones dentro de Room. |
| `library/services/SongNameParser.kt` | Resuelve título y artista desde metadatos y nombres. Resuelve títulos y artistas con reserva por nombre de archivo |
| `library/SongLibrary.kt` | Publica flujos confirmados y canaliza cambios por SnapshotWriter. Comparte la exclusión SAF con las importaciones. |
| `player/audio/AudioPlayerService.kt` | Único motor y MediaSession, foco, selección, restauración, recuperación y cierre en Recientes. |
| `player/audio/AudioPlaying.kt` | Unidad de control y estado observable de Swift. Kotlin ofrece contrato de transporte de MediaSession y posición precisa con ID. |
| `player/audio/NowPlayingController.kt` | Metadatos, portada externa, sesión, admisión de controladores y comandos de cola. |
| `player/audio/PlaybackProgress.kt` | Ambos usan posición del motor. Swift conserva ObservableObject acotado y DurationText. Kotlin usa un valor separado y proyección de biblioteca sin reloj. |
| `player/audio/PlaybackState.kt` | Intención de reproducción, fase efectiva con supresión y fin, error, reloj, orden, contexto y modos. |
| `player/lyrics/LRCLyrics.kt` | Ambos interpretan versos y palabras LRC. Android también representa texto plano y limita entradas. |
| `player/lyrics/LyricsModel.kt` | Offset, letra y reloj. Swift observa el UUID y fuentes LRC. Kotlin observa además procedencia y revisión para letras incrustadas. |
| `player/lyrics/LyricsView.kt` | Presenta letras, sincronización e importación manual. Lectura libre o sincronizada. Calibración solo con marcas |
| `player/PlayerViewModel.kt` | Coordina comandos, letras y reloj de UI. El servicio retiene sesión y cola al perder la Activity. |
| `player/queue/PlaybackQueue.kt` | Orden original y activo, próximo, anterior, aleatorio, edición, ciclos y descarte acotado de pistas fallidas. |
| `player/session/PlaybackSession.kt` | UUID, contexto, posición y orden. PendingRestore decide cuándo esperar, restaurar o reconocer una baja. |
| `player/session/PlaybackSessionCoordinator.kt` | Última escritura, codificación de modos compatible y posición en una edición DataStore. |
| `player/views/PlaybackLabels.kt` | Símbolos y acciones para pausa, carga, reintento, repetición y tiempo restante. |
| `player/views/PlaybackProgressSlider.kt` | Dibuja avance y aplica seek accesible. Seek sobre posición real, con gestos y unidades nativas |
| `player/views/PlayerView.kt` | Superficie Standard, salida, transporte y reloj local en Neon y Aurora. |
| `player/views/soniq/SoniqPlayerArtwork.kt` | Renderiza portada actual o arte del tema. Resolución de arte por caché nativa y reserva de tema |
| `player/views/soniq/SoniqPlayerHeader.kt` | Compone cabecera de reproductor para Soniq. |
| `player/views/soniq/SoniqPlayerView.kt` | Reproductor SONIQ, carátula y precarga adyacente, transporte, cola y letras. |
| `player/views/soniq/SoniqQueueCard.kt` | Compone entrada a la cola para Soniq. |
| `player/views/soniq/SoniqQueueView.kt` | Historial, actual, siguientes, reordenación, limpieza y modos. |
| `player/views/soniq/SoniqTransportControls.kt` | Anterior, intención, siguiente, aleatorio y acción de repetición. |
| `player/views/ThemedPlayerView.kt` | Elige SONIQ o Standard por tema en la hoja expandible. |
| `themes/PlayerTheme.kt` | Identificadores persistentes, paletas y geometría de los tres diseños. |
| `themes/ThemeArtworkView.kt` | Presenta arte decorativo de tema. |
| `themes/ThemePickerView.kt` | Muestra las tres vistas previas y actualiza ThemeStore con control de fallo. |
| `themes/ThemeStore.kt` | Carga y guarda el ID en DataStore. Predeterminado Android SONIQ. |
