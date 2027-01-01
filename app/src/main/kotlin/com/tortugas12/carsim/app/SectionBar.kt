package com.tortugas12.carsim.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.render.Palette

/** The bottom bar. The buttons share the width equally. */
@Composable
fun SectionBar(selected: Section, onSelect: (Section) -> Unit, isShort: Boolean, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().background(Palette.Bay).selectableGroup()) {
        Section.entries.forEach { section ->
            val isSelected = section == selected
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = if (isShort) 44.dp else 52.dp)
                    .background(if (isSelected) Palette.Ink else Palette.Bay)
                    .selectable(selected = isSelected, role = Role.Tab, onClick = { onSelect(section) }),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    section.title,
                    color = if (isSelected) Palette.Background else Palette.Ink,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}
