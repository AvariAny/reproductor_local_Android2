package mx.musicalesdoris.soniq.library.sections.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.models.DurationText
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.sections.CollectionHero
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqFavoritesHero(songs: List<Song>, theme: PlayerTheme) {
    CollectionHero("Favoritos", "${collectionInfo(songs) { DurationText.seconds(it) }} · En tu dispositivo", theme) { SoniqFavoritesCover() }
}
