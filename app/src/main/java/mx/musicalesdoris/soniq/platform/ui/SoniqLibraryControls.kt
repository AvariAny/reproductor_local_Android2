package mx.musicalesdoris.soniq.platform.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.models.DurationText
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.models.formatPlaybackTime
import mx.musicalesdoris.soniq.library.models.knownDuration
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme
import mx.musicalesdoris.soniq.themes.PlayerThemeID

internal val libraryPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)

internal fun countLabel(count: Int, singular: String = "canción", plural: String = "canciones"): String =
    "$count ${if (count == 1) singular else plural}"

internal val LocalLoadingDurations = androidx.compose.runtime.compositionLocalOf { false }

@Composable
internal fun libraryDurationLabel(milliseconds: Long?) =
    if (milliseconds == null && LocalLoadingDurations.current) "Calculando…" else DurationText.minutes(milliseconds)

@Composable
internal fun collectionInfo(songs: List<Song>, format: (Long) -> String = DurationText::clock): String {
    val total = androidx.compose.runtime.remember(songs) { songs.knownDuration() }
    val duration = total?.let(format) ?: if (LocalLoadingDurations.current) "Calculando…" else "—"
    return countLabel(songs.size) + " · " + duration
}

@Composable
internal fun LibraryTitle(text: String, theme: PlayerTheme, modifier: Modifier = Modifier) {
    Text(text, modifier, color = theme.primaryText, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 30.sp)
}

@Composable
internal fun LibraryCaption(text: String, theme: PlayerTheme, modifier: Modifier = Modifier) {
    Text(text, modifier, color = theme.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
}

@Composable
internal fun LibraryEmpty(title: String, symbol: SoniqSymbol, theme: PlayerTheme, message: String? = null) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 38.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SoniqIcon(symbol, theme.accent, 32.dp)
        Text(title, color = theme.primaryText, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, textAlign = TextAlign.Center)
        if (message != null) Text(message, color = theme.secondaryText, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun LibrarySort(label: String, newestFirst: Boolean, theme: PlayerTheme, onToggle: () -> Unit) {
    val description = if (newestFirst) "Ordenar del más antiguo al más reciente" else "Ordenar del más reciente al más antiguo"
    Text("$label ${if (newestFirst) "↓" else "↑"}", Modifier.heightIn(min = 40.dp)
        .soniqClickable(role = Role.Button, focusColor = theme.accent, onClick = onToggle)
        .semantics { contentDescription = description }.padding(horizontal = 6.dp, vertical = 10.dp),
        color = theme.secondaryText, fontSize = 12.sp, fontWeight = FontWeight.Medium)
}

@Composable
internal fun LibrarySectionHeading(title: String, subtitle: String, newestFirst: Boolean, theme: PlayerTheme, onSort: () -> Unit) {
    Column(Modifier.padding(horizontal = 5.dp, vertical = 2.dp)) {
        LibraryTitle(title, theme)
        Row(Modifier.fillMaxWidth().padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            LibraryCaption(subtitle, theme, Modifier.weight(1f))
            LibrarySort("Recientes", newestFirst, theme, onSort)
        }
    }
}

@Composable
internal fun LibraryPill(
    label: String, theme: PlayerTheme, modifier: Modifier = Modifier, primary: Boolean = false,
    enabled: Boolean = true, height: Dp = 42.dp, icon: SoniqSymbol? = null, singleLine: Boolean = false, onClick: () -> Unit
) {
    val ink = if (primary) Color.White else theme.primaryText
    val background = if (primary) listOf(Color(0xFF104AE0), Color(0xFF3880F5))
        else listOf(Color.White, Color(0xFFCAD1DD), Color.White)
    val shape = RoundedCornerShape(11.dp)
    Row(modifier.heightIn(min = height).clip(shape)
        .background(Brush.verticalGradient(background.map { it.copy(alpha = if (enabled) 1f else 0.56f) }))
        .border(1.dp, theme.border.copy(alpha = if (enabled) 1f else 0.55f), shape)
        .soniqClickable(enabled = enabled, role = Role.Button, shape = shape, focusColor = theme.accent, onClick = onClick)
        .padding(horizontal = 14.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) SoniqIcon(icon, ink.copy(alpha = if (enabled) 1f else 0.54f), 15.dp)
        Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = ink.copy(alpha = if (enabled) 1f else 0.54f),
            maxLines = if (singleLine) 1 else Int.MAX_VALUE, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun LibraryIconButton(
    symbol: SoniqSymbol, label: String, theme: PlayerTheme, modifier: Modifier = Modifier,
    edge: Dp = 42.dp, chrome: Boolean = false, onClick: () -> Unit
) {
    Box(modifier.size(edge).clip(CircleShape)
        .then(if (chrome) Modifier.background(Brush.verticalGradient(listOf(Color.White, Color(0xFFBDD5EF))))
            .border(1.dp, theme.border, CircleShape) else Modifier)
        .soniqClickable(role = Role.Button, shape = CircleShape, focusColor = theme.accent, onClick = onClick)
        .semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        SoniqIcon(symbol, if (symbol == SoniqSymbol.Settings) theme.primaryText else theme.secondaryText, 18.dp)
    }
}

internal val soniqHeaderIconEdge = 47.dp

@Composable
internal fun soniqCompactLargeText(): Boolean {
    val density = LocalDensity.current
    val width = LocalWindowInfo.current.containerSize.width
    return density.fontScale >= 1.5f && with(density) { width.toDp() } < 420.dp
}

@Composable
internal fun LibraryOptions(label: String, theme: PlayerTheme, options: List<Pair<String, () -> Unit>>, chrome: Boolean = false) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        LibraryIconButton(if (chrome) SoniqSymbol.Settings else SoniqSymbol.MoreVertical, label, theme,
            edge = if (chrome) soniqHeaderIconEdge else 40.dp, chrome = chrome) { expanded = true }
        DropdownMenu(expanded, { expanded = false }, containerColor = if (theme.id == PlayerThemeID.soniq) Color(0xFFF5FAFF)
            else theme.background, shape = RoundedCornerShape(15.dp)) {
            options.forEach { (title, action) ->
                DropdownMenuItem(text = { Text(title, color = theme.primaryText) }, onClick = {
                    expanded = false
                    action()
                })
            }
        }
    }
}

@Composable
internal fun LibraryRowLabels(title: String, subtitle: String, theme: PlayerTheme, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = theme.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(subtitle, color = theme.secondaryText, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
