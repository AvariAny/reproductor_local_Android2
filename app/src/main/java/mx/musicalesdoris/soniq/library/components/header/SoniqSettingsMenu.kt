package mx.musicalesdoris.soniq.library.components.header

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

@Composable
internal fun SoniqSettingsMenu(
    theme: PlayerTheme, canImport: Boolean,
    onPlayer: () -> Unit, onThemes: () -> Unit,
    onImport: () -> Unit, onProfile: () -> Unit, onEqualizer: () -> Unit
) {
    if (theme.id != PlayerThemeID.soniq) {
        LibraryHeaderMenu("Opciones de la biblioteca", theme, menuMinWidth = 240.dp) { select ->
            SettingsOption("Reproductor", SoniqSymbol.Play, theme) { select(onPlayer) }
            SettingsOption("Perfil", SoniqSymbol.Person, theme) { select(onProfile) }
            SettingsOption("Temas", SoniqSymbol.Palette, theme) { select(onThemes) }
            SettingsOption("Importar canciones", SoniqSymbol.Import, theme, canImport) { select(onImport) }
        }
        return
    }
    LibraryHeaderMenu("Configuración", theme, menuMinWidth = 240.dp) { select ->
        Text("CONFIGURACIÓN", Modifier.padding(start = 14.dp, top = 5.dp, bottom = 5.dp).semantics { heading() },
            color = theme.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 11.sp, letterSpacing = 0.9.sp)
        SettingsOption("Perfil", SoniqSymbol.Person, theme) { select(onProfile) }
        SettingsDivider(theme)
        SettingsOption("Ecualizador", SoniqSymbol.Settings, theme) { select(onEqualizer) }
        SettingsDivider(theme)
        SettingsOption(stringResource(R.string.import_audio), SoniqSymbol.Import, theme, canImport) { select(onImport) }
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
        val background = if (theme.id == PlayerThemeID.soniq) {
            Modifier.background(Brush.verticalGradient(listOf(Color.White, Color(0xFFDFEEFF), Color(0xFFBFD6F2))), shape)
        } else Modifier.background(theme.surface, shape)
        Box(Modifier.size(32.dp).then(background).border(1.dp, theme.border, shape), contentAlignment = Alignment.Center) {
            SoniqIcon(symbol, if (enabled) theme.accent else theme.secondaryText, 18.dp)
        }
    })
}
