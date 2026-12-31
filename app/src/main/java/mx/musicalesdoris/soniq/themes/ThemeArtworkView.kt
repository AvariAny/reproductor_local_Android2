package mx.musicalesdoris.soniq.themes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol

@Composable
internal fun ThemeArtworkView(theme: PlayerTheme, modifier: Modifier = Modifier, artworkLabel: String? = null) {
    when (theme.artwork) {
        PlayerTheme.Artwork.Orbit, PlayerTheme.Artwork.Sunset -> Image(
            painterResource(when {
                theme.artwork == PlayerTheme.Artwork.Orbit -> R.drawable.theme_soniq_orbit
                artworkLabel == null -> R.drawable.theme_neon_sunset
                else -> R.drawable.theme_neon_sunset_preview
            }),
            contentDescription = artworkLabel, modifier = modifier, contentScale = ContentScale.Crop
        )
        PlayerTheme.Artwork.Wave -> {
            val background = modifier.background(Brush.linearGradient(listOf(theme.topGlow, theme.background, theme.bottomGlow)))
            if (artworkLabel == null) {
                Box(background, contentAlignment = Alignment.Center) {
                    SoniqIcon(SoniqSymbol.Wave, theme.primaryText.copy(alpha = 0.85f), 36.dp)
                }
            } else {
                BoxWithConstraints(background.semantics { contentDescription = artworkLabel }, contentAlignment = Alignment.Center) {
                    SoniqIcon(SoniqSymbol.Wave, theme.primaryText.copy(alpha = 0.75f), (maxWidth - 140.dp).coerceAtLeast(36.dp))
                }
            }
        }
    }
}
