package mx.musicalesdoris.soniq.library.sections.profile

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import java.io.IOException
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.platform.ui.SoniqPageSheet
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun ProfileEditorView(
    store: LocalProfileStore, profile: LocalProfile, theme: PlayerTheme, onClose: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf(profile.name) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    var removed by rememberSaveable { mutableStateOf(false) }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    suspend fun prepare(uri: Uri): Bitmap? {
        loading = true
        return try {
            store.prepareAvatar(uri).also { error = null }
        } catch (_: IOException) {
            error = "No se pudo leer la imagen seleccionada."
            null
        } catch (_: SecurityException) {
            error = "Se perdió el acceso a la foto. Vuelve a seleccionarla."
            null
        } finally {
            loading = false
        }
    }

    LaunchedEffect(Unit) {
        val uri = selected ?: return@LaunchedEffect
        if (preview == null && !removed) {
            val restored = prepare(Uri.parse(uri))
            if (restored == null) selected = null
            else preview = restored
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            prepare(uri)?.let {
                preview = it
                selected = uri.toString()
                removed = false
            }
        }
    }
    val busy = loading || saving
    val avatar = if (removed) null else preview ?: profile.avatar
    SoniqPageSheet("Editar perfil", theme, onClose, closeLabel = "Cancelar", canClose = !saving, action = {
        TextButton(onClick = {
            saving = true
            scope.launch {
                try {
                    val square = preview
                    val edit = when {
                        square != null -> ProfileAvatarEdit.Replace(square)
                        removed -> ProfileAvatarEdit.Remove
                        else -> ProfileAvatarEdit.Keep
                    }
                    if (edit == ProfileAvatarEdit.Keep) store.saveName(name) else store.saveAvatar(name, edit)
                    onClose()
                } catch (_: IOException) {
                    error = "No se pudo guardar el perfil. Vuelve a intentarlo."
                } finally {
                    saving = false
                }
            }
        }, enabled = !busy && name.isNotBlank() && (selected == null || preview != null || removed)) {
            Text(if (saving) "Guardando…" else "Guardar")
        }
    }) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileAvatar(avatar, theme, Modifier.size(104.dp))
            TextButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                enabled = !busy) {
                Text(if (avatar == null) "Elegir foto" else "Cambiar foto")
            }
            if (avatar != null || selected != null) TextButton(onClick = {
                removed = true
                preview = null
                selected = null
                error = null
            }, enabled = !busy) { Text("Quitar foto") }
            if (loading) CircularProgressIndicator(Modifier.size(24.dp))
            OutlinedTextField(name, { name = limitProfileName(it) }, Modifier.fillMaxWidth(),
                label = { Text("Nombre de perfil") }, singleLine = true, enabled = !saving,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words))
            error?.let {
                Text(it, Modifier.align(Alignment.Start).semantics { liveRegion = LiveRegionMode.Polite },
                    color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
