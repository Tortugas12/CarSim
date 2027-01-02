package com.tortugas12.carsim.render.parts

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.curve
import com.tortugas12.carsim.render.outline
import com.tortugas12.carsim.sim.Induction
import kotlin.math.cos
import kotlin.math.sin

private const val BLADES = 9
private val Filter = Color(0xFFC23A20)
private val StockFilter = Color(0xFF4A5051)
private val Blue = Color(0xFF3F6FD0)

internal fun Pen.turbo(spec: Induction, color: Color) {
    val size = 0.72f + spec.size.toFloat() / 74 * 0.28f
    at(0f, 0f, scaleX = size) {
        box(8f, -46f, 30f, 32f, 5f, color)
        knob(0f, 4f, 40f, color)
        knob(0f, 4f, 25f, Hollow)
        repeat(BLADES) { shape(blade(around(it, BLADES)), Line(Bright, 4f)) }
        knob(0f, 4f, 5f, if (spec.ballBearing) Palette.Violet else Palette.Gold)
    }
}

private fun blade(angle: Float) = Path().apply {
    moveTo(0f, 4f)
    quadraticTo(cos(angle) * 14, 4 + sin(angle) * 14, cos(angle + 0.5f) * 22, 4 + sin(angle + 0.5f) * 22)
}

internal fun Pen.airFilter(isStock: Boolean) {
    solid(outline(-34f, -34f, 26f, -18f, 26f, 18f, -34f, 34f), if (isStock) StockFilter else Filter)
    box(26f, -12f, 16f, 24f, 3f, Metal)
}

internal fun Pen.runners(color: Color) {
    box(-44f, -36f, 88f, 24f, 10f, color)
    for (x in floatArrayOf(-32f, -11f, 11f, 32f)) box(x - 7, -14f, 14f, 46f, 4f, color)
}

internal fun Pen.exhaustHeader(color: Color) {
    repeat(4) {
        val x = -36f + it * 20
        pipe(curve(x, -34f, x, 0f, 20f, 4f, 30f, 34f), 5f, color)
    }
    box(-46f, -40f, 82f, 10f, 3f, Metal)
}

internal fun Pen.butterfly(color: Color) {
    knob(0f, 0f, 38f, color)
    knob(0f, 0f, 28f, Hollow)
    at(0f, 0f, degrees = 34.38f) { box(-27f, -4f, 54f, 8f, 4f, Bright) }
}

internal fun Pen.boostValve(color: Color) {
    knob(0f, -14f, 24f, color)
    box(-12f, 8f, 24f, 28f, 4f, DullMetal)
    knob(0f, -14f, 9f, Hollow)
}

internal fun Pen.coolerCore(color: Color) {
    box(-42f, -30f, 84f, 60f, 5f, color)
    for (row in 0..6) line(-34f, -22f + row * 8, 34f, -22f + row * 8, Palette.Edge, 2f)
}

internal fun Pen.muffler(color: Color) {
    box(-48f, -7f, 96f, 14f, 5f, DullMetal)
    box(-26f, -20f, 54f, 40f, 14f, color)
}

internal fun Pen.bottle() = at(0f, 0f, degrees = 20.05f) {
    box(-15f, -28f, 30f, 66f, 13f, Blue)
    box(-6f, -42f, 12f, 14f, 3f, Palette.Alloy)
}
