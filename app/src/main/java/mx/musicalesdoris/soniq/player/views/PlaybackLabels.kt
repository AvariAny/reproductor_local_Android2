package mx.musicalesdoris.soniq.player.views

import mx.musicalesdoris.soniq.player.audio.PlaybackPhase
import mx.musicalesdoris.soniq.player.audio.PlaybackState
import mx.musicalesdoris.soniq.player.queue.RepeatMode
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol

internal val PlaybackState.controlSymbol get() = when {
    failed -> SoniqSymbol.Retry
    canPause && loading -> SoniqSymbol.Hourglass
    canPause -> SoniqSymbol.Pause
    else -> SoniqSymbol.Play
}

internal val PlaybackState.controlLabel get() = when {
    failed -> "Reintentar reproducción"
    canPause && phase == PlaybackPhase.INTERRUPTED -> "Pausar reproducción interrumpida"
    canPause && loading -> "Pausar carga"
    canPause -> "Pausar"
    else -> "Reproducir"
}

internal fun remainingLabel(elapsed: Long, duration: Long?): String =
    duration?.let { "Restante " + playbackTimeString((it - elapsed).coerceAtLeast(0)) } ?: "—"

internal val RepeatMode.symbol get() = if (this == RepeatMode.ONE) SoniqSymbol.RepeatOne else SoniqSymbol.Repeat
internal val RepeatMode.nextAction get() = when (this) {
    RepeatMode.OFF -> "Repetir toda la cola"
    RepeatMode.ALL -> "Repetir canción"
    RepeatMode.ONE -> "Desactivar repetición"
}
