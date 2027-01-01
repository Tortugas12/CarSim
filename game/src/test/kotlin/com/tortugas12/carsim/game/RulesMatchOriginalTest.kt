package com.tortugas12.carsim.game

import com.tortugas12.carsim.game.career.Story
import com.tortugas12.carsim.game.dyno.DynoSession
import com.tortugas12.carsim.game.dyno.withPull
import com.tortugas12.carsim.game.faults.FaultFinder
import com.tortugas12.carsim.game.faults.FoundFault
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.game.garage.Repairs
import com.tortugas12.carsim.sim.reference.assertSame
import com.tortugas12.carsim.sim.reference.flag
import com.tortugas12.carsim.sim.reference.list
import com.tortugas12.carsim.sim.reference.number
import com.tortugas12.carsim.sim.reference.numbers
import com.tortugas12.carsim.sim.reference.text
import com.tortugas12.carsim.sim.reference.toBuild
import com.tortugas12.carsim.sim.reference.whole
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

class RulesMatchOriginalTest {
    @Test
    fun `the same problems are found on every car, in the same words`() {
        GameReference.data.list("problems").map { it.jsonObject }.forEach { recorded ->
            val build = recorded.toBuild()
            val expected = recorded.list("list").map { describe(it.jsonArray) }
            assertEquals(build.toString(), expected, FaultFinder.check(build).map(::describe))
            assertEquals(recorded.whole("rebuild"), Repairs.rebuildCost(CarSlot(build)))
        }
    }

    private fun describe(row: JsonArray) = listOf(
        row[0].jsonPrimitive.content,
        row[1].jsonPrimitive.content,
        row[2].jsonPrimitive.content,
        row[4].jsonArray.map { it.jsonPrimitive.content },
        row[5].jsonPrimitive.boolean,
        row[6].jsonPrimitive.double,
        row[7].jsonPrimitive.boolean,
    )

    private fun describe(found: FoundFault) = listOf(
        found.fault.id, found.symptom, found.cause, found.fixes.map { it.id }, found.hurtsEngine,
        found.fromRpm ?: 0.0, found.canTuneOut,
    )

    @Test
    fun `dyno pulls take as long, wear as much and pay the same`() {
        GameReference.data.list("pulls").map { it.jsonObject }.forEach { recorded ->
            val name = recorded.text("build")
            val car = CarSlot(GameReference.preset(name), job = 4)
            val session = DynoSession(car.build, car.wear, FixedLuck(0.5))
            var ticks = 0
            while (!session.isFinished && session.brokeAt == null) {
                session.advance(1.0 / 60)
                ticks++
            }
            val result = session.result
            val after = Story.advance(if (session.isFinished) car.withPull(result, isCareer = true) else car)
            assertEquals(name, recorded.whole("ticks"), ticks)
            assertEquals(name, recorded.flag("done"), session.isFinished)
            assertEquals(name, recorded.whole("count"), result.points.size)
            assertEquals(name, recorded.whole("bonus"), after.lastPull?.bonus ?: 0)
            assertEquals(name, recorded.whole("money"), after.money)
            assertEquals(name, recorded.whole("paid"), after.bonusesPaid)
            assertEquals(name, recorded.whole("job"), after.job)
            assertSame("$name wear", listOf(recorded.number("wear")), listOf(minOf(100.0, session.wear)))
            val numbers = with(result) {
                listOf(peakHorsepower, peakHorsepowerRpm, peakPoundFeet, peakTorqueRpm, injectorDuty, wear)
            }
            assertSame(name, recorded.getValue("n").numbers(), numbers)
        }
    }

    @Test
    fun `the story has the same jobs in the same words`() {
        val jobs = Story.jobs.map { listOf(it.speaker, it.text, it.goal) }
        val expected = GameReference.data.list("story").map { row -> row.jsonArray.map { it.jsonPrimitive.content } }
        assertEquals(expected, jobs)
    }
}
