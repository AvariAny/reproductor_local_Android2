# Letras y sincronización

LYR-01 · FN-32 a FN-37. Una importación manual válida gana a un LRC automático. Para el automático se exige mismo directorio, nombre base y correspondencia única. La letra incrustada es la siguiente opción. Un fallo, una ausencia temporal o un texto sin tiempos no deben degradar una letra sincronizada válida. Mantener la asociación por UUID. FN-39 excluye Eliminar letra de la interfaz.

## Formatos

| Entrada | Interpretación esperada |
| --- | --- |
| MP3 ID3v2.3 y v2.4 | USLT, SYLT admitido y campos de texto LRC reconocidos |
| FLAC | Comentarios Vorbis LYRICS, UNSYNCEDLYRICS y SYNCEDLYRICS |
| MP4 y M4A con AAC o ALAC | Campo ©lyr del contenedor cuando existe |
| LRC externo o manual | Versos con tiempos y palabras Enhanced opcionales |

La presencia de un códec no asegura que exista la etiqueta. El parser limita bytes a 2 000 000, líneas temporales a 24 000 y palabras a 120 000. Offset del archivo se resta al interpretar las marcas. Para seguir la letra se resta al reloj la suma de las compensaciones de pista y salida. Para saltar a una línea se suma esa cantidad. Texto plano incrustado admite desplazamiento manual y sustitución mediante LRC, sin calibración.

## Propiedad y persistencia

La referencia Swift vincula LRC manual o externo. Android añade extracción y texto plano mediante EmbeddedLyricsReader. LyricsService conserva el UUID, procedencia, revisión, fragmentos y compensación de Room. Respetar SUPPRESSED histórico. AudioOutputMonitor solo ofrece calibración por salida cuando puede generar una clave fiable. No se solicitan permisos adicionales para identificar accesorios. Los lectores rechazan entradas no admitidas sin alterar el original.
