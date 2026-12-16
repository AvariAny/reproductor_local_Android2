package mx.musicalesdoris.soniq.themes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.player.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol

/** Each picker row names the theme, so the illustration is decorative. */
@Composable
internal fun ThemeArtworkView(theme: PlayerTheme, modifier: Modifier = Modifier) {
    when (theme.artwork) {
        PlayerTheme.Artwork.Orbit, PlayerTheme.Artwork.Sunset -> Image(
            painterResource(if (theme.artwork == PlayerTheme.Artwork.Orbit) R.drawable.theme_soniq_orbit
                else R.drawable.theme_neon_sunset),
            contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop
        )
        PlayerTheme.Artwork.Wave -> Box(modifier.background(
            Brush.linearGradient(listOf(theme.topGlow, theme.background, theme.bottomGlow))),
            contentAlignment = Alignment.Center) {
            SoniqIcon(SoniqSymbol.Wave, theme.primaryText.copy(alpha = 0.85f), 36.dp)
        }
    }
}
