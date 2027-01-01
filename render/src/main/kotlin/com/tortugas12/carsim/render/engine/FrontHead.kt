package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.across
import com.tortugas12.carsim.render.arc
import com.tortugas12.carsim.render.coil
import com.tortugas12.carsim.render.outline
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private val PORT_RADII = listOf(13f, 17f, 20f)
private val LOBE_HEIGHTS = listOf(27f, 30f, 33f, 36f, 32f)
private val SPRINGS = listOf(
    Line(Color(0xFF6D5D50), 3.5f), Line(Palette.Red, 4.5f), Line(Color(0xFFB9A5E0), 5f), Line(Palette.Gold, 4f),
)
private val PLUG_LEADS = listOf(Color(0xFF4A4038), Palette.Red, Palette.Cool, Color(0xFF8F8578))

internal fun Pen.head(shape: FrontShape) {
    part(TopEndParts.head) {
        val casting = outline(
            -108f, 56f, -BORE, 56f, -26f, 32f, 26f, 32f, BORE, 56f, 108f, 56f,
            108f, -30f, 124f, -76f, -124f, -76f, -108f, -30f,
        )
        solid(casting, across(-124f, 124f, Color(0xFF8A9290), Color(0xFFC3C9C6), Color(0xFF7D8583)), edge = 4f)
    }
    part(BlockParts.gasket) {
        val color = if (shape.build.optionIn(BlockParts.gasket) > 0) Palette.Gold else Palette.StockGasket
        block(-110f, 56f, 47f, 6f, color)
        block(63f, 56f, 47f, 6f, color)
    }
    part(TopEndParts.head) {
        val intake = shape.intakeOpen
        port(shape, -1, Palette.Cool.copy(alpha = 0.18f + 0.5f * intake * shape.scene.load + 0.1f * intake))
        val exhaust = if (shape.exhaustOpen > 0.05f) Color(255, 120, 50) else Color(120, 80, 60)
        port(shape, 1, exhaust.copy(alpha = 0.25f + 0.6f * shape.exhaustOpen))
    }
}

private fun Pen.port(shape: FrontShape, side: Int, color: Color) {
    val path = Path().apply {
        moveTo(side * 112f, 22f)
        quadraticTo(side * 62f, -4f, side * 37f, 36f)
    }
    val width = shape.build.pick(TopEndParts.head, PORT_RADII) * 2
    shape(path, Line(Color(0xFF23282A), width + 5, cap = StrokeCap.Butt))
    shape(path, Line(color, width, cap = StrokeCap.Butt))
}

internal fun Pen.valveTrain(shape: FrontShape) {
    val float = shape.scene.trouble.valveFloat
    val bounce = if (float > FAINTEST) shape.scene.flicker * float * 9 else 0f
    val lift = shape.build[TopEndParts.cams].lift.toFloat()
    valve(shape, FrontValve(-1, shape.intakeOpen * lift + bounce), Color(0xFFE9ECE8), peak = 467.5f)
    valve(shape, FrontValve(1, shape.exhaustOpen * lift + bounce), Color(0xFFD2A58C), peak = 252.5f)
}

/** One valve, leaning to its [side]. Distances run up the stem from the valve's seat, and [open] moves it down. */
private class FrontValve(side: Int, val open: Float) {
    private val leanX = side * 0.36f
    private val leanY = -0.933f
    private val seatX = side * 35f
    val acrossX = -leanY
    val acrossY = leanX

    /** Turns the cam so that its lobe points down the stem. */
    val camTilt = atan2(-leanY, -leanX) / DEGREE - 90

    fun x(along: Float, aside: Float = 0f) = seatX + leanX * along + acrossX * aside
    fun y(along: Float, aside: Float = 0f) = 42 + leanY * along + acrossY * aside
}

private fun Pen.valve(shape: FrontShape, valve: FrontValve, color: Color, peak: Float) {
    val low = -valve.open
    val top = 112 - valve.open
    part(TopEndParts.head) {
        line(valve.x(low), valve.y(low), valve.x(top), valve.y(top), Color(0xFFE9ECE8), 6f)
        val neck = 11 - valve.open
        val disc = outline(
            valve.x(low, -26f), valve.y(low, -26f), valve.x(low, 26f), valve.y(low, 26f),
            valve.x(neck, 5f), valve.y(neck, 5f), valve.x(neck, -5f), valve.y(neck, -5f),
        )
        solid(disc, color, edge = 2f)
    }
    part(TopEndParts.springs) {
        coil(11, shape.build.pick(TopEndParts.springs, SPRINGS)) { index ->
            val along = 62 + (48 - valve.open) * index / 10
            val aside = if (index % 2 == 1) 15f else -15f
            valve.x(along, aside) to valve.y(along, aside)
        }
    }
    rest { line(valve.x(top, -17f), valve.y(top, -17f), valve.x(top, 17f), valve.y(top, 17f), Palette.Line, 12f) }
    at(valve.x(140f), valve.y(140f), valve.camTilt + (shape.angle - peak) / 2) {
        part(TopEndParts.cams) { camLobe(shape.build.optionIn(TopEndParts.cams)) }
    }
}

private fun Pen.camLobe(option: Int) {
    val height = LOBE_HEIGHTS[option]
    val path = Path().apply {
        arc(0f, 0f, 21f, 160f, 380f)
        quadraticTo(12f, height * 0.95f, 0f, height + 3)
        quadraticTo(-12f, height * 0.95f, -19.7f, 7f)
        close()
    }
    solid(path, if (option > 0) Palette.Gold else Color(0xFF9AA19F))
    dot(0f, 0f, 6f, Palette.Rubber)
}

internal fun Pen.camCoverAndPlug(shape: FrontShape) {
    rest {
        val cover = Path().apply {
            moveTo(-132f, -76f)
            quadraticTo(-136f, -140f, -84f, -140f)
            lineTo(84f, -140f)
            quadraticTo(136f, -140f, 132f, -76f)
        }
        shape(cover, Line(Palette.Edge, 17f))
        shape(cover, Line(Palette.CamCover, 10f))
    }
    part(FuelParts.ignition) {
        line(0f, -134f, 0f, -52f, shape.build.pick(FuelParts.ignition, PLUG_LEADS), 9f)
        block(-7f, -54f, 14f, 48f, Palette.Porcelain)
        block(-10f, -10f, 20f, 32f, Color(0xFF7F8886))
        block(-3f, 22f, 6f, 14f, Color(0xFF7F8886))
    }
    if (shape.angle > 706 || shape.angle < 14) rest { spark(shape.angle) }
}

private fun Pen.spark(turned: Float) = repeat(6) { index ->
    val angle = index * 60 * DEGREE + turned
    line(0f, 42f, cos(angle) * 17, 42 + sin(angle) * 13, Color.White, 3f)
}
