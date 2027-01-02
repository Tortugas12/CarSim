package com.tortugas12.carsim.app

import android.view.KeyEvent
import android.view.ViewGroup
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.requestFocus
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Keys sent to the real activity, as Android does. */
@RunWith(RobolectricTestRunner::class)
class KeyboardTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /** Android leaves touch mode at the first key, and buttons can only have focus after that. */
    @Before
    fun leaveTouchMode() {
        InstrumentationRegistry.getInstrumentation().setInTouchMode(false)
        compose.runOnUiThread {
            val content = compose.activity.findViewById<ViewGroup>(android.R.id.content).getChildAt(0) as ViewGroup
            content.getChildAt(0).requestFocusFromTouch()
        }
        compose.waitForIdle()
    }

    private fun press(key: Int) = compose.runOnUiThread {
        compose.activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, key))
        compose.activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, key))
    }

    /** Android focuses a button by itself when someone first touches a keyboard. */
    @Test
    fun spaceRunsTheEngineEvenWhenAButtonHasFocus() {
        compose.onNodeWithText("Top").requestFocus()
        compose.onNodeWithText("Top").assertIsFocused()
        press(KeyEvent.KEYCODE_SPACE)
        compose.onNodeWithText("Stop").assertIsEnabled()
        press(KeyEvent.KEYCODE_SPACE)
        compose.onNodeWithText("Stop").assertIsNotEnabled()
    }

    @Test
    fun enterStillPressesTheFocusedButton() {
        compose.onNodeWithText("Drive").requestFocus()
        press(KeyEvent.KEYCODE_ENTER)
        compose.onNodeWithText("Hold rpm").requestFocus()
        press(KeyEvent.KEYCODE_ENTER)
        compose.onNodeWithText("Stop").assertIsEnabled()
    }

    @Test
    fun theThingsThatMovedAreReachedByKeys() {
        compose.onNodeWithContentDescription("More").requestFocus()
        press(KeyEvent.KEYCODE_ENTER)
        compose.onNodeWithText("Undo last change").assertExists()
        press(KeyEvent.KEYCODE_BACK)
        compose.onNodeWithContentDescription("Time controls").requestFocus()
        press(KeyEvent.KEYCODE_ENTER)
        compose.onNodeWithContentDescription("Slower").assertExists()
        compose.onNodeWithText("Drive").requestFocus()
        press(KeyEvent.KEYCODE_ENTER)
        compose.onNodeWithText("Starting").requestFocus()
        press(KeyEvent.KEYCODE_ENTER)
        compose.onNodeWithText("Cold start").assertExists()
    }
}
