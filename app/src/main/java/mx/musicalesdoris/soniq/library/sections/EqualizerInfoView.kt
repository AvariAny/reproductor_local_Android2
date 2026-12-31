package mx.musicalesdoris.soniq.library.sections

import androidx.compose.runtime.Composable
import mx.musicalesdoris.soniq.platform.ui.SoniqInformationSheet
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun EqualizerInfoView(theme: PlayerTheme, onClose: () -> Unit) {
    SoniqInformationSheet("Ecualizador", "Los controles de audio estarán disponibles en una próxima versión.",
        SoniqSymbol.Settings, theme, onClose)
}
