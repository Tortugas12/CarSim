package com.tortugas12.carsim.app.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tortugas12.carsim.render.Palette

/** A switch between a few choices, of which one is on. */
@Composable
fun <T> Segmented(
    choices: List<T>,
    chosen: T,
    title: (T) -> String,
    onChoose: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .height(Tokens.ControlHeight)
            .clip(Tokens.Corner)
            .background(Palette.Background)
            .border(1.dp, Palette.Line, Tokens.Corner)
            .selectableGroup(),
    ) {
        choices.forEach { Segment(title(it), it == chosen, { onChoose(it) }, Modifier.weight(1f)) }
    }
}

/** The whole height takes the tap, and the fill inside it shows the choice. */
@Composable
private fun Segment(words: String, isChosen: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val source = remember { MutableInteractionSource() }
    val fill by animateColorAsState(if (isChosen) Palette.Ink else Palette.Background, label = "segment")
    val text by animateColorAsState(if (isChosen) Palette.Background else Palette.Dim, label = "segment words")
    Box(
        modifier
            .fillMaxHeight()
            .selectable(isChosen, source, LocalIndication.current, role = Role.Tab, onClick = onClick)
            .padding(4.dp),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(Tokens.InnerCorner)
                .background(fill)
                .focusRing(source, Tokens.InnerCorner),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                words,
                color = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}
