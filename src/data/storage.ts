import { CarCatalog, MapCatalog } from './catalogs';
import { CareerCatalog, CustomizationCatalog, MissionsEngine, WeatherCatalog } from './progression';
import {
  AchievementItem,
  AudioMixPreset,
  CarCustomization,
  ControlLayout,
  ControlScheme,
  DailyLoginState,
  GameMode,
  GameSettings,
  GameUiState,
  GraphicsQuality,
  MissionMetric,
  MissionProgressItem,
  NeonColor,
  RaceOutcome,
  RimStyle,
  SpoilerStyle,
  TimeOfDay,
  TrafficDensity,
  WeatherType,
  WindowTint,
  defaultCarCustomization,
  defaultGameSettings,
  getBundledMusicTrackById,
} from '../types/racing';

const KEY_PREFIX = 'taju_car_racing_';

const KEYS = {
  BEST_SCORE: `${KEY_PREFIX}best_score`,
  BEST_DISTANCE: `${KEY_PREFIX}best_distance_meters`,
  COINS: `${KEY_PREFIX}coin_balance`,
  SELECTED_CAR: `${KEY_PREFIX}selected_car_id`,
  UNLOCKED_CARS: `${KEY_PREFIX}unlocked_car_ids`,
  SELECTED_MAP: `${KEY_PREFIX}selected_map_id`,
  UNLOCKED_MAPS: `${KEY_PREFIX}unlocked_map_ids`,
  SOUND_ENABLED: `${KEY_PREFIX}setting_sound`,
  MUSIC_ENABLED: `${KEY_PREFIX}setting_music`,
  VIBRATION_ENABLED: `${KEY_PREFIX}setting_vibration`,
  CONTROL_SCHEME: `${KEY_PREFIX}setting_control_scheme`,
  GRAPHICS_QUALITY: `${KEY_PREFIX}setting_graphics_quality`,
  SOUND_VOLUME: `${KEY_PREFIX}setting_sound_volume`,
  MUSIC_VOLUME: `${KEY_PREFIX}setting_music_volume`,
  MASTER_VOLUME: `${KEY_PREFIX}setting_master_volume`,
  ENGINE_VOLUME: `${KEY_PREFIX}setting_engine_volume`,
  ENGINE_ENABLED: `${KEY_PREFIX}setting_engine_enabled`,
  MUSIC_ENGINE_MIX: `${KEY_PREFIX}setting_music_engine_mix`,
  AUDIO_MIX_PRESET: `${KEY_PREFIX}setting_audio_mix_preset`,
  SELECTED_MUSIC_TRACK: `${KEY_PREFIX}setting_selected_music_track`,
  CUSTOM_MUSIC_URI: `${KEY_PREFIX}setting_custom_music_uri`,
  CUSTOM_MUSIC_TITLE: `${KEY_PREFIX}setting_custom_music_title`,
  STEERING_SENSITIVITY: `${KEY_PREFIX}setting_steering_sensitivity`,
  CONTROL_LAYOUT: `${KEY_PREFIX}setting_control_layout`,
  SELECTED_MODE: `${KEY_PREFIX}selected_mode`,
  SELECTED_CAREER_STAGE: `${KEY_PREFIX}selected_career_stage`,
  HIGHEST_CAREER_STAGE: `${KEY_PREFIX}highest_career_stage`,
  SELECTED_WEATHER: `${KEY_PREFIX}selected_weather`,
  SELECTED_TIME_OF_DAY: `${KEY_PREFIX}selected_time_of_day`,
  FREE_DRIVE_TRAFFIC: `${KEY_PREFIX}free_drive_traffic`,
  CAR_CUSTOMIZATIONS: `${KEY_PREFIX}car_customizations_json`,
  PURCHASED_CUSTOMIZATIONS: `${KEY_PREFIX}purchased_customization_keys`,
  TOTAL_DISTANCE: `${KEY_PREFIX}total_distance_meters`,
  TOTAL_RACES: `${KEY_PREFIX}total_races_played`,
  TOTAL_NEAR_MISSES: `${KEY_PREFIX}total_near_misses`,
  TOTAL_OVERTAKES: `${KEY_PREFIX}total_overtakes`,
  TOTAL_COINS_EARNED: `${KEY_PREFIX}total_coins_earned_all_time`,
  MAX_SPEED_REACHED: `${KEY_PREFIX}max_speed_reached_kmh`,
  DAILY_LAST_CLAIM_DAY: `${KEY_PREFIX}daily_last_claim_day`,
  DAILY_STREAK_DAY: `${KEY_PREFIX}daily_streak_day`,
  LAST_MISSION_DAY: `${KEY_PREFIX}last_mission_day`,
  LAST_CHALLENGE_WEEK: `${KEY_PREFIX}last_challenge_week`,
  DAILY_MISSIONS: `${KEY_PREFIX}daily_missions_json`,
  WEEKLY_CHALLENGES: `${KEY_PREFIX}weekly_challenges_json`,
  ACHIEVEMENTS: `${KEY_PREFIX}achievements_json`,
} as const;

const defaultUnlockedCars = CarCatalog.cars.filter((c) => c.defaultUnlocked).map((c) => c.id);
const defaultUnlockedMaps = MapCatalog.maps.filter((m) => m.defaultUnlocked).map((m) => m.id);

const clamp = (val: number, min: number, max: number) => Math.max(min, Math.min(max, val));

function safeGetItem(key: string): string | null {
  try {
    return window.localStorage.getItem(key);
  } catch {
    return null;
  }
}

function safeSetItem(key: string, value: string): void {
  try {
    window.localStorage.setItem(key, value);
  } catch {
    // Ignore storage quota or private-mode errors
  }
}

function safeRemoveItem(key: string): void {
  try {
    window.localStorage.removeItem(key);
  } catch {
    // Ignore errors
  }
}

function safeInt(key: string, defaultVal: number): number {
  const raw = safeGetItem(key);
  if (raw == null) return defaultVal;
  const parsed = Number.parseInt(raw, 10);
  return Number.isFinite(parsed) ? parsed : defaultVal;
}

function safeFloat(key: string, defaultVal: number): number {
  const raw = safeGetItem(key);
  if (raw == null) return defaultVal;
  const parsed = Number.parseFloat(raw);
  return Number.isFinite(parsed) ? parsed : defaultVal;
}

function safeBoolean(key: string, defaultVal: boolean): boolean {
  const raw = safeGetItem(key);
  if (raw == null) return defaultVal;
  if (raw === 'true') return true;
  if (raw === 'false') return false;
  return defaultVal;
}

function safeString(key: string, defaultVal: string): string {
  const raw = safeGetItem(key);
  return raw != null ? raw : defaultVal;
}

function safeNullableString(key: string): string | null {
  const raw = safeGetItem(key);
  return raw != null && raw.trim().length > 0 ? raw : null;
}

function safeStringArray(key: string): string[] {
  const raw = safeGetItem(key);
  if (!raw) return [];
  try {
    const parsed = JSON.parse(raw);
    if (Array.isArray(parsed)) {
      return parsed.filter((v): v is string => typeof v === 'string');
    }
  } catch {
    // Ignore malformed JSON
  }
  return [];
}

function enumOrDefault<T extends string>(raw: string, values: readonly T[], defaultVal: T): T {
  return (values as readonly string[]).includes(raw) ? (raw as T) : defaultVal;
}

function uniqueStrings(items: string[]): string[] {
  return Array.from(new Set(items));
}

function encodeCustomizations(map: Record<string, CarCustomization>): string {
  return JSON.stringify(map);
}

function decodeCustomizations(raw: string): Record<string, CarCustomization> {
  if (!raw.trim()) return {};
  try {
    const parsed = JSON.parse(raw);
    if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) return {};
    const result: Record<string, CarCustomization> = {};
    for (const [carId, val] of Object.entries(parsed as Record<string, unknown>)) {
      if (!val || typeof val !== 'object') continue;
      const obj = val as Record<string, unknown>;
      const def = defaultCarCustomization();
      const spoilerRaw = typeof obj.spoilerOverride === 'string' ? obj.spoilerOverride : typeof obj.spoiler === 'string' ? obj.spoiler : '';
      const spoiler = spoilerRaw
        ? (Object.values(SpoilerStyle).find((s) => s === spoilerRaw) ?? null)
        : null;
      const rimRaw = typeof obj.rimStyle === 'string' ? obj.rimStyle : RimStyle.STOCK;
      const neonRaw = typeof obj.neonColor === 'string' ? obj.neonColor : typeof obj.neon === 'string' ? obj.neon : NeonColor.NONE;
      const tintRaw = typeof obj.windowTint === 'string' ? obj.windowTint : typeof obj.tint === 'string' ? obj.tint : WindowTint.CLEAR;

      const engRaw = typeof obj.engineLevel === 'number' ? obj.engineLevel : typeof obj.eng === 'number' ? obj.eng : 0;
      const brkRaw = typeof obj.brakeLevel === 'number' ? obj.brakeLevel : typeof obj.brk === 'number' ? obj.brk : 0;
      const hdlRaw = typeof obj.handlingLevel === 'number' ? obj.handlingLevel : typeof obj.hdl === 'number' ? obj.hdl : 0;
      const n2oRaw = typeof obj.nitroLevel === 'number' ? obj.nitroLevel : typeof obj.n2o === 'number' ? obj.n2o : 0;

      result[carId] = {
        paintId: typeof obj.paintId === 'string' && obj.paintId.trim() ? obj.paintId : def.paintId,
        rimStyle: enumOrDefault(rimRaw, Object.values(RimStyle), RimStyle.STOCK),
        spoilerOverride: spoiler,
        neonColor: enumOrDefault(neonRaw, Object.values(NeonColor), NeonColor.NONE),
        windowTint: enumOrDefault(tintRaw, Object.values(WindowTint), WindowTint.CLEAR),
        engineLevel: clamp(Math.trunc(engRaw), 0, CustomizationCatalog.MAX_UPGRADE_LEVEL),
        brakeLevel: clamp(Math.trunc(brkRaw), 0, CustomizationCatalog.MAX_UPGRADE_LEVEL),
        handlingLevel: clamp(Math.trunc(hdlRaw), 0, CustomizationCatalog.MAX_UPGRADE_LEVEL),
        nitroLevel: clamp(Math.trunc(n2oRaw), 0, CustomizationCatalog.MAX_UPGRADE_LEVEL),
      };
    }
    return result;
  } catch {
    return {};
  }
}

function decodeMissions(raw: string): MissionProgressItem[] {
  if (!raw.trim()) return [];
  try {
    const arr = JSON.parse(raw);
    if (!Array.isArray(arr)) return [];
    const result: MissionProgressItem[] = [];
    arr.forEach((elem, i) => {
      if (!elem || typeof elem !== 'object') return;
      const obj = elem as Record<string, unknown>;
      const metricName = typeof obj.metric === 'string' ? obj.metric : MissionMetric.DISTANCE_METERS;
      result.push({
        id: typeof obj.id === 'string' ? obj.id : `m_${i}`,
        title: typeof obj.title === 'string' ? obj.title : 'Mission',
        description:
          typeof obj.description === 'string'
            ? obj.description
            : typeof obj.desc === 'string'
              ? obj.desc
              : '',
        metric: enumOrDefault(metricName, Object.values(MissionMetric), MissionMetric.DISTANCE_METERS),
        target: Math.max(1, Math.trunc(typeof obj.target === 'number' ? obj.target : 1)),
        progress: Math.max(0, Math.trunc(typeof obj.progress === 'number' ? obj.progress : 0)),
        rewardCoins: Math.max(
          0,
          Math.trunc(
            typeof obj.rewardCoins === 'number'
              ? obj.rewardCoins
              : typeof obj.reward === 'number'
                ? obj.reward
                : 100
          )
        ),
        isClaimed: Boolean(obj.isClaimed ?? obj.claimed ?? false),
      });
    });
    return result;
  } catch {
    return [];
  }
}

function decodeAchievements(raw: string): AchievementItem[] {
  const defaults = MissionsEngine.defaultAchievements();
  if (!raw.trim()) return defaults;
  try {
    const arr = JSON.parse(raw);
    if (!Array.isArray(arr)) return defaults;
    const savedMap = new Map<string, { progress: number; unlocked: boolean; claimed: boolean }>();
    for (const elem of arr) {
      if (!elem || typeof elem !== 'object') continue;
      const obj = elem as Record<string, unknown>;
      const id = typeof obj.id === 'string' ? obj.id : '';
      if (!id) continue;
      savedMap.set(id, {
        progress: Math.max(0, Math.trunc(typeof obj.progress === 'number' ? obj.progress : 0)),
        unlocked: Boolean(obj.isUnlocked ?? obj.unlocked ?? false),
        claimed: Boolean(obj.isClaimed ?? obj.claimed ?? false),
      });
    }
    return defaults.map((tpl) => {
      const saved = savedMap.get(tpl.id);
      if (!saved) return tpl;
      const progress = Math.min(tpl.target, saved.progress);
      return {
        ...tpl,
        progress,
        isUnlocked: saved.unlocked || progress >= tpl.target,
        isClaimed: saved.claimed,
      };
    });
  } catch {
    return defaults;
  }
}

export class GameStorageRepository {
  loadState(todayEpochDay: number = MissionsEngine.currentEpochDay()): GameUiState {
    const bestScore = Math.max(0, safeInt(KEYS.BEST_SCORE, 0));
    const bestDistanceMeters = Math.max(0, safeInt(KEYS.BEST_DISTANCE, 0));
    const coins = Math.max(0, safeInt(KEYS.COINS, 0));

    const storedUnlockedCars = safeStringArray(KEYS.UNLOCKED_CARS);
    const unlockedCarIds = uniqueStrings([...defaultUnlockedCars, ...storedUnlockedCars]);

    const rawSelectedCar = safeString(KEYS.SELECTED_CAR, 'taju_redline');
    const selectedCarId = unlockedCarIds.includes(rawSelectedCar) ? rawSelectedCar : 'taju_redline';

    const storedUnlockedMaps = safeStringArray(KEYS.UNLOCKED_MAPS);
    const unlockedMapIds = uniqueStrings([...defaultUnlockedMaps, ...storedUnlockedMaps]);

    const rawSelectedMap = safeString(KEYS.SELECTED_MAP, 'city_highway');
    const selectedMapId = unlockedMapIds.includes(rawSelectedMap) ? rawSelectedMap : 'city_highway';
    const activeMap = MapCatalog.getById(selectedMapId);

    const selectedMode = enumOrDefault(
      safeString(KEYS.SELECTED_MODE, GameMode.ENDLESS),
      Object.values(GameMode),
      GameMode.ENDLESS
    );
    const highestCareerStageCompleted = clamp(
      safeInt(KEYS.HIGHEST_CAREER_STAGE, 0),
      0,
      CareerCatalog.stages.length
    );
    const selectedCareerStage = clamp(
      safeInt(KEYS.SELECTED_CAREER_STAGE, 1),
      1,
      CareerCatalog.stages.length
    );

    const rawWeather = enumOrDefault(
      safeString(KEYS.SELECTED_WEATHER, WeatherType.SUNNY),
      Object.values(WeatherType),
      WeatherType.SUNNY
    );
    const selectedWeather = WeatherCatalog.resolveCompatibleWeather(activeMap, rawWeather);

    const rawTime = enumOrDefault(
      safeString(KEYS.SELECTED_TIME_OF_DAY, TimeOfDay.DAY),
      Object.values(TimeOfDay),
      TimeOfDay.DAY
    );
    const selectedTimeOfDay = WeatherCatalog.resolveCompatibleTime(activeMap, rawTime);

    const freeDriveTraffic = enumOrDefault(
      safeString(KEYS.FREE_DRIVE_TRAFFIC, TrafficDensity.NORMAL),
      Object.values(TrafficDensity),
      TrafficDensity.NORMAL
    );

    const controlScheme = enumOrDefault(
      safeString(KEYS.CONTROL_SCHEME, ControlScheme.TOUCH_LANES),
      Object.values(ControlScheme),
      ControlScheme.TOUCH_LANES
    );
    const controlLayout = enumOrDefault(
      safeString(KEYS.CONTROL_LAYOUT, ControlLayout.STANDARD),
      Object.values(ControlLayout),
      ControlLayout.STANDARD
    );

    const qualityRaw = safeString(KEYS.GRAPHICS_QUALITY, GraphicsQuality.HIGH);
    const graphicsQuality =
      qualityRaw === 'BALANCED'
        ? GraphicsQuality.MEDIUM
        : enumOrDefault(qualityRaw, Object.values(GraphicsQuality), GraphicsQuality.HIGH);

    // Browser object URLs (blob:...) cannot survive page reloads, so clear stale blob URIs safely.
    let customMusicUri = safeNullableString(KEYS.CUSTOM_MUSIC_URI);
    let customMusicTitle = safeNullableString(KEYS.CUSTOM_MUSIC_TITLE);
    if (customMusicUri && customMusicUri.startsWith('blob:')) {
      customMusicUri = null;
      customMusicTitle = null;
      safeRemoveItem(KEYS.CUSTOM_MUSIC_URI);
      safeRemoveItem(KEYS.CUSTOM_MUSIC_TITLE);
    }

    const baseDef = defaultGameSettings();
    const settings: GameSettings = {
      ...baseDef,
      soundEnabled: safeBoolean(KEYS.SOUND_ENABLED, true),
      musicEnabled: safeBoolean(KEYS.MUSIC_ENABLED, true),
      vibrationEnabled: safeBoolean(KEYS.VIBRATION_ENABLED, true),
      controlScheme,
      graphicsQuality,
      soundVolume: clamp(safeFloat(KEYS.SOUND_VOLUME, 0.8), 0, 1),
      musicVolume: clamp(safeFloat(KEYS.MUSIC_VOLUME, 0.5), 0, 1),
      steeringSensitivity: clamp(safeFloat(KEYS.STEERING_SENSITIVITY, 1.0), 0.6, 1.5),
      controlLayout,
      masterVolume: clamp(safeFloat(KEYS.MASTER_VOLUME, 1.0), 0, 1),
      engineVolume: clamp(safeFloat(KEYS.ENGINE_VOLUME, 0.8), 0, 1),
      engineEnabled: safeBoolean(KEYS.ENGINE_ENABLED, true),
      musicEngineMixEnabled: safeBoolean(KEYS.MUSIC_ENGINE_MIX, true),
      audioMixPreset: enumOrDefault(
        safeString(KEYS.AUDIO_MIX_PRESET, AudioMixPreset.BALANCED_RACING),
        Object.values(AudioMixPreset),
        AudioMixPreset.BALANCED_RACING
      ),
      selectedMusicTrackId: getBundledMusicTrackById(
        safeString(KEYS.SELECTED_MUSIC_TRACK, 'night_drive')
      ).id,
      customMusicUri,
      customMusicTitle,
    };

    const carCustomizations = decodeCustomizations(safeString(KEYS.CAR_CUSTOMIZATIONS, ''));
    const purchasedCustomizationKeys = uniqueStrings(safeStringArray(KEYS.PURCHASED_CUSTOMIZATIONS));

    const dailyLoginState: DailyLoginState = {
      lastClaimEpochDay: safeInt(KEYS.DAILY_LAST_CLAIM_DAY, -1),
      streakDay: clamp(safeInt(KEYS.DAILY_STREAK_DAY, 0), 0, 7),
    };

    const lastMissionEpochDay = safeInt(KEYS.LAST_MISSION_DAY, -1);
    const lastChallengeEpochWeek = safeInt(KEYS.LAST_CHALLENGE_WEEK, -1);
    const dailyMissions = decodeMissions(safeString(KEYS.DAILY_MISSIONS, ''));
    const weeklyChallenges = decodeMissions(safeString(KEYS.WEEKLY_CHALLENGES, ''));
    const achievements = decodeAchievements(safeString(KEYS.ACHIEVEMENTS, ''));

    const baseState: GameUiState = {
      bestScore,
      bestDistanceMeters,
      coins,
      selectedCarId,
      unlockedCarIds,
      selectedMapId,
      unlockedMapIds,
      selectedMode,
      selectedCareerStage,
      highestCareerStageCompleted,
      selectedWeather,
      selectedTimeOfDay,
      freeDriveTraffic,
      carCustomizations,
      purchasedCustomizationKeys,
      settings,
      cameraMode: baseDef.controlScheme ? ('CHASE' as GameUiState['cameraMode']) : ('CHASE' as GameUiState['cameraMode']),
      totalDistanceMeters: Math.max(0, safeInt(KEYS.TOTAL_DISTANCE, 0)),
      totalRacesPlayed: Math.max(0, safeInt(KEYS.TOTAL_RACES, 0)),
      totalNearMisses: Math.max(0, safeInt(KEYS.TOTAL_NEAR_MISSES, 0)),
      totalOvertakes: Math.max(0, safeInt(KEYS.TOTAL_OVERTAKES, 0)),
      totalCoinsEarnedAllTime: Math.max(0, safeInt(KEYS.TOTAL_COINS_EARNED, coins)),
      maxSpeedReachedKmh: Math.max(0, safeInt(KEYS.MAX_SPEED_REACHED, 0)),
      dailyLoginState,
      lastMissionEpochDay,
      lastChallengeEpochWeek,
      dailyMissions,
      weeklyChallenges,
      achievements,
      lastSessionScore: 0,
      lastSessionCoins: 0,
      lastSessionDistance: 0,
      lastSessionMapId: selectedMapId,
      lastSessionMode: selectedMode,
      lastSessionOutcome: RaceOutcome.CRASHED,
      lastSessionOvertakes: 0,
      lastSessionNearMisses: 0,
      lastSessionMaxSpeed: 0,
      lastSessionTargetMeters: 0,
      lastSessionModeBonusCoins: 0,
      isNewBestScore: false,
      isNewBestDistance: false,
      newlyCompletedNotifications: [],
    };

    const synced = MissionsEngine.syncDateState(baseState, todayEpochDay);
    if (
      synced.lastMissionEpochDay !== baseState.lastMissionEpochDay ||
      synced.lastChallengeEpochWeek !== baseState.lastChallengeEpochWeek ||
      synced.dailyMissions !== baseState.dailyMissions ||
      synced.weeklyChallenges !== baseState.weeklyChallenges
    ) {
      this.saveProgressionState(synced);
    }
    return synced;
  }

  saveSelectedCar(carId: string): void {
    safeSetItem(KEYS.SELECTED_CAR, carId);
  }

  saveUnlockedCars(unlockedCarIds: string[]): void {
    safeSetItem(KEYS.UNLOCKED_CARS, JSON.stringify(uniqueStrings(unlockedCarIds)));
  }

  saveSelectedMap(mapId: string): void {
    safeSetItem(KEYS.SELECTED_MAP, mapId);
  }

  saveUnlockedMaps(unlockedMapIds: string[]): void {
    safeSetItem(KEYS.UNLOCKED_MAPS, JSON.stringify(uniqueStrings(unlockedMapIds)));
  }

  saveModeAndEnvironment(state: GameUiState): void {
    safeSetItem(KEYS.SELECTED_MODE, state.selectedMode);
    safeSetItem(KEYS.SELECTED_CAREER_STAGE, String(state.selectedCareerStage));
    safeSetItem(KEYS.HIGHEST_CAREER_STAGE, String(state.highestCareerStageCompleted));
    safeSetItem(KEYS.SELECTED_WEATHER, state.selectedWeather);
    safeSetItem(KEYS.SELECTED_TIME_OF_DAY, state.selectedTimeOfDay);
    safeSetItem(KEYS.FREE_DRIVE_TRAFFIC, state.freeDriveTraffic);
  }

  saveCustomizations(state: GameUiState): void {
    safeSetItem(KEYS.CAR_CUSTOMIZATIONS, encodeCustomizations(state.carCustomizations));
    safeSetItem(
      KEYS.PURCHASED_CUSTOMIZATIONS,
      JSON.stringify(uniqueStrings(state.purchasedCustomizationKeys))
    );
  }

  saveProgressionState(state: GameUiState): void {
    safeSetItem(KEYS.BEST_SCORE, String(Math.max(0, state.bestScore)));
    safeSetItem(KEYS.BEST_DISTANCE, String(Math.max(0, state.bestDistanceMeters)));
    safeSetItem(KEYS.COINS, String(Math.max(0, state.coins)));
    safeSetItem(KEYS.HIGHEST_CAREER_STAGE, String(state.highestCareerStageCompleted));
    safeSetItem(KEYS.SELECTED_CAREER_STAGE, String(state.selectedCareerStage));
    safeSetItem(KEYS.TOTAL_DISTANCE, String(Math.max(0, state.totalDistanceMeters)));
    safeSetItem(KEYS.TOTAL_RACES, String(Math.max(0, state.totalRacesPlayed)));
    safeSetItem(KEYS.TOTAL_NEAR_MISSES, String(Math.max(0, state.totalNearMisses)));
    safeSetItem(KEYS.TOTAL_OVERTAKES, String(Math.max(0, state.totalOvertakes)));
    safeSetItem(KEYS.TOTAL_COINS_EARNED, String(Math.max(0, state.totalCoinsEarnedAllTime)));
    safeSetItem(KEYS.MAX_SPEED_REACHED, String(Math.max(0, state.maxSpeedReachedKmh)));
    safeSetItem(KEYS.DAILY_LAST_CLAIM_DAY, String(state.dailyLoginState.lastClaimEpochDay));
    safeSetItem(KEYS.DAILY_STREAK_DAY, String(state.dailyLoginState.streakDay));
    safeSetItem(KEYS.LAST_MISSION_DAY, String(state.lastMissionEpochDay));
    safeSetItem(KEYS.LAST_CHALLENGE_WEEK, String(state.lastChallengeEpochWeek));
    safeSetItem(KEYS.DAILY_MISSIONS, JSON.stringify(state.dailyMissions));
    safeSetItem(KEYS.WEEKLY_CHALLENGES, JSON.stringify(state.weeklyChallenges));
    safeSetItem(KEYS.ACHIEVEMENTS, JSON.stringify(state.achievements));
  }

  saveSettings(settings: GameSettings): void {
    safeSetItem(KEYS.SOUND_ENABLED, String(settings.soundEnabled));
    safeSetItem(KEYS.MUSIC_ENABLED, String(settings.musicEnabled));
    safeSetItem(KEYS.VIBRATION_ENABLED, String(settings.vibrationEnabled));
    safeSetItem(KEYS.CONTROL_SCHEME, settings.controlScheme);
    safeSetItem(KEYS.GRAPHICS_QUALITY, settings.graphicsQuality);
    safeSetItem(KEYS.SOUND_VOLUME, String(clamp(settings.soundVolume, 0, 1)));
    safeSetItem(KEYS.MUSIC_VOLUME, String(clamp(settings.musicVolume, 0, 1)));
    safeSetItem(KEYS.STEERING_SENSITIVITY, String(clamp(settings.steeringSensitivity, 0.6, 1.5)));
    safeSetItem(KEYS.CONTROL_LAYOUT, settings.controlLayout);
    safeSetItem(KEYS.MASTER_VOLUME, String(clamp(settings.masterVolume, 0, 1)));
    safeSetItem(KEYS.ENGINE_VOLUME, String(clamp(settings.engineVolume, 0, 1)));
    safeSetItem(KEYS.ENGINE_ENABLED, String(settings.engineEnabled));
    safeSetItem(KEYS.MUSIC_ENGINE_MIX, String(settings.musicEngineMixEnabled));
    safeSetItem(KEYS.AUDIO_MIX_PRESET, settings.audioMixPreset);
    safeSetItem(KEYS.SELECTED_MUSIC_TRACK, settings.selectedMusicTrackId);
    if (settings.customMusicUri) {
      safeSetItem(KEYS.CUSTOM_MUSIC_URI, settings.customMusicUri);
    } else {
      safeRemoveItem(KEYS.CUSTOM_MUSIC_URI);
    }
    if (settings.customMusicTitle) {
      safeSetItem(KEYS.CUSTOM_MUSIC_TITLE, settings.customMusicTitle);
    } else {
      safeRemoveItem(KEYS.CUSTOM_MUSIC_TITLE);
    }
  }

  saveBestScore(score: number): void {
    safeSetItem(KEYS.BEST_SCORE, String(Math.max(0, score)));
  }

  saveCoins(coins: number): void {
    safeSetItem(KEYS.COINS, String(Math.max(0, coins)));
  }

  resetProgress(): void {
    safeSetItem(KEYS.BEST_SCORE, '0');
    safeSetItem(KEYS.BEST_DISTANCE, '0');
    safeSetItem(KEYS.COINS, '0');
    safeSetItem(KEYS.SELECTED_CAR, 'taju_redline');
    safeSetItem(KEYS.UNLOCKED_CARS, JSON.stringify(defaultUnlockedCars));
    safeSetItem(KEYS.SELECTED_MAP, 'city_highway');
    safeSetItem(KEYS.UNLOCKED_MAPS, JSON.stringify(defaultUnlockedMaps));
    safeSetItem(KEYS.SELECTED_MODE, GameMode.ENDLESS);
    safeSetItem(KEYS.SELECTED_CAREER_STAGE, '1');
    safeSetItem(KEYS.HIGHEST_CAREER_STAGE, '0');
    safeSetItem(KEYS.SELECTED_WEATHER, WeatherType.SUNNY);
    safeSetItem(KEYS.SELECTED_TIME_OF_DAY, TimeOfDay.DAY);
    safeSetItem(KEYS.FREE_DRIVE_TRAFFIC, TrafficDensity.NORMAL);
    safeRemoveItem(KEYS.CAR_CUSTOMIZATIONS);
    safeRemoveItem(KEYS.PURCHASED_CUSTOMIZATIONS);
    safeSetItem(KEYS.TOTAL_DISTANCE, '0');
    safeSetItem(KEYS.TOTAL_RACES, '0');
    safeSetItem(KEYS.TOTAL_NEAR_MISSES, '0');
    safeSetItem(KEYS.TOTAL_OVERTAKES, '0');
    safeSetItem(KEYS.TOTAL_COINS_EARNED, '0');
    safeSetItem(KEYS.MAX_SPEED_REACHED, '0');
    safeSetItem(KEYS.DAILY_LAST_CLAIM_DAY, '-1');
    safeSetItem(KEYS.DAILY_STREAK_DAY, '0');
    safeSetItem(KEYS.LAST_MISSION_DAY, '-1');
    safeSetItem(KEYS.LAST_CHALLENGE_WEEK, '-1');
    safeRemoveItem(KEYS.DAILY_MISSIONS);
    safeRemoveItem(KEYS.WEEKLY_CHALLENGES);
    safeRemoveItem(KEYS.ACHIEVEMENTS);
  }
}
