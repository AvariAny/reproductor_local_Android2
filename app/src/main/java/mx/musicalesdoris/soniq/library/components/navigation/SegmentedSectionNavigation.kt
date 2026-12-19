package mx.musicalesdoris.soniq.library.components.navigation

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.LibrarySection
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun SegmentedSectionNavigation(
    selection: LibrarySection, theme: PlayerTheme, scrollState: ScrollState, onSelect: (LibrarySection) -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Row(Modifier.fillMaxWidth().testTag(SoniqUiTags.SECTION_NAVIGATION).horizontalScroll(scrollState).padding(horizontal = 16.dp)
        .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        LibrarySection.entries.forEach { section ->
            val selected = section == selection
            Text(section.title, Modifier.clip(shape)
                .then(if (selected) Modifier.background(theme.accent) else Modifier)
                .selectable(selected, role = Role.Tab) { onSelect(section) }
                .padding(horizontal = 14.dp, vertical = 11.dp), fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) theme.primaryText else theme.secondaryText)
        }
    }
}
