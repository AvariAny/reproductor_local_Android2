package mx.musicalesdoris.soniq.themes

import java.io.IOException
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import mx.musicalesdoris.soniq.platform.ui.SoniqPageSheet

@Composable
internal fun ThemePickerView(store: ThemeStore, theme: PlayerTheme, onClose: () -> Unit) {
    val selected by store.selectedID.collectAsStateWithLifecycle(PlayerThemeID.soniq)
    val scope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val selectorScroll = rememberScrollState()
    SoniqPageSheet("Temas", theme, onClose = onClose, closeLabel = "Cerrar", canClose = !saving) {
        Column(Modifier.fillMaxWidth().verticalScroll(selectorScroll).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Elige un tema", color = theme.primaryText, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                for (choice in PlayerTheme.all) {
                    ThemePreviewView(choice, choice.id == selected, !saving) {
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
