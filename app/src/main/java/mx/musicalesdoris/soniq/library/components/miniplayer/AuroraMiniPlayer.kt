package mx.musicalesdoris.soniq.library.components.miniplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.platform.media.MediaSessionConnection.Playback
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun AuroraMiniPlayer(song: Song?, playback: Playback, theme: PlayerTheme,
    onTogglePlayback: () -> Unit, onOpenPlayer: () -> Unit) {
    val shape = RoundedCornerShape(30.dp)
    Box(Modifier.padding(horizontal = 16.dp).background(theme.surface, shape).border(1.dp, theme.border, shape)
        .padding(16.dp)) {
        MiniPlayerContent(song, playback, theme, onTogglePlayback, onOpenPlayer)
    }
}
