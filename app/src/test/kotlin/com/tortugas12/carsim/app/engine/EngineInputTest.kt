package com.tortugas12.carsim.app.engine

import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import com.tortugas12.carsim.app.CarSimApp
import com.tortugas12.carsim.app.Devices
import com.tortugas12.carsim.app.GameInput
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.Section
import com.tortugas12.carsim.app.showScreen
import com.tortugas12.carsim.game.engine.Key
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import kotlin.random.Random

/** Touch, keyboard and gamepad on the engine page. */
@RunWith(RobolectricTestRunner::class)
class EngineInputTest {
    @get:Rule val compose = createComposeRule()
    private val game by lazy { GameViewModel(RuntimeEnvironment.getApplication(), Random(1)) }
    private val engine get() = game.engine
    private val input by lazy { GameInput(game) }

    @Before
    fun open() {
        RuntimeEnvironment.setQualifiers(Devices.SMALL_PHONE)
        compose.showScreen { CarSimApp(game) }
    }

    private fun play(seconds: Double) {
        compose.runOnIdle { repeat((seconds * 60).toInt()) { engine.frame(1 / 60.0) } }
        compose.waitForIdle()
    }

    private fun trigger(amount: Float): MotionEvent {
        val finger = MotionEvent.PointerProperties().apply { id = 0 }
        val axes = MotionEvent.PointerCoords().apply { setAxisValue(MotionEvent.AXIS_RTRIGGER, amount) }
        return MotionEvent.obtain(
            0, 0, MotionEvent.ACTION_MOVE, 1, arrayOf(finger), arrayOf(axes),
            0, 0, 1f, 1f, 0, 0, InputDevice.SOURCE_JOYSTICK, 0,
        )
    }

    @Test
    fun startCranksOnlyWhileAFingerHoldsIt() {
        compose.onNodeWithText("Start").performTouchInput { down(center) }
        play(0.2)
        assertEquals(Key.Start, engine.screen.value.key)
        compose.onNodeWithText("Start").performTouchInput { up() }
        play(0.2)
        assertEquals(Key.On, engine.screen.value.key)
        compose.onNodeWithText("Let go too early. Hold Start until it catches.").assertExists()
    }

    @Test
    fun draggingTheGraphSetsTheHeldRpm() {
        compose.onNodeWithText("Drive").performClick()
        compose.onNodeWithText("Hold rpm").performClick()
        play(0.1)
        compose.onNodeWithContentDescription("Power and problems by engine speed").performTouchInput {
            down(Offset(width * 0.3f, height / 2f))
            moveTo(Offset(width * 0.7f, height / 2f))
            up()
        }
        val held = engine.room.heldRpm ?: 0.0
        assertTrue("held $held", held in 4900.0..5500.0)
    }

    @Test
    fun theSpeedOfTimeCanBeSteppedAndTyped() {
        compose.onNodeWithContentDescription("Time controls").performClick()
        compose.onNodeWithContentDescription("Slower").performClick()
        assertEquals(75, engine.screen.value.timeSpeed)
        compose.onNodeWithContentDescription("Speed of time in percent").performClick()
        compose.onNodeWithContentDescription("Speed of time in percent").performTextReplacement("12")
        compose.waitForIdle()
        assertEquals(12, engine.screen.value.timeSpeed)
        compose.onNodeWithContentDescription("Speed of time in percent").performTextReplacement("1x")
        compose.onNodeWithContentDescription("Speed of time in percent").assertTextEquals("12")
    }

    @Test
    fun theStartingMenuOpensAndCloses() {
        compose.onNodeWithText("Drive").performClick()
        compose.onNodeWithText("Starting").performClick()
        compose.onNodeWithText("Skip the warm-up").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Close").performClick()
        compose.onNodeWithText("Skip the warm-up").assertDoesNotExist()
    }

    @Test
    fun theKeyboardRunsAndStartsTheEngine() {
        assertTrue(input.press(KeyEvent.KEYCODE_SPACE))
        assertEquals(RunButton.Stop, engine.screen.value.run)
        input.press(KeyEvent.KEYCODE_SPACE)
        input.press(KeyEvent.KEYCODE_O)
        input.press(KeyEvent.KEYCODE_K)
        assertEquals(Key.Start, engine.screen.value.key)
        assertTrue(input.release(KeyEvent.KEYCODE_K))
        assertEquals(Key.On, engine.screen.value.key)
        assertFalse(input.press(KeyEvent.KEYCODE_Q))
    }

    @Test
    fun theGamepadWorksTheKeyTheThrottleAndThePages() {
        input.press(KeyEvent.KEYCODE_BUTTON_START)
        play(4.0)
        input.release(KeyEvent.KEYCODE_BUTTON_START)
        assertTrue(engine.screen.value.isRunning)
        input.move(trigger(0.8f))
        assertEquals(0.8, engine.room.engine.pedal, 0.001)
        input.move(trigger(0f))
        assertEquals(0.0, engine.room.engine.pedal, 0.0)
        input.press(KeyEvent.KEYCODE_BUTTON_L1)
        assertEquals(Section.Race.id, game.state.value.preferences.page)
        input.press(KeyEvent.KEYCODE_BUTTON_R1)
        assertEquals(Section.Engine.id, game.state.value.preferences.page)
    }
}
