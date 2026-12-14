package mx.musicalesdoris.soniq.themes

import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences

class ThemeStore(preferences: SoniqPreferences) {
    private val availableThemes = listOf(PlayerTheme.soniq)
    private val defaultTheme = availableThemes.firstOrNull { it.id == PlayerThemeID.neon }
        ?: PlayerTheme.soniq

    val selectedTheme = preferences.selectedThemeID.map { id ->
        availableThemes.firstOrNull { it.id.id == id } ?: defaultTheme
    }.distinctUntilChanged()
}
