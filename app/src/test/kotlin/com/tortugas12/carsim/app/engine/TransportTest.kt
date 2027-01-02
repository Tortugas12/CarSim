package com.tortugas12.carsim.app.engine

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.tortugas12.carsim.app.CarSimApp
import com.tortugas12.carsim.app.Devices
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.assertLayoutRules
import com.tortugas12.carsim.app.showScreen
import com.tortugas12.carsim.app.takePicture
import com.tortugas12.carsim.game.engine.Key
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

/** Run, Stop, Play and Pause each do one thing, and the key has its three positions. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class TransportTest(private val device: String, private val qualifiers: String) {
    @get:Rule val compose = createComposeRule()

    private val game = GameViewModel(RuntimeEnvironment.getApplication(), Random(1))

    @Before
    fun open() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.showScreen { CarSimApp(game) }
    }

    private fun node(words: String) = compose.onNodeWithText(words)

    private fun press(words: String) {
        node(words).performClick()
        compose.waitForIdle()
    }

    private fun move(seconds: Double) {
        repeat((seconds / FRAME).toInt()) { game.engine.frame(FRAME) }
        compose.waitForIdle()
    }

    @Test
    fun aReplayPlaysAndPausesAsOftenAsWanted() {
        node("Stop").assertIsNotEnabled()
        press("Run")
        node("Run").assertIsNotEnabled()
        move(RUN_SECONDS)
        node("Pause").assertIsNotEnabled()
        repeat(2) {
            press("Play")
            node("Play").assertIsNotEnabled()
            compose.assertLayoutRules()
            press("Pause")
            node("Pause").assertIsNotEnabled()
        }
        compose.takePicture("transport_replay_$device")
        press("Stop")
        node("Play").assertIsEnabled()
        press("Play")
        press("Run")
        node("Play").assertDoesNotExist()
    }

    @Test
    fun aReplayHasItsOwnWayOut() {
        press("Run")
        move(RUN_SECONDS)
        node("Exit replay").assertDoesNotExist()
        press("Play")
        compose.assertLayoutRules()
        compose.takePicture("transport_exit_$device")
        press("Exit replay")
        node("Exit replay").assertDoesNotExist()
        node("Play").assertIsEnabled()
        node("Stop").assertIsNotEnabled()
        assertEquals(null, game.engine.room.replay)
    }

    @Test
    fun theKeyTurnsToAccessoriesAndBack() {
        press("ACC")
        assertEquals(Key.Acc, game.engine.screen.value.key)
        node("Accessories on. Hold IGN to start.").assertExists()
        compose.assertLayoutRules()
        compose.takePicture("transport_acc_$device")
        press("Off")
        assertEquals(Key.Off, game.engine.screen.value.key)
    }

    companion object {
        private const val FRAME = 0.05
        private const val RUN_SECONDS = 20.0

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Devices.all.map { arrayOf(it.key, it.value) }
    }
}
