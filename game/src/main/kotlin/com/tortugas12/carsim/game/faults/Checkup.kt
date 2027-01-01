package com.tortugas12.carsim.game.faults

import com.tortugas12.carsim.game.withCommas
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.effectiveTune
import com.tortugas12.carsim.sim.engine.Dyno
import com.tortugas12.carsim.sim.engine.EnginePoint
import com.tortugas12.carsim.sim.engine.WheelPoint

/** A mixture leaner than this, compared with ideal, is further off than the target explains. */
fun leanLimit(build: Build) = effectiveTune(build)[Setting.Mixture] / EnginePoint.GASOLINE_RATIO + LEAN_MARGIN

private const val LEAN_MARGIN = 0.02

/** A full pull of one car, with quick ways to ask about it. */
internal class Checkup(val build: Build) {
    val points: List<WheelPoint> = Dyno.pull(build).points
    val leanLimit = leanLimit(build)

    operator fun <S : PartSpec> get(category: Category<S>) = build[category]

    fun first(test: (EnginePoint) -> Boolean) = points.find { test(it.engine) }?.engine

    fun most(value: (EnginePoint) -> Double) = points.maxOf { value(it.engine) }
}

internal val EnginePoint.rpmText get() = withCommas(rpm)

/** Finds everything wrong with a car, in the order the player should hear about it. */
object FaultFinder {
    fun check(build: Build): List<FoundFault> {
        val checkup = Checkup(build)
        return EngineFaults(checkup).find() + SupplyFaults(checkup).find() + ChassisFaults(checkup).find() +
            listOfNotNull(HeatFaults.exhaust(checkup), HeatFaults.overheating(checkup))
    }
}
