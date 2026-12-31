package mx.musicalesdoris.soniq.library.components.navigation

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.soniq.library.models.LibrarySection
import mx.musicalesdoris.soniq.platform.ui.SoniqUiTags
import mx.musicalesdoris.soniq.themes.PlayerTheme

@Composable
internal fun AuroraSectionNavigation(
    selection: LibrarySection, theme: PlayerTheme, scrollState: ScrollState, onSelect: (LibrarySection) -> Unit
) {
    Row(Modifier.fillMaxWidth().testTag(SoniqUiTags.SECTION_NAVIGATION).horizontalScroll(scrollState).padding(horizontal = 16.dp).selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        LibrarySection.entries.forEach { section ->
            val selected = section == selection
            Column(Modifier.selectable(selected, role = Role.Tab) { onSelect(section) },
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(section.title, Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
                    color = if (selected) theme.primaryText else theme.secondaryText,
                    fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                Box(Modifier.width(24.dp).height(3.dp)
                    .then(if (selected) Modifier.background(theme.accent, CircleShape) else Modifier))
            }
        }
    }
}
