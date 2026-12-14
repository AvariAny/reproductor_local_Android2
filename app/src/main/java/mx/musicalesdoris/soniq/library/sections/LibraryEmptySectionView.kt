package mx.musicalesdoris.soniq.library.sections

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
fun LibraryEmptySectionView(theme: PlayerTheme) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 55.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("♫", color = theme.accent, fontSize = 42.sp)
        Text(stringResource(R.string.no_songs), color = theme.primaryText,
            fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.import_hint), color = theme.secondaryText,
            textAlign = TextAlign.Center)
    }
}
