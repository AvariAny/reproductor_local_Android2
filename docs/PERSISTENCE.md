# Persistencia y recuperación

DATA-01 · Room 8 sigue siendo el catálogo único. LibraryPersistence registra las migraciones 1→2 hasta 7→8. 12.7 reutiliza las tablas, claves y permisos existentes.

## Operaciones de biblioteca

SnapshotWriter serializa las ediciones solicitadas a SongLibrary. El cambio de favorito es una actualización SQL atómica. PlaylistDao comprueba existencia y orden dentro de cada transacción. La eliminación de canción conserva exclusiones y limpia relaciones dentro de Room. La importación y los cambios de archivos comparten el bloqueo de SafGrants. Una portada de reemplazo se prepara antes de escribir. Si falla, se retira la nueva y permanece la anterior. Las vistas reciben flujos confirmados y el editor conserva sus campos si no puede guardar.

## Almacenamiento

LibraryStorage suma base, WAL, SHM y archivos privados. El audio vinculado se informa aparte. Letras y DataStore se desglosan sin doble suma. El desglose se puede actualizar manualmente. El diálogo muestra el espacio recuperable y la limpieza queda limitada al conjunto confirmado. Cancelar cierra el diálogo sin iniciar la operación. Antes de eliminar, la limpieza vuelve a consultar canciones, incluidas las inaccesibles, y listas. Al terminar se recalculan las estadísticas. Excluye además las candidatas de sesión, enlaces, subcarpetas y nombres distintos de UUID más huella SHA-256 y extensión jpg. Solo actúa dentro de album_artwork. Vaciar RAM es independiente.

## Preferencias

DataStore conserva selección, cola, tema, avatar, nombre y offsets por salida. Posición en milisegundos y repetición se describen en [reproducción](AUDIO_PLAYBACK.md). Ante fallo de lectura no publicar una selección inicial sustitutiva. Nunca usar migración destructiva ni borrar datos para probar actualizaciones.
