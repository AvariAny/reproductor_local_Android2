# SONIQ Android2 — QA de 6.1 B.2

Se usó el AVD Pixel 7 aislado con Android API 37 y el catálogo de seis audios de control de B.1. El Samsung SM-S918B estaba conectado y recibió una compilación de B.2 mediante `adb install -r`, que devolvió `Success`. La pantalla se bloqueó antes de la interacción. Por indicación del usuario, las comprobaciones de gestos y la instalación de la compilación final continuaron en el emulador. La aceptación visual en hardware permanece pendiente. [Registro del Samsung](build/stage6.1B.2/samsung.log).

## Compilación y pruebas

| Comprobación | Resultado |
|---|---|
| `assembleDebug` y `assembleDebugAndroidTest` | Correctos. [Registro completo de Gradle](build/stage6.1B.2/gradle.log). |
| `testDebugUnitTest` | 20 pruebas aprobadas, incluidas dos sobre histéresis y página confirmada. [Resultados JUnit](build/stage6.1B.2/unit-xml/). |
| `lintDebug` | Correcto. 0 errores y los mismos 7 avisos de B.1. [Informe HTML](build/stage6.1B.2/lint.html) · [XML](build/stage6.1B.2/lint.xml). |
| Regresiones de B.2 | B.1 reprodujo dos fallos. B.2 aprobó ambas pruebas con el dedo aún en pantalla. [Reproducción inicial con B.1](build/stage6.1B.2/regresiones-antes/instrumentation.log) · [B.1 con el APK de pruebas final](build/stage6.1B.2/regresiones-b1-con-instrumentacion-final/instrumentation.log) · [B.2](build/stage6.1B.2/regresiones-verificadas/instrumentation.log). |
| Suite instrumentada general | 36 aprobadas, 9 omitidas por sus condiciones y 0 fallidas. Los diez recorridos, los veinte ciclos, las dos regresiones y la prueba de reordenación aprobaron en esta misma ejecución. [Instrumentación completa](build/stage6.1B.2/general-verificada/instrumentation.log) · [Logcat](build/stage6.1B.2/general-verificada/logcat.log). |
| `git diff --check` | Correcto. [Comprobación de Git](build/stage6.1B.2/git-verificacion.log). |

## Evidencia de los gestos

| Control | Evidencia |
|---|---|
| BUG-01 · Arrastre horizontal y coherencia de cabecera (NV-01, VS-01) | Grabaciones de Canciones ↔ Favoritos y aserciones en el punto medio. La prueba sostenida verifica título, pestaña, reversión y posición del control de Configuración. [Antes](build/stage6.1B.2/antes/cabecera.mp4) · [Después](build/stage6.1B.2/despues/cabecera.mp4). |
| BUG-02 · Expansión y cancelación (VS-01) | La prueba de un gesto sostenido mide el borde de la superficie en dos alturas y compara la posición del minirreproductor con el reposo. La grabación muestra expansión desde abajo, cancelación y minimización desde la portada. [Antes](build/stage6.1B.2/antes/expansion.mp4) · [Después](build/stage6.1B.2/despues/expansion.mp4) · [Fotograma de B.2](build/stage6.1B.2/despues/expansion-en-arrastre.png). |
| Repetición de los gestos | Diez recorridos completos por las siete secciones, de ida y vuelta. La prueba comprobó la pestaña, el minirreproductor y la posición exacta de una fila al volver a Canciones. La prueba de veinte ciclos alternó velocidades y mantuvo la sesión entre expansiones y minimizaciones. [Recorridos](build/stage6.1B.2/pager-diez-recorridos/instrumentation.log). |
| Slider y cola (RP-02) | El arrastre horizontal del slider cambió la posición con la portada aún visible. La cola se abrió y Atrás volvió al reproductor sin alterar la sesión. La prueba de reordenación por arrastre comprobó la secuencia en la cola real. |

Para aislar el gesto sostenido en Android API 37, la versión final de las regresiones entrega los eventos táctiles a la Activity y toma las muestras durante el gesto. La suite general usa gestos ADB para los recorridos, los ciclos y los controles. Las primeras pasadas detectaron que la prueba de ida y vuelta medía una fila con el pager en movimiento e incluía la altura de la cabecera de contenido en la espera del pager. La prueba espera la coordenada horizontal de reposo y conserva la comparación exacta de la fila de la biblioteca. [Primera ejecución general](build/stage6.1B.2/general/instrumentation.log) · [Repetición aislada](build/stage6.1B.2/pager-diez-recorridos/instrumentation.log).

## Alcance de la verificación

Las fases condicionadas de SAF (árbol, recuperación y escala), MediaStore, persistencia tras reinicio y perfil tras reinicio requieren sus catálogos o preparaciones dedicadas. El cambio se concentra en la presentación de la biblioteca y la apertura de la hoja SONIQ. La prueba condicionada de orden de Géneros y Carpetas comprueba sus llamadas de reproducción en el árbol SAF B.1. La suite general sí recorre esas secciones y verifica el acceso a detalles. El contrato de reproducción y el orden de sus filas conservan las mismas llamadas. Se conservó la evidencia B.1 y se evitó repetir su auditoría completa. [QA anterior](STAGE_6_1_B_1_QA_REPORT.md).

El APK utiliza el mismo identificador `mx.musicalesdoris.soniq`. [APK de entrega](build/stage6.1B.2/SONIQ-6.1B.2-debug.apk) · [SHA-256](build/stage6.1B.2/SHA256SUMS.txt) · [Firma](build/stage6.1B.2/apk-firma.log) · [Paquete](build/stage6.1B.2/apk-paquete.log).
