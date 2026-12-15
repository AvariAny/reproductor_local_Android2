package mx.musicalesdoris.soniq.themes

import androidx.compose.ui.graphics.Color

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
    val border: Color
) {
    companion object {
        val soniq = PlayerTheme(
            id = PlayerThemeID.soniq,
            background = Color(0xFFC7DBF5),
            topGlow = Color(0xFFEBF5FF),
            bottomGlow = Color(0xFFADC9F0),
            accent = Color(0xFF1252E8),
            secondaryAccent = Color(0xFF4DC7F5),
            primaryText = Color(0xFF172638),
            secondaryText = Color(0xFF465B73),
            surface = Color.White.copy(alpha = 0.66f),
            border = Color(0xFF8CADD0)
        )
    }
}
