package com.tortugas12.carsim.app.dyno

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.tortugas12.carsim.app.CarSimTheme
import com.tortugas12.carsim.app.Devices
import com.tortugas12.carsim.app.assertLayoutRules
import com.tortugas12.carsim.app.takePicture
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DynoPageTest(private val device: String, private val qualifiers: String) {
    @get:Rule val compose = createComposeRule()

    private fun open() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        val model = DynoViewModel(worker = Dispatchers.Unconfined)
        compose.setContent { CarSimTheme { DynoPage(model) } }
    }

    private fun tap(label: String) = compose.onNodeWithText(label).performScrollTo().performClick()

    @Test
    fun theStockCarMakes117WheelHorsepower() {
        open()
        tap("Run the dyno")
        compose.onNodeWithText("117 whp").assertExists()
        compose.assertLayoutRules()
        compose.takePicture("dyno_$device")
    }

    @Test
    fun choosingAnotherCarClearsTheOldRun() {
        open()
        tap("Run the dyno")
        tap("Big money")
        compose.onNodeWithText("No runs yet").assertExists()
        tap("Run the dyno")
        compose.onNodeWithText("No runs yet").assertDoesNotExist()
        compose.assertLayoutRules()
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Devices.all.map { arrayOf(it.key, it.value) }
    }
}
