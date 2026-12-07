import {
  AchievementItem,
  CarBodyStyle,
  CareerStage,
  GameMap,
  GameUiState,
  MissionMetric,
  MissionProgressItem,
  PaintFinish,
  RaceCar,
  SceneryTheme,
  SpoilerStyle,
  TimeOfDay,
  UPGRADE_META,
  UpgradeType,
  WeatherType,
  canClaimAchievement,
  canClaimDailyLoginToday,
  canClaimMission,
  isMissionCompleted,
  nextDailyLoginDayIndex,
} from '../types/racing';

export const WeatherCatalog = {
  compatibleWeatherFor(map: GameMap): WeatherType[] {
    switch (map.sceneryTheme) {
      case SceneryTheme.DESERT_DUNES:
        return [WeatherType.SUNNY, WeatherType.FOG];
      case SceneryTheme.SNOW_ALPINE:
        return [WeatherType.SNOW, WeatherType.FOG, WeatherType.SUNNY];
      case SceneryTheme.NIGHT_METROPOLIS:
        return [WeatherType.SUNNY, WeatherType.RAIN, WeatherType.FOG];
      default:
        return [WeatherType.SUNNY, WeatherType.RAIN, WeatherType.FOG, WeatherType.SNOW];
    }
  },

  resolveCompatibleWeather(map: GameMap, desired: WeatherType): WeatherType {
    const supported = this.compatibleWeatherFor(map);
    return supported.includes(desired) ? desired : supported[0];
  },

  compatibleTimeOfDayFor(map: GameMap): TimeOfDay[] {
    if (map.sceneryTheme === SceneryTheme.NIGHT_METROPOLIS) {
      return [TimeOfDay.NIGHT, TimeOfDay.DYNAMIC_CYCLE];
    }
    return [TimeOfDay.DAY, TimeOfDay.NIGHT, TimeOfDay.DYNAMIC_CYCLE];
  },

  resolveCompatibleTime(map: GameMap, desired: TimeOfDay): TimeOfDay {
    const supported = this.compatibleTimeOfDayFor(map);
    return supported.includes(desired) ? desired : supported[0];
  },
};

export const CareerCatalog = {
  stages: [
    {
      stageNumber: 1,
      title: 'City Warmup',
      mapId: 'city_highway',
      weather: WeatherType.SUNNY,
      timeOfDay: TimeOfDay.DAY,
      targetDistanceMeters: 900,
      timeLimitSeconds: 48,
      trafficDensityMultiplier: 0.85,
      rewardCoins: 180,
    },
    {
      stageNumber: 2,
      title: 'Evening Express',
      mapId: 'city_highway',
      weather: WeatherType.FOG,
      timeOfDay: TimeOfDay.DYNAMIC_CYCLE,
      targetDistanceMeters: 1200,
      timeLimitSeconds: 52,
      trafficDensityMultiplier: 0.95,
      rewardCoins: 240,
    },
    {
      stageNumber: 3,
      title: 'Canyon Heat',
      mapId: 'desert_highway',
      weather: WeatherType.SUNNY,
      timeOfDay: TimeOfDay.DAY,
      targetDistanceMeters: 1450,
      timeLimitSeconds: 56,
      trafficDensityMultiplier: 1.0,
      rewardCoins: 300,
    },
    {
      stageNumber: 4,
      title: 'Alpine Switchback',
      mapId: 'mountain_road',
      weather: WeatherType.RAIN,
      timeOfDay: TimeOfDay.DAY,
      targetDistanceMeters: 1650,
      timeLimitSeconds: 62,
      trafficDensityMultiplier: 1.05,
      rewardCoins: 380,
    },
    {
      stageNumber: 5,
      title: 'Timberline Mist',
      mapId: 'forest_road',
      weather: WeatherType.FOG,
      timeOfDay: TimeOfDay.DAY,
      targetDistanceMeters: 1850,
      timeLimitSeconds: 64,
      trafficDensityMultiplier: 1.1,
      rewardCoins: 460,
    },
    {
      stageNumber: 6,
      title: 'Monsoon Coast',
      mapId: 'coastal_highway',
      weather: WeatherType.RAIN,
      timeOfDay: TimeOfDay.DYNAMIC_CYCLE,
      targetDistanceMeters: 2100,
      timeLimitSeconds: 68,
      trafficDensityMultiplier: 1.15,
      rewardCoins: 550,
    },
    {
      stageNumber: 7,
      title: 'Blizzard Pass',
      mapId: 'snow_road',
      weather: WeatherType.SNOW,
      timeOfDay: TimeOfDay.DAY,
      targetDistanceMeters: 2300,
      timeLimitSeconds: 72,
      trafficDensityMultiplier: 1.2,
      rewardCoins: 650,
    },
    {
      stageNumber: 8,
      title: 'Midnight Rush',
      mapId: 'night_highway',
      weather: WeatherType.SUNNY,
      timeOfDay: TimeOfDay.NIGHT,
      targetDistanceMeters: 2600,
      timeLimitSeconds: 74,
      trafficDensityMultiplier: 1.25,
      rewardCoins: 780,
    },
    {
      stageNumber: 9,
      title: 'Storm Surge',
      mapId: 'coastal_highway',
      weather: WeatherType.RAIN,
      timeOfDay: TimeOfDay.NIGHT,
      targetDistanceMeters: 2900,
      timeLimitSeconds: 78,
      trafficDensityMultiplier: 1.32,
      rewardCoins: 920,
    },
    {
      stageNumber: 10,
      title: 'Apex Finale',
      mapId: 'night_highway',
      weather: WeatherType.RAIN,
      timeOfDay: TimeOfDay.NIGHT,
      targetDistanceMeters: 3400,
      timeLimitSeconds: 84,
      trafficDensityMultiplier: 1.4,
      rewardCoins: 1250,
    },
  ] as CareerStage[],

  getStage(stageNumber: number): CareerStage {
    return this.stages.find((s) => s.stageNumber === stageNumber) ?? this.stages[0];
  },
};

export const CustomizationCatalog = {
  MAX_UPGRADE_LEVEL: 5,

  paints: [
    { id: 'stock', label: 'Factory Stock', primary: 'transparent', secondary: 'transparent', stripe: 'transparent', cost: 0 },
    { id: 'corsa_red', label: 'Corsa Rosso', primary: '#DC2626', secondary: '#0F172A', stripe: '#F8FAFC', cost: 160 },
    { id: 'electric_blue', label: 'Cobalt Surge', primary: '#2563EB', secondary: '#090D16', stripe: '#22D3EE', cost: 180 },
    { id: 'emerald_gt', label: 'British Emerald', primary: '#059669', secondary: '#111827', stripe: '#FACC15', cost: 200 },
    { id: 'solar_amber', label: 'Solar Flare', primary: '#F59E0B', secondary: '#18181B', stripe: '#0F172A', cost: 220 },
    { id: 'stealth_matte', label: 'Stealth Graphite', primary: '#334155', secondary: '#020617', stripe: '#FF3B30', cost: 250 },
    { id: 'arctic_pearl', label: 'Arctic Pearl', primary: '#F1F5F9', secondary: '#0F172A', stripe: '#2563EB', cost: 260 },
    { id: 'hyper_violet', label: 'Hyper Violet', primary: '#7C3AED', secondary: '#09090B', stripe: '#38BDF8', cost: 320 },
  ] as PaintFinish[],

  getPaint(id: string): PaintFinish {
    return this.paints.find((p) => p.id === id) ?? this.paints[0];
  },

  allowedSpoilersFor(car: RaceCar): SpoilerStyle[] {
    if (car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV) {
      return [SpoilerStyle.NONE, SpoilerStyle.LIP, SpoilerStyle.ROOF_RACK];
    }
    return [SpoilerStyle.NONE, SpoilerStyle.LIP, SpoilerStyle.GT_WING];
  },

  upgradeCost(type: UpgradeType, currentLevel: number): number {
    if (currentLevel >= this.MAX_UPGRADE_LEVEL) return 0;
    return UPGRADE_META[type].baseCost + currentLevel * 140;
  },

  optionKey(carId: string, category: string, itemId: string): string {
    return `${carId}:${category}:${itemId}`;
  },
};

interface MissionTemplate {
  id: string;
  title: string;
  description: string;
  metric: MissionMetric;
  target: number;
  rewardCoins: number;
}

const DAILY_POOL: MissionTemplate[] = [
  { id: 'd_dist_1500', title: 'Highway Sprint', description: 'Drive 1,500m across any mode', metric: MissionMetric.DISTANCE_METERS, target: 1500, rewardCoins: 140 },
  { id: 'd_coins_15', title: 'Gold Rush', description: 'Collect 15 track coins', metric: MissionMetric.COINS_COLLECTED, target: 15, rewardCoins: 130 },
  { id: 'd_nearmiss_6', title: 'Razor Edge', description: 'Perform 6 near-miss passes', metric: MissionMetric.NEAR_MISSES, target: 6, rewardCoins: 175 },
  { id: 'd_overtake_18', title: 'Lane Weaver', description: 'Overtake 18 traffic vehicles', metric: MissionMetric.OVERTAKES, target: 18, rewardCoins: 160 },
  { id: 'd_races_2', title: 'Track Regular', description: 'Finish 2 race runs', metric: MissionMetric.RACES_COMPLETED, target: 2, rewardCoins: 150 },
  { id: 'd_nitro_8', title: 'Boost Junkie', description: 'Use Nitro boost for 8 seconds', metric: MissionMetric.NITRO_SECONDS, target: 8, rewardCoins: 165 },
];

const WEEKLY_POOL: MissionTemplate[] = [
  { id: 'w_dist_12000', title: 'Endurance Tour', description: 'Drive 12,000m total this week', metric: MissionMetric.DISTANCE_METERS, target: 12000, rewardCoins: 550 },
  { id: 'w_nearmiss_35', title: 'Daredevil Driver', description: 'Execute 35 near-misses this week', metric: MissionMetric.NEAR_MISSES, target: 35, rewardCoins: 620 },
  { id: 'w_overtake_90', title: 'Highway King', description: 'Overtake 90 vehicles this week', metric: MissionMetric.OVERTAKES, target: 90, rewardCoins: 600 },
  { id: 'w_coins_80', title: 'Vault Collector', description: 'Collect 80 track coins this week', metric: MissionMetric.COINS_COLLECTED, target: 80, rewardCoins: 520 },
];

export const MissionsEngine = {
  DAILY_LOGIN_REWARDS: [100, 150, 225, 300, 400, 550, 800],

  currentEpochDay(nowMillis: number = Date.now()): number {
    const offsetMillis = -new Date(nowMillis).getTimezoneOffset() * 60_000;
    return Math.max(0, Math.floor((nowMillis + offsetMillis) / 86_400_000));
  },

  generateDailyMissions(epochDay: number): MissionProgressItem[] {
    const start = ((epochDay % DAILY_POOL.length) + DAILY_POOL.length) % DAILY_POOL.length;
    return [0, 1, 2].map((offset) => {
      const tpl = DAILY_POOL[(start + offset * 2) % DAILY_POOL.length];
      return {
        id: `${tpl.id}_${epochDay}`,
        title: tpl.title,
        description: tpl.description,
        metric: tpl.metric,
        target: tpl.target,
        progress: 0,
        rewardCoins: tpl.rewardCoins,
        isClaimed: false,
      };
    });
  },

  generateWeeklyChallenges(epochWeek: number): MissionProgressItem[] {
    const start = ((epochWeek % WEEKLY_POOL.length) + WEEKLY_POOL.length) % WEEKLY_POOL.length;
    return [0, 1, 2].map((offset) => {
      const tpl = WEEKLY_POOL[(start + offset) % WEEKLY_POOL.length];
      return {
        id: `${tpl.id}_${epochWeek}`,
        title: tpl.title,
        description: tpl.description,
        metric: tpl.metric,
        target: tpl.target,
        progress: 0,
        rewardCoins: tpl.rewardCoins,
        isClaimed: false,
      };
    });
  },

  defaultAchievements(): AchievementItem[] {
    return [
      { id: 'ach_first_run', title: 'Green Flag', description: 'Complete your first race run', target: 1, progress: 0, rewardCoins: 150, isUnlocked: false, isClaimed: false },
      { id: 'ach_speed_240', title: 'Velocity 240', description: 'Reach 240 KM/H in a race', target: 240, progress: 0, rewardCoins: 250, isUnlocked: false, isClaimed: false },
      { id: 'ach_dist_10k', title: 'Road Warrior', description: 'Accumulate 10,000m total distance', target: 10000, progress: 0, rewardCoins: 350, isUnlocked: false, isClaimed: false },
      { id: 'ach_nearmiss_30', title: 'Close Call Pro', description: 'Land 30 total near-misses', target: 30, progress: 0, rewardCoins: 400, isUnlocked: false, isClaimed: false },
      { id: 'ach_cars_5', title: 'Garage Builder', description: 'Unlock 5 cars in your garage', target: 5, progress: 0, rewardCoins: 350, isUnlocked: false, isClaimed: false },
      { id: 'ach_maps_4', title: 'Touring Pro', description: 'Unlock 4 highway tracks', target: 4, progress: 0, rewardCoins: 350, isUnlocked: false, isClaimed: false },
      { id: 'ach_career_5', title: 'Stage Contender', description: 'Complete Career Stage 5', target: 5, progress: 0, rewardCoins: 500, isUnlocked: false, isClaimed: false },
      { id: 'ach_tuner_max', title: 'Master Tuner', description: 'Max out any performance upgrade (Lv.5)', target: 5, progress: 0, rewardCoins: 450, isUnlocked: false, isClaimed: false },
    ];
  },

  mergeDefaultAchievements(existing: AchievementItem[]): AchievementItem[] {
    const byId = new Map(existing.map((a) => [a.id, a]));
    return this.defaultAchievements().map((template) => {
      const saved = byId.get(template.id);
      if (!saved) return template;
      const progress = Math.max(0, saved.progress);
      return {
        ...template,
        progress,
        isUnlocked: saved.isUnlocked || progress >= template.target,
        isClaimed: saved.isClaimed,
      };
    });
  },

  syncDateState(state: GameUiState, todayEpochDay: number): GameUiState {
    if (todayEpochDay < 0) return state;
    const effectiveWeek = Math.floor(todayEpochDay / 7);
    const nextDaily =
      state.dailyMissions.length === 0 || todayEpochDay > state.lastMissionEpochDay
        ? this.generateDailyMissions(todayEpochDay)
        : state.dailyMissions;
    const nextDailyDay =
      todayEpochDay > state.lastMissionEpochDay ? todayEpochDay : state.lastMissionEpochDay;

    const nextWeekly =
      state.weeklyChallenges.length === 0 || effectiveWeek > state.lastChallengeEpochWeek
        ? this.generateWeeklyChallenges(effectiveWeek)
        : state.weeklyChallenges;
    const nextWeeklyWeek =
      effectiveWeek > state.lastChallengeEpochWeek ? effectiveWeek : state.lastChallengeEpochWeek;

    const nextAchievements = this.mergeDefaultAchievements(state.achievements);

    return {
      ...state,
      lastMissionEpochDay: nextDailyDay,
      lastChallengeEpochWeek: nextWeeklyWeek,
      dailyMissions: nextDaily,
      weeklyChallenges: nextWeekly,
      achievements: nextAchievements,
    };
  },

  claimDailyLogin(state: GameUiState, todayEpochDay: number): GameUiState {
    const login = state.dailyLoginState;
    if (!canClaimDailyLoginToday(login, todayEpochDay)) return state;
    const claimedDay = nextDailyLoginDayIndex(login, todayEpochDay);
    const idx = Math.max(0, Math.min(this.DAILY_LOGIN_REWARDS.length - 1, claimedDay - 1));
    const reward = this.DAILY_LOGIN_REWARDS[idx];
    return {
      ...state,
      coins: Math.max(0, state.coins + reward),
      totalCoinsEarnedAllTime: state.totalCoinsEarnedAllTime + reward,
      dailyLoginState: {
        lastClaimEpochDay: todayEpochDay,
        streakDay: claimedDay,
      },
      newlyCompletedNotifications: [`Daily Reward Day ${claimedDay}: +${reward} Coins!`],
    };
  },

  claimMission(state: GameUiState, missionId: string, isWeekly: boolean): GameUiState {
    const list = isWeekly ? state.weeklyChallenges : state.dailyMissions;
    let reward = 0;
    let changed = false;
    const updatedList = list.map((item) => {
      if (item.id === missionId && canClaimMission(item)) {
        reward = item.rewardCoins;
        changed = true;
        return { ...item, isClaimed: true };
      }
      return item;
    });
    if (!changed) return state;
    return {
      ...state,
      coins: Math.max(0, state.coins + reward),
      totalCoinsEarnedAllTime: state.totalCoinsEarnedAllTime + reward,
      ...(isWeekly ? { weeklyChallenges: updatedList } : { dailyMissions: updatedList }),
    };
  },

  claimAchievement(state: GameUiState, achievementId: string): GameUiState {
    let reward = 0;
    let changed = false;
    const updated = state.achievements.map((item) => {
      if (item.id === achievementId && canClaimAchievement(item)) {
        reward = item.rewardCoins;
        changed = true;
        return { ...item, isClaimed: true };
      }
      return item;
    });
    if (!changed) return state;
    return {
      ...state,
      coins: Math.max(0, state.coins + reward),
      totalCoinsEarnedAllTime: state.totalCoinsEarnedAllTime + reward,
      achievements: updated,
    };
  },

  applyProgressUpdates(
    state: GameUiState,
    distanceMeters: number,
    coinsEarned: number,
    nearMisses: number,
    overtakes: number,
    nitroSeconds: number,
    maxSpeedKmh: number,
    todayEpochDay: number
  ): GameUiState {
    const synced = this.syncDateState(state, todayEpochDay);
    const notifications: string[] = [];

    const updateMissionList = (items: MissionProgressItem[], prefix: string): MissionProgressItem[] => {
      return items.map((item) => {
        if (isMissionCompleted(item)) return item;
        let delta = 0;
        switch (item.metric) {
          case MissionMetric.DISTANCE_METERS:
            delta = Math.max(0, distanceMeters);
            break;
          case MissionMetric.COINS_COLLECTED:
            delta = Math.max(0, coinsEarned);
            break;
          case MissionMetric.NEAR_MISSES:
            delta = Math.max(0, nearMisses);
            break;
          case MissionMetric.OVERTAKES:
            delta = Math.max(0, overtakes);
            break;
          case MissionMetric.RACES_COMPLETED:
            delta = 1;
            break;
          case MissionMetric.NITRO_SECONDS:
            delta = Math.max(0, nitroSeconds);
            break;
        }
        const nextProgress = Math.min(item.target, item.progress + delta);
        const updated = { ...item, progress: nextProgress };
        if (!isMissionCompleted(item) && isMissionCompleted(updated)) {
          notifications.push(`${prefix} Complete: ${item.title} (+${item.rewardCoins}c)`);
        }
        return updated;
      });
    };

    const updatedDaily = updateMissionList(synced.dailyMissions, 'Mission');
    const updatedWeekly = updateMissionList(synced.weeklyChallenges, 'Challenge');

    const nextTotalRaces = synced.totalRacesPlayed;
    const nextTotalDist = Math.max(0, Math.trunc(synced.totalDistanceMeters));
    const nextTotalNearMisses = synced.totalNearMisses;
    const nextMaxSpeed = Math.max(synced.maxSpeedReachedKmh, maxSpeedKmh);
    const customValues = Object.values(synced.carCustomizations);
    const maxUpgradeLevel = customValues.reduce(
      (max, c) => Math.max(max, c.engineLevel, c.brakeLevel, c.handlingLevel, c.nitroLevel),
      0
    );

    const updatedAchievements = synced.achievements.map((ach) => {
      let rawProgress = ach.progress;
      switch (ach.id) {
        case 'ach_first_run':
          rawProgress = nextTotalRaces;
          break;
        case 'ach_speed_240':
          rawProgress = nextMaxSpeed;
          break;
        case 'ach_dist_10k':
          rawProgress = nextTotalDist;
          break;
        case 'ach_nearmiss_30':
          rawProgress = nextTotalNearMisses;
          break;
        case 'ach_cars_5':
          rawProgress = synced.unlockedCarIds.length;
          break;
        case 'ach_maps_4':
          rawProgress = synced.unlockedMapIds.length;
          break;
        case 'ach_career_5':
          rawProgress = synced.highestCareerStageCompleted;
          break;
        case 'ach_tuner_max':
          rawProgress = maxUpgradeLevel;
          break;
      }
      const nextProg = Math.min(ach.target, Math.max(ach.progress, rawProgress));
      const nowUnlocked = ach.isUnlocked || nextProg >= ach.target;
      if (!ach.isUnlocked && nowUnlocked) {
        notifications.push(`Achievement Unlocked: ${ach.title} (+${ach.rewardCoins}c)`);
      }
      return { ...ach, progress: nextProg, isUnlocked: nowUnlocked };
    });

    return {
      ...synced,
      dailyMissions: updatedDaily,
      weeklyChallenges: updatedWeekly,
      achievements: updatedAchievements,
      newlyCompletedNotifications: notifications,
    };
  },

  evaluateCollectionAchievements(state: GameUiState): GameUiState {
    const customValues = Object.values(state.carCustomizations);
    const maxUpgradeLevel = customValues.reduce(
      (max, c) => Math.max(max, c.engineLevel, c.brakeLevel, c.handlingLevel, c.nitroLevel),
      0
    );
    const notifications: string[] = [];
    const updated = this.mergeDefaultAchievements(state.achievements).map((ach) => {
      let raw = ach.progress;
      switch (ach.id) {
        case 'ach_cars_5':
          raw = state.unlockedCarIds.length;
          break;
        case 'ach_maps_4':
          raw = state.unlockedMapIds.length;
          break;
        case 'ach_tuner_max':
          raw = maxUpgradeLevel;
          break;
      }
      const nextProg = Math.min(ach.target, Math.max(ach.progress, raw));
      const unlocked = ach.isUnlocked || nextProg >= ach.target;
      if (!ach.isUnlocked && unlocked) {
        notifications.push(`Achievement Unlocked: ${ach.title} (+${ach.rewardCoins}c)`);
      }
      return { ...ach, progress: nextProg, isUnlocked: unlocked };
    });

    return {
      ...state,
      achievements: updated,
      newlyCompletedNotifications:
        notifications.length === 0 ? state.newlyCompletedNotifications : notifications,
    };
  },
};
