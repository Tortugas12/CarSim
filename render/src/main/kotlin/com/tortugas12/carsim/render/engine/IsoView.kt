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

    /** Reads the running engine's pictures ahead, so that it does not stutter on its first turn. */
    fun preload(build: Build) {
        EngineArt.picture(baseName(build))
        shown(build).forEach { part ->
            val name = "o_${part.id}_${build.optionIn(part)}"
            val assembly = MOVING[part]
            if (assembly == null) {
                EngineArt.picture(name)
            } else {
                repeat(EngineArt.frames(assembly)) { EngineArt.picture(EngineArt.frame(name, it)) }
            }
        }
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

    /** The parts in the picture of this build: bought extras only once bought, boost control only with a turbo. */
    private fun shown(build: Build) = PARTS.filter { part ->
        when (part) {
            AirParts.nitrous, AirParts.intercooler -> build.optionIn(part) > 0
            AirParts.boostControl -> build[AirParts.induction].isTurbo
            else -> true
        }
    }

    /** What no part choice changes, which cleans up as more parts are replaced. */
    private fun baseName(build: Build): String {
        val replaced = PARTS.count { build.optionIn(it) > 0 }
        return "base_" + CLEANER_AT.count { replaced >= it }
    }

    /**
     * Each part with nothing in front of it. That is how a part shows through a see-through engine. A part that is
     * not on the car yet shows as its first choice.
     */
    private fun Pen.partsAlone(scene: EngineScene) {
        val fitted = shown(scene.build)
        PARTS.forEach { part ->
            val choice = scene.build.optionIn(part)
            alone(part) { part("p", part, if (part in fitted) choice else maxOf(choice, 1), scene) }
        }
    }

    private fun Pen.running(scene: EngineScene) {
        place(baseName(scene.build))
        val (moving, still) = shown(scene.build).partition { it in MOVING }
        (still + moving).forEach { part("o", it, scene.build.optionIn(it), scene) }
        cylinders.forEachIndexed { index, at ->
            val flash = scene.fire[index]
            if (flash > FAINTEST) dot(at.x, at.y, FLASH, Flame.copy(alpha = flash * FLASH_ALPHA))
        }
    }

    /** One choice of a part: "o" as it looks in the engine, "p" with nothing in front of it. */
    private fun Pen.part(kind: String, part: Category<*>, choice: Int, scene: EngineScene) {
        val name = "${kind}_${part.id}_$choice"
        val assembly = MOVING[part]
        place(if (assembly == null) name else EngineArt.frame(name, scene.frameOf(assembly)))
    }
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

/** How many replaced parts it takes to reach each cleaner stage of the rest of the engine. */
private val CLEANER_AT = listOf(5, 12)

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
