package mx.musicalesdoris.soniq.player.audio

import android.content.Intent
import android.os.Bundle
import android.os.Process
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingSimpleBasePlayer
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.player.audio.NowPlayingController.Companion.AFTER
import mx.musicalesdoris.soniq.player.audio.NowPlayingController.Companion.COLLECTION_IDS
import mx.musicalesdoris.soniq.player.audio.NowPlayingController.Companion.COLLECTION_SHUFFLE
import mx.musicalesdoris.soniq.player.audio.NowPlayingController.Companion.CONTEXT
import mx.musicalesdoris.soniq.player.audio.NowPlayingController.Companion.KEEP_QUEUE
import mx.musicalesdoris.soniq.player.audio.NowPlayingController.Companion.SONG_ID
import mx.musicalesdoris.soniq.player.audio.NowPlayingController.Companion.TARGET_ID
import mx.musicalesdoris.soniq.player.queue.PlaybackQueue
import mx.musicalesdoris.soniq.player.session.PendingRestore

@OptIn(UnstableApi::class)
class AudioPlayerService : MediaSessionService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val app by lazy { AppContainer.from(this) }
    private val queue = PlaybackQueue()
    private var catalog = emptyMap<String, Song>()
    private var catalogSongs = emptyList<Song>()
    private var artworkCatalog = lazy { LibraryQueries(emptyList()) }
    private lateinit var player: ExoPlayer
    private lateinit var sessionPlayer: SessionPlayer
    private lateinit var nowPlaying: NowPlayingController
    private var session: MediaSession? = null
    private lateinit var playbackContextTitle: String
    private var pendingRestore: PendingRestore? = null
    private var roomRows: List<Song>? = null
    private var selectionRevision = 0L
    private var metadataJob: Job? = null
    private var metadataRequest: Pair<Lazy<LibraryQueries>, Song>? = null
    private var externalMetadata: ExternalMetadata? = null
    private var lastPublishedQueue: Pair<List<String>, String>? = null
    private var checkpointJob: Job? = null
    private var checkpointsEnabled = false
    private var unvalidatedStartMs: Long? = null

    override fun onCreate() {
        super.onCreate()
        playbackContextTitle = getString(R.string.songs)
        val attributes = AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build()
        player = ExoPlayer.Builder(this, app.audioOutput.renderersFactory(this)).setAudioAttributes(attributes, true)
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_LOCAL).build()
        app.audioOutput.attach(player)
        nowPlaying = NowPlayingController(this, app.artworkFiles, ::select, ::moveUpcoming, ::clearUpcomingQueue)
        sessionPlayer = SessionPlayer()

        player.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                val id = queue.selectedSongID ?: return
                val revision = selectionRevision
                val intended = canContinueAutomatically()
                // Run outside the listener callback, after Media3 finishes entering IDLE.
                scope.launch(Dispatchers.Main) {
                    if (session == null || selectionRevision != revision || id != queue.selectedSongID ||
                        player.playerError !== error) return@launch
                    val advance = intended && canContinueAutomatically() &&
                        error.errorCode != PlaybackException.ERROR_CODE_AUDIO_TRACK_INIT_FAILED &&
                        error.errorCode != PlaybackException.ERROR_CODE_AUDIO_TRACK_WRITE_FAILED
                    val target = if (advance) queue.skipFailedItem() else null
                    val skipped = target != null && selectFromCatalog(target, preservingQueue = true, autoplay = true)
                    if (!skipped) player.pause()
                    app.library.reportPlaybackFailure(if (skipped)
                        "Se omitieron pistas que no se pudieron reproducir."
                    else "No se pudo reproducir la pista. Comprueba el acceso y pulsa Reintentar.")
                }
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (!playWhenReady) checkpointPlayback()
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int
            ) {
                if (unvalidatedStartMs == null &&
                    (reason == Player.DISCONTINUITY_REASON_SEEK || reason == Player.DISCONTINUITY_REASON_SEEK_ADJUSTMENT)
                ) checkpointPlayback()
            }

            override fun onEvents(player: Player, events: Player.Events) {
                if (events.containsAny(Player.EVENT_TIMELINE_CHANGED, Player.EVENT_PLAYBACK_STATE_CHANGED)) {
                    validateRestoredPosition()
                }
                if (events.contains(Player.EVENT_PLAYBACK_STATE_CHANGED) && player.playbackState == Player.STATE_ENDED) {
                    checkpointPlayback()
                }
                if (events.containsAny(Player.EVENT_PLAYBACK_STATE_CHANGED, Player.EVENT_PLAYBACK_SUPPRESSION_REASON_CHANGED) &&
                    player.playbackState == Player.STATE_ENDED && canContinueAutomatically()
                ) {
                    val revision = selectionRevision
                    val id = queue.selectedSongID
                    scope.launch(Dispatchers.Main) {
                        if (session != null && selectionRevision == revision && queue.selectedSongID == id &&
                            player.playbackState == Player.STATE_ENDED && canContinueAutomatically()
                        ) handleSongEnd()
                    }
                }
                if (events.contains(Player.EVENT_IS_PLAYING_CHANGED)) {
                    checkpointJob?.cancel()
                    checkpointJob = if (player.isPlaying) scope.launch {
                        while (isActive) {
                            delay(PLAYBACK_CHECKPOINT_INTERVAL_MS)
                            if (player.isPlaying) checkpointPlayback()
                        }
                    } else null
                }
            }

            override fun onPlaybackSuppressionReasonChanged(playbackSuppressionReason: Int) {
                // Media3 owns focus and may resume only while playWhenReady remains true.
                // Save the interrupted position without converting the event to a user pause.
                if (playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_TRANSIENT_AUDIO_FOCUS_LOSS) {
                    checkpointPlayback()
                }
            }
        })
        openSession()
        scope.launch {
            app.library.songs.flowOn(Dispatchers.Default).collect { songs ->
                val previous = catalog[queue.selectedSongID]
                roomRows = songs
                updateCatalog(songs.filter(Song::isAvailable))
                if (pendingRestore != null) resumePendingSelection(songs)
                val selectedID = queue.selectedSongID
                if (selectedID != null && songs.none { it.id == selectedID }) replaceDeletedSelection()
                publishQueue()
                val selected = catalog[queue.selectedSongID]
                if (selected != null && player.playerError != null && previous?.uri != selected.uri) {
                    // SAF re-link: reload the same UUID at its last position, never autoplay on recovery.
                    selectFromCatalog(selected.id, preservingQueue = true, autoplay = false,
                        restorePositionMs = unvalidatedStartMs ?: player.currentPosition.coerceAtLeast(0))
                } else if (selected != null) publishMetadata(selected)
            }
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        session ?: if (controllerInfo.uid == Process.myUid()) openSession() else null

    private fun openSession(): MediaSession {
        val opened = nowPlaying.createSession(sessionPlayer)
        session = opened
        val revision = selectionRevision
        scope.launch {
            val restored = try {
                // Read the last durable write before accepting a Room projection.
                app.preferences.sessions.restorePlaybackSelection()
            } catch (_: java.io.IOException) {
                if (session === opened && selectionRevision == revision) {
                    app.library.reportPlaybackFailure("No se pudo leer la sesión. Selecciona una pista o vuelve a abrir SONIQ.")
                }
                return@launch
            }
            if (session === opened && selectionRevision == revision) {
                playbackContextTitle = restored.contextTitle ?: getString(R.string.songs)
                restored.queue?.let(queue::restoreModes)
                pendingRestore = PendingRestore(restored)
                publishQueue()
                roomRows?.let(::resumePendingSelection)
            }
        }
        return opened
    }

    private fun resumePendingSelection(rows: List<Song>) {
        val pending = pendingRestore ?: return
        val saved = pending.saved
        val id = saved.songID
        when (pending.resolve(rows.any { it.id == id }, id in catalog)) {
            PendingRestore.Decision.WAIT -> return
            PendingRestore.Decision.DELETED -> replaceDeletedSelection()
            PendingRestore.Decision.INITIAL -> catalog.keys.firstOrNull()?.let {
                selectFromCatalog(it, preservingQueue = false, autoplay = false, restorePositionMs = 0L)
            }
            PendingRestore.Decision.RESTORE -> {
                if (id == null) return
                val ordered = saved.queue?.let { queue.restore(id, it) } == true
                selectFromCatalog(id, preservingQueue = ordered, autoplay = false, restorePositionMs = saved.positionMs)
            }
        }
        pendingRestore = null
    }

    private fun select(args: Bundle): ListenableFuture<SessionResult> {
        val id = args.getString(SONG_ID)
        val collection = args.getStringArrayList(COLLECTION_IDS)
        if (collection == null && id == null) return result(false)
        val preservingQueue = collection != null || args.getBoolean(KEEP_QUEUE)
        val future = SettableFuture.create<SessionResult>()
        val revision = ++selectionRevision
        scope.launch {
            val songs = app.library.snapshot()
            val status = if (revision != selectionRevision) SessionError.INFO_CANCELLED else {
                updateCatalog(songs)
                val target = if (collection == null) id else
                    queue.beginCollection(collection, id, args.getBoolean(COLLECTION_SHUFFLE),
                        args.getString(CONTEXT) ?: playbackContextTitle)
                if (target != null && selectFromCatalog(target, preservingQueue, autoplay = true, args.getString(CONTEXT))) {
                    SessionResult.RESULT_SUCCESS
                } else SessionError.ERROR_BAD_VALUE
            }
            future.set(SessionResult(status))
        }.invokeOnCompletion { error ->
            if (error != null) future.set(SessionResult(SessionError.ERROR_UNKNOWN))
        }
        return future
    }

    private fun replaceDeletedSelection() {
        val replacement = queue.ids.firstOrNull { it in catalog } ?: catalog.keys.firstOrNull()
        val title = getString(R.string.songs)
        if (replacement != null) {
            selectFromCatalog(replacement, preservingQueue = false, autoplay = false, contextTitle = title)
        } else {
            checkpointsEnabled = false
            unvalidatedStartMs = null
            metadataJob?.cancel()
            metadataRequest = null
            externalMetadata = null
            queue.clearSelection()
            app.artworkFiles.protectSession(emptyList())
            playbackContextTitle = title
            player.pause()
            player.clearMediaItems()
            app.preferences.sessions.savePlaybackSelection(null, title, 0L)
        }
    }

    private fun updateCatalog(songs: List<Song>) {
        if (catalogSongs == songs) return
        catalogSongs = songs
        catalog = songs.associateBy(Song::id)
        artworkCatalog = lazy { LibraryQueries(songs) }
        queue.updateCatalog(songs.map(Song::id))
    }

    private fun selectFromCatalog(
        id: String,
        preservingQueue: Boolean,
        autoplay: Boolean,
        contextTitle: String? = null,
        restorePositionMs: Long? = null
    ): Boolean {
        val song = catalog[id] ?: return false
        if (!queue.select(id, preservingQueue)) return false
        pendingRestore = null
        if (contextTitle != null) playbackContextTitle = contextTitle
        metadataRequest = null
        externalMetadata = null
        checkpointsEnabled = false
        unvalidatedStartMs = restorePositionMs?.takeIf { it > 0 }
        player.playWhenReady = autoplay
        player.setMediaItem(nowPlaying.mediaItem(song), restorePositionMs ?: 0L)
        player.prepare()
        checkpointsEnabled = true
        if (restorePositionMs == null) checkpointPlayback()
        else validateRestoredPosition()
        publishQueue()
        publishMetadata(song)
        return true
    }

    private fun validateRestoredPosition() {
        if (!checkpointsEnabled) return
        val initial = unvalidatedStartMs ?: return
        val duration = player.duration.takeIf { it > 0 } ?: return
        unvalidatedStartMs = null
        if (initial >= duration) {
            player.seekTo(0)
            checkpointPlayback()
        }
    }

    private fun checkpointPlayback(): Job? {
        if (!checkpointsEnabled || player.playerError != null) return null
        val id = queue.selectedSongID ?: return null
        if (id != player.currentMediaItem?.mediaId) return null
        val position = (unvalidatedStartMs ?: player.currentPosition).coerceAtLeast(0)
        val duration = player.duration
        val resumeAt = if (player.playbackState == Player.STATE_ENDED || duration > 0 && position >= duration) 0L
            else position
        return app.preferences.sessions.savePlaybackSelection(id, playbackContextTitle, resumeAt, queue.snapshot())
    }

    private fun publishMetadata(song: Song) {
        val request = artworkCatalog to song
        if (metadataRequest == request) return
        metadataRequest = request
        metadataJob?.cancel()
        metadataJob = scope.launch {
            val candidates = withContext(Dispatchers.Default) { request.first.value.artworkCandidates(song) }
            app.artworkFiles.protectSession(candidates)
            val newMetadata = ExternalMetadata(
                song.id, song.title, song.artistName, song.albumTitle, song.genreName,
                song.trackNumber, song.duration, song.uri.toString(), candidates
            )
            if (externalMetadata == newMetadata) return@launch
            val artwork = nowPlaying.prepareArtwork(candidates)
            val item = player.currentMediaItem ?: return@launch
            if (item.mediaId != song.id || metadataRequest !== request) return@launch
            // A document URI change takes effect the next time the service opens that song.
            val updated = item.buildUpon().setMediaMetadata(nowPlaying.mediaMetadata(song, artwork)).build()
            externalMetadata = newMetadata
            if (updated != item) player.replaceMediaItem(0, updated)
        }
    }

    private fun publishQueue() {
        val currentSession = session ?: return
        val state = (if (pendingRestore != null && queue.selectedSongID == null) emptyList() else queue.ids) to playbackContextTitle
        if (state != lastPublishedQueue) {
            lastPublishedQueue = state
            nowPlaying.publishAppQueue(currentSession, state.first, state.second)
        }
        sessionPlayer.refreshCommands()
    }

    private fun moveUpcoming(args: Bundle): ListenableFuture<SessionResult> {
        val id = args.getString(SONG_ID) ?: return result(false)
        val target = args.getString(TARGET_ID) ?: return result(false)
        val moved = queue.moveUpcoming(id, target, args.getBoolean(AFTER))
        if (moved) {
            publishQueue()
            checkpointPlayback()
        }
        return result(moved)
    }

    private fun clearUpcomingQueue(): ListenableFuture<SessionResult> {
        queue.clearUpcomingQueue()
        publishQueue()
        checkpointPlayback()
        return result(true)
    }

    private fun nextSong() {
        queue.nextSong()?.let { selectFromCatalog(it, preservingQueue = true, autoplay = true) }
    }

    private fun previousSong() {
        if (queue.selectedSongID == null) return
        val previous = queue.previousSong(player.currentPosition)
        if (previous == null || !selectFromCatalog(previous, preservingQueue = true, autoplay = true)) {
            unvalidatedStartMs = null
            player.seekTo(0)
        }
    }

    private fun canContinueAutomatically(): Boolean =
        player.playWhenReady && player.playbackSuppressionReason == Player.PLAYBACK_SUPPRESSION_REASON_NONE

    private fun handleSongEnd() {
        val target = queue.songAfterEnd()
        when {
            target == null -> player.pause()
            target == queue.selectedSongID -> { player.seekTo(0); publishQueue(); checkpointPlayback() }
            !selectFromCatalog(target, preservingQueue = true, autoplay = true) -> player.pause()
        }
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        if (session == null) return
        val finalWrite = checkpointPlayback()
        checkpointsEnabled = false
        unvalidatedStartMs = null
        checkpointJob?.cancel()
        pendingRestore = null
        selectionRevision++
        metadataJob?.cancel()
        metadataRequest = null
        externalMetadata = null
        player.pause()
        closeSession()
        player.clearMediaItems()
        queue.reset()
        lastPublishedQueue = null
        scope.launch {
            finalWrite?.join()
            if (session == null) stopSelf()
        }
    }

    private fun closeSession() {
        val closing = session ?: return
        session = null
        if (closing in sessions) {
            removeSession(closing)
            // Media3 drops the foreground notification when the session is no longer registered.
            onUpdateNotification(closing, false)
        }
        closing.release()
        app.artworkFiles.protectSession(emptyList())
    }

    override fun onDestroy() {
        checkpointPlayback()
        checkpointsEnabled = false
        scope.cancel()
        closeSession()
        app.audioOutput.detach()
        player.release()
        super.onDestroy()
    }

    private inner class SessionPlayer : ForwardingSimpleBasePlayer(player) {
        fun refreshCommands() = invalidateState()

        override fun getState(): State {
            val state = super.getState()
            val commands = state.availableCommands.buildUpon()
                .remove(Player.COMMAND_SEEK_TO_NEXT)
                .remove(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
                .addIf(Player.COMMAND_SEEK_TO_NEXT, queue.canAdvance)
                .addIf(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM, queue.canAdvance)
                .addIf(Player.COMMAND_SEEK_TO_PREVIOUS, queue.selectedSongID != null)
                .addIf(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM, queue.selectedSongID != null)
                .build()
            return state.buildUpon().setAvailableCommands(commands)
                .setPlaylist(state.timeline, state.currentTracks,
                    nowPlaying.sessionMetadata(state.currentMetadata, player.currentMediaItem?.mediaMetadata))
                .setShuffleModeEnabled(queue.shufflesSongs)
                .setRepeatMode(queue.repeatMode.mediaMode)
                .build()
        }

        override fun handleSetPlayWhenReady(playWhenReady: Boolean): ListenableFuture<*> {
            if (playWhenReady) {
                if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
                if (player.playbackState == Player.STATE_IDLE && player.currentMediaItem != null) player.prepare()
            }
            return super.handleSetPlayWhenReady(playWhenReady)
        }

        override fun handleSetShuffleModeEnabled(shuffleModeEnabled: Boolean): ListenableFuture<*> {
            queue.setShuffle(shuffleModeEnabled)
            publishQueue()
            checkpointPlayback()
            return Futures.immediateVoidFuture()
        }

        override fun handleSetRepeatMode(repeatMode: Int): ListenableFuture<*> {
            queue.repeatMode = repeatFromMedia(repeatMode)
            publishQueue()
            checkpointPlayback()
            return Futures.immediateVoidFuture()
        }

        override fun handleSeek(mediaItemIndex: Int, positionMs: Long, seekCommand: Int): ListenableFuture<*> {
            when (seekCommand) {
                Player.COMMAND_SEEK_TO_PREVIOUS, Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> previousSong()
                Player.COMMAND_SEEK_TO_NEXT, Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM -> nextSong()
                else -> {
                    unvalidatedStartMs = null
                    return super.handleSeek(mediaItemIndex, positionMs, seekCommand)
                }
            }
            return Futures.immediateVoidFuture()
        }
    }

    private data class ExternalMetadata(
        val id: String, val title: String, val artist: String?, val album: String?, val genre: String?,
        val track: Int?, val duration: Long?, val uri: String, val artworkCandidates: List<String>
    )

    private fun result(success: Boolean): ListenableFuture<SessionResult> =
        Futures.immediateFuture(SessionResult(if (success) SessionResult.RESULT_SUCCESS else SessionError.ERROR_BAD_VALUE))

    companion object {
        private const val PLAYBACK_CHECKPOINT_INTERVAL_MS = 5_000L
    }
}
