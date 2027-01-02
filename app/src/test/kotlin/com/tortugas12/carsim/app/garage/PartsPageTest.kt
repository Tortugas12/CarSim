package com.tortugas12.carsim.app.garage

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.tortugas12.carsim.app.CarSimApp
import com.tortugas12.carsim.app.Devices
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.assertLayoutRules
import com.tortugas12.carsim.app.showScreen
import com.tortugas12.carsim.app.takePicture
import com.tortugas12.carsim.game.dollars
import com.tortugas12.carsim.sim.catalog.AirParts
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

/** The shop on every screen shape: open it, look at a shelf, buy, and take it back. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PartsPageTest(private val device: String, private val qualifiers: String) {
    @get:Rule val compose = createComposeRule()
    private val game by lazy { GameViewModel(RuntimeEnvironment.getApplication(), Random(1)) }

    @Before
    fun open() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        game.change { state -> state.withCar { it.copy(money = 5000) } }
        compose.showScreen { CarSimApp(game) }
        compose.onNodeWithText("Parts").performClick()
    }

    private val car get() = game.state.value.car

    private fun check(name: String) {
        compose.assertLayoutRules()
        compose.takePicture("parts_${name}_$device")
    }

    private fun more() = compose.onNodeWithContentDescription("More").performClick()

    @Test
    fun theShelvesAreListed() {
        compose.onNodeWithText("Block").assertExists()
        check("shelves")
    }

    @Test
    fun aPartCanBeBoughtAndTakenBack() {
        val exhaust = AirParts.exhaust.options[1]
        // The exhaust is on the Pipes tab.
        compose.onNodeWithText("Pipes").performClick()
        compose.onNodeWithText("Exhaust").performScrollTo().performClick()
        more()
        compose.onNodeWithText("Undo last change").assertIsNotEnabled()
        more()
        compose.onNodeWithText(exhaust.name).performScrollTo().performClick()
        // The guess is worked out in the background.
        compose.waitUntil(WAIT_MS) { compose.onAllNodesWithText(GUESS).fetchSemanticsNodes().isNotEmpty() }
        assertEquals(car.build.fit(AirParts.exhaust, 1), game.garage.previewBuild())
        compose.onNodeWithText("Preview").assertExists()
        check("shelf")
        compose.onNodeWithText("Buy for ${dollars(exhaust.price)}").performScrollTo().performClick()
        compose.onNodeWithText("Fitted").assertExists()
        more()
        compose.onNodeWithText("Undo last change").assertIsEnabled().performClick()
        compose.onNodeWithText("Fit it").assertExists()
    }

    @Test
    fun closingTheShopBringsTheEngineControlsBack() {
        compose.onNodeWithContentDescription("Close").performClick()
        compose.onNodeWithText("Drive").assertExists()
    }

    companion object {
        private const val GUESS = "Dot's guess on your car:"
        private const val WAIT_MS = 10_000L

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Devices.all.map { arrayOf(it.key, it.value) }
    }
}
