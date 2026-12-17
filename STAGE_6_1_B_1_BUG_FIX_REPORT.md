# SONIQ Android2 · Correcciones BUG-01 y UI-01

## BUG-01 · Parpadeo inicial del avatar

Configurar una foto de perfil, volver a la biblioteca y abrir Configuración → Perfil. En 6.1 B la composición del perfil se creaba después de abrirlo e iniciaba una recolección fría de preferencias y decodificación. Mientras la primera emisión estaba pendiente, `LocalProfileView` construía un perfil de reserva. `ProfileAvatar` dibujaba el icono predeterminado durante ese intervalo. La ruta se repetía al desmontar y volver a montar la pantalla. El tiempo exacto depende de la lectura y del dispositivo.

`LibraryView` observa el estado del mismo `LocalProfileStore` desde su raíz. La pantalla distingue una hidratación pendiente del perfil, la decodificación de una referencia, una foto válida, la ausencia de foto y una referencia inválida. Los dos estados iniciales usan una superficie neutra en el círculo de 112 dp. El indicador predeterminado se reserva para estados finales. La referencia de DataStore sigue siendo la fuente persistente. El store conserva un bitmap resuelto por nombre de archivo bajo su mutex. La sustitución o eliminación invalida esa entrada después de publicar la nueva referencia. El editor conserva la preparación privada del JPEG. La caché vive en el contenedor de la aplicación y se reconstruye tras el reinicio del proceso.

Swift usa su propia persistencia local y representación de imagen. La separación de estados de DataStore y de decodificación privada es una adaptación de Android. El árbol de referencias visuales de SONIQ iOS disponible no incluía una captura de perfil. Se consultaron el Swift del perfil, su avatar y el editor.

[Captura anterior del estado resuelto](build/stage6.1B.1/baseline/avatar-resuelto.png) · [Grabación de línea base](build/stage6.1B.1/baseline/antes.mp4). La captura fija muestra la foto ya resuelta. La duración observada por el usuario en su teléfono queda pendiente de comparación física.

## UI-01 · Pulgar y pista del slider

Abrir el reproductor completo y buscar el eje de la pista en una densidad que produzca un número impar de píxeles para su grosor. Material3 1.3.2 medía las ranuras de pista y pulgar por separado. La ranura del pulgar podía tener una altura medida distinta de la del círculo visible. La pista se centraba con la altura de las ranuras, mientras el círculo se dibujaba dentro de su propia caja. La medición en la captura anterior situó el centro del pulgar 4,5 píxeles por encima del centro de la pista. Swift usa un `UISlider` con un pulgar de 12 × 12.

`PlaybackProgressSlider` conserva Material3 para accesibilidad, rangos, desplazamiento temporal, entradas de toque y distribución de anchuras. La ranura del pulgar conserva 12 dp y la pista 5 dp. Las porciones reproducida y restante y el círculo se dibujan en la misma ranura de pista. La coordenada vertical común es la mitad de su altura real. El rango visual avanza o invierte su dirección según LTR o RTL. Posición, duración y acciones siguen llegando desde el mismo `PlayerViewModel`.

La prueba JVM cubre 0, 25, 50, 75 y 100 % en cuatro tamaños de píxel, con grosores pares e impares y ambas direcciones. La instrumentación y sus capturas se desglosan en [QA](STAGE_6_1_B_1_QA_REPORT.md). [Captura de línea base](build/stage6.1B.1/baseline/reproductor-slider.png) · [Ampliación](build/stage6.1B.1/capturas/reproductor-slider-detalle.png) · [Medición anterior](build/stage6.1B.1/baseline/medicion-slider.txt).

La primera captura en pausa del APK B.1 registró ambos centros en 1697,5 px, con diferencia de 0 px. La medición usa el contorno rasterizado en el mismo emulador y conserva las capturas completas junto con las ampliaciones. [Comparación en píxeles](build/stage6.1B.1/medicion-inicial.txt) · [Ampliación posterior](build/stage6.1B.1/capturas/stage61b1-player-expandido-detalle.png).

En el APK del respaldo, la diferencia medida fue de **0 px** en las cinco posiciones de la vista normal, en la pantalla compacta, durante arrastre y en las capturas de una pista corta y reproducción activa. Los extremos mostraron 0:00 y 2:00 en ambas densidades. La tabla conserva también los 4,5 px de la revisión anterior. [Mediciones por captura](build/stage6.1B.1/medicion-slider.csv) · [Verificación de extremos](build/stage6.1B.1/slider-extremos.log) · [Vista normal al 50 %](build/stage6.1B.1/capturas/slider-nativo-050-detalle.png) · [Pantalla compacta al 50 %](build/stage6.1B.1/capturas/slider-compacto-050-detalle.png).

La grabación posterior abrió el perfil después de reiniciar el proceso de la aplicación. Se conserva la foto resuelta junto a los estados verificados por instrumentación. [Perfil en el APK del respaldo](build/stage6.1B.1/capturas/perfil.png) · [Grabación](build/stage6.1B.1/capturas/despues.mp4).

La continuación desde e732814 conserva el código del slider y del perfil. La compilación vigente repite la prueba geométrica y la instrumentación de apertura del perfil. [Validación](STAGE_6_1_B_1_QA_REPORT.md).
