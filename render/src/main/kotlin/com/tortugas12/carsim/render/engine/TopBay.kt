package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.colorOf
import com.tortugas12.carsim.render.curve
import com.tortugas12.carsim.render.down
import com.tortugas12.carsim.render.outline
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import kotlin.math.abs
import kotlin.math.sin

private val RADIATOR_WIDTHS = listOf(14f, 20f, 26f, 32f)
private val INTERCOOLER_WIDTHS = listOf(0f, 22f, 32f, 26f)
private val EXHAUST_RADII = listOf(11f, 14f, 18f, 21f)
private val LOBE_HEIGHTS = listOf(6f, 8f, 10f, 12f, 9f)
private const val EQUAL_LENGTH = 2

internal fun Pen.topCooling(shape: TopShape) {
    val build = shape.build
    part(FuelParts.radiator) {
        val width = build.pick(FuelParts.radiator, RADIATOR_WIDTHS)
        box(62f, 60f, width, 400f, 4f, build.colorOf(FuelParts.radiator))
        for (y in 72 until 456 step 9) line(63f, y.toFloat(), 62 + width, y.toFloat(), Palette.Edge, 1.5f)
    }
    val option = build.optionIn(AirParts.intercooler)
    if (option == 0 || !shape.induction.makesBoost) return
    part(AirParts.intercooler) {
        val width = INTERCOOLER_WIDTHS[option]
        box(50 - width, 90f, width, 340f, 4f, build.colorOf(AirParts.intercooler))
        for (y in 104 until 426 step 12) line(51 - width, y.toFloat(), 49f, y.toFloat(), Palette.Edge, 1.5f)
    }
}

/** Squeezed air goes through the intercooler, or straight to the engine while still hot. */
internal fun Pen.coldPipes(shape: TopShape) {
    if (!shape.induction.makesBoost) return
    val isCooled = shape.build.optionIn(AirParts.intercooler) > 0
    part(AirParts.intercooler) { if (isCooled) cooledPipes(shape) else hotPipe(shape) }
}

private val TopShape.boostX get() = if (induction.isSupercharger) 150f else TOP_TURBO_X - turboRadius

private fun Pen.cooledPipes(shape: TopShape) {
    val y = if (shape.induction.isSupercharger) 380f else TOP_TURBO_Y + 20
    pipe(curve(shape.boostX, y, 300f, 510f, 110f, 520f, 36f, 424f), 11f, Palette.ColdPipe)
    pipe(curve(36f, 96f, 40f, 20f, 90f, 40f, 150f, 78f), 11f, Palette.ColdPipe)
}

private fun Pen.hotPipe(shape: TopShape) {
    val y = if (shape.induction.isSupercharger) 360f else TOP_TURBO_Y + 10
    val path = curve(shape.boostX, y, 330f, 500f, 110f, 480f, 122f, 300f, 122f, 200f, 110f, 78f, 150f, 78f)
    pipe(path, 11f, Color(0xFFB5775F))
}

internal fun Pen.topExhaust(shape: TopShape) {
    val isTurbo = shape.induction.isTurbo
    val endX = if (isTurbo) TOP_TURBO_X else 560f
    val endY = if (isTurbo) TOP_TURBO_Y else 430f
    val hot = shape.scene.exhaustColor
    part(AirParts.exhaustManifold) {
        when (val option = shape.build.optionIn(AirParts.exhaustManifold)) {
            0 -> castManifold(endX, endY, hot)
            else -> repeat(4) { header(it, endX, endY, option == EQUAL_LENGTH, hot) }
        }
    }
    part(AirParts.exhaust) {
        val isStock = shape.build.optionIn(AirParts.exhaust) == 0
        val color = if (isStock) Palette.Rust else shape.build.colorOf(AirParts.exhaust)
        val radius = shape.build.pick(AirParts.exhaust, EXHAUST_RADII)
        pipe(curve(endX, endY, 620f, endY, 680f, 470f, 778f, 470f), radius, color)
    }
}

private fun Pen.castManifold(endX: Float, endY: Float, hot: Color) {
    repeat(4) {
        block(topCylinder(it) - 17, 318f, 34f, 44f, Palette.Edge)
        block(topCylinder(it) - 14, 318f, 28f, 44f, hot)
    }
    box(206f, 350f, 360f, 30f, 12f, hot)
    pipe(curve(545f, 366f, 565f, 372f, 565f, 390f, endX, endY), 13f, hot)
}

private fun Pen.header(index: Int, endX: Float, endY: Float, isEqualLength: Boolean, hot: Color) {
    val x = topCylinder(index)
    val drop = (3 - index) * if (isEqualLength) 20 else 8
    val bendX = x + if (isEqualLength) 20 else 70
    val bendY = 430 + if (isEqualLength) (1.5f - index) * 9 else 0f
    val path = curve(x, 322f, x, 372f + drop, bendX, bendY, endX - 10, endY - 6 + index * 4)
    pipe(path, if (isEqualLength) 10f else 9f, hot)
}

internal fun Pen.topGearbox() = part(DriveParts.gearbox) {
    val housing = outline(594f, 186f, 660f, 222f, 778f, 228f, 778f, 300f, 660f, 306f, 594f, 336f)
    solid(housing, down(186f, 336f, Color(0xFF4A5253), Color(0xFFA5ACAA), Color(0xFF4A5253)), edge = 4f)
}

internal fun Pen.openCamCover(shape: TopShape) {
    rest {
        box(168f, 190f, 430f, 144f, 8f, Palette.Iron, edge = 4f)
        box(178f, 200f, 410f, 124f, 14f, Palette.CamCover, edge = 4f)
        box(192f, 212f, 382f, 100f, 8f, Color(0xFF191D1E))
    }
    topCam(shape, y = 232f, peak = 467f)
    topCam(shape, y = 292f, peak = 252f)
}

private fun Pen.topCam(shape: TopShape, y: Float, peak: Float) {
    part(TopEndParts.cams) {
        box(186f, y - 6, 392f, 12f, 4f, Palette.Steel, edge = 2f)
        repeat(4) { cylinder ->
            val height = shape.build.pick(TopEndParts.cams, LOBE_HEIGHTS)
            val lobe = sin((shape.scene.cycleOf(cylinder) - peak) / 2 * DEGREE) * height
            for (side in listOf(-20, 20)) {
                val x = topCylinder(cylinder) + side - 8
                box(x, y - 11 + minOf(0f, lobe), 16f, 22 + abs(lobe), 6f, shape.build.camColor, edge = 2f)
            }
        }
    }
    part(TopEndParts.camGears) { box(184f, y - 19, 12f, 38f, 3f, shape.build.camGearColor, edge = 2f) }
}

/** The plug in each cylinder lights up as it fires, and turns red when it doesn't. */
internal fun Pen.topPlugs(shape: TopShape) = part(FuelParts.ignition) {
    repeat(4) { index ->
        val x = topCylinder(index)
        val isDead = shape.scene.missed[index] > 0.3f
        dot(x, 262f, 15f, if (isDead) Palette.Red else lerp(UNLIT, LIT, shape.scene.fire[index]), edge = 2f)
        if (shape.build.hasCoilOnPlug) {
            box(x - 9, 251f, 18f, 22f, 4f, shape.build.colorOf(FuelParts.ignition), edge = 2f)
        } else {
            dot(x, 262f, 7f, Palette.Porcelain)
            val lead = Path().apply {
                moveTo(x, 262f)
                quadraticTo(x + 30, 240f, 590f, 258f)
            }
            shape(lead, Line(Palette.PlugLead, 5f))
        }
    }
}

private val UNLIT = Color(40, 44, 46)
private val LIT = Color(255, 174, 66)
