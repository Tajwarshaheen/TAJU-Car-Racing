package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.audio.RaceAudioManager
import com.example.data.GameStorageRepository
import com.example.model.AudioMixPreset
import com.example.model.BundledMusicTrack
import com.example.model.GameSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w850dp-h400dp-land")
class AudioMixRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun repositoryPersistsAllAudioMixerSettingsAndCustomTrackAcrossRestarts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("taju_audio_mix_persist_test", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        val repo = GameStorageRepository(prefs)

        val saved = GameSettings(
            soundEnabled = true,
            musicEnabled = true,
            vibrationEnabled = false,
            masterVolume = 0.85f,
            musicVolume = 0.75f,
            engineVolume = 0.92f,
            soundVolume = 0.64f,
            engineEnabled = true,
            musicEngineMixEnabled = false,
            audioMixPreset = AudioMixPreset.CUSTOM,
            selectedMusicTrackId = BundledMusicTrack.REDLINE_TURBO.id,
            customMusicUri = "content://media/external/audio/media/42",
            customMusicTitle = "midnight_synth.mp3"
        )
        repo.saveSettings(saved)

        val reloaded = GameStorageRepository(prefs).loadState().settings
        assertEquals(0.85f, reloaded.masterVolume, 0.01f)
        assertEquals(0.75f, reloaded.musicVolume, 0.01f)
        assertEquals(0.92f, reloaded.engineVolume, 0.01f)
        assertEquals(0.64f, reloaded.soundVolume, 0.01f)
        assertTrue(reloaded.engineEnabled)
        assertFalse(reloaded.musicEngineMixEnabled)
        assertEquals(AudioMixPreset.CUSTOM, reloaded.audioMixPreset)
        assertEquals(BundledMusicTrack.REDLINE_TURBO.id, reloaded.selectedMusicTrackId)
        assertEquals("content://media/external/audio/media/42", reloaded.customMusicUri)
        assertEquals("midnight_synth.mp3", reloaded.customMusicTitle)
    }

    @Test
    fun raceAudioManagerHandlesSimultaneousMixPreviewAndLifecycleWithoutLeaks() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val manager = RaceAudioManager(context)
        manager.updateSettings(GameSettings(musicEngineMixEnabled = true, selectedMusicTrackId = BundledMusicTrack.APEX_GROOVE.id))
        manager.startMusicPreview()
        assertTrue(manager.isPreviewActive())

        manager.startRaceAudio()
        manager.updateTelemetry(rpm = 0.85f, speed = 210, accelerating = true, braking = false, nitro = true)
        manager.playCountdownBeep(isGo = true)
        manager.playCoinPickup()
        manager.playNearMiss()

        // Pausing race preserves active music preview
        manager.pauseAudio()
        assertTrue(manager.isPreviewActive())

        manager.stopMusicPreview()
        assertFalse(manager.isPreviewActive())

        manager.startMusicPreview()
        manager.pauseAllAudio()
        assertFalse(manager.isPreviewActive())

        manager.release()
        manager.release()
    }

    @Test
    fun settingsAudioMixerPresetsAndMusicPlayerFlowPreservePlaybackAndUpdateVolumes() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_button").performClick()
        composeTestRule.waitForIdle()

        // Dedicated Music + Engine Mix switch + preset chips
        composeTestRule.onNodeWithTag("setting_music_engine_mix_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("preset_music_lover").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("setting_music_volume_slider_value").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("90%").assertIsDisplayed()
        composeTestRule.onNodeWithTag("setting_engine_volume_slider_value").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("40%").assertIsDisplayed()
        composeTestRule.onNodeWithTag("setting_sound_volume_slider_value").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("60%").assertIsDisplayed()

        composeTestRule.onNodeWithTag("preset_engine_focus").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("setting_music_volume_slider_value").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("25%").assertIsDisplayed()

        // Open Music Player and start playback + switch track
        composeTestRule.onNodeWithTag("open_music_player_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("music_player_dialog").assertIsDisplayed()

        composeTestRule.onNodeWithTag("music_track_redline_turbo").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("music_player_play_pause_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("PLAYING NOW").performScrollTo().assertIsDisplayed()

        // Closing Music Player maintains music preview playback cleanly
        composeTestRule.onNodeWithTag("music_player_close_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Preview playing").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_active_music_track")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextEquals("Redline Turbo")

        composeTestRule.onNodeWithTag("settings_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("play_button").assertIsDisplayed()
    }
}
