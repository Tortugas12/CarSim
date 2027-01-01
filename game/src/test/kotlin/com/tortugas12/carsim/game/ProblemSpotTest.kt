package com.tortugas12.carsim.game

import com.tortugas12.carsim.game.engine.Demonstrations
import com.tortugas12.carsim.game.engine.EngineControls
import com.tortugas12.carsim.game.engine.EngineLoop
import com.tortugas12.carsim.game.engine.EngineRoom
import com.tortugas12.carsim.game.engine.ProblemSpot
import com.tortugas12.carsim.game.engine.failingParts
import com.tortugas12.carsim.game.engine.problemInSight
import com.tortugas12.carsim.game.faults.Fault
import com.tortugas12.carsim.game.faults.FaultFinder
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.Presets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProblemSpotTest {
    private val room = EngineRoom()
    private val loop = EngineLoop(room, FixedLuck(0.01))

    private fun play(seconds: Double) = repeat((seconds * 60).toInt()) { loop.tick(1 / 60.0) }

    private fun demonstrate(fault: Fault) {
        room.show(Presets.bomb.build)
        Demonstrations(room).start(FaultFinder.check(Presets.bomb.build).first { it.fault == fault })
        play(1.0)
    }

    @Test
    fun `a resting engine has nothing to point at`() {
        play(1.0)
        assertNull(room.problemInSight())
        assertTrue(room.failingParts().isEmpty())
    }

    @Test
    fun `a full run of the tired car shows its misfire`() {
        EngineControls(room).toggleRun()
        var seen: ProblemSpot? = null
        repeat(900) {
            loop.tick(1 / 60.0)
            seen = seen ?: room.problemInSight()
        }
        assertEquals(Fault.Misfire, seen?.fault)
    }

    @Test
    fun `a demonstration points at its own fault`() {
        demonstrate(Fault.Knock)
        assertEquals(Fault.Knock, room.problemInSight()?.fault)
        assertNull(room.problemInSight()?.part)
    }

    @Test
    fun `the gasket and the radiator light up when they fail`() {
        demonstrate(Fault.GasketLeak)
        assertEquals(ProblemSpot(Fault.GasketLeak, BlockParts.gasket), room.problemInSight()?.copy(cylinder = 0))
        assertTrue(BlockParts.gasket in room.failingParts())
        room.engine.coolant = 120.0
        play(0.1)
        assertTrue(FuelParts.radiator in room.failingParts())
    }

    @Test
    fun `a destroyed engine has nothing left to point at`() {
        demonstrate(Fault.Knock)
        assertNotNull(room.problemInSight())
        EngineControls(room).breakDown()
        assertNull(room.problemInSight())
    }
}
