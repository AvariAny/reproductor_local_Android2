package mx.musicalesdoris.soniq.library.sections.folders

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun FoldersView(
    folderID: String?, catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions,
    onOpenFolder: (String) -> Unit, layout: LibraryDestinationLayout
) {
    if (folderID == null) {
        layout(null) {
            if (theme.variant(LibraryComponent.foldersView) == ComponentVariantID.soniq) {
                SoniqFoldersView(catalog, theme, actions) { folder -> onOpenFolder(folder.source.key) }
            } else {
                StandardFoldersView(catalog, theme, actions) { folder -> onOpenFolder(folder.source.key) }
            }
        }
    } else {
        FolderDetailView(folderID, catalog, theme, actions, layout)
    }
}
