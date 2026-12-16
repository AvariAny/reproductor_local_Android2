package mx.musicalesdoris.soniq.library.sections.profile

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.player.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun ProfileAvatar(image: Bitmap?, theme: PlayerTheme, modifier: Modifier = Modifier) {
    Box(modifier.semantics { contentDescription = if (image == null) "Avatar predeterminado" else "Foto de perfil" }
        .shadow(8.dp, CircleShape).clip(CircleShape)
        .background(Brush.verticalGradient(listOf(Color.White, theme.background)))
        .border(1.dp, theme.border, CircleShape).padding(6.dp), contentAlignment = Alignment.Center) {
        if (image == null) {
            Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center) { SoniqIcon(SoniqSymbol.Person, theme.accent, 38.dp) }
        } else {
            Image(remember(image) { image.asImageBitmap() }, null, Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop)
        }
    }
}
