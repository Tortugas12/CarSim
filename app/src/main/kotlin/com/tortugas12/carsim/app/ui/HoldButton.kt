package com.tortugas12.carsim.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A button that works for as long as it is held. People who use TalkBack can't hold a button, so for them one tap
 * holds it for [tapMillis].
 */
@Composable
fun HoldButton(
    label: String,
    look: Look,
    onHold: () -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
    tapMillis: Long = 5000,
    outline: Color? = null,
) {
    val hold by rememberUpdatedState(onHold)
    val release by rememberUpdatedState(onRelease)
    val scope = rememberCoroutineScope()
    val shape = Tokens.Corner
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .defaultMinSize(minWidth = 44.dp, minHeight = Tokens.ControlHeight)
            .clip(shape)
            .background(look.background)
            .border(1.dp, outline ?: look.border, shape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    hold()
                    waitForUpOrCancellation()
                    release()
                }
            }
            .onKeyEvent { event ->
                if (event.key !in PressKeys) return@onKeyEvent false
                if (event.type == KeyEventType.KeyUp) release() else if (event.isFirstPress()) hold()
                true
            }
            .focusRing(source)
            .focusable(interactionSource = source)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                onClick {
                    hold()
                    scope.launch {
                        delay(tapMillis)
                        release()
                    }
                    true
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val weight = if (look == Look.Plain) FontWeight.Medium else FontWeight.Bold
        val words = Modifier.padding(horizontal = 8.dp)
        Text(label, words, outline ?: look.text, fontSize = 14.sp, fontWeight = weight, maxLines = 1)
    }
}

private val PressKeys = setOf(Key.Enter, Key.NumPadEnter, Key.DirectionCenter, Key.ButtonA)

/** Holding a key down sends the same event again and again. */
private fun KeyEvent.isFirstPress() = nativeKeyEvent.repeatCount == 0
