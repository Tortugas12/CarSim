package com.tortugas12.carsim.app

import android.view.KeyEvent
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Plays with the engine the way a person would, from outside the app. Compose's own test tools would hold the engine
 * still, so this is the only place where it runs in real time on real Android.
 */
class EngineOnAndroidTest {
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private lateinit var app: ActivityScenario<MainActivity>

    @Before
    fun open() {
        // The engine never stops moving, so don't wait for the screen to become still.
        Configurator.getInstance().waitForIdleTimeout = 0
        app = ActivityScenario.launch(MainActivity::class.java)
        find("Engine").click()
        find("Run")
    }

    @After
    fun close() = app.close()

    private fun find(text: String, seconds: Int = 20): UiObject2 {
        val found = device.wait(Until.findObject(By.text(text)), seconds * 1000L)
        assertNotNull("\"$text\" did not appear", found)
        return found
    }

    @Test
    fun aRunFinishesAndReplays() {
        find("Run").click()
        find("Running at full speed")
        find("Replay", seconds = 60).click()
        find("Pause")
        find("Close").click()
        find("Run")
    }

    @Test
    fun aColdEngineStartsWhileStartIsHeld() {
        find("Starting").click()
        find("Freezing, −10°").click()
        find("Engine off and cold, −10°C")
        find("Start").click(HOLD_MILLIS)
        assertTrue(device.wait(Until.hasObject(By.textStartsWith("Warming up")), 20_000L))
    }

    @Test
    fun theGamepadStartsTheEngineAndTurnsPages() {
        device.pressKeyCode(KeyEvent.KEYCODE_SPACE)
        find("Stop")
        device.pressKeyCode(KeyEvent.KEYCODE_BUTTON_R1)
        find("Run the dyno")
        device.pressKeyCode(KeyEvent.KEYCODE_BUTTON_L1)
        find("Hold rpm")
    }

    @Test
    fun theEngineKeepsRunningWhenTheScreenIsRebuilt() {
        find("Hold rpm").click()
        find("Drag the graph to change the rpm")
        app.recreate()
        find("Drag the graph to change the rpm")
        find("Stop").click()
    }

    private companion object {
        const val HOLD_MILLIS = 15_000L
    }
}
