package com.tortugas12.carsim.game.faults

import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.FuelParts.radiator
import com.tortugas12.carsim.sim.engine.EnginePoint

private const val NEARLY_FULL = 0.95
private const val PULLING_TIMING = 0.8

/** Faults that hold power back without breaking anything. */
internal class SupplyFaults(private val checkup: Checkup) {
    fun find() = listOfNotNull(turbo(), timingPulled(), throttle())

    private fun turbo() = checkup.first { it.turboOutOfAir }?.let {
        FoundFault(
            Fault.TurboOutOfAir,
            "Boost fades from ${it.rpmText} rpm",
            "The turbo is out of airflow. A larger one would carry on, with more lag.",
            listOf(AirParts.induction),
        )
    }

    private fun timingPulled(): FoundFault? {
        val pulls = checkup.most { it.knockHeard } > PULLING_TIMING && checkup[FuelParts.ecu].knockControl
        if (!pulls) return null
        return FoundFault(
            Fault.TimingPulled,
            "The ECU keeps pulling timing",
            "It hears knock and is saving the engine, which costs power. Fix the cause and get it back.",
            listOf(FuelParts.fuel, AirParts.intercooler),
        )
    }

    private fun throttle(): FoundFault? {
        if (checkup.most { it.air } <= checkup[AirParts.throttle].airLimit * NEARLY_FULL) return null
        return FoundFault(
            Fault.SmallThrottle,
            "More throttle stops helping near full pedal",
            "The throttle body is too small for this airflow.",
            listOf(AirParts.throttle),
        )
    }
}

/** Faults on the way out of the engine: exhaust and heat. */
internal object HeatFaults {
    private const val START_CELSIUS = 78
    private const val HEAT_PER_KILOWATT = 0.0031
    private const val COOLING_PER_CAPACITY = 0.0114
    private const val TOO_HOT = 110
    private const val KILOWATTS_PER_HP = 0.7457

    fun exhaust(checkup: Checkup): FoundFault? {
        if (checkup.most { it.air } <= checkup[AirParts.exhaust].airLimit * NEARLY_FULL) return null
        return FoundFault(
            Fault.ExhaustRestriction,
            "Pulls well, then feels corked at high rpm",
            "The exhaust is the restriction now.",
            listOf(AirParts.exhaust),
        )
    }

    fun overheating(checkup: Checkup): FoundFault? {
        val kilowatts = checkup.most(EnginePoint::horsepower) * KILOWATTS_PER_HP
        val settlesAt = START_CELSIUS +
            kilowatts * HEAT_PER_KILOWATT / (checkup[radiator].capacity * COOLING_PER_CAPACITY)
        if (settlesAt <= TOO_HOT) return null
        return FoundFault(
            Fault.Overheating,
            "Temperature keeps climbing on long pulls",
            "More heat than this radiator can shed. It costs power, then it costs an engine.",
            listOf(radiator),
            hurtsEngine = true,
        )
    }
}
