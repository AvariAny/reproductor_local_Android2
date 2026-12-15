package mx.musicalesdoris.soniq.player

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.Song
import mx.musicalesdoris.soniq.player.soniq.SoniqPlayerView
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun ThemedPlayerView(
    player: PlayerViewModel, catalog: CatalogSnapshot, theme: PlayerTheme, onImport: () -> Unit,
    onFavorite: (Song) -> Unit, onDismiss: () -> Unit
) {
    PlayerSheet(theme, onDismiss) {
        when (theme.id) {
            PlayerThemeID.soniq -> SoniqPlayerView(player, catalog, theme, onFavorite, onDismiss)
            PlayerThemeID.neon, PlayerThemeID.aurora -> PlayerView(player, catalog, theme, onImport, onDismiss)
        }
    }
}

@Composable
internal fun PlayerSheet(theme: PlayerTheme, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val sheet = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(top = 10.dp)
            .clip(sheet).background(Brush.verticalGradient(listOf(theme.topGlow, theme.background, theme.bottomGlow)))) {
            Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 7.dp)
                .width(56.dp).height(4.dp).background(Color(0xFFA4B4C2), RoundedCornerShape(3.dp)))
            content()
        }
    }
}
