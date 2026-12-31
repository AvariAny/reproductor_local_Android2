package mx.musicalesdoris.soniq.library.components.artist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.album.EmbeddedArtworkView
import mx.musicalesdoris.soniq.library.models.ArtistSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun ArtistAvatar(artist: ArtistSummary, theme: PlayerTheme, modifier: Modifier = Modifier, edge: Int = 240) {
    val covers = remember(artist) { artist.songs.mapNotNull(Song::artworkFileName).distinct() }
    Box(modifier.clip(CircleShape).background(Brush.linearGradient(listOf(theme.topGlow, Color(0xFF96BDEF))))
        .border(1.dp, theme.border, CircleShape), contentAlignment = Alignment.Center) {
        EmbeddedArtworkView(covers, "Portada de ${artist.name}", edge = edge) {
            val initials = artist.name.split(Regex("\\s+")).take(2).joinToString("") { it.take(1).uppercase() }
            BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(initials, color = theme.accent, fontWeight = FontWeight.Bold, fontSize = (maxWidth.value * 0.31f).sp)
            }
        }
    }
}
