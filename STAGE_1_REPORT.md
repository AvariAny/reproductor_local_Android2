# SONIQ Android2 — Informe de etapa 1

## Entrega

Primer recorrido de Canciones en un módulo `app`, namespace y application ID `mx.musicalesdoris.soniq`, API mínima 26 y compile/target 35. El selector SAF abre archivos individuales o múltiples. Room registra cada documento por identidad de proveedor y conserva un UUID propio. Preferences DataStore guarda la pista seleccionada y lee el ID de tema. Al iniciar en frío, la pista guardada se prepara en pausa. La importación nueva selecciona la primera pista añadida, como en iOS.

`AudioPlayerService.kt` administra un ExoPlayer y una MediaSession bajo un servicio de reproducción. `NowPlayingController.kt` configura la sesión y la entrada de comandos. Compose observa al cliente MediaController. El minirreproductor y controles externos actúan sobre esa sesión. Se implementó SONIQ primero, con los IDs `soniq`, `neon` y `aurora`. Neón será el predeterminado cuando exista su diseño Android.

## Versiones y entorno

| Elemento | Versión exacta | Motivo |
|---|---|---|
| AGP, wrapper y Build Tools | 8.8.0, Gradle 8.10.2 y Build Tools 35.0.0 | Combinación estable compatible con SDK 35 y con el Gradle instalado. [Compatibilidad oficial](https://developer.android.com/build/releases/agp-8-8-0-release-notes) |
| JDK del proceso Gradle y destino JVM | JetBrains Runtime 21.0.11+1-b1163.125, destino 17 | JDK 21 disponible y probado con el wrapper. Java y Kotlin generan bytecode para 17 |
| Kotlin, plugin Compose, KSP | 2.1.10, 2.1.10, 2.1.10-1.0.31 | El plugin Compose sigue la versión de Kotlin y KSP se alinea con ese compilador |
| Compose | BOM 2025.05.01, Foundation 1.8.2, Material3 1.3.2 | BOM estable con versiones alineadas. [BOM de Compose](https://developer.android.com/develop/ui/compose/bom) |
| Integración AndroidX | Activity Compose 1.10.1, Lifecycle Runtime Compose 2.9.1 | Activity result contracts y observación de estado según ciclo de vida |
| Media3 | ExoPlayer y Session 1.7.1 | Una versión estable para ambas piezas, con servicio y controles nativos. [Notas de Media3](https://developer.android.com/jetpack/androidx/releases/media3) |
| Room | Runtime y compiler 2.7.2 | Room con KSP, DAO suspendidos y esquema exportado. [Notas de Room](https://developer.android.com/jetpack/androidx/releases/room) |
| Preferences DataStore | 1.1.7 | Persistencia de selección con flujos y una instancia por proceso. [Notas de DataStore](https://developer.android.com/jetpack/androidx/releases/datastore) |
| Pruebas | JUnit 4.13.2, AndroidX JUnit 1.2.1, AndroidX Runner 1.6.2 | Pruebas JVM del parser e instrumentación real de Room |
| Entorno de dispositivo | Pixel 4a x86_64, API 37 | AVD abierto en modo de solo lectura. No se utilizó el teléfono físico conectado al host |

Se fijaron versiones estables compatibles con el SDK 35 disponible. Lint avisa de actualizaciones posteriores. El wrapper de Gradle y los archivos de configuración registran las versiones reproducibles del proyecto.

## Verificación estructural

- **Cumplimiento · 29 de 29 archivos Kotlin** cotejados con el árbol del plan. Incluye 18 equivalentes Swift, 9 auxiliares de producción y 2 archivos de prueba. 17 de los 18 equivalentes conservan literalmente nombre base y jerarquía. `MainActivity.kt` es la excepción nativa autorizada.
- **Avance · 18 de 127 equivalentes Kotlin previstos, 14,17 %**. Cada archivo de esta tabla implementa la responsabilidad necesaria para la etapa 1. Este porcentaje mide archivos presentes, no paridad funcional de sus flujos futuros.
- **Paridad funcional ·** los resultados se registran por caso de prueba. La cobertura visual de los tres temas y las colecciones completas pertenece a otras etapas.

Las rutas Kotlin de producción parten de `app/src/main/java/mx/musicalesdoris/soniq/`. Las rutas Swift parten de `ReproductorLocal/` en el checkout iOS auditado.

| Swift de referencia | Kotlin implementado | Responsabilidad y adaptación |
|---|---|---|
| `ContentView.swift` | `ContentView.kt` | Raíz de biblioteca, reproductor y tema. |
| `Library/Components/Header/SoniqAppHeader.swift` | `library/components/header/SoniqAppHeader.kt` | Cabecera SONIQ y acción visible para importar. El menú completo pertenece a etapas posteriores. |
| `Library/Components/MiniPlayer/SoniqMiniPlayer.swift` | `library/components/miniplayer/SoniqMiniPlayer.kt` | Pantalla digital, tiempo, pausa y siguiente. El acceso al reproductor completo queda pendiente. |
| `Library/Components/Song/SoniqSongArtwork.swift` | `library/components/song/SoniqSongArtwork.kt` | Arte decorativo estable y distintivo de formato. La portada incrustada se amplía en etapa 2. |
| `Library/Components/Song/SoniqSongRow.swift` | `library/components/song/SoniqSongRow.kt` | Fila seleccionable, título, artista y duración. Las acciones de favoritos y borrado quedan para sus etapas. |
| `Library/LibraryView.swift` | `library/LibraryView.kt` | Compone Canciones, avisos, selector múltiple y minirreproductor. |
| `Library/Sections/LibraryEmptySectionView.swift` | `library/sections/LibraryEmptySectionView.kt` | Estado vacío de Canciones. |
| `Library/Sections/Songs/SoniqLibraryStatsCard.swift` | `library/sections/songs/SoniqLibraryStatsCard.kt` | Conteo y tamaño cuando todos los archivos tienen tamaño conocido. |
| `Library/Sections/Songs/SoniqSongsView.swift` | `library/sections/songs/SoniqSongsView.kt` | Listado real ordenado con selección por UUID. |
| `Library/Song.swift` | `library/Song.kt` | Modelo observable a partir de Room, con URI de origen y procedencia de título y artista. |
| `Library/SongLibrary.swift` | `library/SongLibrary.kt` | Catálogo, importación, deduplicación e identidad. Persistencia, SAF y lectura se delegan a los adaptadores Android. |
| `Library/SongNameParser.swift` | `library/SongNameParser.kt` | Limpieza y precedencia de etiquetas, con respaldo de artista y título a partir del nombre. |
| `MyApp.swift` | `MainActivity.kt` | Entrada nativa, edge-to-edge y retención de ViewModels. |
| `Player/AudioPlayerService.swift` | `player/AudioPlayerService.kt` | Único ExoPlayer y autoridad de la cola del catálogo; servicio Android de reproducción. |
| `Player/NowPlayingController.swift` | `player/NowPlayingController.kt` | Una MediaSession y metadatos del sistema. Restringe la selección por ID al cliente del mismo UID. |
| `Player/PlayerViewModel.swift` | `player/PlayerViewModel.kt` | Expone la proyección de reproducción y reenvía acciones al controlador Media3. |
| `Themes/PlayerTheme.swift` | `themes/PlayerTheme.kt` | ID estable para los tres temas y paleta SONIQ funcional. |
| `Themes/ThemeStore.swift` | `themes/ThemeStore.kt` | Resuelve el tema a partir del ID persistido y usa SONIQ mientras Neón no está disponible. |

| Auxiliar Android implementado | Responsabilidad |
|---|---|
| `library/LibraryViewModel.kt` | Expone estado observable de la biblioteca y acciones sobre SongLibrary. El análogo iOS combina @ObservedObject con estado de SwiftUI. |
| `platform/AppContainer.kt` | Instancias de Room, DataStore y stores compartidas por la Activity y el servicio en el mismo proceso. |
| `platform/documents/AudioDocumentAccess.kt` | Selector a través de su contrato, permiso persistente de lectura, identidad de documento, apertura con ContentResolver y metadatos de procedencia. |
| `platform/media/AudioMetadataAccess.kt` | Duración y etiquetas comunes de archivo, mediante las API validadas con los archivos de prueba. SongLibrary usa el lector nativo para la carga inicial de título, artista y duración. El análisis FLAC avanzado queda en etapa 2. |
| `platform/media/MediaSessionConnection.kt` | Conexión MediaController del cliente Compose con ciclo de vida. Libera la conexión propia sin controlar la vida del motor. |
| `platform/storage/CatalogDao.kt` | Consultas, escritura y observación de pistas. |
| `platform/storage/CatalogEntities.kt` | Entidades de pista y entradas relacionales de listas en etapa 4. Conserva Song y Playlist como modelos del espejo. |
| `platform/storage/SoniqDatabase.kt` | Instancia y esquema. Las tablas de listas se incorporan en su etapa. |
| `platform/storage/SoniqPreferences.kt` | Una instancia y sus claves. ThemeStore y LocalProfileStore conservan la lógica de sus preferencias. |
| `app/src/test/java/mx/musicalesdoris/soniq/library/SongNameParserTest.kt` | Tres pruebas de precedencia, respaldo y metadato ausente. |
| `app/src/androidTest/java/mx/musicalesdoris/soniq/library/CatalogPersistenceTest.kt` | Identidad y reabertura real de Room, duplicado y dos documentos homónimos. |

## Árbol implementado

Incluye los archivos del proyecto y el esquema Room. Los APK, capturas y resultados de ejecución están bajo carpetas ignoradas.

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
├── app/
│   ├── build.gradle.kts
│   ├── schemas/
│   │   └── mx.musicalesdoris.soniq.platform.storage.SoniqDatabase/
│   │       └── 1.json
│   └── src/
│       ├── androidTest/
│       │   └── java/
│       │       └── mx/
│       │           └── musicalesdoris/
│       │               └── soniq/
│       │                   └── library/
│       │                       └── CatalogPersistenceTest.kt
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/
│       │   │   └── mx/
│       │   │       └── musicalesdoris/
│       │   │           └── soniq/
│       │   │               ├── ContentView.kt
│       │   │               ├── MainActivity.kt
│       │   │               ├── library/
│       │   │               │   ├── LibraryView.kt
│       │   │               │   ├── LibraryViewModel.kt
│       │   │               │   ├── Song.kt
│       │   │               │   ├── SongLibrary.kt
│       │   │               │   ├── SongNameParser.kt
│       │   │               │   ├── components/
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
│       │   │               │           ├── SoniqLibraryStatsCard.kt
│       │   │               │           └── SoniqSongsView.kt
│       │   │               ├── platform/
│       │   │               │   ├── AppContainer.kt
│       │   │               │   ├── documents/
│       │   │               │   │   └── AudioDocumentAccess.kt
│       │   │               │   ├── media/
│       │   │               │   │   ├── AudioMetadataAccess.kt
│       │   │               │   │   └── MediaSessionConnection.kt
│       │   │               │   └── storage/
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


## Decisiones, errores corregidos y límites

- Descargas devolvió dos IDs SAF, uno `raw:` y otro `msf:`, para el mismo archivo. La primera prueba produjo un duplicado. El importador conserva la clave por proveedor y documento, y ante candidatos del mismo nombre y tamaño compara dispositivo e inodo de sus descriptores regulares. La identidad física se usa en el momento y no se persiste. Los homónimos separados conservan sus UUID. La segunda autorización de un alias que se descarta se libera. [API de archivos de Android](https://developer.android.com/reference/android/system/Os#fstat(java.io.FileDescriptor)).
- Los proveedores que exponen tuberías o recursos sin identidad física verificable siguen usando la identidad SAF que proporcionan. Una URI revocada o movida puede volver inaccesible la pista. [Almacenamiento compartido de Android](https://developer.android.com/training/data-storage/shared/documents-files).
- Room rechazó el cierre de la BD con `use` en la prueba Kotlin. Se corrigió con cierre explícito. Lint exigió los valores `SessionError` y el opt-in de Media3 en los puntos de integración. Se ajustaron sin deshabilitar las comprobaciones.
- El primer arranque del AVD mostró un aviso de System UI. En el AVD aislado se redujo la resolución lógica y se repitió la prueba. El automatizador de UI también se ajustó para esperar a DocumentsUI y reconocer los estados multimedia etiquetados de API 37.
- Las etiquetas comunes disponibles se leen al importar y se marca si título y artista provienen del archivo o del nombre. La lectura ampliada de FLAC, búsqueda, agrupaciones, cola avanzada, más temas y demás pantallas permanecen en sus etapas. La regla aprobada para la futura agrupación de artista es la observada en Swift. Selector de carpeta raíz, AirPlay, Cast, widgets y DSP quedaron fuera de la etapa.
- La API mínima 26 está declarada y se compiló con ella. Las pruebas de ejecución de este informe se limitan al emulador API 37. Quedan por cubrir una API mínima en ejecución, hardware real, rutas de salida físicas y proveedores remotos.

## Git y artefactos

- Android2 está en `main`, HEAD inicial `f88a4092e1fe5a58e71cc3000633604e61629848`. Los archivos de esta etapa se dejaron sin commit ni staging.
- iOS sigue limpio en `35552f75e306ffefc939609d7c697998f6716a61`. La ruta exacta `Reproductor_Local_Android` no estaba presente en este workspace y no fue tocada.
- [APK de depuración](app/build/outputs/apk/debug/app-debug.apk), [reporte HTML de lint](app/build/reports/lint-results-debug.html), [compilación y pruebas JVM](build/stage1/gradle-validation.log) y [prueba instrumentada](build/stage1/instrumented.log).

## Resultados de validación

Se reprodujeron tres tonos codificados de 95 s generados con FFmpeg, dos MP3 y un FLAC. Las pruebas abrieron los archivos con DocumentsUI en SAF y comprobó títulos, tamaños y estados efectivos de la sesión. [Evidencia de importación y reproducción](build/stage1/owned-import.log).

| Prueba | Resultado observado |
|---|---|
| `:app:assembleDebug` y `:app:assembleDebugAndroidTest` | Pasaron. Se instalaron los APK en API 37. |
| `:app:testDebugUnitTest` | Pasó. 3 pruebas del parser, 0 fallos. |
| `:app:lintDebug` | Pasó. 0 errores y 13 avisos. Diez sugieren dependencias más nuevas. Los otros corresponden a servicio exportado, reglas de copia de seguridad e icono de lanzamiento. La sesión restringe los comandos y valida al cliente en tiempo de ejecución. |
| Prueba instrumentada de Room | Pasó. AndroidJUnitRunner informó 1 prueba correcta. Comprobó que reabrir la base conserva los UUID y que un homónimo con identidad distinta se mantiene separado. |
| Instalación y apertura | Pasaron en el emulador API 37. Abrir mostró la pantalla Canciones. |
| Importación individual y múltiple | Pasaron. Primero se importó un MP3 y después se añadieron un FLAC y otro MP3 con selección múltiple. |
| Importación duplicada y URI alternativo | Pasaron tras corregir la identidad física local. La reimportación conservó tres entradas en el catálogo limpio. El caso de alias se repitió sobre el catálogo diagnóstico. [Prueba del alias](build/stage1/alias-validation.log). |
| Reproducción MP3 y FLAC | Pasaron. La sesión publicó los títulos de los archivos reales en estado `PLAYING`. El FLAC avanzó y pudo pausarse y reanudarse. |
| Pausa y reanudación en la app | Pasaron. El MP3 cambió de `PLAYING` a `PAUSED` y volvió a `PLAYING` desde el minirreproductor. |
| Rotación y cierre/reapertura de Activity | Pasaron. Se observó un giro real y la misma pista activa. Android registró `performDestroy` de MainActivity. La sesión siguió activa en primer plano y se mantuvo al volver a abrir la app. |
| Bloqueo, segundo plano y controles externos | Pasaron. Con la pantalla bloqueada el FLAC siguió avanzando de aproximadamente 13,8 a 18,3 s. Los comandos del sistema cambiaron la sesión a `PAUSED` y de nuevo a `PLAYING`. |
| Arranque frío de la app | Pasó. Tras detener el proceso, Room devolvió tres canciones y se recuperó el FLAC seleccionado en `PAUSED` con posición inicial. |
| Reinicio de Android y permiso SAF | Pasaron en SoniqStage1. Se apagó y arrancó el mismo AVD con su disco intacto y cambió el ID de arranque del kernel. Conservó tres canciones y preparó el FLAC en pausa. Se reprodujo otra vez sin solicitar permiso y avanzó a 2,06 s antes de pausar. [ID de ambos arranques](build/stage1/boot-id.log) · [Verificación](build/stage1/reboot-verified.log). |
| `git diff --check` y `git diff --cached --check` | Pasaron. Se revisaron también los espacios finales en los archivos nuevos de texto, ya que Git los muestra sin seguimiento. |

[Evidencia del ciclo de vida y controles externos](build/stage1/lifecycle.log) · [Captura de Canciones vacía](build/stage1/SONIQ-canciones-vacia.png) · [Captura de Canciones con MP3 y FLAC](build/stage1/SONIQ-canciones.png) · [Captura tras el reinicio con la pista en pausa](build/stage1/SONIQ-reinicio-en-pausa.png).
