package com.tortugas12.carsim.game.race

import com.tortugas12.carsim.sim.race.Pace
import com.tortugas12.carsim.sim.race.RaceCar
import com.tortugas12.carsim.sim.race.RaceState
import com.tortugas12.carsim.sim.race.RaceStep

/** Where a car was and how fast it was going, for the speed trace. Metres, and metres a second. */
data class TracePoint(val distance: Double, val speed: Double)

/** One car in a race, with the trace of its run. */
class Racer(val car: RaceCar) {
    val state = RaceState(car)
    val trace = mutableListOf<TracePoint>()
    private val step = RaceStep(car)

    fun advance(seconds: Double, pace: Pace = Pace.Steady) = step.advance(state, seconds, pace)

    /** A broken car rolls to a stop before the line. */
    fun rollToStop(seconds: Double) {
        state.speed = maxOf(0.0, state.speed - ROLLING_LOSS * seconds)
        state.distance = minOf(car.track.length - 1, state.distance + state.speed * seconds)
        state.nitrousOn = false
    }

    /** Adds to the trace, until the finish. */
    fun note() {
        if (!state.isFinished) trace += TracePoint(state.distance, state.speed)
    }

    private companion object {
        const val ROLLING_LOSS = 7
    }
}
