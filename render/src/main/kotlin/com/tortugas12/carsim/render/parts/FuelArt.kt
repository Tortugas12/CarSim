package com.tortugas12.carsim.render.parts

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen

private val PumpGrades = listOf("91", "100", "E85", "93")
private val Led = Color(0xFF58B368)

internal fun Pen.injectors(color: Color) {
    for (x in floatArrayOf(-26f, 0f, 26f)) {
        box(x - 8, -30f, 16f, 34f, 4f, color)
        box(x - 5, 4f, 10f, 24f, 3f, Metal)
    }
}

internal fun Pen.fuelPump(color: Color) {
    box(-38f, -22f, 76f, 44f, 12f, color)
    knob(-14f, 0f, 13f, Hollow)
    box(24f, -36f, 12f, 18f, 3f, Metal)
}

internal fun Pen.fuelCan(piece: Piece) {
    box(-28f, -26f, 56f, 62f, 6f, piece.color)
    box(8f, -40f, 16f, 16f, 3f, Metal)
    words(PumpGrades.getOrElse(piece.option) { "" }, 0f, 14f, 22f, Palette.Edge)
}

internal fun Pen.sparkPlug(color: Color) = at(0f, 0f, degrees = 28.65f) {
    box(-7f, -40f, 14f, 30f, 3f, Palette.Porcelain)
    box(-12f, -12f, 24f, 16f, 4f, color)
    box(-7f, 4f, 14f, 24f, 2f, Metal)
    block(-2f, 28f, 4f, 8f, Metal)
}

internal fun Pen.computer(color: Color) {
    box(-38f, -28f, 76f, 56f, 6f, color)
    box(-26f, -16f, 52f, 22f, 3f, Hollow)
    block(-24f, 13f, 9f, 7f, Led)
}
