package mx.musicalesdoris.soniq.player.views.soniq

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.platform.media.AudioOutputAction
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import mx.musicalesdoris.soniq.platform.ui.soniqTitleMarquee
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.player.lyrics.LyricsEntryCard
import mx.musicalesdoris.soniq.player.lyrics.LyricsView
import mx.musicalesdoris.soniq.player.views.PlaybackProgressSlider
import mx.musicalesdoris.soniq.player.views.PlayerSheet
import mx.musicalesdoris.soniq.player.views.playbackTimeString
import mx.musicalesdoris.soniq.themes.PlayerTheme

// The presentation measures the artwork as the start region for the drag.
@SuppressLint("ModifierParameter")
@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun SoniqPlayerView(
    player: PlayerViewModel, catalog: LibraryQueries, theme: PlayerTheme, onFavorite: (Song) -> Unit,
    onDismiss: () -> Unit, artworkModifier: Modifier = Modifier
) {
    val playback by player.libraryState.collectAsStateWithLifecycle()
    val song = catalog.byID[playback.selectedSongID]
    val artwork = song?.let(catalog::artworkCandidates).orEmpty()
    val context = LocalContext.current
    val app = remember(context) { AppContainer.from(context) }
    val audioOutput by app.audioOutput.output.collectAsStateWithLifecycle()
    val nearbyArtwork = remember(catalog, playback.selectedSongID, playback.queueIDs) {
        val index = playback.queueIDs.indexOf(playback.selectedSongID)
        if (index < 0) emptyList() else listOfNotNull(
            playback.queueIDs.getOrNull(index + 1),
            playback.queueIDs.getOrNull(index - 1)
        ).mapNotNull { id ->
            catalog.byID[id]?.let(catalog::artworkCandidates)
        }.filter { it.isNotEmpty() && it != artwork }.distinct()
    }
    LaunchedEffect(nearbyArtwork, context) {
        val files = app.artworkFiles
        nearbyArtwork.forEach { candidates -> launch { files.loadArtwork(candidates, SONIQ_ARTWORK_EDGE) } }
    }
    var showQueue by rememberSaveable { mutableStateOf(false) }
    var showLyrics by rememberSaveable { mutableStateOf(false) }
    val lyricSelection by player.lyrics.lyricSelection.collectAsStateWithLifecycle()
    val lyrics = lyricSelection.record?.takeIf { lyricSelection.songID == playback.selectedSongID && it.digest != null }
    val hasLyrics = lyrics != null
    var outputFailed by rememberSaveable { mutableStateOf(false) }
    BoxWithConstraints(Modifier.fillMaxSize().semantics { testTagsAsResourceId = true }, contentAlignment = Alignment.TopCenter) {
        val artworkMaximum = (maxHeight - 432.dp).coerceIn(192.dp, 440.dp)
        Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 5.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            SoniqPlayerHeader(theme, playback.contextTitle ?: stringResource(R.string.songs), onDismiss, animateTitle = !showQueue && !showLyrics)
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                PlayerLabel(stringResource(R.string.your_library), theme.secondaryText)
                val outputLabel = when {
                    song?.isAvailable == false -> stringResource(R.string.player_no_access)
                    audioOutput.deviceName != null -> stringResource(R.string.audio_output_named, audioOutput.deviceName.orEmpty())
                    else -> stringResource(audioOutput.label)
                }
                Box(Modifier.weight(1f).padding(start = 8.dp), contentAlignment = Alignment.CenterEnd) {
                    PlayerLabel(outputLabel, theme.accent, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(17.dp))
            SoniqPlayerArtwork(song, artwork, Modifier.widthIn(max = artworkMaximum).fillMaxWidth().aspectRatio(1f)
                .testTag(SoniqUiTags.PLAYER_ARTWORK).then(artworkModifier))
            Spacer(Modifier.height(23.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val title = song?.title ?: stringResource(R.string.no_song_selected)
                    key(title) {
                        Text(title, Modifier.soniqTitleMarquee(!showQueue && !showLyrics), color = theme.primaryText,
                            fontSize = 23.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                            softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    Text(song?.displayArtistName ?: stringResource(R.string.unknown_artist), color = theme.secondaryText,
                        fontSize = 14.sp, lineHeight = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                SoniqChromeButtonStyle(SoniqSymbol.Output, stringResource(R.string.choose_audio_output), theme.accent,
                    49.dp, 25.dp, colors = listOf(theme.surface, theme.topGlow), border = theme.border,
                    onClick = { outputFailed = !AudioOutputAction.open(context) })
                val favorite = song?.isFavorite == true
                SoniqChromeButtonStyle(if (favorite) SoniqSymbol.HeartFilled else SoniqSymbol.Heart,
                    stringResource(if (favorite) R.string.remove_favorite else R.string.add_favorite), Color(0xFF1C9CE3),
                    49.dp, 24.dp, enabled = song != null, colors = listOf(Color(0xFFCFF5FF), Color(0xFFCFF5FF)),
                    border = Color(0xFF91D7EB), onClick = { song?.let(onFavorite) })
            }
            if (outputFailed) {
                Text(stringResource(R.string.audio_output_unavailable),
                    Modifier.fillMaxWidth().padding(top = 6.dp), color = Color(0xFF9A263A), fontSize = 12.sp)
            }
            Spacer(Modifier.height(8.dp))
            SoniqPlayerViewClock(player, theme)
            Spacer(Modifier.height(17.dp))
            SoniqTransportControls(player, playback, theme)
            Spacer(Modifier.height(22.dp))
            SoniqQueueCard(playback.queueIDs.size) { showQueue = true }
            Spacer(Modifier.height(12.dp))
            LyricsEntryCard(theme, hasLyrics, plain = lyrics?.embeddedTimed == false, soniq = true) { showLyrics = true }
        }
    }

    if (showLyrics) {
        LyricsView(player, theme, onDismiss = { showLyrics = false })
    } else if (showQueue) {
        PlayerSheet(theme, onDismiss = { showQueue = false }) {
            SoniqQueueView(player, playback, catalog, theme, onDismiss = { showQueue = false })
        }
    }
}

@Composable
internal fun PlayerLabel(
    value: String, color: Color, tracking: Boolean = true, modifier: Modifier = Modifier,
    overflow: TextOverflow = TextOverflow.Clip
) {
    Text(value, modifier, color = color, fontSize = if (tracking) 9.sp else 11.sp, fontFamily = FontFamily.Monospace,
        lineHeight = if (tracking) 12.sp else 15.sp, fontWeight = FontWeight.Medium,
        letterSpacing = if (tracking) 1.2.sp else 0.sp, maxLines = 1, overflow = overflow)
}

@Composable
private fun SoniqPlayerViewClock(player: PlayerViewModel, theme: PlayerTheme) {
    val playback by player.playback.collectAsStateWithLifecycle()
    PlaybackProgressSlider(playback.currentTime, playback.duration, Color(0xFF199CE8), player::seek)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        PlayerLabel(playbackTimeString(playback.currentTime), theme.secondaryText, tracking = false,
            modifier = Modifier.testTag(SoniqUiTags.PLAYER_ELAPSED))
        PlayerLabel(playbackTimeString(playback.duration), theme.secondaryText, tracking = false)
    }
}
