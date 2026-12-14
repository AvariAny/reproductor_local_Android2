# Informe de auditoría de Reproductor_Local_iOS

**Referencia ·** Reproductor_Local_iOS, commit `35552f75e306ffefc939609d7c697998f6716a61`. Auditoría estática en Windows. Se recorrieron 141 archivos del proyecto fuera de la base interna de Git. Se leyó completo [ARCHITECTURE.md de iOS](../Reproductor_Local_iOS/ReproductorLocal/ARCHITECTURE.md) y se contrastó con Swift, configuración y recursos. La auditoría de audio y visual en un dispositivo iOS queda pendiente. El [inventario Swift](IOS_ANDROID_PARITY.md#matriz-swiftkotlin) contiene las rutas y referencias.

## Inventario y dependencias

| Archivos | Hallazgo |
|---|---|
| 128 Swift | Entrada `MyApp`, raíz `ContentView`, biblioteca, reproductor, temas y componentes. SwiftUI presenta estado observable con Combine. Las fuentes de verdad son SongLibrary, PlayerViewModel, AudioPlayerService y ThemeStore. LocalProfileStore se crea en la pantalla de perfil. |
| `ReproductorLocal.xcodeproj/project.pbxproj` y `project.xcworkspace/contents.xcworkspacedata` | Un target de aplicación con grupo de archivos sincronizado, iOS mínimo 17, ajustes de compilación Swift 5 y aislamiento por defecto MainActor en el target. Workspace local. Sin targets de pruebas, extensión de widgets ni paquetes Swift externos localizados. |
| `Info.plist` | Modo de audio en segundo plano. |
| `ReproductorLocal/ARCHITECTURE.md` y `.gitignore` | Descripción de MVVM y de componentes. Se omiten artefactos Xcode y archivos de usuario. |
| 5 JSON de Assets.xcassets | Raíz del catálogo, AccentColor sin valor propio, AppIcon y los dos conjuntos de imagen. |
| 3 PNG | AppIcon 1024×1024, onda y acento azul sobre fondo claro. NeonSunset 1254×1254, puesta de sol rosa y violeta. SoniqOrbit 600×600, aros metálicos sobre fondo estrellado azul. Aurora usa el símbolo waveform. |

`Foundation` cubre URLs, archivos, Codable, fechas, UserDefaults y normalización. `UniformTypeIdentifiers` selecciona audio y filtra extensiones en el escaneo. `AVFoundation` comprueba reproducibilidad, lee etiquetas/duración y gestiona AVPlayer y AVAudioSession. `MediaPlayer` conecta los controles remotos, `AVKit` presenta AirPlay y `UIKit` suministra slider, imágenes y JPEG. `PhotosUI` aparece en los editores de perfil y listas. Ningún tema posee un motor de audio ni un catálogo propio.

## Navegación y alcance de cada flujo

- **Biblioteca · implementada.** Inicia en Canciones. Cabecera y navegación horizontal permanecen sobre el contenido desplazable. El minirreproductor se mantiene debajo y abre la hoja del reproductor. Los detalles de entidades y el perfil se presentan a pantalla completa. El detalle de artista puede abrir un álbum. Los detalles y perfil mantienen el minirreproductor. La cola SONIQ es una hoja del reproductor. Listas usa hojas para el editor y el selector de canciones.
- **Configuración · implementada por variante.** El panel SONIQ muestra Perfil, Ecualizador e Importar. El menú estándar de Neón/Aurora muestra Reproductor, Temas e Importar canciones. El perfil estándar existe y se puede observar al cambiar el tema dentro del perfil. No aparece como entrada desde los menús estándar.
- **Canciones · implementada.** Búsqueda localizada solo por título. Al tocar un resultado se selecciona la pista y el contexto vuelve a Canciones, con cola global aunque haya texto de búsqueda. El contador de la tarjeta SONIQ usa el catálogo completo. Tamaño suma los bytes accesibles y cuenta cero para archivos sin tamaño legible. Durante el cálculo de duración muestra progreso, y deja un guion si falta alguna duración.
- **Importar archivos · implementada.** Selección múltiple de audio en el menú y, además, en el reproductor estándar. `SongLibrary.importSongs` verifica permisos, existencia y reproducibilidad, evita coincidencias por ruta normalizada de referencias resolubles y registra por archivo. Admite éxitos parciales. La importación manual reproduce el primer registro nuevo o relinkado. Se guardan bookmarks de los originales, no se hace una copia nueva como flujo normal. Para una copia legada, si hay una única coincidencia por carpeta, título y tamaño, se mantiene el UUID y se elimina la copia después de grabar la referencia. La migración local anterior de una sola pista sigue usando copia.
- **Carpetas · vista implementada, alta de raíz parcial.** Se agrupa por la ruta de procedencia y se muestra el nombre final y la ruta. Un registro legado sin procedencia va a Songs. La vista SONIQ ordena grupos por última importación y el detalle por incorporación, con play y aleatorio de la carpeta. El código de raíz única conserva bookmark, enumera recursivamente archivos de audio regulares, omite ocultos y excluidos, y refresca al iniciar, regresar a primer plano o pulsar Actualizar si hay bookmark. `chooseMusicFolder` carece de llamadores en Swift y ningún picker declara tipo carpeta. El escaneo añade o relinka, conserva registros inaccesibles y no activa el primer resultado como hace la importación manual.
- **Metadatos · implementados con límites de lectura.** Duración inicial con AVAudioPlayer y recuperación asíncrona con AVURLAsset. El escaneo por versión completa nombre, artista, álbum, género, pista y portada. FLAC lee comentarios Vorbis y bloques de imagen con límites de longitud, considera ALBUMARTIST cuando no hay ARTIST, elimina valores de artista duplicados sin distinguir mayúsculas y prefiere imagen frontal. La precedencia por campo es valor FLAC leído, etiqueta común y, para título/artista, respaldo de nombre de archivo. `SongNameParser` limpia prefijos numéricos, marcas de descarga y sufijos de video o letras. Una cadena con separador « - » permite extraer un candidato de artista y el resto del título. Álbum, género y pista quedan ausentes si faltan etiquetas válidas. Si faltan imágenes, utiliza una portada guardada del mismo álbum y finalmente arte de reserva del tema. Las imágenes recuperadas se escriben en JPEG con lado máximo 1200. Un archivo inaccesible queda fuera del intento de lectura y permanece en catálogo.
- **Favoritos · implementados por variante.** Bool y fecha persistentes en Song. Al quitar el favorito se borra la fecha. SONIQ ordena por fecha de favorito con respaldo en fecha de importación, permite invertir el orden y tocar reproducir/aleatorio. Neón y Aurora muestran búsqueda por título sobre favoritos en orden del catálogo. Una pista elegida desde Favoritos se reproduce en una colección de favoritos, aun si había filtro en la variante estándar.
- **Listas · implementadas.** Crear, editar y eliminar. Nombre requerido de hasta 60 caracteres en editor, descripción y portada opcionales, opción de quitar portada. Se guardan fechas de creación/actualización y un arreglo de IDs sin duplicados. Los listados ordenan por fecha de actualización, SONIQ permite invertir el orden. El detalle SONIQ inicia con las últimas incorporaciones primero invirtiendo el arreglo y permite cambiar el sentido. El estándar usa el orden guardado. Añadir una canción la agrega al final del arreglo. La acción destructiva de la fila dentro del detalle quita la membresía. Reproducción y aleatorio usan la colección del contexto. El arrastre de la cola activa no cambia la lista guardada.
- **Álbumes · implementados.** Solo con título de álbum embebido; clave por título y artista normalizados, con parte de artista vacía si falta. Dos columnas en SONIQ, orden de grupos por recencia, portada disponible del grupo. Orden de canciones por número positivo ascendente, luego sin número y desempate por fecha de importación ascendente. SONIQ puede invertir el orden del detalle. Tocar una canción conserva el contexto del álbum.
- **Artistas · implementados con discrepancia documental.** Se agrupa por `artistName` completo ignorando mayúsculas y diacríticos. El texto puede contener varios valores unidos por coma y provenir del nombre de archivo. Sin nombre queda fuera del listado. Se muestran contadores de álbumes y canciones, carátula de pista o iniciales. Detalle SONIQ muestra álbumes en cuadrícula y botones que reproducen todas sus pistas, incluidas las que no figuran en un álbum. El estándar también muestra las filas de canciones. El álbum puede abrirse desde el artista.
- **Géneros · implementados.** Solo etiquetas reconocidas y con contenido. Grupo por nombre normalizado, orden por incorporación, acciones de reproducción y aleatorio. SONIQ ofrece selector de orden, total y duración en el detalle.
- **Perfil · implementado localmente.** Nombre inicial «Mi perfil», edición con valor recortado no vacío y máximo 60 caracteres, foto elegida localmente y recorte cuadrado centrado de 512 px. Muestra cantidades, tamaño y duración de la biblioteca. Enlaces a Canciones, Carpetas, Temas y Acerca de SONIQ.
- **Ecualizador · parcial.** Se abre una vista informativa de próxima versión. No hay controles DSP conectados. **Widgets, cuenta remota, Cast y transferencia iOS→Android · sin implementación localizada.** El snapshot de widget aparece como posibilidad en el documento iOS.

## Comportamiento de reproducción

| Situación | Evidencia y comportamiento |
|---|---|
| Arranque frío | `PlayerViewModel.init` recupera el UUID válido o toma la primera canción, en pausa. También lee el título de contexto guardado. Posición, repetición, aleatorio y cola activa quedan solo en memoria. |
| Colección | `playCollection` toma los IDs presentes en catálogo según el orden recibido y fija el modo aleatorio de la acción. La selección explícita tiene prioridad, después elige primera o una pista aleatoria. Una fila de Canciones elimina la restricción a una colección previa. |
| Transporte | La pausa y play conservan posición; al reproducir un ítem terminado vuelve al inicio. Seek limitado a la duración conocida. Anterior reinicia si transcurrieron más de 3 s o es la primera pista. A 3 s o menos y con anterior, lo selecciona y reproduce. Siguiente avanza sin volver al primero. En aleatorio elige entre todas salvo la actual y puede repetir pistas anteriores. Al fin natural, repetición de una pista tiene prioridad sobre siguiente. Al fin sin sucesora pasa a pausa. |
| Presentación | El reproductor SONIQ tiene aleatorio, repetición, anterior/siguiente, progreso, favorito, selector de salida y hoja de cola. El estándar tiene saltos de ±15 s, play/pausa, repetición de pista, favorito, importación y salida. Los comandos anterior/siguiente siguen disponibles mediante la sesión del sistema según el estado. El compacto estándar muestra progresión y play/pausa. El compacto SONIQ tiene una pantalla digital de título y tiempo con play/pausa y siguiente. |
| Cola SONIQ | Muestra actual, próximas y anteriores. Anteriores se derivan de la posición en la cola, así que en aleatorio no representan un historial cronológico. Permite seleccionar próximas, arrastrarlas para ordenar y limpiar el tramo posterior a la actual. Mantener la actual y el prefijo probado. El aleatorio usa los IDs que queden en la cola, incluido el prefijo. |
| Archivos problemáticos | Verificar acceso al seleccionar. Si falla, informa y conserva la selección previa. Al eliminar la actual, elige en pausa la primera pista de la cola restante o del catálogo. Si queda vacío, detiene el motor y limpia la sesión. |
| Audio del sistema | La sesión AVAudioSession usa categoría playback; AVPlayer publica tiempo en pasos aproximados de 0,5 s. El centro multimedia publica título, artista, álbum, duración y portada disponibles una vez iniciado el audio. Expone play, pausa, alternar, anterior, siguiente y seek. Una interrupción iniciada pausa; el código no ordena reanudar al terminarla. Los cambios de ruta vuelven a publicar estado. El sistema controla la salida AirPlay. |

## Persistencia observada

| Medio | Contenido |
|---|---|
| Documents/songs.json | Catálogo JSON atómico con UUID, fechas, favorito, etiquetas opcionales, versión de lectura, bookmark y procedencia. Los bookmarks sobreviven aunque el original no esté accesible. Las copias legadas ausentes se filtran al cargar. |
| Documents/playlists.json | Listas con arreglo de canciones, fechas, nombre, descripción y nombre de archivo de imagen. Quitar una pista del catálogo quita sus relaciones de todas las listas. |
| Documents/Songs/, AlbumArtwork/, PlaylistCovers/, Profile/avatar.jpg | Copias legadas, JPEG por pista, JPEG de portada elegida y avatar. JSON y preferencias almacenan referencias o datos simples. |
| UserDefaults | `selectedPlayerTheme`, `selectedSongID`, `playbackContextTitle`, `localProfileName`, `musicFolderBookmark`, `excludedMusicPaths`. Claves legadas `importedSongFile`, `importedSongTitle`, `importedSongFavorite` y prefijo antiguo de overrides de componentes. |

Al borrar una referencia con bookmark se registra su ruta como exclusión para escaneo y se conserva el original. Una copia privada se elimina del sandbox. El intento de deshacer escrituras de dos JSON es compensatorio y puede fallar por separado. Room permite agrupar cambios del catálogo y las relaciones en una transacción.

## Discrepancias y decisiones pendientes

| Hallazgo | Decisión propuesta para Android |
|---|---|
| El documento describe importación por copia y limita la procedencia a texto. El código usa bookmarks. | Tomar el código como referencia. Conservar URI persistente y mantener copia de imágenes administradas. |
| El documento prohíbe inferir artista. El parser actual usa el patrón del nombre y la agrupación lee el artista resultante. | Conservar procedencia y probar ambas fuentes. Adoptar la regla del código para paridad salvo indicación de usar solo etiquetas para agrupación. |
| El documento atribuye un control de volumen al diseño SONIQ. `SoniqPlayerView` muestra salida y favorito junto al título, sin slider de volumen localizado. | Usar volumen del sistema y registrar la salida que permita Android. |
| Escaneo de carpeta sin entrada de UI. | Mantener la sección de agrupación en el alcance base y decidir si completar la selección de raíz. |
| Ajustes de repetición/aleatorio cambian bool sin publicar ahí mismo nuevos comandos remotos. Una colección puede contener un URI inaccesible. | Probar actualización de comandos de Media3 ante cada cambio, y mantener consistente la selección y la cola si falla el acceso. |

## Riesgos y señales para verificar

1. **Acceso y deduplicación · alto.** Un URI movido, revocado o devuelto por otro proveedor puede dejar la pista sin acceso. Reproducir con URI de proveedor local y extraíble, revocar permiso y verificar que UUID, favorito y membresías sobrevivan.
2. **Cola y ciclo de vida · alto.** La semántica de Media3 puede diferir en anterior, repetición, aleatorio e interacción externa. Probar en dispositivo físico con Activity destruida, bloqueo, foco, reinicio y pérdida de acceso.
3. **Cobertura de metadatos · alto.** Probar FLAC con múltiples ARTIST y portada frontal, ID3, etiquetas de contenedor MP4 para pista/género, y archivos con bloques incompletos. Registrar las diferencias de lector antes de introducir uno adicional.
4. **Paridad visual · medio.** Tipografía SF, símbolos, gestos, contraste y modales requieren equivalentes Compose. Para cerrar paridad hacen falta capturas reales iOS y Android, con estados vacíos, música y permisos problemáticos.
5. **Producto y distribución · pendientes.** Confirmar Android mínimo y parque de dispositivos, identificador de app, tema inicial, alcance de selector de carpeta y política de artista. AirPlay/Cast y transferencia de datos entre teléfonos requieren definición aparte.

## Decisión de la revisión de etapa 0

Se adoptó la arquitectura espejo por solicitud del usuario para mantener ambas aplicaciones con rutas y responsabilidades localizables. Android conserva `library/`, `player/`, `themes/` y el `ContentView.kt` raíz. Cada Swift aplicable tiene un Kotlin independiente, incluidas las variantes visuales. El código Android utiliza Compose y ViewModels ligeros y mantiene Media3, Room, DataStore y SAF en las fronteras documentadas. `AudioPlayerService.kt` sigue siendo la única autoridad sobre reproducción y cola.

El contraste de las rutas reales produjo 121 equivalencias directas, 6 parciales y 1 exclusión. De las parciales, cinco conservan nombre base y carpeta equivalente. AirPlay se excluye como archivo por depender de una vista y un protocolo de Apple. La selección de salida Android está prevista como auxiliar y depende de la validación en dispositivos. La variante segmentada se conserva como componente individual sin asignarla a los temas.

Quedan por confirmar API mínima, namespace e identificador de distribución, selección de carpeta raíz, criterio de artista inferido, tema inicial y disponibilidad de recursos visuales. En etapa 3 se verificará que la división servicio/controlador conserve una sola autoridad y el mismo transporte para la app y para el sistema. [Matriz y comparación](IOS_ANDROID_PARITY.md) · [Árbol objetivo](ARCHITECTURE.md#árbol-objetivo-de-android).

## Árbol actual de iOS

Los 141 archivos presentes en el árbol de proyecto coinciden con el inventario Git del commit auditado. Se omite la base interna `.git/`.

```text
Reproductor_Local_iOS/
├── .gitignore
├── Info.plist
├── ReproductorLocal/
│   ├── ARCHITECTURE.md
│   ├── Assets.xcassets/
│   │   ├── AccentColor.colorset/
│   │   │   └── Contents.json
│   │   ├── AppIcon.appiconset/
│   │   │   ├── AppIcon.png
│   │   │   └── Contents.json
│   │   ├── Contents.json
│   │   ├── NeonSunset.imageset/
│   │   │   ├── Contents.json
│   │   │   └── neon-sunset.png
│   │   └── SoniqOrbit.imageset/
│   │       ├── Contents.json
│   │       └── soniq-orbit.png
│   ├── ContentView.swift
│   ├── Library/
│   │   ├── Components/
│   │   │   ├── Album/
│   │   │   │   ├── AlbumCard.swift
│   │   │   │   ├── AlbumCoverImage.swift
│   │   │   │   ├── AuroraAlbumCard.swift
│   │   │   │   ├── EmbeddedArtworkView.swift
│   │   │   │   ├── NeonAlbumCard.swift
│   │   │   │   ├── SoniqAlbumArtwork.swift
│   │   │   │   └── SoniqAlbumCard.swift
│   │   │   ├── Artist/
│   │   │   │   ├── ArtistAvatar.swift
│   │   │   │   ├── ArtistRow.swift
│   │   │   │   ├── AuroraArtistRow.swift
│   │   │   │   ├── NeonArtistRow.swift
│   │   │   │   └── SoniqArtistRow.swift
│   │   │   ├── Folder/
│   │   │   │   ├── AuroraFolderRow.swift
│   │   │   │   ├── FolderRow.swift
│   │   │   │   ├── NeonFolderRow.swift
│   │   │   │   └── SoniqFolderRow.swift
│   │   │   ├── Genre/
│   │   │   │   ├── AuroraGenreRow.swift
│   │   │   │   ├── GenreRow.swift
│   │   │   │   ├── NeonGenreRow.swift
│   │   │   │   └── SoniqGenreRow.swift
│   │   │   ├── Header/
│   │   │   │   ├── AppHeader.swift
│   │   │   │   ├── AuroraAppHeader.swift
│   │   │   │   ├── LibraryHeaderMenu.swift
│   │   │   │   ├── NeonAppHeader.swift
│   │   │   │   ├── SoniqAppHeader.swift
│   │   │   │   └── SoniqSettingsMenu.swift
│   │   │   ├── MiniPlayer/
│   │   │   │   ├── AuroraMiniPlayer.swift
│   │   │   │   ├── MiniPlayer.swift
│   │   │   │   ├── MiniPlayerContent.swift
│   │   │   │   ├── NeonMiniPlayer.swift
│   │   │   │   └── SoniqMiniPlayer.swift
│   │   │   ├── Navigation/
│   │   │   │   ├── AuroraSectionNavigation.swift
│   │   │   │   ├── LibrarySectionNavigation.swift
│   │   │   │   ├── NeonSectionNavigation.swift
│   │   │   │   ├── SegmentedSectionNavigation.swift
│   │   │   │   └── SoniqSectionNavigation.swift
│   │   │   ├── Playlist/
│   │   │   │   ├── AuroraPlaylistRow.swift
│   │   │   │   ├── NeonPlaylistRow.swift
│   │   │   │   ├── PlaylistCoverImage.swift
│   │   │   │   ├── PlaylistRow.swift
│   │   │   │   ├── SoniqPlaylistArtwork.swift
│   │   │   │   └── SoniqPlaylistRow.swift
│   │   │   └── Song/
│   │   │       ├── AuroraSongRow.swift
│   │   │       ├── NeonSongRow.swift
│   │   │       ├── SongRow.swift
│   │   │       ├── SongRowActions.swift
│   │   │       ├── SoniqSongArtwork.swift
│   │   │       └── SoniqSongRow.swift
│   │   ├── FLACMetadataReader.swift
│   │   ├── LibraryModels.swift
│   │   ├── LibraryView.swift
│   │   ├── Sections/
│   │   │   ├── Albums/
│   │   │   │   ├── AlbumDetailView.swift
│   │   │   │   ├── AlbumsView.swift
│   │   │   │   ├── SoniqAlbumDetailView.swift
│   │   │   │   ├── SoniqAlbumsView.swift
│   │   │   │   ├── StandardAlbumDetailView.swift
│   │   │   │   └── StandardAlbumsView.swift
│   │   │   ├── Artists/
│   │   │   │   ├── ArtistDetailView.swift
│   │   │   │   ├── ArtistsView.swift
│   │   │   │   ├── SoniqArtistDetailView.swift
│   │   │   │   ├── SoniqArtistsView.swift
│   │   │   │   ├── StandardArtistDetailView.swift
│   │   │   │   └── StandardArtistsView.swift
│   │   │   ├── EqualizerInfoView.swift
│   │   │   ├── Favorites/
│   │   │   │   ├── FavoritesView.swift
│   │   │   │   ├── SoniqFavoritesActions.swift
│   │   │   │   ├── SoniqFavoritesCover.swift
│   │   │   │   ├── SoniqFavoritesHeading.swift
│   │   │   │   ├── SoniqFavoritesHero.swift
│   │   │   │   ├── SoniqFavoritesView.swift
│   │   │   │   └── StandardFavoritesView.swift
│   │   │   ├── Folders/
│   │   │   │   ├── FolderDetailView.swift
│   │   │   │   ├── FoldersView.swift
│   │   │   │   ├── SoniqFolderDetailView.swift
│   │   │   │   ├── SoniqFoldersView.swift
│   │   │   │   ├── StandardFolderDetailView.swift
│   │   │   │   └── StandardFoldersView.swift
│   │   │   ├── Genres/
│   │   │   │   ├── GenreDetailView.swift
│   │   │   │   ├── GenresView.swift
│   │   │   │   ├── SoniqGenreDetailView.swift
│   │   │   │   ├── SoniqGenresView.swift
│   │   │   │   ├── StandardGenreDetailView.swift
│   │   │   │   └── StandardGenresView.swift
│   │   │   ├── LibraryEmptySectionView.swift
│   │   │   ├── LocalProfileView.swift
│   │   │   ├── Playlists/
│   │   │   │   ├── PlaylistDetailView.swift
│   │   │   │   ├── PlaylistEditorView.swift
│   │   │   │   ├── PlaylistsView.swift
│   │   │   │   ├── SoniqPlaylistDetailView.swift
│   │   │   │   ├── SoniqPlaylistEditorView.swift
│   │   │   │   ├── SoniqPlaylistsView.swift
│   │   │   │   ├── StandardPlaylistDetailView.swift
│   │   │   │   ├── StandardPlaylistEditorView.swift
│   │   │   │   └── StandardPlaylistsView.swift
│   │   │   ├── Profile/
│   │   │   │   ├── LocalProfileStore.swift
│   │   │   │   ├── ProfileAvatar.swift
│   │   │   │   ├── ProfileEditorView.swift
│   │   │   │   ├── SoniqProfileView.swift
│   │   │   │   └── StandardProfileView.swift
│   │   │   └── Songs/
│   │   │       ├── SongsView.swift
│   │   │       ├── SoniqCollectionHeading.swift
│   │   │       ├── SoniqLibraryStatsCard.swift
│   │   │       ├── SoniqSongSearchField.swift
│   │   │       ├── SoniqSongsView.swift
│   │   │       └── StandardSongsView.swift
│   │   ├── Song.swift
│   │   ├── SongLibrary.swift
│   │   └── SongNameParser.swift
│   ├── MyApp.swift
│   ├── Player/
│   │   ├── AirPlayRoutePicker.swift
│   │   ├── AudioPlayerService.swift
│   │   ├── NowPlayingController.swift
│   │   ├── PlaybackProgressSlider.swift
│   │   ├── PlayerView.swift
│   │   ├── PlayerViewModel.swift
│   │   ├── Soniq/
│   │   │   ├── SoniqPlayerArtwork.swift
│   │   │   ├── SoniqPlayerHeader.swift
│   │   │   ├── SoniqPlayerView.swift
│   │   │   ├── SoniqQueueCard.swift
│   │   │   ├── SoniqQueueView.swift
│   │   │   └── SoniqTransportControls.swift
│   │   └── ThemedPlayerView.swift
│   └── Themes/
│       ├── LibraryComponent.swift
│       ├── PlayerTheme.swift
│       ├── ThemeArtworkView.swift
│       ├── ThemePickerView.swift
│       └── ThemeStore.swift
└── ReproductorLocal.xcodeproj/
    ├── project.pbxproj
    └── project.xcworkspace/
        └── contents.xcworkspacedata
```

## Decisiones aprobadas al comenzar la etapa 1

SONIQ tiene namespace y application ID `mx.musicalesdoris.soniq` y API mínima 26. SONIQ se implementa primero y Neón queda como tema inicial definitivo cuando esté disponible. Para los artistas se seguirá la agrupación del código Swift y se conservará la procedencia de las etiquetas. La selección de carpeta raíz queda pospuesta. [Informe de implementación y pruebas](STAGE_1_REPORT.md).
