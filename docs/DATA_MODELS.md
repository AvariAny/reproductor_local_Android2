# Modelos y contratos

| Dominio | Contratos Kotlin | Correspondencia y decisiones |
| --- | --- | --- |
| Canción | Song, CatalogEntities | UUID→String estable. URL y bookmark→Uri y concesión. Date→Long epoch ms. Duración opcional en segundos→Long? ms. Nombre, origen de etiquetas, número, portada, tamaño y disponibilidad. Favorito deriva de favoritedAt. |
| Álbum | LibraryModels, LibraryQueries | Título y artista plegados forman clave sin colisión por separador. Las canciones aportan cantidad, último ingreso y candidatos de arte. Pista antes de fecha. |
| Artista | LibraryModels, LibraryQueries | ID por nombre plegado, canciones y álbumes. Listas en memoria evitan segunda copia persistente de conteos. |
| Género | LibraryModels, LibraryQueries | Clave plegada y miembros. La etiqueta ausente añade Desconocido en Android. |
| Carpeta | LibraryModels, LibraryQueries | Ruta de origen→FolderSource con clave y etiqueta. No unir dos raíces por el nombre mostrado. |
| Lista | LibraryModels, PlaylistService, PlaylistDao | ID, título, descripción opcional, coverFileName, fechas y songIDs ordenados. Miembros por posición y clave compuesta. Resumen resuelve las pistas del índice. |
| Estado | PlaybackState, AudioPlaying, MediaSessionConnection | PlaybackPhase se deriva de Player. playWhenReady conserva la intención bajo supresión temporal. Media3 administra los cambios de foco y recuperación. Desconexión y error de comando tienen campos independientes. |
| Cola | PlaybackQueue | IDs String, orden original, orden activo y firmas de secuencias. El booleano repeat se lee como ONE u OFF cuando falta repeatMode. |
| Sesión | PlaybackSession, PlaybackSessionCoordinator | Versión y revisión de archivos→edición atómica DataStore con selectedSongID, playbackPositionMs, playbackContextTitle y playbackQueue. Sin bandera de arranque automático. |
| Progreso | PlaybackProgress, PlaybackProgressSlider | Segundos Double→ms Long. Duración desconocida null, fracción Float acotada entre 0 y 1. El reloj no altera el catálogo. |
| Letra | LRCLyrics, LyricsModel, LyricsDao | Marcas por línea y palabra, sincronización y posición en ms en Android. Origen, revisión, fragmentos, texto plano y offset por UUID. La ruta se guarda por separado. |
| Perfil | LocalProfileStore, SoniqPreferences | Nombre y referencia de avatar privados. Avatar ausente, resolviéndose o listo. Android admite retirar la foto. |
| Tema | PlayerTheme, ThemeStore | ID estable soniq, neon o aurora. Color y CGFloat→Color, dp y sp. Predeterminado Android soniq. |
| Acceso | LibraryAvailability, FileAccessService, SafGrants | Referencia persistente y estado disponible son independientes. UUID intacto sin acceso. Solo una baja confirmada quita la relación. |
| Duración y etiquetas | DurationText, PlaybackLabels | Ausencia→guion, recálculo→Calculando…, suma segura y etiquetas según intención, error y próxima acción. |

Los valores calculados se derivan del catálogo publicado. La identidad persistente proviene de la fila original. Los campos desconocidos conservan null y las letras se relacionan por UUID. Véase [persistencia](PERSISTENCE.md).
