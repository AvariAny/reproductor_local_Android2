# SONIQ Android2 · Implementación de 6.1 B

Se recuperaron once componentes Swift–Kotlin con responsabilidades propias. La cobertura estructural reducida pasa de **74 de 92** en 6.1 A a **85 de 92 (92,39 %)** en 6.1 B. El alcance original comparable queda en **89 de 127 (70,08 %)**. Las siete delegaciones restantes tienen justificación individual. La cobertura funcional permanece en **32 implementadas, 6 parciales y 0 ausentes**. [Matriz actual](FINAL_ARCHITECTURE_MATRIX.md) · [Árbol](SWIFT_KOTLIN_COMPARATIVE_TREE.md) · [Cobertura](FINAL_FUNCTIONAL_COVERAGE.md).

## Arquitectura y alcance

`LibraryView.kt` conserva la única pila y compone las superficies globales. Cada destino aporta sus acciones de cabecera y su contenido al mismo contenedor. La recuperación de estados sigue usando las claves guardadas por 6.1 A, y las rutas se manejan con tipo de sección e ID. Los detalles mantienen la elección de orden en su propio ámbito guardable. El menú de cada detalle y las filas reciben la misma proyección de pistas.

`AppHeader.kt` selecciona la presentación del menú y `LibraryHeaderMenu.kt` posee su disparador, estado de apertura y cierre. `SoniqAppHeader.kt` sigue fijando la geometría de 80 dp. Los detalles de álbum, artista, género y carpeta resuelven el objeto a partir de la misma proyección de catálogo de Room. Listas conserva la resolución por ID y controla su editor, el diálogo de borrado y el selector de canciones desde su propia sección.

El contenedor común conserva el minirreproductor. Catálogo, reproducción, cola, temas y perfil conservan sus fuentes de verdad. Las variantes visuales mantienen sus diseños y sus recursos. SONIQ sigue activo y Neón/Aurora se muestran como demostraciones. La legibilidad al 200 % documentada en 6.1 A y la hoja visual permanecen en el bloque 6.1 C. Los límites del control de cabecera volvieron a coincidir en las secciones y el detalle de lista. [Medidas 6.1 A y 6.1 B](build/stage6.1B/cabecera-verificada.log).

## Inventario de producción

Todas las rutas Kotlin de la tabla parten de `app/src/main/java/mx/musicalesdoris/soniq/`.

| Cambio | Archivo | Justificación |
| --- | --- | --- |
| Creado | `library/components/header/AppHeader.kt` | Compone la cabecera con opciones del destino y delega la geometría a SONIQ. |
| Creado | `library/components/header/LibraryHeaderMenu.kt` | Reúne apertura, disposición del popup y cierre antes de la acción para configuración y colecciones. |
| Creado | `library/sections/albums/AlbumsView.kt` | Conecta índice y detalle de álbum mediante ID y la pila común. |
| Creado | `library/sections/albums/AlbumDetailView.kt` | Resuelve álbum, guarda su orden y comparte pistas entre cabecera y filas. |
| Creado | `library/sections/artists/ArtistsView.kt` | Conecta índice y detalle de artista. |
| Creado | `library/sections/artists/ArtistDetailView.kt` | Resuelve artista, acciones y apertura del álbum anidado. |
| Creado | `library/sections/genres/GenresView.kt` | Conecta índice de género y ruta de detalle. |
| Creado | `library/sections/genres/GenreDetailView.kt` | Resuelve género y su orden guardable por incorporación. |
| Creado | `library/sections/folders/FoldersView.kt` | Conecta índice de carpetas y destino por clave de procedencia. |
| Creado | `library/sections/folders/FolderDetailView.kt` | Resuelve carpeta y su orden guardable sin intervenir en el acceso SAF. |
| Creado | `library/sections/playlists/PlaylistsView.kt` | Coordina alta, edición, borrado, picker de canciones e índice/detalle. |
| Creado | `platform/ui/SoniqUiTags.kt` | Identificadores de automatización para colecciones y transporte. Las etiquetas de accesibilidad conservan su función. |
| Modificado | `library/LibraryView.kt` | Pila tipada, contrato de layout y despacho, con permisos, importación y sesión compartidos. |
| Modificado | `library/components/header/SoniqSettingsMenu.kt` | Conserva el cuerpo de ajustes y cede la apertura y el cierre a LibraryHeaderMenu. |
| Modificado | `library/sections/LibraryCollectionContent.kt` | Define el contrato común de layout, ausencia y las proyecciones compartidas de orden y acciones. |
| Modificado | `library/sections/songs/SoniqCollectionHeading.kt` | Identifica la cabecera real de colección completa, distinta de la de resultados de búsqueda. |
| Modificado | `library/components/miniplayer/SoniqMiniPlayer.kt` | Exporta la semántica estable de apertura, posición y Siguiente del mini. |
| Modificado | `player/soniq/SoniqPlayerHeader.kt` | El componente compartido de botón acepta semántica del control que lo utiliza. |
| Modificado | `player/soniq/SoniqPlayerView.kt` | Exporta la semántica del tiempo transcurrido en la hoja de reproductor. |
| Modificado | `player/soniq/SoniqTransportControls.kt` | Identifica Siguiente de la hoja completa, independiente del mini. |

No hubo archivos trasladados ni eliminados. Se trasladaron responsabilidades de `LibraryView` y `SoniqSettingsMenu` hacia los propietarios descritos en la tabla. Los modelos, permisos, esquemas, manifiesto, recursos, DataStore y servicios de reproducción mantienen su implementación. [Inventario Git y SHA-256 de iOS](build/stage6.1B/repos-final.json).

Se creó `SoniqUiEvidence.kt` en instrumentación para guardar evidencia y se modificaron `SoniqNavigationTest.kt` y `player/PlaybackSessionTest.kt`. La matriz, árbol, cobertura, roadmap y pendientes reflejan el estado 6.1 B. Los informes históricos se conservan y en `build/stage6.1B/baseline-docs` quedan copias de la matriz y el seguimiento previos.

## Validación y entrega

<!-- RESULTS START -->
Se aprobaron **tres pasadas consecutivas** de la suite general sobre el APK de entrega.

**16 unitarias aprobadas**, **8/8 casos condicionados** aprobados y **7 avisos de lint iguales al diagnóstico**. El detalle separa las corridas fallidas, las fases y los supuestos del runner. [QA-01](STAGE_6_1_B_QA_REPORT.md) · [Compilación](build/stage6.1B/gradle.log) · [Lint](build/stage6.1B/lint.txt).

**APK de depuración**. [SONIQ-6.1B-debug.apk](build/stage6.1B/SONIQ-6.1B-debug.apk) · [SHA-256](build/stage6.1B/SONIQ-6.1B-debug.apk.sha256).

`9e62cbfd07ac43f5423cadf5f185d285046465a6009a1d0cf91990da10584ec7`

Se verificaron rama, HEAD, estado y hashes de iOS. Git diff y revisión de cambios locales corresponden a Android2. [Verificación Git](build/stage6.1B/git-verificacion.log).
<!-- RESULTS END -->

La validación física del usuario es la puerta de salida de la etapa. Las correcciones visuales 6.1 C y las etapas 6.2 y 6.3 esperan autorización.
