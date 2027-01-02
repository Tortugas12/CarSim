package com.tortugas12.carsim.app.garage

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.tortugas12.carsim.app.CarSimApp
import com.tortugas12.carsim.app.Devices
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.assertLayoutRules
import com.tortugas12.carsim.app.showScreen
import com.tortugas12.carsim.app.takePicture
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.game.garage.Shop
import com.tortugas12.carsim.sim.catalog.AirParts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DeliveryTest(private val device: String, private val qualifiers: String) {
    @get:Rule val compose = createComposeRule()

    private val game = GameViewModel(RuntimeEnvironment.getApplication(), Random(1))
    private val turbo = PartChoice(AirParts.induction, AirParts.induction.options.indexOfLast { it.spec.isTurbo })
    private val car get() = game.state.value.car

    @Before
    fun open() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        game.change { state -> state.withCar { it.copy(money = 50_000) } }
        compose.showScreen { CarSimApp(game) }
    }

    private fun await(text: String) =
        compose.waitUntil(WAIT_MS) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun check(name: String) {
        compose.assertLayoutRules()
        compose.takePicture("delivery_${name}_$device")
    }

    @Test
    fun aBigPartComesInACrateAndSaysWhatItDid() {
        assertTrue(turbo.part.price >= Shop.BIG_PART)
        compose.runOnUiThread { game.garage.buy(turbo) }
        assertTrue(car.owns(turbo))
        assertFalse(car.isFitted(turbo))
        compose.waitForIdle()
        check("crate")
        compose.onNodeWithText("Bolt it in and see what it does").performClick()
        assertTrue(car.isFitted(turbo))
        await("Wheel power")
        check("results")
        compose.onNodeWithText("OK").performClick()
        assertNull(game.garage.delivery.state.value.fitted)
    }

    @Test
    fun aSmallPartGoesStraightOn() {
        val exhaust = PartChoice(AirParts.exhaust, 1)
        compose.runOnUiThread { game.garage.buy(exhaust) }
        assertTrue(car.isFitted(exhaust))
        assertNull(game.garage.delivery.state.value.crate)
        await("${exhaust.part.name} fitted")
    }

    @Test
    fun undoingTakesTheResultsAwayToo() {
        compose.runOnUiThread { game.garage.buy(PartChoice(AirParts.exhaust, 1)) }
        compose.runOnUiThread { game.garage.undo() }
        assertEquals(0, car.build.optionIn(AirParts.exhaust))
        assertNull(game.garage.delivery.state.value.fitted)
    }

    companion object {
        private const val WAIT_MS = 10_000L

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Devices.all.map { arrayOf(it.key, it.value) }
    }
}
