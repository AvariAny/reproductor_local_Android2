package mx.musicalesdoris.soniq.player.lyrics

import android.net.Uri
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import mx.musicalesdoris.soniq.library.SongLibrary
import mx.musicalesdoris.soniq.library.models.LyricsImportResult
import mx.musicalesdoris.soniq.platform.media.AudioOutputMonitor
import mx.musicalesdoris.soniq.platform.storage.SongLyricsEntity
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences
import mx.musicalesdoris.soniq.player.audio.AudioPlaying

@OptIn(ExperimentalCoroutinesApi::class)
internal class LyricsModel(
    private val connection: AudioPlaying,
    private val library: SongLibrary,
    private val preferences: SoniqPreferences,
    private val audioOutput: AudioOutputMonitor,
    scope: kotlinx.coroutines.CoroutineScope
) {
    private val playback = connection.playback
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
        }.stateIn(scope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), LyricsSelection(null))

    internal val loadedLyrics = lyricSelection.map { selection ->
        val id = selection.songID
        val record = selection.record
        if (id != null && record?.digest != null) id to record.revision else null
    }.distinctUntilChanged().mapLatest { key ->
        key?.let { (songID, revision) -> LoadedLyrics(songID, revision, library.readLyrics(songID, revision)) }
    }.stateIn(scope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), null)

    internal val outputOffset = audioOutput.output.map { it.lyricsKey }.distinctUntilChanged()
        .flatMapLatest { key ->
            if (key == null) flowOf(LyricsOutputOffset())
            else preferences.lyricsOutputOffset(key).map { LyricsOutputOffset(key, it) }
                .onStart { emit(LyricsOutputOffset(key)) }
        }.stateIn(scope, SharingStarted.WhileSubscribed(replayExpirationMillis = 0), LyricsOutputOffset())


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
}
