package mx.musicalesdoris.soniq.library.sections.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

import mx.musicalesdoris.soniq.library.sections.CollectionHero

@Composable
internal fun SoniqFavoritesHero(songs: List<Song>, theme: PlayerTheme) {
    CollectionHero("Favoritos", "${collectionInfo(songs)} · En tu dispositivo", theme) { SoniqFavoritesCover() }
}
