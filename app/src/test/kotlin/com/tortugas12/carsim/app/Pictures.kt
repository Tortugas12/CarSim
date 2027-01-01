package com.tortugas12.carsim.app

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage

/** Longer than any tap ripple, which would otherwise make pictures differ from run to run. */
private const val SETTLE_MILLIS = 2_000L

/** Saves or compares a picture of the whole screen. */
fun ComposeContentTestRule.takePicture(name: String) {
    mainClock.advanceTimeBy(SETTLE_MILLIS)
    onRoot().captureRoboImage("src/test/screenshots/$name.png")
}
