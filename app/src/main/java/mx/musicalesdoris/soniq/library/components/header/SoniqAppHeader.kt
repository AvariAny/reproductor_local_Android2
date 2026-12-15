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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.platform.ui.LibraryPill
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqAppHeader(
    title: String, theme: PlayerTheme, onBack: (() -> Unit)?, settings: @Composable () -> Unit
) {
    Row(Modifier.fillMaxWidth()
        .background(Brush.verticalGradient(listOf(theme.topGlow, Color(0xFFDEEDFC))))
        .padding(start = 18.dp, end = 18.dp, top = if (onBack == null) 18.dp else 12.dp, bottom = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        if (onBack == null) {
            Text(title, Modifier.weight(1f), fontSize = 27.sp, lineHeight = 32.sp, letterSpacing = (-0.8).sp,
                fontWeight = FontWeight.Black, color = theme.primaryText)
        } else {
            LibraryPill(title, theme, height = 40.dp, icon = SoniqSymbol.Left, onClick = onBack)
        }
        settings()
    }
}
