package mx.musicalesdoris.soniq.library.components.artist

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.models.ArtistSummary
import mx.musicalesdoris.soniq.platform.ui.countLabel
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun AuroraArtistRow(artist: ArtistSummary, theme: PlayerTheme, onOpen: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(theme.surface)
        .clickable(role = Role.Button, onClick = onOpen).padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        ArtistAvatar(artist, theme, Modifier.size(48.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(artist.name, color = theme.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(countLabel(artist.albums.size, "álbum", "álbumes"), color = theme.secondaryText, fontSize = 12.sp)
        }
    }
}
