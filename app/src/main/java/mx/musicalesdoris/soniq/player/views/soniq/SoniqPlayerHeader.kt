package mx.musicalesdoris.soniq.player.views.soniq

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.platform.ui.soniqClickable
import mx.musicalesdoris.soniq.platform.ui.soniqTitleMarquee
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqPlayerHeader(theme: PlayerTheme, title: String, onDismiss: () -> Unit, animateTitle: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SoniqChromeButtonStyle(SoniqSymbol.Down, stringResource(R.string.close_player), theme.primaryText,
            48.dp, onClick = onDismiss)
        key(title) {
            Text(title, Modifier.weight(1f).soniqTitleMarquee(animateTitle), color = theme.primaryText,
                fontWeight = FontWeight.Bold, fontSize = 20.sp, textAlign = TextAlign.Center, maxLines = 1,
                softWrap = false, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.size(48.dp))
    }
}

internal enum class SoniqSymbol(val pathData: String, val filled: Boolean = false) {
    Retry("M20 10 A8 8 0 1 0 19 16 M20 4 V10 H14"),
    Hourglass("M5 3 H19 M5 21 H19 M7 3 V7 L17 17 V21 M17 3 V7 L7 17 V21"),
    Left("M15 5 L8 12 L15 19"),
    Search("M15 15 L21 21 M17 10 A7 7 0 1 1 3 10 A7 7 0 1 1 17 10"),
    Settings("M3 6 H8 M12 6 H21 M8 3 V9 M3 12 H15 M19 12 H21 M15 9 V15 M3 18 H6 M10 18 H21 M6 15 V21"),
    MoreVertical("M12 4 V5 M12 11.5 V12.5 M12 19 V20"),
    Grid("M3 3 H10 V10 H3 Z M14 3 H21 V10 H14 Z M3 14 H10 V21 H3 Z M14 14 H21 V21 H14 Z"),
    Folder("M3 6 H10 L12 8 H21 V19 H3 Z"),
    Person("M16 7 A4 4 0 1 1 8 7 A4 4 0 1 1 16 7 M5 21 V19 C5 12 19 12 19 19 V21"),
    Palette("M12 3 C6 3 3 7 3 12 C3 18 7 21 12 21 H14 C17 21 17 17 15 16 C13 14 15 12 17 12 H19 C23 12 21 3 12 3 M7 11 H7.1 M10 7 H10.1 M15 7 H15.1"),
    Info("M21 12 A9 9 0 1 1 3 12 A9 9 0 1 1 21 12 M12 11 V17 M12 7 H12.1"),
    Import("M12 3 V14 M8 10 L12 14 L16 10 M4 14 V20 H20 V14"),
    Check("M5 12 L10 17 L19 7"),
    Photo("M3 4 H21 V20 H3 Z M3 17 L9 11 L13 15 L16 12 L21 17 M15 8 H16"),
    Close("M6 6 L18 18 M18 6 L6 18"),
    Plus("M12 4 V20 M4 12 H20"),
    Down("M6 9 L12 15 L18 9"),
    Right("M9 5 L16 12 L9 19"),
    Up("M6 15 L12 9 L18 15"),
    Play("M8 4 L21 12 L8 20 Z", true),
    Pause("M6 4 H10 V20 H6 Z M14 4 H18 V20 H14 Z", true),
    Previous("M19 4 L7 12 L19 20 Z M4 4 H7 V20 H4 Z", true),
    Next("M5 4 L17 12 L5 20 Z M17 4 H20 V20 H17 Z", true),
    Shuffle("M3 6 H6 C11 6 13 18 18 18 H21 M17 14 L21 18 L17 22 M3 18 H6 C8 18 9 16 10 14 M14 10 C15 8 16 6 18 6 H21 M17 2 L21 6 L17 10"),
    Repeat("M4 10 V8 Q4 5 7 5 H20 M17 2 L20 5 L17 8 M20 14 V16 Q20 19 17 19 H4 M7 16 L4 19 L7 22"),
    RepeatOne("M4 10 V8 Q4 5 7 5 H20 M17 2 L20 5 L17 8 M20 14 V16 Q20 19 17 19 H4 M7 16 L4 19 L7 22 M11 11 L13 10 V15"),
    Output("M3 12 Q3 4 12 4 Q21 4 21 12 Q21 15 19 17 M5 17 Q3 15 3 12 M8 15 Q6 14 6 12 Q6 7 12 7 Q18 7 18 12 Q18 14 16 15 M7 21 L12 14 L17 21 Z"),
    Heart("M12 20 C9 18 3 14 3 9 C3 4 9 3 12 8 C15 3 21 4 21 9 C21 14 15 18 12 20 Z"),
    HeartFilled("M12 20 C9 18 3 14 3 9 C3 4 9 3 12 8 C15 3 21 4 21 9 C21 14 15 18 12 20 Z", true),
    Quote("M4 6 H10 V12 H6 L4 16 M14 6 H20 V12 H16 L14 16 M4 20 H20"),
    Queue("M3 6 H4 M8 6 H21 M3 12 H4 M8 12 H19 M3 18 H4 M8 18 H21"),
    More("M4 12 H5 M11.5 12 H12.5 M19 12 H20"),
    Wave("M4 10 V14 M8 6 V18 M12 3 V21 M16 7 V17 M20 10 V14"),
    Handle("M4 8 H20 M4 12 H20 M4 16 H20"),
    Note("M10 5 L20 2 V6 L13 8 V17 C13 20 11 22 8 22 C5 22 4 20 4 18 C4 15 7 14 10 15 Z", true)
}

@Composable
internal fun SoniqIcon(symbol: SoniqSymbol, color: Color, edge: Dp) {
    val path = remember(symbol) { PathParser().parsePathString(symbol.pathData).toPath() }
    Canvas(Modifier.size(edge)) {
        scale(size.width / 24f, size.height / 24f, Offset.Zero) {
            if (symbol.filled) drawPath(path, color)
            else drawPath(path, color, style = Stroke(2.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
internal fun SoniqChromeButtonStyle(
    symbol: SoniqSymbol, description: String, ink: Color, diameter: Dp,
    edge: Dp = 21.dp, enabled: Boolean = true, elevation: Dp = 0.dp,
    colors: List<Color> = listOf(Color(0xEBFFFFFF), Color(0xFFD1E0F2)),
    border: Color = Color(0xFFA1B8CF), pressedAlpha: Float = if (elevation > 0.dp) 0.70f else 0.72f,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    val interaction = if (enabled) {
        Modifier.soniqClickable(role = Role.Button, shape = CircleShape, pressedAlpha = pressedAlpha, onClick = onClick)
    } else {
        Modifier.semantics {
            role = Role.Button
            disabled()
        }
    }
    val opacity = if (enabled) 1f else 0.55f
    Box(
        modifier.size(maxOf(diameter, 48.dp)).then(interaction)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier.size(diameter).shadow(if (enabled) elevation else 0.dp, CircleShape)
                .background(Brush.verticalGradient(colors.map { it.copy(alpha = it.alpha * opacity) }), CircleShape)
                .border(1.dp, border.copy(alpha = border.alpha * opacity), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            SoniqIcon(symbol, ink.copy(alpha = ink.alpha * opacity), edge)
        }
    }
}
