import React, { useCallback, useState } from 'react';
import MainMenu from './components/MainMenu';
import GameCanvas from './components/GameCanvas';
import Garage from './components/Garage';
import Settings from './components/Settings';
import GameOver from './components/GameOver';
import { useGameStorage } from './hooks/useGameStorage';

const SCREENS = {
  MENU: 'menu',
  PLAY: 'play',
  GARAGE: 'garage',
  SETTINGS: 'settings',
  GAME_OVER: 'game_over'
};

export default function App() {
  const [screen, setScreen] = useState(SCREENS.MENU);
  const [sessionId, setSessionId] = useState(1);
  const [sessionResult, setSessionResult] = useState({
    score: 0,
    coinsEarned: 0,
    distanceMeters: 0,
    isNewBest: false
  });
  const { gameData, settings, selectCar, recordRaceResult, updateSettings, resetProgress } =
    useGameStorage();

  const handleStartRace = useCallback(() => {
    setSessionId((id) => id + 1);
    setScreen(SCREENS.PLAY);
  }, []);

  const handleGameOver = useCallback(
    (result) => {
      const isNewBest = result.score > gameData.bestScore;
      recordRaceResult(result);
      setSessionResult({ ...result, isNewBest });
      setScreen(SCREENS.GAME_OVER);
    },
    [gameData.bestScore, recordRaceResult]
  );

  if (screen === SCREENS.PLAY) {
    return (
      <GameCanvas
        key={sessionId}
        gameData={gameData}
        settings={settings}
        onBack={() => setScreen(SCREENS.MENU)}
        onGameOver={handleGameOver}
      />
    );
  }

  if (screen === SCREENS.GARAGE) {
    return (
      <Garage
        gameData={gameData}
        onSelectCar={selectCar}
        onBack={() => setScreen(SCREENS.MENU)}
      />
    );
  }

  if (screen === SCREENS.SETTINGS) {
    return (
      <Settings
        settings={settings}
        onUpdateSettings={updateSettings}
        onResetProgress={resetProgress}
        onBack={() => setScreen(SCREENS.MENU)}
      />
    );
  }

  if (screen === SCREENS.GAME_OVER) {
    return (
      <GameOver
        gameData={gameData}
        sessionResult={sessionResult}
        onRetry={handleStartRace}
        onMainMenu={() => setScreen(SCREENS.MENU)}
      />
    );
  }

  return (
    <MainMenu
      gameData={gameData}
      onPlay={handleStartRace}
      onOpenGarage={() => setScreen(SCREENS.GARAGE)}
      onOpenSettings={() => setScreen(SCREENS.SETTINGS)}
    />
  );
}
