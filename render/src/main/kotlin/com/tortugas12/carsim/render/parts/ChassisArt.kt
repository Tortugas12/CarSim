package com.tortugas12.carsim.render.parts

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.outline
import kotlin.math.cos
import kotlin.math.sin

private const val SPOKES = 5
private val Rubber = Color(0xFF17191A)

internal fun Pen.tire(color: Color) {
    knob(0f, 0f, 44f, Rubber)
    knob(0f, 0f, 28f, color)
    repeat(SPOKES) {
        line(0f, 0f, cos(around(it, SPOKES)) * 26, sin(around(it, SPOKES)) * 26, Palette.Edge, 5f)
    }
    knob(0f, 0f, 6f, Bright)
}

internal fun Pen.swayBar(color: Color) {
    val bar = outline(-44f, 24f, -30f, -14f, 30f, -14f, 44f, 24f, closed = false)
    shape(bar, Line(Palette.Edge, 15f))
    shape(bar, Line(color, 9f))
    for (x in floatArrayOf(-16f, 16f)) box(x - 6, -23f, 12f, 18f, 3f, BlackMetal)
    for (x in floatArrayOf(-44f, 44f)) knob(x, 24f, 7f, DullMetal)
}

internal fun Pen.controlArm(color: Color) {
    val arm = outline(-40f, -24f, 38f, -6f, 38f, 8f, -40f, 28f, -40f, 14f, 4f, 1f, -40f, -10f)
    solid(arm, color)
    knob(38f, 1f, 12f, DullMetal)
    knob(38f, 1f, 5f, Hollow)
    knob(-40f, -17f, 8f, BlackMetal)
    knob(-40f, 21f, 8f, BlackMetal)
}

internal fun Pen.damper(color: Color) = at(0f, 0f, degrees = 20.05f) {
    box(-5f, -44f, 10f, 88f, 3f, Metal)
    coil(0f, turns = 9, step = 6.5f, halfWidth = 17f, color = color)
}

internal fun Pen.brakeDisc(color: Color) {
    knob(0f, 0f, 42f, Metal)
    knob(0f, 0f, 18f, Hollow)
    box(14f, -30f, 26f, 50f, 8f, color)
}

internal fun Pen.seat(color: Color) {
    box(-22f, -40f, 36f, 52f, 10f, color)
    box(-26f, 8f, 58f, 20f, 8f, color)
}

internal fun Pen.wing(color: Color) {
    box(-46f, -18f, 92f, 13f, 5f, color)
    box(-26f, -6f, 8f, 30f, 2f, DullMetal)
    box(18f, -6f, 8f, 30f, 2f, DullMetal)
    box(-48f, -26f, 8f, 30f, 2f, color)
    box(40f, -26f, 8f, 30f, 2f, color)
}
