package com.tortugas12.carsim.app.garage

import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.game.Mode
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.sim.catalog.AirParts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class GarageTest {
    private val game = GameViewModel(RuntimeEnvironment.getApplication())
    private val car get() = game.state.value.car
    private val exhaust = PartChoice(AirParts.exhaust, 1)

    private fun give(money: Int) = game.change { state -> state.withCar { it.copy(money = money) } }

    @Test
    fun buyingPaysForThePartAndFitsIt() {
        give(5000)
        game.garage.buy(exhaust)
        assertEquals(5000 - exhaust.part.price, car.money)
        assertTrue(car.isFitted(exhaust))
        assertTrue(game.garage.screen.value.canUndo)
    }

    @Test
    fun pickingAPartTriesItOnWithoutFittingIt() {
        game.garage.open()
        game.garage.show(AirParts.exhaust)
        assertNull(game.garage.previewBuild())
        game.garage.pick(1)
        game.engine.frame(0.02)
        assertEquals(car.build.fit(AirParts.exhaust, 1), game.engine.room.car.build)
        assertFalse(car.isFitted(exhaust))
        game.garage.close()
        game.engine.frame(0.02)
        assertEquals(car.build, game.engine.room.car.build)
    }

    @Test
    fun aPartTooDearIsLeftOnTheShelf() {
        give(0)
        game.garage.buy(exhaust)
        assertFalse(car.isFitted(exhaust))
        assertFalse(car.owns(exhaust))
    }

    @Test
    fun undoTakesThePartOffButKeepsIt() {
        give(5000)
        game.garage.buy(exhaust)
        game.garage.undo()
        assertFalse(car.isFitted(exhaust))
        assertTrue(car.owns(exhaust))
        assertFalse(game.garage.screen.value.canUndo)
    }

    @Test
    fun aSparePartSellsForHalf() {
        give(5000)
        game.garage.buy(exhaust)
        game.garage.fit(PartChoice(AirParts.exhaust, 0))
        val before = car.money
        game.garage.sell(exhaust)
        assertEquals(before + exhaust.part.price / 2, car.money)
        assertFalse(car.owns(exhaust))
    }

    @Test
    fun theSandboxFitsAnythingAndForgetsUndoOnTheWayBack() {
        game.garage.switchMode()
        game.garage.fit(exhaust)
        assertEquals(Mode.Sandbox, game.state.value.mode)
        assertTrue(car.isFitted(exhaust))
        game.garage.switchMode()
        assertFalse(game.garage.screen.value.canUndo)
        assertFalse(car.isFitted(exhaust))
    }
}
