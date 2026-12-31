package mx.musicalesdoris.soniq.player.views.soniq

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.platform.ui.soniqClickable

@Composable
internal fun SoniqQueueCard(count: Int, onOpen: () -> Unit) {
    val title = stringResource(R.string.playback_queue)
    val shape = RoundedCornerShape(18.dp)
    Row(Modifier.fillMaxWidth().clip(shape).background(Color(0xFF0A1A30))
        .soniqClickable(role = Role.Button, shape = shape, focusColor = Color(0xFF59C4F5), onClick = onOpen)
        .semantics { contentDescription = title }
        .heightIn(min = 72.dp).padding(horizontal = 17.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(13.dp)) {
        SoniqIcon(SoniqSymbol.Queue, Color(0xFF59C4F5), 27.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, color = Color.White, fontSize = 15.sp, lineHeight = 18.sp,
                fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.queue_from_device, pluralStringResource(R.plurals.song_count, count, count)),
                color = Color(0xFF8AA3BF), fontSize = 10.sp, lineHeight = 13.sp, fontFamily = FontFamily.Monospace)
        }
        SoniqIcon(SoniqSymbol.Right, Color.White, 16.dp)
    }
}
