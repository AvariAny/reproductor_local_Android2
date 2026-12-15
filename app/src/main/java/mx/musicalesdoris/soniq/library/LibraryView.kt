package mx.musicalesdoris.soniq.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.components.header.SoniqAppHeader
import mx.musicalesdoris.soniq.library.components.miniplayer.MiniPlayer
import mx.musicalesdoris.soniq.library.sections.songs.SoniqSongsView
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.player.ThemedPlayerView
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
fun LibraryView(library: LibraryViewModel, player: PlayerViewModel, theme: PlayerTheme) {
    val catalog by library.catalog.collectAsStateWithLifecycle()
    val refreshing by library.refreshing.collectAsStateWithLifecycle()
    val playback by player.playback.collectAsStateWithLifecycle()
    val importing by library.importing.collectAsStateWithLifecycle()
    val notice by library.notice.collectAsStateWithLifecycle()
    val songsTitle = stringResource(R.string.songs)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        library.importSongs(uris, { player.select(it, songsTitle) })
    }
    var showPlayer by rememberSaveable { mutableStateOf(false) }

    var recoverySongID by rememberSaveable { mutableStateOf<String?>(null) }
    val recoveryPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val id = recoverySongID
        recoverySongID = null
        if (uri != null && id != null) library.importSongs(listOf(uri), player::select, id)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { library.refresh() }
    val openPicker = { picker.launch(arrayOf("audio/*", "application/flac", "application/x-flac")) }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.topGlow, theme.background)))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        SoniqAppHeader(theme, importing, openPicker)
        if (importing || refreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (catalog.songs.isNotEmpty()) {
            TextButton(
                onClick = { library.refresh(forceMetadata = true) },
                modifier = Modifier.align(Alignment.End).padding(horizontal = 14.dp),
                enabled = !importing && !refreshing
            ) { Text(stringResource(R.string.refresh_metadata)) }
        }
        notice?.let { message ->
            val messageId = when (message) {
                LibraryViewModel.ImportNotice.DUPLICATE -> R.string.import_duplicate
                LibraryViewModel.ImportNotice.FAILED -> R.string.import_failed
                LibraryViewModel.ImportNotice.RECOVERED -> R.string.access_restored
                LibraryViewModel.ImportNotice.RECOVERY_FAILED -> R.string.access_recovery_failed
                LibraryViewModel.ImportNotice.REFRESH_FAILED -> R.string.refresh_metadata_failed
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(messageId), Modifier.weight(1f), color = theme.primaryText)
                TextButton(onClick = library::dismissNotice) { Text(stringResource(R.string.dismiss)) }
            }
        }
        if (playback.failed || playback.disconnected) {
            Text(
                stringResource(if (playback.disconnected) R.string.connection_error else R.string.playback_error),
                Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                color = MaterialTheme.colorScheme.error
            )
        }
        SoniqSongsView(catalog, playback.selectedSongID, theme, { song ->
            if (song.isAvailable) {
                player.select(song, songsTitle)
            } else {
                recoverySongID = song.id
                recoveryPicker.launch(arrayOf("audio/*", "application/flac", "application/x-flac"))
            }
        }, Modifier.weight(1f))
        MiniPlayer(
            song = catalog.songs.firstOrNull { it.id == playback.selectedSongID },
            playback = playback,
            theme = theme,
            player = player,
            onOpenPlayer = { showPlayer = true }
        )
    }
    if (showPlayer) {
        ThemedPlayerView(player, catalog, theme, openPicker, onDismiss = { showPlayer = false })
    }
}
