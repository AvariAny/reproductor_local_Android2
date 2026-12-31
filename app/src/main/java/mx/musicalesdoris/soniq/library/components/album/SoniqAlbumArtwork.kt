package mx.musicalesdoris.soniq.library.components.album

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.album.EmbeddedArtworkView
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.platform.ui.*

@Composable
internal fun SoniqAlbumArtwork(album: AlbumSummary, modifier: Modifier = Modifier, edge: Int = 640) {
    Box(modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF0F1D34)), contentAlignment = Alignment.Center) {
        EmbeddedArtworkView(album.artworkCandidates, "Portada de ${album.title}", edge = edge) {
            Canvas(Modifier.fillMaxSize()) {
                val radius = size.minDimension * 0.39f
                val tint = if (album.id.hashCode() % 2 == 0) Color(0xFF37C8F9) else Color(0xFFE66DC0)
                drawCircle(Brush.sweepGradient(listOf(Color(0xFF1C2764), tint, Color(0xFF2159D9), Color(0xFF1C2764))), radius)
                drawCircle(Color.White.copy(alpha = 0.4f), radius * 0.57f, style = Stroke(1.dp.toPx()))
                drawCircle(Color(0xFF0B1429), radius * 0.16f)
            }
        }
    }
}
