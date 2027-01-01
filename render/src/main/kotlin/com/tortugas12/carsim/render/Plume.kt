package com.tortugas12.carsim.render

import androidx.compose.ui.graphics.Color
import kotlin.math.sin

/** Smoke or steam that keeps rising from one place and drifts [toX], [toY] as it fades. */
data class Plume(
    val toX: Float,
    val toY: Float,
    val count: Int,
    val size: Float,
    val color: Color,
    val strength: Float = 0.5f,
)

fun Pen.plume(x: Float, y: Float, plume: Plume, clock: Float) = repeat(plume.count) { index ->
    val age = (clock * 0.9f + index.toFloat() / plume.count) % 1
    val sway = sin(index * 2.4f + clock * 3) * 6 * age
    val color = plume.color.copy(alpha = (plume.strength * (1 - age)).coerceIn(0f, 1f))
    dot(x + plume.toX * age + sway, y + plume.toY * age, plume.size * (0.3f + age), color)
}
