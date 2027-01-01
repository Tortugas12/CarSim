package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.coil
import com.tortugas12.carsim.render.colorOf
import com.tortugas12.carsim.render.down
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import kotlin.math.abs
import kotlin.math.cos

private val LOBE_HEIGHTS = listOf(8f, 11f, 14f, 17f, 12f)
private val STUDDED_GASKETS = listOf(1, 2)
private val COIL_ON_PLUG = listOf(1, 2)

internal fun Pen.sideHead(shape: SideShape) {
    val gasket = shape.build.optionIn(BlockParts.gasket)
    part(BlockParts.gasket) {
        val color = if (gasket > 0) shape.build.colorOf(BlockParts.gasket) else Palette.StockGasket
        block(130f, DECK - 5, 456f, 7f, color)
    }
    part(TopEndParts.head) {
        box(130f, 84f, 456f, 88f, 6f, down(84f, 172f, Color(0xFFC3C9C6), Color(0xFF8A9290)), edge = 4f)
    }
    part(BlockParts.gasket) {
        if (gasket in STUDDED_GASKETS) repeat(5) { block(137f + it * 112, 92f, 6f, 96f, Palette.Gold) }
    }
    part(TopEndParts.cams) { box(118f, 60f, 470f, 12f, 4f, Palette.Steel, edge = 2f) }
}

internal fun Pen.sideValves(shape: SideShape) = repeat(4) { cylinder ->
    sideValve(shape, cylinder, SideValve(-21f, 345f, 590f, 467f, Color(0xFFE9ECE8)))
    sideValve(shape, cylinder, SideValve(21f, 130f, 375f, 252f, Color(0xFFD2A58C)))
}

private class SideValve(val offset: Float, val opens: Float, val closes: Float, val peak: Float, val color: Color)

private fun Pen.sideValve(shape: SideShape, cylinder: Int, valve: SideValve) {
    val scene = shape.scene
    val angle = scene.cycleOf(cylinder)
    val float = scene.trouble.valveFloat
    val bounce = if (float > FAINTEST) scene.flicker * float * 7 else 0f
    val lift = shape.build[TopEndParts.cams].lift.toFloat() * 0.8f
    val open = valveLift(angle, valve.opens, valve.closes) * lift + bounce
    val x = sideCylinder(cylinder) + valve.offset
    part(TopEndParts.head) {
        line(x, 84 + open, x, 166 + open, Color(0xFFE9ECE8), 4f)
        box(x - 15, 164 + open, 30f, 6f, 3f, valve.color, edge = 2f)
    }
    part(TopEndParts.springs) {
        val isStock = shape.build.optionIn(TopEndParts.springs) == 0
        val color = if (isStock) Color(0xFF6D5D50) else shape.build.colorOf(TopEndParts.springs)
        coil(8, Line(color, 3.5f)) { index ->
            x + (if (index % 2 == 1) 10 else -10) to 88 + open + (44 - open) * index / 7
        }
    }
    part(TopEndParts.cams) {
        val lobe = cos((angle - valve.peak) / 2 * DEGREE) * shape.build.pick(TopEndParts.cams, LOBE_HEIGHTS)
        box(x - 9, 54 + minOf(0f, lobe), 18f, 24 + abs(lobe), 7f, shape.build.camColor, edge = 2f)
    }
}

internal val Build.camColor get() = if (optionIn(TopEndParts.cams) > 0) colorOf(TopEndParts.cams) else Color(0xFF9AA19F)
internal val Build.camGearColor get() = if (optionIn(TopEndParts.camGears) > 0) Palette.Gold else Color(0xFF737B7B)
internal val Build.hasCoilOnPlug get() = optionIn(FuelParts.ignition) in COIL_ON_PLUG

internal fun Pen.sideCoverAndPlugs(shape: SideShape) {
    rest {
        val cover = Path().apply {
            moveTo(126f, 84f)
            lineTo(126f, 44f)
            quadraticTo(126f, 28f, 142f, 28f)
            lineTo(574f, 28f)
            quadraticTo(590f, 28f, 590f, 44f)
            lineTo(590f, 84f)
        }
        shape(cover, Line(Palette.Edge, 13f))
        shape(cover, Line(Palette.CamCover, 7f))
    }
    part(FuelParts.ignition) {
        repeat(4) { index ->
            val x = sideCylinder(index)
            if (shape.build.hasCoilOnPlug) {
                box(x - 10, 6f, 20f, 30f, 4f, shape.build.colorOf(FuelParts.ignition))
            } else {
                val lead = Path().apply {
                    moveTo(x, 28f)
                    quadraticTo(x - 10, 4f, 580f, 10f)
                }
                shape(lead, Line(Palette.PlugLead, 6f))
            }
            block(x - 4, 36f, 8f, 112f, Palette.Porcelain)
            block(x - 6, 142f, 12f, 26f, Color(0xFF7F8886))
        }
    }
}

/** The chain that turns the cams, and the pulleys at the front. */
internal fun Pen.timingDrive(shape: SideShape) {
    val length = SIDE_CRANK_Y - 66
    rest {
        frame(104f, 66f, 14f, length, Line(Palette.Dark, 9f))
        val links = Line(Palette.Steel, 4f, dash = 5f to 5f, dashOffset = -shape.scene.turboAngle * 30)
        frame(104f, 66f, 14f, length, links)
    }
    part(TopEndParts.camGears) { box(102f, 38f, 18f, 58f, 4f, shape.build.camGearColor) }
    rest {
        box(100f, SIDE_CRANK_Y - 24, 22f, 48f, 4f, Color(0xFF737B7B))
        box(78f, SIDE_CRANK_Y - 40, 18f, 80f, 5f, Palette.Line)
    }
    part(AirParts.induction) {
        if (shape.build[AirParts.induction].isSupercharger) {
            box(76f, 150f, 20f, 64f, 5f, Palette.Line)
            frame(74f, 152f, 2f, SIDE_CRANK_Y - 130, Line(Color(0xFF1A1E1F), 5f))
        }
    }
}
