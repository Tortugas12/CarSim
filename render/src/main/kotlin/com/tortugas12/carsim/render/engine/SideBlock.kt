package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.across
import com.tortugas12.carsim.render.colorOf
import com.tortugas12.carsim.render.curve
import com.tortugas12.carsim.render.down
import com.tortugas12.carsim.render.outline
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import kotlin.math.abs
import kotlin.math.sin

private val RADIATOR_WIDTHS = listOf(18f, 26f, 34f, 44f)
private val FLYWHEEL_WIDTHS = listOf(20f, 13f, 9f)
private val CLUTCH_DISCS = listOf(1, 1, 2, 3)
private val Bearing = Color(0xFF737B7B)
private val PipeMetal = Color(0xFF8D9492)

internal fun Pen.radiator(shape: SideShape) = part(FuelParts.radiator) {
    val scene = shape.scene
    val width = shape.build.pick(FuelParts.radiator, RADIATOR_WIDTHS)
    box(44 - width, 110f, width, 250f, 4f, shape.build.colorOf(FuelParts.radiator))
    for (y in 120 until 356 step 8) line(46 - width, y.toFloat(), 42f, y.toFloat(), Palette.Edge, 1.5f)
    pipe(curve(44f, 130f, 80f, 120f, 90f, 132f, 132f, 132f), 8f, scene.waterColor)
    val fan = abs(sin(scene.turboAngle * 1.7f)) * 62 + 8
    block(59f, 236 - fan, 6f, fan * 2, Palette.Rubber)
    block(65f, 228f, 46f, 16f, Palette.Shaft)
    val hasOilCooler = shape.build[FuelParts.radiator].capacity >= 3
    if (hasOilCooler) box(12f, 376f, 40f, 54f, 4f, PipeMetal)
}

internal fun Pen.gearboxAndClutch(shape: SideShape) {
    val build = shape.build
    part(DriveParts.gearbox) {
        val housing = outline(
            612f, 300f, 690f, 338f, 778f, 344f, 778f, 440f, 690f, 446f, 612f, 484f,
        )
        solid(housing, down(300f, 484f, Palette.Iron, Color(0xFFA5ACAA), Color(0xFF4A5253)), edge = 4f)
        box(700f, 362f, 70f, 62f, 6f, Color(0xFF1A1E1F))
        listOf(52f, 44f, 36f, 30f).forEachIndexed { index, height ->
            box(707f + index * 15, 393 - height / 2, 11f, height, 2f, build.colorOf(DriveParts.gearbox), edge = 2f)
        }
    }
    val flywheel = build.pick(DriveParts.flywheel, FLYWHEEL_WIDTHS)
    part(DriveParts.flywheel) {
        box(592f, SIDE_CRANK_Y - 86, flywheel, 172f, 3f, build.colorOf(DriveParts.flywheel))
    }
    part(DriveParts.clutch) {
        repeat(build.pick(DriveParts.clutch, CLUTCH_DISCS)) { disc ->
            val x = 596 + flywheel + disc * 11
            box(x, SIDE_CRANK_Y - 66, 7f, 132f, 2f, build.colorOf(DriveParts.clutch), edge = 2f)
        }
    }
}

internal fun Pen.sideBlock(shape: SideShape) {
    rest {
        val iron = down(DECK, 440f, Color(0xFF6A7273), Color(0xFF4A5253), Color(0xFF3A4142))
        box(130f, DECK, 456f, 264f, 8f, iron, edge = 4f)
    }
    val isDry = shape.build.optionIn(BlockParts.oiling) == DRY_SUMP
    part(BlockParts.oiling) { if (isDry) drySump(shape) else wetSump(shape) }
    part(BlockParts.crank) { box(92f, SIDE_CRANK_Y - 11, 506f, 22f, 4f, PipeMetal) }
}

private val SideShape.oilColor get() = if (scene.isOilDirty) Palette.DirtyOil else Palette.Oil

private fun Pen.wetSump(shape: SideShape) {
    val pan = outline(
        136f, 440f, 580f, 440f, 570f, 466f, 380f, 470f, 360f, 516f, 170f, 516f, 150f, 468f,
    )
    solid(pan, Color(0xFF2F3435), edge = 4f)
    val slosh = sin(shape.scene.turboAngle * 0.5f) * 3
    solid(outline(166f, 488 + slosh, 366f, 488 - slosh, 357f, 511f, 174f, 511f), shape.oilColor, edge = 0f)
    val hasBaffles = shape.build.optionIn(BlockParts.oiling) > 0
    if (hasBaffles) for (x in listOf(215f, 265f, 315f)) block(x, 474f, 5f, 38f, Palette.Gold)
}

private fun Pen.drySump(shape: SideShape) {
    solid(outline(136f, 440f, 580f, 440f, 580f, 462f, 136f, 462f), Color(0xFF2F3435), edge = 4f)
    block(144f, 450f, 428f, 8f, shape.oilColor)
    box(62f, 440f, 56f, 74f, 10f, Palette.Gold)
    pipe(curve(118f, 474f, 130f, 474f, 130f, 462f, 140f, 458f), 5f, PipeMetal)
}

/** One cylinder with everything that moves inside it. */
internal fun Pen.sideCylinder(shape: SideShape, index: Int) {
    val piston = shape.cylinder(index)
    rest { sideGas(shape, piston) }
    part(BlockParts.crank) { crankWebs(piston, shape.build.colorOf(BlockParts.crank)) }
    part(BlockParts.rods) {
        val color = shape.build.colorOf(BlockParts.rods)
        val x = piston.x
        solid(outline(x - 11, piston.wristY, x + 11, piston.wristY, x + 15, piston.pinY, x - 15, piston.pinY), color)
        box(x - 17, piston.pinY - 15, 34f, 30f, 8f, color)
    }
    part(BlockParts.pistons) {
        val left = piston.x - SIDE_BORE + 1
        val width = SIDE_BORE * 2 - 2
        val (dull, bright) = pistonColors(shape.build.optionIn(BlockParts.pistons))
        box(left, piston.crown, width, 62f, 5f, across(left - 1, left + width + 1, dull, bright, dull))
        for (ring in listOf(8f, 16f, 24f)) block(left, piston.crown + ring, width, 3f, Palette.Rubber)
        dot(piston.x, piston.wristY + 4, 8f, Palette.Shaft)
    }
    rest { cylinderTrouble(shape, piston, index) }
}

private fun Pen.sideGas(shape: SideShape, piston: SidePiston) {
    val left = piston.x - SIDE_BORE
    block(left - 5, DECK + 3, SIDE_BORE * 2 + 10, 182f, Color(0xFF101213))
    block(left - 5, DECK + 3, 5f, 168f, Color(0xFFC9CECB))
    block(piston.x + SIDE_BORE, DECK + 3, 5f, 168f, Color(0xFFC9CECB))
    val color = sideGasColor(shape.scene, piston) ?: return
    block(left, DECK + 3, SIDE_BORE * 2, (piston.crown - DECK).coerceAtLeast(0f), color)
}

private fun sideGasColor(scene: EngineScene, piston: SidePiston): Color? {
    val angle = piston.angle
    if (angle < 150 && !piston.isDead && scene.isFiring) {
        val lean = Color(150, 190, 255)
        val fire = Color(255, (210 - angle * 0.9f).toInt(), (130 - angle * 0.7f).toInt())
        val strength = (1 - angle / 150) * (0.35f + 0.65f * scene.load)
        return (if (scene.trouble.isLean) lean else fire).copy(alpha = strength)
    }
    return when {
        angle > 345 -> Palette.Cool.copy(alpha = 0.22f)
        angle >= 150 -> Color(190, 96, 52).copy(alpha = 0.28f)
        else -> null
    }
}

private fun Pen.crankWebs(piston: SidePiston, color: Color) {
    for (side in listOf(-1, 1)) {
        val x = piston.x + side * 24 - 8
        val top = minOf(piston.pinY, SIDE_CRANK_Y) - 14
        box(x, top, 16f, abs(piston.pinY - SIDE_CRANK_Y) + 28, 5f, color)
        val weight = SIDE_CRANK_Y + if (piston.pinY > SIDE_CRANK_Y) -60 else 12
        box(x - 1, weight, 18f, 48f, 5f, color)
    }
    box(piston.x - 18, piston.pinY - 12, 36f, 24f, 4f, Color(0xFFE3E6E2))
}

internal fun Pen.mainBearings() = rest {
    repeat(5) { box(126f + it * 112, SIDE_CRANK_Y - 20, 28f, 40f, 5f, Bearing) }
}
