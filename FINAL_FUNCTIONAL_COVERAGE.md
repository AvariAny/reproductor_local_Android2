# Cobertura funcional de SONIQ Android2

La aprobación física de 6.1 B.2 sigue vigente. 6.1 C añade evidencias de texto ampliado, teclado y TalkBack. 6.2 aporta mediciones repetibles de catálogo y reproducción en emulador. 6.3 registra la compatibilidad ejecutada y revisada y las pruebas del candidato por separado. Las demos continúan siendo ilustrativas. [Informe maestro](STAGE_6_CONSOLIDATED_REPORT.md).

La medición de 4.1 queda preservada: **21 de 38 implementadas, 13 parciales y 4 ausentes**. El código auditado en 6.1 muestra **32 implementadas dentro del alcance aprobado, 6 parciales y 0 ausentes**. «Implementada» significa que existe la ruta funcional de producción. Los fallos reproducidos, faltantes de evidencia y condiciones de cierre se conservan por separado. Una capacidad parcial puede tener UI, código o resultados preliminares y todavía carecer de un tramo esencial de su criterio.

El resultado funcional y la correspondencia estructural se miden por separado. El inventario estructural inicial de 78/127 y 74/92 evolucionó a 96/127 y 92/92 en B.1. No mide aprobaciones de pruebas, paridad visual por píxel, compatibilidad por versión, API 26, proveedores SAF, hardware o aceptación definitiva. El usuario comunicó **17** comprobaciones físicas satisfactorias para 5.1.1, **21** para 5.2 y **12** para 5.3. Se conserva cada bloque de aceptación por separado. [Matriz de archivos](FINAL_ARCHITECTURE_MATRIX.md) · [Registro de validación 6.1](STAGE_6_1_AUDIT_REPORT.md#ejecuciones-actuales).

**I** implementada en el alcance aprobado. **P** parcial. **F** ausente. Los resultados históricos se registran en la columna 4.1. La evidencia combina inspección de las rutas actuales, XML de pruebas JVM, instrumentación y capturas actuales, y menciona los históricos cuando son la única comprobación de un criterio.

| ID | Capacidad | 4.1 | 5.3 / diagnóstico 6.1 | Evidencia y condición restante |
| --- | --- | --- | --- | --- |
| CF-01 | Inventario y fundación Gradle/Compose | I | I | Se cotejaron los 128 Swift y 123 Kotlin, y se reconstruyeron ambos APK. AR-01 continúa para realinear propietarios. |
| CF-02 | Identidad Room y migraciones | I | I | `SoniqDatabase`, entidades y DAO. `CatalogMigrationTest` y `CatalogPersistenceTest`. Pendiente actualizar una instalación física en 6.3. |
| CF-03 | Importación de uno o varios documentos | I | I | `LibraryView` abre el picker y `LibraryViewModel` deriva a `SongDocumentImporter`. Falta ampliar API/proveedores. |
| CF-04 | Raíz persistente SAF y recorrido de subdirectorios | F | I | `FolderImportCoordinator` y `AudioTreeAccess`, raíz/exclusiones en Room. Figura en el cierre de 5.1.1. La ejecución actual de IM-01 en AVD limpio cubrió las cuatro fases de raíz, incluidos reinicio y desvinculación. Falta el fallo temporal de proveedor. |
| CF-05 | Permiso válido, movido, renombrado, perdido o borrado | P | I | `SongDocumentImporter`, `SafGrants` y `MediaCatalogReconciler`. La prueba MediaStore actual conserva identidad con movimiento y ausencia. Sigue abierta la cobertura de proveedores y soporte extraíble IM-02. |
| CF-06 | Recuperación con tamaño desconocido o superior a 64 MiB | P | I | Huella de lectura completa, sin límite de 64 MiB, y tratamiento de tamaño opcional en `AudioDocumentAccess` y reconciliación. Pruebas JVM de huella y evidencia histórica de M4A grande. Falta repetir combinaciones de proveedor y tamaño omitido IM-03. |
| CF-07 | MP3, FLAC, M4A y procedencia/fallback de metadatos | I | I | `AudioMetadataAccess`, `FLACMetadataReader`, `SongNameParser`, `CatalogMetadataTest` y tres formatos visibles en Canciones. Compatibilidad de todos los códecs/proveedores sigue abierta. |
| CF-08 | Carátula de pista, álbum y reserva | I | I | Precedencia en los modelos, `ArtworkFiles` y SONIQ. `CatalogMetadataTest`. La prueba a presión corresponde a PF-02. |
| CF-09 | Archivos parciales, corruptos o formatos rechazados | P | P | Filtros y manejo de fallos localizados. Falta corpus de corrupción y verificar lotes truncados/lectura interrumpida, IM-04. |
| CF-10 | Progreso, cancelación y reintento de lote | P | I | `FolderImportCoordinator`, `SoniqFolderImport`, estados de `LibraryViewModel`. Progreso y cancelación de 5.1. Se repitió la fase de cancelación en AVD limpio. La preparación de datos y escala formal PF-01 siguen abiertas. |
| CF-11 | Estadísticas conocidas por pista y catálogo | I | I | Cálculo en `LibraryModels`, indicadores en Canciones y Perfil. Datos desconocidos conservan nulabilidad. |
| CF-12 | Procedencia y grupos de carpeta | P | I | `Song.sourceFolder`, `LibraryModels`, índices y detalles. Capturas de Carpetas actuales. Conservar diferencias de orígenes SAF/MediaStore IM-06. |
| CF-13 | Búsqueda por título y estados | I | I | Filtro en `SoniqSongsView`. Captura de búsqueda sin resultados y captura de catálogo, `CatalogMetadataTest`. |
| CF-14 | Favoritos desde fila y reproducción, orden y persistencia | I | I | `SongRowActions`, control del reproductor, `SoniqFavoritesView` y Room. Tests de colecciones. Evidencia visual actual de vacío. |
| CF-15 | CRUD de listas con título y descripción | I | I | `PlaylistEditorView`, `PlaylistDetailView`, Room y `CatalogCollectionsTest`. Creación y edición accesibles en el AVD. |
| CF-16 | Portada privada de lista, reemplazo y retirada | I | I | Picker en editor, persistencia privada, `CatalogCollectionsTest`. Verificar variantes de selector/formatos en 6.3. |
| CF-17 | Membresía, orden, duplicados y borrado relacional | I | I | `PlaylistDao`, transacciones de `SongLibrary` y `CatalogCollectionsTest`. |
| CF-18 | Álbum y artista: agrupación y detalle | I | I | `LibraryModels`, las cuatro vistas SONIQ y navegación artista → álbum capturada. |
| CF-19 | Género y detalle derivados de metadatos | I | I | `LibraryModels`, `SoniqGenresView` y `SoniqGenreDetailView`, capturas actuales. |
| CF-20 | Orden contextual idéntico a filas | P | I | `LibraryView.detailSongs` es la misma proyección para menú y detalle. `LibrarySongActions` promueve los UUID elegibles. La regresión NV-02 debe seguir exigiendo las dos direcciones y homónimos. Véase ejecución actual. |
| CF-21 | Siete secciones, detalle, regreso y mini persistente | I | I | Siete capturas y artista → álbum actual, `SaveableStateHolder` por ruta. Las pruebas automáticas y conservación de estados al anidar se registran en NV-01. |
| CF-22 | Mini, reproductor, barra y estado único | I | I | Un servicio Media3, `PlayerViewModel` proyecta sesión. Capturas, gestión de accesibilidad y pruebas de transporte. |
| CF-23 | Cola real, historial, arrastre y autoscroll | I | I | `PlaybackQueue`, `SoniqQueueView`, pruebas JVM y la regresión instrumentada de arrastre. Véase estado de ejecuciones. El orden de UI durante gesto es transitorio. |
| CF-24 | Aleatorio, repetición, anterior y fin natural | I | I | Siete unitarias de `PlaybackQueueTest`, callbacks de sesión y restauración aleatoria instrumentada. |
| CF-25 | Quitar de Recientes, checkpoint y restaurar pausado | I | I | `AudioPlayerService.onTaskRemoved`, preferencias y reinicio real del AVD con 21.543 ms y orden restaurados. El caso UI exacto de Recientes se contabiliza aparte. |
| CF-26 | Controles externos, foco e interrupciones | I | I | MediaSession, ExoPlayer y tests de foco/sesión. Transporte físico completo en RP-03. |
| CF-27 | Rutas físicas, cable y Bluetooth | P | P | `AudioOutputAction` abre selector Android. Evidencia AVD de salida disponible. Falta matriz de hardware en RP-03/QA-01. |
| CF-28 | Vertical y adaptación de presentación | I | I | Manifest en vertical y límites Compose. Comparativa compacta separada en VS-01/QA-02. Estas pruebas no equivalen a todos los formatos. |
| CF-29 | Portadas correctas al cambiar rápido y pulsación | I | I | `ArtworkFiles`, `SoniqClickable`, pruebas de arte y evidencia de etapa 3.1. Secuencia formal de 100 cambios y presión de memoria pendiente PF-02. |
| CF-30 | SONIQ activo y diseño centralizado | P | I | `PlayerTheme`, `LibraryComponent`, `ThemeStore`. Ajuste y persistencia en log del reinicio. |
| CF-31 | Demos estáticas Neon/Aurora y selector | F | I | `ThemePickerView` y `ThemePreviewView`. Capturas y aceptación física reportada de 5.3. Standard permanece diferido. |
| CF-32 | Perfil con nombre y persistencia local | F | I | `LocalProfileStore`, `LocalProfileView`, DataStore, captura y pruebas de perfil. |
| CF-33 | Avatar, selección, recorte, sustitución y retirada | F | I | `ProfileEditorView`, `ProfilePhotoAccess` y JPEG local de 512 × 512 verificado tras reinicio. Matriz de imagen/proveedor pendiente. |
| CF-34 | Ajustes, estadísticas y ecualizador informativo | P | I | `SoniqSettingsMenu`, `SoniqProfileView`, `EqualizerInfoView` y capturas Android. El ecualizador sigue siendo informativo. |
| CF-35 | Fidelidad visual de detalles, vacíos y formularios | P | P | Comparación completa de rutas y 15 originales disponibles. Persisten diferencias de presentación, IME y falta de corpus común. VS-01/02. |
| CF-36 | Accesibilidad, contraste y TalkBack | P | P | Etiquetas y semántica inspeccionadas, evidencia de texto ampliado y estados. A 2× el estado de la tarjeta Canciones se quiebra letra por letra y el encabezado del editor de perfil parte una palabra. Falta TalkBack físico, foco/contraste y controles alternativos. QA-02. |
| CF-37 | Perfil formal de escala, disco, memoria, IPC y energía | P | P | 100 y 1.000 pistas son evidencia preliminar de 5.1. Auditoría formal PF-01–03 queda reservada a 6.2. |
| CF-38 | API 26 y matriz física, distribución y privacidad | P | P | AVD API 37, lint actual y aceptación física anterior por etapas. Falta repetición multiversión, privacidad, instalación y candidata. QA-01/03. |

[Resultados de ejecución y ocho casos condicionados](STAGE_6_1_AUDIT_REPORT.md#ejecuciones-actuales) · [Plan con criterios de aceptación](STAGE_6_1_CORRECTION_PLAN.md) · [Pendientes y evidencia histórica](PENDING_TASKS.md).

## Verificación de 6.1 B

La etapa recupera once propietarios de responsabilidades existentes y alcanza 85/92 equivalencias estructurales. La cobertura funcional conserva **32 implementadas, 6 parciales y 0 ausentes**. Se aprobaron **tres pasadas consecutivas** de la suite general sobre el APK de entrega. Se verificaron 8/8 casos condicionados con su configuración correspondiente. La medición preliminar y la validación física tienen criterios separados. [Resultados actuales de 6.1 B](STAGE_6_1_B_QA_REPORT.md) · [Matriz de archivos](FINAL_ARCHITECTURE_MATRIX.md).

## Verificación de 6.1 B.1

**32 implementadas, 6 parciales y 0 ausentes** en los 38 recorridos funcionales del inventario operativo. AR-01 cambia la correspondencia de archivos a **92/92** en el alcance reducido y **96/127** en el original. BUG-01, UI-01 y UX-01/02 cambian comportamiento de recorridos ya contabilizados. Standard, Neón y Aurora tienen cobertura operativa futura pendiente. [Matriz de archivos](FINAL_ARCHITECTURE_MATRIX.md) · [Validación de B.1](STAGE_6_1_B_1_QA_REPORT.md).

## Evidencia de 6.1 C, 6.2 y 6.3

| Recorridos | Evidencia nueva | Cobertura parcial o validación pendiente |
|---|---|---|
| CF-29, portadas | Secuencia de 100 cambios de pistas MP3, FLAC y M4A. Se midieron la decodificación y el uso del caché con corpus aislado. [Banco](STAGE_6_2_BENCHMARK_REPORT.md). | Observación visual de cada salto y corrección del parpadeo en la etapa posterior. |
| CF-35–36, fidelidad y accesibilidad | Se corrigieron la fragmentación de SIN CONEXIÓN y del título del editor de perfil. Se comprobaron layouts a 100 %, 130 % y 200 %, el IME del perfil y el foco inicial de TalkBack. [Accesibilidad](STAGE_6_1_C_ACCESSIBILITY_REPORT.md) · [QA de C](STAGE_6_1_C_QA_REPORT.md). | Corpus visual común, foco completo y validación física. |
| CF-37, rendimiento | Room en tres tamaños hasta 10.000 registros, SAF real de 500 audios, estrés de transporte y mediciones comparables de navegación. [Banco](STAGE_6_2_BENCHMARK_REPORT.md). | Uso prolongado de catálogos reales, energía y rendimiento físico. |
| CF-38, candidata y compatibilidad | Pruebas en API 36 y 37, actualización en sitio, reglas de transferencia y regresión de privacidad de MediaSession. [Matriz](STAGE_6_3_COMPATIBILITY_MATRIX.md) · [QA](STAGE_6_3_QA_REPORT.md). | APIs sin imagen, periféricos físicos, firma de distribución y validación del usuario. |
