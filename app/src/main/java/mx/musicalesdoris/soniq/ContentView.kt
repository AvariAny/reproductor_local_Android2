package mx.musicalesdoris.soniq

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.DisposableEffect
import androidx.activity.compose.LocalActivity
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import mx.musicalesdoris.soniq.themes.PlayerThemeID
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.musicalesdoris.soniq.library.LibraryView
import mx.musicalesdoris.soniq.library.LibraryViewModel
import mx.musicalesdoris.soniq.library.sections.profile.LocalProfileStore
import mx.musicalesdoris.soniq.platform.ui.TitleMarqueePolicy
import mx.musicalesdoris.soniq.player.PlayerViewModel
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.ThemeStore

@Composable
internal fun ContentView(library: LibraryViewModel, player: PlayerViewModel, themes: ThemeStore, profile: LocalProfileStore) {
    val theme by themes.selectedTheme.collectAsStateWithLifecycle(PlayerTheme.soniq)
    val soniq = theme.id == PlayerThemeID.soniq
    val window = LocalActivity.current?.window
    val view = LocalView.current
    DisposableEffect(window, view, soniq) {
        val bars = window?.let { WindowCompat.getInsetsController(it, view) }
        val status = bars?.isAppearanceLightStatusBars
        val navigation = bars?.isAppearanceLightNavigationBars
        if (!soniq) {
            bars?.isAppearanceLightStatusBars = false
            bars?.isAppearanceLightNavigationBars = false
        }
        onDispose {
            if (!soniq && bars != null && status != null && navigation != null) {
                bars.isAppearanceLightStatusBars = status
                bars.isAppearanceLightNavigationBars = navigation
            }
        }
    }
    MaterialTheme(
        colorScheme = if (soniq) lightColorScheme(
            primary = theme.accent,
            secondary = theme.secondaryAccent,
            surface = theme.surface,
            onSurface = theme.primaryText,
            background = theme.background,
            onBackground = theme.primaryText
        ) else darkColorScheme(
            primary = theme.accent,
            onPrimary = theme.background,
            secondary = theme.secondaryAccent,
            surface = theme.background,
            surfaceContainer = theme.background,
            onSurface = theme.primaryText,
            onSurfaceVariant = theme.secondaryText,
            outline = theme.border.copy(alpha = 0.6f),
            background = theme.background,
            onBackground = theme.primaryText
        )
    ) {
        TitleMarqueePolicy { LibraryView(library, player, themes, theme, profile) }
    }
}
