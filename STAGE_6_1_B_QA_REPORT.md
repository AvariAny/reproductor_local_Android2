# SONIQ Android2 · Validación QA-01 de 6.1 B

La referencia es el Android `develop` con HEAD inicial `b8ed05d222443c7e1ccb7d3b78d5a77e61aba76b` y los cambios locales de 6.1 B. Se usaron dispositivos virtuales API 37, con APK y test APK del mismo build. El teléfono físico quedó fuera de la ejecución. [Informe de implementación](STAGE_6_1_B_REPORT.md).

## Diagnóstico y acción sobre los fallos

| Síntoma de 6.1 A | Causa identificable y corrección en 6.1 B |
| --- | --- |
| Cinco casos detenidos en «Colección completa» | Se consultaba cualquier ventana activa y un texto de una lista perezosa sin identificar su dueño. El APK 6.1 A alcanzó el encabezado en la corrida de control, por lo que la ventana exacta de los fallos históricos no pudo reconstruirse sin su jerarquía. El fixture registra explícitamente la decisión de permiso inicial antes de montar la Activity. El AVD de árbol mostró ese diálogo en su primera apertura. [Captura del AVD limpio](build/stage6.1B/capturas/saf-avd-dialogo-inicial.png). La prueba espera la ventana de SONIQ y verifica el texto y su ID estable. |
| Posición `0:12` | El selector histórico podía coincidir con cualquier etiqueta de tiempo visible. La prueba ahora comprueba primero la posición RESTAURADA exacta de Media3 y luego exige `0:12` en dos campos diferenciados, mini y reproductor. Las condiciones de pista, estado y continuación desde la posición siguen vigentes. |
| Estado deshabilitado de «Siguiente» | El selector histórico podía encontrar un control de otra superficie. Ahora se consulta el ID propio de cada instancia de Siguiente, se verifica el texto accesible y su habilitación, se ejecuta el toque y se exige que no cambie la sesión. El caso comprueba que el control se habilita al volver a tener siguiente. |
| «Abrir reproductor» | Se acota la búsqueda al control del mini en la ventana de la app, conservando y verificando su etiqueta. La primera corrida de 6.1 B reveló que Compose exportaba etiqueta e ID como nodo e hijo separados. El XML mostró límites idénticos para ambos. [Jerarquía antes de cerrar la actividad](build/stage6.1B/general-A/run-1/failures/active-activity-503855460800.xml). ID y etiqueta se publican juntos y la prueba valida el control o su etiqueta descendiente dentro del mismo nodo etiquetado. |

La [corrida de control de 6.1 A](build/stage6.1B/baseline/instrumentation.log) tuvo 6 aprobadas y 2 fallidas. Un documento SAF recuperado podía carecer de padre verificable pese a conservar el mismo UUID. La regresión de carpetas ahora elige una pista de una carpeta verificable y conserva el caso de Horizonte FLAC para las demás rutas. También se observó que el `isPlaying` de un controlador se desactiva antes de recibir la posición final de pausa. El ensayo de temas prepara una pausa en 2.000 ms y espera la confirmación de la sesión antes de abrir la ficha. Conserva la comparación exacta de posición, pista, contexto, cola y perfil antes y después.

La [primera revisión instrumentada de 6.1 B](build/stage6.1B/general-A/run-1/instrumentation.log) se detuvo con 23 aprobadas, 7 fallidas y 8 omitidas. Conserva su evidencia. Los resultados de una revisión no se mezclan con los de la siguiente. El lanzador exige tres pasadas consecutivas del mismo APK y detiene la secuencia si falla una. Los sondeos de UI esperan una condición observable dentro de los límites del caso. La evidencia se captura antes de cerrar la Activity y el listener registra las excepciones fuera de ella.

## Resultados del APK de entrega

<!-- QA_RESULTS START -->
Los APK corresponden a `9e62cbfd07ac43f5…` (app) y `0e4577eea7819f57…` (pruebas).

| Validación | Resultado | Evidencia |
| --- | --- | --- |
| assembleDebug y assembleDebugAndroidTest | Aprobadas | [Gradle](build/stage6.1B/gradle.log) |
| Pruebas JVM | 16 aprobadas, 0 fallidas y 0 omitidas | [XML](build/stage6.1B/unit-xml/) |
| lintDebug | 0 errores, siete avisos del diagnóstico previo, sin nuevos IDs | [Lint](build/stage6.1B/lint.txt) |
| General 1 | 30 aprobadas, 0 fallidas, 8 omitidas por sus parámetros | [Instrumentación](build/stage6.1B/general-B/run-1/instrumentation.log) · [logcat](build/stage6.1B/general-B/run-1/logcat.log) |
| General 2 | 30 aprobadas, 0 fallidas, 8 omitidas por sus parámetros | [Instrumentación](build/stage6.1B/general-B/run-2/instrumentation.log) · [logcat](build/stage6.1B/general-B/run-2/logcat.log) |
| General 3 | 30 aprobadas, 0 fallidas, 8 omitidas por sus parámetros | [Instrumentación](build/stage6.1B/general-B/run-3/instrumentation.log) · [logcat](build/stage6.1B/general-B/run-3/logcat.log) |
| Git y referencia solo lectura | Comprobados en Android2 e iOS | [Git, rutas y hashes](build/stage6.1B/git-verificacion.log) |

### Ocho casos condicionados

| Caso | Estado y fases | Evidencia |
| --- | --- | --- |
| Identidad de MediaStore | Aprobado (1/1 fases) | [mediastore-identidad](build/stage6.1B/dedicated/mediastore-identidad/instrumentation.log) |
| Observador MediaStore con audio activo | Aprobado (1/1 fases) | [mediastore-observador](build/stage6.1B/dedicated/mediastore-observador/instrumentation.log) |
| Perfil y avatar tras reinicio | Aprobado (2/2 fases) | [perfil-write](build/stage6.1B/dedicated/perfil-write/instrumentation.log) · [perfil-verify](build/stage6.1B/dedicated/perfil-verify/instrumentation.log) |
| Cola, contexto y posición tras reinicio | Aprobado (2/2 fases) | [cola-write](build/stage6.1B/dedicated/cola-write/instrumentation.log) · [cola-verify](build/stage6.1B/dedicated/cola-verify/instrumentation.log) |
| Pista sin permiso conserva posición independiente | Aprobado (1/1 fases) | [posicion-revocada](build/stage6.1B/dedicated/posicion-revocada/instrumentation.log) |
| Revocación SAF y recuperación de identidad | Aprobado (2/2 fases) | [saf-revoke](build/stage6.1B/dedicated/saf-revoke/instrumentation.log) · [saf-confirm](build/stage6.1B/dedicated/saf-confirm/instrumentation.log) |
| Árbol SAF, homónimos, cancelación, reinicio, exclusión y desvinculación | Aprobado (4/4 fases) | [arbol-before](build/stage6.1B/dedicated/arbol-before/instrumentation.log) · [arbol-record](build/stage6.1B/dedicated/arbol-record/instrumentation.log) · [arbol-after](build/stage6.1B/dedicated/arbol-after/instrumentation.log) · [arbol-detach](build/stage6.1B/dedicated/arbol-detach/instrumentation.log) |
| Escenario preliminar de 100 archivos | Aprobado (1/1 fases) | [escala-preliminar-100](build/stage6.1B/dedicated/escala-preliminar-100/instrumentation.log) |

La sesión general omitió esos ocho casos por sus parámetros. Las ejecuciones dedicadas se registran por método y fase, con sus propios archivos de instrumentación y logcat. Los logs de intentos anteriores permanecen en sus carpetas.

Las siete advertencias conservadas son dos `GradleDependency`, `LockedOrientationActivity`, `DiscouragedApi`, `ExportedService`, `DataExtractionRules` e `IconLauncherShape`. [Inventario XML y reporte](build/stage6.1B/lint.txt).
<!-- QA_RESULTS END -->

## Alcance de la evidencia

Los casos condicionados se ejecutan con sus parámetros, ruta SAF o permiso correspondiente. En el ensayo de 100 archivos las métricas son preliminares y el corpus formal PF-01 queda en 6.2. La disponibilidad física, TalkBack y la matriz de API/proveedores conservan sus criterios pendientes. Los cambios de diseño pertenecen a 6.1 C.
