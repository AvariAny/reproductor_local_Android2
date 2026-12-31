package mx.musicalesdoris.soniq.library.sections.folders

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun FoldersView(
    folderID: String?, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions,
    onOpenFolder: (String) -> Unit, layout: LibraryDestinationLayout
) {
    if (folderID == null) {
        layout(null) {
            if (theme.id == PlayerThemeID.soniq) {
                SoniqFoldersView(catalog, theme, actions) { folder -> onOpenFolder(folder.source.key) }
            } else {
                StandardFoldersView(catalog, theme, actions) { folder -> onOpenFolder(folder.source.key) }
            }
        }
    } else {
        FolderDetailView(folderID, catalog, theme, actions, layout)
    }
}
