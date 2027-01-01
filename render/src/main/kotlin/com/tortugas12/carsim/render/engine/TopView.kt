package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Offset
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts

/** The engine bay from above, with the front of the car on the left. Air comes in at the top and leaves below. */
object TopView : EngineDrawing {
    override val width = 780f
    override val height = 530f
    override val cylinders = List(4) { Offset(topCylinder(it), 262f) }

    override fun draw(pen: Pen, scene: EngineScene) = pen.at(scene.shakeX, scene.shakeX) {
        val shape = TopShape(scene)
        topCooling(shape)
        coldPipes(shape)
        topExhaust(shape)
        topGearbox()
        openCamCover(shape)
        topPlugs(shape)
        topIntake(shape)
        topFuel(shape)
        topInduction(shape)
        firewall(shape)
        topTrouble(shape)
    }

    override fun places(build: Build): Map<Category<*>, Offset> {
        val shape = TopShape(EngineScene(build))
        return mapOf(
            AirParts.manifold to Offset(380f, 76 + shape.plenumDrop),
            AirParts.throttle to Offset(153f, 78f),
            AirParts.nitrous to Offset(717f, 378f),
            AirParts.intercooler to Offset(34f, 260f),
            AirParts.exhaustManifold to Offset(330f, 380f),
            AirParts.exhaust to Offset(700f, 468f),
            AirParts.induction to inductionPlace(shape),
            AirParts.boostControl to boostControlPlace(shape),
            FuelParts.injectors to Offset(topCylinder(0) + 20, 182f),
            FuelParts.pump to Offset(620f, 161f),
            FuelParts.fuel to Offset(733f, 160f),
            FuelParts.ecu to Offset(728f, 60f),
            FuelParts.radiator to Offset(76f, 300f),
            FuelParts.ignition to Offset(topCylinder(2), 262f),
            TopEndParts.camGears to Offset(190f, 232f),
            TopEndParts.cams to Offset(topCylinder(3), 232f),
            TopEndParts.head to Offset(583f, 200f),
            DriveParts.gearbox to Offset(720f, 264f),
        )
    }

    private fun inductionPlace(shape: TopShape) = when {
        shape.induction.isTurbo -> Offset(shape.compressorX, COMPRESSOR_Y)
        shape.induction.isSupercharger -> Offset(150f, 381f)
        shape.hasOwnThrottles -> Offset(topCylinder(1), 108f)
        else -> Offset(117f, 78f)
    }

    private fun boostControlPlace(shape: TopShape) = when {
        shape.induction.isSupercharger -> Offset(150f, 381f)
        !shape.induction.isTurbo -> Offset(620f, 400f)
        shape.hasExternalGate -> Offset(TOP_TURBO_X + 84, TOP_TURBO_Y - 50)
        else -> Offset(TOP_TURBO_X + shape.turboRadius + 22, TOP_TURBO_Y - 26)
    }
}

internal class TopShape(val scene: EngineScene) {
    val build = scene.build
    val induction = build[AirParts.induction]
    val turboRadius = induction.size.toFloat() * 0.72f

    /** The cold half of the turbo sits in front of the hot half. */
    val compressorX = TOP_TURBO_X - turboRadius * 0.55f
    val hasOwnThrottles = induction.throttlePerCylinder
    val hasExternalGate = build.optionIn(AirParts.boostControl) == 2

    /** Short runners bring the plenum closer to the engine, and long ones move it away. */
    val plenumDrop = listOf(8f, 26f, -22f, 8f)[build.optionIn(AirParts.manifold)]
}

internal fun topCylinder(index: Int) = 232f + index * 100
internal const val TOP_TURBO_X = 520f
internal const val TOP_TURBO_Y = 436f
internal const val COMPRESSOR_Y = TOP_TURBO_Y + 8
