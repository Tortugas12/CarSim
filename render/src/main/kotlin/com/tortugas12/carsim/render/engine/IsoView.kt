package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts

/** The whole engine from above one corner, see-through, with every part on it. */
object IsoView : EngineDrawing {
    override val width = 880f
    override val height = 700f
    private val middle = Offset(430f, 450f)

    override val cylinders = List(ISO_CYLINDERS) { middle + iso(isoCylinderX(it), 0f, ISO_DECK) }

    override fun draw(pen: Pen, scene: EngineScene) = pen.at(middle.x + scene.shakeX, middle.y + scene.shakeY) {
        isoIntake(scene)
        isoBlockBack(scene)
        isoBottomEnd(scene)
        isoBlockFront(scene)
        isoTopEnd(scene)
        isoExhaust(scene)
        isoFront(scene)
    }

    override fun places(build: Build): Map<Category<*>, Offset> {
        val spots = mutableMapOf<Category<*>, Offset>(
            BlockParts.pistons to iso(-150f, 0f, 190f),
            BlockParts.rods to iso(-50f, 0f, 100f),
            BlockParts.crank to iso(150f, 0f, 0f),
            BlockParts.oiling to iso(0f, 70f, -70f),
            BlockParts.gasket to iso(200f, 70f, ISO_DECK),
            TopEndParts.head to iso(-200f, 70f, 260f),
            TopEndParts.cams to iso(50f, 0f, 320f),
            TopEndParts.springs to iso(-50f, 0f, 292f),
            TopEndParts.camGears to iso(232f, 0f, 320f),
            FuelParts.ignition to iso(150f, 0f, 360f),
            FuelParts.injectors to iso(-50f, -108f, 268f),
            FuelParts.fuel to iso(-280f, -170f, 60f),
            FuelParts.pump to iso(-210f, -170f, 30f),
            FuelParts.ecu to iso(180f, -190f, 250f),
            FuelParts.radiator to iso(330f, 20f, 120f),
            AirParts.manifold to iso(0f, -165f, 290f),
            AirParts.throttle to iso(215f, -165f, 290f),
            AirParts.nitrous to iso(-270f, 130f, 20f),
            AirParts.induction to iso(40f, 190f, 90f),
            AirParts.boostControl to iso(40f, 190f, 170f),
            AirParts.intercooler to iso(300f, 60f, 20f),
            AirParts.exhaustManifold to iso(-100f, 120f, 190f),
            AirParts.exhaust to iso(-230f, 140f, -20f),
        )
        if (!build[AirParts.induction].isTurbo) spots.remove(AirParts.boostControl)
        return spots.mapValues { it.value + middle }
    }
}

internal const val ISO_CYLINDERS = 4
internal const val ISO_DECK = 225f

internal fun isoCylinderX(index: Int) = -150f + index * 100

internal val IsoIron = Color(0xFF5A6470)
internal val IsoAlloy = Color(0xFF9AA6B2)
internal val IsoSteel = Color(0xFFC9D2DA)
internal val IsoBrass = Color(0xFFB9853A)
internal val IsoRubber = Color(0xFF2B323C)
internal val IsoBlue = Color(0xFF3F7FBF)
internal val IsoHot = Palette.Red

/** The casing fades while a part inside it is being worked on. */
internal fun EngineScene.casing(solid: Float) = solid * (1 - lift * SEE_THROUGH)

private const val SEE_THROUGH = 0.65f
