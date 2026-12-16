package mx.musicalesdoris.soniq.themes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.player.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol

/** Static excerpt of the layout in PlayerView.swift, reached only from the theme picker. */
@Composable
internal fun ThemePreviewView(theme: PlayerTheme, modifier: Modifier = Modifier) {
    val neon = theme.componentDefaults[LibraryComponent.playerScreen] == ComponentVariantID.neon
    val sampleTitle = if (neon) "Atardecer neón" else "Ondas de aurora"
    val artworkLabel = if (neon) "Carátula con un atardecer neón sobre el mar"
        else "Ondas de sonido sobre una aurora"
    BoxWithConstraints(modifier) {
        val inset = theme.layout.artworkHorizontalInset
        val fit = (maxHeight * 0.51f - inset).coerceAtLeast(180.dp)
        val artworkWidth = minOf((maxWidth - inset).coerceAtLeast(1.dp), fit, theme.layout.artworkMaximumWidth)
        val shape = RoundedCornerShape(theme.artworkCornerRadius)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Demostración visual", Modifier.padding(top = 8.dp, bottom = 16.dp).semantics { heading() },
                color = theme.secondaryText, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            ThemeArtworkView(theme, Modifier.width(artworkWidth).aspectRatio(1f)
                .shadow(18.dp, shape).clip(shape).border(1.dp, theme.border, shape), artworkLabel)
            Column(Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 26.dp, vertical = 20.dp)) {
                Text(sampleTitle, color = theme.primaryText, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif)
                Text(theme.description, Modifier.padding(top = 4.dp), color = theme.secondaryText, fontSize = 15.sp)
                PreviewTransport(theme, Modifier.padding(top = 16.dp))
                PreviewPalette(theme, Modifier.padding(top = 18.dp))
            }
        }
    }
}

@Composable
internal fun BoxScope.ThemePreviewBackdrop(theme: PlayerTheme) {
    Box(Modifier.matchParentSize().background(theme.background).drawWithCache {
        val top = Brush.radialGradient(0.08f to theme.topGlow.copy(alpha = 0.48f), 1f to Color.Transparent,
            center = Offset.Zero, radius = 470.dp.toPx())
        val bottom = Brush.radialGradient(0.024f to theme.bottomGlow.copy(alpha = 0.26f), 1f to Color.Transparent,
            center = Offset(size.width, size.height), radius = 420.dp.toPx())
        onDrawBehind {
            drawRect(top)
            drawRect(bottom)
        }
    })
}

@Composable
private fun PreviewTransport(theme: PlayerTheme, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth()) {
        Text("Controles de muestra", color = theme.secondaryText, fontSize = 12.sp)
        Column(Modifier.clearAndSetSemantics {
            contentDescription = "Ilustración de progreso, retroceder 15 segundos, reproducir, adelantar 15 segundos y repetir"
        }) {
            Box(Modifier.padding(top = 10.dp).fillMaxWidth().height(4.dp).background(theme.surface, CircleShape)) {
                Box(Modifier.fillMaxWidth(0.34f).fillMaxHeight().background(theme.accent, CircleShape))
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("0:42", color = theme.secondaryText, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
                Text("2:08", color = theme.secondaryText, fontSize = 13.sp, fontFamily = FontFamily.Monospace)
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically) {
                PreviewSkip(theme.primaryText, backwards = true)
                Box(Modifier.size(82.dp).shadow(12.dp, CircleShape, ambientColor = theme.accent, spotColor = theme.accent)
                    .background(Brush.linearGradient(listOf(theme.accent, theme.secondaryAccent)), CircleShape)
                    .border(1.dp, theme.border, CircleShape), contentAlignment = Alignment.Center) {
                    SoniqIcon(SoniqSymbol.Play, theme.primaryText, 31.dp)
                }
                PreviewSkip(theme.primaryText, backwards = false)
                SoniqIcon(SoniqSymbol.Repeat, theme.primaryText, 25.dp)
            }
        }
    }
}

@Composable
private fun PreviewSkip(color: Color, backwards: Boolean) {
    Box(Modifier.size(36.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(29.dp)) {
            scale(scaleX = if (backwards) -1f else 1f, scaleY = 1f) {
                val side = size.minDimension
                val stroke = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round)
                drawArc(color, 212f, -308f, useCenter = false, topLeft = Offset(side * 0.10f, side * 0.10f),
                    size = Size(side * 0.80f, side * 0.80f), style = stroke)
                val tip = Offset(side * 0.70f, side * 0.18f)
                drawLine(color, Offset(side * 0.45f, side * 0.18f), tip, stroke.width, StrokeCap.Round)
                drawLine(color, Offset(side * 0.64f, side * 0.04f), tip, stroke.width, StrokeCap.Round)
            }
        }
        Text("15", color = color, fontSize = 10.sp, maxLines = 1, fontFamily = FontFamily.Monospace)
    }
}

@Composable
private fun PreviewPalette(theme: PlayerTheme, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        Text("Paleta", color = theme.secondaryText, fontSize = 12.sp, modifier = Modifier.semantics { heading() })
        Row(Modifier.fillMaxWidth().semantics { contentDescription = "Colores de fondo, brillos y acento" },
            horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            val shape = RoundedCornerShape(8.dp)
            for (color in listOf(theme.background, theme.topGlow, theme.bottomGlow, theme.accent).distinct()) {
                Box(Modifier.weight(1f).height(22.dp).background(color, shape).border(1.dp, theme.border, shape))
            }
        }
    }
}
