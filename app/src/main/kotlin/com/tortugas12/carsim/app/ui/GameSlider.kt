package com.tortugas12.carsim.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tortugas12.carsim.render.Palette

/** A slider with a thumb wide enough for a finger. [name] is read aloud. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameSlider(
    name: String,
    value: Float,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    range: ClosedFloatingPointRange<Float> = 0f..1f,
    onDone: () -> Unit = {},
) {
    val state = remember(range) { SliderState(value, trackRange = range) }
    val source = remember { MutableInteractionSource() }
    // The value can also change by other means, such as the buttons beside the slider.
    SideEffect { if (!state.isDragging) state.value = value }
    Slider(
        state = state,
        // A slider that is given a listener no longer moves its own thumb.
        onValueChange = {
            state.value = it
            onChange(it)
        },
        onValueChangeFinished = onDone,
        interactionSource = source,
        modifier = modifier.focusRing(source).semantics { contentDescription = name },
        thumb = { Box(Modifier.size(Thumb).background(Palette.Ink, CircleShape)) },
        track = { Track((it.value - range.start) / (range.endInclusive - range.start)) },
    )
}

private val Thumb = 26.dp

/** The line the thumb runs on, filled in red up to it. */
@Composable
private fun Track(share: Float) {
    val line = Modifier.height(6.dp)
    Box(Modifier.fillMaxWidth().then(line).clip(CircleShape).background(Palette.Track)) {
        Box(Modifier.fillMaxWidth(share.coerceIn(0f, 1f)).then(line).background(Palette.Red))
    }
}
