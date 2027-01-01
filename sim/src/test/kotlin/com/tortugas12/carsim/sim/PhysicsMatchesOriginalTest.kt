package com.tortugas12.carsim.sim

import com.tortugas12.carsim.sim.catalog.Catalog
import com.tortugas12.carsim.sim.catalog.Rivals
import com.tortugas12.carsim.sim.catalog.Tracks
import com.tortugas12.carsim.sim.chassis.AxleState
import com.tortugas12.carsim.sim.chassis.Chassis
import com.tortugas12.carsim.sim.engine.Conditions
import com.tortugas12.carsim.sim.engine.Dyno
import com.tortugas12.carsim.sim.engine.EngineModel
import com.tortugas12.carsim.sim.engine.EnginePoint
import com.tortugas12.carsim.sim.engine.Starting
import com.tortugas12.carsim.sim.race.DragMistakes
import com.tortugas12.carsim.sim.race.DragRace
import com.tortugas12.carsim.sim.race.Races
import com.tortugas12.carsim.sim.reference.assertSame
import com.tortugas12.carsim.sim.reference.flag
import com.tortugas12.carsim.sim.reference.list
import com.tortugas12.carsim.sim.reference.number
import com.tortugas12.carsim.sim.reference.numbers
import com.tortugas12.carsim.sim.reference.numbersOrNull
import com.tortugas12.carsim.sim.reference.obj
import com.tortugas12.carsim.sim.reference.text
import com.tortugas12.carsim.sim.reference.toBuild
import com.tortugas12.carsim.sim.reference.toTune
import com.tortugas12.carsim.sim.reference.whole
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.double
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

/** The Kotlin physics must give the original game's answers, for all 461 recorded builds. */
class PhysicsMatchesOriginalTest {
    private fun eachBuild(check: (name: String, want: JsonObject, build: Build) -> Unit) =
        Reference.builds.forEachIndexed { index, want -> check("build $index", want, want.toBuild()) }

    @Test
    fun `settings are limited the same way`() = eachBuild { name, want, build ->
        val limits = limitsOf(build)
        assertEquals(name, want.obj("limits").keys, limits.keys.map { it.id }.toSet())
        want.obj("limits").forEach { (id, range) ->
            val got = limits.getValue(checkNotNull(Setting.find(id)))
            assertSame("$name $id", range.numbers(), listOf(got.low, got.high))
        }
        assertEquals(name, want.obj("effective").toTune(), effectiveTune(build))
    }

    @Test
    fun `single engine points match`() = eachBuild { name, want, build ->
        val engine = EngineModel(build)
        want.list("points").map { it.jsonObject }.forEach { point ->
            val at = point.getValue("at").numbersOrNull()
            val rpm = checkNotNull(at[0])
            val got = engine.point(Conditions(rpm, spool = at[1], checkNotNull(at[2]), checkNotNull(at[3])))
            assertSame("$name at $rpm", point.getValue("n").numbers(), got.numbers())
            assertEquals("$name at $rpm", point.text("weak"), got.weakestPart.id)
            assertEquals("$name at $rpm", point.flag("choke"), got.turboOutOfAir)
        }
    }

    private fun EnginePoint.numbers() = listOf(
        pumpLoad, knockHeard, torque, horsepower, boostPsi, lambda, knock, misfire, injectorDuty, air,
        intakeTemperature, valveFloat, bottomEndLoad, headLift, damage, friction,
    )

    @Test
    fun `dyno pulls, driveline and weight match`() = eachBuild { name, want, build ->
        val pull = Dyno.pull(build)
        val got = listOf(
            pull.points.size.toDouble(), pull.peakPower.horsepower, pull.peakPower.rpm,
            pull.peakTorque.torque, pull.peakTorque.rpm, pull.points.count { it.clutchSlips }.toDouble(),
        )
        assertSame("$name pull", want.getValue("pull").numbers(), got)
        val totals = listOf(Driveline.efficiency(build), build.mass)
        assertSame("$name totals", listOf(want.number("drive"), want.number("mass")), totals)
    }

    @Test
    fun `cornering matches`() = eachBuild { name, want, build ->
        listOf(1.0, 0.5).zip(want.list("chassis")).forEach { (share, expected) ->
            val got = Chassis.of(build, share)
            val numbers = listOf(
                got.corneringG, got.balance, got.launchG, got.frequencyFront, got.frequencyRear, got.centerOfGravity,
                got.rollCenterFront, got.rollCenterRear, got.mass, got.roll, got.shownG, got.frontRollShare,
                got.bestCamber,
            )
            assertSame("$name chassis", expected.jsonObject.getValue("n").numbers(), numbers)
            assertSame("$name front", expected.jsonObject.getValue("F").numbers(), got.front.numbers())
            assertSame("$name rear", expected.jsonObject.getValue("R").numbers(), got.rear.numbers())
        }
    }

    private fun AxleState.numbers() = listOf(outsideLoad, insideLoad, camber, grip)

    @Test
    fun `starting and spark match`() = eachBuild { name, want, build ->
        listOf(-10.0, 20.0, 88.0).zip(want.list("startup")).forEach { (celsius, expected) ->
            val got = Starting.startUp(build, celsius)
            val numbers = listOf(got.crankingRpm, got.secondsToCatch, got.extraIdle, got.roughness)
            assertSame("$name at $celsius C", expected.numbers(), numbers)
        }
        assertSame("$name spark", want.getValue("spark").numbers(), Starting.spark(build))
    }

    @Test
    fun `whole races match`() = eachBuild { name, want, build ->
        want.obj("runs").forEach { (track, end) ->
            val got = Races.run(build, checkNotNull(Tracks.find(track)), want.number("drv"))
            assertSame("$name on $track", end.numbers(), got.numbers())
        }
    }

    @Test
    fun `drag races by hand match`() = Reference.data.list("drag").map { it.jsonObject }.forEachIndexed { index, want ->
        val build = want.toBuild()
        val track = checkNotNull(Tracks.find(want.text("track")))
        val plan = checkNotNull(DragRace.prepare(build, track).drag)
        assertSame("drag $index launch", listOf(want.number("ideal")), listOf(plan.idealLaunch))
        assertEquals(want.flag("lc"), plan.hasLaunchControl)
        val windows = plan.shifts.flatMap { listOf(it.best, it.from, it.to) }
        assertSame("drag $index shifts", want.list("win").flatMap { it.numbers() }, windows)
        val (launch, shift, late) = want.getValue("off").numbers()
        val end = Races.dragPass(build, track, DragMistakes(launch, shift, late))
        assertSame("drag $index end", want.getValue("end").numbers(), end.numbers())
    }

    @Test
    fun `odds and rematch money match`() {
        val builds = Reference.data.list("named").map { it.jsonObject }.associate { it.text("id") to it.toBuild() }
        Reference.data.list("odds").map { it.jsonObject }.forEach { want ->
            val name = "${want.text("build")} against ${want.text("rival")}"
            val got = Races.odds(builds.getValue(want.text("build")), checkNotNull(Rivals.find(want.text("rival"))))
            val numbers = listOf(got.gap, got.percent, got.rivalTime, got.yourTime, Races.rematchShare(got.percent))
            assertSame(name, want.getValue("n").numbers(), numbers)
            assertEquals(name, want.whole("level"), got.outlook.ordinal)
        }
    }

    @Test
    fun `time lost to each problem matches`() {
        val builds = Reference.data.list("named").map { it.jsonObject }.associate { it.text("id") to it.toBuild() }
        Reference.data.list("reports").map { it.jsonObject }.forEach { want ->
            val got = Races.timeLost(builds.getValue(want.text("build")), checkNotNull(Tracks.find(want.text("track"))))
            val rows = want.list("rows").map { it.jsonArray }
            assertEquals(rows.map { it[0].jsonPrimitive.content }, got.map { it.holdup.id })
            assertSame(want.text("build"), rows.map { it[1].jsonPrimitive.double }, got.map { it.seconds })
        }
    }

    @Test
    fun `fitting parts carries settings over the same way`() =
        Reference.data.list("swaps").map { it.jsonObject }.forEachIndexed { index, want ->
            val end = want.list("moves").map { it.jsonArray }.fold(want.obj("from").toBuild()) { build, move ->
                build.fit(checkNotNull(Catalog.find(move[0].jsonPrimitive.content)), move[1].jsonPrimitive.int)
            }
            assertEquals("swaps $index", want.obj("to").toTune(), end.tune)
        }
}
