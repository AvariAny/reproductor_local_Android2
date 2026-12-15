# SONIQ Android2 — Etapa 3.2 · Persistencia de posición

Repositorio `C:\Users\PC\Documents\GitHub\reproductor_local_Android2`, rama `develop`, base `6a50de1`. La persona usuaria confirmó la validación física de las cinco correcciones de la etapa 3.1. La etapa 3.2 requiere su propia validación manual.

## Causa raíz y diferencia con Swift

DataStore guardaba `selectedSongID` y `playbackContextTitle`. Al volver a abrir SONIQ, `AudioPlayerService` recuperaba esos valores, pero daba a `ExoPlayer.setMediaItem` una posición inicial fija de 0 ms. El cierre de la tarea limpiaba el medio sin guardar el tiempo en curso. Se reprodujo el fallo con el APK de etapa 3.1: la misma pista y contexto reaparecieron en pausa con **0 ms**, después de retirar la tarea a **12 347 ms**. [Prueba contra el APK base](build/stage3.2/baseline-regression.log).

Se consultaron `Player/AudioPlayerService.swift`, `Player/PlayerViewModel.swift` y `Player/NowPlayingController.swift` en la referencia de iOS `35552f7`. Swift conserva UUID y contexto en `UserDefaults`. La posición de `AVPlayer` alimenta la interfaz y `MPNowPlayingInfoCenter` durante la sesión, y al cargar de nuevo parte de cero. Restaurar el tiempo guardado en pausa es un requisito explícito y permanente de Android2. [Arquitectura](ARCHITECTURE.md) · [Matriz Swift–Kotlin](IOS_ANDROID_PARITY.md).

## Implementación

- `AudioPlayerService.kt` toma la posición del ExoPlayer cuya pista coincide con el UUID activo. Guarda al seleccionar, pausar, hacer un salto y terminar la pista, y cada cinco segundos durante la reproducción. Antes de quitar la tarea captura una última posición y desactiva los guardados de esa sesión. Pausa, retira la notificación y la sesión, limpia el medio y espera la escritura antes de pedir el cierre del servicio. [Eventos de ExoPlayer](https://developer.android.com/media/media3/exoplayer/listening-to-player-events).
- `SoniqPreferences.kt` guarda el UUID, el contexto y `playbackPositionMs` (`Long`) en la misma transacción de DataStore. El trabajo pertenece al proceso de la app y sobrevive a la destrucción del servicio. Las preferencias de versiones anteriores se leen con posición de 0 ms. [Transacciones de DataStore](https://developer.android.com/reference/kotlin/androidx/datastore/core/DataStore).
- Al volver a abrir la app, el servicio aplica el tiempo al MediaItem del mismo UUID y prepara en pausa. Una posición dentro de la duración se conserva, incluso cerca del final. Una pista terminada o una posición igual o superior a la duración conocida vuelve al inicio. Si la pista guardada falta del catálogo disponible, el reemplazo se prepara desde cero y se conserva el recorrido de recuperación SAF.
- Se auditaron `PlayerViewModel.kt`, `MediaSessionConnection.kt` y `NowPlayingController.kt`. Ambas vistas y los controles externos siguen recibiendo el tiempo de la misma sesión. El servicio conserva un ExoPlayer y una MediaSession y mantiene las reglas de cola, aleatorio y repetición.

## Validación

Se usó el emulador aislado API 36 con tonos sintéticos MP3, FLAC y M4A. El Samsung conectado quedó reservado para la validación manual del usuario.

- La misma prueba que falló con el APK anterior recuperó **12 347 ms** con la corrección. Verificó `0:12` en las dos vistas, el mismo contexto, la pausa y la continuación al pulsar Play. [Regresión corregida](build/stage3.2/position-regression.log).
- Con el slider se dejó un M4A a **55 700 ms**. El gesto en Recientes retiró el servicio, la sesión y la notificación. El minirreproductor y el reproductor completo mostraron `0:55` en pausa al reabrir, con la posición exacta de **55 700 ms**, y Play retomó la reproducción. [Registro de Recientes](build/stage3.2/recientes.log) · [Antes del cierre](build/stage3.2/01-antes-de-recientes.png) · [Minirreproductor](build/stage3.2/02-minirreproductor-restaurado.png) · [Reproductor completo](build/stage3.2/03-reproductor-restaurado.png).
- Se escribió `21 543 ms` para el M4A, se reinició Android y cambió el identificador de arranque del kernel. Después del reinicio, la sesión recuperó esa misma pista en pausa a `21 543 ms`. [Prueba antes y después de reiniciar](build/stage3.2/reinicio.log).
- `assembleDebug`, `testDebugUnitTest`, `lintDebug` y `assembleDebugAndroidTest` pasaron con JDK 21. Se ejecutaron 7 pruebas unitarias. Lint informó 0 errores y 7 avisos en esta ejecución sin conexión. [Registro de Gradle](build/stage3.2/gradle.log) · [Informe de lint](app/build/reports/lint-results-debug.html).
- La suite instrumentada ejecutó 15 casos generales sin fallos. Incluyó MP3 activo al cerrar, FLAC en pausa, M4A cerca del final, cierre inmediatamente después del seek y de la selección, reaperturas sin Play, fin natural y guardado periódico. También pasaron las pruebas de cola, catálogo y foco de audio. Los recorridos de reinicio y revocación se ejecutaron por separado. [Suite instrumentada](build/stage3.2/instrumentation.log).
- Al revocar el permiso de un FLAC sintético con una posición guardada de `18 321 ms`, el catálogo conservó su fila y el reemplazo disponible se preparó a 0 ms. El selector SAF recuperó el acceso desde la misma fila del catálogo. [Prueba de posición y permisos](build/stage3.2/saf-position.log) · [Recuperación por SAF](build/stage3.2/saf-recovery.log).
- Tras una terminación abrupta se recupera el último guardado que llegó a completarse. La aplicación registra los errores de almacenamiento que impidan guardar.

- `git diff --check` pasó. [Registro](build/stage3.2/diff-check.log).

## Entrega

[APK de depuración](app/build/outputs/apk/debug/app-debug.apk). SHA-256 `530D39FA52BC42B63468D18FB7658C01A535CB1EB68EFE26077B1D68E23D2E01`. La etapa 4 queda pendiente de la validación manual de 3.2 y de la autorización explícita. Los cambios permanecen sin commit.
