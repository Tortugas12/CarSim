package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.game.decimals
import com.tortugas12.carsim.game.faults.FaultFinder
import com.tortugas12.carsim.game.roundHalfUp
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.Tracks
import com.tortugas12.carsim.sim.chassis.Chassis
import com.tortugas12.carsim.sim.engine.Dyno
import com.tortugas12.carsim.sim.limitsOf
import com.tortugas12.carsim.sim.race.Races
import kotlin.math.abs
import kotlin.math.max

/** One thing a part would change. [isGood] is null when it is neither better nor worse. */
data class Guess(val words: String, val isGood: Boolean?)

/** What fitting a part would do, said roughly on purpose. The dyno gives the real number once it is on. */
fun guessFor(choice: PartChoice, current: Build): List<Guess> {
    val next = current.fit(choice.category, choice.option)
    val before = Numbers(current)
    val after = Numbers(next)
    val isEngine = PartGroups.engine.any { choice.category in it.categories }
    return listOfNotNull(
        power(after.horsepower - before.horsepower, isEngine),
        quarter(after.quarterMile - before.quarterMile),
        grip(after.grip - before.grip),
        weight(next.mass - current.mass),
    ) + settings(current, next) + faults(current, next)
}

private const val DRIVER = 0.96
private const val NEARLY_NO_POWER = 2.0
private const val SURE_ENOUGH = 0.18
private const val LEAST_SPREAD = 3.0
private const val ROUGHNESS = 5
private const val SMALLEST_LOSS = 0.15
private const val SMALLEST_TIME = 0.02
private const val SMALL_TIME = 0.05
private const val SMALLEST_GRIP = 0.005
private const val SMALLEST_WEIGHT = 0.5

private class Numbers(build: Build) {
    val horsepower = Dyno.pull(build).peakPower.horsepower
    val quarterMile = Races.run(build, Tracks.strip, DRIVER).time
    val grip = Chassis.of(build).corneringG
}

private fun signed(value: Int) = (if (value > 0) "+" else if (value < 0) "−" else "") + abs(value)

private fun signed(value: Double, places: Int) = (if (value > 0) "+" else "−") + decimals(abs(value), places)

private fun power(change: Double, isEngine: Boolean): Guess? {
    val isGood = if (change > NEARLY_NO_POWER) true else if (change < -NEARLY_NO_POWER) false else null
    if (!isEngine) {
        if (abs(change) <= SMALLEST_LOSS) return null
        val why = if (change > 0) "lower" else "higher"
        return Guess("${signed(change, 1)} whp from $why losses", change > 0)
    }
    val spread = max(LEAST_SPREAD, abs(change) * SURE_ENOUGH)
    val low = roughly(change - spread)
    val high = roughly(change + spread)
    val words = when {
        abs(change) < NEARLY_NO_POWER -> "No power change yet"
        low == high -> "About ${signed(if (high != 0) high else if (change > 0) ROUGHNESS else -ROUGHNESS)} whp"
        else -> "${signed(low)} to ${signed(high)} whp"
    }
    return Guess(words, isGood)
}

private fun roughly(value: Double) = roundHalfUp(value / ROUGHNESS) * ROUGHNESS

private fun quarter(change: Double): Guess? {
    if (abs(change) <= SMALLEST_TIME) return null
    val words = if (abs(change) >= SMALL_TIME) {
        "${signed(change, 1)} s"
    } else if (change < 0) {
        "Slightly quicker"
    } else {
        "Slightly slower"
    }
    return Guess("$words quarter mile", change < 0)
}

private fun grip(change: Double) =
    if (abs(change) <= SMALLEST_GRIP) null else Guess("${signed(change, 2)} g grip", change > 0)

private fun weight(change: Double) =
    if (abs(change) <= SMALLEST_WEIGHT) null else Guess("${signed(roundHalfUp(change))} kg", change < 0)

/** The settings that a new part opens up, or takes away. Toe and tire pressure are never locked. */
private fun settings(current: Build, next: Build): List<Guess> {
    val before = limitsOf(current)
    val after = limitsOf(next)
    val unlocked = Setting.entries.count { before[it]?.isFixed() == true && after[it]?.isFixed() != true }
    val locked = Setting.entries.count { before[it]?.isFixed() != true && after[it]?.isFixed() == true }
    return listOfNotNull(
        if (unlocked > 0) Guess("Unlocks ${counted(unlocked)}", true) else null,
        if (locked > 0) Guess("Locks ${counted(locked)}", false) else null,
    )
}

private fun counted(settings: Int) = "$settings setting" + if (settings > 1) "s" else ""

private fun faults(current: Build, next: Build): List<Guess> {
    val now = FaultFinder.check(current).map { it.fault }
    val then = FaultFinder.check(next).map { it.fault }
    return (now - then.toSet()).map { Guess("Cures: ${it.title.lowercase()}", true) } +
        (then - now.toSet()).map { Guess("Risk: ${it.title.lowercase()}", false) }
}
