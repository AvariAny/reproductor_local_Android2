package mx.musicalesdoris.soniq.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.components.album.EmbeddedArtworkView
import mx.musicalesdoris.soniq.platform.media.AudioOutputAction
import mx.musicalesdoris.soniq.player.soniq.SoniqChromeButtonStyle
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

/** Standard player entry for the themes supplied by the theme store. */
@Composable
internal fun PlayerView(player: PlayerViewModel, catalog: CatalogSnapshot, theme: PlayerTheme, onImport: () -> Unit, onDismiss: () -> Unit) {
    val playback by player.playback.collectAsStateWithLifecycle()
    val song = catalog.songs.firstOrNull { it.id == playback.selectedSongID }
    val context = LocalContext.current
    var showLyrics by rememberSaveable { mutableStateOf(false) }
    val lyricSelection by player.lyricSelection.collectAsStateWithLifecycle()
    val hasLyrics = lyricSelection.songID == playback.selectedSongID && lyricSelection.record?.digest != null
    val neon = theme.id == PlayerThemeID.neon
    Box(Modifier.fillMaxSize().background(theme.background), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.close_player), color = theme.primaryText) }
                Text(playback.contextTitle ?: stringResource(R.string.songs), color = theme.primaryText, fontWeight = FontWeight.Medium)
            }
            Box(Modifier.widthIn(max = if (neon) 490.dp else 360.dp).fillMaxWidth().aspectRatio(1f)
                .clip(RoundedCornerShape(if (neon) 28.dp else 36.dp))) {
                EmbeddedArtworkView(song?.let(catalog::artworkCandidates).orEmpty(), stringResource(R.string.player_artwork),
                    edge = 640, retainWhileLoading = true) {
                    Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(theme.topGlow, theme.bottomGlow, theme.background))))
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    Text(song?.title ?: stringResource(R.string.no_song_selected), color = theme.primaryText, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(song?.artistName ?: stringResource(R.string.unknown_artist), color = theme.secondaryText)
                }
                SoniqChromeButtonStyle(SoniqSymbol.Output, stringResource(R.string.choose_audio_output), theme.accent, 52.dp,
                    colors = listOf(theme.surface, theme.surface), border = theme.border,
                    onClick = { AudioOutputAction.open(context) })
            }
            Column {
                PlaybackProgressSlider(playback.currentTime, playback.duration, theme.accent, player::seek)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(playbackTimeString(playback.currentTime), color = theme.secondaryText, fontFamily = FontFamily.Monospace)
                    Text(playbackTimeString(playback.duration ?: 0L), color = theme.secondaryText, fontFamily = FontFamily.Monospace)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                TextButton(enabled = song != null, onClick = { player.skip(-15_000) }) {
                    Text(stringResource(R.string.skip_backward), color = theme.primaryText)
                }
                SoniqChromeButtonStyle(if (playback.isPlaying) SoniqSymbol.Pause else SoniqSymbol.Play,
                    stringResource(if (playback.isPlaying) R.string.pause else R.string.play),
                    theme.primaryText, 82.dp, 31.dp, enabled = song != null,
                    colors = listOf(theme.accent, theme.secondaryAccent), border = theme.border, onClick = player::togglePlayback)
                TextButton(enabled = song != null, onClick = { player.skip(15_000) }) {
                    Text(stringResource(R.string.skip_forward), color = theme.primaryText)
                }
                SoniqChromeButtonStyle(if (playback.repeatsSong) SoniqSymbol.RepeatOne else SoniqSymbol.Repeat,
                    stringResource(if (playback.repeatsSong) R.string.repeat_off else R.string.repeat_on),
                    theme.primaryText, 43.dp, enabled = song != null, colors = listOf(theme.surface, theme.surface),
                    border = theme.border, onClick = player::toggleRepeat)
            }
            LyricsEntryCard(theme, hasLyrics, soniq = false) { showLyrics = true }
            TextButton(onClick = onImport) { Text(stringResource(R.string.import_audio), color = theme.accent) }
        }
    }
    if (showLyrics) LyricsView(player, theme, onDismiss = { showLyrics = false })
}
