# Banco de rendimiento · 6.2

## Catálogo Room sintético, API 37, APK debug

Cada celda de tiempo muestra p50/p95 en milisegundos. Se tomaron 15 muestras por operación y tamaño. La secuencia de búsqueda agrupa seis consultas, con y sin coincidencias.

| Registros | Proyección B.2/C | Proyección 6.2 | Búsqueda B.2/C | Búsqueda 6.2 |
| ---: | ---: | ---: | ---: | ---: |
| 500 | 94,614 / 139,963 | 61,607 / 119,367 | 46,765 / 76,896 | 10,044 / 26,614 |
| 2.000 | 480,202 / 586,090 | 123,287 / 165,567 | 146,354 / 183,956 | 3,074 / 3,630 |
| 10.000 | 2.368,894 / 4.086,350 | 224,243 / 256,674 | 563,589 / 724,549 | 9,822 / 15,983 |

En 10.000 registros, la lectura Room pasó de 147,138 a 146,765 ms p50. El cálculo de cola aleatoria quedó en 95,326 y 93,654 ms p50, y la reordenación en 2,390 y 2,517 ms p50. Estos dos casos de cola miden el algoritmo sobre la secuencia completa, sin sumar la serialización Media3 o el gesto de la interfaz. [CSV base](build/stage6.2/comparacion.csv) · [Registro 6.2](build/stage6.2/despues/benchmark.log).

## Importación real SAF, API 36, 500 archivos

Un corpus sintético de 500 archivos de audio válidos con MP3, FLAC y M4A produjo 500 altas y ningún rechazo en cada pasada. Se usaron nombres largos, homónimos en carpetas distintas y portadas de fixture, además de huellas SHA-256 verificadas. El recorrido SAF incluyó el selector nativo y el procesamiento real de cada archivo. [Manifiesto de huellas](build/stage6.2/SONIQ-62-real-500.sha256).

| APK | Duración observada | PSS máximo muestreado | Muestras de PSS |
|---|---:|---:|---:|
| 6.1 C | 193,875 s | 126.619 KiB | 82 |
| 6.2 | 123,781 s | 123.182 KiB | 54 |

La duración incluye el intervalo de observación del final del escaneo. La carga simultánea del host difería y el código de ingesta se conservó. Estas dos pasadas comprueban integridad con 500 archivos. Los casos de 2.000 y 10.000 miden registros Room sintéticos. [SAF base](build/stage6.2/antes/importacion-500.log) · [SAF 6.2](build/stage6.2/despues/importacion-500.log).

## Interacción y transporte

La primera comparación de fotogramas sólo grabó Perfetto en 6.2 porque Android rechazó el directorio de la primera pasada. La comparación controlada repite ambos APK sin Perfetto y con la importación detenida. La traza 6.2 permanece disponible para diagnóstico. [Comparación controlada](build/stage6.2/comparacion-controlada.csv) · [Perfetto](build/stage6.2/despues/navegacion.perfetto-trace).

En el ensayo controlado, el cambio de pista dio 118,316 → 113,396 ms p50 y Play/Pause 16,572 → 16,194 ms p50, con 100 muestras por caso. El arranque frío dio 3.560 → 3.697 ms p50 y el arranque con proceso residente 806 → 832 ms, con siete muestras. El primer contenido detectado tras am start, incluyendo el volcado de jerarquía, dio 3.469 → 3.328 ms p50. Gfxinfo observó 39,51 % y 48,36 % de fotogramas lentos, con p95 de 77 y 85 ms en dos recorridos emulados. La comparación comprueba transporte y la ganancia de catálogo. La muestra de fotogramas conserva el jank como hallazgo pendiente. [CSV de igual metodología](build/stage6.2/comparacion-controlada.csv).

El PSS puntual del proceso en reposo fue 103.836 y 103.834 KiB, en navegación 104.628 y 104.394 KiB, y durante reproducción 105.646 y 104.381 KiB. Cada cifra corresponde a una captura. Las lecturas de CPU y batería se conservaron como diagnóstico de ventanas y configuración del emulador. Son insuficientes para estimar consumo sostenido del dispositivo. [Snapshots controlados](build/stage6.2/repeticion-controlada/).
