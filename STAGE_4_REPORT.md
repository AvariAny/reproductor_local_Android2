# SONIQ Android2 — Etapa 4

La biblioteca ofrece **Canciones, Favoritos, Listas, Álbumes, Artistas, Géneros y Carpetas** en la interfaz SONIQ. La navegación horizontal mantiene el reproductor y la cola durante el cambio de sección. Al regresar desde un detalle, la barra conserva su posición y la sección seleccionada. La implementación está en el repositorio Android2 de Documentos, rama develop, sobre 120fbe6.

## Comportamiento integrado

| Sección | Datos y acciones |
|---|---|
| Canciones | Estadísticas del catálogo, búsqueda por título, portadas, formato, duración y acciones de favoritos y eliminación. Una canción inaccesible conserva su fila y abre la recuperación SAF. |
| Favoritos | Fecha de incorporación persistente, orden reversible, portada de colección y acciones de reproducción. El corazón del reproductor y el menú de fila comparten el catálogo de Room. |
| Listas | Creación, edición, eliminación, descripción opcional, selección o retirada de portada, inclusión sin duplicados y eliminación de miembros. El detalle ofrece orden por incorporación, reproducción, aleatorio y estado vacío. El nombre consume hasta 60 grafemas. |
| Álbumes | Cuadrícula adaptable, agrupación por título y artista completos normalizados, candidatos de portada por orden de catálogo y detalle con orden de pista reversible. |
| Artistas | El nombre completo y su procedencia vienen de la etapa 2. El detalle conserva el avatar circular y la cuadrícula de álbumes y muestra las canciones asociadas. |
| Géneros | Etiquetas reales con normalización de acentos, mayúsculas y espacios. Las canciones sin etiqueta quedan en Canciones. |
| Carpetas | Agrupaciones a partir de una identidad de carpeta comprobable por SAF. Muestra cuántas pistas tienen ubicación sin verificar. El selector de carpeta raíz sigue pendiente. |

El servicio captura una copia de los UUID disponibles en el orden que recibe al iniciar cada colección. Editar los favoritos o la membresía de una lista conserva la cola que ya está sonando. Quitar una pista del catálogo retira sus membresías y borra su entrada de la cola. Cuando se quita la pista activa, se elige otra disponible y queda en pausa. El documento externo permanece en el proveedor SAF.

Las reglas de repetición, avance, anterior y reordenamiento siguen en el mismo servicio. Android2 conserva el contrato permanente de la etapa 3.2. Al retirar la tarea, guarda la pista, el contexto y la posición en milisegundos, pausa el audio y retira la sesión y su notificación. Al reabrir restaura esos datos en pausa. La cola viva, el aleatorio y la repetición están ligados a la sesión anterior.

## Problemas corregidos en esta etapa

El corazón del reproductor estaba deshabilitado y Canciones era la única sección disponible en Android2. El corazón aplica ahora el mismo cambio persistente que el menú de Canciones. La biblioteca abre cada sección y sus detalles sobre una sola sesión. El área desplazable reserva el espacio del minirreproductor, de modo que todas las filas pueden alcanzarse.

## Room y almacenamiento

- La versión 4 conserva UUID, URI, disponibilidad, títulos, artista, álbum, género, pista, procedencia, referencia de portada y checksum del catálogo previo.
- La migración explícita 3→4 añade una fecha opcional a cada canción y dos tablas para listas y membresías. La aplicación registra también 1→2 y 2→3.
- El par lista–canción es único. Un segundo índice único conserva la posición dentro de cada lista. Las claves externas quitan las membresías al borrar una lista o una canción.
- Compose usa el selector de fotos de Android. Se crea una copia JPEG privada y acotada. La referencia se escribe antes de retirar la anterior. La lectura, codificación y escritura de la imagen se ejecutan fuera del hilo principal. [Contrato PickVisualMedia de Android](https://developer.android.com/reference/androidx/activity/result/contract/ActivityResultContracts.PickVisualMedia).

## Árbol actualizado

Las rutas Swift y Kotlin, incluidas las equivalencias parciales, figuran en la [matriz Swift–Kotlin](IOS_ANDROID_PARITY.md#matriz-swiftkotlin). El alcance incluye **69 contrapartes Swift en 85 archivos Kotlin de producción**, con 16 auxiliares. Al sumar los siete archivos Kotlin de instrumentación y los tres unitarios hay 95 archivos Kotlin en app/src. El inventario planificado completo tiene su propio conteo en la matriz.

Rutas incorporadas o modificadas en esta etapa.

```text
reproductor_local_Android2/
├── ARCHITECTURE.md
├── IOS_ANDROID_PARITY.md
├── ROADMAP.md
├── STAGE_4_REPORT.md
└── app/
    ├── schemas/
    │   └── mx.musicalesdoris.soniq.platform.storage.SoniqDatabase/
    │       └── 4.json
    └── src/
        ├── androidTest/
        │   └── java/
        │       └── mx/
        │           └── musicalesdoris/
        │               └── soniq/
        │                   ├── SoniqNavigationTest.kt
        │                   ├── library/
        │                   │   ├── CatalogCollectionsTest.kt
        │                   │   └── CatalogMigrationTest.kt
        │                   └── player/
        │                       └── PlaybackSessionTest.kt
        ├── main/
        │   ├── java/
        │   │   └── mx/
        │   │       └── musicalesdoris/
        │   │           └── soniq/
        │   │               ├── library/
        │   │               │   ├── LibraryModels.kt
        │   │               │   ├── LibraryView.kt
        │   │               │   ├── LibraryViewModel.kt
        │   │               │   ├── Song.kt
        │   │               │   ├── SongLibrary.kt
        │   │               │   ├── components/
        │   │               │   │   ├── album/
        │   │               │   │   │   ├── SoniqAlbumArtwork.kt
        │   │               │   │   │   └── SoniqAlbumCard.kt
        │   │               │   │   ├── artist/
        │   │               │   │   │   ├── ArtistAvatar.kt
        │   │               │   │   │   └── SoniqArtistRow.kt
        │   │               │   │   ├── folder/
        │   │               │   │   │   ├── FolderRow.kt
        │   │               │   │   │   └── SoniqFolderRow.kt
        │   │               │   │   ├── genre/
        │   │               │   │   │   ├── GenreRow.kt
        │   │               │   │   │   └── SoniqGenreRow.kt
        │   │               │   │   ├── header/
        │   │               │   │   │   ├── SoniqAppHeader.kt
        │   │               │   │   │   └── SoniqSettingsMenu.kt
        │   │               │   │   ├── navigation/
        │   │               │   │   │   └── SoniqSectionNavigation.kt
        │   │               │   │   ├── playlist/
        │   │               │   │   │   ├── PlaylistCoverImage.kt
        │   │               │   │   │   ├── PlaylistRow.kt
        │   │               │   │   │   ├── SoniqPlaylistArtwork.kt
        │   │               │   │   │   └── SoniqPlaylistRow.kt
        │   │               │   │   └── song/
        │   │               │   │       ├── SongRowActions.kt
        │   │               │   │       ├── SoniqSongArtwork.kt
        │   │               │   │       └── SoniqSongRow.kt
        │   │               │   └── sections/
        │   │               │       ├── LibraryCollectionContent.kt
        │   │               │       ├── albums/
        │   │               │       │   ├── SoniqAlbumDetailView.kt
        │   │               │       │   └── SoniqAlbumsView.kt
        │   │               │       ├── artists/
        │   │               │       │   ├── SoniqArtistDetailView.kt
        │   │               │       │   └── SoniqArtistsView.kt
        │   │               │       ├── favorites/
        │   │               │       │   ├── SoniqFavoritesActions.kt
        │   │               │       │   ├── SoniqFavoritesCover.kt
        │   │               │       │   ├── SoniqFavoritesHeading.kt
        │   │               │       │   ├── SoniqFavoritesHero.kt
        │   │               │       │   └── SoniqFavoritesView.kt
        │   │               │       ├── folders/
        │   │               │       │   ├── SoniqFolderDetailView.kt
        │   │               │       │   └── SoniqFoldersView.kt
        │   │               │       ├── genres/
        │   │               │       │   ├── SoniqGenreDetailView.kt
        │   │               │       │   └── SoniqGenresView.kt
        │   │               │       ├── playlists/
        │   │               │       │   ├── PlaylistDetailView.kt
        │   │               │       │   ├── PlaylistEditorView.kt
        │   │               │       │   ├── SoniqPlaylistDetailView.kt
        │   │               │       │   ├── SoniqPlaylistEditorView.kt
        │   │               │       │   └── SoniqPlaylistsView.kt
        │   │               │       └── songs/
        │   │               │           ├── SoniqCollectionHeading.kt
        │   │               │           ├── SoniqLibraryStatsCard.kt
        │   │               │           ├── SoniqSongSearchField.kt
        │   │               │           └── SoniqSongsView.kt
        │   │               ├── platform/
        │   │               │   ├── AppContainer.kt
        │   │               │   ├── media/
        │   │               │   │   └── MediaSessionConnection.kt
        │   │               │   ├── storage/
        │   │               │   │   ├── ArtworkFiles.kt
        │   │               │   │   ├── CatalogDao.kt
        │   │               │   │   ├── CatalogEntities.kt
        │   │               │   │   ├── PlaylistDao.kt
        │   │               │   │   ├── SoniqDatabase.kt
        │   │               │   │   └── SoniqPreferences.kt
        │   │               │   └── ui/
        │   │               │       └── SoniqLibraryControls.kt
        │   │               └── player/
        │   │                   ├── AudioPlayerService.kt
        │   │                   ├── NowPlayingController.kt
        │   │                   ├── PlaybackQueue.kt
        │   │                   ├── PlayerViewModel.kt
        │   │                   ├── ThemedPlayerView.kt
        │   │                   └── soniq/
        │   │                       ├── SoniqPlayerHeader.kt
        │   │                       └── SoniqPlayerView.kt
        │   └── res/
        │       └── values/
        │           └── strings.xml
        └── test/
            └── java/
                └── mx/
                    └── musicalesdoris/
                        └── soniq/
                            ├── library/
                            │   └── PlaylistTitleTest.kt
                            └── player/
                                └── PlaybackQueueTest.kt
```

## Pruebas y APK

La verificación previa sobre 120fbe6 completó assembleDebug, testDebugUnitTest, lintDebug y assembleDebugAndroidTest. El corredor del emulador API 36 detectó 18 casos, 15 ejecutados y tres sujetos a parámetros. Los casos que requieren parámetros de reinicio o revocación se ejecutan por separado. [Gradle inicial](build/stage4/baseline-gradle.log) · [Instrumentación inicial](build/stage4/baseline-instrumentation.log).

- Gradle completó assembleDebug, testDebugUnitTest, lintDebug y assembleDebugAndroidTest. Las 11 pruebas unitarias pasaron. [Registro de Gradle](build/stage4/final-gradle.log).
- Lint registró cero errores y siete avisos. Incluyen versiones de las dependencias de prueba, la orientación vertical deliberada de Android2, la declaración existente del servicio Media3, las reglas de copia de seguridad y la forma del icono. [Informe de lint](app/build/reports/lint-results-debug.html).
- APK de depuración de 14 753 725 bytes, con applicationId mx.musicalesdoris.soniq y minSdk 26 verificados con aapt. El archivo excluye las capturas y referencias visuales. SHA-256 FA1847675A629A1CE55C320DC4BF4E0A071E1737815AF37E3EDE9387DEEBE862. [Descargar APK](app/build/outputs/apk/debug/app-debug.apk).
- En el emulador se comprobó que el corazón del reproductor añade el UUID a Favoritos y que el menú de la biblioteca lo retira. [Registro de interacción](build/stage4/heart.log).
- Pasó el caso que revoca el permiso SAF de una pista con posición guardada. El reemplazo se abrió en pausa desde cero. Después se recuperó la fila original con el selector de Android. [Prueba de posición y SAF](build/stage4/saf-position.log) · [Recuperación por SAF](build/stage4/saf-recovery.log).
- Se verificaron 21 casos instrumentados ordinarios en API 36. Veinte pasaron en la batería de catálogo, migraciones y reproducción. La prueba de navegación pasó en la ejecución independiente tras ajustar la sincronización de los toques con el desplazamiento. Esta última recorre las siete secciones y sus detalles, vuelve al artista desde su álbum y comprueba que una fila queda por encima del minirreproductor. El corredor general omite tres casos con parámetros de entorno. [Batería instrumentada](build/stage4/instrumentation-verified.log) · [Navegación verificada](build/stage4/navigation-final.log).
- git diff --check terminó sin observaciones.
- El reinicio real del emulador pasó en las fases de escritura y lectura. El identificador de arranque cambió. SONIQ restauró la misma pista M4A a **21 543 ms**, en pausa. [Prueba de reinicio](build/stage4/reboot-final.log).

## Comparación visual

Las capturas iOS 04, 05, 06, 07, 08, 09, 10, 12, 13, 14 y 15 se revisaron en design-reference/ios/soniq/ junto con el Swift. El corpus Android es sintético, por lo que difieren las carátulas, los nombres y el número de filas. Las barras del sistema, la tipografía y los menús del sistema también varían.

| Pantalla | Referencia iOS | Captura Android y diferencia observada |
|---|---|---|
| Canciones | 04 | [01-canciones](build/stage4/01-canciones.png). Cabecera compacta, estadísticas, buscador y filas. La última pista queda por encima del minirreproductor. |
| Favoritos | 05 | [02-favoritos](build/stage4/02-favoritos.png). Disco de la colección, corazón, orden y botones de reproducción. |
| Listas | 06 | [03-listas](build/stage4/03-listas.png). Portada, acciones de fila y botón Nueva lista. |
| Álbumes | 07 | [04-albumes](build/stage4/04-albumes.png). Dos columnas con arte cuadrado y metadatos. |
| Artistas | 08 | [05-artistas](build/stage4/05-artistas.png). Avatar circular y número de álbumes. |
| Géneros | 09 | [06-generos](build/stage4/06-generos.png). Etiqueta, conteo y menú de reproducción por género. |
| Carpetas | 10 | [07-carpetas](build/stage4/07-carpetas.png). Los nombres dependen del proveedor SAF. La UI omite rutas absolutas y muestra el total por carpeta. |
| Crear lista | 12 | [08-crear-lista](build/stage4/08-crear-lista.png). Hoja de edición con acciones inferiores y espacio para la portada opcional. |
| Editar lista | 13 | [09-editar-lista](build/stage4/09-editar-lista.png). Imagen que se eligió con el Photo Picker del emulador. |
| Detalle de lista | Swift | [10-detalle-lista](build/stage4/10-detalle-lista.png). Orden de canciones, acciones y portada privada. |
| Detalle de álbum | 14 | [11-detalle-album](build/stage4/11-detalle-album.png). Portada cuadrada, duración, acciones y canciones. El artista y la duración comparten el área de información. |
| Detalle de artista | 15 | [12-detalle-artista](build/stage4/12-detalle-artista.png). Portada circular y cuadrícula de álbumes. Android2 añade las canciones del artista. |
| Detalle de género | Swift | [13-detalle-genero](build/stage4/13-detalle-genero.png). Navegación Atrás, reproducción y orden de canciones. |
| Detalle de carpeta | Swift | [14-detalle-carpeta](build/stage4/14-detalle-carpeta.png). Navegación Atrás, reproducción y orden de canciones. |
| Estados vacíos | Swift | [Favoritos](build/stage4/15-favoritos-vacios.png), [Listas](build/stage4/16-listas-vacias.png), [Detalle de lista](build/stage4/17-lista-vacia.png). |

El selector de fotos, el teclado y los menús siguen las convenciones nativas de Android. La vista de artista añade las canciones a la cuadrícula iOS por el requisito expreso de esta etapa. Faltan capturas originales de iOS para el detalle de lista, género y carpeta. En esos casos se consultó el Swift.

## Estado de Git y pendientes

- Android2 empezó limpio en develop sobre 120fbe6. La etapa se entrega como cambios locales en esa misma copia, sin commits ni publicación.
- iOS quedó como referencia de lectura en main sobre 35552f7. Android original quedó en Mejorando_interfaz sobre b5cbbb4, un commit detrás de su referencia remota local y con cambios previos en Gradle.
- Android2 mantiene mx.musicalesdoris.soniq. Android original usa mx.musicalesdoris.reproductorlocalandroid. La actualización de APK en el emulador conservó los datos y no presentó conflicto de firma. Las instalaciones se limitaron a los emuladores de prueba.
- Siguen pendientes la validación física de esta etapa, API 26, Bluetooth, auriculares físicos, proveedores SAF sin tamaño y recuperación de archivos mayores de 64 MiB.
- La etapa 5 requiere autorización. La implementación de perfil, ecualizador y variantes completas Neón y Aurora queda pendiente.
