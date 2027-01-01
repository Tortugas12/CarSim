package com.tortugas12.carsim.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

const val TURN = (PI * 2).toFloat()

/** Joins points given as x, y, x, y and so on. */
fun outline(vararg points: Float, closed: Boolean = true) = Path().apply {
    for (index in points.indices step 2) {
        if (index == 0) moveTo(points[0], points[1]) else lineTo(points[index], points[index + 1])
    }
    if (closed) close()
}

/** A smooth line: a start point, then two handles and an end point for each bend. */
fun curve(vararg points: Float) = Path().apply {
    moveTo(points[0], points[1])
    for (at in 2 until points.size step 6) {
        cubicTo(points[at], points[at + 1], points[at + 2], points[at + 3], points[at + 4], points[at + 5])
    }
}

fun rectangle(x: Float, y: Float, width: Float, height: Float) =
    Path().apply { addRect(Rect(x, y, x + width, y + height)) }

/** Part of a circle. Angles are in degrees, clockwise from the right. */
fun Path.arc(x: Float, y: Float, radius: Float, from: Float, to: Float) =
    arcTo(Rect(Offset(x, y), radius), from, to - from, forceMoveTo = false)

/** A toothed or spiked ring. [radiusAt] gives the radius of each of [count] points. */
fun star(x: Float, y: Float, count: Int, turned: Float = 0f, radiusAt: (Int) -> Float) = Path().apply {
    repeat(count) { index ->
        val angle = index * TURN / count + turned
        val px = x + cos(angle) * radiusAt(index)
        val py = y + sin(angle) * radiusAt(index)
        if (index == 0) moveTo(px, py) else lineTo(px, py)
    }
    close()
}

/** Colors from left to right, for anything round that stands up. */
fun across(from: Float, to: Float, left: Color, middle: Color, right: Color? = null) =
    Brush.linearGradient(listOfNotNull(left, middle, right), Offset(from, 0f), Offset(to, 0f))

/** Colors from top to bottom, for anything round that lies down. */
fun down(from: Float, to: Float, top: Color, middle: Color, bottom: Color? = null) =
    Brush.linearGradient(listOfNotNull(top, middle, bottom), Offset(0f, from), Offset(0f, to))

fun glow(x: Float, y: Float, radius: Float, vararg stops: Pair<Float, Color>): Brush =
    Brush.radialGradient(colorStops = stops, center = Offset(x, y), radius = radius)
