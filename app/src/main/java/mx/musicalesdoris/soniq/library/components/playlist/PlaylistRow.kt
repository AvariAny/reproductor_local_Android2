package mx.musicalesdoris.soniq.library.components.playlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun PlaylistRow(
    summary: PlaylistSummary, theme: PlayerTheme, onOpen: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit
) {
    val shape = RoundedCornerShape(13.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(theme.surface), verticalAlignment = Alignment.CenterVertically) {
        SoniqPlaylistRow(summary, theme, Modifier.weight(1f)
            .soniqClickable(role = Role.Button, shape = shape, focusColor = theme.accent, onClick = onOpen))
        LibraryOptions("Opciones de ${summary.playlist.title}", theme,
            listOf("Editar lista" to onEdit, "Eliminar lista" to onDelete))
    }
}
