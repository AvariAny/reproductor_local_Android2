package mx.musicalesdoris.soniq.player

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.os.Process
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.MainActivity
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.platform.storage.ArtworkFiles

@OptIn(UnstableApi::class)
internal class NowPlayingController(
    private val context: Context,
    private val artworkFiles: ArtworkFiles,
    private val selectSong: (Bundle) -> ListenableFuture<SessionResult>,
    private val moveUpcoming: (Bundle) -> ListenableFuture<SessionResult>,
    private val clearUpcoming: () -> ListenableFuture<SessionResult>
) : MediaSession.Callback {
    private var appQueueExtras = Bundle.EMPTY

    fun createSession(player: Player): MediaSession {
        appQueueExtras = Bundle.EMPTY
        val openApp = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return MediaSession.Builder(context, player).setCallback(this).setSessionActivity(openApp).build()
    }

    fun mediaItem(song: Song): MediaItem = MediaItem.Builder()
        .setMediaId(song.id).setUri(song.uri).setMediaMetadata(mediaMetadata(song, null)).build()

    fun mediaMetadata(song: Song, cover: ByteArray?): MediaMetadata = MediaMetadata.Builder()
        .setTitle(song.title)
        .setArtist(song.artistName ?: context.getString(R.string.unknown_artist))
        .setAlbumTitle(song.albumTitle)
        .setGenre(song.genreName)
        .setTrackNumber(song.trackNumber)
        .setDurationMs(song.duration)
        .setArtworkData(cover, MediaMetadata.PICTURE_TYPE_FRONT_COVER.takeIf { cover != null })
        .build()

    suspend fun artworkData(candidates: List<String>): ByteArray? {
        val artwork = artworkFiles.loadArtwork(candidates, 192) as? ArtworkFiles.Artwork.Available ?: return null
        return withContext(Dispatchers.IO) {
            val output = ByteArrayOutputStream()
            if (artwork.bitmap.compress(Bitmap.CompressFormat.JPEG, 78, output)) output.toByteArray() else null
        }
    }

    /** Queue UUIDs and collection names are application UI state, not platform media metadata. */
    fun publishAppQueue(session: MediaSession, ids: List<String>, contextTitle: String) {
        val extras = Bundle().apply {
            putStringArrayList(QUEUE_IDS, ArrayList(ids))
            putString(CONTEXT, contextTitle)
        }
        appQueueExtras = extras
        for (controller in session.connectedControllers) {
            if (receivesAppQueue(session, controller)) session.setSessionExtras(controller, extras)
        }
    }

    override fun onConnect(session: MediaSession, controller: MediaSession.ControllerInfo): MediaSession.ConnectionResult {
        val appController = isAppController(controller)
        if (!appController && !controller.isTrusted) return MediaSession.ConnectionResult.reject()
        val default = super.onConnect(session, controller)
        if (!default.isAccepted) return default
        val appCommands = default.availableSessionCommands.buildUpon()
        val internalControls = receivesAppQueue(session, controller)
        if (internalControls) appCommands.add(selectCommand).add(moveCommand).add(clearCommand)
        val playerCommands = default.availablePlayerCommands.buildUpon()
            .remove(Player.COMMAND_SET_MEDIA_ITEM).remove(Player.COMMAND_CHANGE_MEDIA_ITEMS)
            .build()
        val result = MediaSession.ConnectionResult.AcceptedResultBuilder(session)
            .setAvailableSessionCommands(appCommands.build())
            .setAvailablePlayerCommands(playerCommands)
        if (internalControls) result.setSessionExtras(appQueueExtras)
        return result.build()
    }

    override fun onCustomCommand(
        session: MediaSession, controller: MediaSession.ControllerInfo, customCommand: SessionCommand, args: Bundle
    ): ListenableFuture<SessionResult> {
        if (!receivesAppQueue(session, controller)) {
            return Futures.immediateFuture(SessionResult(SessionError.ERROR_PERMISSION_DENIED))
        }
        return when (customCommand) {
            selectCommand -> selectSong(args)
            moveCommand -> moveUpcoming(args)
            clearCommand -> clearUpcoming()
            else -> super.onCustomCommand(session, controller, customCommand, args)
        }
    }

    // Media3 binds its notification controller with our UID and mirrors its extras to the platform session.
    private fun receivesAppQueue(session: MediaSession, controller: MediaSession.ControllerInfo): Boolean =
        isAppController(controller) && !session.isMediaNotificationController(controller)

    private fun isAppController(controller: MediaSession.ControllerInfo): Boolean =
        controller.uid == Process.myUid() && controller.packageName == context.packageName

    companion object {
        const val COLLECTION_IDS = "collectionIDs"
        const val COLLECTION_SHUFFLE = "collectionShuffle"
        const val SONG_ID = "songID"
        const val TARGET_ID = "targetID"
        const val KEEP_QUEUE = "keepQueue"
        const val AFTER = "after"
        const val QUEUE_IDS = "queueIDs"
        const val CONTEXT = "playbackContextTitle"
        val selectCommand = SessionCommand("mx.musicalesdoris.soniq.SELECT_SONG", Bundle.EMPTY)
        val moveCommand = SessionCommand("mx.musicalesdoris.soniq.MOVE_UPCOMING", Bundle.EMPTY)
        val clearCommand = SessionCommand("mx.musicalesdoris.soniq.CLEAR_UPCOMING", Bundle.EMPTY)
    }
}
