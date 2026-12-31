package mx.musicalesdoris.soniq.library.sections

import android.text.format.Formatter
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.library.components.ErrorAlert
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.services.LibraryStorage
import mx.musicalesdoris.soniq.library.services.attemptDocument
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.platform.ui.SoniqPageSheet
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun LibraryStorageView(catalog: LibraryQueries, theme: PlayerTheme, onClose: () -> Unit) {
    val context = LocalContext.current
    var revision by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var inspectionFailed by remember { mutableStateOf(false) }
    val report by produceState<LibraryStorage?>(null, revision, catalog) {
        value = attemptDocument { LibraryStorage.inspect(context) }
        inspectionFailed = value == null
        if (inspectionFailed) message = "No se pudo calcular el almacenamiento."
    }
    fun bytes(value: Long) = Formatter.formatShortFileSize(context, value)
    SoniqPageSheet("Almacenamiento", theme, onClose) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Audio vinculado · " + (catalog.sizeBytes?.let(::bytes) ?: "Sin determinar"))
            val current = report
            if (inspectionFailed) {
                TextButton(onClick = { inspectionFailed = false; revision++ }) { Text("Reintentar cálculo") }
            } else if (current == null) Text("Calculando…") else {
                Text("Catálogo, listas y letras · " + bytes(current.database))
                Text("Letras dentro de Room · " + bytes(current.lyrics))
                Text("Portadas · " + bytes(current.artwork))
                Text("Canciones · " + bytes(current.songs) + "  ·  Listas · " + bytes(current.lists))
                Text("Recuperable · " + bytes(current.unused))
                TextButton(enabled = current.unused > 0 && !busy, onClick = {
                    busy = true
                    scope.launch {
                        try {
                            val result = attemptDocument { AppContainer.from(context).library.artworkUsage(clean = true) }
                            message = when {
                                result == null -> "No se pudieron revisar las portadas."
                                result.unused > 0 -> "Algunas portadas no se pudieron eliminar."
                                else -> "Espacio recuperado · " + bytes(result.reclaimed)
                            }
                            revision++
                        } finally { busy = false }
                    }
                }) { Text("Eliminar portadas sin uso") }
                Text("Avatar · " + bytes(current.avatar))
                Text("Preferencias y sesión · " + bytes(current.preferences))
                Text("Perfil y otros archivos privados · " + bytes(current.other))
                Text("Total privado medido · " + bytes(current.database + current.artwork + current.other))
                Text("Caché de imágenes en memoria · " + bytes(current.memory))
                TextButton(onClick = {
                    AppContainer.from(context).artworkFiles.memory.clear()
                    revision++
                }) { Text("Vaciar caché de imágenes") }
                Text("Las portadas en uso y los archivos de música se conservan.")
            }
        }
    }
    message?.let { ErrorAlert(it) { message = null } }
}
