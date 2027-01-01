package com.tortugas12.carsim.game.dyno

import com.tortugas12.carsim.game.POUND_FEET
import com.tortugas12.carsim.game.faults.FoundFault
import com.tortugas12.carsim.sim.engine.WheelPoint

/** A finished dyno pull, or the part of one that has run so far. */
data class PullResult(
    val points: List<WheelPoint>,
    /** Share of crank power that reached the wheels. */
    val efficiency: Double,
    /** Engine wear this pull caused, in percent. */
    val wear: Double = 0.0,
    val faults: List<FoundFault> = emptyList(),
    /** What the speed shop paid for it, in dollars. */
    val bonus: Int = 0,
) {
    /** The first of equals wins, as in the original. */
    private val strongest = points.maxByOrNull { it.horsepower }
    private val hardest = points.maxByOrNull { it.torque }

    val peakHorsepower = strongest?.horsepower ?: 0.0
    val peakHorsepowerRpm = strongest?.rpm ?: 0.0
    val peakPoundFeet = (hardest?.torque ?: 0.0) * POUND_FEET
    val peakTorqueRpm = hardest?.rpm ?: 0.0
    val injectorDuty = points.maxOfOrNull { it.engine.injectorDuty } ?: 0.0
}
