package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.game.engine.CYCLE_DEGREES
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts

/** The whole engine from above one corner, cut open, as rendered pictures. */
object IsoView : EngineDrawing {
    override val width get() = EngineArt.width
    override val height get() = EngineArt.height
    override val cylinders get() = EngineArt.cylinders

    override fun draw(pen: Pen, scene: EngineScene) = pen.at(scene.shakeX, scene.shakeY) {
        rest { running(scene) }
        partsAlone(scene)
    }

    override fun places(build: Build): Map<Category<*>, Offset> =
        PARTS.filter { it != AirParts.boostControl || build[AirParts.induction].isTurbo }
            .associateWith { EngineArt.spot(it.id) }

    private val PARTS: List<Category<*>> = listOf(
        BlockParts.pistons, BlockParts.rods, BlockParts.crank, BlockParts.oiling, BlockParts.gasket,
        TopEndParts.head, TopEndParts.cams, TopEndParts.springs, TopEndParts.camGears,
        FuelParts.ignition, FuelParts.injectors, FuelParts.fuel, FuelParts.pump, FuelParts.ecu, FuelParts.radiator,
        AirParts.manifold, AirParts.throttle, AirParts.induction, AirParts.exhaustManifold, AirParts.exhaust,
        AirParts.nitrous, AirParts.intercooler, AirParts.boostControl,
    )

    /** The moving parts, by the assembly whose timing they follow. */
    private val MOVING: Map<Category<*>, String> = mapOf(
        BlockParts.pistons to TURN_FRAMES, BlockParts.rods to TURN_FRAMES, BlockParts.crank to TURN_FRAMES,
        TopEndParts.springs to CYCLE_FRAMES, TopEndParts.cams to CYCLE_FRAMES,
    )

    /**
     * Each part with nothing in front of it. That is how a part shows through a see-through engine. Parts that
     * have to be bought are not in the still picture, so they are also drawn here once fitted.
     */
    private fun Pen.partsAlone(scene: EngineScene) = PARTS.forEach { part ->
        val draw: Pen.() -> Unit = {
            val moves = MOVING[part]
            val name = "part_${part.id}"
            place(if (moves == null) name else EngineArt.frame(name, scene.frameOf(moves)))
        }
        if (scene.isAddedTo(part)) part(part, draw) else alone(part, draw)
    }

    private fun Pen.running(scene: EngineScene) {
        place("still")
        listOf(TURN_FRAMES, CYCLE_FRAMES).forEach { place(EngineArt.frame(it, scene.frameOf(it))) }
        cylinders.forEachIndexed { index, at ->
            val flash = scene.fire[index]
            if (flash > FAINTEST) dot(at.x, at.y, FLASH, Flame.copy(alpha = flash * FLASH_ALPHA))
        }
    }
}

private fun EngineScene.isAddedTo(part: Category<*>) = when (part) {
    AirParts.nitrous, AirParts.intercooler -> build.optionIn(part) > 0
    AirParts.boostControl -> build[AirParts.induction].isTurbo
    else -> false
}

/** Which picture of a moving assembly shows where the crank is now. */
private fun EngineScene.frameOf(assembly: String): Int {
    val count = EngineArt.frames(assembly)
    val cycle = if (assembly == TURN_FRAMES) CYCLE_DEGREES.toFloat() / 2 else CYCLE_DEGREES.toFloat()
    return ((crankAngle % cycle) / cycle * count).toInt().coerceIn(0, count - 1)
}

private fun Pen.place(name: String) {
    val image = EngineArt.picture(name)
    val corner = EngineArt.corner(name)
    picture(image, corner.x + image.width / 2f, corner.y + image.height / 2f, image.width.toFloat())
}

private const val TURN_FRAMES = "turn"
private const val CYCLE_FRAMES = "cycle"
private const val FLASH = 34f
private const val FLASH_ALPHA = 0.6f

internal const val ISO_CYLINDERS = 4

internal val IsoIron = Color(0xFF5A6470)
internal val IsoAlloy = Color(0xFF9AA6B2)
internal val IsoSteel = Color(0xFFC9D2DA)
internal val IsoBrass = Color(0xFFB9853A)
internal val IsoRubber = Color(0xFF2B323C)
internal val IsoBlue = Color(0xFF3F7FBF)
internal val IsoHot = Palette.Red
