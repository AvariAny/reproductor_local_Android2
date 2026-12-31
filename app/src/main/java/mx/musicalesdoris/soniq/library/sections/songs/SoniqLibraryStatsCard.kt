package mx.musicalesdoris.soniq.library.sections.songs

import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import mx.musicalesdoris.soniq.library.queries.LibraryQueries
import mx.musicalesdoris.soniq.platform.ui.libraryDurationLabel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SoniqLibraryStatsCard(catalog: LibraryQueries) {
    val shape = RoundedCornerShape(20.dp)
    val muted = Color(0xFF9EADC2)
    Column(Modifier.fillMaxWidth().background(Color(0xFF1A293D), shape)
        .border(1.5.dp, Color(0xFF738CA8), shape).padding(horizontal = 16.dp, vertical = 15.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("TU MÚSICA, CONTIGO", color = muted, fontFamily = FontFamily.Monospace,
                fontSize = 10.sp, lineHeight = 14.sp, letterSpacing = 1.7.sp)
            Text("● SIN CONEXIÓN", color = Color(0xFF5CC7F7), fontFamily = FontFamily.Monospace,
                fontSize = 10.sp, lineHeight = 14.sp)
        }
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(Modifier.align(Alignment.CenterVertically), horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically) {
                val count = catalog.songs.size
                val number = remember(count) { NumberFormat.getIntegerInstance().format(count) }
                Text(number, color = Color.White,
                    fontWeight = FontWeight.SemiBold, fontSize = 35.sp, lineHeight = 38.sp, maxLines = 1)
                Text(if (catalog.songs.size == 1) "canción" else "canciones", color = muted,
                    fontSize = 14.sp, lineHeight = 16.sp, maxLines = 1)
            }
            Column(Modifier.align(Alignment.CenterVertically), horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(5.dp)) {
                val size = catalog.sizeBytes?.let { Formatter.formatShortFileSize(LocalContext.current, it) } ?: "—"
                Text("$size · ${libraryDurationLabel(catalog.duration)}", color = muted, fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp, lineHeight = 13.sp, maxLines = 1)
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    repeat(16) { index ->
                        Box(Modifier.size(5.dp).background(if (index < 10) Color(0xFF52C4F5) else Color(0xFF70829B),
                            RoundedCornerShape(1.dp)))
                    }
                }
            }
        }
    }
}
