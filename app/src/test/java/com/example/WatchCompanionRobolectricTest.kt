package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.local.LocalPartner
import com.example.data.local.LocalStepFitness
import com.example.ui.screens.WatchFaceCompanionScreen
import com.example.ui.theme.DigiVPetTheme
import com.example.ui.viewmodel.DigiviceUiState
import com.example.wear.ConnectedWatchNode
import com.example.wear.WearWatchFaceTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WatchCompanionRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun watchFaceCompanionScreen_switchesThemesAndTriggersSync() {
        var selectedTheme = WearWatchFaceTheme.OLIVE_LCD
        var stepRingToggled = false
        var syncClicked = false
        var backClicked = false

        val state = DigiviceUiState(
            isLoading = false,
            partner = LocalPartner(
                id = "p1",
                userId = "u1",
                speciesId = "agumon",
                nickname = "Agumon",
                stage = "ROOKIE",
                level = 4,
                xp = 20,
                hunger = 80,
                happiness = 85,
                energy = 88,
                hygiene = 95,
                discipline = 60,
                strength = 18,
                agility = 16,
                defense = 14,
                wins = 3,
                losses = 0,
                battlesFought = 3,
                trainingCount = 4,
                mealsFed = 5,
                careMistakes = 0,
                poopCount = 0,
                sleeping = false,
                sick = false,
                evolutionsCount = 1,
                updatedAtMillis = 1_000L
            ),
            stepFitness = LocalStepFitness(
                userId = "u1",
                todayDateKey = "2026-12-04",
                todaySteps = 5400L,
                lastAppliedSteps = 5400L,
                totalLifetimeSteps = 22400L,
                dailyGoalSteps = 8000L,
                fitnessScore = 68,
                sensorBaselineDayKey = "2026-12-04",
                sensorDayStartTotal = 1000L,
                stepSource = "Health Connect",
                lastStepSyncMillis = 1_000L
            ),
            connectedWatches = listOf(
                ConnectedWatchNode(id = "watch-1", displayName = "Galaxy Watch", isNearby = true)
            )
        )

        composeRule.setContent {
            DigiVPetTheme {
                WatchFaceCompanionScreen(
                    uiState = state,
                    onSelectTheme = { selectedTheme = it },
                    onToggleStepRing = { stepRingToggled = true },
                    onSyncWatchNow = { syncClicked = true },
                    onRefreshWatches = {},
                    onBack = { backClicked = true }
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("AGUMON • LV.4").assertIsDisplayed()
        composeRule.onNodeWithText("Galaxy Watch").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("watch_theme_cyber_cyan").performScrollTo().performClick()
        assertEquals(WearWatchFaceTheme.CYBER_CYAN, selectedTheme)

        composeRule.onNodeWithTag("watch_step_ring_switch").performScrollTo().performClick()
        assertTrue(stepRingToggled)

        composeRule.onNodeWithTag("sync_watch_face_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(syncClicked)

        composeRule.onNodeWithTag("close_watch_companion_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        assertTrue(backClicked)
    }
}
