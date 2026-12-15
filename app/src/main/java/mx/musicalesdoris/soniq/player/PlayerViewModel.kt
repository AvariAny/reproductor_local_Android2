package mx.musicalesdoris.soniq.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.platform.media.MediaSessionConnection

class PlayerViewModel(private val connection: MediaSessionConnection) : ViewModel() {
    val playback = connection.playback

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(500)
                if (playback.value.isPlaying) connection.updatePlayback()
            }
        }
    }

    fun select(song: Song) = connection.select(song.id)
    fun select(song: Song, contextTitle: String) = connection.select(song.id, false, contextTitle)
    fun playCollection(songs: List<Song>, startingWith: Song?, shuffled: Boolean, contextTitle: String) =
        connection.playCollection(songs.map(Song::id), startingWith?.id, shuffled, contextTitle)
    fun selectQueued(song: Song) = connection.select(song.id, true, null)
    fun togglePlayback() = connection.togglePlayback()
    fun nextSong() = connection.nextSong()
    fun previousSong() = connection.previousSong()
    fun seek(positionMs: Long) = connection.seek(positionMs)
    fun skip(deltaMs: Long) {
        val current = playback.value
        val duration = current.duration ?: return
        seek((current.currentTime + deltaMs).coerceIn(0L, duration))
    }
    fun toggleRepeat() = connection.toggleRepeat()
    fun toggleShuffle() = connection.toggleShuffle()
    fun moveUpcoming(songID: String, targetID: String, after: Boolean, onResult: (Boolean) -> Unit = {}) =
        connection.moveUpcoming(songID, targetID, after, onResult)
    fun clearUpcomingQueue() = connection.clearUpcomingQueue()

    override fun onCleared() {
        connection.close()
    }
}
