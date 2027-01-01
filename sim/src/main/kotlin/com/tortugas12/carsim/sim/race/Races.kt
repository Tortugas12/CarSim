package com.tortugas12.carsim.sim.race

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.Rival
import com.tortugas12.carsim.sim.clamp

/** How a race should go if it is driven cleanly. */
data class Odds(
    /** Seconds ahead of the rival. Below zero is behind. */
    val gap: Double,
    val percent: Double,
    val rivalTime: Double,
    val yourTime: Double,
) {
    val outlook = Outlook.entries.first { percent < it.below }
}

/** How a race looks before it starts, from hopeless to easy. */
enum class Outlook(internal val below: Double) {
    FarBehind(-4.0),
    Underdog(-0.9),
    TooClose(0.9),
    Favorite(5.0),
    FarAhead(Double.POSITIVE_INFINITY),
}

/** Seconds that one problem cost in a race. */
data class TimeLost(val holdup: Holdup, val seconds: Double)

/** Mistakes for a simulated drag race: rpm away from the ideal launch and shifts, and seconds of slow reaction. */
data class DragMistakes(val launchRpm: Double = 0.0, val shiftRpm: Double = 0.0, val lateSeconds: Double = 0.0)

object Races {
    private const val STEP_SECONDS = 0.02
    private const val TIME_LIMIT = 240
    private const val NITROUS_SPEED = 14
    private const val DRAG_STEP_SECONDS = 0.01
    private const val DRAG_TIME_LIMIT = 60
    private const val YOUR_REACTION = 0.25
    private const val BEST_REACTION = 0.16
    private const val REACTION_RANGE = 3.2
    private const val WORTH_REPORTING = 0.03
    private const val PERCENT = 100

    private const val CLOSE_REMATCH = 0.5
    private const val EASY_REMATCH = 0.15
    private const val EASY_PERCENT = 2
    private const val REMATCH_LOSS = 0.035

    /** Simulates a whole race. [onStep] is called after every step. */
    fun run(
        build: Build,
        track: Track,
        driver: Double = RaceCar.STEADY_DRIVER,
        removed: Holdup? = null,
        onStep: (RaceState) -> Unit = {},
    ): RaceState = run(RaceCar(build, track, driver, removed), onStep)

    private fun run(car: RaceCar, onStep: (RaceState) -> Unit): RaceState {
        val state = RaceState(car)
        val step = RaceStep(car)
        while (!state.isFinished && state.time < TIME_LIMIT) {
            state.nitrousOn = state.speed > NITROUS_SPEED && state.gear > 0
            step.advance(state, STEP_SECONDS)
            onStep(state)
        }
        return state
    }

    /** Drives a drag race by rule. With no [mistakes] it is the best that this car can do. */
    fun dragPass(build: Build, track: Track, mistakes: DragMistakes = DragMistakes()): RaceState {
        val car = DragRace.prepare(build, track)
        val plan = checkNotNull(car.drag)
        val state = RaceState(car)
        val step = RaceStep(car)
        var waited = 0.0
        DragRace.leave(car, state, plan.idealLaunch + mistakes.launchRpm)
        while (!state.isFinished && state.time < DRAG_TIME_LIMIT) {
            state.nitrousOn = state.gear > 0
            val shiftAt = plan.shifts.getOrNull(state.gear)?.let { minOf(it.best + mistakes.shiftRpm, car.revLimit) }
            if (shiftAt != null && state.rpm >= shiftAt) {
                if (mistakes.lateSeconds > 0) waited += DRAG_STEP_SECONDS
                if (mistakes.lateSeconds <= 0 || waited > mistakes.lateSeconds) {
                    DragRace.shiftUp(car, state)
                    waited = 0.0
                }
            }
            step.advance(state, DRAG_STEP_SECONDS)
        }
        return state
    }

    /** How long a rival takes to react to the green light. */
    fun reaction(driver: Double) = BEST_REACTION + (1 - driver) * REACTION_RANGE

    fun odds(build: Build, rival: Rival): Odds {
        val isDrag = !rival.track.hasCorners
        val yours = run(build, rival.track).time + if (isDrag) YOUR_REACTION else 0.0
        val theirs = run(rival.build, rival.track, rival.driver).time + if (isDrag) reaction(rival.driver) else 0.0
        return Odds(theirs - yours, (theirs - yours) / theirs * PERCENT, theirs, yours)
    }

    /** The share of a purse that a rematch pays: half for a close race, much less for an easy one. */
    fun rematchShare(percentAhead: Double) =
        clamp(CLOSE_REMATCH - maxOf(0.0, percentAhead - EASY_PERCENT) * REMATCH_LOSS, EASY_REMATCH, CLOSE_REMATCH)

    /** Runs the same race again without each problem in turn, so every figure is a real difference. */
    fun timeLost(build: Build, track: Track, driver: Double = RaceCar.STEADY_DRIVER): List<TimeLost> {
        val actual = run(build, track, driver).time
        return Holdup.entries.map { TimeLost(it, actual - run(build, track, driver, it).time) }
            .filter { it.seconds > WORTH_REPORTING }
            .sortedByDescending { it.seconds }
    }
}
