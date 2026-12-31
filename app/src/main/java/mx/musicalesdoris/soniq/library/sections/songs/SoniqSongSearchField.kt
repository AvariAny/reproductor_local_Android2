package mx.musicalesdoris.soniq.library.sections.songs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.R
import mx.musicalesdoris.soniq.player.views.soniq.SoniqIcon
import mx.musicalesdoris.soniq.player.views.soniq.SoniqSymbol

@Composable
fun SoniqSongSearchField(query: String, onQueryChange: (String) -> Unit) {
    val label = stringResource(R.string.song_search)
    val shape = RoundedCornerShape(14.dp)
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    BasicTextField(query, onQueryChange, Modifier.fillMaxWidth().heightIn(min = 50.dp)
        .background(Color(0xFFF5F7FC), shape).border(1.dp, Color(0xFFB2C4DB), shape)
        .semantics { contentDescription = label }, singleLine = true,
        textStyle = TextStyle(color = Color(0xFF1C2B40), fontSize = 15.sp),
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, imeAction = ImeAction.Search
        ), keyboardActions = KeyboardActions(onSearch = {
            focus.clearFocus()
            keyboard?.hide()
        }), decorationBox = { field ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                SoniqIcon(SoniqSymbol.Search, Color(0xFF6B7D94), 19.dp)
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text(label, Modifier.clearAndSetSemantics {}, color = Color(0xFF596D84), fontSize = 15.sp)
                    field()
                }
            }
        })
}
