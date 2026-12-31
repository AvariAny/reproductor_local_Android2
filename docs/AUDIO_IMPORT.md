# Importación de audio

IMP-01 · FN-01 a FN-08. Ajustes → Importar audio concentra selección múltiple, vínculo, consulta de raíz, actualización y desvinculación. La sección Carpetas solo organiza la biblioteca.

## Identidad y metadatos

Priorizar una referencia de origen verificable y conservar UUID. Una huella completa permite contrastar contenido. No fusionar homónimos por título, tamaño o nombre. Evitar recuperar por huella ambigua. Si una pista antigua quedó inaccesible antes de tener huella, recuperar primero la referencia original cuando sea posible. No descartar el registro durante el reintento.

Preferir etiquetas de pista válidas. SongNameParser aplica reservas por nombre. Conservar nulos para duración, género y álbum desconocidos. FLACMetadataReader complementa el lector de plataforma. El mismo flujo alimenta [letras](LYRICS.md). No reescribir etiquetas ni audio.

## Flujos nativos

LibraryImport deduplica URI en orden y clasifica altas, recuperaciones, duplicados y fallos. MusicImportService consulta el catálogo bajo SafGrants. MusicFolderService recorre el árbol elegido y empareja un único LRC con un único audio del mismo directorio. DeviceMusicDiscovery y MediaCatalogReconciler actualizan el catálogo desde MediaStore con permiso. Una raíz SAF es distinta de la sección Carpetas.

IM-01 mantiene alias y exclusiones de árbol. IM-02 comprueba identidad y concesión. IM-03 contrasta huellas de contenido donde están disponibles. Las exclusiones sobreviven al reescaneo. Eliminar de la biblioteca no elimina el audio. Recuperar acceso conserva la fila, incluso si cambia la URI. No liberar una concesión compartida mientras otro vínculo la requiera.
