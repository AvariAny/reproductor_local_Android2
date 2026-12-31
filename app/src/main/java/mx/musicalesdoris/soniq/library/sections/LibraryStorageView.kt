package mx.musicalesdoris.soniq.library.sections

import android.text.format.Formatter
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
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
    var cleaning by remember { mutableStateOf(false) }
    var measuring by remember { mutableStateOf(true) }
    var confirmation by remember { mutableStateOf<LibraryStorage?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var inspectionFailed by remember { mutableStateOf(false) }
    val report by produceState<LibraryStorage?>(null, revision, catalog) {
        measuring = true
        try {
            value = attemptDocument { LibraryStorage.inspect(context) }
            inspectionFailed = value == null
            if (inspectionFailed && message == null) message = "No se pudo calcular el almacenamiento."
        } finally {
            measuring = false
        }
    }
    fun bytes(value: Long) = Formatter.formatShortFileSize(context, value)
    SoniqPageSheet(
        "Almacenamiento", theme, onClose, canClose = !cleaning,
        action = {
            TextButton(enabled = !measuring && !cleaning, onClick = { revision++ }) { Text("Actualizar") }
        }
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Audio vinculado · " + (catalog.sizeBytes?.let(::bytes) ?: "Sin determinar"))
            val current = report
            if (inspectionFailed) {
                TextButton(enabled = !cleaning, onClick = { inspectionFailed = false; revision++ }) { Text("Reintentar cálculo") }
            } else if (current == null || measuring) Text("Calculando…") else {
                Text("Catálogo, listas y letras · " + bytes(current.database))
                Text("Letras dentro de Room · " + bytes(current.lyrics))
                Text("Portadas · " + bytes(current.artwork))
                Text("Canciones · " + bytes(current.songs) + "  ·  Listas · " + bytes(current.lists))
                Text("Recuperable · " + bytes(current.unused))
                TextButton(
                    enabled = current.unusedCovers.isNotEmpty() && !cleaning,
                    onClick = { confirmation = current }
                ) { Text("Eliminar portadas sin uso") }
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
    confirmation?.let { confirmed ->
        AlertDialog(
            onDismissRequest = { confirmation = null },
            title = { Text("¿Eliminar las portadas sin uso?") },
            text = {
                Text("Espacio recuperable · " + bytes(confirmed.unused) +
                    ". Solo se eliminarán las portadas de la app que sigan sin uso.")
            },
            dismissButton = { TextButton(onClick = { confirmation = null }) { Text("Cancelar") } },
            confirmButton = {
                TextButton(enabled = !cleaning && !measuring, onClick = {
                    confirmation = null
                    cleaning = true
                    message = null
                    scope.launch {
                        try {
                            val result = attemptDocument {
                                AppContainer.from(context).library.artworkUsage(confirmed.unusedCovers)
                            }
                            message = when {
                                result == null -> "No se pudieron revisar las portadas."
                                result.deletionFailed -> "Algunas portadas no se pudieron eliminar."
                                else -> "Espacio recuperado · " + bytes(result.reclaimed)
                            }
                        } finally {
                            // Disable another cleanup until the refreshed report is available.
                            measuring = true
                            revision++
                            cleaning = false
                        }
                    }
                }) { Text("Eliminar portadas sin uso", color = MaterialTheme.colorScheme.error) }
            }
        )
    }
    if (confirmation == null) message?.let { ErrorAlert(it) { message = null } }
}
