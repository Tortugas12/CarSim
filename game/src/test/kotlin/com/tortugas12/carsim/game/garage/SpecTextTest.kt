package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.Catalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpecTextTest {
    @Test
    fun partsShowTheNumbersTheOriginalShopShowed() {
        assertEquals("9.5:1, holds 400 Nm", specText(BlockParts.pistons.options.first().spec))
    }

    @Test
    fun theEngineShelvesAreAllInTheCatalogAndListedOnce() {
        val shelves = PartGroups.engine.flatMap { it.categories }
        assertEquals(shelves.size, shelves.distinct().size)
        assertTrue(Catalog.categories.containsAll(shelves))
    }
}
