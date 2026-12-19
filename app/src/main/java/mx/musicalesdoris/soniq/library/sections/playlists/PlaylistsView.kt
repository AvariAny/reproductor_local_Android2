package mx.musicalesdoris.soniq.library.sections.playlists

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.LibraryViewModel
import mx.musicalesdoris.soniq.library.components.header.LibraryHeaderOptions
import mx.musicalesdoris.soniq.library.sections.LibraryDestinationLayout
import mx.musicalesdoris.soniq.library.sections.LibrarySongActions
import mx.musicalesdoris.soniq.library.sections.MissingCollection
import mx.musicalesdoris.soniq.themes.ComponentVariantID
import mx.musicalesdoris.soniq.themes.LibraryComponent
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun PlaylistsView(
    id: String?, catalog: CatalogSnapshot, library: LibraryViewModel, theme: PlayerTheme,
    actions: LibrarySongActions, onOpen: (String) -> Unit, layout: LibraryDestinationLayout
) {
    var creating by rememberSaveable { mutableStateOf(false) }
    var editorID by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteID by rememberSaveable { mutableStateOf<String?>(null) }
    var showingSongPicker by rememberSaveable { mutableStateOf(false) }

    if (id == null) {
        layout(null) {
            if (theme.variant(LibraryComponent.playlistsView) == ComponentVariantID.soniq) {
                SoniqPlaylistsView(catalog, theme, { onOpen(it.id) }, { creating = true },
                    { editorID = it.id }, { deleteID = it.id })
            } else {
                StandardPlaylistsView(catalog, theme, { onOpen(it.id) }, { creating = true },
                    { editorID = it.id }, { deleteID = it.id })
            }
        }
    } else {
        val summary = catalog.playlists.firstOrNull { it.playlist.id == id }
        if (summary == null) {
            layout(null) { MissingCollection(theme) }
        } else {
            val options = LibraryHeaderOptions("Opciones de la lista", listOf(
                "Editar lista" to { editorID = id },
                "Agregar canciones" to { showingSongPicker = true }
            ))
            layout(options) {
                PlaylistDetailView(summary, catalog, library, actions, theme, showingSongPicker,
                    { showingSongPicker = true }, { showingSongPicker = false })
            }
        }
    }

    val edited = catalog.playlists.firstOrNull { it.playlist.id == editorID }?.playlist
    if (creating || edited != null) {
        PlaylistEditorView(library, theme, edited) {
            creating = false
            editorID = null
        }
    }
    val toDelete = catalog.playlists.firstOrNull { it.playlist.id == deleteID }?.playlist
    if (toDelete != null) {
        AlertDialog(onDismissRequest = { deleteID = null }, title = { Text("Eliminar lista") },
            text = { Text("¿Eliminar «${toDelete.title}»? Las canciones se conservarán en tu biblioteca.") },
            confirmButton = {
                TextButton(onClick = { library.deletePlaylist(toDelete.id); deleteID = null }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { deleteID = null }) { Text("Cancelar") } })
    }
}
