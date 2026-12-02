package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameStorageRepository
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w850dp-h400dp-land")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appNameMatchesBranding() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("TAJU Car Racing", appName)
    }

    @Test
    fun playStartsLiveRaceAndSupportsPauseResumeAndMenuReturn() {
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithTag("play_button").performClick()
        repeat(45) { composeTestRule.mainClock.advanceTimeByFrame() }

        composeTestRule.onNodeWithTag("game_canvas_surface").assertIsDisplayed()
        composeTestRule.onNodeWithTag("steer_left_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("steer_right_button").assertIsDisplayed()

        // Pause and resume
        composeTestRule.onNodeWithTag("hud_pause_button").performClick()
        repeat(10) { composeTestRule.mainClock.advanceTimeByFrame() }
        composeTestRule.onNodeWithTag("pause_overlay_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("resume_race_button").performClick()
        repeat(10) { composeTestRule.mainClock.advanceTimeByFrame() }

        // Return to Main Menu via Pause overlay
        composeTestRule.onNodeWithTag("hud_pause_button").performClick()
        repeat(10) { composeTestRule.mainClock.advanceTimeByFrame() }
        composeTestRule.onNodeWithTag("pause_menu_button").performClick()
        repeat(45) { composeTestRule.mainClock.advanceTimeByFrame() }

        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()

        // Navigate GARAGE -> select TAJU Stealth V8 -> Back
        composeTestRule.onNodeWithTag("garage_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("select_car_taju_stealth").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("garage_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("TAJU Stealth V8").assertIsDisplayed()
    }

    @Test
    fun storageRepositoryPersistsScoresCoinsAndSelectedCar() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = GameStorageRepository(context)
        repo.resetProgress()
        repo.saveBestScore(4200)
        repo.saveCoins(350)
        repo.saveSelectedCar("taju_stealth")

        val loaded = repo.loadState()
        assertEquals(4200, loaded.bestScore)
        assertEquals(350, loaded.coins)
        assertEquals("taju_stealth", loaded.selectedCarId)
    }
}
