package mx.musicalesdoris.soniq.library.sections.playlists

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.playlist.PlaylistCoverImage
import mx.musicalesdoris.soniq.library.models.Playlist
import mx.musicalesdoris.soniq.library.services.PLAYLIST_TITLE_LIMIT
import mx.musicalesdoris.soniq.library.services.playlistTitleLength
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqPlaylistEditorView(
    name: String, onName: (String) -> Unit, details: String, onDetails: (String) -> Unit,
    playlist: Playlist?, preview: ByteArray?, loading: Boolean, error: String?, theme: PlayerTheme,
    canSave: Boolean, saving: Boolean, onChooseImage: () -> Unit, onRemoveCover: () -> Unit,
    onCancel: () -> Unit, onSave: () -> Unit
) {
    val hasCover = preview != null || playlist?.coverFileName != null
    Dialog(onDismissRequest = { if (!saving) onCancel() },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).imePadding().padding(top = 22.dp)
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
            .background(Brush.verticalGradient(listOf(theme.topGlow, theme.background, theme.bottomGlow)))
            .padding(horizontal = 20.dp)) {
            Box(Modifier.align(Alignment.CenterHorizontally).padding(top = 6.dp, bottom = 12.dp)
                .width(58.dp).height(4.dp).background(theme.border, CircleShape))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    LibraryTitle(if (playlist == null) "Nueva lista" else "Editar lista", theme, Modifier.weight(1f))
                    if (!saving) LibraryIconButton(SoniqSymbol.Close, "Cerrar", theme, edge = 40.dp, chrome = true, onClick = onCancel)
                }
                Text("Un lugar para las canciones que quieres guardar.", color = theme.secondaryText, fontSize = 12.sp)
                Row(Modifier.padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    val shape = RoundedCornerShape(13.dp)
                    Box(Modifier.size(86.dp).clip(shape)
                        .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFD3E7F6))))
                        .border(1.dp, Color.White, shape), contentAlignment = Alignment.Center) {
                        PlaylistCoverImage(preview, playlist?.coverFileName, "Portada de la lista") {
                            SoniqIcon(SoniqSymbol.Photo, Color(0xFF8AA9C4), 34.dp)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Portada de la lista", color = theme.primaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (hasCover) "Cambiar imagen" else "Añadir imagen",
                            Modifier.soniqClickable(enabled = !loading && !saving, role = Role.Button,
                                focusColor = theme.accent, onClick = onChooseImage).padding(vertical = 6.dp),
                            color = theme.accent, fontSize = 13.sp, textDecoration = TextDecoration.Underline)
                        if (hasCover) {
                            Text("Quitar portada", Modifier.soniqClickable(enabled = !saving, role = Role.Button,
                                focusColor = theme.accent, onClick = onRemoveCover).padding(vertical = 7.dp),
                                color = theme.accent, fontSize = 12.sp)
                        } else {
                            Text(if (loading) "Cargando imagen…" else "Opcional · Puedes cambiarla después",
                                color = theme.secondaryText, fontSize = 11.sp)
                        }
                    }
                }
                Text("Nombre de la lista", color = theme.primaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                PlaylistField(name, onName, "Nombre de la lista", "Ej. Órbita nocturna", theme, singleLine = true)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    LibraryCaption("Obligatorio", theme)
                    LibraryCaption("${playlistTitleLength(name)} / $PLAYLIST_TITLE_LIMIT", theme)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Descripción", color = theme.primaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    LibraryCaption("Opcional", theme)
                }
                PlaylistField(details, onDetails, "Descripción", "¿Qué te gustaría escuchar aquí?", theme, singleLine = false)
                Text(error ?: "Se guardará en tu dispositivo.\nPodrás añadir canciones después.",
                    color = if (error == null) theme.secondaryText else Color(0xFF9A243A), fontSize = 12.sp)
            }
            Row(Modifier.fillMaxWidth().padding(top = 13.dp, bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LibraryPill("Cancelar", theme, Modifier.weight(1f), height = 44.dp, enabled = !saving, onClick = onCancel)
                LibraryPill(if (saving) "Guardando…" else if (playlist == null) "Crear lista" else "Guardar",
                    theme, Modifier.weight(1f), height = 44.dp, enabled = canSave, onClick = onSave)
            }
        }
    }
}

@Composable
private fun PlaylistField(
    value: String, onChange: (String) -> Unit, label: String, hint: String, theme: PlayerTheme, singleLine: Boolean
) {
    val shape = RoundedCornerShape(11.dp)
    val minimum = if (singleLine) 46.dp else 78.dp
    val enlarged = LocalDensity.current.fontScale >= 1.3f
    val fieldHeight = if (enlarged) {
        Modifier.heightIn(min = minimum, max = if (singleLine) 76.dp else 128.dp)
    } else Modifier.height(minimum)
    BasicTextField(value, onChange, modifier = Modifier.fillMaxWidth()
        .semantics { contentDescription = label }
        .then(fieldHeight)
        .background(Color.White.copy(alpha = 0.84f), shape).border(1.dp, theme.border, shape),
        singleLine = singleLine, textStyle = TextStyle(color = theme.primaryText, fontSize = 14.sp),
        decorationBox = { field ->
            Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart) {
                if (value.isEmpty()) Text(hint, Modifier.clearAndSetSemantics {}, color = theme.secondaryText, fontSize = 14.sp)
                field()
            }
        })
}
