package com.tortugas12.carsim.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/*
 * The game's shared movement. Compose itself shortens or skips these when Android's animations are turned down.
 */

private const val QUICK = 120
private const val SETTLE = 220
private const val RISE = 12
private const val PRESSED = 0.96f

/** The new content fades in while rising a little and settling, as the old one fades out. */
fun AnimatedContentTransitionScope<*>.settleIn(): ContentTransform {
    val drop = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow, IntOffsetThreshold)
    val appear = fadeIn(tween(SETTLE, delayMillis = QUICK / 2)) + slideInVertically(drop) { it / RISE }
    return appear togetherWith fadeOut(tween(QUICK))
}

private val IntOffsetThreshold = androidx.compose.ui.unit.IntOffset(1, 1)

/** Swaps content with the shared transition. [state] decides when it counts as new content. */
@Composable
fun <T> Settling(state: T, modifier: Modifier = Modifier, content: @Composable (T) -> Unit) =
    AnimatedContent(state, modifier, transitionSpec = { settleIn() }, label = "settling") { content(it) }

/** Gives a little under the finger. */
@Composable
fun Modifier.givesWhenPressed(source: InteractionSource): Modifier {
    val isPressed by source.collectIsPressedAsState()
    val size by animateFloatAsState(if (isPressed) PRESSED else 1f, label = "press")
    return graphicsLayer {
        scaleX = size
        scaleY = size
    }
}
