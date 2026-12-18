# SONIQ Android2 · Informe consolidado de 6.1 C, 6.2 y 6.3

| Etapa | Entrega |
|---|---|
| 6.1 C | Presentación compacta, texto ampliado y accesibilidad básica. Capturas al 100 %, 130 % y 200 %, teclado visible, TalkBack y tres botones en emulador. [Informe](STAGE_6_1_C_REPORT.md) · [Comparación visual](STAGE_6_1_C_VISUAL_REPORT.md). |
| 6.2 | Mediana de proyección de 10.000 registros de 2.368,9 a 224,2 ms. La secuencia de seis búsquedas de 563,6 a 9,8 ms. SAF real de 500 archivos en dos APK, evidencia de cola, arte y estrés de transporte. [Rendimiento](STAGE_6_2_BENCHMARK_REPORT.md). |
| 6.3 | Reglas explícitas de copia y separación entre metadatos del transporte y cola interna. Compatibilidad estática para las APIs ausentes y ensayos en API 36 y 37. [Informe](STAGE_6_3_REPORT.md) · [Seguridad](STAGE_6_3_SECURITY_REPORT.md). |

## Informes, capturas y artefactos

| Etapa | Evidencia preservada |
|---|---|
| 6.1 C | [Accesibilidad](STAGE_6_1_C_ACCESSIBILITY_REPORT.md) · [QA](STAGE_6_1_C_QA_REPORT.md) · [APK y huella](build/stage6.1C/SHA256SUMS.txt) · [Capturas con B.2](build/stage6.1C/antes/) · [Capturas de C](build/stage6.1C/despues/). |
| 6.2 | [Línea base](STAGE_6_2_PERFORMANCE_BASELINE.md) · [Optimizaciones](STAGE_6_2_OPTIMIZATION_REPORT.md) · [QA](STAGE_6_2_QA_REPORT.md) · [Comparación controlada](build/stage6.2/comparacion-controlada.csv) · [APK y huellas](build/stage6.2/SHA256SUMS.txt). |
| 6.3 | [Compatibilidad por API](STAGE_6_3_COMPATIBILITY_MATRIX.md) · [Persistencia](STAGE_6_3_PERSISTENCE_REPORT.md) · [QA](STAGE_6_3_QA_REPORT.md) · [Artefactos con huella](build/stage6.3/ARTEFACTOS-SHA256.txt). |

El APK release y el AAB se compilaron sin firma de producción autorizada. El APK debug conserva la firma de prueba y sirve para instalar el candidato. [V2 del APK debug](build/stage6-final/apk-firma.log) · [Compilación de release](build/stage6.3/gradle-release-final.log).

## Correspondencia y cambios

El inventario fijado en 35552f75e306ffefc939609d7c697998f6716a61 conserva 92/92 equivalencias reducidas y 96/127 originales. Son métricas de archivos, independientes de cobertura funcional, fidelidad, rendimiento, compatibilidad y aceptación física. El HEAD de iOS e6cdf0ac70b01224accf92e5408ca096a47b5849 incorpora letras sincronizadas y permanece intacto. [Matriz](FINAL_ARCHITECTURE_MATRIX.md) · [Cobertura funcional](FINAL_FUNCTIONAL_COVERAGE.md).

Se modificaron LibraryView, LibraryModels, los componentes espejo de mini, pestañas, perfil, buscador, resumen y editor de listas. Se actualizaron la hoja Android, sus etiquetas de prueba, el manifiesto, el servicio y su controlador, los registros de SAF y DataStore y las pruebas de UI/reproducción. Se añadieron dos XML de backup y el banco instrumentado de rendimiento. [Git](build/stage6-final/git-verificacion.log).

## Verificación final

Compilación debug y de instrumentación correctas. 20 pruebas JVM, 0 errores de lint y 15 avisos. Suite general 3/3 pasadas completas sobre los mismos APK. Escenarios condicionados 9/9 aprobados completos. La matriz registra cuáles API se ejecutaron y cuáles se revisaron. Las omisiones quedan contabilizadas por separado. [Evidencia general y condicionada](STAGE_6_3_QA_REPORT.md). La actualización en API 36 conservó los 500 UUID del catálogo de prueba.

## Alcance de la evidencia

El usuario autorizó realizar las pruebas sólo en emuladores. Quedan pendientes la validación física del APK, el orden completo de foco y locución de TalkBack, la energía en hardware, los periféricos, las versiones de Android sin imagen y las pruebas de proveedor alternativo. La comparación de rendimiento mostró mejoras de catálogo y búsqueda, con jank de navegación pendiente de atribuir. El parpadeo de portadas, el espacio del editor de listas cuando el teclado muestra avisos de sistema al 200 % y las pruebas de UI con colas de tamaño extremo tienen recorridos para la revisión posterior. [Backlog](NEXT_BUGS_AND_DESIGN_BACKLOG.md).

[APK final](build/stage6-final/SONIQ-6.3-final-debug.apk) · [Huellas](build/stage6-final/SHA256SUMS.txt).
