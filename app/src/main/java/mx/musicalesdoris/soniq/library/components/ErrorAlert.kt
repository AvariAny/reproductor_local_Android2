package mx.musicalesdoris.soniq.library.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable

/** Only the explicit action acknowledges a notice. Back never closes the underlying destination. */
@Composable
internal fun ErrorAlert(message: String, dismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        confirmButton = { TextButton(onClick = dismiss) { Text("Aceptar") } },
        text = { Text(message) }
    )
}
