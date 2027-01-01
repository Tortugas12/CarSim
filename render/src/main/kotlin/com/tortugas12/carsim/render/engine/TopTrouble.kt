package com.tortugas12.carsim.render.engine

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import com.tortugas12.carsim.render.Line
import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.render.Plume
import com.tortugas12.carsim.render.burst
import com.tortugas12.carsim.render.colorOf
import com.tortugas12.carsim.render.cross
import com.tortugas12.carsim.render.curve
import com.tortugas12.carsim.render.glow
import com.tortugas12.carsim.render.plume
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.FuelParts

private val FUEL_NAMES = listOf("91", "100", "E85", "93")
private val GASKET_STEAM = Plume(0f, -80f, 6, 22f, Steam, 0.7f)
private val BOILING = Plume(50f, -150f, 9, 26f, Steam, 0.7f)

/** What is bolted to the wall behind the engine: computer, nitrous and fuel. */
internal fun Pen.firewall(shape: TopShape) {
    val build = shape.build
    part(FuelParts.ecu) { computer(shape) }
    part(AirParts.nitrous) { if (build.optionIn(AirParts.nitrous) > 0) nitrousBottle(shape) }
    part(FuelParts.fuel) {
        val isPump = build.optionIn(FuelParts.fuel) == 0
        box(700f, 138f, 66f, 46f, 8f, if (isPump) Palette.Shaft else build.colorOf(FuelParts.fuel))
        words(build.pick(FuelParts.fuel, FUEL_NAMES), 733f, 167f, 18f, Palette.Edge)
    }
}

private fun Pen.computer(shape: TopShape) {
    val isStock = shape.build.optionIn(FuelParts.ecu) == 0
    box(690f, 34f, 76f, 54f, 5f, if (isStock) Palette.Shaft else shape.build.colorOf(FuelParts.ecu))
    block(700f, 46f, 56f, 20f, Color(0xFF191D1E))
    val isUpset = shape.scene.trouble.knock > 0.7f || shape.scene.misfire > 0.02f
    block(704f, 73f, 8f, 7f, if (isUpset) Palette.Red else Color(0xFF58B368))
    words("ECU", 728f, 61f, 15f, Palette.Ink)
    val wire = Path().apply {
        moveTo(690f, 70f)
        quadraticTo(640f, 70f, 592f, 120f)
    }
    shape(wire, Line(Palette.PlugLead, 4f))
}

private fun Pen.nitrousBottle(shape: TopShape) {
    box(700f, 334f, 34f, 92f, 15f, Color(0xFF3F6FD0))
    box(710f, 322f, 14f, 14f, 3f, Palette.Alloy)
    at(717f, 380f, -90f) { words("N2O", 0f, 5f, 17f, Color.White) }
    val end = 34 + if (shape.hasOwnThrottles) 10f else shape.plenumDrop
    shape(curve(717f, 322f, 717f, 140f, 640f, 20f, 190f, end), Line(Color(0xFF8FB3FF), 4f))
}

/** Air entering each open cylinder, then everything that is going wrong. */
internal fun Pen.topTrouble(shape: TopShape) = rest {
    val scene = shape.scene
    repeat(4) { cylinder ->
        val isFilling = scene.load > 0.05f && scene.cycleOf(cylinder) > 345 && scene.cycleOf(cylinder) < 590
        if (isFilling) {
            repeat(3) { dot ->
                val along = (dot / 3f + scene.airFlow * 3) % 1
                dot(topCylinder(cylinder), 118 + along * 74, 3.5f, Palette.Cool.copy(alpha = 0.9f))
            }
        }
    }
    repeat(4) { topCylinderTrouble(scene, it) }
    if (scene.trouble.isGasketLifting) {
        for (x in listOf(220f, 380f, 540f)) {
            plume(x, 196f, GASKET_STEAM, scene.clock + x)
            plume(x, 330f, GASKET_STEAM.copy(toY = 80f), scene.clock + x)
        }
    }
    if (scene.trouble.isHot) plume(76f, 200f, BOILING, scene.clock * 0.8f)
}

private fun Pen.topCylinderTrouble(scene: EngineScene, cylinder: Int) {
    val x = topCylinder(cylinder)
    val missed = scene.missed[cylinder]
    if (missed > FAINTEST) {
        val red = Line(Flame.copy(alpha = missed), 8f)
        ring(x, 262f, 34f, red)
        cross(x, 262f, 13f, 13f, red)
        // Unburned fuel lights up in the exhaust.
        val flare = glow(x, 352f, 40f, 0f to Color(255, 220, 120).copy(alpha = missed), 1f to Color(0x00FF5A1E))
        block(x - 40, 312f, 80f, 80f, flare)
    }
    val angle = scene.cycleOf(cylinder)
    if (scene.trouble.knock > 0.5f && angle < 200) burst(x, 262f, 24 + angle * 0.12f, scene.clock, 1.2f - angle / 200)
}
