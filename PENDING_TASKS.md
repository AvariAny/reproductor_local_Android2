
# Pendientes de SONIQ Android2

Fecha de corte 15 de diciembre de 2026. [Auditoría 4.1](FINAL_AUDIT_REPORT.md) · [Matriz de archivos](IOS_ANDROID_PARITY_FINAL_AUDIT.md) · [Plan definitivo](FINAL_ROADMAP.md).

Las tablas de prioridad y cobertura conservan la línea de base de la auditoría 4.1. Cada seguimiento posterior registra la implementación y la aceptación por el mismo ID. [Estado de 5.2](#seguimiento-de-la-etapa-52).

**Crítica** bloquea por integridad de datos. **Alta** bloquea el recorrido SONIQ o la aceptación de la candidata. **Media** exige corrección o decisión documentada según evidencia. **Baja** mejora mantenibilidad y mantenimiento del inventario con las funciones ya verificadas. Los IDs enlazan el plan con la evidencia. Los archivos Kotlin se nombran por su responsabilidad y sus rutas completas constan en la matriz.

## Crítica

| ID y tarea | Evidencia y Swift de referencia | Kotlin afectado | Dependencias | Aceptación y pruebas |
|---|---|---|---|---|
| IM-01 · Importación recursiva y reescaneo de raíz SAF | Solo `OpenMultipleDocuments` y `OpenDocument` de recuperación en `LibraryView`. Swift `SongLibrary.chooseMusicFolder/scanMusicFolder` y `LibraryView`. | `platform/documents/AudioDocumentAccess.kt`, `SongLibrary.kt`, `LibraryViewModel.kt`, ajustes SONIQ y persistencia de raíz/exclusiones por diseñar | IM-02, IM-03, IM-05 | Usar contrato OpenDocumentTree con permiso de lectura y recorrido por IDs fuera del hilo principal. Proveedor sin columnas opcionales y árbol profundo. Iterar, marcar e identificar. Reescaneo idempotente, no borrar filas por fallos de E/S ni reintroducir exclusiones. Cambiar o desvincular raíz conserva datos y archivos. Verificar Android 26 y 30+, proveedor restrictivo, varias raíces anidadas y reinicio. |
| IM-02 · Identidad y permisos ante cambio de URI o de proveedor | `SongLibrary.importSong` confirma un alias por documento o huella. Tras actualizar la URI, el ramo Recovered carece de liberación de un grant previo que aún figure como persistido. Swift `SongLibrary.resolveSourceURL` trata bookmarks obsoletos. | `SongLibrary.kt`, `AudioDocumentAccess.kt`, `CatalogDao.kt`, futuro vínculo raíz/documento | Ninguna. Define identidad antes de IM-01. | Tras reconcesión con documento movido/renombrado validar UUID, favoritos y membresías. Soltar solo grants huérfanos después del commit y conservar grants compartidos. Casos fuente borrada, revocada, índice SAF que cambia, homónimos e importación simultánea. Mantener originales. |

## Alta

| ID y tarea | Evidencia y Swift de referencia | Kotlin afectado | Dependencias | Aceptación y pruebas |
|---|---|---|---|---|
| IM-03 · Proveedor sin tamaño y recuperación por contenido grande | `AudioDocumentAccess.describe` tolera tamaño nulo. `contentSha256` lee bloques de 64 KiB y corta a 64 MiB. Swift `SongLibrary` conserva procedencia y puede resolver el bookmark de origen. | `AudioDocumentAccess.kt`, `SongLibrary.kt`, `CatalogDao.kt`, `CatalogMetadataTest.kt` para las nuevas pruebas | IM-02 | Medir lectura autocancelable con tamaños desconocido, inexacto y >64 MiB. Definir estrategia incremental con presupuesto, sin hashes parciales como prueba única. Cotejar proveedor por stream y homónimo de mismo tamaño. UUID idéntico tras mover contenido verificable. |
| IM-05 · Progreso, cancelación y reintento de lotes | `LibraryViewModel.importSongs` publica booleano y resultado final. Swift `SongLibrary.importSongs` conserva resultados parciales y refresco. | `LibraryViewModel.kt`, `SongLibrary.kt`, `LibraryView.kt` | IM-01, IM-02 | Progreso con conteos, cancelación sin bloquear UI, persistencia consistente de archivos ya confirmados, rescaneo reanudable y protección de permisos. Prueba con fallo en mitad de lote, URI bloqueada, cancelar y reintentar, más música en curso. |
| NV-02 · Unificar orden de reproducción con la vista | `LibraryView` arma acciones de cabecera de género/carpeta siempre por fecha descendente, mientras sus detalles permiten invertir y reproducen ese orden al pulsar filas. Swift `SoniqGenreDetailView`, `SoniqFolderDetailView` y `PlayerViewModel.playCollection`. | `LibraryView.kt`, `SoniqGenreDetailView.kt`, `SoniqFolderDetailView.kt`, `LibraryCollectionContent.kt` | NV-01 | Ascendente/descendente desde cabecera, botón y fila produce los mismos IDs elegibles y el mismo próximo elemento visible. Repetir con homónimo, permiso revocado y cambio de orden. |
| PR-01 · Perfil local y editor de avatar | Swift `LocalProfileView`, `LocalProfileStore`, `ProfileAvatar`, `ProfileEditorView` y `SoniqProfileView` existen. No se hallaron sus Kotlin. Swift recorta centrado 512×512 y el nombre recorta blancos hasta 60 caracteres visibles. | Rutas espejo `library/sections/LocalProfileView.kt` y `library/sections/profile/`, `SoniqPreferences.kt` y almacenamiento privado | TH-01 para navegación de Temas, PR-02 para enlaces | Nombre no vacío y persistencia de máximo 60 grafemas. Avatar con `Photo Picker`, recorte, vista previa, quitar o reemplazar, escritura atómica y rollback. Probar en Android 26 y reciente con emoji, imagen enorme/rotada, cancelación, caída y reinicio. |
| PR-02 · Configuración y hoja de ecualizador | `SoniqSettingsMenu.kt` solo expone archivos, reproductor y refresco. Swift `SoniqSettingsMenu`, `SoniqProfileView` y `EqualizerInfoView`. | `SoniqSettingsMenu.kt`, `LibraryView.kt`, futuro `EqualizerInfoView.kt` | IM-01, PR-01, TH-01 | Accesos a perfil, datos del catálogo, archivos/carpeta, reproductor, temas y hoja de ecualizador con mensaje equivalente. Verificar Atrás, estados sin datos y continuidad de la cola. El ecualizador es informativo. |
| TH-01 · Selector y demostraciones de Neón/Aurora | `ThemeStore.kt` solo lee la clave y resuelve SONIQ. Swift `PlayerTheme`, `ThemeStore`, `LibraryComponent`, `ThemeArtworkView`, `ThemePickerView` y `ThemedPlayerView`. | Paquete `themes/` en rutas espejo, `SoniqSettingsMenu.kt`, `ThemedPlayerView.kt` | PR-02 comparte punto de entrada, desarrollo paralelo permitido cuando se autorice | SONIQ activo por defecto y tras reiniciar. Dos demos rotuladas y de datos estáticos que ilustren paleta, arte y un control decorativo. Al abrir/cerrar demo verificar misma sesión, cola, posición y catálogo. No habilitar variantes completas ni Standard. |
| RP-01 · Revalidar checkpoint y ciclo de vida tras integración | Se guardan UUID/contexto/posición, checkpoints cada 5 s y cierre de sesión al retirar tarea. Ver [3.2](STAGE_3_2_REPORT.md). Suite actual usa un M4A local demasiado corto para un caso. Swift restaura UUID/contexto desde 0, diferencia aprobada. | `AudioPlayerService.kt`, `SoniqPreferences.kt`, `PlaybackSessionTest.kt` | QA-01 y fixture cercano al final de duración suficiente | Dos formatos largos y uno corto. Recientes para y retira notificación. Restaurar pausa y continuar al tiempo guardado. Checkpoint periódico sobrevive finalización abrupta, cambio de pista, permisos y reinicio. Comprobar reapertura inmediata, EOF y posición fuera de duración. |
| RP-02 · Consolidar orden activo y recuperación en cambios de catálogo | Motor y drag por ID presentes. Faltan matrices nuevas con carga grande, pista indisponible entre saltos y edición simultánea. Swift `PlayerViewModel` y `SoniqQueueView`. | `AudioPlayerService.kt`, `PlaybackQueue.kt`, `MediaSessionConnection.kt`, `SoniqQueueView.kt` | IM-02, NV-02, PF-03 | Cola real permanece consistente con disponibilidad, reordenación/arrastre fuera del viewport, limpieza y final. El mismo UUID mantiene posición durante ordenamiento. Ensayar acción sobre fila obsoleta y con app en segundo plano. |
| QA-01 · Suite reproducible y matriz de dispositivos | API 37 actual tuvo 2 fallos iniciales y 3 supuestos omitidos. API 26 y teléfono sin verificar en 4.1. Históricos en [3.1](STAGE_3_1_REPORT.md), [3.2](STAGE_3_2_REPORT.md) y [4](STAGE_4_REPORT.md). | Fixtures de `androidTest/assets`, `PlaybackSessionTest.kt`, `SoniqNavigationTest.kt`, app completa | RP-01, NV-01, IM-01 | Inicialización aislada y diagnósticos antes de ejecutar, duración M4A acorde al caso, búsquedas de listas perezosas por scroll, dos fases de reinicio/revocación explícitas. Verde en API 26 y estable reciente. Repetición con teléfono y actualización real conservando datos. |
| QA-02 · Accesibilidad y diseño bajo restricciones | Semántica existente en botones, slider, filas y manija de cola. Comprobaciones limitadas con tamaño normal. Swift de `Library/` y `Player/Soniq/`. | Vistas SONIQ, `SoniqClickable.kt`, `SoniqLibraryControls.kt`, formularios | VS-01, VS-02, PR-01, TH-01 | Recorrido con TalkBack y teclado, foco visible, acciones alternativas de cola, subtítulos y estados accesibles, objetivos táctiles suficientes, escala 1,3× y 2×, contraste y formularios con IME. Registrar fallos sin forzar la apariencia nativa. |
| QA-03 · Integridad, seguridad local y candidata | Room v4, SAF lectura, archivos privados, servicio exportado con control de clientes y lint de reglas de copia. Swift `SongLibrary`, `NowPlayingController`. | Manifest, `NowPlayingController.kt`, rutas SAF y Room, informe de entrega | Críticas, QA-01, QA-02, RP-03 | Validar APK de actualización firmado y datos preexistentes, rollback protocolizado, backup/restore coherente con grants, rechazo de clientes sin confianza, offline y cifrado/almacenamiento según plataforma. Comprobar lint y no incorporar capturas ni medios privados al APK. |

## Media

| ID y tarea | Evidencia y Swift de referencia | Kotlin afectado | Dependencias | Aceptación y pruebas |
|---|---|---|---|---|
| IM-04 · Verificación de formato, etiquetas y arte defectuoso | ID3/FLAC real verificado. Se requiere corpus más amplio M4A, corrupciones, duración y tamaño inconsistente. Swift `SongLibrary`, `FLACMetadataReader`, `SongNameParser`. | `AudioMetadataAccess.kt`, `FLACMetadataReader.kt`, `SongLibrary.kt` | IM-03 | Casos MP3 CBR/VBR, FLAC multietiqueta, M4A, cero bytes, carátulas corruptas y formato no soportado sin bloquear lote. Precedencia y datos desconocidos visibles. |
| NV-01 · Completar regresiones de navegación | Pila y mini existentes, pero la prueba actual presupone una tarjeta de álbum visible. Swift `LibraryView`, wrappers de detalle. | `LibraryView.kt`, navegadores de detalle y `SoniqNavigationTest.kt` | VS-01, QA-01 | Atrás desde artista→álbum→hoja, detalle ausente tras borrado, scroll restaurado y última fila sobre mini en pantalla compacta. Pruebas repetibles con y sin favoritos/listas. |
| RP-03 · Rutas y transportes físicos | ExoPlayer gestiona focus/noisy. Selector API 34+ y respaldo Bluetooth. Swift `AirPlayRoutePicker`, `AudioPlayerService`. | `AudioOutputAction.kt`, `AudioPlayerService.kt`, `NowPlayingController.kt` | QA-01 | Probar altavoz, BT y cable reales, desconexión, botones y bloqueo. Una transición no cambia contexto/cola. Documentar selectores de cada versión y ausencia de rutas equivalentes a receptores AirPlay. |
| VS-01 · Cerrar fidelidad SONIQ con referencias y formatos de pantalla | 15 WebP iOS, corpus y layout Android distintos. Swift de `Library/Components`, `Library/Sections` y `Player/Soniq`. | Vistas SONIQ, `PlayerTheme.kt`, `SoniqLibraryControls.kt`, iconos Compose | NV-01, QA-02 | Capturas comparables por vista y detalle con mismo contenido de prueba, tamaños de pantalla, textos largos y estados vacíos. Ajustar geometría, tipografía, contraste, metal y animación. Mantener barras, selectores y teclado nativos. |
| VS-02 · Formularios con IME y datos largos | Diálogo de listas usa área segura, parte desplazable y pie. No se ve tratamiento IME explícito en el propio formulario. Swift `SoniqPlaylistEditorView`, `ProfileEditorView`. | `SoniqPlaylistEditorView.kt`, `PlaylistDetailView.kt`, editor de perfil pendiente | PR-01, QA-02 | Confirmar pie y campos utilizables con teclado, gesto Atrás, nombres ≥60, títulos combinados, preview y validación al cancelar. No perder borrador al salir del Photo Picker. |
| PF-01 · Medir catálogo grande y recomposición | Reconstrucción de catálogo/agrupaciones, búsqueda lineal y validación de todos los documentos en refresco. Swift `SongLibrary` y `LibraryModels`. | `LibraryViewModel.kt`, `LibraryModels.kt`, `SongLibrary.kt`, DAO | IM-01, QA-01 | Casos 500, 2.000 y 10.000 pistas sintéticas, latencia al buscar y reescanear, percentil de frames, cancelación y audio continuo. Perfil trace antes de cambiar índices o paralelismo. |
| PF-02 · Caché y decodificación bajo presión | LRU de 8 MiB, paralelismo 2, lectura/caché de vistas y arte de notificación. Swift `EmbeddedArtworkView`, `SongLibrary`, `NowPlayingController`. | `ArtworkFiles.kt`, `EmbeddedArtworkView.kt`, `SoniqPlayerView.kt`, `NowPlayingController.kt` | PR-01, PF-01 | Medir PSS, picos y latencia al cambiar 100 pistas con/sin arte y portadas grandes. Fallo de lectura/fuera de memoria degrada sin arte incorrecto ni bloqueo. Revisar rotación EXIF para fotos. |
| PF-03 · Tamaño IPC, trabajo del servicio y batería | Extras Media3 llevan IDs completos, `publishMetadata` construye candidatos en el hilo del servicio, checkpoints frecuentes. Es riesgo estático, sin fallo de tamaño ni batería observado. Swift `NowPlayingController` y `PlayerViewModel`. | `AudioPlayerService.kt`, `MediaSessionConnection.kt`, `SoniqPreferences.kt` | PF-01, RP-01 | Medir parcel real, cambios rápidos de pista, bloqueo prolongado, consumo y eventos en catálogos grandes. Preservar una sesión, recuperación y exactitud de cola. Guardar trazas antes de ajustar protocolo. |
| DOC-01 · Recuperar evidencia visual histórica | En esta copia existen capturas de etapas 1–3 y referencias iOS. Las capturas y logs bajo `build/stage4` citados por el informe histórico no están en esta máquina. Swift de colección y editor. | Sin cambio de Kotlin. Evidencia de pruebas en `build/` | VS-01, QA-01 | Referencias comprobables para las siete secciones, detalles y formulario. Mantener capturas sintéticas y separar pruebas históricas de pruebas actuales. |

## Baja

| ID y tarea | Evidencia y Swift de referencia | Kotlin afectado | Dependencias | Aceptación y pruebas |
|---|---|---|---|---|
| AR-01 · Cerrar decisiones de arquitectura espejo | Varias vistas selectoras Swift se resuelven directamente en SONIQ, `LibraryView` acumula navegación/hojas y `SongLibrary` mezcla importador, arte y catálogo. [Matriz](IOS_ANDROID_PARITY_FINAL_AUDIT.md). | `LibraryView.kt`, `SongLibrary.kt`, `LibraryCollectionContent.kt`, `SoniqLibraryControls.kt`, tema | TH-01, IM-01, PR-01 | Mantener equivalencias de archivos con responsabilidad real. Registrar delegaciones justificadas y eliminar duplicación de criterios detectada. Evitar crear wrappers o mover clases por conteo. Pruebas de comportamiento y auditoría de imports. |
| DOC-02 · Sincronizar documentos y advertencias | AGENTS aún habla de etapa 3, ROADMAP propone completar otros temas y secciones de ARCHITECTURE describen posiciones/modos como solo vivos. Swift y políticas aprobadas originan la comparación. | Documentación, inventario y análisis de lint. Sin cambios Kotlin requeridos | FINAL_ROADMAP aprobado | Una fuente vigente para alcance y checkpoints, glosa de excepciones, lista de avisos con responsable y caducidad. Validar enlaces y mantener referencias históricas. |

## Cobertura funcional auditada

Cada fila vale una unidad. **I** indica recorrido principal implementado, con evidencia de código o prueba nombrada. **P** indica cobertura parcial, variante nativa pendiente o validación requerida. **F** indica función ausente. El porcentaje se calcula como `I / 38` sin otorgar crédito fraccional. No es una métrica de cobertura de tests ni de aceptación física. Bibliotecas y reproductores completos Neón, Aurora y Standard están pendientes de implementación futura y conservan sus filas arquitectónicas. AirPlay, DSP, Cast, widget y transferencia entre plataformas quedan fuera de esta cobertura funcional.

**21/38 implementadas (55,3 %), 13 parciales y 4 ausentes.** Véase la [métrica arquitectónica separada](IOS_ANDROID_PARITY_FINAL_AUDIT.md#cobertura-y-lectura).

| ID de cobertura | Capacidad | Estado | Evidencia o pendiente |
|---|---|---|---|
| CF-01 | Inventario Swift–Kotlin y fundación Android | I | Matriz y Gradle auditados |
| CF-02 | Identidad Room y migraciones de catálogo | I | CatalogMigrationTest y CatalogPersistenceTest |
| CF-03 | Importación de uno y varios documentos | I | Rutas SAF y recorridos etapas 1 y 2 |
| CF-04 | Árbol SAF persistente y escaneo de subdirectorios | F | IM-01 |
| CF-05 | Validación de permitidos, movidos, renombrados, perdidos y borrados | P | IM-02 |
| CF-06 | Recuperación robusta sin tamaño y mayores de 64 MiB | P | IM-03 |
| CF-07 | MP3/FLAC/M4A, procedencia de metadatos y fallback | I | CatalogMetadataTest e históricos de M4A |
| CF-08 | Carátulas propias, de álbum y de reserva | I | Lector / arte y precedencia verificados en catálogo |
| CF-09 | Archivos parciales, corruptos o formatos rechazados | P | IM-04 |
| CF-10 | Progreso, cancelación y reintento en lotes grandes | P | IM-05 |
| CF-11 | Estadísticas por pista y catálogo con valores conocidos | I | Modelos y pruebas de metadatos |
| CF-12 | Declaración de origen y grupos de carpeta | P | IM-01, IM-03 |
| CF-13 | Búsqueda por título y filas con estados | I | SONIQ Canciones y CatalogMetadataTest |
| CF-14 | Favoritos desde fila y reproductor, orden y persistencia | I | Room, interfaz y prueba de colección |
| CF-15 | CRUD de listas, descripción y título | I | CatalogCollectionsTest + editor existente |
| CF-16 | Portadas privadas de listas y reemplazo/retirada | I | CatalogCollectionsTest + Photo Picker |
| CF-17 | Membresías, orden, duplicados y borrado relacional | I | CatalogCollectionsTest |
| CF-18 | Agrupación y detalle de álbum y artista | I | Vistas, modelos y agrupación ejecutada |
| CF-19 | Géneros y detalle con metadatos reales | I | Vistas, catálogo y agrupación |
| CF-20 | Orden idéntico entre transporte contextual y detalle | P | NV-02 |
| CF-21 | Siete destinos, navegación y minirreproductor persistente | I | Recorrido Compose implementado; QA-01 corrige fragilidad de prueba |
| CF-22 | Minirreproductor, reproductor, slider y estado único | I | Service y pruebas de transporte |
| CF-23 | Cola real, historial, arrastre y autoscroll | I | Prueba de arrastre y evidencia 3.1 |
| CF-24 | Aleatorio, repetición, anterior y final natural | I | PlaybackQueueTest y sesión |
| CF-25 | Recientes, cierre, checkpoint y restauración en pausa | I | Pruebas de sesión y reportes 3.1/3.2 |
| CF-26 | Controles externos, foco e interrupciones de audio | I | Prueba de foco y evidencia emulador |
| CF-27 | Rutas físicas, auriculares y Bluetooth | P | RP-03 |
| CF-28 | Orientación vertical y presentación adaptada | I | Manifest, evidencia 3.1. Límites de dispositivos en QA-01 |
| CF-29 | Portadas durante cambios rápidos y estados de pulsación | I | Evidencia 3.1 y código. Repetir matriz visual VS-01 |
| CF-30 | Tema SONIQ activo y catálogo de diseño centralizado | P | TH-01 |
| CF-31 | Demostración estática Neón/Aurora y selector | F | TH-01 |
| CF-32 | Perfil local con nombre y almacenamiento | F | PR-01 |
| CF-33 | Avatar, selector, recorte y sustitución/retirada | F | PR-01 |
| CF-34 | Ajustes, datos de biblioteca y ecualizador informativo | P | PR-02 |
| CF-35 | Validación de diseño en detalles, vacíos, formularios y teclado | P | VS-01, VS-02 |
| CF-36 | Accesibilidad y contraste con TalkBack y texto grande | P | QA-02 |
| CF-37 | Escala, disco, memoria, IPC y batería medidos | P | PF-01, PF-02, PF-03 |
| CF-38 | Matriz física/API 26, distribución, datos y privacidad final | P | QA-01, QA-03 |

## Seguimiento de la etapa 5.1

Las tablas anteriores conservan los criterios originales y la medición de 4.1 como línea de base. La etapa 5.1 tiene evidencia por ID en el [informe](STAGE_5_1_REPORT.md). La validación física sigue abierta. Los resultados automatizados corresponden a JVM o a Android 17, API 37, en emulador.

| ID | Implementación y evidencia de 5.1 | Pendiente de aceptación |
|---|---|---|
| IM-01 | Selector de árbol, procedencia, índice incremental, exclusiones y desvinculación. Reescaneo, arranque nuevo y raíz compartida comprobados. [Selector y reescaneo](build/stage5.1/03-reescaneo.png) · [Reinicio](build/stage5.1/reinicio-controlado.log) · [Desvinculación](build/stage5.1/exclusiones-y-desvinculacion.log). | API 26, otros proveedores y fallo temporal de listado inducido. |
| IM-02 | UUID, favoritos y membresía preservados en migraciones y recuperación. El M4A renombrado conserva relaciones. Se verificó la liberación del grant individual anterior y la conservación del grant compartido. [Recuperación](build/stage5.1/recuperacion-grande.log). | Proveedores externos y casos concurrentes de la matriz original. |
| IM-03 | SHA-256 hasta EOF y conteo real. Recuperación de 68.409.241 bytes verificada. Las pruebas JVM cubren cancelación y dos archivos de la misma longitud que difieren en el último byte. [Pruebas JVM](app/build/reports/tests/testDebugUnitTest/index.html). | Proveedor real con tamaño omitido o inexacto. |
| IM-04 | MP3, FLAC y M4A probados. El árbol rechazó un MP3 vacío y continuó. [Importación](build/stage5.1/02-importacion-en-reproduccion.png) · [Instrumentación](build/stage5.1/instrumentation-final.log). | Corpus completo de variantes CBR/VBR y arte M4A dañado. |
| IM-05 | Resumen, cancelación y reintento. Se comprobó un alta confirmada antes de cancelar y una nueva pasada sin duplicados. La captura de primera importación muestra el MP3 en reproducción. [Informe 5.1](STAGE_5_1_REPORT.md). | Proveedor que interrumpe o bloquea un lote real. |
| NV-01 | Prueba de siete destinos, desplazamiento de cuadrícula y navegación artista→álbum con minirreproductor. [Instrumentación](build/stage5.1/instrumentation-final.log). | Matriz de tamaños y variaciones de datos. |
| NV-02 | Los UUID elegibles se cotejaron en ambos sentidos para los botones y las filas. El selector de cabecera inició la pista esperada en ambos sentidos. Electrónica incluyó un homónimo sin acceso. [Evidencia de orden](STAGE_5_1_REPORT.md#evidencia-por-identificador). | Aplicar los criterios originales a las combinaciones y dispositivos restantes. |
| RP-01 | M4A con salto basado en duración real, restauración en pausa e inicio desde 21.543 ms tras reinicio controlado. [Reinicio](build/stage5.1/reinicio-controlado.log). | Matriz física y escenarios de compatibilidad. |
| QA-01 | Se corrigieron las dos pruebas frágiles de 4.1. La suite registró 22 aprobadas, 0 fallos y cinco casos condicionados. Las fases de reinicio, SAF, revocación, árbol y escala tienen evidencia separada. [Informe](STAGE_5_1_REPORT.md). | API 26, teléfono y actualización de instalación física. |
| PF-01 | Medición preliminar de 100 y 1.000 archivos sintéticos con tiempo y PSS. [Mediciones](build/stage5.1/escala-preliminar.log). | Auditoría formal de 500, 2.000 y 10.000 pistas con percentiles y audio continuo. |
| DOC-02 | AGENTS, ARCHITECTURE, ROADMAP, plan definitivo y matrices sincronizados. Se preservaron los informes históricos. [Plan definitivo](FINAL_ROADMAP.md). | Seguimiento de los avisos abiertos en la candidata. |


## Seguimiento de la corrección 5.1.1

| ID | Alcance incorporado | Evidencia y aceptación |
|---|---|---|
| IM-06 · Descubrimiento MediaStore en Android | Permiso según API, observación en primer plano, acceso alterno conciliado con SAF en Room, exclusiones y disponibilidad sin eliminar archivos. | [Permisos, identidad y observación en API 37](STAGE_5_1_1_REPORT.md#mediastore-permiso-y-coexistencia). Quedan API 26, 32 y 33, dispositivo físico y volúmenes extraíbles. |
| RP-02 | Dos órdenes de reproducción distintos para la misma colección, secuencia visible única, futuro editable y checkpoint de cola. | [Pruebas de cola, cierre y reinicio](STAGE_5_1_1_REPORT.md#validación). Siguen vigentes las pruebas de carga y de edición simultánea de RP-02. |
| VS-01 | Altura e insets compartidos entre secciones y detalles, portadas y bloques informativos por colección. | [Capturas y medidas en doce rutas](STAGE_5_1_1_REPORT.md#cabecera-en-la-misma-pantalla-de-prueba). Quedan los tamaños y estados restantes de la matriz visual. |
| QA-02 | Control Siguiente del reproductor y mini sin accionamiento ni capa gráfica rectangular cuando está deshabilitado. | [Prueba y capturas de ambos controles](STAGE_5_1_1_REPORT.md#validación). El recorrido con TalkBack, teclado y escala de fuente sigue abierto. |
| QA-01 / IM-02 / IM-03 | Actualización Room, SAF y MediaStore en un catálogo, con pruebas de reproducción y recuperación. | [Suite y regresiones en API 37](STAGE_5_1_1_REPORT.md#validación). La matriz física, las otras API y los proveedores de terceros siguen pendientes. |

[Resultados y pruebas de la corrección](STAGE_5_1_1_REPORT.md). Los criterios anteriores y los informes de 4.1 y 5.1 siguen como línea de base histórica.

## Seguimiento de la etapa 5.2

La autorización de 5.2 registra **17 pruebas físicas satisfactorias** para la corrección 5.1.1. Las referencias y condiciones del informe histórico se conservan. La matriz de compatibilidad requiere pruebas por API y proveedor. [Informe 5.1.1](STAGE_5_1_1_REPORT.md).

| ID | Resultado de 5.2 | Aceptación restante |
|---|---|---|
| PR-01 | Perfil local con 60 grafemas y avatar privado centrado a 512 × 512 px. Selector, reemplazo, eliminación y edición. | Matriz de dispositivos, otros proveedores de fotos y presión de memoria PF-02. |
| PR-02 | Configuración, perfil, estadísticas desde Room y ecualizador informativo. El menú mantiene SAF y MediaStore. | Validación física de los recorridos nuevos y de los estados ampliados de accesibilidad. |
| TH-01 | SONIQ activo y persistente. Fichas Neón y Aurora con rótulo y sin acción de selección. | Demostraciones de la etapa original 12 mediante autorización explícita. |
| IM-01–06 / NV-02 | Propuesta de cierre funcional para las etapas originales 3 y 9 con la aceptación agregada de 5.1.1. | API 26, 32 y 33, proveedores SAF, almacenamiento extraíble y escenarios de compatibilidad. |
| VS-02 / QA-02 | Editor y diálogos desplazables con etiquetas, roles y botones con estado de accesibilidad. | TalkBack, teclado externo y cobertura física. |
| Etapa original 7 | Orden cotejado con Swift. Canciones mantiene el orden de catálogo y Favoritos el orden reversible por incorporación. | Escenarios de QA-02 y NV-01 existentes. |

[Pruebas y evidencia por criterio de 5.2](STAGE_5_2_REPORT.md).

## Seguimiento de la etapa 5.3

Al autorizar 5.3, el usuario confirmó **21 comprobaciones físicas satisfactorias de 5.2**. El dato agregado acredita el cierre funcional de los temas operativos y el perfil/configuración, etapas originales 5 y 11. El cotejo de Canciones y Favoritos con Swift sustenta el cierre de la etapa original 7. El informe automatizado de 5.2 conserva sus resultados históricos. [Informe 5.2](STAGE_5_2_REPORT.md).

| ID | Estado y alcance | Evidencia |
|---|---|---|
| TH-01 | Etapa original 12 implementada con dos vistas previas, transporte ilustrativo y selección operativa SONIQ. Standard y las variantes funcionales de Neón y Aurora quedan diferidos. | [Capturas, retorno y sesión activa](STAGE_5_3_REPORT.md). El usuario informó 12 comprobaciones físicas satisfactorias al autorizar 6.1. |
| PR-01 / PR-02 | Cierre funcional de la etapa original 11. Perfil, avatar y configuración aceptados en el checklist físico de 5.2. | [Informe histórico](STAGE_5_2_REPORT.md) · [Regresiones 5.3](STAGE_5_3_REPORT.md). |
| NV-01 / NV-02 | Cierre por equivalencia de la etapa original 7. Orden de catálogo en Canciones y orden reversible de incorporación en Favoritos. | [Roadmap original](FINAL_ROADMAP.md#evaluación-del-checklist-original-del-0-al-13). Se conservan las verificaciones transversales de navegación en tamaños y corpus variados. |

## Pendientes consolidados para la auditoría final

| Área | Pendientes y criterios vigentes |
|---|---|
| Compatibilidad y datos | QA-01, IM-01–06. Probar API 26, 32 y 33, más la versión reciente de referencia. Cubrir instalación nueva y actualización física, permisos, proveedores SAF y de fotos, almacenamiento extraíble, formatos y errores parciales de acceso. |
| Reproducción | RP-01–03, NV-01/02. Matriz física de bloqueo, Recientes, foco, Bluetooth y cable. Disposición de controles, cambios de catálogo, largas colas y recorridos de navegación y orden. |
| Rendimiento | PF-01–03. Corpus de 500, 2.000 y 10.000 pistas, arranque/importación y recomposición, percentiles, PSS, trazas de arte y decodificación, IPC y consumo con audio activo. |
| Fidelidad y accesibilidad | VS-01/02, QA-02. Contraste, TalkBack, teclado externo, escalas 1,3× y 2×, estados largos/vacíos y portadas durante cambios. Las 12 comprobaciones físicas comunicadas por el usuario se registran en la aceptación de 5.3. |
| Candidata y documentación | QA-03, AR-01, DOC-01/02. Permisos, respaldo/privacidad, firma y actualización de candidata, evidencia histórica y revisión de avisos de lint. El diagnóstico 6.1 de la etapa original 13 se completó. La aprobación de correcciones y los bloques 6.2 y 6.3 quedan pendientes. |

## Registro actual de la auditoría 6.1

Los números históricos de 4.1 quedan preservados: **21 implementadas, 13 parciales, 4 ausentes**. La revisión de CF-01 a CF-38 sobre el código de 5.3 y la evidencia de 6.1 da **32 implementadas en el alcance aprobado, 6 parciales y 0 ausentes**. La implementación, las ejecuciones automatizadas y la aceptación física de usuario se registran por separado. 5.1.1 suma 17, 5.2 suma 21 y 5.3 suma 12 comprobaciones físicas comunicadas. [Cobertura por identificador](FINAL_FUNCTIONAL_COVERAGE.md) · [Ejecuciones actuales](STAGE_6_1_AUDIT_REPORT.md#ejecuciones-actuales).

| ID | Evidencia 6.1 | Estado pendiente |
| --- | --- | --- |
| AR-01 | 128 Swift contrastados con 108 Kotlin de producción y 15 de prueba. 18 archivos estructuralmente ausentes en alcance reducido. 11 propuestas de recuperación y 7 delegaciones justificadas. [Matriz](FINAL_ARCHITECTURE_MATRIX.md#los-18-archivos-sin-par-estructural). | Diagnóstico entregado. Esperar revisión independiente y autorización de implementación. |
| NV-01 | Siete secciones, navegación anidada, última fila sobre el mini, cabecera y título largo en la segunda corrida y capturas. [Instrumentación](build/stage6.1/instrumentacion-repeticion.log). | Restauración de scroll y orden en recreación, detalle eliminado y formatos compactos restantes. |
| NV-02 | Evidencia actual para Géneros y Carpetas: ambos órdenes, botón, aleatorio y fila con igual conjunto de UUID elegibles. [Comparación de IDs](build/stage6.1/sesion-y-navegacion-repeticion.log). | Proteger la misma proyección al redistribuir el orden y ampliar cabecera/ausentes/homónimos según el criterio original. |
| VS-01 / VS-02 | 15 pares originales y capturas Android adicionales. Cabecera de 80 dp verificada. Borrador de lista conservado/descartado con IME en 1,3×; defecto reproducido de tarjeta Canciones a 2×. [Auditoría visual](FINAL_VISUAL_AUDIT.md). | Hoja de edición, disyuntivas de geometría, IME/foco en variantes y corpus comparable. |
| QA-01 | APK debug y test reconstruidos, 16 unitarias pasadas, 22/8/8 instrumentadas inicialmente y 30/0/8 en la repetición. Los ocho casos condicionados se ejecutaron de forma dedicada con fases satisfactorias. [Árbol en AVD vacío](build/stage6.1/arbol-dedicado.log). [Informe](STAGE_6_1_AUDIT_REPORT.md#ejecuciones-actuales). | Reproducción con precondiciones controladas. API 26 y versión reciente, actualización física, repetibilidad de fixture y proveedores. |
| QA-02 | Contraste y TalkBack quedan abiertos. El texto de estado del resumen de Canciones se quiebra letra por letra a 2× en compacto y desplaza el buscador debajo del primer viewport. [Captura 2×](build/stage6.1/capturas/compacto-canciones-20.png). | Corrección específica 6.1 tras autorización y recorridos físicos de accesibilidad en 6.3. |
| IM-01–06 | MediaStore dedicado, observador, SAF de revocación/recuperación y fases de árbol en un AVD vacío ejecutados. En código se examinó huella completa, grants compartidos y transacciones. [SAF](build/stage6.1/saf-dedicada.log) · [MediaStore](build/stage6.1/mediastore.log). | Proveedores, archivo parcial, árbol con homónimos, permisos compartidos y fallo temporal bajo combinaciones controladas. |
| RP-01 / RP-02 / RP-03 | Reinicio del AVD y recuperación de sesión/orden/posición; revocación de pista y reemplazo a cero. [Reinicio](build/stage6.1/reinicio.log) · [Revocación](build/stage6.1/posicion-permiso.log). | Hardware y rutas, presión de cola, controles con app en segundo plano y chequeo físico. |
| TH-01 / PR-01 / PR-02 | Capturas modernas de demos/perfil/configuración y prueba dedicada de SONIQ y avatar tras reinicio. Aceptaciones de usuario separadas por etapa. [Reinicio](build/stage6.1/reinicio.log) · [Visual](FINAL_VISUAL_AUDIT.md). | Compatibilidad por versión y accesibilidad. Ámbito funcional aprobado se mantiene. |
| DOC-01 / DOC-02 | Nuevos registros y cotejo de enlaces locales. Las capturas viejas y los informes históricos permanecen identificados. [Verificación](build/stage6.1/enlaces-documentacion.log). | Incorporar decisiones 6.1 aprobadas a documentos operativos y conservar evidencias de la candidata. |
| QA-03 / PF-01–03 | Siete avisos de lint clasificados. Se repitió el caso preliminar de 100 archivos. Se conservan las mediciones 100/1.000 de 5.1. [Lint](build/stage6.1/lint.txt). | 6.2 perfil formal 500/2.000/10.000; 6.3 candidata, privacidad, rutas físicas y validación definitiva. |

[Plan por incidencia](STAGE_6_1_CORRECTION_PLAN.md). La etapa 6.1 A queda preservada como diagnóstico. El estado actual sigue a continuación.

## Registro de 6.1 B

| ID | Resultado y estado restante |
| --- | --- |
| AR-01 | Once responsables recuperados. **85/92** en el alcance reducido. Las siete delegaciones se documentan por separado. La aceptación física sigue pendiente. [Matriz 6.1 B](FINAL_ARCHITECTURE_MATRIX.md#los-18-archivos-sin-par-estructural). |
| QA-01 | Se aprobaron **tres pasadas consecutivas** de la suite general sobre el APK de entrega. 8/8 casos condicionados aprobados. Las corridas de diagnóstico y los fallos iniciales permanecen disponibles. Persisten la matriz de API/proveedores y verificación física. [QA-01](STAGE_6_1_B_QA_REPORT.md). |
| NV-01 / NV-02 | Una pila, estado por destino y la misma proyección de pistas desde filas, botones y menú. [Ejecuciones](STAGE_6_1_B_QA_REPORT.md). |
| VS-01 / VS-02 / QA-02 | 6.1 C queda pendiente de autorización. Se conserva el defecto visual al 200 % de 6.1 A para tratar en esa fase. |
| IM-01–06 / RP-01–03 | Contratos de identidad, persistencia y motor preservados. Los detalles de las ejecuciones dedicadas constan en QA-01. Siguen pendientes los ensayos físicos por proveedor y hardware. |
| DOC-01 / DOC-02 | Los informes de 6.1 B, el árbol y la matriz se vinculan a evidencia local. Se conservan los informes de auditoría y etapas anteriores. |
| PF-01–03 / QA-03 | Auditoría formal a escala en 6.2 y candidata física en 6.3. Ambos bloques esperan autorización. |

[Informe y APK de 6.1 B](STAGE_6_1_B_REPORT.md).

## Registro de 6.1 B.1

| ID | Implementación | Pruebas y aceptación |
| --- | --- | --- |
| AR-01 | Siete archivos recuperados. 92/92 reducido y 96/127 original. Demos vigentes y variantes operativas pendientes. | [Matriz](FINAL_ARCHITECTURE_MATRIX.md) · [QA](STAGE_6_1_B_1_QA_REPORT.md). Validación física pendiente. |
| BUG-01 | Estados de hidratación y de foto, caché por archivo y observación desde LibraryView. | [Correcciones y evidencia](STAGE_6_1_B_1_BUG_FIX_REPORT.md). Validación física pendiente. |
| UI-01 | Pista y pulgar comparten eje de dibujo. | [Correcciones y evidencia](STAGE_6_1_B_1_BUG_FIX_REPORT.md). Validación física pendiente. |
| UX-01 | Deslizar hacia arriba desde el mini y hacia abajo desde la portada. El diálogo comprueba el inicio sobre la portada visible. | Aprobados los veinte ciclos y la comprobación de origen fuera de la portada. [Gestos y evidencia](STAGE_6_1_B_1_GESTURES_REPORT.md). Validación física pendiente. |
| UX-02 | Pager de las siete raíces con pestañas sincronizadas y estado guardable por sección. | [Gestos y evidencia](STAGE_6_1_B_1_GESTURES_REPORT.md). Validación física pendiente. |
| QA-01 | Tres pasadas consecutivas en API 37. Cada una registró 34 aprobadas y cero fallos. | Ocho casos condicionados y la cobertura adicional de orden aprobados. [Informe de QA](STAGE_6_1_B_1_QA_REPORT.md). Validación física pendiente. |

### Evidencia de 6.1 C, 6.2 y 6.3

| IDs | Implementación y prueba | Dispositivo y aceptación |
|---|---|---|
| NV-01, VS-01, VS-02, QA-02 | Layouts adaptados y comprobaciones de teclado y foco. [6.1 C QA](STAGE_6_1_C_QA_REPORT.md). | B.2 aprobada por el usuario. Revisión física de C pendiente. |
| PF-01, PF-02, PF-03 | Proyección y búsqueda antes/después en tres tamaños Room. SAF real de 500 archivos y pruebas de transporte. [6.2 QA](STAGE_6_2_QA_REPORT.md). | Los resultados corresponden a emuladores. La energía física y el estrés prolongado quedan pendientes. |
| QA-01, QA-03, RP-03 | Compatibilidad, actualización, seguridad y persistencia registradas por alcance. [6.3 QA](STAGE_6_3_QA_REPORT.md). | Aceptación física final, periféricos y APIs sin imagen pendientes. |


## Evidencia de la etapa 10.3

| ID | Implementación y evidencia técnica | Aceptación |
| --- | --- | --- |
| 10.3-01 | Extracción local, Room aditivo, prioridad y visualización. [Comprobaciones](build/stage10.3/EMBEDDED_LYRICS_REPORT.md). | Validación física pendiente. |
| 10.3-02 a 05 | Detalle de artista, menú, opción de eliminar y distintivo. [Comparaciones](build/stage10.3/visual-evidence/). | Validación visual física pendiente. |
| 10.3-06 | Referencia aclarada para el detalle de álbum SONIQ. El artista, el recuento y la duración se presentan en renglones independientes del título. [Comparación](build/stage10.3-album-detail/). | Validación física pendiente. |
| 10.3-07 | La barra azul sigue pendiente de identificación. [Diagnóstico](build/stage10.3/STAGE_10_3_REPORT.md). | Pendiente. |
