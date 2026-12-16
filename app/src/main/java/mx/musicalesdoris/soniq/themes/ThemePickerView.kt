package mx.musicalesdoris.soniq.themes

import java.io.IOException
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.platform.ui.SoniqPageSheet
import mx.musicalesdoris.soniq.player.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.soniq.SoniqSymbol

@Composable
internal fun ThemePickerView(store: ThemeStore, theme: PlayerTheme, onClose: () -> Unit) {
    val selected by store.selectedID.collectAsStateWithLifecycle(PlayerThemeID.soniq)
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    SoniqPageSheet("Temas", theme, onClose, canClose = !saving) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Elige un tema", color = theme.primaryText, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                for (choice in PlayerTheme.all) {
                    ThemeChoice(choice, choice.id == selected, !saving) {
                        scope.launch {
                            saving = true
                            try {
                                store.select(choice.id)
                                failed = false
                            } catch (_: IOException) {
                                failed = true
                            } finally {
                                saving = false
                            }
                        }
                    }
                }
            }
            if (failed) Text("No se pudo guardar el tema.", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun ThemeChoice(choice: PlayerTheme, active: Boolean, canSelect: Boolean, onSelect: () -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    val modifier = if (choice.isOperational) {
        Modifier.selectable(active, enabled = canSelect, role = Role.RadioButton, onClick = onSelect)
    } else Modifier.semantics(mergeDescendants = true) { stateDescription = "Vista previa sin selección" }
    Row(Modifier.fillMaxWidth().clip(shape)
        .background(if (choice.isOperational) choice.surface else choice.background)
        .border(1.dp, if (active) choice.accent else choice.border, shape).then(modifier).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(13.dp), verticalAlignment = Alignment.CenterVertically) {
        ThemeArtworkView(choice, Modifier.size(80.dp).clip(RoundedCornerShape(16.dp)))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(choice.name, color = choice.primaryText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(choice.description, color = choice.secondaryText, fontSize = 13.sp)
            if (!choice.isOperational) Text("Demostración visual", color = choice.accent,
                fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        if (active) SoniqIcon(SoniqSymbol.Check, choice.accent, 23.dp)
    }
}
