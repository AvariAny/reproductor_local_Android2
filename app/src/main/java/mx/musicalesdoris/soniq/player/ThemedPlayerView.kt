package mx.musicalesdoris.soniq.player

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.player.soniq.SoniqPlayerView
import mx.musicalesdoris.soniq.platform.ui.playerVerticalDrag
import mx.musicalesdoris.soniq.platform.ui.rememberPlayerDragMotion
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun ThemedPlayerView(
    player: PlayerViewModel, catalog: CatalogSnapshot, theme: PlayerTheme, onImport: () -> Unit,
    onFavorite: (Song) -> Unit, openingPull: Float = 0f, onDismiss: () -> Unit
) {
    val motion = rememberPlayerDragMotion()
    var sheetHeight by remember { mutableIntStateOf(0) }
    var entering by remember { mutableStateOf(openingPull > 0f) }
    var entryFraction by remember { mutableFloatStateOf(if (entering) 1f else 0f) }
    var closing by remember { mutableStateOf(false) }
    val artworkCoordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }

    LaunchedEffect(entering, sheetHeight) {
        if (entering && sheetHeight > 0) {
            animate(1f, 0f, animationSpec = tween(240)) { value, _ -> entryFraction = value }
            entering = false
        }
    }

    val gesture = if (closing || theme.id != PlayerThemeID.soniq) Modifier else Modifier.playerVerticalDrag(
        down = true, motion = motion,
        startRegion = { artworkCoordinates.value?.takeIf { it.isAttached }?.boundsInWindow() }
    ) { _, speed ->
        closing = true
        motion.settle(sheetHeight.toFloat(), speed, onDismiss)
    }
    val sheetModifier = gesture.onSizeChanged { sheetHeight = it.height }.graphicsLayer {
        translationY = (size.height - openingPull).coerceAtLeast(0f) * entryFraction + motion.distance
    }
    val artworkModifier = Modifier.onGloballyPositioned { artworkCoordinates.value = it }
    PlayerSheet(theme, onDismiss, sheetModifier) {
        when (theme.id) {
            PlayerThemeID.soniq -> SoniqPlayerView(player, catalog, theme, onFavorite, onDismiss, artworkModifier)
            PlayerThemeID.neon, PlayerThemeID.aurora -> PlayerView(player, catalog, theme, onImport, onDismiss)
        }
    }
}

@Composable
internal fun PlayerSheet(
    theme: PlayerTheme, onDismiss: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        Column(modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 10.dp)
            .clip(sheet).background(Brush.verticalGradient(listOf(theme.topGlow, theme.background, theme.bottomGlow)))) {
            Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 7.dp)
                .width(56.dp).height(4.dp).background(Color(0xFFA4B4C2), RoundedCornerShape(3.dp)))
            content()
        }
    }
}
