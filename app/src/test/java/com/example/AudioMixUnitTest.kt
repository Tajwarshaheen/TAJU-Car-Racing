package com.example

import com.example.audio.AudioMixCalculator
import com.example.model.AudioMixPreset
import com.example.model.BundledMusicTrack
import com.example.model.GameSettings
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioMixUnitTest {

    @Test
    fun defaultSettingsMatchBalancedRacingSpecification() {
        val defaults = GameSettings()
        assertEquals(1.0f, defaults.masterVolume, 0.001f)
        assertEquals(0.50f, defaults.musicVolume, 0.001f)
        assertEquals(0.80f, defaults.engineVolume, 0.001f)
        assertEquals(0.80f, defaults.soundVolume, 0.001f)
        assertTrue(defaults.musicEngineMixEnabled)
        assertTrue(defaults.engineEnabled)
        assertTrue(defaults.musicEnabled)
        assertTrue(defaults.soundEnabled)
        assertEquals(AudioMixPreset.BALANCED_RACING, defaults.audioMixPreset)
        assertEquals(BundledMusicTrack.NIGHT_DRIVE.id, defaults.selectedMusicTrackId)
    }

    @Test
    fun musicEngineMixPlaysMusicEngineAndSfxSimultaneouslyDuringRace() {
        val settings = GameSettings()
        val gains = AudioMixCalculator.computeGains(
            settings = settings,
            isRaceActive = true,
            isMusicPreviewActive = false
        )
        assertEquals(1.0f, gains.masterGain, 0.001f)
        assertEquals(0.50f, gains.musicGain, 0.001f)
        assertEquals(0.80f, gains.engineGain, 0.001f)
        assertEquals(0.80f, gains.sfxGain, 0.001f)
    }

    @Test
    fun independentSlidersScaleEachStreamWithoutOverwritingOthersAndSelectCustomPreset() {
        var settings = GameSettings()

        settings = AudioMixCalculator.withMusicVolume(settings, 0.72f)
        assertEquals(AudioMixPreset.CUSTOM, settings.audioMixPreset)
        assertEquals(0.72f, settings.musicVolume, 0.001f)
        assertEquals(0.80f, settings.engineVolume, 0.001f)
        assertEquals(0.80f, settings.soundVolume, 0.001f)

        settings = AudioMixCalculator.withEngineVolume(settings, 0.35f)
        assertEquals(AudioMixPreset.CUSTOM, settings.audioMixPreset)
        assertEquals(0.72f, settings.musicVolume, 0.001f)
        assertEquals(0.35f, settings.engineVolume, 0.001f)
        assertEquals(0.80f, settings.soundVolume, 0.001f)

        settings = AudioMixCalculator.withSoundVolume(settings, 0.45f)
        assertEquals(AudioMixPreset.CUSTOM, settings.audioMixPreset)
        assertEquals(0.45f, settings.soundVolume, 0.001f)

        val masterHalf = settings.copy(masterVolume = 0.5f)
        val gains = AudioMixCalculator.computeGains(masterHalf, isRaceActive = true, isMusicPreviewActive = false)
        assertEquals(0.36f, gains.musicGain, 0.001f)
        assertEquals(0.175f, gains.engineGain, 0.001f)
        assertEquals(0.225f, gains.sfxGain, 0.001f)

        val masterZero = settings.copy(masterVolume = 0f)
        val muted = AudioMixCalculator.computeGains(masterZero, isRaceActive = true, isMusicPreviewActive = false)
        assertEquals(0f, muted.musicGain, 0.001f)
        assertEquals(0f, muted.engineGain, 0.001f)
        assertEquals(0f, muted.sfxGain, 0.001f)
    }

    @Test
    fun audioMixPresetsApplyExactVolumesAndCustomKeepsCurrentMix() {
        val base = GameSettings()

        val musicLover = AudioMixCalculator.applyPreset(base, AudioMixPreset.MUSIC_LOVER)
        assertEquals(AudioMixPreset.MUSIC_LOVER, musicLover.audioMixPreset)
        assertEquals(0.90f, musicLover.musicVolume, 0.001f)
        assertEquals(0.40f, musicLover.engineVolume, 0.001f)
        assertEquals(0.60f, musicLover.soundVolume, 0.001f)

        val engineFocus = AudioMixCalculator.applyPreset(musicLover, AudioMixPreset.ENGINE_FOCUS)
        assertEquals(AudioMixPreset.ENGINE_FOCUS, engineFocus.audioMixPreset)
        assertEquals(0.25f, engineFocus.musicVolume, 0.001f)
        assertEquals(1.00f, engineFocus.engineVolume, 0.001f)
        assertEquals(0.90f, engineFocus.soundVolume, 0.001f)

        val customKept = AudioMixCalculator.applyPreset(engineFocus, AudioMixPreset.CUSTOM)
        assertEquals(AudioMixPreset.CUSTOM, customKept.audioMixPreset)
        assertEquals(0.25f, customKept.musicVolume, 0.001f)
        assertEquals(1.00f, customKept.engineVolume, 0.001f)
        assertEquals(0.90f, customKept.soundVolume, 0.001f)

        val balanced = AudioMixCalculator.applyPreset(customKept, AudioMixPreset.BALANCED_RACING)
        assertEquals(0.50f, balanced.musicVolume, 0.001f)
        assertEquals(0.80f, balanced.engineVolume, 0.001f)
        assertEquals(0.80f, balanced.soundVolume, 0.001f)
    }

    @Test
    fun disabledMixFollowsIndependentStreamBehaviorAndPreviewWorksOutsideRace() {
        val noMix = GameSettings(musicEngineMixEnabled = false, musicEnabled = true, engineEnabled = true)
        val bothOnNoMix = AudioMixCalculator.computeGains(noMix, isRaceActive = true, isMusicPreviewActive = false)
        assertTrue(bothOnNoMix.musicGain > 0f)
        assertEquals(0f, bothOnNoMix.engineGain, 0.001f)

        val engineOnly = noMix.copy(musicEnabled = false)
        val engineGains = AudioMixCalculator.computeGains(engineOnly, isRaceActive = true, isMusicPreviewActive = false)
        assertEquals(0f, engineGains.musicGain, 0.001f)
        assertEquals(0.80f, engineGains.engineGain, 0.001f)

        val previewOnly = GameSettings(musicVolume = 0.65f).let {
            AudioMixCalculator.computeGains(it, isRaceActive = false, isMusicPreviewActive = true)
        }
        assertEquals(0.65f, previewOnly.musicGain, 0.001f)
        assertEquals(0f, previewOnly.engineGain, 0.001f)
        assertEquals(0f, previewOnly.sfxGain, 0.001f)
    }

    @Test
    fun antiClippingSoftLimiterAndSmoothTransitionsStayWithinSafeCeiling() {
        val posLimited = AudioMixCalculator.softLimit(3.5)
        val negLimited = AudioMixCalculator.softLimit(-3.5)
        assertTrue(posLimited < 0.89 && posLimited > 0.80)
        assertTrue(negLimited > -0.89 && negLimited < -0.80)
        assertEquals(0.0, AudioMixCalculator.softLimit(0.0), 0.0001)

        val step1 = AudioMixCalculator.smoothStep(0f, 1f, 0.08f)
        assertTrue(step1 > 0f && step1 < 0.15f)
        assertEquals(0.08f, step1, 0.001f)
        assertTrue(abs(AudioMixCalculator.smoothStep(0.9997f, 1f, 0.08f) - 1f) < 0.0001f)
    }
}
