package mx.musicalesdoris.soniq.platform.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun SoniqPageSheet(
    title: String, theme: PlayerTheme, onClose: () -> Unit, closeLabel: String = "Cerrar",
    canClose: Boolean = true, action: @Composable (() -> Unit)? = null,
    background: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(onDismissRequest = { if (canClose) onClose() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding(),
            contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.widthIn(max = 560.dp).fillMaxWidth().fillMaxHeight(0.94f)
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))) {
                if (background != null) background() else {
                    val backdrop = if (theme.id == PlayerThemeID.soniq) {
                        Modifier.background(Brush.verticalGradient(listOf(theme.topGlow, theme.background, theme.bottomGlow)))
                    } else Modifier.background(theme.background)
                    Box(Modifier.matchParentSize().then(backdrop))
                }
                BoxWithConstraints(Modifier.fillMaxSize().semantics { paneTitle = title }) {
                    val separateActions = LocalDensity.current.fontScale >= 1.5f && maxWidth < 480.dp
                    val close: @Composable () -> Unit = {
                        TextButton(onClick = onClose, enabled = canClose) {
                            Text(closeLabel, color = if (theme.isOperational) Color.Unspecified else theme.primaryText)
                        }
                    }
                    val heading: @Composable (Modifier) -> Unit = { modifier ->
                        Text(title, modifier.semantics { heading() }, color = theme.primaryText,
                            textAlign = TextAlign.Center, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.fillMaxSize()) {
                        if (separateActions) {
                            heading(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 6.dp))
                            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                close()
                                if (action != null) action()
                            }
                        } else {
                            Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                close()
                                heading(Modifier.weight(1f))
                                if (action != null) action() else Spacer(Modifier.width(58.dp))
                            }
                        }
                        content()
                    }
                }
            }
        }
    }
}

@Composable
internal fun SoniqInformationSheet(
    title: String, message: String, symbol: SoniqSymbol, theme: PlayerTheme, onClose: () -> Unit
) {
    SoniqPageSheet(title, theme, onClose) {
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(13.dp)) {
                SoniqIcon(symbol, theme.accent, 54.dp)
                Text(message, color = theme.secondaryText, textAlign = TextAlign.Center, fontSize = 16.sp)
            }
        }
    }
}
