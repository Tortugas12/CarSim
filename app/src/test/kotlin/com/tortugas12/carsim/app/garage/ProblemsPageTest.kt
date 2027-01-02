package com.tortugas12.carsim.app.garage

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.tortugas12.carsim.app.CarSimApp
import com.tortugas12.carsim.app.Devices
import com.tortugas12.carsim.app.GameViewModel
import com.tortugas12.carsim.app.assertLayoutRules
import com.tortugas12.carsim.app.showScreen
import com.tortugas12.carsim.app.takePicture
import com.tortugas12.carsim.game.engine.Demonstrations
import com.tortugas12.carsim.game.faults.FaultFinder
import com.tortugas12.carsim.sim.catalog.AirParts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ProblemsPageTest(private val device: String, private val qualifiers: String) {
    @get:Rule val compose = createComposeRule()

    private val game = GameViewModel(RuntimeEnvironment.getApplication(), Random(1))

    /** A big turbo on an otherwise stock engine, which has plenty wrong with it. */
    @Before
    fun open() {
        RuntimeEnvironment.setQualifiers(qualifiers)
        val turbo = AirParts.induction.options.indexOfLast { it.spec.isTurbo }
        game.change { state -> state.withCar { it.copy(build = it.build.fit(AirParts.induction, turbo)) } }
        compose.showScreen { CarSimApp(game) }
    }

    private val faults get() = FaultFinder.check(game.state.value.car.build)

    private fun await(text: String) =
        compose.waitUntil(WAIT_MS) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    private fun openTheList() {
        val button = "${faults.size} problems"
        await(button)
        compose.onNodeWithText(button).performClick()
        await("Show me")
    }

    private fun check(name: String) {
        compose.assertLayoutRules()
        compose.takePicture("problems_${name}_$device")
    }

    @Test
    fun dotExplainsAProblemAndPointsAtTheShelf() {
        openTheList()
        val first = faults.first()
        compose.onAllNodesWithText("Ask Dot why").onFirst().performScrollTo().performClick()
        compose.onNodeWithText("Dot says: ${first.cause}").assertExists()
        check("list")
        compose.onAllNodesWithText(first.fixes.first().name).onFirst().performScrollTo().performClick()
        assertEquals(first.fixes.first(), game.garage.screen.value.category)
    }

    @Test
    fun showMeHoldsTheEngineAndComesBackToTheList() {
        openTheList()
        val shown = faults.first { Demonstrations.canShow(it.fault) }
        compose.onAllNodesWithText("Show me").onFirst().performScrollTo().performClick()
        assertNotNull(game.engine.room.demonstration)
        compose.onNodeWithText(shown.fault.title).assertExists()
        check("shown")
        compose.onNodeWithText("Done").performClick()
        assertNull(game.engine.room.demonstration)
        await("Show me")
    }

    companion object {
        private const val WAIT_MS = 10_000L

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun devices() = Devices.all.map { arrayOf(it.key, it.value) }
    }
}
