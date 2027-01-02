package com.tortugas12.carsim.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.app.ui.Tokens
import com.tortugas12.carsim.app.ui.focusRing
import com.tortugas12.carsim.render.Palette

/** The bar of pages: along the bottom, or down the left side of a wide screen. */
@Composable
fun SectionBar(selected: Section, onSelect: (Section) -> Unit, isRail: Boolean, modifier: Modifier = Modifier) {
    if (isRail) {
        Column(
            modifier.fillMaxHeight().width(RAIL).background(Palette.Bay).selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        ) {
            Section.entries.forEach { Tab(it, it == selected, onSelect, Modifier.fillMaxWidth().weight(1f, false)) }
        }
    } else {
        Row(modifier.fillMaxWidth().background(Palette.Bay).selectableGroup()) {
            Section.entries.forEach { Tab(it, it == selected, onSelect, Modifier.weight(1f)) }
        }
    }
}

private val RAIL = 92.dp

@Composable
private fun Tab(section: Section, isSelected: Boolean, onSelect: (Section) -> Unit, modifier: Modifier) {
    val source = remember { MutableInteractionSource() }
    val color by animateColorAsState(if (isSelected) Palette.Ink else Palette.Dim, label = "tab")
    val fill by animateColorAsState(if (isSelected) Palette.Raised else Palette.Bay, label = "tab fill")
    Box(
        modifier
            .heightIn(min = 56.dp)
            .selectable(isSelected, source, null, role = Role.Tab, onClick = { onSelect(section) })
            .padding(4.dp)
            .background(fill, Tokens.Corner)
            .focusRing(source),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SectionIcon(section, if (isSelected) Palette.Red else Palette.Dim)
            Text(
                section.title, Modifier.padding(top = 2.dp), color,
                fontSize = 13.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
            )
        }
    }
}
