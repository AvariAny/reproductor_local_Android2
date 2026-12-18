# QA · 6.3

Las pruebas usan un emulador API 37 de seis pistas para la suite general y un AVD exclusivo para revocaciones, importación incremental y reinicios. El AVD API 36 retiene el corpus sintético real de 500 archivos. Los casos generales cuentan por separado las omisiones por condición.

[Compilación debug y lint](build/stage6.3/gradle-debug-final.log) · [Huellas de APK](build/stage6.3/SHA256SUMS.txt).

## Avisos históricos de lint

| Aviso | Clasificación |
|---|---|
| Versiones de androidx.test:runner y androidx.test.ext:junit, dos avisos | Justificados para esta entrega. Son dependencias de prueba fijadas y la actualización masiva queda fuera del alcance. |
| Versiones de Compose BOM, Activity Compose, ExifInterface, Lifecycle Compose, dos de Media3, dos de Room y DataStore, nueve avisos adicionales del lint de entrega | Justificados. El aviso indica una versión posterior disponible. Se conservaron las dependencias con las que se construyó el candidato y se dejó su revisión para una actualización coordinada. |
| LockedOrientationActivity y DiscouragedApi, dos avisos | Aceptados previamente. Se conserva la orientación vertical aprobada. |
| ExportedService | Justificado. Media3 expone el servicio para Android y aplica la política de conexión del controlador. |
| DataExtractionRules | Corregido con reglas explícitas Android 12+ y reglas heredadas. |
| IconLauncherShape | Pendiente con riesgo visual menor en lanzadores que aplican máscara. El refinamiento del icono queda para la etapa posterior. |

El lint de entrega registró 15 avisos y 0 errores. Seis avisos históricos permanecen y se añadieron nueve comprobaciones de versiones disponibles. [Lint completo](build/stage6.3/lint.html).

## Diagnóstico de la primera serie

La primera pasada general cumplió. La segunda intentó tocar el minirreproductor cuando su anclaje ya era visible pero todavía concluía la animación de regreso de la hoja. Se añadió una espera de la transición en el ensayo, seguida de la misma verificación de anclaje y los veinte ciclos. El APK de aplicación conservó exactamente el SHA-256 49dd368286920934d92e6b00e6c553dbc94cb9c14a93ad19728fb7ff4a306235. [Primera serie](build/stage6.3/ejecucion-general-final.log) · [Prueba repetida de veinte ciclos](build/stage6.3/veinte-ciclos-repetidos/instrumentation.log).

Una segunda serie detectó que el encabezado podía volver a sus coordenadas antes que la fila de la primera canción. Durante ese fotograma la fila quedó un píxel a la izquierda. El ensayo espera ahora a que ambas coordenadas vuelvan a su valor original y conserva la comprobación exacta y las diez idas y vueltas. [Segunda serie](build/stage6.3/ejecucion-general-verificada.log) · [Compilación final de pruebas](build/stage6.3/gradle-tres-pasadas.log).

La tercera pasada de la serie siguiente mantuvo la hoja de temas abierta después del toque inyectado. La captura de diagnóstico confirma que el botón Cerrar y el panel seguían presentes. La prueba usa la acción accesible del mismo botón, verifica el regreso al perfil, vuelve a medir los límites del minirreproductor y comprueba pista, cola y reproducción. El APK de aplicación conserva su huella. [Serie anterior](build/stage6.3/ejecucion-general-tres-pasadas.log) · [Tercera pasada y traza](build/stage6.3/general-tres-pasadas/run-3/instrumentation.log) · [Contraprueba del selector](build/stage6.3/cierre-selector-entrega/instrumentation.log).

Las series preliminares usaron el mismo APK de aplicación y distintas compilaciones de instrumentación. Cada registro conserva las huellas de su ensayo. [Instrumentación inicial](build/stage6.3/condicionados/APK_SHA256SUMS.txt) · [Primera repetición de escenarios condicionados](build/stage6.3/condicionados-repeticion/APK_SHA256SUMS.txt) · [Huellas finales](build/stage6.3/SHA256SUMS.txt).

En el reinicio dedicado a perfil y cola, el proceso del AVD se cerró y se abrió de nuevo sobre la misma imagen de datos. El par de identificadores de arranque documenta el reinicio y las dos comprobaciones de restauración aprobaron. [Identificadores de arranque](build/stage6.3/condicionados-final/reinicio-perfil-cola.txt).

El ensayo multimedia de API 37 completó las aserciones y escribió el resultado. La impresión final del carácter Ω falló por la codificación de la consola. Una comprobación independiente volvió a cotejar el JSON, las huellas de los archivos y las dos copias Room. [Salida original](build/stage6.3/condicionados-final/medios-limite.log) · [Verificación independiente](build/stage6.3/api37-medios-limite/verificacion-independiente.log).

En el árbol de carpetas, ADB agotó el tiempo al ordenar el segundo reinicio. Se recuperó el AVD sin limpiar su almacenamiento. Después de probar la escala, se volvió a seleccionar la carpeta del árbol y se reinició Android. Las dos fases pendientes usaron los UUID registrados antes del incidente y verificaron el acceso, las exclusiones y la separación del árbol. Las huellas instaladas de ambos APK coinciden con las de la serie general. [Intento inicial](build/stage6.3/condicionados-final/tree.log) · [Reinicio del árbol](build/stage6.3/condicionados-final-reparacion/reinicio-arbol.txt) · [Repetición](build/stage6.3/condicionados-final-reparacion/tree-resume-reselect.log).

## Resultados instrumentados y de entrega

Compilación debug y APK de instrumentación verificados. JVM 20 aprobadas, 0 fallos y 0 omitidas. Lint 0 errores y 15 avisos. [Gradle](build/stage6.3/gradle-entrega.log) · [Firma debug](build/stage6-final/apk-firma.log).

| Pasada general | Aprobadas | Omitidas | Fallidas | Registro |
|---|---:|---:|---:|---|
| 1 | 37 | 12 | 0 | [Instrumentación](build/stage6.3/general-entrega/run-1/instrumentation.log) |
| 2 | 37 | 12 | 0 | [Instrumentación](build/stage6.3/general-entrega/run-2/instrumentation.log) |
| 3 | 37 | 12 | 0 | [Instrumentación](build/stage6.3/general-entrega/run-3/instrumentation.log) |

La suite deja los supuestos de SAF, MediaStore, reinicio y perfilado para sus recorridos dedicados. [Huellas de las tres pasadas](build/stage6.3/general-entrega/APK_SHA256SUMS.txt).

| Escenario condicionado | Fases |
|---|---|
| MediaStore e identidad | [mediastore-identidad](build/stage6.3/condicionados-final/mediastore-identidad/instrumentation.log) aprobada |
| Observador MediaStore | [mediastore-observador](build/stage6.3/condicionados-final/mediastore-observador/instrumentation.log) aprobada |
| Perfil y avatar tras reinicio | [perfil-write](build/stage6.3/condicionados-final/perfil-write/instrumentation.log) aprobada · [perfil-verify](build/stage6.3/condicionados-final/perfil-verify/instrumentation.log) aprobada |
| Cola y posición tras reinicio | [cola-write](build/stage6.3/condicionados-final/cola-write/instrumentation.log) aprobada · [cola-verify](build/stage6.3/condicionados-final/cola-verify/instrumentation.log) aprobada |
| Posición con permiso revocado | [posicion-revocada](build/stage6.3/condicionados-final/posicion-revocada/instrumentation.log) aprobada |
| Recuperación SAF | [saf-revoke](build/stage6.3/condicionados-final/saf-revoke/instrumentation.log) aprobada · [saf-confirm](build/stage6.3/condicionados-final/saf-confirm/instrumentation.log) aprobada |
| Árbol SAF | [arbol-before](build/stage6.3/condicionados-final/arbol-before/instrumentation.log) aprobada · [arbol-record](build/stage6.3/condicionados-final/arbol-record/instrumentation.log) aprobada · [arbol-after](build/stage6.3/condicionados-final-reparacion/arbol-after/instrumentation.log) aprobada · [arbol-detach](build/stage6.3/condicionados-final-reparacion/arbol-detach/instrumentation.log) aprobada |
| Escala preliminar de 100 pistas | [escala-100](build/stage6.3/condicionados-final/escala-100/instrumentation.log) aprobada |
| Orden en Géneros y Carpetas | [orden-generos-carpetas](build/stage6.3/condicionados-final/orden-generos-carpetas/instrumentation.log) aprobada |

Regresión de privacidad aprobada en la sesión de plataforma y al reconectar el controlador interno. [Registro](build/stage6.3/privacidad-final/instrumentation.log).

La actualización en API 36 conservó los 500 UUID y la integridad de Room. [Actualización](build/stage6.3/actualizacion-final-api36.log).

Los tres casos del banco optativo también se ejecutaron y aprobaron con los APK finales. [Banco final](build/stage6.3/benchmark-final/instrumentation.log).

[Huellas de la serie condicionada final](build/stage6.3/condicionados-final/APK_SHA256SUMS.txt). [Huellas en el emulador](build/stage6.3/condicionados-final/apk-instalados.sha256).

[Huellas de la repetición condicionada](build/stage6.3/condicionados-final-reparacion/APK_SHA256SUMS.txt).

El editor de listas aceptó la escritura al 200 % con Gboard visible. Nombre, Cancelar y Crear lista quedaron accesibles. [Captura](build/stage6.3/lista-ime-200-final/ime.png) · [Registro](build/stage6.3/editor-ime-200-final.log).

SONIQ mantuvo la sesión activa en las diez muestras de cinco minutos con pantalla apagada en API 37. La última muestra registró 298.942 ms de posición. [Registro](build/stage6.3/pantalla-apagada-api37-final.log).

El evento de teclado inyectado no llegó a pausar el emulador al final de la medición. La pausa se confirmó por separado con el servicio multimedia de Android y la pantalla seguía apagada. [Comprobación de pausa](build/stage6.3/pausa-plataforma-api37.log).

En las diez muestras de esa sesión, el PSS pasó de 94.454 a 92.949 KiB, con un rango de 92.672 a 94.454 KiB. [Memoria, sesión y posición](build/stage6.3/api37-pantalla-apagada-final/).

[Build release](build/stage6.3/gradle-release-final.log) · [APK release sin firmar](build/stage6.3/SONIQ-6.3-release-unsigned.apk) · [AAB sin firmar](build/stage6.3/SONIQ-6.3-release-unsigned.aab) · [Hashes de entrega](build/stage6.3/ARTEFACTOS-SHA256.txt).
