# SONIQ Android2 · QA 6.1 B.1

La línea base se compiló desde el HEAD inicial. Las pruebas de esta etapa usan el AVD aislado Pixel 7 en el puerto 5564. El teléfono físico permanece fuera de la ejecución. El lanzador registra las fases general y dedicada y detiene la secuencia general al primer fallo. Conserva los logs y las capturas de QA-01. [Lanzador](build/stage6.1B.1/qa.py).

## Resultados

<!-- B1_QA_START -->
| Validación | Resultado | Evidencia |
| --- | --- | --- |
| assembleDebug y assembleDebugAndroidTest | Aprobadas | [Gradle](build/stage6.1B.1/gradle-final.log) |
| JVM | 18 aprobadas, 0 omitidas, 0 fallidas | [XML](build/stage6.1B.1/unit-xml) |
| lintDebug | 0 errores y 9 avisos | [Informe](build/stage6.1B.1/lint.html) |
| git diff --check | Código de salida 0 | [Git](build/stage6.1B.1/git-diff-check.log) |
| General 1 | 33 aprobadas, 9 omitidas, 0 fallidas | [Instrumentación](build/stage6.1B.1/general-B/run-1/instrumentation.log) · [logcat](build/stage6.1B.1/general-B/run-1/logcat.log) |
| General 2 | Ejecución pendiente | Pendiente |
| General 3 | Ejecución pendiente | Pendiente |

La revisión inicial registró dos fallos de instrumentación. El buscador físico expone su campo editable y su descripción en nodos distintos. El ensayo del reproductor empezaba el gesto siguiente mientras la portada todavía se desplazaba. Las pruebas revisadas esperan el campo editable y la posición final de la portada y el mini. Se conservaron las comprobaciones de pista, cola, posición, repetición, aleatorio y estado de reproducción. [Primera revisión](build/stage6.1B.1/general-A/run-1/instrumentation.log) · [Capturas de los fallos](build/stage6.1B.1/general-A/run-1/failures).

Lint conserva los siete avisos históricos e informa dos adicionales en B.1. `ComposableNaming` corresponde al nombre del despachador común. `ModifierParameter` corresponde al parámetro específico de la portada en el reproductor.

### Fases condicionadas

| Caso | Fases aprobadas | Evidencia |
| --- | ---: | --- |
| Identidad MediaStore | 0/1 | mediastore-identidad pendiente |
| Observador MediaStore con audio activo | 0/1 | mediastore-observador pendiente |
| Tema y avatar tras reinicio | 0/2 | perfil-write pendiente · perfil-verify pendiente |
| Cola, contexto y posición tras reinicio | 0/2 | cola-write pendiente · cola-verify pendiente |
| Posición de pista con permiso revocado | 0/1 | posicion-revocada pendiente |
| Recuperación SAF con identidad estable | 0/2 | saf-revoke pendiente · saf-confirm pendiente |
| Árbol SAF, cancelación, reinicio, exclusión y desvinculación | 0/4 | arbol-before pendiente · arbol-record pendiente · arbol-after pendiente · arbol-detach pendiente |
| Escala preliminar de cien pistas | 0/1 | escala-100 pendiente |
| Cobertura adicional de orden en géneros y carpetas | 0/1 | orden-generos-carpetas pendiente |

La suite general registra nueve omisiones por parámetros. Ocho tienen su fila dedicada y la prueba de orden de géneros y carpetas se registra como cobertura adicional. Cada reinicio se verifica en el emulador. La estabilidad acústica y gestual en un dispositivo del usuario sigue pendiente.

### Evidencia visual de B.1

- [Foto personalizada en la apertura 20](build/stage6.1B.1/general-B/run-1/capturas/stage61b1-avatar-19.png).
- [Reproductor abierto por arrastre](build/stage6.1B.1/general-B/run-1/capturas/stage61b1-player-expandido.png).
- [Biblioteca restaurada tras arrastrar la portada](build/stage6.1B.1/general-B/run-1/capturas/stage61b1-player-minimizado.png).
- [Carpetas tras navegar horizontalmente](build/stage6.1B.1/general-B/run-1/capturas/stage61b1-pager-6.png).
- [Comparación de 4,5 px antes y 0 px después](build/stage6.1B.1/medicion-inicial.txt).
- [Grabación de la línea base](build/stage6.1B.1/baseline/antes.mp4).
<!-- B1_QA_END -->

La validación física, el rendimiento formal y la aceptación definitiva siguen pendientes.
