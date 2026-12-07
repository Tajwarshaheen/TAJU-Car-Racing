import {
  CarBodyStyle,
  CarCustomization,
  GameMap,
  GameMode,
  GameUiState,
  MapDifficulty,
  NeonColor,
  RaceCar,
  RaceOutcome,
  RimStyle,
  SceneryTheme,
  SPOILER_META,
  SpoilerStyle,
  UpgradeType,
  WindowTint,
  WINDOW_TINT_META,
  RIM_META,
  NEON_META,
  defaultCarCustomization,
} from '../types/racing';
import {
  CareerCatalog,
  CustomizationCatalog,
  MissionsEngine,
  WeatherCatalog,
} from './progression';

export const MapCatalog = {
  maps: [
    {
      id: 'city_highway',
      name: 'City Highway',
      subtitle: 'Modern city skyline, streetlights & express lanes',
      difficulty: MapDifficulty.EASY,
      sceneryTheme: SceneryTheme.CITY_SKYLINE,
      isNight: false,
      roadCurvatureStrength: 0.22,
      skyTop: '#0A1D47',
      skyMid: '#1D4ED8',
      skyHorizon: '#BAE6FD',
      sunOrMoonColor: '#FFF7D6',
      mountainBackColor: '#1E3A5F',
      mountainFrontColor: '#111827',
      terrainLightColor: '#1E293B',
      terrainDarkColor: '#141B26',
      shoulderColor: '#334155',
      roadTopColor: '#262B36',
      roadBottomColor: '#13161D',
      edgeLineColor: '#FACC15',
      guardrailColor: '#94A3B8',
      unlockCost: 0,
      defaultUnlocked: true,
    },
    {
      id: 'desert_highway',
      name: 'Desert Highway',
      subtitle: 'Golden sand dunes, red canyons & dusty straights',
      difficulty: MapDifficulty.EASY,
      sceneryTheme: SceneryTheme.DESERT_DUNES,
      isNight: false,
      roadCurvatureStrength: 0.38,
      skyTop: '#7C2D12',
      skyMid: '#EA580C',
      skyHorizon: '#FDE68A',
      sunOrMoonColor: '#FFEDD5',
      mountainBackColor: '#9A3412',
      mountainFrontColor: '#78350F',
      terrainLightColor: '#D97706',
      terrainDarkColor: '#B45309',
      shoulderColor: '#92400E',
      roadTopColor: '#362F2B',
      roadBottomColor: '#1F1B18',
      edgeLineColor: '#FDE047',
      guardrailColor: '#D6D3D1',
      unlockCost: 350,
      defaultUnlocked: false,
    },
    {
      id: 'mountain_road',
      name: 'Mountain Road',
      subtitle: 'Alpine cliffs, elevated bridges & sweeping bends',
      difficulty: MapDifficulty.MEDIUM,
      sceneryTheme: SceneryTheme.MOUNTAIN_CLIFFS,
      isNight: false,
      roadCurvatureStrength: 0.82,
      skyTop: '#0F172A',
      skyMid: '#334155',
      skyHorizon: '#CBD5E1',
      sunOrMoonColor: '#F1F5F9',
      mountainBackColor: '#334155',
      mountainFrontColor: '#1E293B',
      terrainLightColor: '#3F4E4F',
      terrainDarkColor: '#2C3639',
      shoulderColor: '#475569',
      roadTopColor: '#272C35',
      roadBottomColor: '#161920',
      edgeLineColor: '#F59E0B',
      guardrailColor: '#CBD5E1',
      unlockCost: 600,
      defaultUnlocked: false,
    },
    {
      id: 'forest_road',
      name: 'Forest Road',
      subtitle: 'Dense timberland, emerald shade & winding tarmac',
      difficulty: MapDifficulty.MEDIUM,
      sceneryTheme: SceneryTheme.FOREST_WOODS,
      isNight: false,
      roadCurvatureStrength: 0.65,
      skyTop: '#064E3B',
      skyMid: '#0F766E',
      skyHorizon: '#A7F3D0',
      sunOrMoonColor: '#FEF3C7',
      mountainBackColor: '#065F46',
      mountainFrontColor: '#022C22',
      terrainLightColor: '#1A4D2E',
      terrainDarkColor: '#11351F',
      shoulderColor: '#2F3E34',
      roadTopColor: '#222A27',
      roadBottomColor: '#111614',
      edgeLineColor: '#FACC15',
      guardrailColor: '#A16207',
      unlockCost: 850,
      defaultUnlocked: false,
    },
    {
      id: 'coastal_highway',
      name: 'Coastal Highway',
      subtitle: 'Ocean horizon, coastal palms & sunlit sea bridges',
      difficulty: MapDifficulty.HARD,
      sceneryTheme: SceneryTheme.COASTAL_OCEAN,
      isNight: false,
      roadCurvatureStrength: 0.5,
      skyTop: '#0369A1',
      skyMid: '#0EA5E9',
      skyHorizon: '#E0F2FE',
      sunOrMoonColor: '#FFFBEB',
      mountainBackColor: '#0284C7',
      mountainFrontColor: '#0E7490',
      terrainLightColor: '#0284C7',
      terrainDarkColor: '#0369A1',
      shoulderColor: '#D6B98C',
      roadTopColor: '#2B323C',
      roadBottomColor: '#181D24',
      edgeLineColor: '#FDE047',
      guardrailColor: '#E2E8F0',
      unlockCost: 1100,
      defaultUnlocked: false,
    },
    {
      id: 'snow_road',
      name: 'Snow Road',
      subtitle: 'Frozen alpine peaks, snow-laden pines & crisp air',
      difficulty: MapDifficulty.HARD,
      sceneryTheme: SceneryTheme.SNOW_ALPINE,
      isNight: false,
      roadCurvatureStrength: 0.7,
      skyTop: '#1E3A8A',
      skyMid: '#64748B',
      skyHorizon: '#E2E8F0',
      sunOrMoonColor: '#FFFFFF',
      mountainBackColor: '#94A3B8',
      mountainFrontColor: '#CBD5E1',
      terrainLightColor: '#E2E8F0',
      terrainDarkColor: '#CBD5E1',
      shoulderColor: '#94A3B8',
      roadTopColor: '#334155',
      roadBottomColor: '#1E293B',
      edgeLineColor: '#38BDF8',
      guardrailColor: '#F8FAFC',
      unlockCost: 1400,
      defaultUnlocked: false,
    },
    {
      id: 'night_highway',
      name: 'Night Highway',
      subtitle: 'Midnight skyline, lit road markings & glowing lamps',
      difficulty: MapDifficulty.EXTREME,
      sceneryTheme: SceneryTheme.NIGHT_METROPOLIS,
      isNight: true,
      roadCurvatureStrength: 0.56,
      skyTop: '#02040A',
      skyMid: '#090D1C',
      skyHorizon: '#1E1B4B',
      sunOrMoonColor: '#E2E8F0',
      mountainBackColor: '#0F172A',
      mountainFrontColor: '#05070E',
      terrainLightColor: '#0C101B',
      terrainDarkColor: '#070A12',
      shoulderColor: '#1E293B',
      roadTopColor: '#151926',
      roadBottomColor: '#090B12',
      edgeLineColor: '#22D3EE',
      guardrailColor: '#64748B',
      unlockCost: 1750,
      defaultUnlocked: false,
    },
  ] as GameMap[],

  getById(id: string): GameMap {
    return this.maps.find((m) => m.id === id) ?? this.maps[0];
  },
};

export const CarCatalog = {
  cars: [
    {
      id: 'taju_redline',
      name: 'TAJU GT-R Redline',
      category: 'Sports',
      bodyStyle: CarBodyStyle.SPORT_COUPE,
      topSpeedStat: 0.72,
      accelerationStat: 0.7,
      brakingStat: 0.72,
      handlingStat: 0.76,
      nitroStat: 0.68,
      unlockCost: 0,
      defaultUnlocked: true,
      primaryColor: '#D91E18',
      secondaryColor: '#1A1E28',
      stripeColor: '#F8FAFC',
      spoilerStyle: SpoilerStyle.LIP,
      quadExhaust: false,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_stealth',
      name: 'TAJU Stealth V8',
      category: 'Muscle',
      bodyStyle: CarBodyStyle.MUSCLE_CAR,
      topSpeedStat: 0.75,
      accelerationStat: 0.74,
      brakingStat: 0.65,
      handlingStat: 0.68,
      nitroStat: 0.74,
      unlockCost: 0,
      defaultUnlocked: true,
      primaryColor: '#1E293B',
      secondaryColor: '#0F172A',
      stripeColor: '#FF3B30',
      spoilerStyle: SpoilerStyle.LIP,
      quadExhaust: true,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_ranger_suv',
      name: 'TAJU Trailblazer X',
      category: 'SUV',
      bodyStyle: CarBodyStyle.PERFORMANCE_SUV,
      topSpeedStat: 0.64,
      accelerationStat: 0.68,
      brakingStat: 0.78,
      handlingStat: 0.74,
      nitroStat: 0.7,
      unlockCost: 0,
      defaultUnlocked: true,
      primaryColor: '#15803D',
      secondaryColor: '#1F2937',
      stripeColor: '#FACC15',
      spoilerStyle: SpoilerStyle.ROOF_RACK,
      quadExhaust: false,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_cobalt_rs',
      name: 'TAJU Cobalt RS',
      category: 'Sports',
      bodyStyle: CarBodyStyle.SPORT_COUPE,
      topSpeedStat: 0.76,
      accelerationStat: 0.75,
      brakingStat: 0.75,
      handlingStat: 0.8,
      nitroStat: 0.72,
      unlockCost: 450,
      defaultUnlocked: false,
      primaryColor: '#2563EB',
      secondaryColor: '#0F172A',
      stripeColor: '#38BDF8',
      spoilerStyle: SpoilerStyle.LIP,
      quadExhaust: false,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_iron_bull',
      name: 'TAJU Iron Bull 427',
      category: 'Muscle',
      bodyStyle: CarBodyStyle.MUSCLE_CAR,
      topSpeedStat: 0.8,
      accelerationStat: 0.82,
      brakingStat: 0.66,
      handlingStat: 0.66,
      nitroStat: 0.8,
      unlockCost: 650,
      defaultUnlocked: false,
      primaryColor: '#EA580C',
      secondaryColor: '#18181B',
      stripeColor: '#111827',
      spoilerStyle: SpoilerStyle.LIP,
      quadExhaust: true,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_atlas_4x4',
      name: 'TAJU Atlas Storm',
      category: 'SUV',
      bodyStyle: CarBodyStyle.PERFORMANCE_SUV,
      topSpeedStat: 0.72,
      accelerationStat: 0.76,
      brakingStat: 0.82,
      handlingStat: 0.77,
      nitroStat: 0.75,
      unlockCost: 800,
      defaultUnlocked: false,
      primaryColor: '#475569',
      secondaryColor: '#0F172A',
      stripeColor: '#F97316',
      spoilerStyle: SpoilerStyle.ROOF_RACK,
      quadExhaust: false,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_zephyr_s',
      name: 'TAJU Zephyr Drift',
      category: 'Sports',
      bodyStyle: CarBodyStyle.SPORT_COUPE,
      topSpeedStat: 0.8,
      accelerationStat: 0.79,
      brakingStat: 0.78,
      handlingStat: 0.88,
      nitroStat: 0.76,
      unlockCost: 1050,
      defaultUnlocked: false,
      primaryColor: '#0D9488',
      secondaryColor: '#0F172A',
      stripeColor: '#ECFEFF',
      spoilerStyle: SpoilerStyle.GT_WING,
      quadExhaust: false,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_apex',
      name: 'TAJU Apex Proto',
      category: 'Racing',
      bodyStyle: CarBodyStyle.RACE_GT,
      topSpeedStat: 0.85,
      accelerationStat: 0.83,
      brakingStat: 0.84,
      handlingStat: 0.86,
      nitroStat: 0.82,
      unlockCost: 1500,
      defaultUnlocked: false,
      primaryColor: '#F59E0B',
      secondaryColor: '#18181B',
      stripeColor: '#0F172A',
      spoilerStyle: SpoilerStyle.GT_WING,
      quadExhaust: true,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_viper_gt',
      name: 'TAJU Crimson Venom',
      category: 'Supercar',
      bodyStyle: CarBodyStyle.SUPERCAR,
      topSpeedStat: 0.88,
      accelerationStat: 0.86,
      brakingStat: 0.82,
      handlingStat: 0.84,
      nitroStat: 0.84,
      unlockCost: 1850,
      defaultUnlocked: false,
      primaryColor: '#B91C1C',
      secondaryColor: '#090D16',
      stripeColor: '#FACC15',
      spoilerStyle: SpoilerStyle.GT_WING,
      quadExhaust: true,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_phantom_hemi',
      name: 'TAJU Nightwing SS',
      category: 'Muscle',
      bodyStyle: CarBodyStyle.MUSCLE_CAR,
      topSpeedStat: 0.86,
      accelerationStat: 0.9,
      brakingStat: 0.74,
      handlingStat: 0.74,
      nitroStat: 0.88,
      unlockCost: 2100,
      defaultUnlocked: false,
      primaryColor: '#6D28D9',
      secondaryColor: '#09090B',
      stripeColor: '#C4B5FD',
      spoilerStyle: SpoilerStyle.LIP,
      quadExhaust: true,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_lm_track',
      name: 'TAJU Circuit LM3',
      category: 'Racing',
      bodyStyle: CarBodyStyle.RACE_GT,
      topSpeedStat: 0.9,
      accelerationStat: 0.87,
      brakingStat: 0.92,
      handlingStat: 0.91,
      nitroStat: 0.85,
      unlockCost: 2500,
      defaultUnlocked: false,
      primaryColor: '#F8FAFC',
      secondaryColor: '#0F172A',
      stripeColor: '#E11D48',
      spoilerStyle: SpoilerStyle.GT_WING,
      quadExhaust: true,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_solar_spyder',
      name: 'TAJU Solar Evo',
      category: 'Supercar',
      bodyStyle: CarBodyStyle.SUPERCAR,
      topSpeedStat: 0.92,
      accelerationStat: 0.91,
      brakingStat: 0.86,
      handlingStat: 0.89,
      nitroStat: 0.88,
      unlockCost: 2900,
      defaultUnlocked: false,
      primaryColor: '#84CC16',
      secondaryColor: '#111827',
      stripeColor: '#111827',
      spoilerStyle: SpoilerStyle.GT_WING,
      quadExhaust: true,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_monza_gt',
      name: 'TAJU Endurance R1',
      category: 'Racing',
      bodyStyle: CarBodyStyle.RACE_GT,
      topSpeedStat: 0.94,
      accelerationStat: 0.9,
      brakingStat: 0.93,
      handlingStat: 0.94,
      nitroStat: 0.9,
      unlockCost: 3400,
      defaultUnlocked: false,
      primaryColor: '#0284C7',
      secondaryColor: '#090D16',
      stripeColor: '#FACC15',
      spoilerStyle: SpoilerStyle.GT_WING,
      quadExhaust: true,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_obsidian_x',
      name: 'TAJU Obsidian X9',
      category: 'Premium',
      bodyStyle: CarBodyStyle.HYPER_PROTO,
      topSpeedStat: 0.96,
      accelerationStat: 0.95,
      brakingStat: 0.91,
      handlingStat: 0.92,
      nitroStat: 0.95,
      unlockCost: 4200,
      defaultUnlocked: false,
      primaryColor: '#0F172A',
      secondaryColor: '#020617',
      stripeColor: '#22D3EE',
      spoilerStyle: SpoilerStyle.GT_WING,
      quadExhaust: true,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
    {
      id: 'taju_valkyrie_zero',
      name: 'TAJU Hyperion Zero',
      category: 'Premium',
      bodyStyle: CarBodyStyle.HYPER_PROTO,
      topSpeedStat: 0.98,
      accelerationStat: 0.97,
      brakingStat: 0.95,
      handlingStat: 0.96,
      nitroStat: 0.98,
      unlockCost: 5200,
      defaultUnlocked: false,
      primaryColor: '#EC4899',
      secondaryColor: '#090D16',
      stripeColor: '#38BDF8',
      spoilerStyle: SpoilerStyle.GT_WING,
      quadExhaust: true,
      rimStyle: RimStyle.STOCK,
      neonColor: NeonColor.NONE,
      windowTint: WindowTint.CLEAR,
    },
  ] as RaceCar[],

  categories: ['All', 'Sports', 'Muscle', 'SUV', 'Supercar', 'Racing', 'Premium'],

  getById(id: string): RaceCar {
    return this.cars.find((c) => c.id === id) ?? this.cars[0];
  },

  applyCustomization(car: RaceCar, customization: CarCustomization | undefined): RaceCar {
    if (!customization) return car;
    const paint = CustomizationCatalog.getPaint(customization.paintId);
    const hasCustomPaint = customization.paintId !== 'stock' && paint.id !== 'stock';
    const allowedSpoilers = CustomizationCatalog.allowedSpoilersFor(car);
    const resolvedSpoiler =
      customization.spoilerOverride && allowedSpoilers.includes(customization.spoilerOverride)
        ? customization.spoilerOverride
        : car.spoilerStyle;
    const clamp01 = (v: number) => Math.max(0, Math.min(1, v));
    return {
      ...car,
      topSpeedStat: clamp01(car.topSpeedStat + customization.engineLevel * 0.025),
      accelerationStat: clamp01(car.accelerationStat + customization.engineLevel * 0.03),
      brakingStat: clamp01(car.brakingStat + customization.brakeLevel * 0.032),
      handlingStat: clamp01(car.handlingStat + customization.handlingLevel * 0.032),
      nitroStat: clamp01(car.nitroStat + customization.nitroLevel * 0.032),
      primaryColor: hasCustomPaint ? paint.primary : car.primaryColor,
      secondaryColor: hasCustomPaint ? paint.secondary : car.secondaryColor,
      stripeColor: hasCustomPaint ? paint.stripe : car.stripeColor,
      spoilerStyle: resolvedSpoiler,
      rimStyle: customization.rimStyle,
      neonColor: customization.neonColor,
      windowTint: customization.windowTint,
    };
  },

  getCustomizedCar(state: GameUiState, carId: string = state.selectedCarId): RaceCar {
    const base = this.getById(carId);
    return this.applyCustomization(base, state.carCustomizations[carId]);
  },
};

export const RacingStateActions = {
  selectCar(state: GameUiState, carId: string): GameUiState {
    if (!state.unlockedCarIds.includes(carId)) return state;
    if (state.selectedCarId === carId) return state;
    return { ...state, selectedCarId: carId };
  },

  purchaseCar(state: GameUiState, carId: string): GameUiState {
    if (state.unlockedCarIds.includes(carId)) {
      return { ...state, selectedCarId: carId };
    }
    const car = CarCatalog.cars.find((c) => c.id === carId);
    if (!car) return state;
    if (car.unlockCost <= 0) {
      const next: GameUiState = {
        ...state,
        unlockedCarIds: [...state.unlockedCarIds, carId],
        selectedCarId: carId,
      };
      return MissionsEngine.evaluateCollectionAchievements(next);
    }
    if (state.coins < car.unlockCost) return state;
    const next: GameUiState = {
      ...state,
      coins: Math.max(0, state.coins - car.unlockCost),
      unlockedCarIds: [...state.unlockedCarIds, carId],
      selectedCarId: carId,
    };
    return MissionsEngine.evaluateCollectionAchievements(next);
  },

  selectMap(state: GameUiState, mapId: string): GameUiState {
    if (!state.unlockedMapIds.includes(mapId)) return state;
    const map = MapCatalog.getById(mapId);
    const safeWeather = WeatherCatalog.resolveCompatibleWeather(map, state.selectedWeather);
    const safeTime = WeatherCatalog.resolveCompatibleTime(map, state.selectedTimeOfDay);
    return {
      ...state,
      selectedMapId: mapId,
      selectedWeather: safeWeather,
      selectedTimeOfDay: safeTime,
    };
  },

  purchaseMap(state: GameUiState, mapId: string): GameUiState {
    if (state.unlockedMapIds.includes(mapId)) {
      return this.selectMap(state, mapId);
    }
    const map = MapCatalog.maps.find((m) => m.id === mapId);
    if (!map) return state;
    let next: GameUiState;
    if (map.unlockCost <= 0) {
      next = this.selectMap(
        { ...state, unlockedMapIds: [...state.unlockedMapIds, mapId] },
        mapId
      );
    } else {
      if (state.coins < map.unlockCost) return state;
      next = this.selectMap(
        {
          ...state,
          coins: Math.max(0, state.coins - map.unlockCost),
          unlockedMapIds: [...state.unlockedMapIds, mapId],
        },
        mapId
      );
    }
    return MissionsEngine.evaluateCollectionAchievements(next);
  },

  purchaseOrSelectPaint(state: GameUiState, carId: string, paintId: string): GameUiState {
    if (!state.unlockedCarIds.includes(carId)) return state;
    const paint = CustomizationCatalog.getPaint(paintId);
    const current = state.carCustomizations[carId] ?? defaultCarCustomization();
    const key = CustomizationCatalog.optionKey(carId, 'paint', paint.id);
    const alreadyOwned = paint.cost === 0 || state.purchasedCustomizationKeys.includes(key);
    if (alreadyOwned) {
      if (current.paintId === paint.id) return state;
      return {
        ...state,
        carCustomizations: { ...state.carCustomizations, [carId]: { ...current, paintId: paint.id } },
      };
    }
    if (state.coins < paint.cost) return state;
    return {
      ...state,
      coins: Math.max(0, state.coins - paint.cost),
      purchasedCustomizationKeys: [...state.purchasedCustomizationKeys, key],
      carCustomizations: { ...state.carCustomizations, [carId]: { ...current, paintId: paint.id } },
    };
  },

  purchaseOrSelectRim(state: GameUiState, carId: string, rim: RimStyle): GameUiState {
    if (!state.unlockedCarIds.includes(carId)) return state;
    const current = state.carCustomizations[carId] ?? defaultCarCustomization();
    const key = CustomizationCatalog.optionKey(carId, 'rim', rim);
    const cost = RIM_META[rim].cost;
    const alreadyOwned = cost === 0 || state.purchasedCustomizationKeys.includes(key);
    if (alreadyOwned) {
      if (current.rimStyle === rim) return state;
      return {
        ...state,
        carCustomizations: { ...state.carCustomizations, [carId]: { ...current, rimStyle: rim } },
      };
    }
    if (state.coins < cost) return state;
    return {
      ...state,
      coins: Math.max(0, state.coins - cost),
      purchasedCustomizationKeys: [...state.purchasedCustomizationKeys, key],
      carCustomizations: { ...state.carCustomizations, [carId]: { ...current, rimStyle: rim } },
    };
  },

  purchaseOrSelectSpoiler(state: GameUiState, carId: string, spoiler: SpoilerStyle): GameUiState {
    if (!state.unlockedCarIds.includes(carId)) return state;
    const baseCar = CarCatalog.getById(carId);
    if (!CustomizationCatalog.allowedSpoilersFor(baseCar).includes(spoiler)) return state;
    const current = state.carCustomizations[carId] ?? defaultCarCustomization();
    const key = CustomizationCatalog.optionKey(carId, 'spoiler', spoiler);
    const cost = SPOILER_META[spoiler].cost;
    const alreadyOwned =
      spoiler === baseCar.spoilerStyle || state.purchasedCustomizationKeys.includes(key);
    if (alreadyOwned) {
      if (current.spoilerOverride === spoiler) return state;
      return {
        ...state,
        carCustomizations: {
          ...state.carCustomizations,
          [carId]: { ...current, spoilerOverride: spoiler },
        },
      };
    }
    if (state.coins < cost) return state;
    return {
      ...state,
      coins: Math.max(0, state.coins - cost),
      purchasedCustomizationKeys: [...state.purchasedCustomizationKeys, key],
      carCustomizations: {
        ...state.carCustomizations,
        [carId]: { ...current, spoilerOverride: spoiler },
      },
    };
  },

  purchaseOrSelectNeon(state: GameUiState, carId: string, neon: NeonColor): GameUiState {
    if (!state.unlockedCarIds.includes(carId)) return state;
    const current = state.carCustomizations[carId] ?? defaultCarCustomization();
    const key = CustomizationCatalog.optionKey(carId, 'neon', neon);
    const cost = NEON_META[neon].cost;
    const alreadyOwned = cost === 0 || state.purchasedCustomizationKeys.includes(key);
    if (alreadyOwned) {
      if (current.neonColor === neon) return state;
      return {
        ...state,
        carCustomizations: { ...state.carCustomizations, [carId]: { ...current, neonColor: neon } },
      };
    }
    if (state.coins < cost) return state;
    return {
      ...state,
      coins: Math.max(0, state.coins - cost),
      purchasedCustomizationKeys: [...state.purchasedCustomizationKeys, key],
      carCustomizations: { ...state.carCustomizations, [carId]: { ...current, neonColor: neon } },
    };
  },

  purchaseOrSelectWindowTint(state: GameUiState, carId: string, tint: WindowTint): GameUiState {
    if (!state.unlockedCarIds.includes(carId)) return state;
    const current = state.carCustomizations[carId] ?? defaultCarCustomization();
    const key = CustomizationCatalog.optionKey(carId, 'tint', tint);
    const cost = WINDOW_TINT_META[tint].cost;
    const alreadyOwned = cost === 0 || state.purchasedCustomizationKeys.includes(key);
    if (alreadyOwned) {
      if (current.windowTint === tint) return state;
      return {
        ...state,
        carCustomizations: { ...state.carCustomizations, [carId]: { ...current, windowTint: tint } },
      };
    }
    if (state.coins < cost) return state;
    return {
      ...state,
      coins: Math.max(0, state.coins - cost),
      purchasedCustomizationKeys: [...state.purchasedCustomizationKeys, key],
      carCustomizations: { ...state.carCustomizations, [carId]: { ...current, windowTint: tint } },
    };
  },

  purchaseCarUpgrade(state: GameUiState, carId: string, upgradeType: UpgradeType): GameUiState {
    if (!state.unlockedCarIds.includes(carId)) return state;
    const current = state.carCustomizations[carId] ?? defaultCarCustomization();
    const level =
      upgradeType === UpgradeType.ENGINE
        ? current.engineLevel
        : upgradeType === UpgradeType.BRAKES
          ? current.brakeLevel
          : upgradeType === UpgradeType.HANDLING
            ? current.handlingLevel
            : current.nitroLevel;
    if (level >= CustomizationCatalog.MAX_UPGRADE_LEVEL) return state;
    const cost = CustomizationCatalog.upgradeCost(upgradeType, level);
    if (state.coins < cost) return state;

    const updatedCustom: CarCustomization = {
      ...current,
      ...(upgradeType === UpgradeType.ENGINE ? { engineLevel: level + 1 } : {}),
      ...(upgradeType === UpgradeType.BRAKES ? { brakeLevel: level + 1 } : {}),
      ...(upgradeType === UpgradeType.HANDLING ? { handlingLevel: level + 1 } : {}),
      ...(upgradeType === UpgradeType.NITRO ? { nitroLevel: level + 1 } : {}),
    };

    const next: GameUiState = {
      ...state,
      coins: Math.max(0, state.coins - cost),
      carCustomizations: { ...state.carCustomizations, [carId]: updatedCustom },
    };
    return MissionsEngine.evaluateCollectionAchievements(next);
  },

  applyRaceResult(params: {
    state: GameUiState;
    score: number;
    coinsEarned: number;
    distanceMeters: number;
    mapId: string;
    mode?: GameMode;
    outcome?: RaceOutcome;
    overtakes?: number;
    nearMisses?: number;
    maxSpeedKmh?: number;
    targetMeters?: number;
    modeBonusCoins?: number;
    nitroSeconds?: number;
    careerStageCompleted?: number | null;
    todayEpochDay?: number;
  }): GameUiState {
    const {
      state,
      score,
      coinsEarned,
      distanceMeters,
      mapId,
      mode = state.selectedMode,
      outcome = RaceOutcome.CRASHED,
      overtakes = 0,
      nearMisses = 0,
      maxSpeedKmh = 0,
      targetMeters = 0,
      modeBonusCoins = 0,
      nitroSeconds = 0,
      careerStageCompleted = null,
      todayEpochDay = MissionsEngine.currentEpochDay(),
    } = params;

    const totalRunCoins = Math.max(0, Math.max(0, coinsEarned) + Math.max(0, modeBonusCoins));
    const isNewBest = score > state.bestScore;
    const isNewBestDist = distanceMeters > state.bestDistanceMeters;
    const nextHighestCareer =
      careerStageCompleted != null
        ? Math.max(state.highestCareerStageCompleted, careerStageCompleted)
        : state.highestCareerStageCompleted;
    const nextSelectedStage =
      careerStageCompleted != null
        ? Math.max(1, Math.min(CareerCatalog.stages.length, nextHighestCareer + 1))
        : state.selectedCareerStage;

    const updatedBase: GameUiState = {
      ...state,
      bestScore: Math.max(state.bestScore, score),
      bestDistanceMeters: Math.max(state.bestDistanceMeters, distanceMeters),
      coins: Math.max(0, state.coins + totalRunCoins),
      totalDistanceMeters: state.totalDistanceMeters + Math.max(0, distanceMeters),
      totalRacesPlayed: state.totalRacesPlayed + 1,
      totalNearMisses: state.totalNearMisses + Math.max(0, nearMisses),
      totalOvertakes: state.totalOvertakes + Math.max(0, overtakes),
      totalCoinsEarnedAllTime: state.totalCoinsEarnedAllTime + totalRunCoins,
      maxSpeedReachedKmh: Math.max(state.maxSpeedReachedKmh, maxSpeedKmh),
      highestCareerStageCompleted: nextHighestCareer,
      selectedCareerStage: nextSelectedStage,
      lastSessionScore: score,
      lastSessionCoins: totalRunCoins,
      lastSessionDistance: distanceMeters,
      lastSessionMapId: mapId,
      lastSessionMode: mode,
      lastSessionOutcome: outcome,
      lastSessionOvertakes: overtakes,
      lastSessionNearMisses: nearMisses,
      lastSessionMaxSpeed: maxSpeedKmh,
      lastSessionTargetMeters: targetMeters,
      lastSessionModeBonusCoins: Math.max(0, modeBonusCoins),
      isNewBestScore: isNewBest,
      isNewBestDistance: isNewBestDist,
    };

    return MissionsEngine.applyProgressUpdates(
      updatedBase,
      distanceMeters,
      totalRunCoins,
      nearMisses,
      overtakes,
      nitroSeconds,
      maxSpeedKmh,
      todayEpochDay
    );
  },
};
