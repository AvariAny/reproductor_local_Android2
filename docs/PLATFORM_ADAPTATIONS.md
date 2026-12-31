# Adaptaciones de plataforma

MyApp.swift inicia la aplicación como MainActivity.kt. AirPlayRoutePicker.swift usa un mecanismo Apple. Android abre el selector nativo en AudioOutputAction.kt y observa los cambios en AudioOutputMonitor.kt. La posición de los controles de audio externos corresponde al sistema.

| Archivo adicional o entrada Android | Justificación |
| --- | --- |
| `app/src/main/java/mx/musicalesdoris/soniq/MainActivity.kt` | Entrada Android, ciclo Activity y creación de modelos |
| `app/src/main/java/mx/musicalesdoris/soniq/library/DeviceMusicDiscovery.kt` | Observación de MediaStore y búsqueda incremental de audio local |
| `app/src/main/java/mx/musicalesdoris/soniq/library/LibraryViewModel.kt` | Coordina flujos de biblioteca, cancelación y mensajes durante cambios de configuración |
| `app/src/main/java/mx/musicalesdoris/soniq/library/MediaCatalogReconciler.kt` | Reconcilia URI, huella, pérdidas de acceso y exclusiones de MediaStore |
| `app/src/main/java/mx/musicalesdoris/soniq/library/SoniqDeviceMusicPermission.kt` | Permiso de audio por versión del sistema |
| `app/src/main/java/mx/musicalesdoris/soniq/library/SoniqFolderImport.kt` | Progreso y cancelación de escaneos SAF en Compose |
| `app/src/main/java/mx/musicalesdoris/soniq/library/sections/LibraryCollectionContent.kt` | Acciones y filas comunes de LazyListScope, selección contextual y búsqueda |
| `app/src/main/java/mx/musicalesdoris/soniq/library/services/EmbeddedLyricsReader.kt` | Extracción adicional de letras MP3, FLAC, MP4 y M4A |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/AppContainer.kt` | Instancia de aplicación para compartir Room, servicios y sesión |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/documents/AudioTreeAccess.kt` | Recorrido de árboles de DocumentFile y proveedores |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/documents/SafGrants.kt` | Concesiones persistentes y exclusión mutua de operaciones de archivos |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/media/AudioOutputAction.kt` | Apertura de selector de salida del sistema |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/media/AudioOutputMonitor.kt` | Cambios de ruta, Bluetooth y compensación por dispositivo |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/media/MediaSessionConnection.kt` | Cliente de MediaSession y traducción de comandos a Media3 |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/media/MediaStoreAudioAccess.kt` | Consultas del proveedor multimedia y permisos Android |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/media/ProfilePhotoAccess.kt` | Decodificación de fotos desde el selector de Android |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/storage/CatalogDao.kt` | DAO de pistas, disponibilidad y favoritos |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/storage/CatalogEntities.kt` | Relaciones y entidades persistentes Room |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/storage/LyricsDao.kt` | Letras divididas en fragmentos para ajustarse al transporte de SQLite |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/storage/MediaCatalogDao.kt` | Seguimiento y exclusiones por origen de MediaStore |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/storage/PlaylistDao.kt` | Membresías, orden y edición transaccional de listas |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/storage/SafTreeDao.kt` | Árbol SAF, alias y exclusiones |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/storage/SoniqDatabase.kt` | Definición y versión del esquema Room |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/storage/SoniqPreferences.kt` | Claves y flujos de DataStore |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/ui/PlayerVerticalDrag.kt` | Captura y arbitraje del gesto vertical en Compose |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/ui/SoniqClickable.kt` | Respuesta táctil y semántica de pulsación sin recuadros |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/ui/SoniqLibraryControls.kt` | Medidas y controles comunes de biblioteca Compose |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/ui/SoniqPageSheet.kt` | Ventana modal e insets de Android |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/ui/SoniqTitleMarquee.kt` | Marquee de títulos y suspensión bajo hojas |
| `app/src/main/java/mx/musicalesdoris/soniq/platform/ui/SoniqUiTags.kt` | Etiquetas Android para localizar controles durante validación |
| `app/src/main/java/mx/musicalesdoris/soniq/themes/ThemePreviewView.kt` | Vista de muestra de cada tema en Compose |

Room sustituye archivos de catálogo y listas. Media3 conserva la autoridad de transporte y DataStore las preferencias. Las letras incrustadas y planas, Desconocido, la retirada del avatar y el tema inicial SONIQ son decisiones de Android.

## Transporte, búsqueda y almacenamiento en 12.7

Media3 mantiene la intención en playWhenReady, aplica la supresión temporal y decide si se recupera la salida. Una pausa explícita cancela la intención. Una pérdida definitiva, la desconexión de la salida o la política nativa pueden requerir una nueva acción. El estado preparado sin intención se representa en pausa. La sesión se guarda sin una orden de reanudación.

LibraryQueries usa un índice normalizado por catálogo. La equivalencia de caja, acentos, formas de ancho y separadores comunes usa Unicode y Locale.ROOT. Foundation aplica localizedStandardContains y puede distinguir otras variantes según el idioma. Favoritos, Canciones y el reproductor mantienen sus identidades y contextos.

La inspección de portadas se confirma en un diálogo de Material3. Room y la sesión activa definen las referencias protegidas al aplicar la lista de candidatas. La interfaz de almacenamiento mantiene las métricas propias de Android y la limpieza de caché RAM.
