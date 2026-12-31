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
import mx.musicalesdoris.soniq.library.models.PlaylistSummary
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun PlaylistRow(
    summary: PlaylistSummary, theme: PlayerTheme, onOpen: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit
) {
    val variant = theme.id
    val shape = RoundedCornerShape(if (variant == PlayerThemeID.aurora) 22.dp else 13.dp)
    val background = if (variant == PlayerThemeID.neon) Modifier else Modifier.clip(shape).background(theme.surface)
    Row(Modifier.fillMaxWidth().then(background), verticalAlignment = Alignment.CenterVertically) {
        val row = Modifier.weight(1f).soniqClickable(role = Role.Button, shape = shape, focusColor = theme.accent, onClick = onOpen)
        when (variant) {
            PlayerThemeID.neon -> NeonPlaylistRow(summary, theme, row)
            PlayerThemeID.aurora -> AuroraPlaylistRow(summary, theme, row)
            else -> SoniqPlaylistRow(summary, theme, row)
        }
        LibraryOptions("Opciones de ${summary.playlist.title}", theme,
            listOf("Editar lista" to onEdit, "Eliminar lista" to onDelete))
    }
}
