package mx.musicalesdoris.soniq.player

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.view.WindowCompat
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.player.soniq.SoniqPlayerView
import mx.musicalesdoris.soniq.platform.ui.playerVerticalDrag
import mx.musicalesdoris.soniq.platform.ui.rememberPlayerDragMotion
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerThemeID

internal val playerSheetTopGap = 10.dp

@Composable
internal fun ThemedPlayerView(
    player: PlayerViewModel, catalog: CatalogSnapshot, theme: PlayerTheme, onImport: () -> Unit,
    onFavorite: (Song) -> Unit, expanded: Boolean, openingOffset: () -> Float, travel: Float,
    onDismiss: () -> Unit
) {
    if (theme.variant(LibraryComponent.playerScreen) == ComponentVariantID.soniq) {
        SoniqPlayerSurface(expanded, openingOffset, travel, theme, onDismiss) { artworkModifier ->
            SoniqPlayerView(player, catalog, theme, onFavorite, onDismiss, artworkModifier)
        }
    } else {
        PlayerSheet(theme, onDismiss) { PlayerView(player, catalog, theme, onImport, onFavorite, onDismiss) }
    }
}

@Composable
private fun SoniqPlayerSurface(
    expanded: Boolean, openingOffset: () -> Float, travel: Float, theme: PlayerTheme,
    onDismiss: () -> Unit, content: @Composable (Modifier) -> Unit
) {
    val motion = rememberPlayerDragMotion()
    var viewportHeight by remember { mutableIntStateOf(0) }
    var closing by remember { mutableStateOf(false) }
    val artworkCoordinates = remember { mutableStateOf<LayoutCoordinates?>(null) }
    val gesture = if (!expanded || closing) Modifier else Modifier.playerVerticalDrag(
        down = true, motion = motion,
        startRegion = { artworkCoordinates.value?.takeIf { it.isAttached }?.boundsInWindow() }
    ) { _, speed ->
        closing = true
        motion.settle(viewportHeight.toFloat(), speed, onDismiss)
    }
    val title = stringResource(R.string.open_player)
    val accessibility = if (expanded) Modifier.semantics { paneTitle = title }
        else Modifier.clearAndSetSemantics { hideFromAccessibility() }
    BackHandler(enabled = expanded, onBack = onDismiss)
    val window = LocalActivity.current?.window
    val view = LocalView.current
    DisposableEffect(window, view, expanded) {
        val bars = window?.takeIf { expanded }?.let { WindowCompat.getInsetsController(it, view) }
        val lightStatus = bars?.isAppearanceLightStatusBars
        val lightNavigation = bars?.isAppearanceLightNavigationBars
        bars?.isAppearanceLightStatusBars = false
        bars?.isAppearanceLightNavigationBars = false
        onDispose {
            if (bars != null && lightStatus != null && lightNavigation != null) {
                bars.isAppearanceLightStatusBars = lightStatus
                bars.isAppearanceLightNavigationBars = lightNavigation
            }
        }
    }
    // Keep this in the library window so the mini player retains its original pointer stream.
    Box(Modifier.fillMaxSize().onSizeChanged { viewportHeight = it.height }
        .then(accessibility)
        .drawBehind {
            val revealed = if (travel > 0f) {
                1f - ((openingOffset() + motion.distance) / travel).coerceIn(0f, 1f)
            } else if (expanded) 1f else 0f
            drawRect(Color.Black.copy(alpha = 0.6f * revealed))
        }
        .pointerInput(expanded) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (!expanded) event.changes.forEach { it.consume() }
                }
            }
        }) {
        PlayerSheetContent(theme, gesture.graphicsLayer {
            translationY = openingOffset() + motion.distance
        }) {
            content(Modifier.onGloballyPositioned { artworkCoordinates.value = it })
        }
    }
}

@Composable
internal fun PlayerSheet(theme: PlayerTheme, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        PlayerSheetContent(theme, Modifier, content)
    }
}

@Composable
private fun PlayerSheetContent(theme: PlayerTheme, modifier: Modifier, content: @Composable () -> Unit) {
    val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Column(modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(top = playerSheetTopGap)
        .clip(sheet).then(if (theme.id == PlayerThemeID.soniq) {
            Modifier.background(Brush.verticalGradient(listOf(theme.topGlow, theme.background, theme.bottomGlow)))
        } else Modifier.background(theme.background))) {
        Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 7.dp)
            .width(56.dp).height(4.dp).background(Color(0xFFA4B4C2), RoundedCornerShape(3.dp)))
        content()
    }
}
