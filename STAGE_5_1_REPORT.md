# SONIQ Android2 · Etapa 5.1

15 de diciembre de 2026. Repositorio `reproductor_local_Android2`, rama `develop`, base `4765731958502991946832d260b14ed7ceb7409a`. Referencia iOS de solo lectura `35552f75e306ffefc939609d7c697998f6716a61`. La revisión final de Git no detectó cambios en iOS ni errores de espacio en el diff de Android. Se conserva el [informe histórico de auditoría 4.1](FINAL_AUDIT_REPORT.md). El [plan de finalización](FINAL_ROADMAP.md) y el [registro de pendientes](PENDING_TASKS.md) fijan el alcance y los criterios vigentes.

## Decisiones implementadas

1. IM-02 fijó el contrato antes del escaneo. Un UUID conserva fecha, favoritos y membresías. La identidad proviene del proveedor y su ID de documento. En archivos regulares accesibles, dispositivo e inodo reconocen alias. Si cambia la clave SAF, la recuperación requiere seleccionar un documento y verificar el SHA-256 completo. Una copia byte a byte puede servir como reemplazo explícito. La importación ordinaria conserva archivos distintos con metadatos iguales y evita reasignar UUID cuando la identidad es ambigua.
2. Room v5 añade el grant de lectura por canción, la raíz activa y las exclusiones por identidad de documento. Las migraciones 1→5 son aditivas. Las mutaciones de documentos y permisos se serializan. Un cierre del proceso entre el commit y la liberación puede dejar un grant residual. La verificación cubrió el flujo normal. El permiso se adquiere antes de publicar una URI y se libera después de confirmar la mutación, si la raíz y las canciones ya no lo referencian. Desvincular conserva documentos, catálogo, portadas, listas y permisos en uso.
3. IM-03 utiliza un stream en bloques de 64 KiB, cuenta los bytes reales y aplica SHA-256 hasta EOF. Si un documento histórico mayor de 64 MiB carece de huella y el original ya es inaccesible, se conserva su fila y se exige evidencia de identidad antes de sustituirla. Las columnas opcionales del proveedor pueden faltar. Si falta fecha fiable, el reescaneo vuelve a leer ese elemento. Si un proveedor bloquea una llamada, la cancelación se hace efectiva al retornar la operación bloqueante.
4. IM-01/05 usa `ACTION_OPEN_DOCUMENT_TREE` y permiso persistente de lectura. Un recorrido iterativo consulta IDs, registra el padre inmediato y evita ciclos. Reescanea con un índice por documento y reutiliza entradas confirmadas. Un error al enumerar o leer se contabiliza y conserva las filas. El resumen muestra añadidas, existentes, excluidas, rechazadas y errores de carpeta. Una cancelación conserva lo confirmado. Android impone las ubicaciones elegibles del selector.
5. NV-02 utiliza una lista ordenada por ruta en Géneros y Carpetas. Esa lista alimenta la cabecera, Reproducir, Aleatorio y la selección de fila. `AudioPlayerService` conserva la autoridad sobre la cola, la disponibilidad y el transporte. La importación de árbol publica el catálogo mediante Room y no selecciona una canción en Media3.

## Archivos y correspondencias

| Kotlin | Referencia y límite |
|---|---|
| `SongLibrary.kt`, `SongDocumentImporter.kt`, `FolderImportCoordinator.kt` | `SongLibrary.swift` para catálogo, recuperación y escaneo. La fachada delega el trabajo de documentos y mantiene favoritos, listas y borrado. |
| `LibraryView.kt`, `LibraryViewModel.kt`, `SoniqFolderImport.kt`, `SoniqSettingsMenu.kt` | `LibraryView.swift` y `SoniqSettingsMenu.swift`. El auxiliar Compose contiene selector, progreso y resumen. El ViewModel cancela el trabajo y expone estado. |
| `SoniqGenreDetailView.kt`, `SoniqFolderDetailView.kt` | Detalles SONIQ homónimos. El orden compartido entra desde la ruta. |
| `AudioDocumentAccess.kt`, `AudioTreeAccess.kt`, `SafGrants.kt` | Adaptadores de Android para `ContentResolver` y `DocumentsContract`, necesarios en lugar de bookmarks. |
| `CatalogEntities.kt`, `CatalogDao.kt`, `SafTreeDao.kt`, `SoniqDatabase.kt`, esquema `5.json` | Persistencia nativa aditiva de catálogo, referencias y exclusiones. |
| `MainActivity.kt`, `AppContainer.kt`, `strings.xml` | Conexión del ViewModel, migración, acceso SAF y etiquetas. |
| `FullFingerprintTest.kt`, `CatalogMigrationTest.kt`, `CatalogCollectionsTest.kt`, `SafFolderImportTest.kt`, `SafRecoveryTest.kt`, `SoniqNavigationTest.kt`, `PlaybackSessionTest.kt` | Pruebas JVM y de dispositivo para contrato, migración, metadatos, transporte y navegación. |

[Matriz de paridad y auxiliares](IOS_ANDROID_PARITY.md#correspondencias-y-auxiliares-incorporados-en-51).

## Evidencia por identificador

| ID | Implementación y validación automatizada o en emulador | Aceptación restante |
|---|---|---|
| IM-01 | Selector nativo, raíz persistente, subdirectorios de tres niveles y carpeta vacía dentro del árbol. Primera pasada con cuatro altas y un MP3 de cero bytes rechazado. Segunda pasada con cuatro existentes y cero duplicados. Reinicio y desvinculación con acceso conservado para canciones de la raíz. | Probar API 26, varios proveedores restrictivos y un fallo de listado inducido. |
| IM-02 | Contrato por UUID, identidad del documento, huella completa y referencias de grants. Migraciones verifican UUID, importación, favoritos y membresía. La instrumentación de desvinculación verificó que un permiso compartido sigue activo y que se conserva el original de una exclusión. | Casos con cambio de proveedor externo, operaciones simultáneas y validación física. |
| IM-03 | Dos pruebas JVM de SHA-256 hasta EOF en streams generados con datos de más de 64 MiB, diferencia en el último byte, longitud observada y cancelación. El árbol no requiere las columnas opcionales. | Proveedor SAF real con tamaño ausente o inexacto y tiempos en dispositivo físico. |
| IM-04 | Catálogo y pruebas de sesión cubren MP3, FLAC y M4A. Corpus previo con Unicode, FLAC multietiqueta, portada frontal secundaria y arte inválido, pistas sin arte y sin etiquetas. El árbol aceptó los otros cuatro archivos al rechazar un MP3 vacío. | Corpus de compatibilidad CBR/VBR y carátulas M4A corruptas o exhaustivas. |
| IM-05 | Progreso y resumen, cancelación entre operaciones e importaciones confirmadas conservadas. Se verificó cancelación tras la primera alta y reintento idempotente en el emulador. La captura del primer lote muestra la pista MP3 en reproducción, a 1:25 de 1:35. | Caja negra con proveedor que bloquea una operación intermedia y validación física. |
| NV-01 | Navegación instrumentada de las siete secciones, cuadrícula perezosa, detalle artista→álbum y mini conservado. | Matriz de tamaños y combinaciones completas de datos. |
| NV-02 | Una lista por ruta para cabecera, botones y filas. Capturas ascendente y descendente de Géneros y Carpetas. | Validación física y todos los casos combinados de revocación, homónimos y transporte. |
| RP-01 | M4A con salto relativo a la duración real de 28 s, checkpoint, Recientes, final natural y reanudación. El reinicio controlado restauró 21.543 ms en pausa. | Matriz física y compatibilidad mínima. |
| QA-01 | Gradle genera APK, pasan 13 pruebas JVM y lint registra 0 errores y 7 avisos históricos. Los casos de reinicio, recuperación y revocación tienen fases y argumentos propios. | API 26, validación en teléfono con actualización de datos, y resultados instrumentados indicados abajo. |
| PF-01 | Pruebas preliminares descritas abajo. | Perfilado formal con 500, 2.000 y 10.000 canciones. |

Las columnas de validación corresponden a pruebas JVM o al AVD `emulator-5562` con API 37, Android 17. El SDK local solo dispone de esa imagen. Se detectó un teléfono con API 37 y una instalación previa de SONIQ. La comprobación del teléfono fue de solo lectura. La APK de pruebas se instaló por actualización exclusivamente en el AVD.

El cierre abrupto inicial del emulador dejó el marcador auxiliar vacío y devolvió la posición anterior. Se repitió el ensayo registrando y sincronizando el estado del invitado antes de apagarlo. Un ID de kernel distinto confirmó el arranque nuevo. Pasaron ambas fases de Media3 y la comprobación independiente de UUID y el grant del árbol. La prueba controlada y el cierre abrupto se registran por separado. [Reinicio controlado](build/stage5.1/reinicio-controlado.log) · [Cierre abrupto inicial](build/stage5.1/reinicio.log).

### Escala preliminar

Copia local de FLAC sintéticos sin etiquetas, de 16.931 bytes por pista. La columna de memoria recoge PSS del proceso al inicio y al terminar, sin atribuir la diferencia íntegramente al importador. El segundo escenario añade 900 pistas al corpus de 100.

| Pistas en el árbol | Altas | Pasada inicial o incremental | Reescaneo | PSS antes → después |
|---:|---:|---:|---:|---:|
| 100 | 100 | 5,787 s | 1,335 s | 96.313 → 112.562 KiB |
| 1.000 | 900 | 49,190 s | 13,091 s | 96.105 → 97.798 KiB |

[Mediciones y salida instrumentada](build/stage5.1/escala-preliminar.log). PF-01 conserva sus tamaños formales de 500, 2.000 y 10.000 pistas. Quedan por medir los percentiles de fotogramas, CPU y el comportamiento con audio en un recorrido de escala. En un arranque frío posterior con el corpus de 1.000 pistas, el proveedor siguió comprobando documentos mientras el automatizador de ventanas se demoraba. La fase de revocación de esa sesión pasó en 106,7 s. Es un dato del recorrido completo, sin atribución de latencia a un componente individual.

[Catálogo visible después de la prueba de escala](build/stage5.1/08-catalogo-1000.png).

Media3 recibió en Géneros y Carpetas los UUID elegibles en el orden visible, en las dos direcciones, desde Reproducir, Aleatorio y la fila. La prueba verificó el cambio de modo de aleatorio y la omisión de un homónimo sin acceso. [Cola real de Media3](build/stage5.1/orden-media3.log).

El recorrido nativo abrió el menú de cabecera en Géneros y Carpetas y comprobó la primera pista efectiva en ambas direcciones. [Cabeceras y MediaSession](build/stage5.1/orden-cabecera-nativa.log) · [Menú de Géneros](build/stage5.1/09-asc-cabecera.png) · [Menú de Carpetas](build/stage5.1/10-asc-cabecera.png).

La recuperación nativa de `Grande.m4a` (68.409.241 bytes) tras renombrarla confirmó el mismo UUID, fecha, favorito y membresía. El grant individual anterior dejó de figurar y el nuevo quedó persistido. [Archivo y recuperación](build/stage5.1/recuperacion-grande.log) · [Confirmación en la app](build/stage5.1/07-recuperacion.png).

La suite en AVD registró **22 aprobadas, 0 fallos y 5 casos condicionados**. [Salida instrumentada](build/stage5.1/instrumentation-final.log).

Los casos condicionados de la suite general corresponden a las fases de reinicio, revocación y recuperación SAF, la comprobación del árbol y las mediciones de escala. Los resultados de esas fases se documentan en sus registros propios.

La fase de revocación real confirmó que la pista de respaldo empieza en pausa desde cero. Después se comprobó que el archivo de prueba recuperó su permiso y quedó disponible. [Revocación y posición](build/stage5.1/revocacion-y-posicion.log) · [Restauración del archivo de prueba](build/stage5.1/fixture-restaurado.log).

[Ajuste visible ascendente en Géneros](build/stage5.1/04-genero-ascendente.png) · [Ajuste visible ascendente en Carpetas](build/stage5.1/05-carpeta-ascendente.png).

### Avisos y alcance de validación

Los siete avisos de lint son dos versiones de dependencias de prueba, dos avisos de orientación, uno del servicio Media3 exportado con admisión de clientes en código, uno de reglas de copia de seguridad y uno del icono. El archivo de la candidata y la matriz de riesgos los conservan abiertos en QA-02/03, RP-03, VS-01 y DOC-02.

## Entregables

- [APK de depuración](app/build/outputs/apk/debug/app-debug.apk) y [registro Gradle](build/stage5.1/gradle.log).
- [Selector SAF nativo](build/stage5.1/01-selector-saf.png), [primera importación](build/stage5.1/02-importacion-en-reproduccion.png) y [reescaneo](build/stage5.1/03-reescaneo.png).
- [Regresión de navegación y orden](build/stage5.1/orden-media3.log), [suite instrumentada](build/stage5.1/instrumentation-final.log) y [pruebas JVM](app/build/reports/tests/testDebugUnitTest/index.html).
- [Reinicio controlado del emulador](build/stage5.1/reinicio-controlado.log) y [lint](app/build/reports/lint-results-debug.html).




SHA-256 de la APK `9e4b0686245cefe70e3fd74e1cd80f66cc6cf8425839568b8cb4300d0fab62a3`. Firma de depuración v2 verificada con apksigner.

## Límite de esta etapa

El perfil, el selector y las demostraciones quedan sujetos a la secuencia aprobada. La validación física, API 26, los proveedores restrictivos y la auditoría formal PF-01 se registran como pendientes donde falte evidencia. La etapa 5.2 requiere autorización explícita.
