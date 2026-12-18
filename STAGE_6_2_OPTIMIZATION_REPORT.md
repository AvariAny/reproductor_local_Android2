# Optimizaciones implementadas · 6.2

| Archivo | Cambio y justificación |
|---|---|
| LibraryModels.kt | Cada instantánea conserva sus claves de títulos y metadatos normalizadas. Las seis consultas de referencia reutilizan el índice de títulos. Agrupar evita una lista intermedia de parejas y las portadas por álbum se recuperan de la misma agrupación indexada. Se conservan búsqueda por título, orden, disponibilidad y alcance del catálogo. |
| LibraryView.kt y MiniPlayer.kt | El minirreproductor observa el reloj de reproducción. La biblioteca observa únicamente el UUID seleccionado y el estado de error que muestra. El flujo, la frecuencia de actualización, el jugador y la sesión permanecen compartidos. |
| CatalogBenchmarkTest.kt | Mediciones repetibles con base Room aislada, comprobación de recuentos y búsquedas, construcción y reordenación de cola, 100 cambios, 100 operaciones de Play/Pause y caché de portadas. |

La normalización amortiza la memoria de claves dentro de una instantánea y se reemplaza con el catálogo. LibraryViewModel prepara la proyección fuera del hilo principal. Las filas mantienen las mismas claves UUID, normalización con Locale.ROOT, acentos insensibles, orden estable y escala de portadas. El cambio de suscripción queda en los componentes espejo de LibraryView y MiniPlayer.
