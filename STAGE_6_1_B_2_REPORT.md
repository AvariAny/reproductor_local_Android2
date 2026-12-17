# SONIQ Android2 — Corrección 6.1 B.2

La cabecera y la pestaña activa acompañan la sección que domina el desplazamiento. El minirreproductor permanece en su sitio y el gesto ascendente revela el reproductor completo desde el borde inferior. La aceptación física queda pendiente.

## Punto de partida

- Repositorio `C:/Users/PC/Documents/GitHub/reproductor_local_Android2`, rama `develop`, HEAD `33b1efb199dfce2313bd4600a7342509bc5402f2` (`6.1 B.1`). La rama coincidía con `origin/develop` y el árbol de trabajo estaba limpio al inicio.
- Se consultaron las filas del inventario iOS–Android y los Swift equivalentes de la cabecera, navegación, minirreproductor y reproductor. Se usó el commit de referencia `35552f75e306ffefc939609d7c697998f6716a61` y las capturas `01-player.webp`, `02-mini-player.webp` y `04-songs.webp`. [Inventario](IOS_ANDROID_PARITY.md) · [Referencias visuales](design-reference/ios/soniq/).
- Los cuatro archivos Kotlin de producción modificados mantienen sus rutas y responsabilidades espejo. El inventario continúa en 92/92 equivalencias del alcance reducido y 96/127 del original. [Matriz](FINAL_ARCHITECTURE_MATRIX.md).

## BUG-01 · Cabecera durante el desplazamiento

En B.1, `LibraryView` enviaba `PagerState.settledPage` al título y a la navegación. Esa propiedad mantiene la página anterior mientras el usuario arrastra, incluso cuando la siguiente ya ocupa la mayor parte de la pantalla. La grabación anterior y la regresión de gesto sostenido reproducen esa demora. [Vídeo anterior](build/stage6.1B.2/antes/cabecera.mp4) · [Contrato de PagerState](https://developer.android.com/develop/ui/compose/layouts/pager).

El título principal y la pestaña activa ahora comparten una proyección de `currentPage` y `currentPageOffsetFraction`. Al avanzar, la selección cambia al 55 % del recorrido. Si se invierte ese mismo gesto, la selección original reaparece al regresar al 45 %. Esa banda evita cambios repetidos cerca del punto medio. Al asentarse el pager, la presentación adopta la página resultante. El estado transitorio sólo se usa para dibujar y todas las selecciones siguen actuando sobre el mismo `PagerState`. El título de detalle y la acción de aleatorio de Canciones respetan la página confirmada. `targetPage` anticipa el destino y queda fuera del cálculo de la sección visible. La cabecera conserva sus 80 dp y sus componentes originales. [Vídeo posterior](build/stage6.1B.2/despues/cabecera.mp4).

## BUG-02 · Expansión interactiva del reproductor

En B.1, el arrastre aplicaba una traslación a la tarjeta del minirreproductor. El reproductor completo se creaba en un diálogo tras soltar el dedo. Durante la regresión inicial, la tarjeta subió 164 px con el dedo todavía en pantalla. [Vídeo anterior](build/stage6.1B.2/antes/expansion.mp4) · [Captura durante el gesto](build/stage6.1B.2/antes/expansion-en-arrastre.png).

`LibraryView` coordina el desplazamiento del reproductor completo. La superficie real de `SoniqPlayerView` aparece en la ventana de la biblioteca y sigue el dedo. Al cancelar regresa al borde inferior y al completar el gesto se asienta arriba. La tarjeta del minirreproductor permanece anclada en su layout y la superficie la cubre conforme asciende. El reproductor conserva la apertura por toque, el botón de minimizar, Atrás y el gesto descendente limitado a la portada. Conserva el mismo `PlayerViewModel` y la sesión del servicio. La cola sigue presentándose en su diálogo. [Vídeo posterior](build/stage6.1B.2/despues/expansion.mp4) · [Captura durante el gesto](build/stage6.1B.2/despues/expansion-en-arrastre.png).

SwiftUI presenta el reproductor mediante una hoja en `LibraryView.swift` que recibe el modelo compartido. En Android, la superficie de SONIQ vive en la ventana de la biblioteca para preservar el flujo táctil que empezó en el minirreproductor. Se conservan la composición de la hoja, sus márgenes y los colores de las barras del sistema en reposo. [Arquitectura](ARCHITECTURE.md).

## Archivos modificados

| Archivo | Cambio |
|---|---|
| `library/LibraryView.kt` | Vincula la cabecera y pestaña al desplazamiento. Coordina la expansión y cancelación. |
| `library/components/miniplayer/MiniPlayer.kt` | Transmite el gesto a la variante SONIQ. |
| `library/components/miniplayer/SoniqMiniPlayer.kt` | Mantiene las coordenadas de la tarjeta durante el gesto. |
| `player/ThemedPlayerView.kt` | Presenta la superficie interactiva y comparte la composición de la hoja con el diálogo de la cola. |
| `LibraryHeaderPageTest.kt` y `SoniqNavigationTest.kt` | Cubren la histéresis, la reversión y el seguimiento de la superficie antes de soltar el dedo. |
| `ARCHITECTURE.md` | Registra la relación del pager con la cabecera y la presentación del reproductor. |

Los resultados, el alcance de las pruebas y las limitaciones se detallan en el [informe de QA](STAGE_6_1_B_2_QA_REPORT.md). [APK de Android2](build/stage6.1B.2/SONIQ-6.1B.2-debug.apk) · [Hashes SHA-256](build/stage6.1B.2/SHA256SUMS.txt).
