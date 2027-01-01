package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.game.faults.leanLimit
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Driveline
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.TopEndParts
import com.tortugas12.carsim.sim.effectiveTune
import com.tortugas12.carsim.sim.engine.Conditions
import com.tortugas12.carsim.sim.engine.EngineModel
import com.tortugas12.carsim.sim.engine.Starting

private const val NO_TURBO_DELAY = 0.05
private const val FLYWHEEL_EFFECT = 7
private const val CRANK_EFFECT = 4
private const val DRAG_CAMS = 3

/** Warm idle rpm and how unsteady it is, for each cam option. */
private val IDLE_RPM = listOf(880.0, 950.0, 1080.0, 1250.0, 980.0)
private val IDLE_WOBBLE = listOf(12.0, 25.0, 60.0, 120.0, 30.0)

/** The car on the engine stand, with the values that stay the same until a part changes. */
class EngineCar(
    val build: Build,
    /** True while the player is only trying a part. A preview never wears the real engine. */
    val isPreview: Boolean = false,
) {
    private val model = EngineModel(build)
    private val cams = build.optionIn(TopEndParts.cams)
    private val induction = build[AirParts.induction]

    val revLimit = effectiveTune(build)[Setting.RevLimit]
    val idleRpm = IDLE_RPM[cams]
    val idleWobble = IDLE_WOBBLE[cams]
    val hasDragCams = cams == DRAG_CAMS

    /** Seconds the turbo takes to respond. */
    val boostDelay = if (induction.makesBoost) induction.lag else NO_TURBO_DELAY
    val spinningMass = 1 + build[DriveParts.flywheel].inertia * FLYWHEEL_EFFECT +
        build[BlockParts.crank].inertia * CRANK_EFFECT
    val clutchLimit = build[DriveParts.clutch].torqueLimit
    val cooling = build[FuelParts.radiator].capacity
    val plugSpark = Starting.spark(build)
    val drivelineEfficiency = Driveline.efficiency(build)
    val leanLimit = leanLimit(build)

    fun point(rpm: Double, spool: Double, coolant: Double) = model.point(Conditions(rpm, spool, coolant))

    fun startUp(coolant: Double) = Starting.startUp(build, coolant)
}
