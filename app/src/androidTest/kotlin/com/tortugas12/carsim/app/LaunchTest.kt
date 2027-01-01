package com.tortugas12.carsim.app

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import org.junit.Rule
import org.junit.Test

/** Runs on real Android in GitHub Actions. */
class LaunchTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun theAppOpensAndEveryPageCanBeReached() {
        Section.entries.forEach {
            compose.onNodeWithText(it.title).performClick()
            compose.onNodeWithText(it.title).assertIsSelected()
        }
    }

    @Test
    fun theOpenPageSurvivesARestartOfTheScreen() {
        compose.onNodeWithText("Dyno").performClick()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Dyno").assertIsSelected()
    }

    @Test
    fun theOpenPageSurvivesClosingTheApp() {
        compose.onNodeWithText("Suspension").performClick()
        compose.activityRule.scenario.close()
        ActivityScenario.launch(MainActivity::class.java).use {
            compose.onNodeWithText("Suspension").assertIsSelected()
        }
    }

    @Test
    fun theDynoRunsTheSamePhysicsOnAndroid() {
        compose.onNodeWithText("Dyno").performClick()
        compose.onNodeWithText("Run the dyno").performScrollTo().performClick()
        compose.waitUntil(timeoutMillis = 10_000) {
            compose.onAllNodesWithText("117 whp").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
