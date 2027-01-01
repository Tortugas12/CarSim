package com.tortugas12.carsim.game.engine

import com.tortugas12.carsim.game.faults.Fault
import com.tortugas12.carsim.game.faults.leanLimit
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Driveline
import com.tortugas12.carsim.sim.engine.Dyno
import com.tortugas12.carsim.sim.engine.WheelPoint

/** Where in the rev range one problem happens. */
data class ProblemBand(val fault: Fault, val spans: List<ClosedFloatingPointRange<Double>>) {
    val startsAt get() = spans.first().start
}

/** The power graph on the engine screen. It fills in as the run climbs. */
class RunGraph(val build: Build, val isPreview: Boolean) {
    val points: List<WheelPoint> = Dyno.pull(build).points
    val efficiency = Driveline.efficiency(build)
    val bands = problemBands(points, leanLimit(build))

    /** The highest rpm reached so far. Everything up to here is shown. */
    var revealedTo = 0.0
    var recording = Recording()
        private set

    fun restart() {
        revealedTo = 0.0
        recording = Recording()
    }

    fun finish(reachedLimit: Boolean) {
        if (reachedLimit) revealedTo = Double.MAX_VALUE
        recording.finish()
    }

    val playable get() = recording.takeIf { it.isPlayable }
}

private const val MISFIRING = 0.01
private const val KNOCKING = 0.5
private const val NARROWEST_BAND = 60

internal fun problemBands(points: List<WheelPoint>, leanLimit: Double): List<ProblemBand> = listOf(
    band(Fault.Misfire, points) { it.engine.misfire > MISFIRING },
    band(Fault.Knock, points) { it.engine.knock > KNOCKING },
    band(Fault.RunningLean, points) { it.engine.lambda > leanLimit },
    band(Fault.Overloaded, points) { it.engine.bottomEndLoad > 1 },
    band(Fault.GasketLeak, points) { it.engine.headLift > 1 },
    band(Fault.ValveFloat, points) { it.engine.valveFloat > 0 },
    band(Fault.ClutchSlip, points) { it.clutchSlips },
    band(Fault.TurboOutOfAir, points) { it.engine.turboOutOfAir },
).filter { it.spans.isNotEmpty() }

private fun band(fault: Fault, points: List<WheelPoint>, test: (WheelPoint) -> Boolean): ProblemBand {
    val spans = mutableListOf<ClosedFloatingPointRange<Double>>()
    var start: Double? = null
    points.forEachIndexed { index, point ->
        val isBad = test(point)
        if (isBad && start == null) start = point.rpm
        val from = start
        if (from != null && (!isBad || index == points.lastIndex)) {
            spans += from..maxOf(point.rpm, from + NARROWEST_BAND)
            start = null
        }
    }
    return ProblemBand(fault, spans)
}
