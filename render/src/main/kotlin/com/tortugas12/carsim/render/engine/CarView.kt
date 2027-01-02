package com.tortugas12.carsim.render.engine

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.catalog.ChassisParts
import com.tortugas12.carsim.sim.catalog.DriveParts

private const val FRONT = 220f
private const val REAR = -220f
private const val TRACK = 130f

/** The whole car, see-through, for the gearbox and suspension settings. */
object CarView : EngineDrawing {
    override val width = 880f
    override val height = 600f
    private val middle = Offset(440f, 330f)
    override val cylinders = List(ISO_CYLINDERS) { middle + iso(FRONT, 0f, 60f) }

    override fun draw(pen: Pen, scene: EngineScene) = pen.at(middle.x, middle.y) {
        listOf(REAR, FRONT).forEach { corner(scene, it, -TRACK) }
        driveline(scene)
        listOf(REAR, FRONT).forEach { corner(scene, it, TRACK) }
        bars(scene)
        rest { body() }
    }

    override fun places(build: Build): Map<Category<*>, Offset> = mapOf<Category<*>, Offset>(
        DriveParts.gearbox to iso(70f, 0f, 30f),
        DriveParts.differential to iso(REAR, 0f, 0f),
        DriveParts.driveshaft to iso(-80f, 0f, 10f),
        ChassisParts.tires to iso(FRONT, TRACK, 0f),
        ChassisParts.dampers to iso(REAR, TRACK, 60f),
        ChassisParts.swayBars to iso(FRONT, 0f, 30f),
        ChassisParts.alignment to iso(FRONT, TRACK - 30, -10f),
    ).mapValues { it.value + middle }
}

private fun Pen.corner(scene: EngineScene, x: Float, y: Float) {
    piece(scene, ChassisParts.tires) {
        val center = iso(x, y, 0f)
        at(center.x, center.y, -30f, scaleX = 0.6f, scaleY = 1f) {
            dot(0f, 0f, 66f, IsoRubber, edge = 3f)
            dot(0f, 0f, 36f, IsoAlloy, edge = 3f)
            dot(0f, 0f, 9f, IsoRubber)
        }
    }
    val inward = if (y > 0) y - 45 else y + 45
    piece(scene, ChassisParts.alignment) { tube(7f, IsoSteel, listOf(xyz(x, y * 0.4f, -14f), xyz(x, inward, -14f))) }
    piece(scene, ChassisParts.dampers) {
        tube(8f, IsoIron, listOf(xyz(x, inward, -14f), xyz(x, inward, 110f)))
        val coil = List(COILS) { xyz(x + if (it % 2 == 0) -16f else 16f, inward, it * 12f) }
        tube(4f, IsoHot, coil)
    }
}

private const val COILS = 9

private fun Pen.driveline(scene: EngineScene) {
    rest { cuboid(IsoSpan(130f, 260f), IsoSpan(-45f, 45f), IsoSpan(0f, 80f), IsoPaint(IsoIron, 0.8f)) }
    piece(scene, DriveParts.gearbox) { cuboid(IsoSpan(20f, 130f), IsoSpan(-32f, 32f), IsoSpan(0f, 55f),
        IsoPaint(IsoAlloy)) }
    piece(scene, DriveParts.driveshaft) { tube(9f, IsoSteel, listOf(xyz(20f, 0f, 20f), xyz(REAR, 0f, 0f))) }
    piece(scene, DriveParts.differential) {
        drum(REAR, 0f, IsoSpan(-20f, 30f), 30f, IsoBrass)
        tube(8f, IsoSteel, listOf(xyz(REAR, -TRACK, 0f), xyz(REAR, TRACK, 0f)))
    }
}

private fun Pen.bars(scene: EngineScene) = piece(scene, ChassisParts.swayBars) {
    listOf(REAR, FRONT).forEach {
        val side = TRACK - 50
        tube(5f, IsoBlue, listOf(xyz(it, -side, 5f), xyz(it + 40, -side + 25, 30f), xyz(it + 40, side - 25, 30f),
            xyz(it, side, 5f)))
    }
}

/** Just the outline of the shell. */
private fun Pen.body() {
    val side = listOf(
        -320f to 30f, -310f to 110f, -200f to 125f, -120f to 200f, 60f to 200f, 150f to 125f, 310f to 105f,
        330f to 30f,
    )
    listOf(-TRACK, TRACK).forEach { y ->
        val path = Path()
        side.forEachIndexed { index, (x, z) ->
            val at = iso(x, y, z)
            if (index == 0) path.moveTo(at.x, at.y) else path.lineTo(at.x, at.y)
        }
        shape(path, Line(IsoAlloy.copy(alpha = 0.55f), 3f))
    }
    side.forEach { (x, z) ->
        val a = iso(x, -TRACK, z)
        val b = iso(x, TRACK, z)
        line(a.x, a.y, b.x, b.y, IsoAlloy.copy(alpha = 0.3f), 2f)
    }
}
