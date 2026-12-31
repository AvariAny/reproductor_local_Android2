package mx.musicalesdoris.soniq.library.components.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.models.PlaylistSummary
import mx.musicalesdoris.soniq.platform.ui.countLabel
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun AuroraPlaylistRow(summary: PlaylistSummary, theme: PlayerTheme, modifier: Modifier) {
    Row(modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        val shape = RoundedCornerShape(20.dp)
        Box(Modifier.size(54.dp).clip(shape).background(theme.background), contentAlignment = Alignment.Center) {
            PlaylistCoverImage(null, summary.playlist.coverFileName, "Portada de la lista") {
                SoniqIcon(SoniqSymbol.Queue, theme.accent, 24.dp)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(summary.playlist.title, color = theme.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(countLabel(summary.songs.size), color = theme.secondaryText, fontSize = 12.sp)
        }
    }
}
