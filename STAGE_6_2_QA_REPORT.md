# QA · 6.2

Los tres casos instrumentados del banco terminaron correctamente con 6.2. El transporte alternó MP3, FLAC y M4A, comprobando estado de reproducción antes de tomar cada tiempo. Se midieron 100 cambios de pista y 100 operaciones de reproducción/pausa; el PSS se registró cada 25 operaciones. El caso de portadas separa caché fría y caliente. [Instrumentación 6.2](build/stage6.2/despues/benchmark.log) · [Muestras y PSS](build/stage6.2/despues/benchmark-logcat.log) · [Gradle](build/stage6.2/gradle.log).

El primer ensayo de arte en B.2/C completó el transporte y falló al preparar un nombre de archivo de prueba inválido. La contraprueba con UUID verificó aciertos y fallos de caché sobre el mismo APK base. [Intento conservado](build/stage6.2/antes/benchmark.log) · [Contraprueba](build/stage6.2/antes/arte.log).

Las pruebas generales de 6.3 repiten secciones, gestos, transporte, restauración y cola. En 6.2 la prueba de ordenación a escala es algorítmica. Quedan con alcance parcial el desplazamiento prolongado de la interfaz con 10.000 canciones reales, la importación incremental a escala durante una sesión activa, la observación visual automatizada de cada portada en la secuencia rápida y las sesiones prolongadas con pantalla bloqueada. No se produjo un dato de energía física, Bluetooth ni audio por cable. El usuario autorizó continuar sólo con emuladores.

El candidato final de 6.3 añadió diez muestras durante cinco minutos de reproducción con pantalla apagada, incluyendo posición y PSS en API 37. Se trata de una comprobación de continuidad en emulador. [Ensayo](build/stage6.3/pantalla-apagada-api37-final.log) · [Evidencia de 6.3](STAGE_6_3_QA_REPORT.md).

[Datos comparativos](STAGE_6_2_BENCHMARK_REPORT.md) · [Artefactos](build/stage6.2/SHA256SUMS.txt).
