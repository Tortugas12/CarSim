package com.tortugas12.carsim.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GameSliderTest {
    @get:Rule val compose = createComposeRule()

    private var value by mutableFloatStateOf(0.2f)

    /** Where the thumb is drawn, as a share of the track. */
    private val shown
        get() = compose.onNodeWithContentDescription("Speed").fetchSemanticsNode()
            .config[SemanticsProperties.ProgressBarRangeInfo].current

    @Test
    fun theThumbFollowsADrag() {
        compose.setContent { GameSlider("Speed", value, onChange = { value = it }) }
        val slider = compose.onNodeWithContentDescription("Speed")
        // The finger stays down, as it does while someone watches the thumb.
        slider.performTouchInput {
            down(centerLeft)
            moveTo(center)
        }
        compose.waitForIdle()
        slider.performTouchInput { moveTo(centerRight) }
        compose.waitForIdle()
        assertEquals(1f, value, 0.05f)
        assertEquals(value, shown, 0.001f)
        slider.performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(value, shown, 0.001f)
    }
}
