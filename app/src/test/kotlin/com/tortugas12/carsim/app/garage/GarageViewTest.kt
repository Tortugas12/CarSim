package com.tortugas12.carsim.app.garage

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.tortugas12.carsim.app.CarSimApp
import com.tortugas12.carsim.app.Devices
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.assertLayoutRules
import com.tortugas12.carsim.app.showScreen
import com.tortugas12.carsim.app.takePicture
import com.tortugas12.carsim.game.garage.TuneGroup
import com.tortugas12.carsim.render.engine.EngineSide
import com.tortugas12.carsim.render.engine.arrangeStage
import com.tortugas12.carsim.render.engine.engineOnly
import com.tortugas12.carsim.render.engine.place
import com.tortugas12.carsim.sim.catalog.BlockParts
import com.tortugas12.carsim.sim.catalog.ChassisParts
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

/** What the engine drawing shows while parts are chosen and settings changed. */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GarageViewTest(private val device: String, private val qualifiers: String) {
    @get:Rule val compose = createComposeRule()

    private val game = GameViewModel(RuntimeEnvironment.getApplication(), Random(1))

    @Before
    fun open() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        compose.showScreen { CarSimApp(game) }
    }

    private fun check(name: String) {
        compose.waitForIdle()
        compose.assertLayoutRules()
        compose.takePicture("view_${name}_$device")
    }

    @Test
    fun choosingPartsShowsTheEngineInThreeDimensions() {
        compose.onNodeWithText("Parts").performClick()
        compose.onNodeWithContentDescription("Engine, seen from the 3d").assertExists()
        check("parts")
        compose.runOnUiThread { game.openShelf(BlockParts.pistons) }
        check("raised")
    }

    @Test
    fun aSuspensionSettingShowsTheWholeCar() {
        compose.onNodeWithText("Tune").performClick()
        compose.runOnUiThread { game.garage.tuner.look(TuneGroup.Suspension) }
        compose.onNodeWithContentDescription("Raise Front pressure").performScrollTo().performClick()
        assertEquals(ChassisParts.tires, game.garage.tuner.touched.value)
        compose.onNodeWithContentDescription("The whole car").assertExists()
        check("car")
    }

    @Test
    fun aTapOnAPartOfTheEngineOpensItsShelf() {
        compose.onNodeWithText("3D").performClick()
        val engine = compose.onNodeWithContentDescription("Engine, seen from the", substring = true)
        engine.performTouchInput {
            // Where the drawing says its pistons are, worked out as the stage does.
            val area = Size(width / density, height / density)
            val stage = if (device == "handheld" || device == "tablet") engineOnly(area, true) else arrangeStage(area)
            val placed = stage.place(EngineSide.All).single()
            val spot = placed.onScreen(placed.drawing.places(game.state.value.car.build).getValue(BlockParts.pistons))
            click(spot * density)
        }
        compose.waitForIdle()
        assertEquals(BlockParts.pistons, game.garage.screen.value.category)
    }

    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Devices.all.map { arrayOf(it.key, it.value) }
    }
}
