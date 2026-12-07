import React, { useCallback, useState } from 'react';
import { MusicPlayerDialog } from './components/MusicPlayerDialog';
import { RacingProvider, useRacing } from './context/RacingContext';
import { CarCustomizationScreen } from './screens/CarCustomizationScreen';
import { GameCanvasScreen } from './screens/GameCanvasScreen';
import { GameOverScreen } from './screens/GameOverScreen';
import { GarageScreen } from './screens/GarageScreen';
import { MainMenuScreen } from './screens/MainMenuScreen';
import { MapSelectionScreen } from './screens/MapSelectionScreen';
import { MissionsScreen } from './screens/MissionsScreen';
import { ModeSelectionScreen } from './screens/ModeSelectionScreen';
import { SettingsScreen } from './screens/SettingsScreen';

type RacingRoute =
  | 'main_menu'
  | 'mode_selection'
  | 'game_canvas'
  | 'garage'
  | 'customization'
  | 'map_selection'
  | 'missions'
  | 'settings'
  | 'game_over';

const TajuCarRacingApp: React.FC = () => {
  const {
    uiState,
    raceSessionState,
    isRacePaused,
    isMusicPreviewPlaying,
    startNewRace,
    stepRace,
    setRacePaused,
    pauseRaceAudio,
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
    stopMusicPreview,
    setSteeringSensitivity,
    setControlScheme,
    setControlLayout,
    setGraphicsQuality,
    resetProgress,
  } = useRacing();

  const [history, setHistory] = useState<RacingRoute[]>(['main_menu']);
  const [showPauseMusicPlayer, setShowPauseMusicPlayer] = useState(false);

  const currentRoute = history[history.length - 1] ?? 'main_menu';

  const navigate = useCallback((route: RacingRoute, popCurrent = false) => {
    setHistory((prev) => {
      const base = popCurrent ? prev.slice(0, -1) : prev;
      return [...base, route];
    });
  }, []);

  const popBack = useCallback(() => {
    setHistory((prev) => (prev.length > 1 ? prev.slice(0, -1) : ['main_menu']));
  }, []);

  const popToMainMenu = useCallback(() => {
    setHistory(['main_menu']);
  }, []);

  const handlePlayFromMenu = useCallback(() => {
    if (currentRoute !== 'main_menu') return;
    dismissNotifications();
    startNewRace();
    navigate('game_canvas');
  }, [currentRoute, dismissNotifications, navigate, startNewRace]);

  const handleStartFromModes = useCallback(() => {
    if (currentRoute !== 'mode_selection') return;
    dismissNotifications();
    startNewRace();
    navigate('game_canvas', true);
  }, [currentRoute, dismissNotifications, navigate, startNewRace]);

  const handleGameOver = useCallback(() => {
    setShowPauseMusicPlayer(false);
    stopMusicPreview();
    finishCurrentRaceIfNeeded();
    navigate('game_over', true);
  }, [finishCurrentRaceIfNeeded, navigate, stopMusicPreview]);

  const handleBackFromGame = useCallback(() => {
    setShowPauseMusicPlayer(false);
    stopMusicPreview();
    pauseRaceAudio();
    popToMainMenu();
  }, [pauseRaceAudio, popToMainMenu, stopMusicPreview]);

  const handleRetryFromGameOver = useCallback(() => {
    dismissNotifications();
    startNewRace();
    navigate('game_canvas', true);
  }, [dismissNotifications, navigate, startNewRace]);

  const handleMenuFromGameOver = useCallback(() => {
    dismissNotifications();
    popToMainMenu();
  }, [dismissNotifications, popToMainMenu]);

  switch (currentRoute) {
    case 'main_menu':
      return (
        <MainMenuScreen
          uiState={uiState}
          onPlayClick={handlePlayFromMenu}
          onModesClick={() => navigate('mode_selection')}
          onGarageClick={() => navigate('garage')}
          onCustomizeClick={() => navigate('customization')}
          onMapsClick={() => navigate('map_selection')}
          onMissionsClick={() => navigate('missions')}
          onSettingsClick={() => navigate('settings')}
        />
      );

    case 'mode_selection':
      return (
        <ModeSelectionScreen
          uiState={uiState}
          onSelectMode={selectGameMode}
          onSelectCareerStage={selectCareerStage}
          onSelectWeather={selectWeather}
          onSelectTimeOfDay={selectTimeOfDay}
          onSelectFreeDriveTraffic={setFreeDriveTraffic}
          onStartRaceClick={handleStartFromModes}
          onBackClick={popToMainMenu}
        />
      );

    case 'game_canvas':
      return (
        <>
          <GameCanvasScreen
            uiState={uiState}
            sessionState={raceSessionState}
            isPaused={isRacePaused}
            onStepRace={stepRace}
            onSetPaused={setRacePaused}
            onPauseAudio={pauseRaceAudio}
            onEndFreeDrive={endFreeDriveCruise}
            onRestartRace={startNewRace}
            onBackClick={handleBackFromGame}
            onCycleCamera={cycleCameraMode}
            onOpenMusicPlayer={() => setShowPauseMusicPlayer(true)}
            onGameOver={handleGameOver}
          />
          {showPauseMusicPlayer && (
            <MusicPlayerDialog
              settings={uiState.settings}
              isMusicPreviewPlaying={isMusicPreviewPlaying}
              onToggleMusicPreview={toggleMusicPreview}
              onSelectBundledTrack={selectBundledMusicTrack}
              onSelectCustomMusicFile={selectCustomMusicFile}
              onClearCustomMusicFile={clearCustomMusicFile}
              onMusicVolumeChange={setMusicVolume}
              onDismiss={() => setShowPauseMusicPlayer(false)}
            />
          )}
        </>
      );

    case 'garage':
      return (
        <GarageScreen
          uiState={uiState}
          onSelectCar={selectCar}
          onPurchaseCar={purchaseCar}
          onOpenCustomizeClick={() => navigate('customization')}
          onOpenMapsClick={() => navigate('map_selection')}
          onBackClick={popToMainMenu}
        />
      );

    case 'customization':
      return (
        <CarCustomizationScreen
          uiState={uiState}
          onPurchaseOrSelectPaint={purchaseOrSelectPaint}
          onPurchaseOrSelectRim={purchaseOrSelectRim}
          onPurchaseOrSelectSpoiler={purchaseOrSelectSpoiler}
          onPurchaseOrSelectNeon={purchaseOrSelectNeon}
          onPurchaseOrSelectWindowTint={purchaseOrSelectWindowTint}
          onPurchaseUpgrade={purchaseCarUpgrade}
          onBackClick={popBack}
        />
      );

    case 'map_selection':
      return (
        <MapSelectionScreen
          uiState={uiState}
          onSelectMap={selectMap}
          onPurchaseMap={purchaseMap}
          onBackClick={popBack}
        />
      );

    case 'missions':
      return (
        <MissionsScreen
          uiState={uiState}
          onClaimDailyLogin={claimDailyLogin}
          onClaimMission={claimMission}
          onClaimAchievement={claimAchievement}
          onBackClick={popToMainMenu}
        />
      );

    case 'settings':
      return (
        <SettingsScreen
          uiState={uiState}
          isMusicPreviewPlaying={isMusicPreviewPlaying}
          onToggleMusicEngineMix={toggleMusicEngineMix}
          onSelectAudioMixPreset={selectAudioMixPreset}
          onMasterVolumeChange={setMasterVolume}
          onToggleSound={toggleSound}
          onToggleMusic={toggleMusic}
          onToggleEngineSound={toggleEngineSound}
          onToggleVibration={toggleVibration}
          onSoundVolumeChange={setSoundVolume}
          onMusicVolumeChange={setMusicVolume}
          onEngineVolumeChange={setEngineVolume}
          onToggleMusicPreview={toggleMusicPreview}
          onSelectBundledMusicTrack={selectBundledMusicTrack}
          onSelectCustomMusicFile={selectCustomMusicFile}
          onClearCustomMusicFile={clearCustomMusicFile}
          onSteeringSensitivityChange={setSteeringSensitivity}
          onSelectControlScheme={setControlScheme}
          onSelectControlLayout={setControlLayout}
          onSelectGraphicsQuality={setGraphicsQuality}
          onResetProgress={resetProgress}
          onBackClick={popToMainMenu}
        />
      );

    case 'game_over':
      return (
        <GameOverScreen
          uiState={uiState}
          onRetryClick={handleRetryFromGameOver}
          onMainMenuClick={handleMenuFromGameOver}
        />
      );
  }
};

export function App() {
  return (
    <RacingProvider>
      <TajuCarRacingApp />
    </RacingProvider>
  );
}

export default App;
