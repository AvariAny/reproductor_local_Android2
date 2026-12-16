package mx.musicalesdoris.soniq.library.components.header

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.platform.ui.LibraryIconButton
import mx.musicalesdoris.soniq.platform.ui.soniqHeaderIconEdge
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqSettingsMenu(
    theme: PlayerTheme, canImport: Boolean, canRefresh: Boolean,
    onImport: () -> Unit, onRefresh: () -> Unit, onPlayer: () -> Unit,
    folderLabel: String?, onFolder: () -> Unit, onRescan: () -> Unit, onDetach: () -> Unit,
    onShuffle: (() -> Unit)? = null, onAllowDeviceMusic: (() -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        LibraryIconButton(SoniqSymbol.Settings, "Configuración", theme, edge = soniqHeaderIconEdge, chrome = true) { expanded = true }
        DropdownMenu(expanded, { expanded = false }, containerColor = Color(0xFFF5FAFF), shape = RoundedCornerShape(15.dp)) {
            if (onShuffle != null) DropdownMenuItem({ Text("Aleatorio") }, onClick = {
                expanded = false
                onShuffle()
            })
            if (onAllowDeviceMusic != null) DropdownMenuItem({ Text(stringResource(R.string.device_music_title)) }, onClick = {
                expanded = false
                onAllowDeviceMusic()
            })
            DropdownMenuItem({ Text(stringResource(R.string.import_audio)) }, enabled = canImport, onClick = {
                expanded = false
                onImport()
            })
            DropdownMenuItem({
                Text(stringResource(if (folderLabel == null) R.string.folder_import else R.string.folder_change))
            }, enabled = canImport, onClick = {
                expanded = false
                onFolder()
            })
            if (folderLabel != null) {
                DropdownMenuItem({ Text(stringResource(R.string.folder_rescan, folderLabel)) }, enabled = canImport, onClick = {
                    expanded = false
                    onRescan()
                })
                DropdownMenuItem({ Text(stringResource(R.string.folder_detach)) }, enabled = canImport, onClick = {
                    expanded = false
                    onDetach()
                })
            }
            DropdownMenuItem({ Text(stringResource(R.string.open_player)) }, onClick = {
                expanded = false
                onPlayer()
            })
            DropdownMenuItem({ Text(stringResource(R.string.refresh_metadata)) }, enabled = canRefresh, onClick = {
                expanded = false
                onRefresh()
            })
        }
    }
}
