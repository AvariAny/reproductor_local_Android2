package mx.musicalesdoris.soniq.library.components.playlist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import mx.musicalesdoris.soniq.library.*
import mx.musicalesdoris.soniq.library.components.album.EmbeddedArtworkView
import mx.musicalesdoris.soniq.platform.ui.*
import mx.musicalesdoris.soniq.themes.PlayerTheme

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun PlaylistCoverImage(data: ByteArray?, fileName: String?, label: String, placeholder: @Composable () -> Unit) {
    if (data == null) {
        EmbeddedArtworkView(listOfNotNull(fileName), label, edge = 720, placeholder = placeholder)
    } else {
        val image by produceState<ImageBitmap?>(null, data) {
            value = withContext(Dispatchers.IO) { BitmapFactory.decodeByteArray(data, 0, data.size)?.asImageBitmap() }
        }
        image?.let { Image(it, label, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) } ?: placeholder()
    }
}
