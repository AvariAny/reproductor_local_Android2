package mx.musicalesdoris.soniq.player

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Process
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionError
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import mx.musicalesdoris.soniq.MainActivity
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.Song

@OptIn(UnstableApi::class)
internal class NowPlayingController(
    private val context: Context,
    private val selectSong: (String) -> ListenableFuture<SessionResult>
) : MediaSession.Callback {
    fun createSession(player: Player): MediaSession {
        val openApp = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return MediaSession.Builder(context, player)
            .setCallback(this)
            .setSessionActivity(openApp)
            .build()
    }

    fun mediaItem(song: Song): MediaItem = MediaItem.Builder()
        .setMediaId(song.id)
        .setUri(song.uri)
        .setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(song.title)
                .setArtist(song.artistName ?: context.getString(R.string.unknown_artist))
                .build()
        )
        .build()


    override fun onConnect(
        session: MediaSession,
        controller: MediaSession.ControllerInfo
    ): MediaSession.ConnectionResult {
        if (!isAppController(controller) && !controller.isTrusted) return MediaSession.ConnectionResult.reject()
        val default = super.onConnect(session, controller)
        if (!default.isAccepted) return default
        val sessionCommands = default.availableSessionCommands.buildUpon()
        if (isAppController(controller)) sessionCommands.add(selectCommand)
        val playerCommands = default.availablePlayerCommands.buildUpon()
            .remove(Player.COMMAND_SET_MEDIA_ITEM)
            .remove(Player.COMMAND_CHANGE_MEDIA_ITEMS)
            .build()
        return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
            .setAvailableSessionCommands(sessionCommands.build())
            .setAvailablePlayerCommands(playerCommands)
            .build()
    }

    override fun onCustomCommand(
        session: MediaSession,
        controller: MediaSession.ControllerInfo,
        customCommand: SessionCommand,
        args: Bundle
    ): ListenableFuture<SessionResult> {
        if (customCommand != selectCommand) return super.onCustomCommand(session, controller, customCommand, args)
        if (!isAppController(controller)) {
            return Futures.immediateFuture(SessionResult(SessionError.ERROR_PERMISSION_DENIED))
        }
        val id = args.getString(SONG_ID)?.takeIf { it.isNotBlank() }
            ?: return Futures.immediateFuture(SessionResult(SessionError.ERROR_BAD_VALUE))
        return selectSong(id)
    }

    private fun isAppController(controller: MediaSession.ControllerInfo): Boolean =
        controller.uid == Process.myUid() && controller.packageName == context.packageName

    companion object {
        const val SONG_ID = "songID"
        val selectCommand = SessionCommand("mx.musicalesdoris.soniq.SELECT_SONG", Bundle.EMPTY)
    }
}
