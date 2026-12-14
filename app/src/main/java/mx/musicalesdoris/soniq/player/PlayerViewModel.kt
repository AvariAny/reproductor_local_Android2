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
    fun togglePlayback() = connection.togglePlayback()
    fun nextSong() = connection.nextSong()

    override fun onCleared() {
        connection.close()
    }
}
