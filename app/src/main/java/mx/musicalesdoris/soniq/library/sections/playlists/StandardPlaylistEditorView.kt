package mx.musicalesdoris.soniq.library.sections.playlists

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import mx.musicalesdoris.soniq.library.components.playlist.SoniqPlaylistArtwork
import mx.musicalesdoris.soniq.library.models.Playlist
import mx.musicalesdoris.soniq.library.services.playlistTitleLength
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun StandardPlaylistEditorView(
    name: String, onName: (String) -> Unit, details: String, onDetails: (String) -> Unit,
    playlist: Playlist?, preview: ByteArray?, loading: Boolean, error: String?, theme: PlayerTheme,
    canSave: Boolean, saving: Boolean, onChooseImage: () -> Unit, onRemoveCover: () -> Unit,
    onCancel: () -> Unit, onSave: () -> Unit
) {
    val hasCover = preview != null || playlist?.coverFileName != null
    Dialog(onDismissRequest = { if (!saving) onCancel() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().background(theme.background).windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                TextButton(enabled = !saving, onClick = onCancel) { Text("Cancelar") }
                Text(if (playlist == null) "Nueva lista" else "Editar lista", Modifier.weight(1f),
                    color = theme.primaryText, style = MaterialTheme.typography.titleMedium)
                TextButton(enabled = canSave, onClick = onSave) { Text(if (playlist == null) "Crear" else "Guardar") }
            }
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Portada de la lista", color = theme.secondaryText)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SoniqPlaylistArtwork(playlist, Modifier.size(72.dp), preview)
                    TextButton(enabled = !saving, onClick = onChooseImage) {
                        Text(if (hasCover) "Cambiar imagen" else "Añadir imagen")
                    }
                    if (hasCover) TextButton(enabled = !saving, onClick = onRemoveCover) { Text("Quitar") }
                }
                if (loading || saving) LinearProgressIndicator(Modifier.fillMaxWidth())
                OutlinedTextField(name, onName, Modifier.fillMaxWidth(), enabled = !saving, singleLine = true,
                    label = { Text("Nombre de la lista") }, supportingText = { Text("${playlistTitleLength(name)} / 60") })
                OutlinedTextField(details, onDetails, Modifier.fillMaxWidth().heightIn(min = 90.dp), enabled = !saving,
                    label = { Text("Descripción · Opcional") })
                if (error != null) Text(error, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
