package com.tortugas12.carsim.app.garage

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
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
import com.tortugas12.carsim.game.career.Story
import com.tortugas12.carsim.game.garage.CarSlot
import com.tortugas12.carsim.game.garage.PartChoice
import com.tortugas12.carsim.sim.catalog.AirParts
import com.tortugas12.carsim.sim.catalog.Presets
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
class CareerScreenTest(private val device: String, private val qualifiers: String) {
    @get:Rule val compose = createComposeRule()

    private val game = GameViewModel(RuntimeEnvironment.getApplication(), Random(1))
    private val exhaust = PartChoice(AirParts.exhaust, 1)
    private val car get() = game.state.value.car
    private val job get() = Story.current(game.state.value.career)

    @Before
    fun open() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.showScreen { CarSimApp(game) }
    }

    /** An open story on a short screen has the goal twice. The first is the one in the header. */
    private fun tap(words: String) = compose.onAllNodesWithText(words).onFirst().performClick()

    /** Under the shelves, which have to be scrolled. */
    private fun scrollAndTap(words: String) = compose.onNodeWithText(words).performScrollTo().performClick()

    private fun more() = compose.onNodeWithContentDescription("More").performClick()

    private val isStoryShown get() = compose.onAllNodesWithText(job.text).fetchSemanticsNodes().isNotEmpty()

    private fun check(name: String) {
        compose.waitForIdle()
        compose.assertLayoutRules()
        compose.takePicture("career_${name}_$device")
    }

    @Test
    fun theStoryOpensAndClosesWithATap() {
        // It starts open, except on a screen too short to spare the room.
        if (!isStoryShown) tap(job.goal)
        compose.onNodeWithText(job.text).assertExists()
        check("story")
        tap(job.goal)
        compose.onNodeWithText(job.text).assertDoesNotExist()
    }

    @Test
    fun theStoryKeepsToTheEnginePage() {
        tap("Dyno")
        compose.onNodeWithText(job.goal).assertDoesNotExist()
        tap("Engine")
        compose.onAllNodesWithText(job.goal).onFirst().assertExists()
    }

    @Test
    fun savingUpShowsHowFarThereIsToGo() {
        compose.runOnUiThread { game.garage.saveFor(PartChoice(AirParts.exhaust, 2)) }
        compose.onNodeWithText("\$300 of \$640").assertExists()
        check("saving")
        game.change { state -> state.withCar { it.copy(money = 700) } }
        compose.onNodeWithText("Go get it").performClick()
        assertEquals(AirParts.exhaust, game.garage.screen.value.category)
        assertEquals(2, game.garage.screen.value.option)
    }

    @Test
    fun restartingACareerAsksTwice() {
        // The exhaust costs more than a new career starts with.
        game.change { state -> state.withCar { it.copy(money = exhaust.part.price) } }
        compose.runOnUiThread { game.garage.buy(exhaust) }
        compose.runOnUiThread { game.garage.delivery.dismiss() }
        more()
        tap("Restart career")
        assertEquals(1, car.build.optionIn(AirParts.exhaust))
        tap("Erase it all? Tap again")
        assertEquals(CarSlot(), car)
    }

    @Test
    fun theSandboxStartsFromReadyMadeBuilds() {
        more()
        tap("Sandbox")
        tap("Parts")
        scrollAndTap(Presets.na.name)
        assertEquals(Presets.na.build, car.build)
        check("builds")
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Devices.all.map { arrayOf(it.key, it.value) }
    }
}
