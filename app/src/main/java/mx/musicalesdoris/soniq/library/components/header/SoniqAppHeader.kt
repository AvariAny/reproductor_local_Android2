package mx.musicalesdoris.soniq.library.components.header

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.platform.ui.LibraryPill
import mx.musicalesdoris.soniq.platform.ui.soniqHeaderIconEdge
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

private val headerTop = 18.dp
private val headerBottom = 15.dp
internal val soniqHeaderHeight = soniqHeaderIconEdge + headerTop + headerBottom
internal val soniqHeaderPadding = PaddingValues(start = 18.dp, end = 18.dp, top = headerTop, bottom = headerBottom)

@Composable
internal fun SoniqAppHeader(
    title: String, theme: PlayerTheme, onBack: (() -> Unit)?, settings: @Composable () -> Unit
) {
    Row(Modifier.fillMaxWidth().height(soniqHeaderHeight)
        .background(Brush.verticalGradient(listOf(theme.topGlow, Color(0xFFDEEDFC))))
        .padding(soniqHeaderPadding),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) {
            if (onBack == null) {
                Text(title, fontSize = 27.sp, lineHeight = 32.sp, letterSpacing = (-0.8).sp,
                    fontWeight = FontWeight.Black, color = theme.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            } else {
                LibraryPill(title, theme, height = 40.dp, icon = SoniqSymbol.Left, singleLine = true, onClick = onBack)
            }
        }
        Box(Modifier.size(soniqHeaderIconEdge), contentAlignment = Alignment.Center) { settings() }
    }
}
