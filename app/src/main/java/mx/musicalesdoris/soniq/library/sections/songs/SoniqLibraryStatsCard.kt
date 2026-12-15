package mx.musicalesdoris.soniq.library.sections.songs

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.library.CatalogSnapshot
import mx.musicalesdoris.soniq.library.formatPlaybackTime
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
fun SoniqLibraryStatsCard(catalog: CatalogSnapshot, theme: PlayerTheme) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        Modifier.fillMaxWidth().background(Color(0xFF19293D), shape)
            .border(1.dp, theme.border, shape).padding(horizontal = 16.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(pluralStringResource(R.plurals.song_count, catalog.songs.size, catalog.songs.size), Modifier.weight(1f),
            color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp)
        if (catalog.songs.isNotEmpty()) {
            Column(horizontalAlignment = Alignment.End) {
                val size = catalog.sizeBytes?.let { Formatter.formatShortFileSize(LocalContext.current, it) } ?: "—"
                val duration = catalog.duration?.let(::formatPlaybackTime) ?: "—"
                Text(size, color = Color(0xFFB9D3EE), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                Text(stringResource(R.string.catalog_duration, duration),
                    color = Color(0xFFB9D3EE), fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }
        }
    }
}
