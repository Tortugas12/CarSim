package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import com.tortugas12.carsim.game.engine.Puff
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.Plume
import com.tortugas12.carsim.render.burst
import com.tortugas12.carsim.render.cross
import com.tortugas12.carsim.render.outline
import com.tortugas12.carsim.render.plume

private val GASKET_STEAM = Plume(130f, -46f, 9, 24f, Steam, 0.75f)
private val BOILING = Plume(50f, -130f, 6, 18f, Steam)

/** Smoke, steam, misfires, knock and the hole in a destroyed engine. */
internal fun Pen.frontTrouble(shape: FrontShape) = rest {
    val scene = shape.scene
    scene.puffs.forEach { puff(it, if (shape.hasTurbo) TURBO_X + 16 else 226f) }
    val missed = scene.missed.first()
    if (missed > FAINTEST) rawFuel(shape, missed)
    frontKnock(shape)
    steam(scene)
    if (scene.trouble.isBroken) holeInBlock(shape)
}

private fun Pen.frontKnock(shape: FrontShape) {
    val scene = shape.scene
    if (scene.trouble.knock <= 0.5f || shape.angle >= 200) return
    val side = if (scene.flicker > 0.5f) -34f else 34f
    burst(side, shape.crown - 12, 20 + shape.angle * 0.18f, scene.clock, 1.2f - shape.angle / 200)
}

private fun Pen.steam(scene: EngineScene) = listOf(-1, 1).forEach { side ->
    if (scene.trouble.isGasketLifting) {
        plume(side * 104f, 58f, GASKET_STEAM.copy(toX = side * GASKET_STEAM.toX), scene.clock)
    }
    if (scene.trouble.isHot) plume(side * 90f, 74f, BOILING.copy(toX = side * BOILING.toX), scene.clock * 0.7f)
}

private fun Pen.puff(puff: Puff, tailX: Float) {
    val life = puff.life.toFloat().coerceIn(0f, 1f)
    val color = when {
        puff.isFlame -> Color(255, 120 + (life * 80).toInt(), 50).copy(alpha = life)
        puff.isOily -> Color(150, 160, 175).copy(alpha = life * 0.3f)
        else -> Color(120, 122, 118).copy(alpha = life * 0.3f)
    }
    dot(tailX + puff.x.toFloat(), 458 + puff.y.toFloat(), puff.radius.toFloat(), color)
}

/** A cylinder that did not fire. Raw fuel stays inside, then leaves through the exhaust. */
private fun Pen.rawFuel(shape: FrontShape, strength: Float) {
    val crown = shape.crown
    block(-BORE, 58f, BORE * 2, (crown - 58).coerceAtLeast(0f), RawFuel.copy(alpha = 0.5f * strength))
    val depth = (crown - 70).coerceAtLeast(20f)
    repeat(12) { index ->
        val y = 66 + (index * 53 + shape.scene.clock * 60) % depth
        dot(-50f + index * 37 % 101, y, 4f, Color(190, 235, 240).copy(alpha = strength))
    }
    val red = Line(Flame.copy(alpha = strength), 8f)
    frame(-BORE - 8, 50f, BORE * 2 + 16, 196f, red)
    cross(0f, 42f, 15f, 14f, red.copy(width = 7f))
    plume(84f, 22f, Plume(120f, 10f, 6, 15f, RawFuel, strength * 0.7f), shape.scene.clock)
}

private fun Pen.holeInBlock(shape: FrontShape) = at(118f, 330f, -0.35f / DEGREE) {
    val hole = outline(0f, -46f, 22f, -30f, 12f, -8f, 34f, 8f, 8f, 18f, 16f, 44f, -18f, 30f, -30f, 4f, -14f, -18f)
    solid(hole, Color(0xFF0A0B0B), edge = 0f)
    shape(hole, Line(Palette.Red, 4f))
    block(-4f, -7f, 74f, 14f, shape.rodColors.second)
}
