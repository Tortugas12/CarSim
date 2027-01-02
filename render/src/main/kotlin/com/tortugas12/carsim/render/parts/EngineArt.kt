package com.tortugas12.carsim.render.parts

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.TURN
import com.tortugas12.carsim.render.outline
import com.tortugas12.carsim.render.star
import kotlin.math.abs

private val FourBores = floatArrayOf(-32f, -11f, 11f, 32f)
private val ValveFace = Color(0xFFD2A58C)

/** A round piece with the usual dark edge. */
internal fun Pen.knob(x: Float, y: Float, radius: Float, fill: Color) = dot(x, y, radius, fill, edge = 3f)

/** A toothed wheel with a hole in the middle. */
internal fun Pen.cog(x: Float, y: Float, radius: Float, teeth: Int, color: Color) {
    val ring = star(x, y, teeth * 4) { if (it % 4 < 2) radius else radius * 0.84f }
    solid(ring, color)
    knob(x, y, radius * 0.3f, Hollow)
}

internal fun Pen.piston(color: Color) {
    box(-30f, -34f, 60f, 62f, 6f, color)
    for (y in floatArrayOf(-24f, -14f, -4f)) block(-30f, y, 60f, 4f, Hollow)
    knob(0f, 12f, 9f, Hollow)
}

internal fun Pen.rod(color: Color) = at(0f, 0f, degrees = 28.65f) {
    box(-7f, -30f, 14f, 60f, 4f, color)
    knob(0f, 30f, 17f, color)
    knob(0f, 30f, 9f, Hollow)
    knob(0f, -34f, 11f, color)
    knob(0f, -34f, 5f, Hollow)
}

internal fun Pen.crankshaft(color: Color) {
    box(-46f, -5f, 92f, 10f, 4f, color)
    listOf(-30f to 1, -10f to -1, 10f to -1, 30f to 1).forEach { (x, side) ->
        box(x - 8, if (side > 0) -30f else -6f, 16f, 36f, 6f, color)
        knob(x, side * -22f, 6f, Bright)
    }
}

internal fun Pen.oilPan(color: Color) {
    solid(outline(-44f, -16f, 44f, -16f, 30f, 26f, -30f, 26f), color)
    box(-34f, -8f, 68f, 9f, 3f, Palette.Oil)
}

internal fun Pen.gasket(color: Color) {
    box(-46f, -20f, 92f, 40f, 6f, color)
    for (x in FourBores) knob(x, 0f, 9f, Hollow)
}

internal fun Pen.camshaft(color: Color) = at(0f, 0f, degrees = -17.19f) {
    box(-46f, -5f, 92f, 10f, 4f, Metal)
    listOf(-32f to 18f, -14f to -18f, 6f to 16f, 26f to -17f).forEach { (x, lobe) ->
        box(x - 6, minOf(-11f, lobe - 8), 13f, 22 + abs(lobe) * 0.5f, 7f, color)
    }
}

internal fun Pen.bigGear(color: Color) = cog(0f, 0f, 40f, 18, color)

internal fun Pen.gearPair(color: Color) {
    cog(-16f, 8f, 28f, 12, color)
    cog(22f, -16f, 20f, 9, DullMetal)
}

internal fun Pen.valveSprings(color: Color) {
    for (x in floatArrayOf(-20f, 20f)) coil(x, turns = 8, step = 8.5f, halfWidth = 13f, color = color)
}

/** A zigzag spring standing on end, starting at the top. */
internal fun Pen.coil(x: Float, turns: Int, step: Float, halfWidth: Float, color: Color) {
    val zigzag = Path().apply {
        for (turn in 0..turns) {
            val across = x + if (turn % 2 == 1) halfWidth else -halfWidth
            val down = -34 + turn * step
            if (turn == 0) moveTo(across, down) else lineTo(across, down)
        }
    }
    shape(zigzag, Line(color, 7f))
}

internal fun Pen.cylinderHead(color: Color) {
    box(-46f, -22f, 92f, 44f, 6f, color)
    for (x in FourBores) {
        knob(x, -8f, 7f, Hollow)
        knob(x, 10f, 6f, ValveFace)
    }
}

/** Where the [index]th of [count] evenly spaced points sits on a circle, in radians. */
internal fun around(index: Int, count: Int) = index * TURN / count
