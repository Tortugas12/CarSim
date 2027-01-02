package com.tortugas12.carsim.app

import android.os.SystemClock
import android.view.KeyEvent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Configurator
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.util.regex.Pattern

/**
 * Plays with the engine the way a person would, from outside the app. Compose's own test tools would hold the engine
 * still, so this is the only place where it runs in real time on real Android.
 *
 * ActivityScenario is no use here. It waits for the app to have nothing left to do, and a running engine always has.
 */
class EngineOnAndroidTest {
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
    private val app = InstrumentationRegistry.getInstrumentation().targetContext.packageName

    @Before
    fun open() {
        Configurator.getInstance().waitForIdleTimeout = 0
        device.executeShellCommand("am start -W --activity-clear-task -n $app/${MainActivity::class.java.name}")
        waitForFocus()
        find("Engine").click()
        find("Run")
    }

    @After
    fun close() {
        device.unfreezeRotation()
        device.pressHome()
    }

    private fun focus() = device.executeShellCommand("dumpsys window").lines().filter { "mCurrentFocus" in it }

    /** Keys go to the window in focus, which can come a moment after the app is on the screen. */
    private fun waitForFocus() {
        val end = SystemClock.uptimeMillis() + FOCUS_MILLIS
        while (focus().none { app in it }) {
            // The screen is only read on failure. Reading it while it changes can itself throw.
            if (SystemClock.uptimeMillis() >= end) fail("The app never got focus. ${whatIsThere()}")
            SystemClock.sleep(PAUSE_MILLIS)
        }
    }

    private fun whatIsThere(): String {
        val words = device.findObjects(By.text(Pattern.compile(".+"))).mapNotNull { it.text }
        return "On the screen: $words. Focus: ${focus()}"
    }

    private fun find(text: String, seconds: Int = 20): UiObject2 {
        val found = device.wait(Until.findObject(By.text(text)), seconds * 1000L)
        if (found == null) fail("\"$text\" did not appear. ${whatIsThere()}")
        return found!!
    }

    /** A button that can't be used is still on the screen, so being there says nothing. */
    private fun waitUntilEnabled(text: String) {
        val end = SystemClock.uptimeMillis() + FOCUS_MILLIS
        while (!isEnabled(find(text))) {
            if (SystemClock.uptimeMillis() >= end) fail("\"$text\" stayed disabled. ${whatIsThere()}")
            SystemClock.sleep(PAUSE_MILLIS)
        }
    }

    /** The words can sit on the button itself or just inside it. */
    private fun isEnabled(words: UiObject2) = words.isEnabled && words.parent?.isEnabled != false

    @Test
    fun aRunFinishesAndReplays() {
        find("Run").click()
        find("Running at full speed")
        find("Play", seconds = 60).click()
        waitUntilEnabled("Pause")
        find("Pause").click()
        waitUntilEnabled("Play")
        find("Play").click()
        waitUntilEnabled("Stop")
        find("Stop").click()
        waitUntilEnabled("Run")
    }

    @Test
    fun aColdEngineStartsWhileStartIsHeld() {
        find("Drive").click()
        find("Starting").click()
        find("Freezing, −10°").click()
        find("Engine off and cold, −10°C")
        find("IGN").click(HOLD_MILLIS)
        assertTrue(device.wait(Until.hasObject(By.textStartsWith("Warming up")), 20_000L))
    }

    @Test
    fun theKeyboardAndGamepadWorkAfterTouch() {
        // Android keeps the first Space, Tab or arrow after a touch for itself, to switch to keyboard control.
        device.pressKeyCode(KeyEvent.KEYCODE_TAB)
        device.pressKeyCode(KeyEvent.KEYCODE_SPACE)
        waitUntilEnabled("Stop")
        device.pressKeyCode(KeyEvent.KEYCODE_BUTTON_R1)
        find("No runs yet")
        device.pressKeyCode(KeyEvent.KEYCODE_BUTTON_L1)
        find("Drive")
    }

    @Test
    fun theEngineKeepsRunningWhenTheScreenTurns() {
        find("Drive").click()
        find("Hold rpm").click()
        find("Drag the graph to change the rpm")
        device.setOrientationLeft()
        waitForFocus()
        find("Drag the graph to change the rpm")
        find("Stop").click()
    }

    private companion object {
        const val FOCUS_MILLIS = 20_000L
        const val PAUSE_MILLIS = 200L
        const val HOLD_MILLIS = 15_000L
    }
}
