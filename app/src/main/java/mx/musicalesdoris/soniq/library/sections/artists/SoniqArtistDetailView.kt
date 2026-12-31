package mx.musicalesdoris.soniq.library.sections.artists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.album.AlbumCard
import mx.musicalesdoris.soniq.library.components.artist.ArtistAvatar
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.library.models.ArtistSummary
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.library.sections.favorites.SoniqFavoritesActions
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqArtistDetailView(
    artist: ArtistSummary, theme: PlayerTheme, actions: LibrarySongActions,
    onAlbum: (AlbumSummary) -> Unit
) {
    val songs = artist.songs
    var newestFirst by rememberSaveable { mutableStateOf(true) }
    val albums = remember(artist, newestFirst) {
        artist.albums.sortedBy { it.songs.maxOf(Song::importedAt).let { timestamp -> if (newestFirst) -timestamp else timestamp } }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 290.dp) 2 else 1
        val albumRows = albums.chunked(columns)
        LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding, verticalArrangement = Arrangement.spacedBy(5.dp)) {
            item {
                CollectionHero(artist.name, "${countLabel(albums.size, "álbum", "álbumes")} · En tu dispositivo", theme) {
                    ArtistAvatar(artist, theme, Modifier.size(138.dp).shadow(12.dp, CircleShape), edge = 480)
                }
            }
            item {
                SoniqFavoritesActions(songs.any(Song::isAvailable), theme,
                    { actions.play(songs, null, false, artist.name) }, { actions.play(songs, null, true, artist.name) })
            }
            item { CollectionHeading("Álbumes del artista", theme) { LibrarySort("Recientes", newestFirst, theme) { newestFirst = !newestFirst } } }
            if (albums.isEmpty()) item { LibraryEmpty("Aún no hay álbumes de este artista", SoniqSymbol.Grid, theme) }
            items(albumRows, key = { "album:" + it.first().id }) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { album -> AlbumCard(album, theme, Modifier.weight(1f)) { onAlbum(album) } }
                    if (columns == 2 && row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
