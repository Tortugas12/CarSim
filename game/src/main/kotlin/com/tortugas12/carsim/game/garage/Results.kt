package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.game.decimals
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Category
import com.tortugas12.carsim.sim.PartSpec
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.Tracks
import com.tortugas12.carsim.sim.chassis.Chassis
import com.tortugas12.carsim.sim.effectiveTune
import com.tortugas12.carsim.sim.engine.Dyno
import com.tortugas12.carsim.sim.engine.EnginePoint
import com.tortugas12.carsim.sim.race.Races
import kotlin.math.abs

/** One number that a new part moved, from and to. */
data class Change(val name: String, val words: String, val isBetter: Boolean)

/** How far this part is from what it could give, and what is in the way. */
data class HeldBack(val unlocked: Int, val possible: Int, val by: List<String>)

/** What fitting a part really did, from the same physics as everything else. */
data class Results(val changes: List<Change>, val heldBack: HeldBack?)

/** Compares the car [before] a part went on with the car [after]. It runs races, so keep it off the main thread. */
fun resultsOf(choice: PartChoice, before: Build, after: Build): Results {
    val old = Measured(before)
    val new = Measured(after)
    val changes = measures.mapNotNull { it.change(old, new) }
    val isEngine = PartGroups.engine.any { choice.category in it.categories }
    val isBig = choice.part.price >= Shop.BIG_PART
    val held = if (isBig && isEngine) heldBack(choice, before, after, new.horsepower - old.horsepower) else null
    return Results(changes, held)
}

private const val DRIVER = 0.96
private const val LB_FT_PER_NM = 0.7376

private class Measured(build: Build) {
    private val pull = Dyno.pull(build)
    val horsepower = pull.peakPower.horsepower
    val torque = pull.peakTorque.torque * LB_FT_PER_NM
    val quarterMile = Races.run(build, Tracks.strip, DRIVER).time
    val harbor = Races.run(build, Tracks.harbor, DRIVER).time
    val grip = Chassis.of(build).corneringG
    val mass = build.mass
}

private class Measure(
    val name: String,
    val unit: String,
    val places: Int,
    val moreIsBetter: Boolean,
    val smallest: Double,
    val read: (Measured) -> Double,
) {
    fun change(before: Measured, after: Measured): Change? {
        val from = read(before)
        val to = read(after)
        if (abs(to - from) <= smallest) return null
        val words = "${decimals(from, places)} to ${decimals(to, places)} $unit"
        return Change(name, words, isBetter = (to > from) == moreIsBetter)
    }
}

private val measures = listOf(
    Measure("Wheel power", "whp", places = 0, moreIsBetter = true, smallest = 0.5) { it.horsepower },
    Measure("Torque", "lb-ft", places = 0, moreIsBetter = true, smallest = 0.5) { it.torque },
    Measure("Quarter mile", "s", places = 2, moreIsBetter = false, smallest = 0.01) { it.quarterMile },
    Measure("Harbor loop", "s", places = 2, moreIsBetter = false, smallest = 0.02) { it.harbor },
    Measure("Cornering grip", "g", places = 2, moreIsBetter = true, smallest = 0.005) { it.grip },
    Measure("Weight", "kg", places = 0, moreIsBetter = false, smallest = 0.5) { it.mass },
)

/** Supporting parts good enough to show what another part can do. The numbers are options in each category. */
private val support: List<Pair<Category<PartSpec>, Int>> = listOf(
    FuelParts.ignition to 2,
    FuelParts.injectors to 4,
    FuelParts.pump to 3,
    AirParts.exhaust to 2,
    FuelParts.fuel to 1,
    DriveParts.clutch to 3,
    AirParts.throttle to 2,
    BlockParts.gasket to 1,
    BlockParts.rods to 1,
)

private val timingTrials = listOf(-4.0, -2.0, 0.0)
private const val WORTH_SAYING = 6.0

private fun heldBack(choice: PartChoice, before: Build, after: Build, gained: Double): HeldBack? {
    val sorted = sortedAround(choice.category, after)
    fun bestWith(option: Int): Double {
        val build = sorted.withPart(choice.category, option)
        return timingTrials.maxOf {
            val timing = after.tune[Setting.Timing] + it
            Dyno.pull(build.tuned(Setting.Timing to timing)).peakPower.horsepower
        }
    }
    val possible = bestWith(choice.option) - bestWith(before.optionIn(choice.category))
    if (possible <= gained + WORTH_SAYING) return null
    val reasons = holding(after)
    if (reasons.isEmpty()) return null
    return HeldBack(maxOf(0.0, gained).toInt(), possible.toInt(), reasons)
}

private fun sortedAround(changed: Category<PartSpec>, build: Build): Build {
    val turbo = build[AirParts.induction].isTurbo
    val wanted = if (turbo) support + (AirParts.intercooler to 1) else support
    return wanted.fold(build) { sorted, (category, option) ->
        val isBetter = category.options[option].price > category.options[sorted.optionIn(category)].price
        if (category != changed && isBetter) sorted.withPart(category, option) else sorted
    }
}

private const val SOME_MISFIRE = 0.01
private const val SOME_KNOCK = 0.5
private const val LEAN_MARGIN = 0.02
private const val EXHAUST_NEARLY_FULL = 0.75
private const val THROTTLE_NEARLY_FULL = 0.9

private fun holding(build: Build): List<String> {
    val pull = Dyno.pull(build)
    val points = pull.points.map { it.engine }
    fun peak(read: (EnginePoint) -> Double) = points.maxOf(read)
    val target = effectiveTune(build)[Setting.Mixture] / EnginePoint.GASOLINE_RATIO
    val air = peak { it.air }
    return listOfNotNull(
        "weak ignition".takeIf { peak { it.misfire } > SOME_MISFIRE },
        "knock (fuel, charge cooling or timing)".takeIf { peak { it.knockHeard } > SOME_KNOCK },
        "not enough fuel flow".takeIf { peak { it.lambda } > target + LEAN_MARGIN },
        "a slipping clutch".takeIf { pull.points.any { it.clutchSlips } },
        "a restrictive exhaust".takeIf { air > build[AirParts.exhaust].airLimit * EXHAUST_NEARLY_FULL },
        "a small throttle body".takeIf { air > build[AirParts.throttle].airLimit * THROTTLE_NEARLY_FULL },
        "floating valves".takeIf { peak { it.valveFloat } > 0 },
    )
}
