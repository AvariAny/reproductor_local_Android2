package mx.musicalesdoris.soniq.library.components.header

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.platform.ui.LibraryIconButton
import mx.musicalesdoris.soniq.platform.ui.soniqHeaderIconEdge
import mx.musicalesdoris.soniq.player.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqSettingsMenu(
    theme: PlayerTheme, canImport: Boolean, canRefresh: Boolean,
    onImport: () -> Unit, onRefresh: () -> Unit, onPlayer: () -> Unit,
    folderLabel: String?, onFolder: () -> Unit, onRescan: () -> Unit, onDetach: () -> Unit,
    onShuffle: (() -> Unit)? = null, onAllowDeviceMusic: (() -> Unit)? = null,
    onProfile: () -> Unit, onEqualizer: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    fun run(action: () -> Unit) {
        expanded = false
        action()
    }
    Box {
        LibraryIconButton(SoniqSymbol.Settings, "Configuración", theme, edge = soniqHeaderIconEdge, chrome = true) {
            expanded = true
        }
        DropdownMenu(expanded, { expanded = false }, modifier = Modifier.widthIn(min = 240.dp),
            containerColor = Color(0xFFF5FAFF), shape = RoundedCornerShape(15.dp)) {
            Text("CONFIGURACIÓN", Modifier.padding(start = 14.dp, top = 5.dp, bottom = 5.dp).semantics { heading() },
                color = theme.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 11.sp, letterSpacing = 0.9.sp)
            SettingsOption("Perfil", SoniqSymbol.Person, theme) { run(onProfile) }
            SettingsDivider(theme)
            SettingsOption("Ecualizador", SoniqSymbol.Settings, theme) { run(onEqualizer) }
            SettingsDivider(theme)
            SettingsOption(stringResource(R.string.import_audio), SoniqSymbol.Import, theme, canImport) { run(onImport) }
            SettingsOption(stringResource(if (folderLabel == null) R.string.folder_import else R.string.folder_change),
                SoniqSymbol.Folder, theme, canImport) { run(onFolder) }
            if (folderLabel != null) {
                SettingsOption(stringResource(R.string.folder_rescan, folderLabel), SoniqSymbol.Repeat, theme, canImport) {
                    run(onRescan)
                }
                SettingsOption(stringResource(R.string.folder_detach), SoniqSymbol.Close, theme, canImport) { run(onDetach) }
            }
            if (onAllowDeviceMusic != null) {
                SettingsOption(stringResource(R.string.device_music_title), SoniqSymbol.Wave, theme) { run(onAllowDeviceMusic) }
            }
            SettingsDivider(theme)
            if (onShuffle != null) SettingsOption("Aleatorio", SoniqSymbol.Shuffle, theme) { run(onShuffle) }
            SettingsOption(stringResource(R.string.open_player), SoniqSymbol.Play, theme) { run(onPlayer) }
            SettingsOption(stringResource(R.string.refresh_metadata), SoniqSymbol.Repeat, theme, canRefresh) { run(onRefresh) }
        }
    }
}

@Composable
private fun SettingsDivider(theme: PlayerTheme) {
    HorizontalDivider(Modifier.padding(horizontal = 8.dp), color = theme.border.copy(alpha = 0.65f))
}

@Composable
private fun SettingsOption(
    title: String, symbol: SoniqSymbol, theme: PlayerTheme, enabled: Boolean = true, onClick: () -> Unit
) {
    DropdownMenuItem(text = {
        Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }, enabled = enabled, onClick = onClick, leadingIcon = {
        val shape = RoundedCornerShape(9.dp)
        Box(Modifier.size(32.dp).background(Brush.verticalGradient(listOf(Color.White, Color(0xFFDFEEFF), Color(0xFFBFD6F2))),
            shape).border(1.dp, theme.border, shape), contentAlignment = Alignment.Center) {
            SoniqIcon(symbol, if (enabled) theme.accent else theme.secondaryText, 18.dp)
        }
    })
}
