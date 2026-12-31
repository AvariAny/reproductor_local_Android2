package mx.musicalesdoris.soniq.library.sections.profile

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.models.LibrarySection
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.StandardLibraryHeading
import mx.musicalesdoris.soniq.platform.ui.libraryDurationLabel
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun StandardProfileView(
    profile: LocalProfile, theme: PlayerTheme, catalog: LibraryQueries, onClose: () -> Unit, onEqualizer: () -> Unit,
    onEdit: (() -> Unit)?, onThemes: () -> Unit, onOpenSection: (LibrarySection) -> Unit,
    onAbout: () -> Unit, onStorage: () -> Unit, modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val size = catalog.sizeBytes?.let { Formatter.formatShortFileSize(context, it) } ?: "Tamaño sin determinar"
    Column(modifier.fillMaxWidth().background(theme.background)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onClose) { Text("Volver a la biblioteca") }
            Text("Perfil", color = theme.primaryText, style = MaterialTheme.typography.titleLarge)
        }
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileAvatar(profile.avatarState, theme, Modifier.size(96.dp))
                Text(profile.name, color = theme.primaryText, style = MaterialTheme.typography.headlineSmall)
                Text("Perfil local · En tu dispositivo", color = theme.secondaryText)
                Button(onClick = { onEdit?.invoke() }, enabled = onEdit != null) { Text("Editar perfil") }
            }
            StandardLibraryHeading("Tu biblioteca", theme)
            ProfileCount("Canciones", catalog.songs.size.toString())
            ProfileCount("Listas", catalog.playlists.size.toString())
            ProfileCount("Música", libraryDurationLabel(catalog.duration))
            HorizontalDivider(color = theme.border)
            StandardLibraryHeading("Tu espacio", theme)
            TextButton(onClick = onEqualizer) { Text("Ecualizador") }
            TextButton(onClick = onStorage) { Text("Almacenamiento") }
            TextButton(onClick = onThemes) { Text("Temas · ${theme.name}") }
            TextButton(onClick = { onOpenSection(LibrarySection.SONGS) }) { Text("Biblioteca local · $size") }
            TextButton(onClick = { onOpenSection(LibrarySection.FOLDERS) }) { Text("Carpetas de música") }
            TextButton(onClick = onAbout) { Text("Acerca de SONIQ") }
        }
    }
}

@Composable
private fun ProfileCount(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
