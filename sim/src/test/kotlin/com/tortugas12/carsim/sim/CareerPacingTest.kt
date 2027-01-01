package com.tortugas12.carsim.sim

import com.tortugas12.carsim.sim.catalog.Catalog
import com.tortugas12.carsim.sim.catalog.ChassisParts
import com.tortugas12.carsim.sim.catalog.DriveParts
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.Rivals
import com.tortugas12.carsim.sim.engine.Dyno
import com.tortugas12.carsim.sim.race.Races
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.math.roundToInt

/**
 * Plays a whole career with a fixed shopping list, to see how long it takes. The original needed 43 races to beat
 * seven of the eight rivals. If you change prices, rivals or power on purpose, check that the new pace still feels
 * right, then update the numbers here and in docs/game-design.md.
 */
class CareerPacingTest {
    @Test
    fun `a career takes 43 races and beats seven rivals`() {
        val career = SimulatedCareer().apply { play() }
        assertEquals(7, career.rivalsBeaten)
        assertEquals(43, career.races)
        assertEquals(64_465, career.spent)
    }
}

private class SimulatedCareer {
    private var build = Build()
    private var money = 300
    private var bonusesPaid = 0
    private var power = 0.0
    var races = 0
    var spent = 0
    var rivalsBeaten = 0

    fun play() {
        tune()
        challenge()
        SHOPPING_LIST.forEach { (category, option) ->
            if (rivalsBeaten == Rivals.all.size) return
            buy(category, option)
        }
    }

    private fun buy(category: Category<*>, option: Int) {
        val price = category.options[option].price
        while (money < price) {
            races++
            money += bestRematch()
        }
        money -= price
        spent += price
        build = build.fit(category, option)
        tune()
        while (bonusesPaid < POWER_BONUSES.size && power >= POWER_BONUSES[bonusesPaid].first) {
            money += POWER_BONUSES[bonusesPaid++].second
        }
        challenge()
    }

    private fun bestRematch(): Int {
        if (rivalsBeaten == 0) return SWEEPING_PAY
        val best = Rivals.all.take(rivalsBeaten).maxOf {
            val percent = Races.odds(build, it).percent
            if (percent > 0) it.purse * Races.rematchShare(percent) else 0.0
        }
        return best.roundToInt().takeIf { it > 0 } ?: 50
    }

    private fun challenge() {
        while (rivalsBeaten < Rivals.all.size) {
            val rival = Rivals.all[rivalsBeaten]
            val you = Races.run(build, rival.track)
            val them = Races.run(rival.build, rival.track, rival.driver)
            if (you.time >= them.time || you.damage > 60) return
            races++
            money += rival.purse
            rivalsBeaten++
            tune()
        }
    }

    /** Tries a grid of engine settings, then final drives, and keeps what works best without damage. */
    private fun tune() {
        build = build.copy(tune = build.tune.with(suspension()))
        tuneEngine()
        val track = Rivals.all[minOf(rivalsBeaten, Rivals.all.lastIndex)].track
        if (build.optionIn(DriveParts.gearbox) > 0) {
            build = listOf(3.1, 3.5, 3.9, 4.3, 4.7).map { build.tuned(Setting.FinalDrive to it) }
                .minBy { Races.run(it, track).time }
        }
        power = Dyno.pull(build).peakPower.horsepower
    }

    private fun suspension() = if (build.optionIn(ChassisParts.dampers) > 0) COILOVERS else STOCK_STRUTS

    private fun tuneEngine() {
        val limits = limitsOf(build)
        val mixture = if (build.optionIn(AirParts.induction) > 1) 11.8 else 12.8
        val boosts = listOf(6, 8, 10, 12, 14, 16, 18, 20, 22, 25, 28)
            .filter { it <= limits.getValue(Setting.Boost).high || it <= 6 }
        val revLimits = listOf(6400, 7000, 7600, 8200).filter { it <= limits.getValue(Setting.RevLimit).high + 200 }
        val trials = boosts.flatMap { boost ->
            listOf(-4, -2, 0, 2).flatMap { timing ->
                revLimits.map { limit ->
                    build.tuned(
                        Setting.Boost to boost.toDouble(), Setting.Timing to timing.toDouble(),
                        Setting.RevLimit to limit.toDouble(), Setting.Mixture to mixture,
                    )
                }
            }
        }
        build = trials.maxBy { powerAtTheTop(it) }
    }

    /** Average power over the last 2,500 rpm, or nothing for a tune that hurts the engine. */
    private fun powerAtTheTop(trial: Build): Double {
        val points = Dyno.pull(trial).points
        if (points.maxOf { it.engine.damage } > 0.6) return -1.0
        return points.takeLast(25).sumOf { it.horsepower } / 25
    }

    private companion object {
        const val SWEEPING_PAY = 100
        val POWER_BONUSES = listOf(
            140 to 150, 170 to 250, 200 to 400, 250 to 600, 300 to 900, 350 to 1200, 400 to 1600, 500 to 2500,
            600 to 4000,
        )
        val COILOVERS = listOf(
            Setting.SpringFront to 60.0, Setting.SpringRear to 66.0, Setting.BarFront to 20.0, Setting.BarRear to 24.0,
            Setting.HeightFront to -25.0, Setting.HeightRear to -22.0, Setting.DampingFront to 66.0,
            Setting.DampingRear to 66.0, Setting.CamberFront to -2.8, Setting.CamberRear to -1.7, Setting.Caster to 7.0,
        )
        val STOCK_STRUTS = listOf(
            Setting.CamberFront to -2.2, Setting.CamberRear to -1.5, Setting.BarRear to 14.0,
            Setting.SpringFront to 30.0, Setting.SpringRear to 30.0,
        )
        val SHOPPING_LIST = (
            "ignition3 exhaust1 induction1 tires5 weight1 diff2 brakes2 arms1 bars1 pump1 injectors1 ecu1 cams1 " +
                "springs1 gasket1 fuel1 gearbox1 axles1 shaft1 clutch1 cooling1 ignition1 exman1 induction2 " +
                "wastegate1 intercooler1 tires1 dampers1 arms2 bars2 oiling1 rods1 pistons1 diff1 axles2 induction3 " +
                "exhaust2 throttle1 injectors3 brakes1 head1 ecu2 pump2 injectors2 clutch2 wastegate2 ignition2 " +
                "induction6 rods2 throttle2 weight2 tires2 gearbox2 aero1 fuel2 exman2 cams4 crank2 head2 " +
                "intercooler3 oiling2 induction7 springs2 gearbox3 weight3"
            ).split(" ").map { checkNotNull(Catalog.find(it.dropLast(1))) to it.last().digitToInt() }
    }
}
