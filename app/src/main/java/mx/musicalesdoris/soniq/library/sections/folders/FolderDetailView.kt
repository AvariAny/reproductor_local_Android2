package mx.musicalesdoris.soniq.library.sections.folders

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.library.sections.MissingCollection
import mx.musicalesdoris.soniq.library.sections.rememberCollectionOrder

@Composable
internal fun FolderDetailView(
    id: String, catalog: CatalogSnapshot, theme: PlayerTheme, actions: LibrarySongActions,
    layout: LibraryDestinationLayout
) {
    val folder = catalog.folders.firstOrNull { it.source.key == id }
    if (folder == null) {
        layout(null) { MissingCollection(theme) }
        return
    }
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val songs = rememberCollectionOrder(folder.songs, newestFirst)
    layout(actions.collectionHeader(folder.source.label, songs)) {
        if (theme.variant(LibraryComponent.folderDetail) == ComponentVariantID.soniq) {
            SoniqFolderDetailView(folder, songs, newestFirst, catalog, theme, actions) { newestFirst = !newestFirst }
        } else {
            StandardFolderDetailView(folder, songs, newestFirst, catalog, theme, actions) { newestFirst = !newestFirst }
        }
    }
}
