package com.tortugas12.carsim.app

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import kotlin.random.Random

/** The rules of the cockpit design that a picture alone would not enforce, on an upright tablet. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class CockpitTest {
    @get:Rule val compose = createComposeRule()

    private val game = GameViewModel(RuntimeEnvironment.getApplication(), Random(1))

    @Before
    fun open() {
        RuntimeEnvironment.setQualifiers(UPRIGHT_TABLET)
        compose.showScreen { CarSimApp(game) }
    }

    @Test
    fun theClosedEnginePageStaysCalm() {
        compose.assertLayoutRules()
        compose.takePicture("cockpit_engine_upright")
        // The page rail and the view switch each read as one control, and so does the ignition's three positions.
        val isChoice = SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected)
        val buttons = compose.onAllNodes(hasClickAction() and !isChoice).fetchSemanticsNodes().size
        assertTrue("$buttons buttons", buttons <= MOST_BUTTONS)
    }

    @Test
    fun theShopFitsAnUprightTablet() {
        compose.onNodeWithText("Parts").performClick()
        compose.waitForIdle()
        compose.assertLayoutRules()
        compose.takePicture("cockpit_parts_upright")
    }

    private companion object {
        const val UPRIGHT_TABLET = "w800dp-h1280dp-port-mdpi"

        /** Goal, more, three key positions, Run, Stop, time, Drive, Parts, Tune and Problems. */
        const val MOST_BUTTONS = 12
    }
}
