package com.tortugas12.carsim.render.parts

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.render.Pen
import kotlin.math.cos
import kotlin.math.sin

private const val SPRINGS = 6

internal fun Pen.clutchDisc(color: Color) {
    knob(0f, 0f, 42f, color)
    repeat(SPRINGS) { knob(cos(around(it, SPRINGS)) * 20, sin(around(it, SPRINGS)) * 20, 5f, Hollow) }
    knob(0f, 0f, 9f, Hollow)
}

internal fun Pen.driveShaft(color: Color) = at(0f, 0f, degrees = -28.65f) {
    box(-40f, -7f, 80f, 14f, 5f, color)
    for (x in floatArrayOf(-42f, 42f)) {
        box(x - 7, -12f, 14f, 24f, 4f, DullMetal)
        knob(x, 0f, 4f, Hollow)
    }
}

internal fun Pen.axle(color: Color) {
    box(-44f, -4f, 78f, 8f, 3f, color)
    knob(38f, 0f, 15f, DullMetal)
    knob(38f, 0f, 6f, Hollow)
    for (x in floatArrayOf(-34f, -24f)) box(x, -13f, 8f, 26f, 3f, BlackMetal)
    box(-48f, -8f, 10f, 16f, 3f, DullMetal)
}
