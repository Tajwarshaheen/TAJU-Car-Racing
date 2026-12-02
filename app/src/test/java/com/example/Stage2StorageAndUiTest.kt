package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.GameStorageRepository
import com.example.model.ControlLayout
import com.example.model.ControlScheme
import com.example.model.GameSettings
import com.example.model.GameUiState
import com.example.model.GraphicsQuality
import com.example.model.NeonColor
import com.example.model.RacingStateActions
import com.example.model.RimStyle
import com.example.model.UpgradeType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w850dp-h400dp-land")
class Stage2StorageAndUiTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun repositoryMigratesLegacyBalancedQualityAndRecoversFromCorruptJsonWithoutLosingCoins() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("taju_stage2_migration_test", Context.MODE_PRIVATE)
        prefs.edit().clear()
            .putInt("coin_balance", 2400)
            .putInt("best_score", 9800)
            .putString("setting_graphics_quality", "BALANCED")
            .putString("car_customizations_json", "{corrupted_json!!")
            .putString("daily_missions_json", "[broken")
            .putString("achievements_json", "not_json")
            .apply()

        val repo = GameStorageRepository(prefs)
        val loaded = repo.loadState(todayEpochDay = 20500L)

        assertEquals(2400, loaded.coins)
        assertEquals(9800, loaded.bestScore)
        assertEquals(GraphicsQuality.MEDIUM, loaded.settings.graphicsQuality)
        assertTrue(loaded.carCustomizations.isEmpty())
        assertEquals(3, loaded.dailyMissions.size)
        assertTrue(loaded.achievements.isNotEmpty())
    }

    @Test
    fun repositoryPersistsCustomizationsAndExtendedStage2Settings() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("taju_stage2_roundtrip_test", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        val repo = GameStorageRepository(prefs)

        var state = GameUiState(coins = 5000)
        state = RacingStateActions.purchaseOrSelectPaint(state, "taju_redline", "corsa_red")
        state = RacingStateActions.purchaseOrSelectRim(state, "taju_redline", RimStyle.TRACK_MULTI)
        state = RacingStateActions.purchaseOrSelectNeon(state, "taju_redline", NeonColor.CRIMSON)
        state = RacingStateActions.purchaseCarUpgrade(state, "taju_redline", UpgradeType.ENGINE)

        repo.saveCustomizations(state)
        repo.saveProgressionState(state)
        repo.saveSettings(
            GameSettings(
                soundEnabled = true,
                musicEnabled = false,
                vibrationEnabled = false,
                controlScheme = ControlScheme.SPLIT_TAP,
                graphicsQuality = GraphicsQuality.LOW,
                soundVolume = 0.55f,
                musicVolume = 0.30f,
                steeringSensitivity = 1.35f,
                controlLayout = ControlLayout.SWAPPED
            )
        )

        val reloaded = GameStorageRepository(prefs).loadState(todayEpochDay = 20500L)
        val custom = reloaded.carCustomizations["taju_redline"]!!
        assertEquals("corsa_red", custom.paintId)
        assertEquals(RimStyle.TRACK_MULTI, custom.rimStyle)
        assertEquals(NeonColor.CRIMSON, custom.neonColor)
        assertEquals(1, custom.engineLevel)
        assertEquals(ControlScheme.SPLIT_TAP, reloaded.settings.controlScheme)
        assertEquals(ControlLayout.SWAPPED, reloaded.settings.controlLayout)
        assertEquals(GraphicsQuality.LOW, reloaded.settings.graphicsQuality)
        assertEquals(1.35f, reloaded.settings.steeringSensitivity, 0.01f)
    }

    @Test
    fun stage2NavigationToModesCustomizationAndMissionsWorksSmoothly() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("modes_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("mode_card_career").assertIsDisplayed()
        composeTestRule.onNodeWithTag("modes_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("customize_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("customize_back_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("missions_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("claim_daily_login_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("missions_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()
    }
}
