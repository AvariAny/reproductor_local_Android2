# Matriz de compatibilidad · 6.3

El candidato mantiene minSdk 26, targetSdk 35 y compileSdk 35. El SDK dispone de imágenes 36 y 37. Las versiones sin imagen ejecutada se anotan como revisión estática.

| API o entorno | Evidencia | Alcance |
|---|---|---|
| 26, 28 | Revisión estática de almacenamiento con READ_EXTERNAL_STORAGE y de los APIs mínimos declarados. | Instalación y ejecución pendientes. |
| 29, 30 | Revisión de MediaStore y restricciones de selección de árbol desde API 30. | Prueba del proveedor y volumen de almacenamiento pendientes. |
| 32 | Revisión estática de permisos heredados y reglas de transferencia Android 12. | Ejecución pendiente. |
| 33 | Revisión de READ_MEDIA_AUDIO y acceso de sólo lectura. | Instalación en esta versión pendiente. |
| 34, 35 | Revisión de servicio de primer plano mediaPlayback e insets. | Ejecución en estas versiones pendiente. |
| 36 | SAF real con 500 audios en C y 6.2. | Actualización del candidato y evidencia de instalación en [API 36](build/stage6.3/api36/). |
| 37 | Pixel 7 emulado con corpus MP3, FLAC y M4A. | General, persistencia y casos condicionados según [QA](STAGE_6_3_QA_REPORT.md). |
| Samsung SM-S918B, API 37 | Inventario por ADB. El usuario indicó usar emuladores. | Aceptación física, Bluetooth, cable, cambio de ruta y consumo físico pendientes. |

Para almacenamiento externo se conservan permisos persistentes de SAF, comprobaciones de identidad por huella completa y el manejo de MediaStore según versión. El catálogo de pruebas usó extensiones MP3, FLAC y M4A, nombres Unicode y homónimos, metadatos incompletos y portadas. Los fixtures instrumentados verifican FLAC sin etiquetas, etiquetas corruptas, múltiples carátulas y recuperación. En API 37 se importaron mediante SAF dos WAV válidos de 68.190.252 bytes con nombres Unicode y una diferencia en la última muestra. Room conservó UUID y SHA-256 distintos. El catálogo aceptó un FLAC válido con extensión MP3, rechazó un archivo vacío y un MP3 corrupto y conservó sus 113 registros previos. La verificación independiente cotejó los archivos y las dos copias de Room. [Datos del ensayo](build/stage6.3/api37-medios-limite/resultado.json) · [Verificación independiente](build/stage6.3/api37-medios-limite/verificacion-independiente.log).

Quedan pendientes los ensayos de MP3 CBR/VBR por separado, contenedores truncados, MIME discordante en las demás APIs, tamaños reportados incorrectos, almacenamiento extraíble y proveedores alternativos. FullFingerprintTest verifica en JVM una longitud desconocida.

[Restricciones SAF de Android 11](https://developer.android.com/about/versions/11/privacy/storage) · [Documentos compartidos mediante SAF](https://developer.android.com/training/data-storage/shared/documents-files).
