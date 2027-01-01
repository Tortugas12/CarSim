package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.Plume
import com.tortugas12.carsim.render.burst
import com.tortugas12.carsim.render.colorOf
import com.tortugas12.carsim.render.cross
import com.tortugas12.carsim.render.plume
import com.tortugas12.carsim.sim.catalog.BlockParts

private const val BROKEN_CYLINDER = 2
private val CLUTCH_SMOKE = Plume(24f, -120f, 8, 20f, Color(150, 140, 130), 0.7f)
private val BOILING = Plume(34f, -110f, 9, 24f, Steam, 0.7f)

/** What is wrong inside one cylinder: raw fuel, knock, or a rod through the block. */
internal fun Pen.cylinderTrouble(shape: SideShape, piston: SidePiston, index: Int) {
    val trouble = shape.scene.trouble
    if (piston.missed > FAINTEST) sideRawFuel(piston, shape.scene.clock)
    if (trouble.knock > 0.5f && piston.angle < 200 && !piston.isDead) {
        val side = if (index % 2 == 1) 20 else -20
        val y = maxOf(DECK + 18, piston.crown - 10)
        burst(piston.x + side, y, 15 + piston.angle * 0.13f, shape.scene.clock, 1.2f - piston.angle / 200)
    }
    if (trouble.isBroken && index == BROKEN_CYLINDER) {
        box(piston.x - 30, SIDE_CRANK_Y - 76, 60f, 44f, 4f, Color(0xFF0A0B0B))
        at(piston.x, SIDE_CRANK_Y - 52, 0.9f / DEGREE) {
            box(-8f, -44f, 16f, 80f, 4f, shape.build.colorOf(BlockParts.rods))
        }
    }
}

private fun Pen.sideRawFuel(piston: SidePiston, clock: Float) {
    val left = piston.x - SIDE_BORE
    val depth = (piston.crown - DECK - 3).coerceAtLeast(0f)
    block(left, DECK + 3, SIDE_BORE * 2, depth, RawFuel.copy(alpha = 0.55f * piston.missed))
    repeat(8) { index ->
        val y = DECK + 10 + (index * 41 + clock * 50) % (depth - 9).coerceAtLeast(14f)
        dot(piston.x - 34 + index * 29 % 70, y, 3.5f, Color(200, 240, 245).copy(alpha = piston.missed))
    }
    frame(left - 5, DECK, SIDE_BORE * 2 + 10, 186f, Line(Flame.copy(alpha = piston.missed), 7f))
}

/** Crosses on dead plugs, steam and clutch smoke. */
internal fun Pen.sideTrouble(shape: SideShape) = rest {
    val scene = shape.scene
    scene.missed.forEachIndexed { index, missed ->
        if (missed > FAINTEST) cross(sideCylinder(index), 159f, 13f, 13f, Line(Flame.copy(alpha = missed), 7f))
    }
    if (scene.trouble.isGasketLifting) {
        for (x in listOf(170f, 300f, 430f, 560f)) {
            plume(x, DECK - 2, Plume((x - 365) * 0.25f, -120f, 7, 24f, Steam, 0.75f), scene.clock + x)
        }
    }
    if (scene.trouble.isHot) plume(34f, 112f, BOILING, scene.clock * 0.8f)
    if (scene.trouble.isClutchSlipping) {
        plume(622f, SIDE_CRANK_Y - 66, CLUTCH_SMOKE, scene.clock)
        val glow = Color(255, 140, 40).copy(alpha = 0.35f + 0.3f * scene.flicker)
        block(608f, SIDE_CRANK_Y - 68, 26f, 136f, glow)
    }
}
