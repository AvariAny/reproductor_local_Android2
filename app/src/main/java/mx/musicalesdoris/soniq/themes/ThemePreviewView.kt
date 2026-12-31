package mx.musicalesdoris.soniq.themes

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol

@Composable
internal fun ThemePreviewView(choice: PlayerTheme, active: Boolean, canSelect: Boolean, onSelect: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    val modifier = Modifier.selectable(active, enabled = canSelect, role = Role.RadioButton, onClick = onSelect)
    Row(Modifier.fillMaxWidth().clip(shape)
        .background(if (choice.id == PlayerThemeID.soniq) choice.surface else choice.background)
        .border(1.dp, if (active) choice.accent else choice.border, shape).then(modifier).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(13.dp), verticalAlignment = Alignment.CenterVertically) {
        ThemeArtworkView(choice, Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(choice.name, color = choice.primaryText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(choice.description, color = choice.secondaryText, fontSize = 13.sp)
        }
        if (active) SoniqIcon(SoniqSymbol.Check, choice.accent, 23.dp)
    }
}
