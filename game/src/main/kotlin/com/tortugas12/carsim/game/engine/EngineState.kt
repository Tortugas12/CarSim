package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.clamp
import com.tortugas12.carsim.sim.engine.EnginePoint
import kotlin.random.Random

/** What the engine is doing this instant. The engine view draws it, and [EngineLoop] moves it along. */
class EngineState {
    var isRunning = false
    var isBroken = false

    /** True when the engine pulls against the dyno. False when it revs freely. */
    var isLoaded = true
    var rpm = 0.0

    /** Where the pedal is, and where the throttle has got to, 0 to 1. */
    var pedal = 0.0
    var throttle = 0.0
    var load = 0.0

    /** Share of boost built, 0 to 1. */
    var spool = 0.0

    /** Coolant temperature in Celsius. */
    var coolant = WARM

    /** How hot the exhaust glows. 0 is cold, and 1 is flat out at 6,500 rpm. */
    var exhaustHeat = 0.0

    /** Share of firings that fail. */
    var misfire = 0.0
    var point: EnginePoint = EngineCar(Build()).point(PARKED_RPM, 0.0, WARM)

    /** Crank position in degrees, 0 to 720. */
    var crankAngle = 0.0
    var airFlow = 0.0
    var turboAngle = 0.0

    /** Seconds that have passed for the engine. Slow motion slows it. */
    var clock = 0.0

    /** Random wobble for this frame, from -0.5 to 0.5. */
    var jitterX = 0.0
    var jitterY = 0.0
    val warnings = Warnings()

    /** How cold it was at the start of this frame: 0 is warm, and 1 is freezing. */
    var chill = 0.0
        private set

    fun feelCold() {
        chill = clamp((COLD_BELOW - coolant) / CHILL_RANGE, 0.0, 1.0)
    }

    fun wobble(random: Random) {
        jitterX = random.nextDouble() - 0.5
        jitterY = random.nextDouble() - 0.5
    }

    fun isWorkingHard() = load > HARD_LOAD

    companion object {
        const val WARM = 88.0
        const val HARD_LOAD = 0.6
        private const val PARKED_RPM = 900.0
        private const val COLD_BELOW = 70
        private const val CHILL_RANGE = 80
    }
}

/** What the engine is complaining about right now. */
class Warnings {
    var knock = 0.0
        private set
    var valveFloat = 0.0
        private set
    var isLean = false
        private set
    var isGasketLifting = false
        private set
    var isClutchSlipping = false
        private set
    var isOverloaded = false
        private set
    var isHot = false
        private set

    /** True when it is being worked hard with cold oil, which adds wear. */
    var isColdAbuse = false

    /** How hard the engine shakes on its mounts. */
    var shake = 0.0
        private set

    fun update(engine: EngineState, clutchLimit: Double) {
        val point = engine.point
        val hard = engine.isWorkingHard()
        knock = if (hard) point.knock else 0.0
        valveFloat = point.valveFloat
        isLean = hard && point.lambda > LEAN
        isGasketLifting = hard && point.headLift > 1
        isClutchSlipping = hard && point.torque > clutchLimit
        isHot = engine.coolant > HOT
        isOverloaded = hard && point.bottomEndLoad > 1
        shake = engine.misfire * MISFIRE_SHAKE + minOf(MOST_KNOCK_SHAKE, knock * KNOCK_SHAKE) +
            if (isOverloaded) OVERLOAD_SHAKE else 0.0
    }

    private companion object {
        const val LEAN = 0.98
        const val HOT = 108
        const val MISFIRE_SHAKE = 9
        const val KNOCK_SHAKE = 0.7
        const val MOST_KNOCK_SHAKE = 3.0
        const val OVERLOAD_SHAKE = 2.0
    }
}
