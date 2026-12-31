package mx.musicalesdoris.soniq.library.sections.profile

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import mx.musicalesdoris.soniq.library.components.header.soniqHeaderHeight
import mx.musicalesdoris.soniq.library.components.header.soniqHeaderPadding
import mx.musicalesdoris.soniq.library.models.LibrarySection
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.ui.LibraryIconButton
import mx.musicalesdoris.soniq.platform.ui.libraryDurationLabel
import mx.musicalesdoris.soniq.platform.ui.soniqClickable
import mx.musicalesdoris.soniq.platform.ui.soniqCompactLargeText
import mx.musicalesdoris.soniq.platform.ui.soniqHeaderIconEdge
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqProfileView(
    profile: LocalProfile, theme: PlayerTheme, catalog: LibraryQueries, onClose: () -> Unit,
    onEdit: (() -> Unit)?, onThemes: () -> Unit, onOpenSection: (LibrarySection) -> Unit,
    onAbout: () -> Unit, onStorage: () -> Unit, modifier: Modifier = Modifier
) {
    val compactText = soniqCompactLargeText()
    val chrome = Brush.verticalGradient(listOf(Color.White, Color(0xFFC1DEFA)))
    val numbers = NumberFormat.getIntegerInstance()
    val size = catalog.sizeBytes?.let { Formatter.formatShortFileSize(LocalContext.current, it) }
    val librarySize = if (size == null) "Tamaño sin determinar" else "$size en este dispositivo"
    Column(modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(theme.topGlow, theme.background, theme.bottomGlow)))) {
        Row(Modifier.fillMaxWidth().height(soniqHeaderHeight).padding(soniqHeaderPadding),
            verticalAlignment = Alignment.CenterVertically) {
            LibraryIconButton(SoniqSymbol.Left, "Volver a la biblioteca", theme, edge = soniqHeaderIconEdge,
                chrome = true, onClick = onClose)
            Text("Perfil", Modifier.weight(1f).semantics { heading() }, textAlign = TextAlign.Center,
                color = theme.primaryText, fontWeight = FontWeight.Bold, fontSize = 25.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.width(soniqHeaderIconEdge))
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.widthIn(max = 520.dp).fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = if (compactText) 14.dp else 25.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                ProfileAvatar(profile.avatarState, theme, Modifier.size(if (compactText) 96.dp else 112.dp))
                Text(profile.name, Modifier.padding(top = 12.dp).semantics { heading() }, color = theme.primaryText,
                    fontSize = 27.sp, lineHeight = 31.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text("Perfil local · En tu dispositivo", Modifier.padding(top = 3.dp), color = theme.secondaryText,
                    fontSize = 12.sp, lineHeight = if (compactText) 16.sp else 24.sp, textAlign = TextAlign.Center)
                val button = RoundedCornerShape(13.dp)
                Box(Modifier.padding(top = 15.dp).widthIn(max = 210.dp).fillMaxWidth().heightIn(min = 48.dp)
                    .shadow(5.dp, button).clip(button)
                    .background(Brush.verticalGradient(listOf(theme.accent, Color(0xFF236BDA))))
                    .soniqClickable(enabled = onEdit != null, role = Role.Button, focusColor = Color.White) { onEdit?.invoke() }
                    .padding(horizontal = 10.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                    Text("Editar perfil", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        lineHeight = if (compactText) 18.sp else 24.sp)
                }
                val statistics = listOf(
                    numbers.format(catalog.songs.size) to "canciones",
                    numbers.format(catalog.playlists.size) to "listas",
                    libraryDurationLabel(catalog.duration) to "de música"
                )
                BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 24.dp)) {
                    val minimumCard = 85.dp * LocalDensity.current.fontScale
                    if (maxWidth >= minimumCard * statistics.size + 18.dp) {
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            statistics.forEach { (value, label) ->
                                ProfileStat(value, label, theme, chrome, Modifier.weight(1f))
                            }
                        }
                    } else {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            statistics.forEach { (value, label) ->
                                ProfileStat(value, label, theme, chrome, Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
                Text("Tu espacio", Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 11.dp).semantics { heading() },
                    color = theme.primaryText, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                val card = RoundedCornerShape(14.dp)
                Column(Modifier.fillMaxWidth().clip(card).background(Color.White.copy(alpha = 0.75f)).border(1.dp, theme.border, card)) {
                    ProfileRow("Almacenamiento", null, SoniqSymbol.Folder, theme, onStorage)
            ProfileDivider(theme)
            ProfileRow("Temas", theme.name, SoniqSymbol.Palette, theme, onThemes)
                    ProfileDivider(theme)
                    ProfileRow("Biblioteca local", librarySize, SoniqSymbol.Wave, theme) { onOpenSection(LibrarySection.SONGS) }
                    ProfileDivider(theme)
                    ProfileRow("Carpetas de música", numbers.format(catalog.folders.size), SoniqSymbol.Folder, theme) {
                        onOpenSection(LibrarySection.FOLDERS)
                    }
                    ProfileDivider(theme)
                    ProfileRow("Álbumes", numbers.format(catalog.albums.size), SoniqSymbol.Note, theme) { onOpenSection(LibrarySection.ALBUMS) }
                    ProfileDivider(theme)
                    ProfileRow("Artistas", numbers.format(catalog.artists.size), SoniqSymbol.Person, theme) { onOpenSection(LibrarySection.ARTISTS) }
                    ProfileDivider(theme)
                    ProfileRow("Géneros", numbers.format(catalog.genres.size), SoniqSymbol.Grid, theme) { onOpenSection(LibrarySection.GENRES) }
                }
                Box(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    ProfileRow("Acerca de SONIQ", null, SoniqSymbol.Info, theme, onAbout)
                }
            }
        }
    }
}

@Composable
private fun ProfileStat(value: String, label: String, theme: PlayerTheme, chrome: Brush, modifier: Modifier) {
    val shape = RoundedCornerShape(12.dp)
    Column(modifier.heightIn(min = 72.dp).semantics(mergeDescendants = true) {}
        .background(chrome, shape).border(1.dp, theme.border, shape).padding(horizontal = 5.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(value, color = theme.primaryText, fontWeight = FontWeight.Bold, fontSize = 21.sp, textAlign = TextAlign.Center)
        Text(label, color = theme.secondaryText, fontSize = 11.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ProfileDivider(theme: PlayerTheme) {
    Box(Modifier.fillMaxWidth().padding(start = 46.dp).height(1.dp).background(theme.border.copy(alpha = 0.55f)))
}

@Composable
private fun ProfileRow(title: String, subtitle: String?, symbol: SoniqSymbol, theme: PlayerTheme, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 61.dp)
        .soniqClickable(role = Role.Button, focusColor = theme.accent, onClick = onClick)
        .padding(horizontal = 15.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(27.dp), contentAlignment = Alignment.Center) { SoniqIcon(symbol, theme.accent, 19.dp) }
        Column(Modifier.weight(1f)) {
            Text(title, color = theme.primaryText, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) Text(subtitle, color = theme.secondaryText, fontSize = 12.sp)
        }
        SoniqIcon(SoniqSymbol.Right, theme.accent, 13.dp)
    }
}
