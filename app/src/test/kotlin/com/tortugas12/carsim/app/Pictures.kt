package com.tortugas12.carsim.app

import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage

/**
 * Shows a screen in the game's look, without tap ripples.
 * Android animates ripples in real time, so they would make pictures differ from run to run.
 */
fun ComposeContentTestRule.showScreen(content: @Composable () -> Unit) = setContent {
    CarSimTheme { CompositionLocalProvider(LocalRippleConfiguration provides null, content = content) }
}

/** Saves or compares a picture of the whole screen. */
fun ComposeContentTestRule.takePicture(name: String) {
    onRoot().captureRoboImage("src/test/screenshots/$name.png")
}
