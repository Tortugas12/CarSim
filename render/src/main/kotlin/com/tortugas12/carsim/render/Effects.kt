package com.tortugas12.carsim.render

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlin.math.cos
import kotlin.math.sin

/** The spiky burst that marks knock. */
fun Pen.burst(x: Float, y: Float, radius: Float, clock: Float, strength: Float) = repeat(2) { ring ->
    val size = radius + ring * 11
    val spikes = star(x, y, 16, turned = clock * 9) { size * if (it % 2 == 1) 1f else 0.72f }
    shape(spikes, Line(Color.White.copy(alpha = strength.coerceIn(0f, 1f)), 3.5f))
}

/** A red cross, [width] and [height] from its center. */
fun Pen.cross(x: Float, y: Float, width: Float, height: Float, line: Line) {
    line(x - width, y - height, x + width, y + height, line.color, line.width)
    line(x + width, y - height, x - width, y + height, line.color, line.width)
}

/** The blades of a turbo. */
fun Pen.blades(count: Int, radius: Float, hub: Float, line: Line) = repeat(count) { index ->
    val angle = index * TURN / count
    val blade = Path().apply {
        moveTo(cos(angle) * hub, sin(angle) * hub)
        quadraticTo(
            cos(angle + 0.2f) * radius * 0.65f, sin(angle + 0.2f) * radius * 0.65f,
            cos(angle + 0.6f) * radius, sin(angle + 0.6f) * radius,
        )
    }
    shape(blade, line)
}

/** A coil spring between two heights, drawn as a zigzag. */
fun Pen.coil(points: Int, line: Line, pointAt: (Int) -> Pair<Float, Float>) {
    val path = Path()
    repeat(points) { index ->
        val (x, y) = pointAt(index)
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    shape(path, line)
}
