package mx.musicalesdoris.soniq.library.sections

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.LibrarySection
import mx.musicalesdoris.soniq.library.sections.profile.LocalProfile
import mx.musicalesdoris.soniq.library.sections.profile.LocalProfileStore
import mx.musicalesdoris.soniq.library.sections.profile.ProfileAvatarState
import mx.musicalesdoris.soniq.library.sections.profile.ProfileEditorView
import mx.musicalesdoris.soniq.library.sections.profile.SoniqProfileView
import mx.musicalesdoris.soniq.library.sections.profile.StandardProfileView
import mx.musicalesdoris.soniq.platform.ui.SoniqInformationSheet
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.ThemePickerView
import mx.musicalesdoris.soniq.themes.ThemeStore

private enum class ProfilePage { Editor, Themes, About }

@Composable
internal fun LocalProfileView(
    catalog: CatalogSnapshot, store: LocalProfileStore, loaded: LocalProfile?, themes: ThemeStore, theme: PlayerTheme,
    onClose: () -> Unit, onOpenSection: (LibrarySection) -> Unit, modifier: Modifier = Modifier
) {
    var page by rememberSaveable { mutableStateOf<ProfilePage?>(null) }
    val profile = loaded ?: LocalProfile(avatarState = ProfileAvatarState.Resolving)
    val onEdit: (() -> Unit)? = if (profile.avatarState == ProfileAvatarState.Resolving) null else { { page = ProfilePage.Editor } }
    val onThemes = { page = ProfilePage.Themes }
    val onAbout = { page = ProfilePage.About }
    if (theme.variant(LibraryComponent.profileView) == ComponentVariantID.soniq) {
        SoniqProfileView(profile, theme, catalog, onClose, onEdit, onThemes, onOpenSection, onAbout, modifier)
    } else {
        StandardProfileView(profile, theme, catalog, onClose, onEdit, onThemes, onOpenSection, onAbout, modifier)
    }
    val closePage = { page = null }
    when (page) {
        ProfilePage.Editor -> loaded?.let { ProfileEditorView(store, it, theme, closePage) }
        ProfilePage.Themes -> ThemePickerView(themes, theme, closePage)
        ProfilePage.About -> SoniqInformationSheet("Acerca de SONIQ", "Tu música local, en tu dispositivo.",
            SoniqSymbol.Wave, theme, closePage)
        null -> Unit
    }
}
