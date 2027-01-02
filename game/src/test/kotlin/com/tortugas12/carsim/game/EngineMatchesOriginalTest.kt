package com.tortugas12.carsim.game

import com.tortugas12.carsim.game.engine.Demonstrations
import com.tortugas12.carsim.game.engine.EngineChores
import com.tortugas12.carsim.game.engine.EngineControls
import com.tortugas12.carsim.game.engine.EngineLoop
import com.tortugas12.carsim.game.engine.EngineRoom
import com.tortugas12.carsim.game.engine.Key
import com.tortugas12.carsim.game.engine.statusLine
import com.tortugas12.carsim.game.faults.FaultFinder
import com.tortugas12.carsim.sim.reference.assertSame
import com.tortugas12.carsim.sim.reference.flag
import com.tortugas12.carsim.sim.reference.list
import com.tortugas12.carsim.sim.reference.number
import com.tortugas12.carsim.sim.reference.numbers
import com.tortugas12.carsim.sim.reference.obj
import com.tortugas12.carsim.sim.reference.text
import com.tortugas12.carsim.sim.reference.whole
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Test

/** Plays the same key turns, runs, replays and faults as the recordings, and compares every fifth of a second. */
class EngineMatchesOriginalTest {
    @Test
    fun `the running engine behaves like the original`() {
        GameReference.data.list("engine").forEach { RecordedSession(it.jsonObject).check() }
    }
}

private class RecordedSession(private val recorded: JsonObject) {
    private val build = GameReference.preset(recorded.text("build"))
    private val room = EngineRoom().apply { show(build) }
    private val loop = EngineLoop(room, FixedLuck(recorded.number("luck")))
    private val controls = EngineControls(room)
    private val chores = EngineChores(room)
    private val demonstrations = Demonstrations(room)
    private val morning = Morning.entries.first { it.id == recorded.text("air") }.also { room.morning = it }
    private val shots = recorded.list("shots").map { it.jsonObject }.iterator()
    private var isMenuOpen = false

    fun check() {
        recorded.list("steps").forEachIndexed { index, step ->
            val (action, frames) = step.jsonArray.map { it.jsonPrimitive }
            perform(action.content)
            repeat(frames.int) { frame ->
                tick()
                if (frame % 12 == 11 || frame == frames.int - 1) {
                    compare("${recorded.text("build")}, step $index ${action.content}, frame $frame", shots.next())
                }
            }
        }
        checkTheEnd()
    }

    private fun tick() {
        val wasShowing = room.demonstration != null
        room.wear += loop.tick(1.0 / 60).wear
        if (room.engine.isBroken) room.wear = 100.0
        if (wasShowing && room.demonstration == null) isMenuOpen = true
    }

    private fun perform(action: String) {
        when (action) {
            "start" -> controls.turnKey(Key.Start)
            "release" -> controls.releaseStart()
            "off" -> controls.turnKey(Key.Off)
            "run" -> controls.toggleRun()
            "night" -> chores.leaveOvernight(morning)
            "free" -> controls.toggleLoad()
            "hold" -> controls.toggleHold()
            "hold5000" -> controls.dragTo(5000.0)
            "slow" -> room.timeSpeed = 10
            "full" -> room.timeSpeed = 100
            "replay" -> controls.toggleReplay()
            "spark" -> chores.startSparkTest()
            "sparkoff" -> chores.endSparkTest()
            "demo0" -> demonstrations.start(FaultFinder.check(build).first()).also { isMenuOpen = false }
            "enddemo" -> demonstrations.end().also { isMenuOpen = true }
            else -> check(action == "wait") { action }
        }
    }

    private fun compare(moment: String, shot: JsonObject) {
        val engine = room.engine
        assertEquals("$moment: running", shot.flag("run"), engine.isRunning)
        assertEquals("$moment: key", shot.whole("key"), room.ignition.key.ordinal)
        // The original's Start button became the IGN position of the key, at the owner's request.
        val line = shot.text("line").replace("Hold Start", "Hold IGN")
        assertEquals("$moment: status", line, statusLine(room, isMenuOpen))
        val numbers = with(engine) {
            listOf(rpm, coolant, spool, load, exhaustHeat, misfire, throttle, crankAngle, airFlow, clock)
        } + listOf(room.wear, room.ignition.caught, engine.warnings.shake) +
            room.cylinders.fire.toList() + room.cylinders.missed.toList()
        assertSame(moment, shot.getValue("n").numbers(), numbers, tolerance = 1e-7)
    }

    private fun checkTheEnd() {
        assertEquals(recorded.flag("blown"), room.engine.isBroken)
        assertEquals(recorded.whole("frames"), room.graph?.recording?.frameCount ?: 0)
        assertSame("plug test", recorded.getValue("sp").numbers(), room.cylinders.plugTest.toList())
        val bands = room.graph?.bands.orEmpty().map { band ->
            band.fault.id to band.spans.map { listOf(it.start, it.endInclusive) }
        }
        val expected = recorded.list("bands").map { it.jsonArray }.map { (id, spans) ->
            id.jsonPrimitive.content to spans.jsonArray.map { it.numbers() }
        }
        assertEquals(expected, bands)
        if (recorded["last"] != JsonNull) {
            val last = recorded.obj("last")
            val actual = checkNotNull(room.ignition.lastStart)
            assertSame(
                "last start",
                listOf(last.number("secs"), last.number("rpm"), last.number("T")),
                listOf(actual.seconds, actual.crankingRpm, actual.coolant),
            )
        }
    }
}
