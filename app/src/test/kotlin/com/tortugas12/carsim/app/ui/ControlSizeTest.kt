package com.tortugas12.carsim.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ControlSizeTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun everySharedControlIsTheSameHeight() {
        compose.setContent {
            Column {
                GameButton("Wide", Look.Plain, onClick = {})
                GameButton("Narrow", Look.Plain, onClick = {}, isCompact = true)
                HoldButton("Held", Look.Plain, onHold = {}, onRelease = {})
                CloseButton(onClick = {})
                Segmented(listOf("One", "Two"), "One", title = { it }, onChoose = {})
            }
        }
        listOf("Wide", "Narrow", "Held", "One").forEach {
            compose.onNodeWithText(it).assertHeightIsEqualTo(Tokens.ControlHeight)
        }
        compose.onNodeWithContentDescription("Close").assertHeightIsEqualTo(Tokens.ControlHeight)
    }
}
