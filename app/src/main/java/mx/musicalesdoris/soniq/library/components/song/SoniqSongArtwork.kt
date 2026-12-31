package mx.musicalesdoris.soniq.library.components.song

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.components.album.EmbeddedArtworkView
import mx.musicalesdoris.soniq.library.models.Song

@Composable
fun SoniqSongArtwork(song: Song, artworkCandidates: List<String>) {
    val colors = if (song.id.sumOf(Char::code) % 2 == 0) {
        listOf(Color(0xFF152F7B), Color.Cyan, Color(0xFF152F7B))
    } else {
        listOf(Color(0xFF42175E), Color(0xFFE97CB9), Color(0xFFFFDF83), Color(0xFF42175E))
    }
    Box(Modifier.size(48.dp).clip(RoundedCornerShape(7.dp)).background(Color(0xFF0D172B))) {
        EmbeddedArtworkView(artworkCandidates, stringResource(R.string.album_artwork, song.title)) {
            Canvas(Modifier.fillMaxSize()) {
                val radius = size.minDimension * 0.40f
                drawCircle(Brush.sweepGradient(colors), radius)
                drawCircle(Color.White.copy(alpha = 0.40f), radius * 0.55f, style = Stroke(0.8.dp.toPx()))
                drawCircle(Color(0xFF080F1F), radius * 0.17f)
            }
        }
        Text(song.fileFormat, Modifier.align(Alignment.BottomEnd).padding(2.dp)
            .background(Color(0xDC080C16), RoundedCornerShape(2.dp)).padding(horizontal = 2.dp),
            color = Color.White, fontSize = 6.3.sp, lineHeight = 8.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
    }
}
