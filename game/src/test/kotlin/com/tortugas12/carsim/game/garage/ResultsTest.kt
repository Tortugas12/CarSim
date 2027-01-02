package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.ChassisParts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ResultsTest {
    private val stock = Build()

    private fun fitted(choice: PartChoice) = resultsOf(choice, stock, stock.fit(choice.category, choice.option))

    @Test
    fun aPartThatChangesNothingHasNothingToReport() {
        val results = fitted(PartChoice(AirParts.exhaust, 0))
        assertEquals(emptyList<Change>(), results.changes)
    }

    @Test
    fun betterTiresShowMoreGripAndAQuickerQuarterMile() {
        val changes = fitted(PartChoice(ChassisParts.tires, ChassisParts.tires.options.lastIndex)).changes
        assertTrue(changes.toString(), changes.any { it.name == "Cornering grip" && it.isBetter })
        assertTrue(changes.toString(), changes.any { it.name == "Quarter mile" && it.isBetter })
    }

    @Test
    fun aBigTurboOnAStockEngineSaysWhatHoldsItBack() {
        val turbo = AirParts.induction.options.indexOfLast { it.spec.isTurbo }
        val held = fitted(PartChoice(AirParts.induction, turbo)).heldBack
        assertNotNull(held)
        assertTrue(held!!.by.isNotEmpty())
        assertTrue(held.possible > held.unlocked)
    }
}
