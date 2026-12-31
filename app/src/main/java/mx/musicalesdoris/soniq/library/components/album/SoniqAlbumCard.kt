package mx.musicalesdoris.soniq.library.components.album

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqAlbumCard(album: AlbumSummary, theme: PlayerTheme, modifier: Modifier = Modifier, onOpen: () -> Unit) {
    Column(modifier.fillMaxWidth().soniqClickable(role = Role.Button, focusColor = theme.accent, onClick = onOpen)
        .padding(bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        SoniqAlbumArtwork(album, Modifier.fillMaxWidth().aspectRatio(1f).shadow(8.dp, RoundedCornerShape(6.dp)), edge = 400)
        Text(album.title, color = theme.primaryText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(album.artist ?: "Artista desconocido", color = theme.secondaryText, fontSize = 12.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        LibraryCaption(countLabel(album.songs.size), theme)
    }
}
