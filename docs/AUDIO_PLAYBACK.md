# Reproducción y sesión

PLAY-01 · PlayerViewModel comunica intenciones a AudioPlaying. MediaSessionConnection enlaza MediaController y AudioPlayerService. El servicio mantiene el único ExoPlayer y PlaybackQueue, adapta comandos externos y publica carátula con NowPlayingController.

## Transporte

OFF termina sin avanzar al final. ALL reinicia la secuencia editada o genera una nueva permutación evitando la última pista al comienzo si hay otra opción. ONE repite al terminar de forma natural. Siguiente manual sigue la cola. Volver tras tres segundos reinicia. Limpiar siguientes cancela ALL. El control usa PlaybackLabels y anuncia la acción siguiente. Un error de pista solo permite avance con intención activa, sin supresión y con un destino disponible. Cada salto por fallo descarta un ID de esa sesión. Cuando no hay destino, queda el reintento.

## Intención y fase de transporte

PlaybackState.kt corresponde a ReproductorLocal/Player/Audio/PlaybackState.swift. MediaSessionConnection proyecta la fase de Media3 y mantiene playWhenReady como intención independiente. STATE_BUFFERING representa preparación o espera de datos. STATE_READY sin reproducción efectiva se presenta en pausa. La supresión temporal se muestra como interrupción mientras siga vigente la intención de reproducir. Media3 permite continuar al recuperar el foco si se conserva la intención y lo permiten las condiciones del sistema. La pausa explícita, la salida de Recientes y la pérdida definitiva de foco cancelan esa continuidad. AudioOutputMonitor conserva la detección Bluetooth y Media3 gestiona el aviso de salida desconectada.

El servicio controla el reintento, comprueba la intención y la supresión antes de avanzar por fin o fallo, y comprueba de nuevo la selección al ejecutar la transición. Una pausa por interrupción activa un guardado de posición. La sesión durable no incluye permiso de reanudación. Un nuevo arranque siempre restaura en pausa.

## Sesión durable

PlaybackSessionCoordinator espera escrituras previas y DataStore ordena las ediciones. La cola guarda order, sequential, shuffle, repeatMode, repeat y previous. repeatMode prevalece. En datos anteriores false corresponde a off y true a one. Se mantiene repeat por compatibilidad. Sin acceso al UUID guardado no se sustituye la selección por la primera pista. La espera acaba al recuperar acceso, reconocer una eliminación tras observar la fila o seleccionar otra pista. Recientes detiene y libera, con restauración en pausa.

## Observación

Los ticks leen la posición del controlador. Las etiquetas temporales y letras consumen progreso. El transporte observa el estado sin reloj. Las actualizaciones del foco y de la salida llegan por eventos del motor. Comprobar en dispositivo la pantalla bloqueada, interrupciones, mandos y posición real.
