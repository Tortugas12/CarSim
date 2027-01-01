package com.tortugas12.carsim.game.race

import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.Rival
import com.tortugas12.carsim.sim.engine.Dyno
import com.tortugas12.carsim.sim.engine.EnginePoint

/** How a race ended. Times run from the green light. */
data class RaceOutcome(
    val rival: Rival,
    val yourSeconds: Double,
    val theirSeconds: Double,
    val didFinish: Boolean,
    /** Time from leaving the line, which is what counts as a record. */
    val runSeconds: Double = yourSeconds,
    /** The engine's weakest moment, if it broke. Null with no finish means it was worn out. */
    val brokeAt: EnginePoint? = null,
) {
    val isWin get() = didFinish && yourSeconds < theirSeconds
}

/** The outcome together with what it changed. */
data class RaceReward(val paid: Int, val isFirstWin: Boolean, val isPersonalBest: Boolean)

fun rewardFor(car: CarSlot, outcome: RaceOutcome, purse: Int, isCareer: Boolean): RaceReward {
    val best = car.bestTimes[outcome.rival.track.id]
    return RaceReward(
        paid = if (isCareer && outcome.isWin) purse else 0,
        isFirstWin = outcome.isWin && outcome.rival.id !in car.beaten,
        isPersonalBest = outcome.didFinish && best != null && outcome.runSeconds < best,
    )
}

/** Files a finished race: money, the win, and the record. */
fun CarSlot.withRace(outcome: RaceOutcome, paid: Int): CarSlot {
    val track = outcome.rival.track.id
    val isBest = outcome.didFinish && outcome.runSeconds < (bestTimes[track] ?: Double.MAX_VALUE)
    return copy(
        money = money + paid,
        races = races + 1,
        beaten = if (outcome.isWin) beaten + outcome.rival.id else beaten,
        bestTimes = if (isBest) bestTimes + (track to outcome.runSeconds) else bestTimes,
    )
}

/** The rpm that does the most damage, which is where an engine gives up. */
internal fun weakestMoment(build: Build): EnginePoint = Dyno.pull(build).points.maxBy { it.engine.damage }.engine
