package mx.musicalesdoris.soniq.player.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.components.album.EmbeddedArtworkView
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.platform.media.AudioOutputAction
import mx.musicalesdoris.soniq.platform.ui.LibraryIconButton
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.player.lyrics.LyricsEntryCard
import mx.musicalesdoris.soniq.player.lyrics.LyricsView
import mx.musicalesdoris.soniq.player.queue.RepeatMode
import mx.musicalesdoris.soniq.player.views.soniq.SoniqChromeButtonStyle
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqQueueView
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.ThemeArtworkView

/** Standard player entry for the themes supplied by the theme store. */
@Composable
internal fun PlayerView(
    player: PlayerViewModel, catalog: LibraryQueries, theme: PlayerTheme, onImport: () -> Unit,
    onFavorite: (Song) -> Unit, onDismiss: () -> Unit
) {
    val playback by player.libraryState.collectAsStateWithLifecycle()
    val song = catalog.byID[playback.selectedSongID]
    val context = LocalContext.current
    val app = remember(context) { AppContainer.from(context) }
    val output by app.audioOutput.output.collectAsStateWithLifecycle()
    var outputFailed by rememberSaveable { mutableStateOf(false) }
    var showQueue by rememberSaveable { mutableStateOf(false) }
    var showLyrics by rememberSaveable { mutableStateOf(false) }
    val lyricSelection by player.lyrics.lyricSelection.collectAsStateWithLifecycle()
    val lyrics = lyricSelection.record?.takeIf { lyricSelection.songID == playback.selectedSongID && it.digest != null }
    val hasLyrics = lyrics != null
    BoxWithConstraints(Modifier.fillMaxSize().background(theme.background), contentAlignment = Alignment.TopCenter) {
        ThemePlayerBackdrop(theme)
        val width = (maxWidth - theme.layout.artworkHorizontalInset)
            .coerceIn(1.dp, theme.layout.artworkMaximumWidth)
        val artworkShape = RoundedCornerShape(theme.artworkCornerRadius)
        Column(Modifier.widthIn(max = 572.dp).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                LibraryIconButton(SoniqSymbol.Down, stringResource(R.string.close_player), theme, edge = 44.dp, onClick = onDismiss)
                Text(playback.contextTitle ?: stringResource(R.string.songs), Modifier.weight(1f),
                    color = theme.primaryText, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                LibraryIconButton(SoniqSymbol.Plus, stringResource(R.string.import_audio), theme, edge = 44.dp, onClick = onImport)
            }
            val label = stringResource(R.string.player_artwork)
            Box(Modifier.width(width).aspectRatio(1f).shadow(18.dp, artworkShape)
                .clip(artworkShape).border(1.dp, theme.border, artworkShape)) {
                EmbeddedArtworkView(song?.let(catalog::artworkCandidates).orEmpty(), label,
                    edge = 640, placeholderWhileLoading = true) {
                    ThemeArtworkView(theme, Modifier.fillMaxSize(), label)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(song?.title ?: stringResource(R.string.no_song_selected), color = theme.primaryText,
                        fontSize = 24.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(song?.displayArtistName ?: stringResource(R.string.unknown_artist), color = theme.secondaryText,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SoniqChromeButtonStyle(SoniqSymbol.Output, stringResource(R.string.choose_audio_output), theme.accent, 52.dp,
                    colors = listOf(theme.surface, theme.surface), border = theme.border,
                    onClick = { outputFailed = !AudioOutputAction.open(context) })
                val isFavorite = song?.isFavorite == true
                SoniqChromeButtonStyle(if (isFavorite) SoniqSymbol.HeartFilled else SoniqSymbol.Heart,
                    stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite), theme.accent, 52.dp,
                    enabled = song != null, colors = listOf(theme.surface, theme.surface), border = theme.border,
                    onClick = { song?.let(onFavorite) })
            }
            val outputLabel = when {
                song?.isAvailable == false -> stringResource(R.string.player_no_access)
                output.deviceName != null -> stringResource(R.string.audio_output_named, output.deviceName.orEmpty())
                else -> stringResource(output.label)
            }
            Text(outputLabel, Modifier.fillMaxWidth(), color = theme.secondaryText, fontSize = 12.sp)
            PlayerViewClock(player, theme)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                TextButton(enabled = song != null, onClick = { player.skip(-15_000) }) {
                    Text(stringResource(R.string.skip_backward), color = theme.primaryText)
                }
                SoniqChromeButtonStyle(playback.controlSymbol,
                    playback.controlLabel,
                    theme.primaryText, 82.dp, 31.dp, enabled = song != null,
                    colors = listOf(theme.accent, theme.secondaryAccent), border = theme.border, onClick = player::togglePlayback)
                TextButton(enabled = song != null, onClick = { player.skip(15_000) }) {
                    Text(stringResource(R.string.skip_forward), color = theme.primaryText)
                }
                SoniqChromeButtonStyle(playback.repeatMode.symbol,
                    playback.repeatMode.nextAction,
                    if (playback.repeatMode != RepeatMode.OFF) theme.accent else theme.primaryText, 43.dp, enabled = song != null,
                    colors = listOf(theme.surface, theme.surface), border = theme.border, onClick = player::toggleRepeat)
            }
            // Track actions expose Android's editable Media3 queue alongside the Swift ±15-second controls.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                SoniqChromeButtonStyle(SoniqSymbol.Previous, stringResource(R.string.previous_song), theme.primaryText, 44.dp,
                    enabled = song != null, colors = listOf(theme.surface, theme.surface), border = theme.border, onClick = player::previousSong)
                SoniqChromeButtonStyle(SoniqSymbol.Shuffle, stringResource(if (playback.shufflesSongs) R.string.shuffle_off else R.string.shuffle_on),
                    if (playback.shufflesSongs) theme.accent else theme.primaryText, 44.dp, enabled = song != null,
                    colors = listOf(theme.surface, theme.surface), border = theme.border, onClick = player::toggleShuffle)
                SoniqChromeButtonStyle(SoniqSymbol.Next, stringResource(R.string.next_song), theme.primaryText, 44.dp,
                    enabled = playback.canAdvance, colors = listOf(theme.surface, theme.surface), border = theme.border, onClick = player::nextSong)
            }
            PlayerActionCard(stringResource(R.string.queue_title), SoniqSymbol.Queue, theme) { showQueue = true }
            LyricsEntryCard(theme, hasLyrics, plain = lyrics?.embeddedTimed == false, soniq = false) { showLyrics = true }
            PlayerActionCard(stringResource(R.string.import_audio), SoniqSymbol.Import, theme, onImport)
        }
    }
    if (showLyrics) {
        LyricsView(player, theme, onDismiss = { showLyrics = false })
    } else if (showQueue) {
        PlayerSheet(theme, onDismiss = { showQueue = false }) {
            SoniqQueueView(player, playback, catalog, theme, onDismiss = { showQueue = false })
        }
    }
    if (outputFailed) {
        AlertDialog(onDismissRequest = { outputFailed = false },
            text = { Text(stringResource(R.string.audio_output_unavailable)) },
            confirmButton = { TextButton(onClick = { outputFailed = false }) { Text("Aceptar") } })
    }
}

@Composable
private fun PlayerActionCard(label: String, symbol: SoniqSymbol, theme: PlayerTheme, onClick: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    Row(Modifier.fillMaxWidth().heightIn(min = 68.dp).clip(shape).background(theme.surface)
        .border(1.dp, theme.border, shape).clickable(role = Role.Button, onClick = onClick)
        .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        SoniqIcon(symbol, theme.primaryText, 22.dp)
        Text(label, Modifier.weight(1f), color = theme.primaryText, fontWeight = FontWeight.Medium)
        SoniqIcon(SoniqSymbol.Right, theme.secondaryText, 19.dp)
    }
}

@Composable
private fun BoxScope.ThemePlayerBackdrop(theme: PlayerTheme) {
    Box(Modifier.matchParentSize().drawWithCache {
        val top = Brush.radialGradient(0.08f to theme.topGlow.copy(alpha = 0.48f), 1f to Color.Transparent,
            center = Offset.Zero, radius = 470.dp.toPx())
        val bottom = Brush.radialGradient(0.024f to theme.bottomGlow.copy(alpha = 0.26f), 1f to Color.Transparent,
            center = Offset(size.width, size.height), radius = 420.dp.toPx())
        onDrawBehind {
            drawRect(top)
            drawRect(bottom)
        }
    })
}

@Composable
private fun PlayerViewClock(player: PlayerViewModel, theme: PlayerTheme) {
    val playback by player.playback.collectAsStateWithLifecycle()
    PlaybackProgressSlider(playback.currentTime, playback.duration, theme.accent, player::seek)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(playbackTimeString(playback.currentTime), color = theme.secondaryText, fontFamily = FontFamily.Monospace)
        Text(playbackTimeString(playback.duration), color = theme.secondaryText, fontFamily = FontFamily.Monospace)
    }
}
