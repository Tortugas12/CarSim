package com.tortugas12.carsim.app.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import com.tortugas12.carsim.render.Palette

/** Marks the control that a keyboard or gamepad is on. */
@Composable
fun Modifier.focusRing(source: InteractionSource, shape: Shape = Tokens.Corner): Modifier {
    val isFocused by source.collectIsFocusedAsState()
    return if (isFocused) border(3.dp, Palette.Cool, shape) else this
}
