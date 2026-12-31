package mx.musicalesdoris.soniq.player

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.library.SongLibrary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.platform.media.AudioOutputMonitor
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences
import mx.musicalesdoris.soniq.player.audio.AudioPlaying
import mx.musicalesdoris.soniq.player.audio.PlaybackProgress
import mx.musicalesdoris.soniq.player.audio.PlaybackState
import mx.musicalesdoris.soniq.player.lyrics.LyricsModel

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModel internal constructor(
    private val connection: AudioPlaying,
    private val library: SongLibrary,
    private val preferences: SoniqPreferences,
    private val audioOutput: AudioOutputMonitor
) : ViewModel() {
    val playback = connection.playback

    internal val lyrics = LyricsModel(connection, library, preferences, audioOutput, viewModelScope)
    internal val libraryState = playback.map { it.copy(clock = PlaybackProgress()) }
        .distinctUntilChanged().stateIn(viewModelScope, SharingStarted.WhileSubscribed(), PlaybackState())

    init {
        viewModelScope.launch {
            while (isActive) {
                delay(500)
                if (playback.value.isPlaying) connection.updateClock()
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
