package mx.musicalesdoris.soniq.library.sections.albums

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.album.SoniqAlbumArtwork
import mx.musicalesdoris.soniq.library.models.AlbumSummary
import mx.musicalesdoris.soniq.library.models.DurationText
import mx.musicalesdoris.soniq.library.models.Song
import mx.musicalesdoris.soniq.library.models.knownDuration
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.library.sections.*
import mx.musicalesdoris.soniq.library.sections.favorites.SoniqFavoritesActions
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqAlbumDetailView(album: AlbumSummary, songs: List<Song>, catalog: LibraryQueries, theme: PlayerTheme, actions: LibrarySongActions) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = libraryPadding, verticalArrangement = Arrangement.spacedBy(3.dp)) {
        item {
            SoniqAlbumHeader(album, songs, theme)
        }
        item {
            SoniqFavoritesActions(songs.any(Song::isAvailable), theme,
                { actions.play(songs, null, false, album.title) }, { actions.play(songs, null, true, album.title) })
        }
        item { CollectionHeading("Canciones del álbum", theme) }
        collectionSongs(songs, album.title, catalog, theme, actions)
    }
}

@Composable
private fun SoniqAlbumHeader(album: AlbumSummary, songs: List<Song>, theme: PlayerTheme) {
    val titleStyle = LocalTextStyle.current.copy(
        fontWeight = FontWeight.Bold, fontSize = 29.sp, lineHeight = 33.sp, textAlign = TextAlign.Center
    )
    Column(
        Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SoniqAlbumArtwork(album, Modifier.size(174.dp).shadow(12.dp, RoundedCornerShape(6.dp)))
        Spacer(Modifier.height(20.dp))
        SoniqTwoLineTitle(album.title, theme.primaryText, titleStyle)
        Spacer(Modifier.height(5.dp))
        if (!album.artist.isNullOrBlank()) {
            Text(
                album.artist, Modifier.fillMaxWidth(), color = theme.secondaryText,
                fontSize = 13.sp, lineHeight = 16.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(5.dp))
        }
        Text(
            collectionInfo(songs) { DurationText.seconds(it) },
            Modifier.fillMaxWidth(), color = theme.secondaryText, fontFamily = FontFamily.Monospace,
            fontSize = 11.sp, lineHeight = 14.sp, textAlign = TextAlign.Center
        )
    }
}
