package mx.musicalesdoris.soniq.library.components.album

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.library.persistence.ArtworkStore.Artwork

@Composable
fun EmbeddedArtworkView(
    candidates: List<String>, description: String, edge: Int = 144, placeholderWhileLoading: Boolean = false,
    placeholder: @Composable () -> Unit
) {
    val files = AppContainer.from(LocalContext.current).artworkFiles
    var result by remember(files, candidates, edge) {
        mutableStateOf(files.cachedArtwork(candidates, edge) ?: Artwork.Loading)
    }
    LaunchedEffect(files, candidates, edge) {
        if (result == Artwork.Loading) result = files.loadArtwork(candidates, edge)
    }

    when (val current = result) {
        is Artwork.Available -> AlbumCoverImage(current.bitmap, description)
        Artwork.Missing, Artwork.ReadError -> placeholder()
        // The last loaded bitmap can belong to a different track. Only use this request's result.
        Artwork.Loading -> if (placeholderWhileLoading) placeholder()
    }
}
