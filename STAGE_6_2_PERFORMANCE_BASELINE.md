# Línea base de rendimiento · 6.2

La línea base de código es el APK de 6.1 C. El Pixel 7 emulado (API 37, 1080 × 2400 px a 420 dpi) utilizó debug y seis pistas reales para los escenarios de reproducción y arranque. En otro AVD aislado API 36 se preparó el corpus real de importación SAF. El Samsung SM-S918B, API 37, 1440 × 3088 px a 600 dpi y hasta 120 Hz se inventarió por ADB. La pantalla estaba bloqueada y el usuario indicó continuar sólo en emuladores. [Dispositivos](build/stage6.1C/dispositivos.log) · [APK base](build/stage6.1C/SHA256SUMS.txt).

| Registros Room sintéticos | p50 de proyección completa | p50 de seis consultas de búsqueda |
|---:|---:|---:|
| 500 | 94,61 ms | 46,77 ms |
| 2.000 | 480,20 ms | 146,35 ms |
| 10.000 | 2.368,89 ms | 563,59 ms |

Cada operación tiene quince muestras, tomadas después de tres secuencias de calentamiento de búsqueda. Las agrupaciones contienen títulos largos, homónimos, datos incompletos, portadas simuladas y tres extensiones. Los URI de estos registros identifican fixtures de Room. La cifra de escritura de esas filas mide Room y se mantiene separada de la importación de canciones reales. [Registro instrumentado](build/stage6.2/antes/benchmark.log) · [Muestras completas](build/stage6.2/antes/benchmark-logcat.log).

El perfil dirigido halló normalización repetida al buscar y ordenar y suscripción de toda la biblioteca a cambios de posición. Las cien selecciones MP3/FLAC/M4A y cien operaciones Play/Pause completaron sus mediciones de sesión. El primer ensayo de portadas intentó usar un identificador temporal fuera del formato permitido y se repitió con un UUID válido sobre el mismo APK de aplicación. [Caché de portadas](build/stage6.2/antes/arte.log) · [Muestras de caché](build/stage6.2/antes/arte-logcat.log).

[Capturas de arranque, fotogramas, CPU y memoria](build/stage6.2/antes/). El retorno desde Inicio se registra con el estado de arranque que devuelve Activity Manager. El primer resultado accesible tras am start incluye el coste de volcar la jerarquía. El registro de batería del emulador no representa consumo de hardware físico.
