# Mantenimiento de la arquitectura espejo

El único sentido de sincronización es iOS → Android. Leer [Arquitectura](ARCHITECTURE.md). Antes de editar, registrar rama, HEAD, estado sin bloqueos opcionales y SHA-256 de archivos, índice y referencias. Repetir al cerrar cada etapa. Detener el trabajo ante cualquier cambio en iOS, sin restaurarlo.

## Comparación reproducible

Desde Android ejecutar `node tools/check-parity.mjs`. Opcionalmente indicar las raíces iOS y Android, en ese orden. Solo lee y escribe en consola. Compara rutas de producción y documentación, empareja movimientos por nombre o contenido, valida paquetes, huellas normalizadas LF y encabezados. Una salida distinta de cero exige revisar el delta. La herramienta puede detectar desfase, pero la responsabilidad y la fidelidad visual requieren lectura del código y validación humana.

Revisar en cada delta los consumidores, los contratos, el árbol canónico y las excepciones una por una. Tras adaptar Android y documentar cada diferencia, usar `node tools/check-parity.mjs --snapshot` para consultar la propuesta de referencia en consola. Revisarla antes de sustituir manualmente la constante baseline del comprobador en Android. Actualizar también la huella del documento Swift de referencia en la guía y las excepciones si cambiaron. Nunca regenerar la referencia para ocultar una diferencia.

Los informes de etapas anteriores y documentos de planificación en la raíz son históricos. Las guías de docs/ son vigentes, con una única fuente arquitectónica. No se exige duplicar documentos en iOS.
