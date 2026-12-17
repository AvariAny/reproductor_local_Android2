package mx.musicalesdoris.soniq.library.components.album

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import mx.musicalesdoris.soniq.platform.AppContainer
import mx.musicalesdoris.soniq.platform.storage.ArtworkFiles.Artwork

@Composable
fun EmbeddedArtworkView(
    candidates: List<String>, description: String, edge: Int = 144, retainWhileLoading: Boolean = false,
    placeholder: @Composable () -> Unit
) {
    val files = AppContainer.from(LocalContext.current).artworkFiles
    var result by remember(files, candidates, edge) {
        mutableStateOf(files.cachedArtwork(candidates, edge) ?: Artwork.Loading)
    }
    var previous by remember(files, edge) { mutableStateOf<Artwork.Available?>(null) }
    LaunchedEffect(files, candidates, edge) {
        if (result == Artwork.Loading) result = files.loadArtwork(candidates, edge)
    }

    val current = result
    if (retainWhileLoading && current != Artwork.Loading) {
        SideEffect { previous = current as? Artwork.Available }
    }
    when (current) {
        is Artwork.Available -> AlbumCoverImage(current.bitmap, description)
        Artwork.Missing, Artwork.ReadError -> placeholder()
        Artwork.Loading -> if (retainWhileLoading) previous?.let { AlbumCoverImage(it.bitmap, null) }
    }
}
