import React, { createContext, useCallback, useContext, useEffect, useRef, useState } from 'react';
import { AudioMixCalculator } from '../audio/AudioMixCalculator';
import { RaceAudioManager } from '../audio/RaceAudioManager';
import { CarCatalog, MapCatalog, RacingStateActions } from '../data/catalogs';
import { CareerCatalog, MissionsEngine, WeatherCatalog } from '../data/progression';
import { GameStorageRepository } from '../data/storage';
import { RacingEngine, RacingSessionState, SteerInput } from '../game/RacingEngine';
import {
  AudioMixPreset,
  CameraMode,
  ControlLayout,
  ControlScheme,
  GameMode,
  GameSettings,
  GameUiState,
  GraphicsQuality,
  NeonColor,
  RaceOutcome,
  RimStyle,
  SpoilerStyle,
  TimeOfDay,
  TrafficDensity,
  UpgradeType,
  WeatherType,
  WindowTint,
  getBundledMusicTrackById,
} from '../types/racing';

interface RacingContextValue {
  uiState: GameUiState;
  raceSessionState: RacingSessionState;
  isRacePaused: boolean;
  isMusicPreviewPlaying: boolean;
  startNewRace: () => void;
  stepRace: (
    deltaSeconds: number,
    steer: SteerInput,
    accelerate: boolean,
    brake: boolean,
    nitro: boolean
  ) => void;
  setRacePaused: (paused: boolean) => void;
  pauseRaceAudio: () => void;
  pauseAllAudioOnBackground: () => void;
  endFreeDriveCruise: () => void;
  finishCurrentRaceIfNeeded: () => void;
  selectGameMode: (mode: GameMode) => void;
  selectCareerStage: (stageNumber: number) => void;
  selectWeather: (weather: WeatherType) => void;
  selectTimeOfDay: (timeOfDay: TimeOfDay) => void;
  setFreeDriveTraffic: (density: TrafficDensity) => void;
  selectCar: (carId: string) => void;
  purchaseCar: (carId: string) => void;
  selectMap: (mapId: string) => void;
  purchaseMap: (mapId: string) => void;
  purchaseOrSelectPaint: (carId: string, paintId: string) => void;
  purchaseOrSelectRim: (carId: string, rim: RimStyle) => void;
  purchaseOrSelectSpoiler: (carId: string, spoiler: SpoilerStyle) => void;
  purchaseOrSelectNeon: (carId: string, neon: NeonColor) => void;
  purchaseOrSelectWindowTint: (carId: string, tint: WindowTint) => void;
  purchaseCarUpgrade: (carId: string, upgradeType: UpgradeType) => void;
  claimDailyLogin: () => void;
  claimMission: (missionId: string, isWeekly: boolean) => void;
  claimAchievement: (achievementId: string) => void;
  dismissNotifications: () => void;
  cycleCameraMode: () => void;
  toggleSound: (enabled: boolean) => void;
  toggleMusic: (enabled: boolean) => void;
  toggleEngineSound: (enabled: boolean) => void;
  toggleMusicEngineMix: (enabled: boolean) => void;
  toggleVibration: (enabled: boolean) => void;
  setMasterVolume: (volume: number) => void;
  setSoundVolume: (volume: number) => void;
  setMusicVolume: (volume: number) => void;
  setEngineVolume: (volume: number) => void;
  selectAudioMixPreset: (preset: AudioMixPreset) => void;
  selectBundledMusicTrack: (trackId: string) => void;
  selectCustomMusicFile: (uriString: string, displayName?: string | null) => void;
  clearCustomMusicFile: () => void;
  toggleMusicPreview: () => void;
  startMusicPreview: () => void;
  stopMusicPreview: () => void;
  setSteeringSensitivity: (sensitivity: number) => void;
  setControlScheme: (scheme: ControlScheme) => void;
  setControlLayout: (layout: ControlLayout) => void;
  setGraphicsQuality: (quality: GraphicsQuality) => void;
  resetProgress: () => void;
  getCustomizedSelectedCar: () => ReturnType<typeof import('../data/catalogs').CarCatalog.getCustomizedCar>;
}

const RacingContext = createContext<RacingContextValue | null>(null);

export const RacingProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const repoRef = useRef<GameStorageRepository | null>(null);
  if (!repoRef.current) {
    repoRef.current = new GameStorageRepository();
  }
  const repository = repoRef.current;

  const [uiState, setUiState] = useState<GameUiState>(() => repository.loadState());
  const uiStateRef = useRef<GameUiState>(uiState);
  uiStateRef.current = uiState;

  const engineRef = useRef<RacingEngine | null>(null);
  if (!engineRef.current) {
    engineRef.current = new RacingEngine(
      MapCatalog.getById(uiState.selectedMapId).roadCurvatureStrength
    );
  }
  const racingEngine = engineRef.current;

  const [raceSessionState, setRaceSessionState] = useState<RacingSessionState>(() => racingEngine.state);
  const [isRacePaused, setIsRacePaused] = useState(false);
  const isRacePausedRef = useRef(false);
  isRacePausedRef.current = isRacePaused;

  const [isMusicPreviewPlaying, setIsMusicPreviewPlaying] = useState(false);
  const isMusicPreviewPlayingRef = useRef(false);
  isMusicPreviewPlayingRef.current = isMusicPreviewPlaying;

  const raceResultRecordedRef = useRef(false);
  const lastCountdownBeepStepRef = useRef(3);
  const lastCoinEventCountRef = useRef(0);
  const lastNearMissEventCountRef = useRef(0);
  const lastCrashEventCountRef = useRef(0);
  const customBlobUrlRef = useRef<string | null>(null);

  const audioManagerRef = useRef<RaceAudioManager | null>(null);
  if (!audioManagerRef.current) {
    audioManagerRef.current = new RaceAudioManager(() => {
      setUiState((prev) => {
        if (!prev.settings.customMusicUri) return prev;
        const updatedSettings: GameSettings = {
          ...prev.settings,
          customMusicUri: null,
          customMusicTitle: null,
        };
        repository.saveSettings(updatedSettings);
        return { ...prev, settings: updatedSettings };
      });
    });
  }
  const audioManager = audioManagerRef.current;

  useEffect(() => {
    audioManager.updateSettings(uiStateRef.current.settings);

    const handleVisibility = () => {
      if (document.hidden) {
        audioManager.pauseAllAudio();
        setIsMusicPreviewPlaying(false);
      }
    };
    const handleBlur = () => {
      audioManager.pauseAllAudio();
      setIsMusicPreviewPlaying(false);
    };

    document.addEventListener('visibilitychange', handleVisibility);
    window.addEventListener('blur', handleBlur);
    return () => {
      document.removeEventListener('visibilitychange', handleVisibility);
      window.removeEventListener('blur', handleBlur);
      if (customBlobUrlRef.current && customBlobUrlRef.current.startsWith('blob:')) {
        URL.revokeObjectURL(customBlobUrlRef.current);
      }
      audioManager.release();
    };
  }, [audioManager]);

  const updateSettings = useCallback(
    (transform: (s: GameSettings) => GameSettings) => {
      setUiState((prev) => {
        const updated = transform(prev.settings);
        repository.saveSettings(updated);
        audioManager.updateSettings(updated);
        return { ...prev, settings: updated };
      });
    },
    [audioManager, repository]
  );

  const recordRaceResult = useCallback(
    (params: {
      score: number;
      coinsEarned: number;
      distanceMeters: number;
      mapId: string;
      mode: GameMode;
      outcome: RaceOutcome;
      overtakes: number;
      nearMisses: number;
      maxSpeedKmh: number;
      targetMeters: number;
      modeBonusCoins: number;
      nitroSeconds: number;
      careerStageCompleted: number | null;
    }) => {
      setUiState((state) => {
        const updated = RacingStateActions.applyRaceResult({
          state,
          ...params,
        });
        repository.saveProgressionState(updated);
        return updated;
      });
    },
    [repository]
  );

  const startNewRace = useCallback(() => {
    const snapshot = uiStateRef.current;
    const mode = snapshot.selectedMode;
    const careerStage =
      mode === GameMode.CAREER ? CareerCatalog.getStage(snapshot.selectedCareerStage) : null;
    const activeMap = careerStage
      ? MapCatalog.getById(careerStage.mapId)
      : MapCatalog.getById(snapshot.selectedMapId);
    const raceWeather =
      careerStage?.weather ?? WeatherCatalog.resolveCompatibleWeather(activeMap, snapshot.selectedWeather);
    const raceTime =
      careerStage?.timeOfDay ?? WeatherCatalog.resolveCompatibleTime(activeMap, snapshot.selectedTimeOfDay);

    const targetMeters =
      mode === GameMode.CAREER
        ? (careerStage?.targetDistanceMeters ?? 1000)
        : mode === GameMode.TIME_TRIAL
          ? 1500
          : 0;
    const timeLimit =
      mode === GameMode.CAREER
        ? (careerStage?.timeLimitSeconds ?? 52)
        : mode === GameMode.TIME_TRIAL
          ? 50
          : mode === GameMode.TRAFFIC_CHALLENGE
            ? 60
            : 0;
    const trafficMultiplier =
      mode === GameMode.CAREER
        ? (careerStage?.trafficDensityMultiplier ?? 1.0)
        : mode === GameMode.TRAFFIC_CHALLENGE
          ? 1.38
          : mode === GameMode.FREE_DRIVE
            ? snapshot.freeDriveTraffic === TrafficDensity.NONE
              ? 0
              : snapshot.freeDriveTraffic === TrafficDensity.LIGHT
                ? 0.65
                : snapshot.freeDriveTraffic === TrafficDensity.HEAVY
                  ? 1.38
                  : 1.0
            : 1.0;
    const stageReward = careerStage?.rewardCoins ?? 0;

    raceResultRecordedRef.current = false;
    setIsRacePaused(false);
    isRacePausedRef.current = false;
    lastCountdownBeepStepRef.current = 3;
    lastCoinEventCountRef.current = 0;
    lastNearMissEventCountRef.current = 0;
    lastCrashEventCountRef.current = 0;

    racingEngine.reset({
      newCurvatureStrength: activeMap.roadCurvatureStrength,
      gameMode: mode,
      mapId: activeMap.id,
      weather: raceWeather,
      timeOfDay: raceTime,
      mapIsNight: activeMap.isNight,
      targetDistanceMeters: targetMeters,
      timeLimitSeconds: timeLimit,
      trafficDensityMultiplier: trafficMultiplier,
      modeRewardCoins: stageReward,
      enableCountdown: true,
    });
    setRaceSessionState({ ...racingEngine.state });
    audioManager.updateSettings(snapshot.settings);
    audioManager.startRaceAudio();
    if (isMusicPreviewPlayingRef.current) {
      audioManager.stopMusicPreview();
      setIsMusicPreviewPlaying(false);
    }
    audioManager.playCountdownBeep(false);
  }, [audioManager, racingEngine]);

  const stepRace = useCallback(
    (
      deltaSeconds: number,
      steer: SteerInput,
      accelerate: boolean,
      brake: boolean,
      nitro: boolean
    ) => {
      if (isRacePausedRef.current || racingEngine.state.isGameOver) return;
      const snapshot = uiStateRef.current;
      const car = CarCatalog.getCustomizedCar(snapshot);
      const prevCountdown = racingEngine.state.countdownSecondsRemaining;

      const next = racingEngine.stepCar({
        deltaSeconds,
        steer,
        car,
        accelerate,
        brake,
        nitro,
        steeringSensitivity: snapshot.settings.steeringSensitivity,
      });
      setRaceSessionState({ ...next });

      if (next.countdownSecondsRemaining > 0) {
        const step = Math.max(1, Math.min(3, Math.ceil(next.countdownSecondsRemaining / 0.8)));
        if (step < lastCountdownBeepStepRef.current) {
          lastCountdownBeepStepRef.current = step;
          audioManager.playCountdownBeep(false);
        }
      } else if (prevCountdown > 0 && next.countdownSecondsRemaining <= 0) {
        lastCountdownBeepStepRef.current = 0;
        audioManager.playCountdownBeep(true);
      }

      if (next.coinPickupEventCount > lastCoinEventCountRef.current) {
        lastCoinEventCountRef.current = next.coinPickupEventCount;
        audioManager.playCoinPickup();
      }
      if (next.nearMissEventCount > lastNearMissEventCountRef.current) {
        lastNearMissEventCountRef.current = next.nearMissEventCount;
        audioManager.playNearMiss();
      }
      if (next.crashEventCount > lastCrashEventCountRef.current) {
        lastCrashEventCountRef.current = next.crashEventCount;
        audioManager.playCollision();
      }

      audioManager.updateTelemetry(
        next.rpmNorm,
        next.speedKmh,
        next.isAccelerating,
        next.isBraking,
        next.isNitroActive
      );

      if (next.isGameOver) {
        audioManager.pauseAudio();
        if (next.outcome === RaceOutcome.COMPLETED || next.outcome === RaceOutcome.FREE_ENDED) {
          audioManager.playVictory();
        }
      }
    },
    [audioManager, racingEngine]
  );

  const setRacePaused = useCallback(
    (paused: boolean) => {
      if (!racingEngine.state.isGameOver) {
        setIsRacePaused(paused);
        isRacePausedRef.current = paused;
        if (paused) {
          audioManager.pauseAudio();
        } else {
          audioManager.startRaceAudio();
          if (isMusicPreviewPlayingRef.current) {
            audioManager.stopMusicPreview();
            setIsMusicPreviewPlaying(false);
          }
        }
      } else {
        audioManager.pauseAudio();
      }
    },
    [audioManager, racingEngine]
  );

  const pauseRaceAudio = useCallback(() => {
    audioManager.pauseAudio();
  }, [audioManager]);

  const pauseAllAudioOnBackground = useCallback(() => {
    audioManager.pauseAllAudio();
    setIsMusicPreviewPlaying(false);
  }, [audioManager]);

  const endFreeDriveCruise = useCallback(() => {
    if (racingEngine.state.gameMode !== GameMode.FREE_DRIVE) return;
    const ended = racingEngine.endFreeDrive();
    setRaceSessionState({ ...ended });
    setIsRacePaused(false);
    isRacePausedRef.current = false;
    audioManager.pauseAudio();
    audioManager.playVictory();
  }, [audioManager, racingEngine]);

  const finishCurrentRaceIfNeeded = useCallback(() => {
    audioManager.pauseAudio();
    if (raceResultRecordedRef.current) return;
    const session = racingEngine.state;
    if (!session.isGameOver) return;
    raceResultRecordedRef.current = true;
    const completedStage =
      session.gameMode === GameMode.CAREER && session.outcome === RaceOutcome.COMPLETED
        ? uiStateRef.current.selectedCareerStage
        : null;
    recordRaceResult({
      score: session.score,
      coinsEarned: session.coinsCollected,
      distanceMeters: Math.trunc(session.distanceMeters),
      mapId: session.mapId,
      mode: session.gameMode,
      outcome: session.outcome,
      overtakes: session.overtakesCount,
      nearMisses: session.nearMissCount,
      maxSpeedKmh: session.maxSpeedReachedKmh,
      targetMeters: Math.trunc(session.targetDistanceMeters),
      modeBonusCoins: session.modeBonusCoins,
      nitroSeconds: Math.trunc(session.nitroUsedSeconds),
      careerStageCompleted: completedStage,
    });
  }, [audioManager, racingEngine, recordRaceResult]);

  const selectGameMode = useCallback(
    (mode: GameMode) => {
      setUiState((current) => {
        if (current.selectedMode === mode) return current;
        const updated = { ...current, selectedMode: mode };
        repository.saveModeAndEnvironment(updated);
        return updated;
      });
    },
    [repository]
  );

  const selectCareerStage = useCallback(
    (stageNumber: number) => {
      setUiState((current) => {
        const maxUnlocked = Math.max(
          1,
          Math.min(CareerCatalog.stages.length, current.highestCareerStageCompleted + 1)
        );
        if (stageNumber < 1 || stageNumber > maxUnlocked) return current;
        const updated = { ...current, selectedCareerStage: stageNumber };
        repository.saveModeAndEnvironment(updated);
        return updated;
      });
    },
    [repository]
  );

  const selectWeather = useCallback(
    (weather: WeatherType) => {
      setUiState((current) => {
        const map = MapCatalog.getById(current.selectedMapId);
        const resolved = WeatherCatalog.resolveCompatibleWeather(map, weather);
        const updated = { ...current, selectedWeather: resolved };
        repository.saveModeAndEnvironment(updated);
        return updated;
      });
    },
    [repository]
  );

  const selectTimeOfDay = useCallback(
    (timeOfDay: TimeOfDay) => {
      setUiState((current) => {
        const map = MapCatalog.getById(current.selectedMapId);
        const resolved = WeatherCatalog.resolveCompatibleTime(map, timeOfDay);
        const updated = { ...current, selectedTimeOfDay: resolved };
        repository.saveModeAndEnvironment(updated);
        return updated;
      });
    },
    [repository]
  );

  const setFreeDriveTraffic = useCallback(
    (density: TrafficDensity) => {
      setUiState((current) => {
        const updated = { ...current, freeDriveTraffic: density };
        repository.saveModeAndEnvironment(updated);
        return updated;
      });
    },
    [repository]
  );

  const selectCar = useCallback(
    (carId: string) => {
      setUiState((current) => {
        const updated = RacingStateActions.selectCar(current, carId);
        if (updated !== current) {
          repository.saveSelectedCar(updated.selectedCarId);
        }
        return updated;
      });
    },
    [repository]
  );

  const purchaseCar = useCallback(
    (carId: string) => {
      setUiState((current) => {
        const updated = RacingStateActions.purchaseCar(current, carId);
        if (updated !== current) {
          repository.saveCoins(updated.coins);
          repository.saveUnlockedCars(updated.unlockedCarIds);
          repository.saveSelectedCar(updated.selectedCarId);
          repository.saveProgressionState(updated);
        }
        return updated;
      });
    },
    [repository]
  );

  const selectMap = useCallback(
    (mapId: string) => {
      setUiState((current) => {
        const updated = RacingStateActions.selectMap(current, mapId);
        if (updated !== current) {
          repository.saveSelectedMap(updated.selectedMapId);
          repository.saveModeAndEnvironment(updated);
        }
        return updated;
      });
    },
    [repository]
  );

  const purchaseMap = useCallback(
    (mapId: string) => {
      setUiState((current) => {
        const updated = RacingStateActions.purchaseMap(current, mapId);
        if (updated !== current) {
          repository.saveCoins(updated.coins);
          repository.saveUnlockedMaps(updated.unlockedMapIds);
          repository.saveSelectedMap(updated.selectedMapId);
          repository.saveModeAndEnvironment(updated);
          repository.saveProgressionState(updated);
        }
        return updated;
      });
    },
    [repository]
  );

  const purchaseOrSelectPaint = useCallback(
    (carId: string, paintId: string) => {
      setUiState((current) => {
        const updated = RacingStateActions.purchaseOrSelectPaint(current, carId, paintId);
        if (updated !== current) {
          repository.saveCoins(updated.coins);
          repository.saveCustomizations(updated);
        }
        return updated;
      });
    },
    [repository]
  );

  const purchaseOrSelectRim = useCallback(
    (carId: string, rim: RimStyle) => {
      setUiState((current) => {
        const updated = RacingStateActions.purchaseOrSelectRim(current, carId, rim);
        if (updated !== current) {
          repository.saveCoins(updated.coins);
          repository.saveCustomizations(updated);
        }
        return updated;
      });
    },
    [repository]
  );

  const purchaseOrSelectSpoiler = useCallback(
    (carId: string, spoiler: SpoilerStyle) => {
      setUiState((current) => {
        const updated = RacingStateActions.purchaseOrSelectSpoiler(current, carId, spoiler);
        if (updated !== current) {
          repository.saveCoins(updated.coins);
          repository.saveCustomizations(updated);
        }
        return updated;
      });
    },
    [repository]
  );

  const purchaseOrSelectNeon = useCallback(
    (carId: string, neon: NeonColor) => {
      setUiState((current) => {
        const updated = RacingStateActions.purchaseOrSelectNeon(current, carId, neon);
        if (updated !== current) {
          repository.saveCoins(updated.coins);
          repository.saveCustomizations(updated);
        }
        return updated;
      });
    },
    [repository]
  );

  const purchaseOrSelectWindowTint = useCallback(
    (carId: string, tint: WindowTint) => {
      setUiState((current) => {
        const updated = RacingStateActions.purchaseOrSelectWindowTint(current, carId, tint);
        if (updated !== current) {
          repository.saveCoins(updated.coins);
          repository.saveCustomizations(updated);
        }
        return updated;
      });
    },
    [repository]
  );

  const purchaseCarUpgrade = useCallback(
    (carId: string, upgradeType: UpgradeType) => {
      setUiState((current) => {
        const updated = RacingStateActions.purchaseCarUpgrade(current, carId, upgradeType);
        if (updated !== current) {
          repository.saveCoins(updated.coins);
          repository.saveCustomizations(updated);
          repository.saveProgressionState(updated);
        }
        return updated;
      });
    },
    [repository]
  );

  const claimDailyLogin = useCallback(() => {
    setUiState((current) => {
      const today = MissionsEngine.currentEpochDay();
      const updated = MissionsEngine.claimDailyLogin(current, today);
      if (updated !== current) {
        repository.saveProgressionState(updated);
        audioManager.playVictory();
      }
      return updated;
    });
  }, [audioManager, repository]);

  const claimMission = useCallback(
    (missionId: string, isWeekly: boolean) => {
      setUiState((current) => {
        const updated = MissionsEngine.claimMission(current, missionId, isWeekly);
        if (updated !== current) {
          repository.saveProgressionState(updated);
          audioManager.playCoinPickup();
        }
        return updated;
      });
    },
    [audioManager, repository]
  );

  const claimAchievement = useCallback(
    (achievementId: string) => {
      setUiState((current) => {
        const updated = MissionsEngine.claimAchievement(current, achievementId);
        if (updated !== current) {
          repository.saveProgressionState(updated);
          audioManager.playVictory();
        }
        return updated;
      });
    },
    [audioManager, repository]
  );

  const dismissNotifications = useCallback(() => {
    setUiState((prev) => ({ ...prev, newlyCompletedNotifications: [] }));
  }, []);

  const cycleCameraMode = useCallback(() => {
    setUiState((state) => {
      const modes = Object.values(CameraMode);
      const nextIndex = (modes.indexOf(state.cameraMode) + 1) % modes.length;
      return { ...state, cameraMode: modes[nextIndex] };
    });
  }, []);

  const toggleSound = useCallback(
    (enabled: boolean) => updateSettings((s) => ({ ...s, soundEnabled: enabled })),
    [updateSettings]
  );

  const toggleMusic = useCallback(
    (enabled: boolean) => {
      updateSettings((s) => ({ ...s, musicEnabled: enabled }));
      if (!enabled && isMusicPreviewPlayingRef.current) {
        audioManager.stopMusicPreview();
        setIsMusicPreviewPlaying(false);
      }
    },
    [audioManager, updateSettings]
  );

  const toggleEngineSound = useCallback(
    (enabled: boolean) => updateSettings((s) => ({ ...s, engineEnabled: enabled })),
    [updateSettings]
  );

  const toggleMusicEngineMix = useCallback(
    (enabled: boolean) => updateSettings((s) => ({ ...s, musicEngineMixEnabled: enabled })),
    [updateSettings]
  );

  const toggleVibration = useCallback(
    (enabled: boolean) => updateSettings((s) => ({ ...s, vibrationEnabled: enabled })),
    [updateSettings]
  );

  const setMasterVolume = useCallback(
    (volume: number) =>
      updateSettings((s) => ({ ...s, masterVolume: Math.max(0, Math.min(1, volume)) })),
    [updateSettings]
  );

  const setSoundVolume = useCallback(
    (volume: number) => updateSettings((s) => AudioMixCalculator.withSoundVolume(s, volume)),
    [updateSettings]
  );

  const setMusicVolume = useCallback(
    (volume: number) => updateSettings((s) => AudioMixCalculator.withMusicVolume(s, volume)),
    [updateSettings]
  );

  const setEngineVolume = useCallback(
    (volume: number) => updateSettings((s) => AudioMixCalculator.withEngineVolume(s, volume)),
    [updateSettings]
  );

  const selectAudioMixPreset = useCallback(
    (preset: AudioMixPreset) => updateSettings((s) => AudioMixCalculator.applyPreset(s, preset)),
    [updateSettings]
  );

  const selectBundledMusicTrack = useCallback(
    (trackId: string) => {
      const resolved = getBundledMusicTrackById(trackId);
      if (customBlobUrlRef.current && customBlobUrlRef.current.startsWith('blob:')) {
        URL.revokeObjectURL(customBlobUrlRef.current);
        customBlobUrlRef.current = null;
      }
      updateSettings((s) => ({
        ...s,
        selectedMusicTrackId: resolved.id,
        customMusicUri: null,
        customMusicTitle: null,
        musicEnabled: true,
      }));
    },
    [updateSettings]
  );

  const selectCustomMusicFile = useCallback(
    (uriString: string, displayName?: string | null) => {
      if (
        customBlobUrlRef.current &&
        customBlobUrlRef.current !== uriString &&
        customBlobUrlRef.current.startsWith('blob:')
      ) {
        URL.revokeObjectURL(customBlobUrlRef.current);
      }
      customBlobUrlRef.current = uriString;
      const resolvedName =
        displayName && displayName.trim().length > 0 ? displayName : 'Local Audio Track';
      updateSettings((s) => ({
        ...s,
        customMusicUri: uriString,
        customMusicTitle: resolvedName,
        musicEnabled: true,
      }));
    },
    [updateSettings]
  );

  const clearCustomMusicFile = useCallback(() => {
    if (customBlobUrlRef.current && customBlobUrlRef.current.startsWith('blob:')) {
      URL.revokeObjectURL(customBlobUrlRef.current);
      customBlobUrlRef.current = null;
    }
    updateSettings((s) => ({ ...s, customMusicUri: null, customMusicTitle: null }));
  }, [updateSettings]);

  const startMusicPreview = useCallback(() => {
    if (!uiStateRef.current.settings.musicEnabled) {
      updateSettings((s) => ({ ...s, musicEnabled: true }));
    }
    setIsMusicPreviewPlaying(true);
    audioManager.startMusicPreview();
  }, [audioManager, updateSettings]);

  const stopMusicPreview = useCallback(() => {
    setIsMusicPreviewPlaying(false);
    audioManager.stopMusicPreview();
  }, [audioManager]);

  const toggleMusicPreview = useCallback(() => {
    if (isMusicPreviewPlayingRef.current) {
      stopMusicPreview();
    } else {
      startMusicPreview();
    }
  }, [startMusicPreview, stopMusicPreview]);

  const setSteeringSensitivity = useCallback(
    (sensitivity: number) =>
      updateSettings((s) => ({
        ...s,
        steeringSensitivity: Math.max(0.6, Math.min(1.5, sensitivity)),
      })),
    [updateSettings]
  );

  const setControlScheme = useCallback(
    (scheme: ControlScheme) => updateSettings((s) => ({ ...s, controlScheme: scheme })),
    [updateSettings]
  );

  const setControlLayout = useCallback(
    (layout: ControlLayout) => updateSettings((s) => ({ ...s, controlLayout: layout })),
    [updateSettings]
  );

  const setGraphicsQuality = useCallback(
    (quality: GraphicsQuality) => updateSettings((s) => ({ ...s, graphicsQuality: quality })),
    [updateSettings]
  );

  const resetProgress = useCallback(() => {
    audioManager.pauseAudio();
    repository.resetProgress();
    const reloaded = repository.loadState();
    setUiState(reloaded);
    racingEngine.reset({
      newCurvatureStrength: MapCatalog.getById(reloaded.selectedMapId).roadCurvatureStrength,
      gameMode: reloaded.selectedMode,
      mapId: reloaded.selectedMapId,
    });
    setRaceSessionState({ ...racingEngine.state });
    setIsRacePaused(false);
    raceResultRecordedRef.current = false;
  }, [audioManager, racingEngine, repository]);

  return (
    <RacingContext.Provider
      value={{
        uiState,
        raceSessionState,
        isRacePaused,
        isMusicPreviewPlaying,
        startNewRace,
        stepRace,
        setRacePaused,
        pauseRaceAudio,
        pauseAllAudioOnBackground,
        endFreeDriveCruise,
        finishCurrentRaceIfNeeded,
        selectGameMode,
        selectCareerStage,
        selectWeather,
        selectTimeOfDay,
        setFreeDriveTraffic,
        selectCar,
        purchaseCar,
        selectMap,
        purchaseMap,
        purchaseOrSelectPaint,
        purchaseOrSelectRim,
        purchaseOrSelectSpoiler,
        purchaseOrSelectNeon,
        purchaseOrSelectWindowTint,
        purchaseCarUpgrade,
        claimDailyLogin,
        claimMission,
        claimAchievement,
        dismissNotifications,
        cycleCameraMode,
        toggleSound,
        toggleMusic,
        toggleEngineSound,
        toggleMusicEngineMix,
        toggleVibration,
        setMasterVolume,
        setSoundVolume,
        setMusicVolume,
        setEngineVolume,
        selectAudioMixPreset,
        selectBundledMusicTrack,
        selectCustomMusicFile,
        clearCustomMusicFile,
        toggleMusicPreview,
        startMusicPreview,
        stopMusicPreview,
        setSteeringSensitivity,
        setControlScheme,
        setControlLayout,
        setGraphicsQuality,
        resetProgress,
        getCustomizedSelectedCar: () => {
          throw new Error('Use CarCatalog.getCustomizedCar(uiState) directly');
        },
      }}
    >
      {children}
    </RacingContext.Provider>
  );
};

export function useRacing(): RacingContextValue {
  const ctx = useContext(RacingContext);
  if (!ctx) throw new Error('useRacing must be used inside RacingProvider');
  return ctx;
}
