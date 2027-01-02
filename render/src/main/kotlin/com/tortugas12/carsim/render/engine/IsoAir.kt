package com.tortugas12.carsim.render.engine

import com.tortugas12.carsim.render.Palette
import com.tortugas12.carsim.render.Pen
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.FuelParts

/** Everything on the far side: the fuel system, the computer and the intake. */
internal fun Pen.isoIntake(scene: EngineScene) {
    piece(scene, FuelParts.fuel) { cuboid(IsoSpan(-310f, -250f), IsoSpan(-200f, -140f), IsoSpan(0f, 80f),
        IsoPaint(IsoBrass)) }
    piece(scene, FuelParts.pump) {
        drum(-210f, -170f, IsoSpan(0f, 60f), 20f, IsoAlloy)
        tube(5f, IsoRubber, listOf(xyz(-250f, -170f, 30f), xyz(-150f, -130f, 140f), xyz(-150f, -108f, 262f)))
    }
    piece(scene, FuelParts.ecu) { cuboid(IsoSpan(140f, 225f), IsoSpan(-215f, -165f), IsoSpan(225f, 262f),
        IsoPaint(IsoBlue)) }
    piece(scene, AirParts.manifold) {
        repeat(ISO_CYLINDERS) {
            val x = isoCylinderX(it)
            tube(17f, IsoAlloy, listOf(xyz(x, -62f, 250f), xyz(x, -120f, 285f), xyz(x, -160f, 288f)))
        }
        tube(30f, IsoSteel, listOf(xyz(-170f, -165f, 290f), xyz(170f, -165f, 290f)))
    }
    piece(scene, FuelParts.injectors) {
        repeat(ISO_CYLINDERS) { tube(7f, IsoBrass, listOf(xyz(isoCylinderX(it), -108f, 262f), xyz(isoCylinderX(it),
            -92f, 292f))) }
        tube(5f, IsoBrass, listOf(xyz(-150f, -108f, 262f), xyz(150f, -108f, 262f)))
    }
    piece(scene, AirParts.throttle) {
        tube(22f, IsoIron, listOf(xyz(170f, -165f, 290f), xyz(225f, -165f, 290f)))
        tube(26f, IsoAlloy, listOf(xyz(210f, -165f, 290f), xyz(218f, -165f, 290f)))
    }
}

/** The exhaust side, which is nearest: manifold, boost, pipe and nitrous. */
internal fun Pen.isoExhaust(scene: EngineScene) {
    piece(scene, AirParts.exhaustManifold) {
        repeat(ISO_CYLINDERS) {
            val x = isoCylinderX(it)
            tube(13f, scene.exhaustColor, listOf(xyz(x, 66f, 250f), xyz(x, 112f, 226f), xyz(x * 0.25f, 135f, 130f)))
        }
    }
    piece(scene, AirParts.exhaust) {
        tube(17f, IsoAlloy, listOf(xyz(0f, 138f, 125f), xyz(-20f, 142f, -20f), xyz(-320f, 142f, -20f)))
        tube(27f, IsoIron, listOf(xyz(-270f, 142f, -20f), xyz(-180f, 142f, -20f)))
    }
    induction(scene)
    piece(scene, AirParts.nitrous) {
        if (scene.build.optionIn(AirParts.nitrous) > 0 || AirParts.nitrous in scene.focus) {
            drum(-270f, 130f, IsoSpan(-10f, 110f), 24f, IsoBlue)
        }
    }
}

private fun Pen.induction(scene: EngineScene) {
    val charger = scene.build[AirParts.induction]
    val path = listOf(xyz(40f, 190f, 90f), xyz(225f, 150f, 90f), xyz(285f, 40f, 290f), xyz(225f, -165f, 290f))
    piece(scene, AirParts.induction) {
        when {
            charger.isTurbo -> {
                val center = iso(40f, 190f, 90f)
                dot(center.x, center.y, charger.size.toFloat() * 0.62f, IsoIron, edge = 3f)
                dot(center.x, center.y, charger.size.toFloat() * 0.3f, IsoRubber, edge = 2f)
                rotor(scene, center.x, center.y, charger.size.toFloat() * 0.28f)
            }
            charger.isSupercharger -> cuboid(IsoSpan(-90f, 90f), IsoSpan(110f, 170f), IsoSpan(150f, 215f),
                IsoPaint(IsoSteel))
            else -> drum(225f, -165f, IsoSpan(320f, 372f), 30f, IsoHot)
        }
        if (charger.isTurbo) tube(12f, IsoSteel, path)
    }
    if (charger.isTurbo) {
        piece(scene, AirParts.boostControl) { cuboid(IsoSpan(20f, 62f), IsoSpan(176f, 200f), IsoSpan(160f, 186f),
            IsoPaint(IsoBlue)) }
    }
}

private fun Pen.rotor(scene: EngineScene, x: Float, y: Float, radius: Float) = at(x, y, scene.turboAngle) {
    repeat(BLADES) { at(0f, 0f, it * 360f / BLADES) { line(0f, 0f, radius, 0f, Palette.Ink, 3f) } }
}

private const val BLADES = 7

/** The radiator and intercooler at the front of the engine. */
internal fun Pen.isoFront(scene: EngineScene) {
    piece(scene, FuelParts.radiator) {
        tube(10f, scene.waterColor, listOf(xyz(210f, 40f, 250f), xyz(330f, 40f, 200f)))
        cuboid(IsoSpan(320f, 340f), IsoSpan(-70f, 110f), IsoSpan(40f, 200f), IsoPaint(IsoIron, 0.9f))
    }
    if (scene.build.optionIn(AirParts.intercooler) > 0 || AirParts.intercooler in scene.focus) {
        piece(scene, AirParts.intercooler) { cuboid(IsoSpan(290f, 318f), IsoSpan(-40f, 150f), IsoSpan(-30f, 40f),
            IsoPaint(IsoSteel)) }
    }
}
