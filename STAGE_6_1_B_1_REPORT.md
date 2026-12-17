# SONIQ Android2 · Etapa 6.1 B.1

Implementación en `C:/Users/PC/Documents/GitHub/reproductor_local_Android2`, rama `develop`, sobre `075d82c6ccab634d5f1750faf8f3852b5d43cfb8`. El árbol inicial estaba limpio. La referencia iOS de solo lectura es `Reproductor_Local_iOS`, rama `main`, cotejada mediante `git show` en `35552f75e306ffefc939609d7c697998f6716a61`. El HEAD local de iOS al iniciar era `e6cdf0ac70b01224accf92e5408ca096a47b5849`. Las rutas bajo `C:/Users/avari2` del encargo corresponden a otro equipo. [Verificación de Git](build/stage6.1B.1/git-verificacion.log).

## Resultado estructural y funcional

| Criterio | 6.1 B | 6.1 B.1 |
| --- | ---: | ---: |
| Correspondencia del alcance reducido | 85/92 · 92,39 % | 92/92 · 100 % |
| Correspondencia del inventario original | 89/127 · 70,08 % | 96/127 · 75,59 % |
| Funciones auditadas | 32 implementadas, 6 parciales | 32 implementadas, 6 parciales |

Los seis despachadores comunes resuelven la variante a partir de `LibraryComponent` y `PlayerTheme`. Todos tienen consumidor en el flujo operativo. `SongRow` expone dos contratos de composición, uno para catálogo y otro para cola, que reutilizan las filas actuales con sus propios callbacks. `AlbumCoverImage` toma el bitmap ya resuelto por `EmbeddedArtworkView` y lo dibuja con `ContentScale.Crop`. `ThemeStore` delega la consulta al modelo de tema. La apertura de temas sigue presentando las demos visuales Neón y Aurora. Standard y la implementación completa de Neón y Aurora siguen en la meta arquitectónica. [Matriz](FINAL_ARCHITECTURE_MATRIX.md) · [Rutas y consumidores verificados](build/stage6.1B.1/inventario-espejo.log) · [Árbol comparativo](SWIFT_KOTLIN_COMPARATIVE_TREE.md) · [Cobertura funcional](FINAL_FUNCTIONAL_COVERAGE.md).

## Inventario de creación

| Archivos de producción, relativos a `app/src/main/java/mx/musicalesdoris/soniq` | Responsabilidad |
| --- | --- |
| `library/components/album/AlbumCard.kt` y `AlbumCoverImage.kt` | Despacho de la tarjeta y presentación del bitmap con recorte. |
| `library/components/artist/ArtistRow.kt` | Despacho de fila de artista. |
| `library/components/navigation/LibrarySectionNavigation.kt` | Despacho del selector de secciones. |
| `library/components/song/SongRow.kt` | Despacho de fila de canción en catálogo y cola. |
| `library/sections/favorites/FavoritesView.kt` y `library/sections/songs/SongsView.kt` | Entradas espejo de las secciones. |
| `platform/ui/PlayerVerticalDrag.kt` | Reconocimiento direccional, umbrales y desplazamiento transitorio de la presentación. |

Se agregó `PlaybackPresentationTest.kt` en JVM. Los cuatro informes B.1 son nuevos. La extracción de la presentación del bitmap desde `EmbeddedArtworkView` se hizo dentro del paquete de álbum. Ningún archivo versionado se eliminó ni trasladó.

## Inventario de modificaciones

| Grupo | Archivos | Cambio |
| --- | --- | --- |
| Temas | `LibraryComponent.kt`, `PlayerTheme.kt`, `ThemeStore.kt` | Resolución compartida de variantes. |
| Biblioteca y arte | `LibraryView.kt`, `SoniqSectionNavigation.kt`, `SoniqAlbumsView.kt`, `SoniqArtistsView.kt`, `SoniqArtistDetailView.kt`, `SoniqSongsView.kt`, `LibraryCollectionContent.kt`, `EmbeddedArtworkView.kt` | Entradas comunes, estado por sección, barra sincronizada y presentación de arte. |
| Perfil | `LocalProfileStore.kt`, `LocalProfileView.kt`, `ProfileAvatar.kt`, `SoniqProfileView.kt` | Estados del avatar, observación desde la raíz y reutilización del bitmap. |
| Reproductor | `MiniPlayer.kt`, `SoniqMiniPlayer.kt`, `ThemedPlayerView.kt`, `SoniqPlayerView.kt`, `SoniqQueueView.kt`, `PlaybackProgressSlider.kt`, `SoniqUiTags.kt` | Gestos de presentación, fila común de cola, eje del slider e identificadores de QA. |
| Plataforma | `app/src/main/AndroidManifest.xml` | Ajuste de MainActivity para recibir los insets del teclado. |
| Instrumentación | `SoniqNavigationTest.kt` y `LocalProfileStoreTest.kt` | Matriz de gestos y navegación, regresión de teclado, carga y caché del avatar. |
| Documentación | `AGENTS.md`, `ARCHITECTURE.md`, `IOS_ANDROID_PARITY.md`, `FINAL_ARCHITECTURE_MATRIX.md`, `SWIFT_KOTLIN_COMPARATIVE_TREE.md`, `FINAL_FUNCTIONAL_COVERAGE.md`, `FINAL_ROADMAP.md`, `PENDING_TASKS.md` | Criterio permanente, trazabilidad y métricas. |

La reproducción y la cola conservan el mismo servicio, ExoPlayer, MediaSession y ViewModel. Importación SAF, MediaStore, base de datos, checkpoints, permisos y arte musical conservan sus rutas originales. Las pruebas distinguen conservación por inspección, evidencia de ejecución y aceptación física. [QA](STAGE_6_1_B_1_QA_REPORT.md) · [Correcciones](STAGE_6_1_B_1_BUG_FIX_REPORT.md) · [Gestos](STAGE_6_1_B_1_GESTURES_REPORT.md).

## Continuación del respaldo e732814

El último commit de develop contenía la implementación de AR-01, el perfil, el slider y los dos gestos. La evidencia del respaldo dejó un cierre intermitente del reproductor y dos escenarios SAF detenidos en el selector de Android. El cierre se reconoce ahora desde la capa fija del diálogo, con la portada como límite de inicio. Se actualizaron ThemedPlayerView, SoniqPlayerView, PlayerVerticalDrag y la regresión de navegación. El selector del ensayo se ajustó para desplazar las carpetas que quedaban cubiertas por el botón inferior. [Diagnóstico y resultados](STAGE_6_1_B_1_QA_REPORT.md).

Las tres pasadas generales del mismo APK en API 37 registraron 34 aprobadas, 9 omitidas por parámetros y cero fallos cada una. Los ocho casos condicionados y el caso adicional de orden en géneros y carpetas se aprobaron con sus parámetros. Se verificaron también la firma y el identificador de la aplicación. [Verificación consolidada](build/stage6.1B.1/validar-entrega.log).

## Entrega

[APK de depuración](build/stage6.1B.1/SONIQ-6.1B.1-debug.apk) · [SHA-256](build/stage6.1B.1/SHA256SUMS.txt) · [Firma de depuración](build/stage6.1B.1/apk-firma.log) · [Evidencias](build/stage6.1B.1/). La aceptación definitiva queda pendiente de validación física.
