package com.tortugas12.carsim.game.race

import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.race.RaceCar
import kotlin.random.Random

/** The engine while the car waits at the line. Gas raises the revs, and letting go drops them. */
internal class StagingEngine(car: RaceCar, private val random: Random) {
    private val inertia = 1 + car.build[DriveParts.flywheel].inertia * FLYWHEEL_EFFECT
    private val hasLaunchControl = checkNotNull(car.drag).hasLaunchControl
    private val highest = if (hasLaunchControl) minOf(car.launchRpm, car.revLimit) else car.revLimit
    var rpm = IDLE
        private set

    /** True in a frame where the limiter cut in. */
    var isOnLimiter = false
        private set

    /** Returns the damage done by bouncing off the limiter. Launch control does none. */
    fun advance(seconds: Double, isGasDown: Boolean): Double {
        rpm += (if (isGasDown) RISE else -FALL) / inertia * seconds
        isOnLimiter = rpm > highest
        if (isOnLimiter) rpm = highest - LEAST_DROP - random.nextDouble() * DROP_RANGE
        rpm = maxOf(IDLE + random.nextDouble() * IDLE_RANGE, rpm)
        return if (isOnLimiter && !hasLaunchControl) seconds * LIMITER_DAMAGE else 0.0
    }

    private companion object {
        const val IDLE = 900.0
        const val IDLE_RANGE = 20
        const val FLYWHEEL_EFFECT = 6
        const val RISE = 3300.0
        const val FALL = 2300.0
        const val LEAST_DROP = 60
        const val DROP_RANGE = 140
        const val LIMITER_DAMAGE = 2
    }
}
