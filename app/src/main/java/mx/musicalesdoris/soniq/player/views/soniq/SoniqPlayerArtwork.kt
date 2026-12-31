package mx.musicalesdoris.soniq.player.views.soniq

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.components.album.EmbeddedArtworkView
import mx.musicalesdoris.soniq.library.models.Song

internal const val SONIQ_ARTWORK_EDGE = 640

@Composable
internal fun SoniqPlayerArtwork(song: Song?, candidates: List<String>, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(7.dp)
    Box(modifier.shadow(18.dp, shape).clip(shape).border(1.dp, Color.White.copy(alpha = 0.25f), shape)) {
        EmbeddedArtworkView(candidates,
            if (song == null) stringResource(R.string.player_artwork) else stringResource(R.string.album_artwork, song.title),
            edge = SONIQ_ARTWORK_EDGE, placeholderWhileLoading = true, placeholder = { SoniqOrbitArtwork() })
        if (song != null) {
            Text(song.fileFormat,
                Modifier.align(Alignment.BottomEnd).padding(14.dp)
                    .background(Color.Black.copy(alpha = 0.68f), RoundedCornerShape(5.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                color = Color.White, fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
        }
    }
}

@Composable
internal fun SoniqOrbitArtwork() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.linearGradient(listOf(Color(0xFF0A1432), Color(0xFF1D4883), Color(0xFF09233F))))
        val radius = size.minDimension * 0.29f
        drawCircle(
            Brush.radialGradient(listOf(Color(0xFF98E2F5), Color(0xFF398BC7), Color(0xFF1D2859)),
                center = center - Offset(radius * 0.34f, radius * 0.4f), radius = radius * 1.7f),
            radius
        )
        rotate(-29f) {
            val ring = Size(radius * 3.06f, radius * 1.04f)
            val origin = center - Offset(ring.width / 2, ring.height / 2)
            drawArc(Color(0xFF9BEAFF), 9f, 170f, false, origin, ring, style = Stroke(size.minDimension * 0.014f))
            drawArc(Color(0xFF58A6DE), 180f, 177f, false, origin, ring, style = Stroke(size.minDimension * 0.005f))
        }
        drawCircle(Color(0xFFB8E6F6), size.minDimension * 0.012f, Offset(size.width * 0.21f, size.height * 0.24f))
        drawCircle(Color(0xFFEED0EF), size.minDimension * 0.008f, Offset(size.width * 0.81f, size.height * 0.29f))
    }
}
