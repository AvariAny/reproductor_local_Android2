package mx.musicalesdoris.soniq.library.components.navigation

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.models.LibrarySection
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import mx.musicalesdoris.soniq.platform.ui.soniqClickable
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SoniqSectionNavigation(selection: LibrarySection, theme: PlayerTheme, scrollState: ScrollState, onSelect: (LibrarySection) -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Row(Modifier.fillMaxWidth().background(Brush.verticalGradient(listOf(Color(0xFFDEEDFC), Color(0xFFC7E0F7))))
        .testTag(SoniqUiTags.SECTION_NAVIGATION).selectableGroup().horizontalScroll(scrollState).padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        val sections = LibrarySection.entries
        sections.forEach { section ->
            val active = selection == section
            val requester = remember(section) { BringIntoViewRequester() }
            LaunchedEffect(active) {
                if (active) requester.bringIntoView()
            }
            val highlight = if (active) Modifier.background(Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.35f))))
                .border(1.dp, theme.border, shape) else Modifier
            // Include the exterior margin in the target bounds of the first and last tab.
            Box(Modifier.bringIntoViewRequester(requester).padding(
                start = if (section == sections.first()) 8.dp else 0.dp,
                end = if (section == sections.last()) 8.dp else 0.dp
            )) {
                Box(Modifier.heightIn(min = 42.dp).clip(shape).then(highlight)
                    .soniqClickable(role = Role.Tab, shape = shape, focusColor = theme.accent, onClick = { onSelect(section) })
                    .semantics { selected = active }.padding(horizontal = 9.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center) {
                    Text(section.title, color = if (active) theme.primaryText else theme.secondaryText,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal, fontSize = 13.sp, lineHeight = 17.sp)
                }
            }
        }
    }
}
