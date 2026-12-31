package mx.musicalesdoris.soniq.library.sections.playlists

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import java.io.IOException
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.models.Playlist
import mx.musicalesdoris.soniq.library.services.limitPlaylistTitle
import mx.musicalesdoris.soniq.library.services.playlistTitle
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun PlaylistEditorView(library: LibraryViewModel, theme: PlayerTheme, playlist: Playlist?, onFinish: () -> Unit) {
    var name by rememberSaveable(playlist?.id) { mutableStateOf(playlist?.title.orEmpty()) }
    var details by rememberSaveable(playlist?.id) { mutableStateOf(playlist?.description.orEmpty()) }
    var removed by rememberSaveable(playlist?.id) { mutableStateOf(false) }
    var selectedPhoto by rememberSaveable(playlist?.id) { mutableStateOf<String?>(null) }
    var photoRevision by rememberSaveable { mutableIntStateOf(0) }
    var preview by remember(playlist?.id) { mutableStateOf<ByteArray?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            loading = true
            selectedPhoto = uri.toString()
            photoRevision++
        }
    }
    LaunchedEffect(selectedPhoto, photoRevision) {
        val uri = selectedPhoto ?: return@LaunchedEffect
        loading = true
        error = null
        try {
            preview = library.preparePlaylistCover(Uri.parse(uri))
            removed = false
        } catch (_: IOException) {
            error = "No se pudo abrir la imagen."
        } catch (_: SecurityException) {
            error = "No se pudo acceder a la imagen."
        } finally {
            loading = false
        }
    }
    val chooseImage = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    val removeCover = {
            selectedPhoto = null
            preview = null
            removed = true
            error = null
            loading = false
        }
    val save = {
            saving = true
            error = null
            library.savePlaylist(playlist?.id, name, details, preview, removed) { success ->
                saving = false
                if (success) onFinish() else error = "No se pudo guardar la lista."
            }
        }
    val visiblePlaylist = if (removed) playlist?.copy(coverFileName = null) else playlist
    val canSave = !loading && !saving && playlistTitle(name) != null
    if (theme.id == PlayerThemeID.soniq) {
        SoniqPlaylistEditorView(name = name, onName = { name = limitPlaylistTitle(it) }, details = details, onDetails = { details = it },
            playlist = visiblePlaylist, preview = preview, loading = loading, error = error, theme = theme,
            canSave = canSave, saving = saving, onChooseImage = chooseImage, onRemoveCover = removeCover,
            onCancel = onFinish, onSave = save)
    } else {
        StandardPlaylistEditorView(name = name, onName = { name = limitPlaylistTitle(it) }, details = details, onDetails = { details = it },
            playlist = visiblePlaylist, preview = preview, loading = loading, error = error, theme = theme,
            canSave = canSave, saving = saving, onChooseImage = chooseImage, onRemoveCover = removeCover,
            onCancel = onFinish, onSave = save)
    }
}
