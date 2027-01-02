package com.tortugas12.carsim.app.garage

import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasText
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
import com.tortugas12.carsim.sim.Setting
import com.tortugas12.carsim.sim.catalog.FuelParts
import org.junit.Assert.assertEquals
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
class TuneMenuTest(private val device: String, private val qualifiers: String) {
    @get:Rule val compose = createComposeRule()

    private val game = GameViewModel(RuntimeEnvironment.getApplication(), Random(1))

    @Before
    fun open() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.showScreen { CarSimApp(game) }
        compose.onNodeWithText("Tune").performClick()
    }

    private val tune get() = game.state.value.car.build.tune

    private fun tap(name: String) = compose.onNodeWithContentDescription(name).performScrollTo().performClick()

    private fun check(name: String) {
        compose.assertLayoutRules()
        compose.takePicture("tune_${name}_$device")
    }

    @Test
    fun aLockedSettingLeadsToThePartThatOpensIt() {
        check("locked")
        compose.onNodeWithText("Ignition timing").performScrollTo().performClick()
        assertEquals(FuelParts.ecu, game.garage.screen.value.category)
    }

    @Test
    fun aStepOnASliderCanBeTakenBack() {
        // The page tabs have a Suspension too. Theirs sits beside the Dyno tab.
        compose.onAllNodesWithText("Suspension").filterToOne(!hasAnySibling(hasText("Dyno"))).performClick()
        tap("Raise Front pressure")
        assertEquals(32.5, tune[Setting.PressureFront], 0.0)
        compose.onNodeWithText("32.5 psi").assertExists()
        check("suspension")
        compose.onNodeWithContentDescription("More").performClick()
        compose.onNodeWithText("Undo last change").performClick()
        assertEquals(32.0, tune[Setting.PressureFront], 0.0)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Devices.all.map { arrayOf(it.key, it.value) }
    }
}
