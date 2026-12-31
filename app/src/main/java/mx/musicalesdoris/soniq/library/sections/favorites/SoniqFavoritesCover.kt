package mx.musicalesdoris.soniq.library.sections.favorites

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqFavoritesCover() {
    val shape = RoundedCornerShape(5.dp)
    Box(Modifier.size(164.dp).shadow(12.dp, shape).clip(shape).background(Color(0xFF0D1F33)),
        contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2
            val cyan = Color(0xFF4CEEFF)
            drawCircle(Brush.sweepGradient(listOf(cyan, Color(0xFF1953FE), Color(0xFF73F4CF), Color(0xFF4828A7), cyan)),
                radius = radius - 9.dp.toPx())
            drawCircle(Color.Black.copy(alpha = 0.45f), radius - 32.dp.toPx())
            drawCircle(Color.White.copy(alpha = 0.45f), radius - 48.dp.toPx(), style = Stroke(1.dp.toPx()))
        }
        SoniqIcon(SoniqSymbol.HeartFilled, Color.White.copy(alpha = 0.9f), 56.dp)
    }
}
