package mx.musicalesdoris.soniq.library.sections.songs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import mx.musicalesdoris.soniq.platform.ui.soniqCompactLargeText
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
fun SoniqCollectionHeading(count: Int, filtered: Boolean, theme: PlayerTheme) {
    val modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    val title: @Composable () -> Unit = {
        Text(stringResource(if (filtered) R.string.search_results else R.string.full_collection),
            modifier = if (filtered) Modifier else Modifier.testTag(SoniqUiTags.FULL_COLLECTION),
            color = theme.primaryText, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp)
    }
    val total: @Composable () -> Unit = {
        Text(pluralStringResource(R.plurals.song_count, count, count), color = theme.accent,
            fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
    if (soniqCompactLargeText()) {
        Column(modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            title()
            total()
        }
    } else {
        Row(modifier, horizontalArrangement = Arrangement.SpaceBetween) {
            title()
            total()
        }
    }
}
