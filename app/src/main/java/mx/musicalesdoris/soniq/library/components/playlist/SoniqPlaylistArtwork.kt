package mx.musicalesdoris.soniq.library.components.playlist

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
import mx.musicalesdoris.soniq.library.models.Playlist
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol

@Composable
internal fun SoniqPlaylistArtwork(playlist: Playlist?, modifier: Modifier = Modifier, preview: ByteArray? = null) {
    val shape = RoundedCornerShape(8.dp)
    Box(modifier.clip(shape).background(Color(0xFF132844)), contentAlignment = Alignment.Center) {
        PlaylistCoverImage(preview, playlist?.coverFileName, "Portada de la lista") {
            Canvas(Modifier.fillMaxSize()) {
                val radius = size.minDimension * 0.39f
                val accent = if ((playlist?.id?.hashCode() ?: 0) % 2 == 0) Color(0xFF50DDFC) else Color(0xFF9A6EF0)
                drawCircle(Brush.sweepGradient(listOf(accent, Color(0xFF173E9B), Color(0xFF507EEA), accent)), radius)
                drawCircle(Color(0xFF162342), radius * 0.59f)
                drawCircle(Color.White.copy(alpha = 0.42f), radius * 0.54f, style = Stroke(1.dp.toPx()))
            }
            BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                SoniqIcon(SoniqSymbol.Queue, Color.White, maxWidth * 0.31f)
            }
        }
    }
}
