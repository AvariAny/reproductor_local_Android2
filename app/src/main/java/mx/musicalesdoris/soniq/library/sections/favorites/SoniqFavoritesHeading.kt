package mx.musicalesdoris.soniq.library.sections.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

import mx.musicalesdoris.soniq.library.sections.CollectionHeading

@Composable
internal fun SoniqFavoritesHeading(newestFirst: Boolean, theme: PlayerTheme, onSort: () -> Unit) {
    CollectionHeading("Tus canciones", theme) { LibrarySort("Añadidas", newestFirst, theme, onSort) }
}
