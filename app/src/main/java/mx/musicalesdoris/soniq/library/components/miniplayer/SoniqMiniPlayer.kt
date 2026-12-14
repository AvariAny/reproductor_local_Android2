package mx.musicalesdoris.soniq.library.components.miniplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.library.formatPlaybackTime
import mx.musicalesdoris.soniq.platform.media.MediaSessionConnection
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
fun SoniqMiniPlayer(
    song: Song?,
    playback: MediaSessionConnection.Playback,
    theme: PlayerTheme,
    onTogglePlayback: () -> Unit,
    onNext: () -> Unit
) {
    val shape = RoundedCornerShape(23.dp)
    val action = stringResource(if (playback.playWhenReady) R.string.pause else R.string.play)
    val next = stringResource(R.string.next_song)
    val duration = playback.duration ?: song?.duration
    val progress = duration?.takeIf { it > 0 }?.let { (playback.currentTime.toFloat() / it).coerceIn(0f, 1f) } ?: 0f
    Row(
        Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp)
            .background(Brush.verticalGradient(listOf(Color(0xFFDBEEFF), Color(0xFF9FCBF0))), shape)
            .border(1.dp, theme.border, shape).padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalIconButton(
            onClick = onTogglePlayback, enabled = playback.selectedSongID != null,
            modifier = Modifier.semantics { contentDescription = action }
        ) {
            Text(if (playback.playWhenReady) "Ⅱ" else "▶", fontSize = 20.sp)
        }
        Column(
            Modifier.weight(1f).background(Color(0xFF08172B), RoundedCornerShape(9.dp)).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(song?.title ?: stringResource(R.string.no_song_selected),
                color = Color(0xFF8DE3FF), fontFamily = FontFamily.Monospace, fontSize = 13.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            val artist = song?.artistName
            if (artist != null) {
                Text(artist, color = Color(0xFFABC5DE), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    fontFamily = FontFamily.Monospace, fontSize = 10.sp)
            }
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(),
                color = theme.secondaryAccent, trackColor = Color(0xFF164267))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatPlaybackTime(playback.currentTime), color = Color(0xFFABC5DE), fontSize = 10.sp)
                Text(duration?.let(::formatPlaybackTime) ?: "—", color = Color(0xFFABC5DE), fontSize = 10.sp)
            }
        }
        FilledTonalIconButton(
            onClick = onNext, enabled = playback.canAdvance, modifier = Modifier.semantics { contentDescription = next }
        ) { Text("▶▏", fontSize = 17.sp) }
    }
}
