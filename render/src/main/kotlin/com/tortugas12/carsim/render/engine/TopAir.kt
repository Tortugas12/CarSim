package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.TURN
import com.tortugas12.carsim.render.across
import com.tortugas12.carsim.render.blades
import com.tortugas12.carsim.render.colorOf
import com.tortugas12.carsim.render.curve
import com.tortugas12.carsim.render.down
import com.tortugas12.carsim.render.outline
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import kotlin.math.cos
import kotlin.math.sin

private val THROTTLE_RADII = listOf(17f, 21f, 26f)
private val INJECTOR_WIDTHS = listOf(7f, 9f, 11f, 10f, 13f)
private const val BILLET = 3
private val Blade = Color(0xFFE9ECE8)

internal fun Pen.topIntake(shape: TopShape) {
    if (shape.hasOwnThrottles) {
        part(AirParts.induction) { repeat(4) { ownThrottle(shape, topCylinder(it)) } }
        return
    }
    val option = shape.build.optionIn(AirParts.manifold)
    val color = if (option > 0) shape.build.colorOf(AirParts.manifold) else Color(0xFF7D8583)
    val drop = shape.plenumDrop
    part(AirParts.manifold) {
        repeat(4) {
            val x = topCylinder(it)
            pipe(curve(x, 96 + drop, x, 130f, x, 160f, x, 196f), if (option == BILLET) 15f else 12f, color)
        }
        val plenum = down(50 + drop, 102 + drop, Palette.Iron, color, Palette.Iron)
        box(176f, 50 + drop, 410f, 52f, if (option == BILLET) 6f else 24f, plenum, edge = 4f)
    }
    part(AirParts.throttle) { throttleBody(shape) }
}

private fun Pen.throttleBody(shape: TopShape) {
    val option = shape.build.optionIn(AirParts.throttle)
    val radius = shape.build.pick(AirParts.throttle, THROTTLE_RADII)
    val endY = 76 + shape.plenumDrop
    pipe(curve(150f, 78f, 160f, 78f, 166f, endY, 180f, endY), radius - 4, Palette.ColdPipe)
    val color = if (option > 0) shape.build.colorOf(AirParts.throttle) else Color(0xFF737B7B)
    box(140f, 78 - radius, 26f, radius * 2, 5f, color)
    at(153f, 78f, (1 - shape.scene.throttle) * 75) { block(-radius + 5, -2f, radius * 2 - 10, 4f, Palette.Ink) }
}

private fun Pen.ownThrottle(shape: TopShape, x: Float) {
    box(x - 18, 110f, 36f, 90f, 6f, shape.build.colorOf(AirParts.induction))
    dot(x, 108f, 24f, Color(0xFFDFE3DF), edge = 3f)
    dot(x, 108f, 15f, Palette.Hole)
    at(x, 108f, scaleX = 1f, scaleY = 1 - 0.85f * shape.scene.throttle) { dot(0f, 0f, 14f, Color(0xFF737B7B)) }
}

internal fun Pen.topFuel(shape: TopShape) {
    val build = shape.build
    val hasBigPump = build.optionIn(FuelParts.pump) > 0
    part(FuelParts.pump) {
        box(196f, 158f, 380f, 12f, 5f, if (hasBigPump) build.colorOf(FuelParts.pump) else Palette.Shaft)
    }
    part(FuelParts.injectors) {
        val width = build.pick(FuelParts.injectors, INJECTOR_WIDTHS)
        val color = build.pick(FuelParts.injectors, INJECTOR_COLORS)
        repeat(4) { box(topCylinder(it) + 20 - width / 2, 166f, width, 30f, 3f, color, edge = 2f) }
    }
    part(FuelParts.pump) {
        val line = curve(576f, 164f, 640f, 160f, 660f, 150f, 700f, 150f)
        pipe(line, 4f, if (hasBigPump) Palette.Cool else Palette.Shaft)
    }
}

internal fun Pen.topInduction(shape: TopShape) {
    val isStock = shape.build.optionIn(AirParts.induction) == 0
    when {
        shape.induction.isTurbo -> {
            part(AirParts.induction) { topTurbo(shape) }
            part(AirParts.boostControl) { wastegate(shape) }
        }
        shape.induction.isSupercharger -> part(AirParts.induction) { supercharger(shape.scene.turboAngle) }
        shape.hasOwnThrottles -> Unit
        isStock -> part(AirParts.induction) { box(96f, 46f, 42f, 64f, 6f, Palette.Rubber) }
        else -> part(AirParts.induction) {
            solid(outline(138f, 62f, 98f, 44f, 98f, 112f, 138f, 94f), Palette.CamCover)
        }
    }
}

private fun Pen.topTurbo(shape: TopShape) {
    val radius = shape.turboRadius
    dot(TOP_TURBO_X, TOP_TURBO_Y, radius + 9, shape.scene.exhaustColor, edge = 4f)
    val cold = across(
        TOP_TURBO_X - radius * 1.6f, TOP_TURBO_X + radius, Color(0xFFD5D9D6), Color(0xFF8D9492),
    )
    dot(shape.compressorX, COMPRESSOR_Y, radius, cold, edge = 4f)
    dot(shape.compressorX, COMPRESSOR_Y, radius * 0.6f, Palette.Hole, edge = 4f)
    at(shape.compressorX, COMPRESSOR_Y, shape.scene.turboAngle / DEGREE) {
        blades(9, radius * 0.54f, hub = 0f, Line(Blade, 3f))
        dot(0f, 0f, 5f, if (shape.induction.ballBearing) Palette.Violet else Palette.Gold)
    }
}

private fun Pen.wastegate(shape: TopShape) {
    val x = TOP_TURBO_X
    val y = TOP_TURBO_Y
    if (shape.hasExternalGate) {
        val feed = curve(x + 14, y - 18, x + 40, y - 50, x + 60, y - 50, x + 74, y - 50)
        pipe(feed, 7f, shape.scene.exhaustColor)
        dot(x + 84, y - 50, 17f, Palette.Violet, edge = 3f)
    } else {
        val isStock = shape.build.optionIn(AirParts.boostControl) == 0
        val color = if (isStock) Color(0xFF8A7462) else Palette.Alloy
        dot(x + shape.turboRadius + 22, y - 26, 11f, color, edge = 3f)
    }
}

private fun Pen.supercharger(turned: Float) {
    box(106f, 350f, 90f, 62f, 12f, down(350f, 412f, Color(0xFFD5D9D6), Color(0xFF8D9492)))
    dot(130f, 381f, 19f, Palette.Hole, edge = 3f)
    at(130f, 381f, turned / DEGREE) {
        repeat(6) {
            val angle = it * TURN / 6
            line(0f, 0f, cos(angle) * 17, sin(angle) * 17, Palette.Ink, 3f)
        }
    }
}
