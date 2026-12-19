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
import mx.musicalesdoris.soniq.library.LyricsImportResult
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.library.SongLibrary
import mx.musicalesdoris.soniq.platform.media.AudioOutputMonitor
import mx.musicalesdoris.soniq.platform.media.MediaSessionConnection
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences
import mx.musicalesdoris.soniq.platform.storage.SongLyricsEntity

@OptIn(ExperimentalCoroutinesApi::class)
class PlayerViewModel internal constructor(
    private val connection: MediaSessionConnection,
    private val library: SongLibrary,
    private val preferences: SoniqPreferences,
    private val audioOutput: AudioOutputMonitor
) : ViewModel() {
    val playback = connection.playback

    internal data class LyricsSelection(val songID: String?, val record: SongLyricsEntity? = null)
    internal data class LoadedLyrics(val songID: String, val revision: Long, val lyrics: LRCLyrics?) {
        fun matches(selectedID: String?, selectedRevision: Long?): Boolean =
            songID == selectedID && revision == selectedRevision
    }
    internal data class LyricsOutputOffset(val key: String? = null, val milliseconds: Int = 0)

    internal val lyricSelection = playback.map { it.selectedSongID }.distinctUntilChanged()
        .flatMapLatest { songID ->
            if (songID == null) flowOf(LyricsSelection(null))
            else library.observeLyrics(songID).map { LyricsSelection(songID, it) }
                .onStart { emit(LyricsSelection(songID)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), LyricsSelection(null))

    internal val loadedLyrics = lyricSelection.map { selection ->
        val id = selection.songID
        val record = selection.record
        if (id != null && record?.digest != null) id to record.revision else null
    }.distinctUntilChanged().mapLatest { key ->
        key?.let { (songID, revision) -> LoadedLyrics(songID, revision, library.readLyrics(songID, revision)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), null)

    internal val outputOffset = audioOutput.output.map { it.lyricsKey }.distinctUntilChanged()
        .flatMapLatest { key ->
            if (key == null) flowOf(LyricsOutputOffset())
            else preferences.lyricsOutputOffset(key).map { LyricsOutputOffset(key, it) }
                .onStart { emit(LyricsOutputOffset(key)) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), LyricsOutputOffset())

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

    internal fun lyricsPosition(songID: String) = connection.precisePosition(songID)

    internal fun seekToLyric(songID: String, timeMs: Long) {
        val selection = lyricSelection.value
        if (selection.songID != songID) return
        val output = outputOffset.value
        val routeMs = output.milliseconds.takeIf { output.key == audioOutput.output.value.lyricsKey } ?: 0
        val timing = LyricsTiming(selection.record?.offsetMs ?: 0, routeMs)
        connection.seekLyrics(songID, timing.seekTarget(timeMs, playback.value.duration))
    }

    internal suspend fun importLyrics(songID: String, uri: Uri) = library.importLyrics(songID, uri)
    internal suspend fun removeLyrics(songID: String) = library.removeLyrics(songID)
    internal suspend fun changeSongLyricsOffset(songID: String, deltaMs: Int?) =
        library.adjustLyricsOffset(songID, deltaMs)

    internal suspend fun changeOutputLyricsOffset(key: String, deltaMs: Int?): LyricsImportResult {
        if (key != audioOutput.output.value.lyricsKey) return LyricsImportResult.UNAVAILABLE
        return try {
            preferences.adjustLyricsOutputOffset(key, deltaMs)
            LyricsImportResult.SAVED
        } catch (_: IOException) {
            LyricsImportResult.UNAVAILABLE
        }
    }

    override fun onCleared() {
        connection.close()
    }
}
