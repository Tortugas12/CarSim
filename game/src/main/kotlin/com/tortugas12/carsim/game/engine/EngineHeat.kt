package com.tortugas12.carsim.game.engine

/** Warms and cools the engine, and adds up the wear. */
internal class EngineHeat(private val room: EngineRoom) {
    private val engine = room.engine

    fun update(slice: Slice) {
        if (engine.isRunning) warm(slice.engine) else coolDown(slice.real)
        val glow = engine.load * engine.rpm / FULL_GLOW_RPM
        engine.exhaustHeat += (glow - engine.exhaustHeat) * slice.engine * GLOW_SPEED
    }

    private fun warm(seconds: Double) {
        val kilowatts = maxOf(0.0, engine.point.torque) * engine.rpm / NM_RPM_PER_KILOWATT * engine.load
        if (engine.coolant < THERMOSTAT) {
            engine.coolant += (WARM_UP + kilowatts * WARM_UP_PER_KILOWATT) * seconds
            return
        }
        val fan = if (engine.load < RESTING_LOAD && engine.coolant > FAN_ABOVE) FAN_COOLING else 0.0
        val shed = room.car.cooling * (engine.coolant - THERMOSTAT) * SHED_RATE
        engine.coolant =
            maxOf(THERMOSTAT, engine.coolant + (kilowatts * HEAT_PER_KILOWATT - shed - fan) * seconds)
    }

    private fun coolDown(seconds: Double) {
        engine.coolant += (room.morning.celsius - engine.coolant) * minOf(1.0, seconds / COOLING_SECONDS)
    }

    /** Wear from this slice, in percent. Cold oil and hard work is one way to earn it. */
    fun wear(seconds: Double): Double {
        val isCold = engine.isRunning && engine.chill > COLD && engine.isWorkingHard()
        engine.warnings.isColdAbuse = isCold
        if (!engine.isRunning || room.isHarmless) return 0.0
        val strain = if (engine.isWorkingHard()) engine.point.damage * engine.load * STAND_SHARE else 0.0
        return (strain + if (isCold) engine.chill * COLD_WEAR else 0.0) * seconds
    }

    private companion object {
        const val FULL_GLOW_RPM = 6500
        const val GLOW_SPEED = 0.5
        const val NM_RPM_PER_KILOWATT = 9549
        const val THERMOSTAT = 82.0
        const val WARM_UP = 1.1
        const val WARM_UP_PER_KILOWATT = 0.05
        const val RESTING_LOAD = 0.1
        const val FAN_ABOVE = 88
        const val FAN_COOLING = 0.5
        const val SHED_RATE = 0.02
        const val HEAT_PER_KILOWATT = 0.014
        const val COOLING_SECONDS = 900
        const val COLD = 0.2
        const val COLD_WEAR = 0.5

        /** The engine stand is kinder than a race. */
        const val STAND_SHARE = 0.3
    }
}
