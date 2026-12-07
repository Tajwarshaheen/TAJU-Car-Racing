import {
  AUDIO_MIX_PRESET_META,
  AudioMixPreset,
  GameSettings,
} from '../types/racing';

export interface AudioMixGains {
  masterGain: number;
  musicGain: number;
  engineGain: number;
  sfxGain: number;
}

const clamp01 = (v: number) => Math.max(0, Math.min(1, v));

export const AudioMixCalculator = {
  computeGains(
    settings: GameSettings,
    isRaceActive: boolean,
    isMusicPreviewActive: boolean
  ): AudioMixGains {
    const master = clamp01(settings.masterVolume);
    if (master <= 0.001) {
      return { masterGain: 0, musicGain: 0, engineGain: 0, sfxGain: 0 };
    }

    const musicAllowed = settings.musicEnabled && (isMusicPreviewActive || isRaceActive);
    const engineAllowed =
      isRaceActive &&
      settings.engineEnabled &&
      (settings.musicEngineMixEnabled || !settings.musicEnabled);
    const sfxAllowed = isRaceActive && settings.soundEnabled;

    const musicGain = musicAllowed ? clamp01(master * clamp01(settings.musicVolume)) : 0;
    const engineGain = engineAllowed ? clamp01(master * clamp01(settings.engineVolume)) : 0;
    const sfxGain = sfxAllowed ? clamp01(master * clamp01(settings.soundVolume)) : 0;

    return {
      masterGain: master,
      musicGain,
      engineGain,
      sfxGain,
    };
  },

  applyPreset(settings: GameSettings, preset: AudioMixPreset): GameSettings {
    if (preset === AudioMixPreset.CUSTOM) {
      return { ...settings, audioMixPreset: AudioMixPreset.CUSTOM };
    }
    const meta = AUDIO_MIX_PRESET_META[preset];
    return {
      ...settings,
      musicVolume: meta.musicVolume,
      engineVolume: meta.engineVolume,
      soundVolume: meta.soundVolume,
      audioMixPreset: preset,
    };
  },

  withMusicVolume(settings: GameSettings, volume: number): GameSettings {
    return {
      ...settings,
      musicVolume: clamp01(volume),
      audioMixPreset: AudioMixPreset.CUSTOM,
    };
  },

  withEngineVolume(settings: GameSettings, volume: number): GameSettings {
    return {
      ...settings,
      engineVolume: clamp01(volume),
      audioMixPreset: AudioMixPreset.CUSTOM,
    };
  },

  withSoundVolume(settings: GameSettings, volume: number): GameSettings {
    return {
      ...settings,
      soundVolume: clamp01(volume),
      audioMixPreset: AudioMixPreset.CUSTOM,
    };
  },

  smoothStep(current: number, target: number, alpha = 0.08): number {
    const clampedAlpha = Math.max(0.001, Math.min(1, alpha));
    const next = current + (target - current) * clampedAlpha;
    return Math.abs(next - target) < 0.0005 ? target : next;
  },

  /**
   * Soft saturation limiter to prevent hard PCM clipping and distortion when
   * Music, Engine harmonics, and SFX peaks overlap at high volumes.
   */
  softLimit(sample: number): number {
    const ceiling = 0.88;
    return ceiling * Math.tanh(sample / ceiling);
  },
};
