package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.across
import com.tortugas12.carsim.render.blades
import com.tortugas12.carsim.render.curve
import com.tortugas12.carsim.render.outline
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.FuelParts

private val EXHAUST_RADII = listOf(13f, 18f, 24f, 27f)
private val INJECTOR_WIDTHS = listOf(8f, 11f, 14f, 12f, 16f)
private val INTERCOOLER_HEIGHTS = listOf(0f, 110f, 148f, 84f)
private val PIPE_METAL = Color(0xFF939B99)

/** The color printed on each size of injector. */
internal val INJECTOR_COLORS =
    listOf(Color(0xFF8A8F8D), Color(0xFF3F8FD0), Color(0xFFD13FA0), Color(0xFF58B368), Color(0xFFB9A5E0))

/** One bend of pipe: a start, two handles and an end. Air follows [points] along it. */
private class Bend(vararg val points: Float) {
    val path = Path().apply {
        moveTo(points[0], points[1])
        cubicTo(points[2], points[3], points[4], points[5], points[6], points[7])
    }
}

private val INTAKE = Bend(-66f, 24f, -130f, 4f, -150f, -34f, -232f, -34f)
private val INTAKE_FLOW = Bend(-232f, -34f, -150f, -34f, -130f, 4f, -66f, 24f)
private val TO_TURBO = Bend(66f, 24f, 130f, 2f, TURBO_X - 40, 20f, TURBO_X - 4, TURBO_Y - 10)
private val FROM_TURBO = Bend(
    TURBO_X + 6, TURBO_Y + 20, TURBO_X + 26, 190f, TURBO_X + 14, 260f, TURBO_X + 16, TAIL_Y,
)
private val STRAIGHT_OUT = Bend(66f, 24f, 170f, 0f, 226f, 120f, 226f, TAIL_Y)
private const val TAIL_Y = 452f

internal fun Pen.exhaustPipes(shape: FrontShape) {
    val radius = shape.build.pick(AirParts.exhaust, EXHAUST_RADII)
    val plain = if (shape.build.optionIn(AirParts.exhaust) > 0) Color(0xFF8D9492) else Palette.Rust
    if (shape.hasTurbo) {
        part(AirParts.exhaust) { pipe(FROM_TURBO.path, radius, plain) }
        part(AirParts.exhaustManifold) { pipe(TO_TURBO.path, 18f, shape.scene.exhaustColor) }
    } else {
        val isStockEngine = shape.build.optionIn(AirParts.induction) == 0
        val color = if (isStockEngine) plain else shape.scene.exhaustColor
        part(AirParts.exhaust) { pipe(STRAIGHT_OUT.path, radius, color) }
    }
}

internal fun Pen.intake(shape: FrontShape) {
    part(AirParts.manifold) { pipe(INTAKE.path, 17f, PIPE_METAL) }
    at(-118f, -26f, -28f) {
        part(FuelParts.injectors) {
            val width = shape.build.pick(FuelParts.injectors, INJECTOR_WIDTHS)
            block(-width, -46f, width * 2, 40f, shape.build.pick(FuelParts.injectors, INJECTOR_COLORS))
            block(-width * 0.6f, -8f, width * 1.2f, 16f, Palette.Rubber)
        }
    }
    if (shape.intakeOpen > 0.1f && shape.scene.load > 0.1f) {
        rest { solid(outline(-108f, -8f, -66f, 6f, -70f, 30f), Color(230, 220, 150).copy(alpha = 0.35f), edge = 0f) }
    }
    part(AirParts.manifold) {
        box(-300f, -66f, 74f, 64f, 14f, across(-300f, -226f, Color(0xFF6D7574), Color(0xFFAAB1AE)), edge = 4f)
    }
}

internal fun Pen.turboAndPiping(shape: FrontShape) {
    val intercooler = shape.build.optionIn(AirParts.intercooler)
    part(AirParts.intercooler) {
        if (intercooler == 0) return@part boostHose(2f, Palette.Red)
        val height = INTERCOOLER_HEIGHTS[intercooler]
        pipe(curve(-264f, -4f, -264f, 20f, -264f, 30f, -264f, 60f), 13f, PIPE_METAL)
        box(-318f, 56f, 108f, height, 8f, Color(0xFFC2C8C5), edge = 4f)
        var y = 68f
        while (y < 50 + height) {
            line(-308f, y, -220f, y, Color(0xFF6F7776), 3f)
            y += 9
        }
    }
    if (intercooler > 0) rest { boostHose(62 + INTERCOOLER_HEIGHTS[intercooler], Palette.Cool) }
    turbo(shape)
}

/** Boost goes around the back of the engine, so it is only hinted at. Red air is hot and blue air is cooled. */
private fun Pen.boostHose(from: Float, color: Color) {
    val path = outline(
        -264f, from, -264f, 480f, TURBO_X + 60, 480f, TURBO_X + 60, TURBO_Y + 30,
        closed = false,
    )
    shape(path, Line(color, 3f, dash = 10f to 9f))
}

private fun Pen.turbo(shape: FrontShape) {
    val radius = shape.build[AirParts.induction].size.toFloat()
    val housing = across(
        TURBO_X - radius, TURBO_X + radius, shape.scene.exhaustColor, Color(0xFF9AA19F), Color(0xFFD5D9D6),
    )
    part(AirParts.induction) {
        dot(TURBO_X, TURBO_Y, radius, housing, edge = 4f)
        dot(TURBO_X, TURBO_Y, radius * 0.62f, Palette.Hole, edge = 4f)
        at(TURBO_X, TURBO_Y, shape.scene.turboAngle / DEGREE) {
            blades(9, radius * 0.56f, hub = 6f, Line(Color(0xFFE9ECE8), 4f))
            dot(0f, 0f, 7f, Palette.Gold)
        }
    }
}

internal fun Pen.airFilter(shape: FrontShape) = part(AirParts.induction) {
    if (shape.build.optionIn(AirParts.induction) == 0) {
        box(-354f, -76f, 54f, 88f, 6f, Palette.Rubber, edge = 4f)
    } else {
        solid(outline(-300f, -14f, -300f, -54f, -352f, -72f, -352f, 4f), Palette.CamCover, edge = 4f)
    }
}

/** Dots that run along the pipes at the speed of the air. */
internal fun Pen.movingAir(shape: FrontShape) = rest {
    val flow = shape.scene.airFlow
    val charge = 5 + (shape.scene.load * 5 + 0.5f).toInt()
    dots(INTAKE_FLOW, charge, flow, Color(20, 60, 66).copy(alpha = 0.75f))
    if (shape.hasTurbo) {
        dots(TO_TURBO, 6, flow, Color(60, 20, 8).copy(alpha = 0.6f))
    } else {
        dots(STRAIGHT_OUT, 9, flow, Color(60, 20, 8).copy(alpha = 0.55f))
    }
}

private fun Pen.dots(bend: Bend, count: Int, offset: Float, color: Color) = repeat(count) { index ->
    val along = (index.toFloat() / count + offset) % 1
    dot(onCurve(bend.points, 0, along), onCurve(bend.points, 1, along), 4f, color)
}

/** One coordinate of a point on a single bend: 0 is x, and 1 is y. */
private fun onCurve(path: FloatArray, axis: Int, share: Float): Float {
    val rest = 1 - share
    return rest * rest * rest * path[axis] + 3 * rest * rest * share * path[axis + 2] +
        3 * rest * share * share * path[axis + 4] + share * share * share * path[axis + 6]
}
