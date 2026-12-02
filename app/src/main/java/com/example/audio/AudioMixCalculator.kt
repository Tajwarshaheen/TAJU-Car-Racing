package com.example.audio

import com.example.model.AudioMixPreset
import com.example.model.GameSettings
import kotlin.math.tanh

data class AudioMixGains(
    val masterGain: Float,
    val musicGain: Float,
    val engineGain: Float,
    val sfxGain: Float
)

object AudioMixCalculator {
    fun computeGains(
        settings: GameSettings,
        isRaceActive: Boolean,
        isMusicPreviewActive: Boolean
    ): AudioMixGains {
        val master = settings.masterVolume.coerceIn(0f, 1f)
        if (master <= 0.001f) {
            return AudioMixGains(0f, 0f, 0f, 0f)
        }

        val musicAllowed = settings.musicEnabled && (
            isMusicPreviewActive || isRaceActive
        )

        val engineAllowed = isRaceActive && settings.engineEnabled && (
            settings.musicEngineMixEnabled || !settings.musicEnabled
        )

        val sfxAllowed = isRaceActive && settings.soundEnabled

        val musicGain = if (musicAllowed) {
            (master * settings.musicVolume.coerceIn(0f, 1f)).coerceIn(0f, 1f)
        } else {
            0f
        }
        val engineGain = if (engineAllowed) {
            (master * settings.engineVolume.coerceIn(0f, 1f)).coerceIn(0f, 1f)
        } else {
            0f
        }
        val sfxGain = if (sfxAllowed) {
            (master * settings.soundVolume.coerceIn(0f, 1f)).coerceIn(0f, 1f)
        } else {
            0f
        }

        return AudioMixGains(
            masterGain = master,
            musicGain = musicGain,
            engineGain = engineGain,
            sfxGain = sfxGain
        )
    }

    fun applyPreset(settings: GameSettings, preset: AudioMixPreset): GameSettings {
        return when (preset) {
            AudioMixPreset.CUSTOM -> settings.copy(audioMixPreset = AudioMixPreset.CUSTOM)
            else -> settings.copy(
                musicVolume = preset.musicVolume,
                engineVolume = preset.engineVolume,
                soundVolume = preset.soundVolume,
                audioMixPreset = preset
            )
        }
    }

    fun withMusicVolume(settings: GameSettings, volume: Float): GameSettings {
        val clamped = volume.coerceIn(0f, 1f)
        return settings.copy(
            musicVolume = clamped,
            audioMixPreset = AudioMixPreset.CUSTOM
        )
    }

    fun withEngineVolume(settings: GameSettings, volume: Float): GameSettings {
        val clamped = volume.coerceIn(0f, 1f)
        return settings.copy(
            engineVolume = clamped,
            audioMixPreset = AudioMixPreset.CUSTOM
        )
    }

    fun withSoundVolume(settings: GameSettings, volume: Float): GameSettings {
        val clamped = volume.coerceIn(0f, 1f)
        return settings.copy(
            soundVolume = clamped,
            audioMixPreset = AudioMixPreset.CUSTOM
        )
    }

    fun smoothStep(current: Float, target: Float, alpha: Float = 0.08f): Float {
        val clampedAlpha = alpha.coerceIn(0.001f, 1f)
        val next = current + (target - current) * clampedAlpha
        return if (kotlin.math.abs(next - target) < 0.0005f) target else next
    }

    /**
     * Soft saturation limiter to prevent hard PCM clipping and distortion when
     * Music, Engine harmonics, and SFX peaks overlap at high volumes.
     */
    fun softLimit(sample: Double): Double {
        val ceiling = 0.88
        return ceiling * tanh(sample / ceiling)
    }
}
