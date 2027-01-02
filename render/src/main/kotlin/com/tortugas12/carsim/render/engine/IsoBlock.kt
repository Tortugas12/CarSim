package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.catalog.BlockParts
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

private const val THROW_3D = 40f
private const val ROD_3D = 130f
private const val PISTON = 30f

/** The oil pan and the far wall, behind the moving parts. */
internal fun Pen.isoBlockBack(scene: EngineScene) {
    piece(scene, BlockParts.oiling) {
        cuboid(IsoSpan(-205f, 205f), IsoSpan(-62f, 62f), IsoSpan(-90f, -50f), IsoPaint(IsoBrass))
    }
    rest { cuboid(IsoSpan(-210f, 210f), IsoSpan(-68f, -62f), IsoSpan(-50f, ISO_DECK - 6), IsoPaint(IsoIron,
        scene.casing(0.7f))) }
}

/** Crankshaft, rods and pistons, each cylinder where its own cycle puts it. */
internal fun Pen.isoBottomEnd(scene: EngineScene) = repeat(ISO_CYLINDERS) { index ->
    val angle = scene.cycleOf(index) * DEGREE
    val across = THROW_3D * sin(angle)
    val up = THROW_3D * cos(angle)
    val wrist = up + sqrt(ROD_3D * ROD_3D - across * across)
    val x = isoCylinderX(index)
    piece(scene, BlockParts.crank) {
        tube(11f, IsoSteel, listOf(xyz(x - 50, 0f, 0f), xyz(x - 18, 0f, 0f)))
        tube(9f, IsoAlloy, listOf(xyz(x - 18, 0f, 0f), xyz(x - 14, across, up), xyz(x + 14, across, up), xyz(x + 18,
            0f, 0f)))
        tube(11f, IsoSteel, listOf(xyz(x + 18, 0f, 0f), xyz(x + 50, 0f, 0f)))
    }
    piece(scene, BlockParts.rods) { tube(7f, IsoSteel, listOf(xyz(x, across, up), xyz(x, 0f, wrist))) }
    piece(scene, BlockParts.pistons) {
        drum(x, 0f, IsoSpan(wrist - 12, wrist + 30), PISTON, IsoAlloy)
        val flash = scene.fire[index]
        if (flash > FAINTEST) drum(x, 0f, IsoSpan(wrist + 30, wrist + 38), PISTON, Flame.copy(alpha = flash))
    }
}

/** The near walls, thin enough to see through, and the head gasket on the deck. */
internal fun Pen.isoBlockFront(scene: EngineScene) {
    rest { cuboid(IsoSpan(-210f, 210f), IsoSpan(62f, 68f), IsoSpan(-50f, ISO_DECK - 6), IsoPaint(IsoIron,
        scene.casing(0.28f))) }
    rest { nearEdge(-210f, 210f, ISO_DECK - 6) }
    piece(scene, BlockParts.gasket) {
        val color = if (scene.trouble.isGasketLifting) Palette.Red else Color(0xFF6E5A44)
        cuboid(IsoSpan(-212f, 212f), IsoSpan(-70f, 70f), IsoSpan(ISO_DECK - 6, ISO_DECK), IsoPaint(color, 0.8f))
    }
}

private fun Pen.nearEdge(from: Float, to: Float, top: Float) {
    val corners = listOf(iso(from, 68f, -50f), iso(to, 68f, -50f), iso(to, 68f, top), iso(from, 68f, top))
    corners.forEachIndexed { index, a ->
        val b = corners[(index + 1) % corners.size]
        line(a.x, a.y, b.x, b.y, IsoAlloy, 2f)
    }
}
