package mx.musicalesdoris.soniq.themes

import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import mx.musicalesdoris.soniq.platform.storage.SoniqPreferences

class ThemeStore(private val preferences: SoniqPreferences) {
    val selectedID = preferences.selectedThemeID.map { stored ->
        PlayerTheme.all.firstOrNull { it.isOperational && it.id.id == stored }?.id ?: PlayerThemeID.soniq
    }.distinctUntilChanged()

    val selectedTheme = selectedID.map { id -> PlayerTheme.all.first { it.id == id } }

    suspend fun select(id: PlayerThemeID): Boolean {
        if (PlayerTheme.all.none { it.isOperational && it.id == id }) return false
        preferences.selectTheme(id.id)
        return true
    }

    fun variant(component: LibraryComponent, theme: PlayerTheme): ComponentVariantID =
        theme.componentDefaults[component] ?: ComponentVariantID.soniq
}
