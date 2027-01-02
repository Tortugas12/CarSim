package com.tortugas12.carsim.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tortugas12.carsim.render.Palette

/** The square button with a cross that closes a panel. */
@Composable
fun CloseButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .givesWhenPressed(source)
            .size(Tokens.ControlHeight)
            .clip(Tokens.Corner)
            .background(Palette.Raised)
            .border(1.dp, Palette.Line, Tokens.Corner)
            .focusRing(source)
            .clickable(source, LocalIndication.current, role = Role.Button, onClick = onClick)
            .semantics { contentDescription = "Close" },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.size(14.dp)) {
            val width = 2.dp.toPx()
            drawLine(Palette.Ink, Offset.Zero, Offset(size.width, size.height), width, StrokeCap.Round)
            drawLine(Palette.Ink, Offset(size.width, 0f), Offset(0f, size.height), width, StrokeCap.Round)
        }
    }
}
