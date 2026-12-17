package mx.musicalesdoris.soniq.library.components.album

import androidx.compose.runtime.Composable
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.remember

@Composable
internal fun AlbumCoverImage(image: Bitmap, description: String?) {
    val bitmap = remember(image) { image.asImageBitmap() }
    Image(bitmap, description, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
}
