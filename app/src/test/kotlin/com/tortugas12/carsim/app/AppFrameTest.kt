package com.tortugas12.carsim.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppFrameTest(private val device: String, private val qualifiers: String) {
    @get:Rule val compose = createComposeRule()

    @Test
    fun frameFitsTheScreen() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.setContent { CarSimTheme { CarSimApp() } }
        compose.assertLayoutRules()
        compose.onRoot().captureRoboImage("src/test/screenshots/frame_$device.png")
    }

    @Test
    fun everyPageOpens() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.setContent { CarSimTheme { CarSimApp() } }
        Section.entries.forEach {
            compose.onNodeWithText(it.title).performClick()
            compose.onNodeWithText(it.title).assertIsSelected()
        }
    }

    @Test
    fun layoutChecksCatchSmallText() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.setContent { Column { Text("tiny", fontSize = 9.sp) } }
        assertThrows(AssertionError::class.java) { compose.assertLayoutRules() }
    }

    @Test
    fun layoutChecksCatchOverflow() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.setContent { Box { Text("wide", Modifier.requiredWidth(3000.dp), fontSize = 16.sp) } }
        assertThrows(AssertionError::class.java) { compose.assertLayoutRules() }
    }

    @Test
    fun layoutChecksCatchTextThatIsCutOff() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.setContent { Text("far too long for this", Modifier.width(40.dp), fontSize = 16.sp, maxLines = 1) }
        assertThrows(AssertionError::class.java) { compose.assertLayoutRules() }
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Devices.all.map { arrayOf(it.key, it.value) }
    }
}
