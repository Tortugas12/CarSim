package com.tortugas12.carsim.game.garage

import com.tortugas12.carsim.sim.Build
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.FuelParts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TuningTest {
    private val stock = Build()
    private val tunable = stock.fit(FuelParts.ecu, FuelParts.ecu.options.lastIndex)

    private fun Build.dial(setting: Setting) =
        TuneGroup.entries.flatMap { dialsFor(it, this) }.single { it.setting == setting }

    @Test
    fun aStockEngineIsLockedAndSaysWhatItNeeds() {
        val timing = stock.dial(Setting.Timing)
        assertTrue(timing.isLocked)
        assertEquals("a piggyback ECU", timing.lock?.needs)
        assertEquals(FuelParts.ecu, timing.lock?.category)
    }

    @Test
    fun aBetterComputerOpensTheDialAsFarAsItAllows() {
        assertFalse(tunable.dial(Setting.Timing).isLocked)
    }

    @Test
    fun boostIsOnlyListedWhenSomethingCanMakeIt() {
        assertTrue(dialsFor(TuneGroup.Engine, stock).none { it.setting == Setting.Boost })
        val turbo = AirParts.induction.options.indexOfLast { it.spec.isTurbo }
        assertTrue(dialsFor(TuneGroup.Engine, stock.fit(AirParts.induction, turbo)).any { it.setting == Setting.Boost })
    }

    @Test
    fun everySettingHasExactlyOneDial() {
        val turbo = AirParts.induction.options.indexOfLast { it.spec.isTurbo }
        val build = stock.fit(AirParts.induction, turbo)
        val listed = TuneGroup.entries.flatMap { dialsFor(it, build) }.map { it.setting }
        assertEquals(Setting.entries.toSet(), listed.toSet())
        assertEquals(Setting.entries.size, listed.size)
    }

    @Test
    fun aDialStopsOnWholeStepsInsideItsEnds() {
        val toe = stock.dial(Setting.ToeFront)
        assertEquals(0.15, toe.snap(0.16), 0.0)
        assertEquals(0.4, toe.snap(3.0), 0.0)
    }

    @Test
    fun aReadingShowsItsUnitAndWhichWayItGoes() {
        assertEquals("+0.10°", stock.dial(Setting.ToeRear).reading)
        assertEquals("−0.5°", stock.dial(Setting.CamberFront).reading)
        assertEquals("32.0 psi", stock.dial(Setting.PressureFront).reading)
    }
}
