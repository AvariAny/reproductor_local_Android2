package mx.musicalesdoris.soniq.library.components.album

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import mx.musicalesdoris.soniq.platform.storage.ArtworkFiles

@Composable
fun EmbeddedArtworkView(
    candidates: List<String>, description: String, edge: Int = 144, placeholder: @Composable () -> Unit
) {
    val context = LocalContext.current
    val files = remember(context.applicationContext) { ArtworkFiles(context.applicationContext) }
    val image by produceState<ImageBitmap?>(null, files, candidates, edge) {
        value = null
        value = withContext(Dispatchers.IO) {
            candidates.firstNotNullOfOrNull { files.thumbnail(it, edge) }?.asImageBitmap()
        }
    }
    val current = image
    if (current == null) placeholder()
    else Image(current, description, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
}
