# SONIQ Android2 · QA 6.1 B.1

El respaldo e732814 de develop contenía los siete componentes espejo y las correcciones de perfil, progreso y gestos. La continuación se verificó con el APK de entrega en un AVD Pixel 7 aislado con Android API 37, en el puerto 5566. El catálogo general parte de seis audios importados por SAF. El teléfono físico permanece pendiente de validación. [Catálogo de control](build/stage6.1B.1/fixture-confirmacion.log) · [SHA-256](build/stage6.1B.1/SHA256SUMS.txt).

## Resultados

| Validación | Resultado | Evidencia |
| --- | --- | --- |
| assembleDebug y assembleDebugAndroidTest | Aprobadas | [Gradle](build/stage6.1B.1/gradle-regresion.log) |
| JVM | 18 aprobadas, 0 omitidas y 0 fallidas | [XML](build/stage6.1B.1/unit-xml) |
| lintDebug | 0 errores y 7 avisos | [Informe](build/stage6.1B.1/lint.html) |
| git diff --check | Código de salida 0 | [Git](build/stage6.1B.1/git-diff-check.log) |
| General 1 | 34 aprobadas, 9 omitidas, 0 fallidas | [Instrumentación](build/stage6.1B.1/general-validacion/run-1/instrumentation.log) · [logcat](build/stage6.1B.1/general-validacion/run-1/logcat.log) |
| General 2 | 34 aprobadas, 9 omitidas, 0 fallidas | [Instrumentación](build/stage6.1B.1/general-validacion/run-2/instrumentation.log) · [logcat](build/stage6.1B.1/general-validacion/run-2/logcat.log) |
| General 3 | 34 aprobadas, 9 omitidas, 0 fallidas | [Instrumentación](build/stage6.1B.1/general-validacion/run-3/instrumentation.log) · [logcat](build/stage6.1B.1/general-validacion/run-3/logcat.log) |

El lanzador detiene la serie tras un fallo y registra los parámetros, los resultados individuales, la jerarquía y las capturas disponibles. [Huellas de la serie general](build/stage6.1B.1/general-validacion/APK_SHA256SUMS.txt) · [Lanzador](build/stage6.1B.1/qa.py).

## Fallos del respaldo y correcciones

En la segunda pasada del respaldo, el ciclo 15 dejó abierto el reproductor tras un arrastre sobre la portada. La capa fija del diálogo recibe el contacto inicial. La detección usa los límites visibles de la portada y conserva el desplazamiento del contenido y los controles para los demás contactos. La regresión exige los veinte ciclos, verifica la sesión y prueba un arrastre que comienza fuera de la imagen. [Fallo del respaldo](build/stage6.1B.1/general-F/run-2/instrumentation.log) · [Evidencia](build/stage6.1B.1/general-F/run-2/failures).

En la primera pasada de la continuación, el caso de conflicto táctil dejó abierto el reproductor al pulsar Cerrar justo después de desplazar el contenido. La regresión prueba el botón por separado de ese arrastre y verifica Atrás mientras el diálogo sigue abierto. Los casos dedicados conservan el mismo APK de aplicación. [Primera pasada de la continuación](build/stage6.1B.1/general-cierre/run-1/instrumentation.log) · [Regresión específica](build/stage6.1B.1/gesto-confirmacion/instrumentation.log).

El selector del árbol permanecía en la raíz porque el botón inferior cubría Música. El recorrido de QA desplaza el listado para tocar una fila visible y reconoce los rótulos del selector independientemente de sus mayúsculas. [Intento del árbol en el respaldo](build/stage6.1B.1/dedicated-release-tree.log) · [Intento de escala en el respaldo](build/stage6.1B.1/dedicated-release-scale.log).

## Ensayos condicionados

| Caso | Fases aprobadas | Evidencia |
| --- | ---: | --- |
| Identidad MediaStore | 1/1 | [mediastore-identidad](build/stage6.1B.1/dedicated-cierre/mediastore-identidad/instrumentation.log) |
| Observador MediaStore con audio activo | 1/1 | [mediastore-observador](build/stage6.1B.1/dedicated-cierre/mediastore-observador/instrumentation.log) |
| Tema y avatar tras reinicio | 2/2 | [perfil-write](build/stage6.1B.1/dedicated-reinicio-estable/perfil-write/instrumentation.log) · [perfil-verify](build/stage6.1B.1/dedicated-reinicio-estable/perfil-verify/instrumentation.log) |
| Cola, contexto y posición tras reinicio | 2/2 | [cola-write](build/stage6.1B.1/dedicated-reinicio-estable/cola-write/instrumentation.log) · [cola-verify](build/stage6.1B.1/dedicated-reinicio-estable/cola-verify/instrumentation.log) |
| Posición de pista con permiso revocado | 1/1 | [posicion-revocada](build/stage6.1B.1/dedicated-cierre/posicion-revocada/instrumentation.log) |
| Recuperación SAF con identidad estable | 2/2 | [saf-revoke](build/stage6.1B.1/dedicated-cierre/saf-revoke/instrumentation.log) · [saf-confirm](build/stage6.1B.1/dedicated-cierre/saf-confirm/instrumentation.log) |
| Árbol SAF, cancelación, reinicio, exclusión y desvinculación | 4/4 | [arbol-before](build/stage6.1B.1/dedicated-cierre/arbol-before/instrumentation.log) · [arbol-record](build/stage6.1B.1/dedicated-cierre/arbol-record/instrumentation.log) · [arbol-after](build/stage6.1B.1/dedicated-cierre/arbol-after/instrumentation.log) · [arbol-detach](build/stage6.1B.1/dedicated-cierre/arbol-detach/instrumentation.log) |
| Escala preliminar de cien pistas | 1/1 | [escala-100](build/stage6.1B.1/dedicated-cierre/escala-100/instrumentation.log) |
| Orden en géneros y carpetas · cobertura adicional | 1/1 | [orden-generos-carpetas](build/stage6.1B.1/dedicated-cierre/orden-generos-carpetas/instrumentation.log) |

La suite general usa soniqPlayback=true y soniqEvidence=true. Las ejecuciones dedicadas conservan los parámetros originales: soniqMediaStore=true, soniqThemeReboot=write/verify, soniqRebootPhase=write/verify, soniqPositionSaf=revoke, soniqSafMode=revoke/confirm, soniqTreePhase=before/record/after/detach, soniqTreeScale=100 y soniqTree=true para el caso adicional. Las fases se contabilizan a partir de los resultados del runner. El caso de cien pistas conserva el alcance preliminar de 5.1. [Huellas de los casos dedicados](build/stage6.1B.1/dedicated-cierre/APK_SHA256SUMS.txt).

El reinicio del árbol continuó tras un arranque en frío sobre el mismo disco temporal. El primer intento de comparar perfil y cola dejó vacíos los archivos de referencia de las pruebas. La repetición comprueba sus tamaños, sincroniza el disco de Android y registra el cambio del identificador de arranque antes de volver a comprobar la persistencia. [Incidencia del primer reinicio](build/stage6.1B.1/dedicated-cierre-tree.log) · [Recuperación del árbol](build/stage6.1B.1/recuperar-casos.log) · [Tamaños y arranque de perfil y cola](build/stage6.1B.1/verificar-reinicio-estable.log) · [Huellas del ensayo de reinicio](build/stage6.1B.1/dedicated-reinicio-estable/APK_SHA256SUMS.txt).

## Evidencia visual

- [Foto local en la apertura veinte](build/stage6.1B.1/general-validacion/run-1/capturas/stage61b1-avatar-19.png).
- [Búsqueda con el teclado visible](build/stage6.1B.1/general-validacion/run-1/capturas/stage61b1-pager-teclado.png).
- [Carpetas al terminar el recorrido horizontal](build/stage6.1B.1/general-validacion/run-1/capturas/stage61b1-pager-6.png).
- [Reproductor expandido por gesto](build/stage6.1B.1/general-validacion/run-1/capturas/stage61b1-player-expandido.png).
- [Biblioteca tras minimizar](build/stage6.1B.1/general-validacion/run-1/capturas/stage61b1-player-minimizado.png).
- [Vídeo de línea base](build/stage6.1B.1/baseline/antes.mp4).
- [Vídeo de la revisión del respaldo](build/stage6.1B.1/capturas/despues.mp4).
- [Medición de geometría del slider reproducida antes de esta continuación](build/stage6.1B.1/medicion-slider.csv).
- [Posiciones extremas en ambas densidades](build/stage6.1B.1/slider-extremos.log).

La validación física de gestos, audio y pantalla en el teléfono queda pendiente.
