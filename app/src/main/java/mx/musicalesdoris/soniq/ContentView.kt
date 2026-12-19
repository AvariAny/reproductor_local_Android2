package mx.musicalesdoris.soniq

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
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
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = theme.accent,
            secondary = theme.secondaryAccent,
            surface = theme.surface,
            onSurface = theme.primaryText,
            background = theme.background,
            onBackground = theme.primaryText
        )
    ) {
        TitleMarqueePolicy { LibraryView(library, player, themes, theme, profile) }
    }
}
