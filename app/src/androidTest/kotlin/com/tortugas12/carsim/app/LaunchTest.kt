package com.tortugas12.carsim.app

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
}
