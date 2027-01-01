package com.tortugas12.carsim.app.engine

import com.tortugas12.carsim.app.GameStore
import com.tortugas12.carsim.game.GameState
import com.tortugas12.carsim.game.Morning
import com.tortugas12.carsim.game.engine.Key
import com.tortugas12.carsim.game.garage.Failure
import com.tortugas12.carsim.sim.catalog.Presets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** The engine page without a screen: what the buttons do, and what reaches the saved game. */
class EngineStationTest {
    private class FakeStore : GameStore {
        override val state = MutableStateFlow(GameState())
        var saves = 0

        override fun update(action: (GameState) -> GameState) = state.update(action)
        override fun saveSoon() {
            saves++
        }
    }

    private val game = FakeStore()
    private val station = EngineStation(game, Random(1))
    private val screen get() = station.screen.value

    private fun play(seconds: Double) = repeat((seconds * 60).toInt()) { station.frame(1 / 60.0) }

    @Test
    fun `holding Start starts the engine, and letting go keeps it running`() {
        station.use { turnKey(Key.Start) }
        assertEquals(Key.Start, screen.key)
        play(4.0)
        station.use { releaseStart() }
        play(1.0)
        assertTrue(screen.isRunning)
        assertEquals(Key.On, screen.key)
    }

    @Test
    fun `a run is recorded and can be replayed, and the speed of time comes back afterwards`() {
        assertEquals(ReplayButton.Hidden, screen.replay)
        station.use { toggleRun() }
        assertEquals(RunButton.Stop, screen.run)
        play(14.0)
        assertEquals(RunButton.Run, screen.run)
        assertEquals(ReplayButton.Replay, screen.replay)
        station.use { toggleReplay() }
        assertEquals(ReplayButton.Pause, screen.replay)
        assertEquals(10, screen.timeSpeed)
        station.use { toggleRun() }
        assertEquals(100, screen.timeSpeed)
    }

    @Test
    fun `slow motion is saved, but not the slow motion of a replay`() {
        station.setTimeSpeed(30)
        assertEquals(30, game.state.value.preferences.timeSpeed)
        assertEquals(30, EngineStation(game).screen.value.timeSpeed)
    }

    @Test
    fun `wear reaches the car, and a hard life ends in a rebuild`() {
        game.change { state -> state.withCar { it.copy(build = Presets.bomb.build, wear = 99.9) } }
        station.use { toggleRun() }
        play(15.0)
        assertNotNull(screen.failure)
        assertEquals(100.0, game.state.value.car.wear, 0.0)
        val money = game.state.value.car.money
        station.rebuild()
        assertNull(screen.failure)
        assertEquals(0.0, game.state.value.car.wear, 0.0)
        assertTrue(game.state.value.car.money < money)
        station.use { toggleRun() }
        play(1.0)
        assertTrue(screen.isRunning || station.room.ignition.isCranking)
    }

    @Test
    fun `an engine destroyed elsewhere is still destroyed here`() {
        game.change { it.withWear(100.0) }
        play(0.1)
        assertEquals(Failure.Bearings, screen.failure)
        station.use { toggleRun() }
        play(1.0)
        assertFalse(screen.isRunning)
    }

    @Test
    fun `a cold morning is saved and cools the engine, and the menu says so`() {
        station.openMenu(true)
        station.waitFor(Morning.Cold)
        assertEquals(Morning.Cold, game.state.value.morning)
        assertEquals("Engine −10°C, off", station.starting.value.engine)
        station.doChore { skipWarmUp() }
        assertTrue(station.starting.value.isWarm)
    }

    @Test
    fun `the spark test shows the tired coil without starting the engine`() {
        station.openMenu(true)
        station.doChore { startSparkTest() }
        play(4.0)
        station.doChore { endSparkTest() }
        assertFalse(screen.isRunning)
        assertTrue(station.starting.value.plugs.none { it == PlugSpark.Untested })
    }

    @Test
    fun `leaving the page lets go of everything`() {
        station.use { toggleHold() }
        play(3.0)
        station.leave()
        assertFalse(screen.isHolding)
        assertFalse(screen.isMenuOpen)
    }

    @Test
    fun `the pedal revs a running engine, but not during a run`() {
        station.use { turnKey(Key.Start) }
        play(4.0)
        station.use { releaseStart() }
        station.use { toggleLoad() }
        play(1.0)
        val idle = station.room.engine.rpm
        station.press(1f)
        play(1.0)
        assertTrue(station.room.engine.rpm > idle + 1000)
        station.press(0f)
        play(4.0)
        station.use { toggleLoad() }
        station.use { toggleRun() }
        play(0.5)
        station.press(0f)
        assertEquals(1.0, station.room.engine.pedal, 0.0)
    }
}
