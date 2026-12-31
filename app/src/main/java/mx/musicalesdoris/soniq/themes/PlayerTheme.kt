package mx.musicalesdoris.soniq.themes

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class PlayerThemeID(val id: String) { neon("neon"), aurora("aurora"), soniq("soniq") }

data class PlayerTheme(
    val id: PlayerThemeID,
    val background: Color,
    val topGlow: Color,
    val bottomGlow: Color,
    val accent: Color,
    val secondaryAccent: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val surface: Color,
    val border: Color,
    val name: String,
    val description: String,
    val artwork: Artwork,
    val isOperational: Boolean = false,
    val layout: Layout = Layout.Compact,
    val artworkCornerRadius: Dp = 24.dp
) {
    enum class Artwork { Orbit, Sunset, Wave }
    enum class Layout(val artworkHorizontalInset: Dp, val artworkMaximumWidth: Dp) {
        Immersive(52.dp, 490.dp), Compact(80.dp, 360.dp)
    }

    companion object {
        val soniq = PlayerTheme(
            id = PlayerThemeID.soniq,
            background = Color(0xFFC7DBF5),
            topGlow = Color(0xFFEBF5FF),
            bottomGlow = Color(0xFFADC9F0),
            accent = Color(0xFF1252E8),
            secondaryAccent = Color(0xFF4DC7F5),
            primaryText = Color(0xFF172638),
            secondaryText = Color(0xFF63758C),
            surface = Color.White.copy(alpha = 0.66f),
            border = Color(0xFF8CADCC).copy(alpha = 0.70f),
            name = "SONIQ",
            description = "Azul claro con reproductor digital",
            artwork = Artwork.Orbit,
            isOperational = true
        )

        val neon = PlayerTheme(PlayerThemeID.neon, Color(0xFF090E26), Color(0xFF8C33E8),
            Color(0xFFFA45AD), Color(0xFFFA45AD), Color(0xFF8C33E8), Color.White,
            Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.09f), Color.White.copy(alpha = 0.12f),
            "Neón", "Rosa y violeta sobre un atardecer", Artwork.Sunset,
            isOperational = true,
            layout = Layout.Immersive, artworkCornerRadius = 28.dp)

        val aurora = PlayerTheme(PlayerThemeID.aurora, Color(0xFF061C26), Color(0xFF24B89E),
            Color(0xFF2E66C7), Color(0xFF4DE0BF), Color(0xFF458FEB), Color.White,
            Color.White.copy(alpha = 0.7f), Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.14f),
            "Aurora", "Verde y azul con estilo sereno", Artwork.Wave,
            isOperational = true, artworkCornerRadius = 36.dp)

        val all = listOf(neon, aurora, soniq)
    }
}
