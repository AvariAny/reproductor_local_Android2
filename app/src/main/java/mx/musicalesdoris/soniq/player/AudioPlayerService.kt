package mx.musicalesdoris.soniq.player

import android.util.Log
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.platform.AppContainer

@OptIn(UnstableApi::class)
class AudioPlayerService : MediaSessionService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val app by lazy { AppContainer.from(this) }
    private lateinit var player: ExoPlayer
    private lateinit var nowPlaying: NowPlayingController
    private lateinit var session: MediaSession
    private var selectionRevision = 0L

    override fun onCreate() {
        super.onCreate()
        val attributes = AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build()
        player = ExoPlayer.Builder(this).setAudioAttributes(attributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .setMaxSeekToPreviousPositionMs(3000)
            .build()
        nowPlaying = NowPlayingController(this, ::select)
        session = nowPlaying.createSession(object : ForwardingPlayer(player) {
            override fun play() {
                if (playbackState == Player.STATE_ENDED) seekToDefaultPosition()
                if (playbackState == Player.STATE_IDLE && currentMediaItem != null) prepare()
                super.play()
            }
        })
        player.addListener(object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val id = mediaItem?.mediaId ?: return
                scope.launch {
                    try {
                        app.preferences.saveSelectedSong(id)
                    } catch (error: IOException) {
                        Log.w(TAG, "No se pudo guardar la canción seleccionada", error)
                    }
                }
            }
        })
        scope.launch {
            val selectedSongID = app.preferences.selectedSongID.first()
            val songs = app.library.snapshot()
            if (selectionRevision != 0L || songs.isEmpty()) return@launch
            val selection = songs.firstOrNull { it.id == selectedSongID } ?: songs.first()
            load(songs, selection.id, autoplay = false)
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession = session

    private fun select(id: String): ListenableFuture<SessionResult> {
        val future = SettableFuture.create<SessionResult>()
        val revision = ++selectionRevision
        scope.launch {
            val songs = app.library.snapshot()
            val status = when {
                revision != selectionRevision -> SessionError.INFO_CANCELLED
                songs.none { it.id == id } -> SessionError.ERROR_BAD_VALUE
                else -> {
                    load(songs, id, autoplay = true)
                    SessionResult.RESULT_SUCCESS
                }
            }
            future.set(SessionResult(status))
        }.invokeOnCompletion { error ->
            if (error != null) future.set(SessionResult(SessionError.ERROR_UNKNOWN))
        }
        return future
    }

    private fun load(songs: List<Song>, id: String, autoplay: Boolean) {
        val position = songs.indexOfFirst { it.id == id }
        if (position < 0) return
        player.playWhenReady = autoplay
        player.setMediaItems(songs.map(nowPlaying::mediaItem), position, 0)
        player.prepare()
    }

    override fun onDestroy() {
        scope.cancel()
        session.release()
        player.release()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "AudioPlayerService"
    }
}
