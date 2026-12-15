# SONIQ Android2 — Informe de etapa 2

## Catálogo y metadatos

Room observa el catálogo. Cada pista conserva UUID, fecha de importación e identidad del documento SAF. La búsqueda utiliza solo el título e ignora diferencias de mayúsculas y acentos. La biblioteca publica conteo, tamaño y duración acumulada cuando están disponibles los datos necesarios. La agrupación base conserva álbum por título y artista, artista normalizado, género declarado y carpeta cuando el proveedor devuelve procedencia comprobable. Las pistas sin género o álbum quedan fuera de esos grupos.

Al volver a primer plano se comprueba si se pueden abrir los documentos y se completan las etiquetas de registros migrados. El botón **Actualizar metadatos** vuelve a leer las pistas accesibles en segundo plano. Las pistas inaccesibles conservan identidad y registro. Desde una fila sin acceso se puede abrir SAF de nuevo. La recuperación desde una fila acepta la misma clave de documento o, si cambia proveedor o URI, comprueba SHA-256 del contenido completo contra la pista elegida. Se calcula fuera del hilo principal para archivos de hasta 64 MiB. Una URI que ya pertenece a otro registro requiere conservar ambos registros existentes. El hash se usa en recuperación explícita, con el UUID que eligió el usuario. El importador conserva la comprobación de dispositivo e inodo para detectar alias locales. No usa el nombre, el tamaño o las etiquetas como prueba única de identidad. [Storage Access Framework](https://developer.android.com/training/data-storage/shared/documents-files).

El orden de precedencia por campo es FLAC, etiquetas comunes y respaldo del nombre de archivo para título y artista. Room conserva el origen de esos dos valores. El arte sigue el orden de pista, otra pista de su álbum y respaldo SONIQ. Las imágenes aceptadas se decodifican con muestreo y se guardan en JPEG privado con escritura atómica. La vista carga miniaturas fuera del hilo principal. La actualización del catálogo conserva la sesión Media3 y ExoPlayer de la etapa 1.

## Regresión antes de editar

- Se revisó STAGE_1_REPORT.md y se exportó el inventario y los hashes de los archivos rastreados. [Inventario inicial](build/stage2/baseline-files.txt).
- Pasaron Gradle, la instrumentación Room y la prueba de arranque frío y reproducción FLAC del APK anterior. [Gradle](build/stage2/stage1-regression.log) · [Instrumentación](build/stage2/stage1-device-regression.log) · [Reproducción](build/stage2/stage1-playback-regression.log).
- Android2 partió de `ef9fc76f3e67f20b0fe8eb59608f62c1c6f4992f`. iOS se verificó limpio en `35552f75e306ffefc939609d7c697998f6716a61`. La ruta del Android original no existía en el workspace.
- Había 13 avisos de lint. Diez indican actualizaciones de bibliotecas. El aviso de servicio exportado corresponde a la entrada de controles del sistema, con validación de cliente por MediaSession. El de copias trata de reglas de transferencia Android 12+, donde un catálogo restaurado podría perder sus permisos SAF. El catálogo puede representar esas entradas como inaccesibles. El aviso de icono es visual. Se conservaron las versiones de la etapa 1.

## Evaluación de lectores

| Fuente | Evidencia |
|---|---|
| Android nativo, MP3 ID3 | Recuperó título Unicode, artista, álbum, género, pista de `3/9`, duración y una portada de 2800 × 1800. La imagen se almacenó muestreada y su miniatura se decodificó correctamente. |
| Android nativo, FLAC | En el FLAC con `Ána`, `Björk` y `ÁNA`, devolvió solo `ÁNA`. Expuso una sola portada sin tipo. |
| Media3 1.7.1, FLAC | Su API de metadatos expuso ocho comentarios y ambas imágenes en el archivo válido. El extractor utiliza una API marcada inestable y delega el bloque Vorbis a la lectura del encabezado completo. [Código de Media3 1.7.1](https://raw.githubusercontent.com/androidx/media/1.7.1/libraries/extractor/src/main/java/androidx/media3/extractor/FlacMetadataReader.java). |
| Lector específico, FLAC | Aplica el comportamiento Swift a artista múltiple, ALBUMARTIST de respaldo y portada frontal. Limita bloques, imágenes y bytes de lectura. Conservó una etiqueta válida en un bloque parcialmente corrupto. Si una portada frontal es inválida, prueba la secundaria disponible. |

La extracción común sigue en `MediaMetadataRetriever`. El lector específico se añadió para dar prioridad a campos FLAC y conservar datos válidos frente a bloques parciales, con límites de memoria y sin abrir una segunda sesión multimedia. No se incorporaron dependencias. [Prueba comparativa](build/stage2/readers.log) · [API de Android](https://developer.android.com/reference/android/media/MediaMetadataRetriever).

## Esquema Room

La migración 1 → 2 agrega álbum, género, pista, clave y etiqueta de carpeta, nombre de portada, disponibilidad y marca de escaneo. La migración 2 → 3 agrega la huella opcional y vuelve a marcar los registros para actualizarla cuando conservan acceso. Ambas mantienen tabla, índice único, UUID, URI y fecha. Los registros nuevos se rellenan al importar. Los migrados quedan pendientes de escaneo hasta que el archivo pueda abrirse. Se probó la migración del esquema exportado y la actualización real sobre las tres entradas del APK anterior. Cada una conservó UUID, URI y fecha. [Base anterior](build/stage2/stage1-before-upgrade.json) · [Base migrada](build/stage2/stage2-migrated.json).

## Estructura y archivos

Hay **23 de 127 equivalentes Swift previstos** en el alcance acumulado, cinco más que en la etapa 1. Veintidós conservan nombre y jerarquía. La excepción autorizada sigue siendo `MainActivity.kt`. Los 33 archivos Kotlin de producción coinciden con la matriz, incluidos los 10 auxiliares Android. La métrica estructural se mantiene separada de las verificaciones de comportamiento. [Matriz de paridad](IOS_ANDROID_PARITY.md).

| Swift bajo `ReproductorLocal/` | Kotlin bajo `app/src/main/java/mx/musicalesdoris/soniq/` | Estado |
|---|---|---|
| `Library/LibraryView.swift` | `library/LibraryView.kt` | Modificado · directa |
| `Library/Song.swift` | `library/Song.kt` | Modificado · directa |
| `Library/SongLibrary.swift` | `library/SongLibrary.kt` | Modificado · parcial |
| `Library/Components/Song/SoniqSongArtwork.swift` | `library/components/song/SoniqSongArtwork.kt` | Modificado · directa |
| `Library/Components/Song/SoniqSongRow.swift` | `library/components/song/SoniqSongRow.kt` | Modificado · directa |
| `Library/Sections/Songs/SoniqLibraryStatsCard.swift` | `library/sections/songs/SoniqLibraryStatsCard.kt` | Modificado · directa |
| `Library/Sections/Songs/SoniqSongsView.swift` | `library/sections/songs/SoniqSongsView.kt` | Modificado · directa |
| `Library/FLACMetadataReader.swift` | `library/FLACMetadataReader.kt` | Creado · parcial |
| `Library/LibraryModels.swift` | `library/LibraryModels.kt` | Creado · directa |
| `Library/Components/Album/EmbeddedArtworkView.swift` | `library/components/album/EmbeddedArtworkView.kt` | Creado · directa |
| `Library/Sections/Songs/SoniqCollectionHeading.swift` | `library/sections/songs/SoniqCollectionHeading.kt` | Creado · directa |
| `Library/Sections/Songs/SoniqSongSearchField.swift` | `library/sections/songs/SoniqSongSearchField.kt` | Creado · directa |

`SongNameParser.kt` conserva su normalización de la etapa 1 y participa en la precedencia sin cambios. `LibraryModels.kt` implementa los grupos usados por el catálogo. Los modelos y flujos de listas pertenecen a su etapa.

### Archivos auxiliares Android

- `library/LibraryViewModel.kt` · modificado.
- `platform/AppContainer.kt` · modificado.
- `platform/documents/AudioDocumentAccess.kt` · modificado.
- `platform/media/AudioMetadataAccess.kt` · modificado.
- `platform/storage/CatalogDao.kt` · modificado.
- `platform/storage/CatalogEntities.kt` · modificado.
- `platform/storage/SoniqDatabase.kt` · modificado.
- `platform/storage/ArtworkFiles.kt` · creado.
- `app/build.gradle.kts` incluye los esquemas exportados como recursos de instrumentación.
- `app/schemas/` contiene los esquemas 2 y 3 generados.
- `app/src/main/res/values/strings.xml` incorpora búsqueda, actualización, estados de acceso y arte.
- `CatalogMetadataTest.kt`, `CatalogMigrationTest.kt` y `SafRecoveryTest.kt` verifican lectores, grupos, arte, migración y el permiso real de un documento.
- Los siete audios codificados de `app/src/androidTest/assets/metadata/` se generaron localmente a partir de tonos y portadas sintéticas. No contienen música ni imágenes de usuarios.

### Árbol de Android2

Se muestran los archivos del proyecto. Los resultados y capturas viven en `build/stage2/`. El directorio ajeno a este cambio `design-reference/` se conservó.

```text
reproductor_local_Android2/
├── .gitattributes
├── .gitignore
├── AGENTS.md
├── ARCHITECTURE.md
├── CONTRIBUTING.md
├── DESIGN_SYSTEM.md
├── IOS_ANDROID_PARITY.md
├── IOS_AUDIT_REPORT.md
├── ROADMAP.md
├── STAGE_1_REPORT.md
├── STAGE_2_REPORT.md
├── app/
│   ├── build.gradle.kts
│   ├── schemas/
│   │   └── mx.musicalesdoris.soniq.platform.storage.SoniqDatabase/
│   │       ├── 1.json
│   │       ├── 2.json
│   │       └── 3.json
│   └── src/
│       ├── androidTest/
│       │   ├── assets/
│       │   │   └── metadata/
│       │   │       ├── album-no-cover.mp3
│       │   │       ├── albumartist-only.flac
│       │   │       ├── corrupt-fields.flac
│       │   │       ├── invalid-front.flac
│       │   │       ├── multi-front.flac
│       │   │       ├── tagged.mp3
│       │   │       └── untagged.flac
│       │   └── java/
│       │       └── mx/
│       │           └── musicalesdoris/
│       │               └── soniq/
│       │                   └── library/
│       │                       ├── CatalogMetadataTest.kt
│       │                       ├── CatalogMigrationTest.kt
│       │                       ├── CatalogPersistenceTest.kt
│       │                       └── SafRecoveryTest.kt
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/
│       │   │   └── mx/
│       │   │       └── musicalesdoris/
│       │   │           └── soniq/
│       │   │               ├── ContentView.kt
│       │   │               ├── MainActivity.kt
│       │   │               ├── library/
│       │   │               │   ├── FLACMetadataReader.kt
│       │   │               │   ├── LibraryModels.kt
│       │   │               │   ├── LibraryView.kt
│       │   │               │   ├── LibraryViewModel.kt
│       │   │               │   ├── Song.kt
│       │   │               │   ├── SongLibrary.kt
│       │   │               │   ├── SongNameParser.kt
│       │   │               │   ├── components/
│       │   │               │   │   ├── album/
│       │   │               │   │   │   └── EmbeddedArtworkView.kt
│       │   │               │   │   ├── header/
│       │   │               │   │   │   └── SoniqAppHeader.kt
│       │   │               │   │   ├── miniplayer/
│       │   │               │   │   │   └── SoniqMiniPlayer.kt
│       │   │               │   │   └── song/
│       │   │               │   │       ├── SoniqSongArtwork.kt
│       │   │               │   │       └── SoniqSongRow.kt
│       │   │               │   └── sections/
│       │   │               │       ├── LibraryEmptySectionView.kt
│       │   │               │       └── songs/
│       │   │               │           ├── SoniqCollectionHeading.kt
│       │   │               │           ├── SoniqLibraryStatsCard.kt
│       │   │               │           ├── SoniqSongSearchField.kt
│       │   │               │           └── SoniqSongsView.kt
│       │   │               ├── platform/
│       │   │               │   ├── AppContainer.kt
│       │   │               │   ├── documents/
│       │   │               │   │   └── AudioDocumentAccess.kt
│       │   │               │   ├── media/
│       │   │               │   │   ├── AudioMetadataAccess.kt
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
│       │   │               │   └── PlayerViewModel.kt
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
│                           └── library/
│                               └── SongNameParserTest.kt
├── build.gradle.kts
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

## Verificación de la etapa 2

| Comprobación | Evidencia |
|---|---|
| Gradle | `assembleDebug`, `testDebugUnitTest`, `lintDebug` y `assembleDebugAndroidTest` terminaron con éxito. Pasaron tres pruebas JVM. Lint registró 0 errores y los mismos 13 avisos. [Compilación](build/stage2/gradle-final.log) · [Lint](app/build/reports/lint-results-debug.html). |
| Instrumentación | Pasaron siete pruebas regulares de metadatos, normalización, portadas, grupos, migraciones y persistencia Room. Las siete muestras son archivos MP3 o FLAC reales creados a partir de un tono. [Instrumentación](build/stage2/instrumented-final.log). |
| Importación real y búsqueda | Se importaron MP3 con ID3, FLAC con comentarios Vorbis, artista múltiple, ALBUMARTIST y FLAC sin etiquetas. La consulta `orbita` encontró las pistas con `Órbita` en el título. La instrumentación también comprobó que una coincidencia solo en artista queda fuera. [Catálogo](build/stage2/stage2-imported.json) · [Búsqueda y recorrido](build/stage2/ui-final-cases.log). |
| Documentos homónimos y duplicados | Dos archivos `Igual.mp3` de carpetas distintas quedaron con UUID y claves SAF independientes. Al seleccionar el mismo `S2-01.mp3` desde otro proveedor, SONIQ avisó del duplicado. Se conservaron los 12 UUID existentes. [Homónimos](build/stage2/stage2-homonyms.json) · [Antes](build/stage2/stage2-before-duplicate.json) · [Después](build/stage2/stage2-duplicate.json). |
| Cancelación del selector | Al volver del selector sin elegir un archivo, el catálogo conservó íntegros sus 12 registros. [Cancelación](build/stage2/cancel-picker.log). |
| Portadas y datos dañados | Se verificaron imagen ID3 grande, portada FLAC frontal, portada secundaria válida y tema de respaldo. `S2-07.flac` se incorporó con portada secundaria pese a tener una frontal ilegible. `S2-06.flac` no quedó en el catálogo tras seleccionarlo. El ensayo del lector FLAC aislado recuperó su título válido e ignoró sus campos dañados. [Catálogo](build/stage2/stage2-direct.json) · [Instrumentación](build/stage2/instrumented-final.log). |
| Revocación y recuperación | Pasaron dos ejecuciones adicionales de instrumentación. Revocar el permiso dejó la fila y su UUID en la base. La reselección desde almacenamiento interno cambió la URI original de Descargas y conservó UUID, fecha, huella y número de registros. [Revocación](build/stage2/saf-alias-revoke.log) · [Confirmación](build/stage2/saf-alias-confirm.log). |
| Reinicio completo de Android | Cambió el identificador del kernel. El catálogo conservó sus 12 registros con UUID, URI y metadatos. El FLAC seleccionado se restauró en pausa y volvió a reproducirse con el control multimedia de Android. Una ejecución adicional de instrumentación confirmó que Android mantuvo el permiso de lectura de la URI recuperada. [Reinicio y reproducción](build/stage2/reboot-verification.log) · [Permiso tras reiniciar](build/stage2/persisted-grant-postboot.log). |
| Actualización durante reproducción | Se solicitó actualizar metadatos con el FLAC largo de la etapa 1 en reproducción. La misma sesión y pista siguieron avanzando y se pausaron desde Android. [Recorrido](build/stage2/emulator-catalog.log). |
| Migración sobre datos instalados | El APK anterior tenía tres pistas. Tras actualizar y abrir Android2 se comprobó la conservación de UUID, URI y fecha. La última instrumentación también crea el esquema 1 exportado y aplica las migraciones hasta 3. |
| Compatibilidad mínima | La configuración mantiene API 26. El SDK local solo contiene una imagen de sistema API 37 y no hay AVD con API 26. Las pruebas de ejecución se realizaron en API 37. |

### Errores corregidos y límites

Al perder un permiso, DocumentsUI devolvió la pista con otro identificador y un ensayo añadió otra fila al catálogo de diagnóstico. La recuperación dirigida ahora comprueba la clave SAF o los bytes del archivo contra la fila elegida. La prueba final usó un FLAC cuyo documento pasó de Descargas a almacenamiento interno. Los archivos mayores a 64 MiB y los proveedores que no permiten verificar todo el contenido se pueden volver a vincular cuando conservan una clave SAF fiable.

DocumentsUI conservó ubicaciones diferentes entre los selectores de uno y varios documentos. El recorrido se ajustó en el emulador para usar la ubicación visible y comprobar los permisos y la identidad persistida. Tras el reinicio, dos avisos del sistema del emulador interfirieron con la automatización de la interfaz. La prueba se completó por MediaSession, Room e instrumentación SAF. Las portadas se guardan en el espacio privado y los archivos de audio originales se abren para lectura. Queda pendiente comprobar el comportamiento en API 26 y con un proveedor SAF que omita el tamaño.

### Estado de Git

Los cambios de esta etapa están en el árbol de trabajo de Android2, con 19 archivos nuevos y 20 modificados. El HEAD sigue siendo el de la etapa 1. `git diff --check` pasó. El repositorio iOS conservó su HEAD y árbol de trabajo limpio. La ruta del Android original siguió ausente del workspace. El directorio `design-reference/` permaneció ajeno a los cambios.

### Artefactos

- [APK de depuración](app/build/outputs/apk/debug/app-debug.apk), SHA-256 `8B98602649C1810CF5D1F0B99E7C0C6E89352A262B182BF8106F156FFF175940`.
- [Catálogo SONIQ](build/stage2/SONIQ-catalogo-etapa2.png) y [búsqueda por título](build/stage2/SONIQ-catalogo-busqueda.png).
- [Canción sin acceso](build/stage2/SONIQ-catalogo-sin-acceso.png) y [permiso recuperado](build/stage2/SONIQ-catalogo-recuperado.png).
- [Catálogo tras el reinicio](build/stage2/SONIQ-catalogo-reinicio.png).

