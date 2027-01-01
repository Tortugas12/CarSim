package com.tortugas12.carsim.game

import com.tortugas12.carsim.game.career.Ladder
import com.tortugas12.carsim.game.career.Story
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.game.race.DragSession
import com.tortugas12.carsim.game.race.RaceOutcome
import com.tortugas12.carsim.game.race.RoadRace
import com.tortugas12.carsim.game.race.rewardFor
import com.tortugas12.carsim.game.race.withRace
import com.tortugas12.carsim.sim.catalog.Rival
import com.tortugas12.carsim.sim.catalog.Rivals
import com.tortugas12.carsim.sim.race.Launch
import com.tortugas12.carsim.sim.race.Pace
import com.tortugas12.carsim.sim.race.Races
import com.tortugas12.carsim.sim.race.Shift
import com.tortugas12.carsim.sim.reference.assertSame
import com.tortugas12.carsim.sim.reference.flag
import com.tortugas12.carsim.sim.reference.list
import com.tortugas12.carsim.sim.reference.number
import com.tortugas12.carsim.sim.reference.numbers
import com.tortugas12.carsim.sim.reference.obj
import com.tortugas12.carsim.sim.reference.text
import com.tortugas12.carsim.sim.reference.whole
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

private const val FRAME = 1.0 / 60

/** Repeats recorded races with the same choices at the same moments. */
class RacesMatchOriginalTest {
    @Test
    fun `road races match`() = GameReference.data.list("races").map { it.jsonObject }.forEach { recorded ->
        val rival = rivalIn(recorded)
        val race = RoadRace(carIn(recorded).build, rival, 0.0, FixedLuck(recorded.number("luck")))
        race.pace = Pace.entries.first { it.ordinal == 1 - recorded.whole("mode") }
        val shots = recorded.list("shots").iterator()
        var frames = 0
        while (race.outcome == null) {
            race.advance(FRAME, speed = 2)
            if (++frames % 120 == 0) {
                val you = race.you.state
                val them = race.them.state
                val now = listOf(you.distance, you.speed, them.distance, them.speed, race.wear)
                assertSame("${race.rival.id} at frame $frames", shots.next().numbers(), now)
            }
        }
        assertEquals(recorded.whole("slides"), race.slides)
        assertEquals(recorded.whole("trail"), race.you.trace.size)
        checkResult(recorded, checkNotNull(race.outcome), race.wear)
    }

    @Test
    fun `drag races match`() = GameReference.data.list("drags").map { it.jsonObject }.forEach { recorded ->
        val race = DragSession(carIn(recorded).build, rivalIn(recorded), 0.0, FixedLuck(0.5))
        val driver = ScriptedDriver(race, recorded.number("slop"))
        val shots = recorded.list("shots").iterator()
        var frames = 0
        while (race.outcome == null) {
            driver.act()
            race.advance(FRAME)
            if (++frames % 30 == 0) {
                val name = "${recorded.text("build")} against ${race.rival.id} at frame $frames"
                assertSame(name, shots.next().numbers(), numbers(race))
            }
        }
        val card = race.card
        val grades = listOfNotNull(card.launch?.let(::grade)) + card.shifts.map(::grade)
        assertEquals(recorded.list("grades").map { it.jsonPrimitive.content }, grades)
        assertEquals(recorded.flag("foul"), race.isRedLight)
        assertSame(
            "time card",
            listOf("re", "sixty", "eighth", "perfect").map { recorded.number(it) },
            listOf(card.reaction ?: 0.0, card.sixtyFeet ?: 0.0, card.eighthMile ?: 0.0, card.best),
        )
        checkResult(recorded, checkNotNull(race.outcome), race.wear)
    }

    /** The recording keeps the staged rpm after the launch, so it is only compared before. */
    private fun numbers(race: DragSession): List<Double> {
        val you = race.you.state
        val staged = if (race.hasLeft) you.launchRpm else race.rpm
        return listOf(
            race.clock, staged, you.distance, you.speed, you.rpm, you.gear.toDouble(), race.them.state.distance,
            race.wear,
        )
    }

    private fun checkResult(recorded: JsonObject, outcome: RaceOutcome, wear: Double) {
        val name = "${recorded.text("build")} against ${outcome.rival.id}"
        val before = carIn(recorded)
        val purse = Ladder.purse(before, outcome.rival) { Races.odds(before.build, outcome.rival) }
        val reward = rewardFor(before, outcome, purse, isCareer = true)
        val after = Story.advance(before.withRace(outcome, reward.paid))
        assertEquals(name, recorded.flag("won"), outcome.isWin)
        assertEquals(name, recorded.flag("dnf"), !outcome.didFinish)
        assertEquals(name, recorded.whole("pay"), reward.paid)
        recorded["job"]?.let { assertEquals(name, it.jsonPrimitive.content, after.job.toString()) }
        val times = listOf(outcome.yourSeconds, outcome.theirSeconds, wear)
        assertSame(name, listOf("you", "them", "wear").map { recorded.number(it) }, times)
        val best = recorded.obj("best").mapValues { it.value.jsonPrimitive.content.toDouble() }
        assertEquals(name, best.keys, after.bestTimes.keys)
        assertSame("$name best", best.values.toList(), after.bestTimes.values.toList())
    }

    private fun rivalIn(recorded: JsonObject): Rival = checkNotNull(Rivals.find(recorded.text("rival")))

    private fun carIn(recorded: JsonObject) = CarSlot(
        GameReference.preset(recorded.text("build")),
        money = 0,
        beaten = Rivals.all.map { it.id }.filter { it != recorded.text("rival") }.toSet(),
    )
}

private fun grade(launch: Launch) = when (launch) {
    Launch.Perfect -> "perfect"
    Launch.Good -> "good"
    Launch.Bogged -> "bog"
    Launch.Wheelspin -> "spin"
}

private fun grade(shift: Shift) = shift.name.lowercase()

/** Drives the way the recording's script did. */
private class ScriptedDriver(private val race: DragSession, private val slop: Double) {
    fun act() {
        val state = race.you.state
        if (!race.hasLeft) {
            race.holdLeft(race.rpm < race.plan.idealLaunch)
            if (race.clock >= (if (slop < 0) -0.5 else 0.1)) race.tapRight()
            return
        }
        if (race.hasNitrous && state.speed > 12 && state.nitrousLeft > 0) race.holdLeft(true)
        val window = race.plan.shifts.getOrNull(state.gear) ?: return
        val due = minOf(window.best + slop * 1500, race.you.car.revLimit)
        if (state.shiftWait <= 0 && state.rpm >= due) race.tapRight()
    }
}
