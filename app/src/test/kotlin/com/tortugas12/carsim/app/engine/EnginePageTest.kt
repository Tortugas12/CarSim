package com.tortugas12.carsim.app.engine

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.tortugas12.carsim.app.CarSimApp
import com.tortugas12.carsim.app.Devices
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.assertLayoutRules
import com.tortugas12.carsim.app.showScreen
import com.tortugas12.carsim.app.takePicture
import com.tortugas12.carsim.game.Morning
import com.tortugas12.carsim.sim.catalog.Presets
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

/** Pictures of the engine page in every state, on every screen shape. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class EnginePageTest(private val device: String, private val qualifiers: String) {
    @get:Rule val compose = createComposeRule()
    private val game by lazy { GameViewModel(RuntimeEnvironment.getApplication(), Random(SEED)) }

    @Before
    fun open() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.showScreen { CarSimApp(game) }
    }

    /** Compose tests hold the page's own clock still, so that every run draws the same frames. */
    private fun play(seconds: Double) {
        compose.runOnIdle { repeat((seconds * FRAMES).toInt()) { game.engine.frame(1.0 / FRAMES) } }
        compose.waitForIdle()
    }

    private fun check(name: String) {
        compose.assertLayoutRules()
        compose.takePicture("engine_${name}_$device")
    }

    @Test
    fun aRunFillsTheGraph() {
        compose.onNodeWithText("Run").performClick()
        play(3.5)
        compose.onNodeWithText("Running at full speed").assertExists()
        check("running")
        play(12.0)
        compose.onNodeWithText("Replay").assertExists()
        check("after_run")
    }

    @Test
    fun everySideCanBeSeen() {
        for (side in listOf("Side", "Top", "All")) {
            compose.onNodeWithText(side).performClick()
            compose.onNodeWithText(side).assertIsSelected()
            play(0.1)
            check(side.lowercase())
        }
    }

    @Test
    fun theStartingMenuLeavesTheKeyInReach() {
        game.engine.waitFor(Morning.Cold)
        compose.onNodeWithText("Drive").performClick()
        compose.onNodeWithText("Starting").performClick()
        play(0.1)
        compose.onNodeWithText("Start").assertExists()
        check("starting")
    }

    @Test
    fun aFailingPartLightsUp() {
        game.change { state -> state.withCar { it.copy(build = Presets.bomb.build) } }
        compose.onNodeWithText("Side").performClick()
        compose.onNodeWithText("Drive").performClick()
        compose.onNodeWithText("Hold rpm").performClick()
        play(1.0)
        game.engine.use { dragTo(5500.0) }
        play(4.0)
        check("failing")
    }

    @Test
    fun aDestroyedEngineOffersARebuild() {
        game.change { it.withWear(100.0) }
        play(0.1)
        check("broken")
    }

    companion object {
        private const val FRAMES = 60
        private const val SEED = 4

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Devices.all.map { arrayOf(it.key, it.value) }
    }
}
