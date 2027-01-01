package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Offset
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/** All four cylinders from the side, with the radiator on the left and the gearbox on the right. */
object SideView : EngineDrawing {
    override val width = 780f
    override val height = 530f
    override val cylinders = List(4) { Offset(sideCylinder(it), 210f) }

    override fun draw(pen: Pen, scene: EngineScene) = pen.at(scene.shakeX, scene.shakeX) {
        val shape = SideShape(scene)
        radiator(shape)
        gearboxAndClutch(shape)
        sideBlock(shape)
        repeat(4) { sideCylinder(shape, it) }
        mainBearings()
        sideHead(shape)
        sideValves(shape)
        sideCoverAndPlugs(shape)
        timingDrive(shape)
        sideTrouble(shape)
    }

    override fun places(build: Build): Map<Category<*>, Offset> = mapOf(
        BlockParts.pistons to Offset(sideCylinder(0), 210f),
        BlockParts.rods to Offset(sideCylinder(1), 300f),
        BlockParts.crank to Offset(sideCylinder(2), SIDE_CRANK_Y),
        BlockParts.oiling to Offset(if (build.optionIn(BlockParts.oiling) == DRY_SUMP) 90f else 260f, 490f),
        BlockParts.gasket to Offset(560f, DECK),
        TopEndParts.cams to Offset(sideCylinder(3) + 20, 62f),
        TopEndParts.camGears to Offset(111f, 66f),
        TopEndParts.springs to Offset(sideCylinder(0) - 21, 108f),
        TopEndParts.head to Offset(sideCylinder(2), 156f),
        FuelParts.ignition to Offset(sideCylinder(1), 24f),
        FuelParts.radiator to Offset(32f, 220f),
        DriveParts.flywheel to Offset(600f, SIDE_CRANK_Y - 60),
        DriveParts.clutch to Offset(624f, SIDE_CRANK_Y + 40),
        DriveParts.gearbox to Offset(735f, 392f),
    )
}

internal class SideShape(val scene: EngineScene) {
    val build = scene.build

    /** A stroker crank swings wider. */
    private val throwRadius = 46 * (1 + (build[BlockParts.crank].displacement.toFloat() - 1) * 1.6f)

    fun cylinder(index: Int): SidePiston {
        val angle = scene.cycleOf(index)
        val swing = throwRadius * sin(angle * DEGREE)
        val pinY = SIDE_CRANK_Y - throwRadius * cos(angle * DEGREE)
        // A longer throw would push the piston into the head, so it is drawn slightly lower.
        val wristY = pinY - sqrt(SIDE_ROD * SIDE_ROD - swing * swing) + (throwRadius - 46) * 0.2f
        return SidePiston(sideCylinder(index), angle, pinY, wristY, scene.missed[index])
    }

    private companion object {
        const val SIDE_ROD = 140f
    }
}

internal class SidePiston(val x: Float, val angle: Float, val pinY: Float, val wristY: Float, val missed: Float) {
    val crown = wristY - 34
    val isDead = missed > 0.3f
}

internal fun sideCylinder(index: Int) = 196f + index * 112
internal const val DECK = 176f
internal const val SIDE_CRANK_Y = 396f
internal const val SIDE_BORE = 44f
internal const val DRY_SUMP = 2
