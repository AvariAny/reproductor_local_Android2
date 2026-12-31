# Reproducción y sesión

PLAY-01 · PlayerViewModel comunica intenciones a AudioPlaying. MediaSessionConnection enlaza MediaController y AudioPlayerService. El servicio mantiene el único ExoPlayer y PlaybackQueue, adapta comandos externos y publica carátula con NowPlayingController.

## Transporte

OFF termina sin avanzar al final. ALL reinicia la secuencia editada o genera una nueva permutación evitando la última pista al comienzo si hay otra opción. ONE repite al terminar de forma natural. Siguiente manual sigue la cola. Volver tras tres segundos reinicia. Limpiar siguientes cancela ALL. El control usa PlaybackLabels y anuncia la acción siguiente. Un error de pista solo permite avance con intención activa, sin supresión y con un destino disponible. Cada salto por fallo descarta un ID de esa sesión. Cuando no hay destino, queda el reintento.

## Sesión durable

PlaybackSessionCoordinator espera escrituras previas y DataStore ordena las ediciones. La cola guarda order, sequential, shuffle, repeatMode, repeat y previous. repeatMode prevalece. En datos anteriores false corresponde a off y true a one. Se mantiene repeat por compatibilidad. Sin acceso al UUID guardado no se sustituye la selección por la primera pista. La espera acaba al recuperar acceso, reconocer una eliminación tras observar la fila o seleccionar otra pista. Recientes detiene y libera, con restauración en pausa.

## Observación

Los ticks leen la posición del controlador. Las etiquetas temporales y letras consumen progreso. El transporte observa el estado sin reloj. La pérdida transitoria de foco pausa y la salida Bluetooth depende de Media3 y AudioOutputMonitor. Comprobar en dispositivo la pantalla bloqueada, interrupciones, mandos y posición real.
