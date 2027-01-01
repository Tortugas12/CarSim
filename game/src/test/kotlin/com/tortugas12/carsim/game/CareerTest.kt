package com.tortugas12.carsim.game

import com.tortugas12.carsim.game.career.Ladder
import com.tortugas12.carsim.game.career.Story
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.game.garage.Repairs
import com.tortugas12.carsim.game.garage.Shop
import com.tortugas12.carsim.game.garage.UndoHistory
import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import com.tortugas12.carsim.sim.catalog.Rivals
import com.tortugas12.carsim.sim.race.Races
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class CareerTest {
    private val plugs = PartChoice(FuelParts.ignition, 1)
    private val turbo = PartChoice(AirParts.induction, 2)

    @Test
    fun `fitting new plugs cures the misfire and moves the story on`() {
        val start = GameState()
        assertEquals("Cure the misfire", Story.current(start.career).goal)
        val fixed = start.withCar { Shop.fit(Shop.buy(it, plugs), plugs) }
        assertEquals(1, fixed.career.job)
        assertEquals(CarSlot.STARTING_MONEY - plugs.part.price, fixed.career.money)
    }

    @Test
    fun `a part that is too expensive can't be bought`() {
        val car = CarSlot(money = turbo.part.price - 1)
        assertSame(car, Shop.buy(car, turbo))
        assertTrue(Shop.buy(car.copy(money = turbo.part.price), turbo).owns(turbo))
    }

    @Test
    fun `buying the part being saved for clears the goal`() {
        val car = Shop.saveFor(CarSlot(money = 9000), turbo)
        assertEquals(turbo, car.savingFor)
        assertNull(Shop.buy(car, turbo).savingFor)
        assertNull(Shop.saveFor(car, turbo).savingFor)
    }

    @Test
    fun `only a spare part can be sold, for half`() {
        val bought = Shop.buy(CarSlot(money = 9000), turbo)
        val fitted = Shop.fit(bought, turbo)
        assertSame(fitted, Shop.sell(fitted, turbo))
        val sold = Shop.sell(bought, turbo)
        assertEquals(9000 - turbo.part.price / 2, sold.money)
        assertFalse(sold.owns(turbo))
    }

    @Test
    fun `undo never brings back a part that was sold`() {
        val undo = UndoHistory()
        val bought = Shop.fit(Shop.buy(CarSlot(money = 9000), turbo), turbo)
        undo.remember(bought.build)
        val stock = Shop.sell(Shop.fit(bought, turbo.copy(option = 0)), turbo)
        val earlier = checkNotNull(undo.takeLast())
        assertEquals(0, Shop.restore(stock, earlier, isCareer = true).build.optionIn(AirParts.induction))
        assertEquals(2, Shop.restore(stock, earlier, isCareer = false).build.optionIn(AirParts.induction))
    }

    @Test
    fun `rivals open one at a time in a career, and all at once in the sandbox`() {
        val (dave, carl, linda) = Rivals.all
        val car = CarSlot(beaten = setOf(dave.id))
        assertTrue(Ladder.isOpen(car, carl, isCareer = true))
        assertFalse(Ladder.isOpen(car, linda, isCareer = true))
        assertTrue(Ladder.isOpen(car, linda, isCareer = false))
        assertEquals(carl, Ladder.chosen(car, linda.id, isCareer = true))
    }

    @Test
    fun `a rematch pays at most half`() {
        val dave = Rivals.all.first()
        val first = Ladder.purse(CarSlot(), dave) { error("The first win doesn't need odds") }
        val again = Ladder.purse(CarSlot(beaten = setOf(dave.id)), dave) { Races.odds(Build(), dave) }
        assertEquals(dave.purse, first)
        assertTrue("$again", again in 1..dave.purse / 2)
    }

    @Test
    fun `sweeping the shop only helps someone who is broke and has never won`() {
        assertEquals(150, Ladder.sweep(CarSlot(money = 50)).money)
        assertEquals(100, Ladder.sweep(CarSlot(money = 100)).money)
        assertEquals(50, Ladder.sweep(CarSlot(money = 50, beaten = setOf("dave"))).money)
    }

    @Test
    fun `a rebuild can put the player in debt, and freshening can't`() {
        val dead = CarSlot(wear = 100.0, money = 10)
        assertEquals(10 - Repairs.rebuildCost(dead), Repairs.rebuild(dead, isCareer = true).money)
        assertEquals(10, Repairs.rebuild(dead, isCareer = false).money)
        val worn = CarSlot(wear = 50.0, money = 10)
        assertSame(worn, Repairs.freshen(worn, isCareer = true))
        assertEquals(0.0, Repairs.freshen(worn.copy(money = 250), isCareer = true).wear, 0.0)
    }

    @Test
    fun `the career car is untouched by the sandbox`() {
        val state = GameState().switchMode().withCar { Shop.fit(it, turbo) }.withWear(100.0)
        assertEquals(CarSlot(), state.career)
        assertEquals(0.0, state.switchMode().switchMode().sandbox.wear, 0.0)
    }
}
