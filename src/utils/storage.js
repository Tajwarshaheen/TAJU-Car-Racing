const STORAGE_KEYS = {
  GAME_DATA: 'taju_car_racing_data_v1',
  SETTINGS: 'taju_car_racing_settings_v1'
};

export const DEFAULT_GAME_DATA = {
  bestScore: 0,
  coins: 0,
  selectedCarId: 'taju_redline',
  unlockedCarIds: ['taju_redline', 'taju_stealth']
};

export const DEFAULT_SETTINGS = {
  soundEnabled: true,
  musicEnabled: true,
  vibrationEnabled: true,
  controlScheme: 'touch_lanes',
  graphicsQuality: 'high'
};

export function loadGameData() {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEYS.GAME_DATA);
    if (!raw) return { ...DEFAULT_GAME_DATA };
    const parsed = JSON.parse(raw);
    return {
      ...DEFAULT_GAME_DATA,
      ...parsed,
      unlockedCarIds: Array.isArray(parsed.unlockedCarIds)
        ? parsed.unlockedCarIds
        : DEFAULT_GAME_DATA.unlockedCarIds
    };
  } catch {
    return { ...DEFAULT_GAME_DATA };
  }
}

export function saveGameData(data) {
  try {
    window.localStorage.setItem(STORAGE_KEYS.GAME_DATA, JSON.stringify(data));
  } catch {
    // Ignore storage quota errors in restricted webviews
  }
}

export function loadSettings() {
  try {
    const raw = window.localStorage.getItem(STORAGE_KEYS.SETTINGS);
    if (!raw) return { ...DEFAULT_SETTINGS };
    return { ...DEFAULT_SETTINGS, ...JSON.parse(raw) };
  } catch {
    return { ...DEFAULT_SETTINGS };
  }
}

export function saveSettings(settings) {
  try {
    window.localStorage.setItem(STORAGE_KEYS.SETTINGS, JSON.stringify(settings));
  } catch {
    // Ignore storage quota errors in restricted webviews
  }
}

export function resetAllStorage() {
  saveGameData({ ...DEFAULT_GAME_DATA });
  saveSettings({ ...DEFAULT_SETTINGS });
  return {
    gameData: { ...DEFAULT_GAME_DATA },
    settings: { ...DEFAULT_SETTINGS }
  };
}
