package mx.musicalesdoris.soniq.library.components.album

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.platform.ui.countLabel
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun AuroraAlbumCard(album: AlbumSummary, theme: PlayerTheme, modifier: Modifier, onOpen: () -> Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(theme.surface)
        .clickable(role = Role.Button, onClick = onOpen).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Box(Modifier.fillMaxWidth().height(100.dp).clip(RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center) {
            EmbeddedArtworkView(album.artworkCandidates, "Portada de ${album.title}", edge = 360) {
                Box(Modifier.fillMaxSize().background(theme.background), contentAlignment = Alignment.Center) {
                    SoniqIcon(SoniqSymbol.Note, theme.accent, 46.dp)
                }
            }
        }
        Text(album.title, color = theme.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        album.artist?.let { Text(it, color = theme.secondaryText, fontSize = 13.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis) }
        Text(countLabel(album.songs.size), color = theme.secondaryText, fontSize = 12.sp)
    }
}
