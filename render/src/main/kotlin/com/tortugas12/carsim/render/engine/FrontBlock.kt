package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.across
import com.tortugas12.carsim.render.arc
import com.tortugas12.carsim.render.glow
import com.tortugas12.carsim.render.outline
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import kotlin.math.atan2

private val ROD_COLORS = listOf(
    Color(0xFF6F5A4D) to Color(0xFF8D7767),
    Color(0xFF99A2A3) to Color(0xFFDDE2E0),
    Color(0xFFC08A3A) to Color(0xFFF0C878),
    Color(0xFF7B7F7D) to Color(0xFFA9AEAB),
    Color(0xFF8F7FB5) to Color(0xFFCDBDF0),
)
private val ROD_WIDTHS = listOf(11f, 13f, 16f, 12f, 12f)
private val PISTON_DOMES = listOf(0f, 9f, -13f, -3f, 3f, -19f)

internal val FrontShape.rodColors get() = build.pick(BlockParts.rods, ROD_COLORS)

internal fun Pen.block(shape: FrontShape) {
    rest {
        val body = outline(
            -108f, 62f, 108f, 62f, 108f, 246f, 150f, 292f, 150f, 408f, -150f, 408f, -150f, 292f, -108f, 246f,
        )
        solid(body, across(-150f, 150f, Color(0xFF4A5253), Color(0xFF6A7273), Color(0xFF3C4243)), edge = 4f)
    }
    part(FuelParts.radiator) {
        box(-98f, 76f, 18f, 132f, 6f, shape.scene.waterColor, edge = 0f)
        box(80f, 76f, 18f, 132f, 6f, shape.scene.waterColor, edge = 0f)
    }
    rest {
        dot(0f, CRANK_Y, 88f, Color(0xFF15181A))
        block(-BORE - 7, 56f, BORE * 2 + 14, 210f, Color(0xFF101213))
        block(-BORE - 7, 56f, 7f, 186f, Color(0xFFC9CECB))
        block(BORE, 56f, 7f, 186f, Color(0xFFC9CECB))
    }
    part(BlockParts.oiling) {
        solid(outline(-138f, 408f, 138f, 408f, 112f, 452f, -112f, 452f), Color(0xFF2F3435), edge = 4f)
        val oil = if (shape.scene.isOilDirty) Palette.DirtyOil else Palette.Oil
        solid(outline(-124f, 424f, 124f, 424f, 109f, 446f, -109f, 446f), oil, edge = 0f)
    }
}

/** What is inside the cylinder: fresh charge, fire or exhaust. */
internal fun Pen.gas(shape: FrontShape) = rest {
    val crown = shape.crown
    val chamber = outline(-BORE, crown, -BORE, 58f, -26f, 34f, 26f, 34f, BORE, 58f, BORE, crown)
    clip(chamber) {
        fillChamber(Color(0xFF1C2224))
        val angle = shape.angle
        if (angle > 345) {
            val squeeze = ((angle - 540) / 180).coerceAtLeast(0f)
            fillChamber(Color(110 + (80 * squeeze).toInt(), 208, 214).copy(alpha = 0.22f + 0.4f * squeeze))
        }
        if (angle in 140f..375f) fillChamber(Color(190, 96, 52).copy(alpha = 0.45f))
        if (angle < 140 && shape.scene.isFiring) fire(shape)
    }
}

private fun Pen.fillChamber(color: Color) = block(-BORE, 20f, BORE * 2, 260f, color)

private fun Pen.fire(shape: FrontShape) {
    val scene = shape.scene
    val fade = 1 - shape.angle / 140
    val strength = fade * (0.35f + 0.65f * scene.load)
    val middle = if (scene.trouble.isLean) Color(150, 190, 255) else Color(255, 168, 60)
    val flame = glow(
        0f, 44f, 60 + shape.angle * 1.7f,
        0f to Color(255, 250, 220).copy(alpha = strength),
        0.45f to middle.copy(alpha = strength),
        1f to Color(214, 58, 24).copy(alpha = strength * 0.7f),
    )
    block(-BORE, 20f, BORE * 2, 260f, flame)
    if (scene.trouble.knock <= 0.5f || shape.angle >= 70) return
    val wave = Line(Color.White.copy(alpha = (scene.trouble.knock / 4).coerceIn(0.4f, 1f)), 3f)
    for (side in listOf(-BORE, BORE)) {
        ring(side, shape.crown - 4, 14 + shape.angle * 0.4f, wave)
        ring(side, shape.crown - 10, 23 + shape.angle * 0.4f, wave)
    }
}

internal fun Pen.crankAndRod(shape: FrontShape) {
    at(0f, CRANK_Y, shape.angle) {
        part(BlockParts.crank) {
            val web = Path().apply {
                arc(0f, 6f, 82f, 28f, 152f)
                lineTo(-24f, -58f)
                arc(0f, -THROW, 25f, 195f, 345f)
                close()
            }
            solid(web, across(-80f, 80f, Color(0xFF737B7B), Color(0xFFA5ACAA), Color(0xFF6B7272)))
            dot(0f, 0f, 23f, Color(0xFFD3D7D4), edge = 3f)
            dot(0f, 0f, 7f, Palette.Dark)
        }
    }
    val (dark, light) = shape.rodColors
    val width = shape.build.pick(BlockParts.rods, ROD_WIDTHS)
    val tilt = atan2(shape.wristY - shape.pinY, -shape.pinX) / DEGREE
    at(shape.pinX, shape.pinY, tilt) {
        part(BlockParts.rods) {
            val end = ROD - 10
            solid(outline(16f, -width - 4, end, -width * 0.7f, end, width * 0.7f, 16f, width + 4), dark)
            line(34f, 0f, ROD - 24, 0f, light, width * 0.6f)
            dot(0f, 0f, 27f, light, edge = 3f)
            dot(0f, 0f, 15f, Color(0xFFE8EBE7), edge = 3f)
        }
    }
}

internal fun Pen.piston(shape: FrontShape) = part(BlockParts.pistons) {
    val crown = shape.crown
    val wrist = shape.wristY
    val side = BORE - 2
    val skirt = wrist + 34
    val path = Path().apply {
        moveTo(-side, skirt)
        lineTo(-side, crown)
        lineTo(-40f, crown)
        quadraticTo(0f, crown + shape.build.pick(BlockParts.pistons, PISTON_DOMES) * 2, 40f, crown)
        lineTo(side, crown)
        lineTo(side, skirt)
        lineTo(34f, skirt)
        lineTo(26f, wrist + 16)
        lineTo(-26f, wrist + 16)
        lineTo(-34f, skirt)
        close()
    }
    val (dull, bright) = pistonColors(shape.build.optionIn(BlockParts.pistons))
    solid(path, across(-BORE, BORE, dull, bright, dull))
    for (ring in listOf(9f, 18f, 27f)) block(-side, crown + ring, side * 2, 3.5f, Palette.Rubber)
    dot(0f, wrist, 12f, Color(0xFFDFE3DF), edge = 3f)
    dot(0f, wrist, 5f, Palette.Line)
}

/** Stock cast pistons look worn. Forged ones shine. */
internal fun pistonColors(option: Int) =
    if (option == 0) Color(0xFF77706A) to Color(0xFFB9B1A8) else Color(0xFF8E9796) to Color(0xFFF0F2EE)
