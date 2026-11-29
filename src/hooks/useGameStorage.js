import { useCallback, useState } from 'react';
import {
  loadGameData,
  loadSettings,
  resetAllStorage,
  saveGameData,
  saveSettings
} from '../utils/storage';

export function useGameStorage() {
  const [gameData, setGameData] = useState(() => loadGameData());
  const [settings, setSettings] = useState(() => loadSettings());

  const selectCar = useCallback((carId) => {
    setGameData((prev) => {
      if (!prev.unlockedCarIds.includes(carId)) return prev;
      const updated = { ...prev, selectedCarId: carId };
      saveGameData(updated);
      return updated;
    });
  }, []);

  const recordRaceResult = useCallback(({ score, coinsEarned }) => {
    let isNewBest = false;
    setGameData((prev) => {
      isNewBest = score > prev.bestScore;
      const updated = {
        ...prev,
        bestScore: Math.max(prev.bestScore, score),
        coins: prev.coins + coinsEarned
      };
      saveGameData(updated);
      return updated;
    });
    return isNewBest;
  }, []);

  const updateSettings = useCallback((patch) => {
    setSettings((prev) => {
      const updated = { ...prev, ...patch };
      saveSettings(updated);
      return updated;
    });
  }, []);

  const resetProgress = useCallback(() => {
    const defaults = resetAllStorage();
    setGameData(defaults.gameData);
    setSettings(defaults.settings);
  }, []);

  return {
    gameData,
    settings,
    selectCar,
    recordRaceResult,
    updateSettings,
    resetProgress
  };
}
