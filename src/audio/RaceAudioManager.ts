import { AudioMixCalculator } from './AudioMixCalculator';
import {
  GameSettings,
  defaultGameSettings,
  getBundledMusicTrackById,
} from '../types/racing';

const TWO_PI = Math.PI * 2;
const REFERENCE_RATE = 22050;

export class RaceAudioManager {
  private isPaused = true;
  private isRaceActive = false;
  private isMusicPreviewActive = false;
  private settings: GameSettings = defaultGameSettings();

  private rpmNorm = 0.2;
  private speedKmh = 50;
  private isAccelerating = false;
  private isBraking = false;
  private isNitroActive = false;

  private pendingBeepFreq = 0;
  private pendingBeepSamples = 0;
  private pendingCoinSamples = 0;
  private pendingNearMissSamples = 0;
  private pendingCrashSamples = 0;
  private pendingVictorySamples = 0;

  private audioCtx: AudioContext | null = null;
  private scriptNode: ScriptProcessorNode | null = null;
  private sampleRate = REFERENCE_RATE;

  // Synth oscillator state
  private enginePhase = 0;
  private musicPhase = 0;
  private leadPhase = 0;
  private sfxPhase = 0;
  private stepCounter = 0;
  private smoothedMusicGain = 0;
  private smoothedEngineGain = 0;
  private smoothedSfxGain = 0;

  // Custom local audio playback via HTMLAudioElement
  private customAudioEl: HTMLAudioElement | null = null;
  private loadedCustomUri: string | null = null;
  private customPlayerReady = false;
  private smoothedCustomMediaVol = 0;

  private onCustomMusicError?: () => void;

  constructor(onCustomMusicError?: () => void) {
    this.onCustomMusicError = onCustomMusicError;
  }

  updateSettings(newSettings: GameSettings): void {
    const prevUri = this.settings.customMusicUri;
    this.settings = newSettings;
    if (prevUri !== newSettings.customMusicUri) {
      this.loadedCustomUri = null;
      this.releaseCustomAudio();
    }
    this.syncPlaybackState();
  }

  updateTelemetry(
    rpm: number,
    speed: number,
    accelerating: boolean,
    braking: boolean,
    nitro: boolean
  ): void {
    this.rpmNorm = Math.max(0, Math.min(1, rpm));
    this.speedKmh = Math.max(0, speed);
    this.isAccelerating = accelerating;
    this.isBraking = braking;
    this.isNitroActive = nitro;
  }

  startRaceAudio(): void {
    this.isRaceActive = true;
    this.isPaused = false;
    this.syncPlaybackState();
  }

  pauseAudio(): void {
    this.isRaceActive = false;
    if (!this.isMusicPreviewActive) {
      this.isPaused = true;
      this.pauseCustomAudio();
    } else {
      this.syncPlaybackState();
    }
  }

  pauseAllAudio(): void {
    this.isRaceActive = false;
    this.isMusicPreviewActive = false;
    this.isPaused = true;
    this.pauseCustomAudio();
  }

  startMusicPreview(): void {
    this.isMusicPreviewActive = true;
    this.isPaused = false;
    this.syncPlaybackState();
  }

  stopMusicPreview(): void {
    this.isMusicPreviewActive = false;
    if (!this.isRaceActive) {
      this.isPaused = true;
      this.pauseCustomAudio();
    } else {
      this.syncPlaybackState();
    }
  }

  isPreviewActive(): boolean {
    return this.isMusicPreviewActive;
  }

  playCountdownBeep(isGo: boolean): void {
    const gains = AudioMixCalculator.computeGains(
      this.settings,
      true,
      this.isMusicPreviewActive
    );
    if (gains.sfxGain <= 0.005) return;
    this.ensureAudioEngine();
    this.pendingBeepFreq = isGo ? 880 : 520;
    this.pendingBeepSamples = Math.round(this.sampleRate * (isGo ? 0.24 : 0.13));
  }

  playCoinPickup(): void {
    const gains = AudioMixCalculator.computeGains(
      this.settings,
      this.isRaceActive,
      this.isMusicPreviewActive
    );
    if (gains.sfxGain <= 0.005) return;
    this.ensureAudioEngine();
    this.pendingCoinSamples = Math.round(this.sampleRate * 0.14);
  }

  playNearMiss(): void {
    const gains = AudioMixCalculator.computeGains(
      this.settings,
      this.isRaceActive,
      this.isMusicPreviewActive
    );
    if (gains.sfxGain > 0.005) {
      this.ensureAudioEngine();
      this.pendingNearMissSamples = Math.round(this.sampleRate * 0.22);
    }
    this.vibrate(25);
  }

  playCollision(): void {
    const gains = AudioMixCalculator.computeGains(
      this.settings,
      this.isRaceActive,
      this.isMusicPreviewActive
    );
    if (gains.sfxGain > 0.005) {
      this.ensureAudioEngine();
      this.pendingCrashSamples = Math.round(this.sampleRate * 0.36);
    }
    this.vibrate(95);
  }

  playVictory(): void {
    const gains = AudioMixCalculator.computeGains(
      this.settings,
      true,
      this.isMusicPreviewActive
    );
    if (gains.sfxGain > 0.005) {
      this.ensureAudioEngine();
      this.pendingVictorySamples = Math.round(this.sampleRate * 0.42);
    }
    this.vibrate(45);
  }

  vibrate(durationMs: number): void {
    if (!this.settings.vibrationEnabled || durationMs <= 0) return;
    try {
      if (typeof navigator !== 'undefined' && typeof navigator.vibrate === 'function') {
        navigator.vibrate(durationMs);
      }
    } catch {
      // Ignore vibration permission/unsupported errors
    }
  }

  release(): void {
    this.isPaused = true;
    this.isRaceActive = false;
    this.isMusicPreviewActive = false;
    this.releaseCustomAudio();
    if (this.scriptNode) {
      try {
        this.scriptNode.disconnect();
        this.scriptNode.onaudioprocess = null;
      } catch {
        // Ignore
      }
      this.scriptNode = null;
    }
    if (this.audioCtx) {
      try {
        void this.audioCtx.close();
      } catch {
        // Ignore
      }
      this.audioCtx = null;
    }
  }

  private syncPlaybackState(): void {
    const active = this.isRaceActive || this.isMusicPreviewActive;
    if (!active || this.isPaused) {
      this.pauseCustomAudio();
      return;
    }

    const gains = AudioMixCalculator.computeGains(
      this.settings,
      this.isRaceActive,
      this.isMusicPreviewActive
    );
    const hasCustom = Boolean(this.settings.customMusicUri && this.settings.customMusicUri.trim());
    const wantsPcm =
      gains.engineGain > 0.002 ||
      gains.sfxGain > 0.002 ||
      (gains.musicGain > 0.002 && !hasCustom);

    if (wantsPcm) {
      this.ensureAudioEngine();
    }

    if (hasCustom && this.settings.customMusicUri && gains.musicGain > 0.002) {
      this.ensureAndPlayCustomAudio(this.settings.customMusicUri, gains.musicGain);
    } else {
      this.pauseCustomAudio();
    }
  }

  private ensureAndPlayCustomAudio(uriString: string, targetVolume: number): void {
    if (this.customAudioEl && this.loadedCustomUri === uriString) {
      if (this.customPlayerReady) {
        this.smoothedCustomMediaVol = AudioMixCalculator.smoothStep(
          this.smoothedCustomMediaVol,
          targetVolume,
          0.35
        );
        this.customAudioEl.volume = Math.max(0, Math.min(1, this.smoothedCustomMediaVol));
        if (this.customAudioEl.paused) {
          void this.customAudioEl.play().catch(() => {});
        }
      }
      return;
    }

    this.releaseCustomAudio();
    this.loadedCustomUri = uriString;
    this.customPlayerReady = false;
    this.smoothedCustomMediaVol = targetVolume;

    try {
      const audio = new Audio(uriString);
      audio.loop = true;
      audio.volume = Math.max(0, Math.min(1, targetVolume));
      audio.oncanplay = () => {
        if (this.customAudioEl !== audio) return;
        this.customPlayerReady = true;
        const latestGains = AudioMixCalculator.computeGains(
          this.settings,
          this.isRaceActive,
          this.isMusicPreviewActive
        );
        this.smoothedCustomMediaVol = latestGains.musicGain;
        audio.volume = Math.max(0, Math.min(1, this.smoothedCustomMediaVol));
        if ((this.isRaceActive || this.isMusicPreviewActive) && !this.isPaused && latestGains.musicGain > 0.002) {
          void audio.play().catch(() => {});
        }
      };
      audio.onerror = () => {
        if (this.customAudioEl !== audio) return;
        this.releaseCustomAudio();
        this.settings = {
          ...this.settings,
          customMusicUri: null,
          customMusicTitle: null,
        };
        this.onCustomMusicError?.();
        this.ensureAudioEngine();
      };
      this.customAudioEl = audio;
      void audio.play().catch(() => {});
    } catch {
      this.releaseCustomAudio();
    }
  }

  private pauseCustomAudio(): void {
    if (this.customAudioEl && !this.customAudioEl.paused) {
      try {
        this.customAudioEl.pause();
      } catch {
        // Ignore
      }
    }
  }

  private releaseCustomAudio(): void {
    this.customPlayerReady = false;
    this.smoothedCustomMediaVol = 0;
    const old = this.customAudioEl;
    this.customAudioEl = null;
    if (old) {
      try {
        old.pause();
        old.oncanplay = null;
        old.onerror = null;
        old.src = '';
      } catch {
        // Ignore
      }
    }
  }

  private ensureAudioEngine(): void {
    if (typeof window === 'undefined') return;
    const AudioCtxCtor =
      window.AudioContext ||
      (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
    if (!AudioCtxCtor) return;

    if (!this.audioCtx) {
      try {
        this.audioCtx = new AudioCtxCtor({ sampleRate: REFERENCE_RATE });
      } catch {
        try {
          this.audioCtx = new AudioCtxCtor();
        } catch {
          return;
        }
      }
      this.sampleRate = this.audioCtx.sampleRate || REFERENCE_RATE;
      const scriptNode = this.audioCtx.createScriptProcessor(1024, 0, 1);
      scriptNode.onaudioprocess = (event) => {
        const output = event.outputBuffer.getChannelData(0);
        this.fillPcmBuffer(output);
      };
      scriptNode.connect(this.audioCtx.destination);
      this.scriptNode = scriptNode;
    }

    if (this.audioCtx.state === 'suspended') {
      void this.audioCtx.resume().catch(() => {});
    }
  }

  private fillPcmBuffer(output: Float32Array): void {
    const len = output.length;
    if (this.isPaused) {
      this.smoothedMusicGain = 0;
      this.smoothedEngineGain = 0;
      this.smoothedSfxGain = 0;
      output.fill(0);
      return;
    }

    const currentSettings = this.settings;
    const targets = AudioMixCalculator.computeGains(
      currentSettings,
      this.isRaceActive,
      this.isMusicPreviewActive
    );
    const usingCustomFile = Boolean(
      currentSettings.customMusicUri &&
        currentSettings.customMusicUri.trim() &&
        this.customAudioEl != null
    );
    const targetSynthMusic = usingCustomFile ? 0 : targets.musicGain;

    if (usingCustomFile && this.customPlayerReady && this.customAudioEl) {
      const nextVol = AudioMixCalculator.smoothStep(
        this.smoothedCustomMediaVol,
        targets.musicGain,
        0.25
      );
      if (Math.abs(nextVol - this.smoothedCustomMediaVol) > 0.002) {
        this.smoothedCustomMediaVol = nextVol;
        this.customAudioEl.volume = Math.max(0, Math.min(1, nextVol));
      }
    }

    const hasAnyActivePcm =
      targetSynthMusic > 0.002 ||
      targets.engineGain > 0.002 ||
      targets.sfxGain > 0.002 ||
      this.smoothedMusicGain > 0.002 ||
      this.smoothedEngineGain > 0.002 ||
      this.smoothedSfxGain > 0.002 ||
      this.pendingBeepSamples > 0 ||
      this.pendingCoinSamples > 0 ||
      this.pendingNearMissSamples > 0 ||
      this.pendingCrashSamples > 0 ||
      this.pendingVictorySamples > 0;

    if (!hasAnyActivePcm) {
      output.fill(0);
      return;
    }

    const sr = this.sampleRate;
    const rateScale = REFERENCE_RATE / sr;
    const trackMeta = getBundledMusicTrackById(currentSettings.selectedMusicTrackId);
    const samplesPerBeatStep = Math.max(
      Math.round((sr * 60) / (trackMeta.bpm * 2)),
      Math.round(sr * 0.09)
    );
    const bassNotes = trackMeta.bassNotes;
    const baseEngineFreq = 50 + this.rpmNorm * 148 + (this.isAccelerating ? 16 : 0);

    const coinThreshold = Math.round(sr * 0.068);
    const crashDurationSamples = sr * 0.36;
    const victoryHighThreshold = Math.round(sr * 0.272);
    const victoryMidThreshold = Math.round(sr * 0.136);

    for (let i = 0; i < len; i++) {
      this.smoothedMusicGain = AudioMixCalculator.smoothStep(
        this.smoothedMusicGain,
        targetSynthMusic,
        0.008 * rateScale
      );
      this.smoothedEngineGain = AudioMixCalculator.smoothStep(
        this.smoothedEngineGain,
        targets.engineGain,
        0.01 * rateScale
      );
      this.smoothedSfxGain = AudioMixCalculator.smoothStep(
        this.smoothedSfxGain,
        targets.sfxGain,
        0.02 * rateScale
      );

      let mix = 0;

      // 1. Engine RPM-synchronized harmonic stream
      if (this.smoothedEngineGain > 0.001) {
        this.enginePhase += (TWO_PI * baseEngineFreq) / sr;
        if (this.enginePhase > TWO_PI) this.enginePhase -= TWO_PI;
        const fundamental = Math.sin(this.enginePhase);
        const harmonic2 = Math.sin(this.enginePhase * 2) * 0.44;
        const harmonic3 = Math.sin(this.enginePhase * 3) * 0.22;
        const loadGain = this.isAccelerating ? 0.22 : 0.12;
        mix += (fundamental + harmonic2 + harmonic3) * loadGain * this.smoothedEngineGain;
      }

      // 2. Bundled driving background music stream (bass + synth lead)
      if (this.smoothedMusicGain > 0.001) {
        const noteIdx = Math.floor(this.stepCounter / samplesPerBeatStep) % bassNotes.length;
        const bassFreq = bassNotes[noteIdx];
        const leadFreq = bassFreq * 4;
        this.musicPhase += (TWO_PI * bassFreq) / sr;
        this.leadPhase += (TWO_PI * leadFreq) / sr;
        if (this.musicPhase > TWO_PI) this.musicPhase -= TWO_PI;
        if (this.leadPhase > TWO_PI) this.leadPhase -= TWO_PI;
        const stepFrac = (this.stepCounter % samplesPerBeatStep) / samplesPerBeatStep;
        const bassEnv = 1 - stepFrac * 0.55;
        const leadEnv = noteIdx % 2 === 0 ? (1 - stepFrac) * 0.35 : 0.14;
        const bassWave = (Math.sin(this.musicPhase) + 0.35 * Math.sin(this.musicPhase * 2)) * bassEnv;
        const leadWave = Math.sin(this.leadPhase) * leadEnv;
        mix += (bassWave * 0.2 + leadWave * 0.12) * this.smoothedMusicGain;
      }

      // 3. Independent Sound Effects stream
      if (this.smoothedSfxGain > 0.001) {
        if (this.isBraking && this.speedKmh > 38) {
          mix += Math.sin(this.stepCounter * 0.28 * rateScale) * 0.08 * this.smoothedSfxGain;
        }
        if (this.isNitroActive) {
          const noise = (Math.random() * 2 - 1) * 0.15 * this.smoothedSfxGain;
          const turbine = Math.sin(this.stepCounter * 0.19 * rateScale) * 0.09 * this.smoothedSfxGain;
          mix += noise + turbine;
        }
        if (this.pendingBeepSamples > 0) {
          this.sfxPhase += (TWO_PI * this.pendingBeepFreq) / sr;
          mix += Math.sin(this.sfxPhase) * 0.28 * this.smoothedSfxGain;
          this.pendingBeepSamples--;
        }
        if (this.pendingCoinSamples > 0) {
          const freq = this.pendingCoinSamples > coinThreshold ? 987.7 : 1318.5;
          this.sfxPhase += (TWO_PI * freq) / sr;
          mix += Math.sin(this.sfxPhase) * 0.24 * this.smoothedSfxGain;
          this.pendingCoinSamples--;
        }
        if (this.pendingNearMissSamples > 0) {
          mix += (Math.random() * 2 - 1) * 0.2 * this.smoothedSfxGain;
          this.pendingNearMissSamples--;
        }
        if (this.pendingCrashSamples > 0) {
          const decay = this.pendingCrashSamples / crashDurationSamples;
          const thud =
            Math.sin(this.stepCounter * 0.032 * rateScale) * 0.34 +
            (Math.random() * 2 - 1) * 0.38;
          mix += thud * decay * this.smoothedSfxGain;
          this.pendingCrashSamples--;
        }
        if (this.pendingVictorySamples > 0) {
          const freq =
            this.pendingVictorySamples > victoryHighThreshold
              ? 523.25
              : this.pendingVictorySamples > victoryMidThreshold
                ? 659.25
                : 783.99;
          this.sfxPhase += (TWO_PI * freq) / sr;
          mix += Math.sin(this.sfxPhase) * 0.24 * this.smoothedSfxGain;
          this.pendingVictorySamples--;
        }
      }

      const limited = AudioMixCalculator.softLimit(mix);
      output[i] = Math.max(-0.95, Math.min(0.95, limited));
      this.stepCounter++;
    }
  }
}
