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
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun ProfileAvatar(image: Bitmap?, theme: PlayerTheme, modifier: Modifier = Modifier) {
    ProfileAvatar(image?.let(ProfileAvatarState::Ready) ?: ProfileAvatarState.Missing, theme, modifier)
}

@Composable
internal fun ProfileAvatar(state: ProfileAvatarState, theme: PlayerTheme, modifier: Modifier = Modifier) {
    val description = when (state) {
        ProfileAvatarState.Resolving -> "Cargando foto de perfil"
        ProfileAvatarState.Invalid -> "Foto de perfil no disponible"
        ProfileAvatarState.Missing -> "Avatar predeterminado"
        is ProfileAvatarState.Ready -> "Foto de perfil"
    }
    Box(modifier.semantics { contentDescription = description }
        .shadow(8.dp, CircleShape).clip(CircleShape)
        .background(Brush.verticalGradient(listOf(Color.White, theme.background)))
        .border(1.dp, theme.border, CircleShape).padding(6.dp), contentAlignment = Alignment.Center) {
        when (state) {
            ProfileAvatarState.Resolving -> Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.8f), CircleShape))
            ProfileAvatarState.Missing, ProfileAvatarState.Invalid ->
                Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center) { SoniqIcon(SoniqSymbol.Person, theme.accent, 38.dp) }
            is ProfileAvatarState.Ready ->
                Image(remember(state.bitmap) { state.bitmap.asImageBitmap() }, null, Modifier.fillMaxSize().clip(CircleShape),
                    contentScale = ContentScale.Crop)
        }
    }
}
