package com.tortugas12.carsim.render.engine

import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import kotlin.math.cos
import kotlin.math.sin

/** The head with its valve gear and plugs. */
internal fun Pen.isoTopEnd(scene: EngineScene) {
    piece(scene, TopEndParts.head) {
        cuboid(IsoSpan(-210f, 210f), IsoSpan(-66f, 66f), IsoSpan(ISO_DECK, 286f), IsoPaint(IsoAlloy,
            scene.casing(0.45f)))
    }
    piece(scene, TopEndParts.springs) { springs(scene) }
    piece(scene, TopEndParts.cams) { cams(scene) }
    piece(scene, TopEndParts.camGears) {
        listOf(-34f, 34f).forEach { gear(scene, it) }
    }
    piece(scene, FuelParts.ignition) {
        repeat(ISO_CYLINDERS) {
            val spark = if (scene.fire[it] > FAINTEST) Flame else IsoSteel
            tube(8f, spark, listOf(xyz(isoCylinderX(it), 0f, 318f), xyz(isoCylinderX(it), 0f, 358f)))
        }
        tube(5f, IsoRubber, listOf(xyz(-150f, 0f, 362f), xyz(150f, 0f, 362f)))
    }
}

private fun Pen.springs(scene: EngineScene) = repeat(ISO_CYLINDERS) { index ->
    val cycle = scene.cycleOf(index)
    listOf(-34f to valveLift(cycle, 345f, 590f), 34f to valveLift(cycle, 130f, 375f)).forEach { (y, lift) ->
        val x = isoCylinderX(index)
        tube(4f, IsoSteel, listOf(xyz(x, y, 250f - lift * 12), xyz(x, y, 308f - lift * 12)))
        tube(8f, IsoBlue, listOf(xyz(x, y, 290f - lift * 12), xyz(x, y, 300f - lift * 12)))
    }
}

private fun Pen.cams(scene: EngineScene) {
    val turn = scene.crankAngle / 2 * DEGREE
    listOf(-34f, 34f).forEach { y ->
        tube(8f, IsoAlloy, listOf(xyz(-215f, y, 320f), xyz(228f, y, 320f)))
        repeat(ISO_CYLINDERS) {
            val angle = turn + it * QUARTER
            val x = isoCylinderX(it)
            tube(9f, IsoSteel, listOf(xyz(x, y, 320f), xyz(x, y + 13 * sin(angle), 320f - 13 * cos(angle))))
        }
    }
}

private const val QUARTER = 1.5708f

private fun Pen.gear(scene: EngineScene, y: Float) {
    val center = iso(232f, y, 320f)
    dot(center.x, center.y, 27f, IsoRubber, edge = 3f)
    val turn = scene.crankAngle / 2 * DEGREE
    repeat(SPOKES) {
        val angle = turn + it * QUARTER * 4 / SPOKES
        line(center.x, center.y, center.x + 23 * cos(angle), center.y + 23 * sin(angle), Palette.Ink, 4f)
    }
}

private const val SPOKES = 6
