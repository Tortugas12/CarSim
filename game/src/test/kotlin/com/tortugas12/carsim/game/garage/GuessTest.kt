package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.ChassisParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GuessTest {
    private val stock = Build()

    @Test
    fun aPartThatIsAlreadyOnChangesNothing() {
        val fitted = PartChoice(AirParts.exhaust, 0)
        assertEquals(listOf(Guess("No power change yet", null)), guessFor(fitted, stock))
    }

    @Test
    fun anEngineComputerOpensUpSettings() {
        val best = PartChoice(FuelParts.ecu, FuelParts.ecu.options.lastIndex)
        assertTrue(guessFor(best, stock).any { it.words.startsWith("Unlocks ") && it.isGood == true })
    }

    @Test
    fun aBiggerExhaustSaysWhatItDoesToPower() {
        val words = guessFor(PartChoice(AirParts.exhaust, 1), stock).first().words
        assertTrue(words, words.endsWith("whp") || words == "No power change yet")
    }

    @Test
    fun stickierTiresAreGoodNewsForGripAndTheQuarterMile() {
        val best = PartChoice(ChassisParts.tires, ChassisParts.tires.options.lastIndex)
        val guesses = guessFor(best, stock)
        assertTrue(guesses.toString(), guesses.any { it.words.endsWith("g grip") && it.isGood == true })
        assertTrue(guesses.toString(), guesses.any { it.words.endsWith("quarter mile") && it.isGood == true })
    }
}
