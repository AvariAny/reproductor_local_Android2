package mx.musicalesdoris.soniq.player.audio

import androidx.media3.common.Player
import kotlinx.coroutines.flow.StateFlow
import mx.musicalesdoris.soniq.player.queue.RepeatMode

interface AudioPlaying : AutoCloseable {
    /** Session transport and intent. The clock can tick independently of transport changes. */
    val playback: StateFlow<PlaybackState>
    fun select(songID: String, preservingQueue: Boolean = false, contextTitle: String? = null)
    fun playCollection(ids: List<String>, startingID: String?, shuffled: Boolean, contextTitle: String)
    fun togglePlayback()
    fun seek(positionMs: Long)
    fun precisePosition(songID: String): Long?
    fun seekLyrics(songID: String, targetMs: Long)
    fun nextSong()
    fun previousSong()
    fun toggleShuffle()
    fun toggleRepeat()
    fun moveUpcoming(songID: String, targetID: String, after: Boolean, onResult: (Boolean) -> Unit)
    fun clearUpcomingQueue()
    fun updatePlayback()
    fun updateClock() = updatePlayback()
}

internal val RepeatMode.mediaMode: Int get() = when (this) {
    RepeatMode.OFF -> Player.REPEAT_MODE_OFF
    RepeatMode.ALL -> Player.REPEAT_MODE_ALL
    RepeatMode.ONE -> Player.REPEAT_MODE_ONE
}

internal fun repeatFromMedia(mode: Int): RepeatMode = when (mode) {
    Player.REPEAT_MODE_ALL -> RepeatMode.ALL
    Player.REPEAT_MODE_ONE -> RepeatMode.ONE
    else -> RepeatMode.OFF
}
