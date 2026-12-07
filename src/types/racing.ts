export enum ControlScheme {
  TOUCH_LANES = 'TOUCH_LANES',
  SPLIT_TAP = 'SPLIT_TAP',
  TILT_STEER = 'TILT_STEER',
}

export const CONTROL_SCHEME_META: Record<ControlScheme, { label: string; description: string }> = {
  [ControlScheme.TOUCH_LANES]: {
    label: 'Touch Pads',
    description: 'Dedicated left & right steering pads',
  },
  [ControlScheme.SPLIT_TAP]: {
    label: 'Split Screen',
    description: 'Hold left or right side of the screen',
  },
  [ControlScheme.TILT_STEER]: {
    label: 'Tilt / Drag',
    description: 'Accelerometer tilt with touch drag backup',
  },
};

export enum ControlLayout {
  STANDARD = 'STANDARD',
  SWAPPED = 'SWAPPED',
}

export const CONTROL_LAYOUT_META: Record<ControlLayout, { label: string; description: string }> = {
  [ControlLayout.STANDARD]: {
    label: 'Standard',
    description: 'Steer Left • Pedals Right',
  },
  [ControlLayout.SWAPPED]: {
    label: 'Swapped',
    description: 'Pedals Left • Steer Right',
  },
};

export enum GraphicsQuality {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
}

export const GRAPHICS_QUALITY_META: Record<
  GraphicsQuality,
  { label: string; roadSlices: number; particleScale: number }
> = {
  [GraphicsQuality.LOW]: { label: 'Low (Max FPS)', roadSlices: 8, particleScale: 0 },
  [GraphicsQuality.MEDIUM]: { label: 'Medium (Balanced)', roadSlices: 12, particleScale: 0.55 },
  [GraphicsQuality.HIGH]: { label: 'High (Full FX)', roadSlices: 16, particleScale: 1 },
};

export enum CameraMode {
  CHASE = 'CHASE',
  HOOD = 'HOOD',
  COCKPIT = 'COCKPIT',
}

export const CAMERA_MODE_META: Record<CameraMode, { shortLabel: string; displayName: string }> = {
  [CameraMode.CHASE]: { shortLabel: 'CHASE', displayName: 'Chase Cam' },
  [CameraMode.HOOD]: { shortLabel: 'HOOD', displayName: 'Hood Cam' },
  [CameraMode.COCKPIT]: { shortLabel: 'COCKPIT', displayName: 'Cockpit Cam' },
};

export enum GameMode {
  CAREER = 'CAREER',
  ENDLESS = 'ENDLESS',
  TIME_TRIAL = 'TIME_TRIAL',
  TRAFFIC_CHALLENGE = 'TRAFFIC_CHALLENGE',
  FREE_DRIVE = 'FREE_DRIVE',
}

export const GAME_MODE_META: Record<
  GameMode,
  { title: string; tagline: string; description: string; accentColor: string }
> = {
  [GameMode.CAREER]: {
    title: 'Career',
    tagline: '10 Progressive Stages',
    description: 'Beat stage distance targets across escalating maps & weather for trophy bonuses.',
    accentColor: '#FF3B30',
  },
  [GameMode.ENDLESS]: {
    title: 'Endless',
    tagline: 'Infinite Highway',
    description: 'Survive heavy 4-lane traffic as long as possible and set distance & score records.',
    accentColor: '#22D3EE',
  },
  [GameMode.TIME_TRIAL]: {
    title: 'Time Trial',
    tagline: 'Beat The Clock',
    description: 'Reach the target distance before the countdown hits zero with bonus time checkpoints.',
    accentColor: '#F59E0B',
  },
  [GameMode.TRAFFIC_CHALLENGE]: {
    title: 'Traffic Challenge',
    tagline: 'Overtake Rush',
    description: 'Weave through dense two-way traffic in 60s. Chain near-misses for combo rewards.',
    accentColor: '#A855F7',
  },
  [GameMode.FREE_DRIVE]: {
    title: 'Free Drive',
    tagline: 'Open Cruise',
    description: 'Relaxed cruising with configurable traffic density and zero timer or crash pressure.',
    accentColor: '#10B981',
  },
};

export enum WeatherType {
  SUNNY = 'SUNNY',
  RAIN = 'RAIN',
  FOG = 'FOG',
  SNOW = 'SNOW',
}

export const WEATHER_META: Record<
  WeatherType,
  { label: string; gripMultiplier: number; brakeMultiplier: number; accentColor: string }
> = {
  [WeatherType.SUNNY]: { label: 'Sunny', gripMultiplier: 1.0, brakeMultiplier: 1.0, accentColor: '#FACC15' },
  [WeatherType.RAIN]: { label: 'Rain', gripMultiplier: 0.86, brakeMultiplier: 0.88, accentColor: '#38BDF8' },
  [WeatherType.FOG]: { label: 'Fog', gripMultiplier: 0.94, brakeMultiplier: 0.95, accentColor: '#94A3B8' },
  [WeatherType.SNOW]: { label: 'Snow', gripMultiplier: 0.82, brakeMultiplier: 0.84, accentColor: '#E2E8F0' },
};

export enum TimeOfDay {
  DAY = 'DAY',
  NIGHT = 'NIGHT',
  DYNAMIC_CYCLE = 'DYNAMIC_CYCLE',
}

export const TIME_OF_DAY_META: Record<TimeOfDay, { label: string }> = {
  [TimeOfDay.DAY]: { label: 'Day' },
  [TimeOfDay.NIGHT]: { label: 'Night' },
  [TimeOfDay.DYNAMIC_CYCLE]: { label: 'Day/Night Cycle' },
};

export enum TrafficDensity {
  NONE = 'NONE',
  LIGHT = 'LIGHT',
  NORMAL = 'NORMAL',
  HEAVY = 'HEAVY',
}

export const TRAFFIC_DENSITY_META: Record<TrafficDensity, { label: string; spawnMultiplier: number }> = {
  [TrafficDensity.NONE]: { label: 'No Traffic', spawnMultiplier: 0 },
  [TrafficDensity.LIGHT]: { label: 'Light', spawnMultiplier: 0.65 },
  [TrafficDensity.NORMAL]: { label: 'Normal', spawnMultiplier: 1.0 },
  [TrafficDensity.HEAVY]: { label: 'Heavy', spawnMultiplier: 1.38 },
};

export enum RaceOutcome {
  CRASHED = 'CRASHED',
  COMPLETED = 'COMPLETED',
  TIME_UP = 'TIME_UP',
  FREE_ENDED = 'FREE_ENDED',
}

export const RACE_OUTCOME_TITLE: Record<RaceOutcome, string> = {
  [RaceOutcome.CRASHED]: 'CRASHED • GAME OVER',
  [RaceOutcome.COMPLETED]: 'STAGE COMPLETE',
  [RaceOutcome.TIME_UP]: 'TIME EXPIRED',
  [RaceOutcome.FREE_ENDED]: 'CRUISE COMPLETE',
};

export enum MapDifficulty {
  EASY = 'EASY',
  MEDIUM = 'MEDIUM',
  HARD = 'HARD',
  EXTREME = 'EXTREME',
}

export const MAP_DIFFICULTY_META: Record<MapDifficulty, { label: string; accentColor: string }> = {
  [MapDifficulty.EASY]: { label: 'EASY', accentColor: '#10B981' },
  [MapDifficulty.MEDIUM]: { label: 'MEDIUM', accentColor: '#F59E0B' },
  [MapDifficulty.HARD]: { label: 'HARD', accentColor: '#F97316' },
  [MapDifficulty.EXTREME]: { label: 'EXTREME', accentColor: '#FF3B30' },
};

export enum SceneryTheme {
  CITY_SKYLINE = 'CITY_SKYLINE',
  DESERT_DUNES = 'DESERT_DUNES',
  MOUNTAIN_CLIFFS = 'MOUNTAIN_CLIFFS',
  FOREST_WOODS = 'FOREST_WOODS',
  COASTAL_OCEAN = 'COASTAL_OCEAN',
  SNOW_ALPINE = 'SNOW_ALPINE',
  NIGHT_METROPOLIS = 'NIGHT_METROPOLIS',
}

export interface GameMap {
  id: string;
  name: string;
  subtitle: string;
  difficulty: MapDifficulty;
  sceneryTheme: SceneryTheme;
  isNight: boolean;
  roadCurvatureStrength: number;
  skyTop: string;
  skyMid: string;
  skyHorizon: string;
  sunOrMoonColor: string;
  mountainBackColor: string;
  mountainFrontColor: string;
  terrainLightColor: string;
  terrainDarkColor: string;
  shoulderColor: string;
  roadTopColor: string;
  roadBottomColor: string;
  edgeLineColor: string;
  guardrailColor: string;
  unlockCost: number;
  defaultUnlocked: boolean;
}

export enum CarBodyStyle {
  SPORT_COUPE = 'SPORT_COUPE',
  SUPERCAR = 'SUPERCAR',
  MUSCLE_CAR = 'MUSCLE_CAR',
  RACE_GT = 'RACE_GT',
  PERFORMANCE_SUV = 'PERFORMANCE_SUV',
  HYPER_PROTO = 'HYPER_PROTO',
}

export enum SpoilerStyle {
  NONE = 'NONE',
  LIP = 'LIP',
  GT_WING = 'GT_WING',
  ROOF_RACK = 'ROOF_RACK',
}

export const SPOILER_META: Record<SpoilerStyle, { label: string; cost: number }> = {
  [SpoilerStyle.NONE]: { label: 'Clean Aero', cost: 120 },
  [SpoilerStyle.LIP]: { label: 'Street Lip', cost: 180 },
  [SpoilerStyle.GT_WING]: { label: 'Carbon GT Wing', cost: 320 },
  [SpoilerStyle.ROOF_RACK]: { label: 'Expedition Rack', cost: 220 },
};

export enum RimStyle {
  STOCK = 'STOCK',
  SPORT_FIVE = 'SPORT_FIVE',
  TRACK_MULTI = 'TRACK_MULTI',
  DEEP_DISH = 'DEEP_DISH',
  AERO_BLADE = 'AERO_BLADE',
}

export const RIM_META: Record<RimStyle, { label: string; cost: number }> = {
  [RimStyle.STOCK]: { label: 'Factory Alloy', cost: 0 },
  [RimStyle.SPORT_FIVE]: { label: '5-Spoke Forged', cost: 180 },
  [RimStyle.TRACK_MULTI]: { label: 'Multi-Spoke Mesh', cost: 260 },
  [RimStyle.DEEP_DISH]: { label: 'Chrome Deep Dish', cost: 320 },
  [RimStyle.AERO_BLADE]: { label: 'Carbon Aero', cost: 400 },
};

export enum NeonColor {
  NONE = 'NONE',
  CYAN = 'CYAN',
  CRIMSON = 'CRIMSON',
  GOLD = 'GOLD',
  EMERALD = 'EMERALD',
  VIOLET = 'VIOLET',
}

export const NEON_META: Record<NeonColor, { label: string; color: string | null; cost: number }> = {
  [NeonColor.NONE]: { label: 'Off', color: null, cost: 0 },
  [NeonColor.CYAN]: { label: 'Telemetry Cyan', color: '#22D3EE', cost: 240 },
  [NeonColor.CRIMSON]: { label: 'Racing Red', color: '#FF3B30', cost: 240 },
  [NeonColor.GOLD]: { label: 'Solar Gold', color: '#FACC15', cost: 260 },
  [NeonColor.EMERALD]: { label: 'Nitro Green', color: '#10B981', cost: 260 },
  [NeonColor.VIOLET]: { label: 'Hyper Violet', color: '#A855F7', cost: 300 },
};

export enum WindowTint {
  CLEAR = 'CLEAR',
  SMOKE = 'SMOKE',
  DARK = 'DARK',
  LIMO = 'LIMO',
}

export const WINDOW_TINT_META: Record<
  WindowTint,
  { label: string; darknessAlpha: number; cost: number }
> = {
  [WindowTint.CLEAR]: { label: 'Factory Glass', darknessAlpha: 0.72, cost: 0 },
  [WindowTint.SMOKE]: { label: 'Light Smoke', darknessAlpha: 0.84, cost: 120 },
  [WindowTint.DARK]: { label: 'Midnight Dark', darknessAlpha: 0.93, cost: 200 },
  [WindowTint.LIMO]: { label: 'Blackout Limo', darknessAlpha: 0.99, cost: 280 },
};

export enum UpgradeType {
  ENGINE = 'ENGINE',
  BRAKES = 'BRAKES',
  HANDLING = 'HANDLING',
  NITRO = 'NITRO',
}

export const UPGRADE_META: Record<
  UpgradeType,
  { label: string; shortCode: string; baseCost: number }
> = {
  [UpgradeType.ENGINE]: { label: 'Engine & Turbo', shortCode: 'ENG', baseCost: 220 },
  [UpgradeType.BRAKES]: { label: 'Carbon Brakes', shortCode: 'BRK', baseCost: 180 },
  [UpgradeType.HANDLING]: { label: 'Track Suspension', shortCode: 'HDL', baseCost: 200 },
  [UpgradeType.NITRO]: { label: 'Nitro Injection', shortCode: 'N2O', baseCost: 210 },
};

export interface PaintFinish {
  id: string;
  label: string;
  primary: string;
  secondary: string;
  stripe: string;
  cost: number;
}

export interface CarCustomization {
  paintId: string;
  rimStyle: RimStyle;
  spoilerOverride: SpoilerStyle | null;
  neonColor: NeonColor;
  windowTint: WindowTint;
  engineLevel: number;
  brakeLevel: number;
  handlingLevel: number;
  nitroLevel: number;
}

export function defaultCarCustomization(): CarCustomization {
  return {
    paintId: 'stock',
    rimStyle: RimStyle.STOCK,
    spoilerOverride: null,
    neonColor: NeonColor.NONE,
    windowTint: WindowTint.CLEAR,
    engineLevel: 0,
    brakeLevel: 0,
    handlingLevel: 0,
    nitroLevel: 0,
  };
}

export interface RaceCar {
  id: string;
  name: string;
  category: string;
  bodyStyle: CarBodyStyle;
  topSpeedStat: number;
  accelerationStat: number;
  brakingStat: number;
  handlingStat: number;
  nitroStat: number;
  unlockCost: number;
  defaultUnlocked: boolean;
  primaryColor: string;
  secondaryColor: string;
  stripeColor: string;
  spoilerStyle: SpoilerStyle;
  quadExhaust: boolean;
  rimStyle: RimStyle;
  neonColor: NeonColor;
  windowTint: WindowTint;
}

export interface CareerStage {
  stageNumber: number;
  title: string;
  mapId: string;
  weather: WeatherType;
  timeOfDay: TimeOfDay;
  targetDistanceMeters: number;
  timeLimitSeconds: number;
  trafficDensityMultiplier: number;
  rewardCoins: number;
}

export enum MissionMetric {
  DISTANCE_METERS = 'DISTANCE_METERS',
  COINS_COLLECTED = 'COINS_COLLECTED',
  NEAR_MISSES = 'NEAR_MISSES',
  OVERTAKES = 'OVERTAKES',
  RACES_COMPLETED = 'RACES_COMPLETED',
  NITRO_SECONDS = 'NITRO_SECONDS',
}

export interface MissionProgressItem {
  id: string;
  title: string;
  description: string;
  metric: MissionMetric;
  target: number;
  progress: number;
  rewardCoins: number;
  isClaimed: boolean;
}

export function isMissionCompleted(item: MissionProgressItem): boolean {
  return item.progress >= item.target;
}

export function canClaimMission(item: MissionProgressItem): boolean {
  return isMissionCompleted(item) && !item.isClaimed;
}

export function missionFraction(item: MissionProgressItem): number {
  return Math.max(0, Math.min(1, item.progress / Math.max(1, item.target)));
}

export interface AchievementItem {
  id: string;
  title: string;
  description: string;
  target: number;
  progress: number;
  rewardCoins: number;
  isUnlocked: boolean;
  isClaimed: boolean;
}

export function canClaimAchievement(item: AchievementItem): boolean {
  return item.isUnlocked && !item.isClaimed;
}

export function achievementFraction(item: AchievementItem): number {
  return Math.max(0, Math.min(1, item.progress / Math.max(1, item.target)));
}

export interface DailyLoginState {
  lastClaimEpochDay: number;
  streakDay: number;
}

export function canClaimDailyLoginToday(login: DailyLoginState, todayEpochDay: number): boolean {
  if (todayEpochDay < 0) return false;
  return login.lastClaimEpochDay < todayEpochDay;
}

export function nextDailyLoginDayIndex(login: DailyLoginState, todayEpochDay: number): number {
  if (login.lastClaimEpochDay < 0) return 1;
  if (todayEpochDay === login.lastClaimEpochDay + 1) {
    return (login.streakDay % 7) + 1;
  }
  if (todayEpochDay === login.lastClaimEpochDay) {
    return Math.max(1, Math.min(7, login.streakDay));
  }
  return 1;
}

export enum AudioMixPreset {
  BALANCED_RACING = 'BALANCED_RACING',
  MUSIC_LOVER = 'MUSIC_LOVER',
  ENGINE_FOCUS = 'ENGINE_FOCUS',
  CUSTOM = 'CUSTOM',
}

export const AUDIO_MIX_PRESET_META: Record<
  AudioMixPreset,
  { label: string; musicVolume: number; engineVolume: number; soundVolume: number }
> = {
  [AudioMixPreset.BALANCED_RACING]: {
    label: 'Balanced Racing',
    musicVolume: 0.5,
    engineVolume: 0.8,
    soundVolume: 0.8,
  },
  [AudioMixPreset.MUSIC_LOVER]: {
    label: 'Music Lover',
    musicVolume: 0.9,
    engineVolume: 0.4,
    soundVolume: 0.6,
  },
  [AudioMixPreset.ENGINE_FOCUS]: {
    label: 'Engine Focus',
    musicVolume: 0.25,
    engineVolume: 1.0,
    soundVolume: 0.9,
  },
  [AudioMixPreset.CUSTOM]: {
    label: 'Custom Mix',
    musicVolume: 0.5,
    engineVolume: 0.8,
    soundVolume: 0.8,
  },
};

export interface BundledMusicTrackMeta {
  id: string;
  title: string;
  subtitle: string;
  bpm: number;
  bassNotes: number[];
}

export const BUNDLED_MUSIC_TRACKS: BundledMusicTrackMeta[] = [
  {
    id: 'night_drive',
    title: 'TAJU Night Drive',
    subtitle: '124 BPM • Synthwave Cruise',
    bpm: 124,
    bassNotes: [55, 55, 65.4, 73.4, 55, 82.4, 73.4, 65.4],
  },
  {
    id: 'redline_turbo',
    title: 'Redline Turbo',
    subtitle: '136 BPM • High-Octane Bass',
    bpm: 136,
    bassNotes: [65.4, 65.4, 77.8, 87.3, 98.0, 87.3, 77.8, 65.4],
  },
  {
    id: 'midnight_pulse',
    title: 'Midnight Pulse',
    subtitle: '118 BPM • Deep Highway Groove',
    bpm: 118,
    bassNotes: [49.0, 49.0, 58.3, 65.4, 49.0, 73.4, 65.4, 58.3],
  },
  {
    id: 'apex_groove',
    title: 'Apex Highway Groove',
    subtitle: '128 BPM • Arcade Rush',
    bpm: 128,
    bassNotes: [61.7, 73.4, 82.4, 92.5, 82.4, 73.4, 61.7, 55.0],
  },
];

export function getBundledMusicTrackById(id: string): BundledMusicTrackMeta {
  return BUNDLED_MUSIC_TRACKS.find((t) => t.id === id) ?? BUNDLED_MUSIC_TRACKS[0];
}

export interface GameSettings {
  soundEnabled: boolean;
  musicEnabled: boolean;
  vibrationEnabled: boolean;
  controlScheme: ControlScheme;
  graphicsQuality: GraphicsQuality;
  soundVolume: number;
  musicVolume: number;
  steeringSensitivity: number;
  controlLayout: ControlLayout;
  masterVolume: number;
  engineVolume: number;
  engineEnabled: boolean;
  musicEngineMixEnabled: boolean;
  audioMixPreset: AudioMixPreset;
  selectedMusicTrackId: string;
  customMusicUri: string | null;
  customMusicTitle: string | null;
}

export function defaultGameSettings(): GameSettings {
  return {
    soundEnabled: true,
    musicEnabled: true,
    vibrationEnabled: true,
    controlScheme: ControlScheme.TOUCH_LANES,
    graphicsQuality: GraphicsQuality.HIGH,
    soundVolume: 0.8,
    musicVolume: 0.5,
    steeringSensitivity: 1.0,
    controlLayout: ControlLayout.STANDARD,
    masterVolume: 1.0,
    engineVolume: 0.8,
    engineEnabled: true,
    musicEngineMixEnabled: true,
    audioMixPreset: AudioMixPreset.BALANCED_RACING,
    selectedMusicTrackId: 'night_drive',
    customMusicUri: null,
    customMusicTitle: null,
  };
}

export interface GameUiState {
  bestScore: number;
  bestDistanceMeters: number;
  coins: number;
  selectedCarId: string;
  unlockedCarIds: string[];
  selectedMapId: string;
  unlockedMapIds: string[];
  selectedMode: GameMode;
  selectedCareerStage: number;
  highestCareerStageCompleted: number;
  selectedWeather: WeatherType;
  selectedTimeOfDay: TimeOfDay;
  freeDriveTraffic: TrafficDensity;
  carCustomizations: Record<string, CarCustomization>;
  purchasedCustomizationKeys: string[];
  settings: GameSettings;
  cameraMode: CameraMode;
  totalDistanceMeters: number;
  totalRacesPlayed: number;
  totalNearMisses: number;
  totalOvertakes: number;
  totalCoinsEarnedAllTime: number;
  maxSpeedReachedKmh: number;
  dailyLoginState: DailyLoginState;
  lastMissionEpochDay: number;
  lastChallengeEpochWeek: number;
  dailyMissions: MissionProgressItem[];
  weeklyChallenges: MissionProgressItem[];
  achievements: AchievementItem[];
  lastSessionScore: number;
  lastSessionCoins: number;
  lastSessionDistance: number;
  lastSessionMapId: string;
  lastSessionMode: GameMode;
  lastSessionOutcome: RaceOutcome;
  lastSessionOvertakes: number;
  lastSessionNearMisses: number;
  lastSessionMaxSpeed: number;
  lastSessionTargetMeters: number;
  lastSessionModeBonusCoins: number;
  newlyCompletedNotifications: string[];
  isNewBestScore: boolean;
  isNewBestDistance: boolean;
}

export function defaultGameUiState(): GameUiState {
  return {
    bestScore: 0,
    bestDistanceMeters: 0,
    coins: 0,
    selectedCarId: 'taju_redline',
    unlockedCarIds: ['taju_redline', 'taju_stealth', 'taju_ranger_suv'],
    selectedMapId: 'city_highway',
    unlockedMapIds: ['city_highway'],
    selectedMode: GameMode.ENDLESS,
    selectedCareerStage: 1,
    highestCareerStageCompleted: 0,
    selectedWeather: WeatherType.SUNNY,
    selectedTimeOfDay: TimeOfDay.DAY,
    freeDriveTraffic: TrafficDensity.NORMAL,
    carCustomizations: {},
    purchasedCustomizationKeys: [],
    settings: defaultGameSettings(),
    cameraMode: CameraMode.CHASE,
    totalDistanceMeters: 0,
    totalRacesPlayed: 0,
    totalNearMisses: 0,
    totalOvertakes: 0,
    totalCoinsEarnedAllTime: 0,
    maxSpeedReachedKmh: 0,
    dailyLoginState: { lastClaimEpochDay: -1, streakDay: 0 },
    lastMissionEpochDay: -1,
    lastChallengeEpochWeek: -1,
    dailyMissions: [],
    weeklyChallenges: [],
    achievements: [],
    lastSessionScore: 0,
    lastSessionCoins: 0,
    lastSessionDistance: 0,
    lastSessionMapId: 'city_highway',
    lastSessionMode: GameMode.ENDLESS,
    lastSessionOutcome: RaceOutcome.CRASHED,
    lastSessionOvertakes: 0,
    lastSessionNearMisses: 0,
    lastSessionMaxSpeed: 0,
    lastSessionTargetMeters: 0,
    lastSessionModeBonusCoins: 0,
    newlyCompletedNotifications: [],
    isNewBestScore: false,
    isNewBestDistance: false,
  };
}
