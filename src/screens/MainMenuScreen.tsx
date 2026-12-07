import React, { useEffect, useState } from 'react';
import {
  Car,
  Coins,
  Map as MapIcon,
  Play,
  Settings,
  Trophy,
  Wrench,
} from 'lucide-react';
import { CarPreviewCanvas, MapPreviewCanvas } from '../components/PreviewCanvases';
import {
  PerformanceStatBar,
  RacingGridBackground,
  TajuBrandHeader,
  TajuLogoEmblem,
  TajuPrimaryButton,
  TajuSecondaryButton,
  TelemetryStatCard,
  useAmbientMenuPhase,
} from '../components/RacingComponents';
import { CarCatalog, MapCatalog } from '../data/catalogs';
import { MissionsEngine } from '../data/progression';
import { Colors, hexWithAlpha } from '../theme/colors';
import {
  GAME_MODE_META,
  GameMap,
  GameUiState,
  MAP_DIFFICULTY_META,
  RaceCar,
  TIME_OF_DAY_META,
  TimeOfDay,
  WEATHER_META,
  WeatherType,
  canClaimAchievement,
  canClaimDailyLoginToday,
  canClaimMission,
} from '../types/racing';

interface MainMenuScreenProps {
  uiState: GameUiState;
  onPlayClick: () => void;
  onModesClick: () => void;
  onGarageClick: () => void;
  onCustomizeClick: () => void;
  onMapsClick: () => void;
  onMissionsClick: () => void;
  onSettingsClick: () => void;
}

export const MainMenuScreen: React.FC<MainMenuScreenProps> = ({
  uiState,
  onPlayClick,
  onModesClick,
  onGarageClick,
  onCustomizeClick,
  onMapsClick,
  onMissionsClick,
  onSettingsClick,
}) => {
  const activeCar = CarCatalog.getCustomizedCar(uiState);
  const activeMap = MapCatalog.getById(uiState.selectedMapId);
  const today = MissionsEngine.currentEpochDay();
  const hasClaimableRewards =
    canClaimDailyLoginToday(uiState.dailyLoginState, today) ||
    uiState.dailyMissions.some(canClaimMission) ||
    uiState.weeklyChallenges.some(canClaimMission) ||
    uiState.achievements.some(canClaimAchievement);

  const ambientPhase = useAmbientMenuPhase(true);
  const [glowPhase, setGlowPhase] = useState(0);

  useEffect(() => {
    let rafId = 0;
    const start = performance.now();
    const tick = (now: number) => {
      const t = ((now - start) % 3800) / 3800;
      const wave = 0.5 - 0.5 * Math.cos(t * Math.PI * 2);
      setGlowPhase(wave);
      rafId = requestAnimationFrame(tick);
    };
    rafId = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(rafId);
  }, []);

  const glowAlpha = 0.42 + glowPhase * (0.85 - 0.42);
  const modeMeta = GAME_MODE_META[uiState.selectedMode];

  return (
    <RacingGridBackground ambientPhase={ambientPhase} className="min-h-screen">
      <div className="w-full h-full flex items-center justify-center p-3 sm:p-4 md:px-5 md:py-3 overflow-y-auto md:overflow-hidden">
        {/* Desktop / Landscape wide layout (>= 640px) */}
        <div className="hidden sm:flex w-full max-w-[1160px] h-full max-h-[820px] gap-4 items-stretch">
          {/* Left Pane: Brand + Telemetry Metrics + Hero Car Showroom */}
          <div className="flex-[1.3] min-w-0 flex flex-col gap-2.5">
            <div className="flex items-center justify-between gap-2 flex-wrap">
              <TajuLogoEmblem compact />
              <div className="flex items-center gap-2">
                <CompactMenuMetric
                  label="BEST SCORE"
                  value={uiState.bestScore.toLocaleString('en-US')}
                  icon={Trophy}
                  accent={Colors.RacingRedBright}
                  testId="best_score_card"
                />
                <CompactMenuMetric
                  label="COINS"
                  value={uiState.coins.toLocaleString('en-US')}
                  icon={Coins}
                  accent={Colors.CoinGold}
                  testId="coin_balance_card"
                />
              </div>
            </div>

            <HeroCarShowcaseCard
              car={activeCar}
              map={activeMap}
              glowAlpha={glowAlpha}
              ambientPhase={ambientPhase}
              onMapsClick={onMapsClick}
              className="flex-1 min-h-[280px]"
            />
          </div>

          {/* Right Pane: Active Track Card + Play + 2x3 Command Grid */}
          <div className="flex-[0.94] min-w-0 flex flex-col justify-between overflow-y-auto pr-0.5">
            <ActiveTrackBannerCard
              activeMap={activeMap}
              modeTitle={modeMeta.title}
              modeAccent={modeMeta.accentColor}
              weather={uiState.selectedWeather}
              timeOfDay={uiState.selectedTimeOfDay}
              bestDistanceMeters={uiState.bestDistanceMeters}
              onClick={onMapsClick}
            />

            <div className="my-2 flex flex-col gap-2">
              <TajuPrimaryButton
                text="RACE NOW"
                subtitle={`${modeMeta.title.toUpperCase()} • ${activeMap.name.toUpperCase()}`}
                icon={Play}
                onClick={onPlayClick}
                testId="play_button"
                height={60}
              />

              <div className="grid grid-cols-2 gap-2">
                <TajuSecondaryButton
                  text="MODES"
                  icon={Trophy}
                  onClick={onModesClick}
                  testId="modes_button"
                  accentColor={modeMeta.accentColor}
                />
                <TajuSecondaryButton
                  text="GARAGE"
                  icon={Car}
                  onClick={onGarageClick}
                  testId="garage_button"
                  accentColor={Colors.RacingRedBright}
                />
                <TajuSecondaryButton
                  text="CUSTOMIZE"
                  icon={Wrench}
                  onClick={onCustomizeClick}
                  testId="customize_button"
                  accentColor={Colors.CoinGold}
                />
                <TajuSecondaryButton
                  text="MAPS"
                  icon={MapIcon}
                  onClick={onMapsClick}
                  testId="maps_button"
                  accentColor={Colors.TelemetryCyan}
                />
                <TajuSecondaryButton
                  text="MISSIONS"
                  icon={Trophy}
                  onClick={onMissionsClick}
                  testId="missions_button"
                  accentColor={hasClaimableRewards ? Colors.CoinGold : Colors.EmeraldCheck}
                  hasBadgeDot={hasClaimableRewards}
                />
                <TajuSecondaryButton
                  text="SETTINGS"
                  icon={Settings}
                  onClick={onSettingsClick}
                  testId="settings_button"
                  accentColor={Colors.SteelMist}
                />
              </div>
            </div>

            <div className="flex items-center justify-center gap-1.5 pt-1">
              <span
                className="h-[5px] w-[5px] rounded-full"
                style={{ backgroundColor: Colors.RacingRedBright }}
              />
              <span
                className="font-rajdhani font-semibold uppercase"
                style={{ fontSize: '9px', letterSpacing: '1.4px', color: Colors.DimSteel }}
              >
                TAJU MOTORSPORT • RACING EDITION
              </span>
            </div>
          </div>
        </div>

        {/* Mobile / Narrow Portrait Fallback (< 640px) */}
        <div className="flex sm:hidden w-full max-w-[540px] flex-col gap-3 py-1">
          <TajuBrandHeader />

          <div className="grid grid-cols-2 gap-2.5">
            <TelemetryStatCard
              label="BEST SCORE"
              value={uiState.bestScore.toLocaleString('en-US')}
              icon={Trophy}
              accentColor={Colors.RacingRedBright}
              testId="best_score_card_mobile"
            />
            <TelemetryStatCard
              label="COINS"
              value={uiState.coins.toLocaleString('en-US')}
              icon={Coins}
              accentColor={Colors.CoinGold}
              testId="coin_balance_card_mobile"
            />
          </div>

          <HeroCarShowcaseCard
            car={activeCar}
            map={activeMap}
            glowAlpha={glowAlpha}
            ambientPhase={ambientPhase}
            onMapsClick={onMapsClick}
            className="h-[256px]"
          />

          <ActiveTrackBannerCard
            activeMap={activeMap}
            modeTitle={modeMeta.title}
            modeAccent={modeMeta.accentColor}
            weather={uiState.selectedWeather}
            timeOfDay={uiState.selectedTimeOfDay}
            bestDistanceMeters={uiState.bestDistanceMeters}
            onClick={onMapsClick}
          />

          <TajuPrimaryButton
            text="RACE NOW"
            subtitle={`${modeMeta.title.toUpperCase()} • ${activeMap.name.toUpperCase()}`}
            icon={Play}
            onClick={onPlayClick}
            testId="play_button_mobile"
          />

          <div className="grid grid-cols-2 gap-2.5">
            <TajuSecondaryButton
              text="MODES"
              icon={Trophy}
              onClick={onModesClick}
              accentColor={modeMeta.accentColor}
            />
            <TajuSecondaryButton
              text="GARAGE"
              icon={Car}
              onClick={onGarageClick}
              accentColor={Colors.RacingRedBright}
            />
            <TajuSecondaryButton
              text="CUSTOMIZE"
              icon={Wrench}
              onClick={onCustomizeClick}
              accentColor={Colors.CoinGold}
            />
            <TajuSecondaryButton
              text="MAPS"
              icon={MapIcon}
              onClick={onMapsClick}
              accentColor={Colors.TelemetryCyan}
            />
            <TajuSecondaryButton
              text="MISSIONS"
              icon={Trophy}
              onClick={onMissionsClick}
              accentColor={hasClaimableRewards ? Colors.CoinGold : Colors.EmeraldCheck}
              hasBadgeDot={hasClaimableRewards}
            />
            <TajuSecondaryButton
              text="SETTINGS"
              icon={Settings}
              onClick={onSettingsClick}
              accentColor={Colors.SteelMist}
            />
          </div>
        </div>
      </div>
    </RacingGridBackground>
  );
};

const CompactMenuMetric: React.FC<{
  label: string;
  value: string;
  icon: React.FC<{ size?: number; style?: React.CSSProperties }>;
  accent: string;
  testId: string;
}> = ({ label, value, icon: Icon, accent, testId }) => (
  <div
    data-testid={testId}
    className="relative overflow-hidden rounded-[13px] border"
    style={{
      backgroundColor: Colors.CarbonPanel,
      borderColor: Colors.MetallicRim,
      boxShadow: `0 6px 16px ${hexWithAlpha(accent, 0.22)}`,
    }}
  >
    <div
      className="pointer-events-none absolute top-0 left-3 right-3 h-[2px]"
      style={{
        background: `linear-gradient(90deg, transparent, ${hexWithAlpha(accent, 0.85)}, transparent)`,
      }}
    />
    <div
      className="flex items-center px-2.5 py-1.5"
      style={{
        background: `linear-gradient(180deg, ${hexWithAlpha(Colors.CarbonElevated, 0.7)}, ${Colors.CarbonPanel})`,
      }}
    >
      <div
        className="flex h-[26px] w-[26px] items-center justify-center rounded-lg border"
        style={{
          backgroundColor: hexWithAlpha(accent, 0.16),
          borderColor: hexWithAlpha(accent, 0.35),
        }}
      >
        <Icon size={15} style={{ color: accent }} />
      </div>
      <div className="ml-2">
        <div
          className="font-rajdhani font-semibold uppercase leading-tight"
          style={{ fontSize: '8px', letterSpacing: '0.9px', color: Colors.SteelMist }}
        >
          {label}
        </div>
        <div className="font-orbitron font-extrabold text-[14px] text-white leading-tight">
          {value}
        </div>
      </div>
    </div>
  </div>
);

const ActiveTrackBannerCard: React.FC<{
  activeMap: GameMap;
  modeTitle: string;
  modeAccent: string;
  weather: WeatherType;
  timeOfDay: TimeOfDay;
  bestDistanceMeters: number;
  onClick: () => void;
}> = ({
  activeMap,
  modeTitle,
  modeAccent,
  weather,
  timeOfDay,
  bestDistanceMeters,
  onClick,
}) => {
  const diffMeta = MAP_DIFFICULTY_META[activeMap.difficulty];
  const weatherMeta = WEATHER_META[weather];
  const timeMeta = TIME_OF_DAY_META[timeOfDay];

  return (
    <button
      type="button"
      data-testid="menu_active_map_card"
      onClick={onClick}
      className="relative w-full h-[84px] overflow-hidden rounded-2xl border text-left cursor-pointer transition-transform active:scale-[0.99]"
      style={{
        backgroundColor: Colors.CarbonPanel,
        borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.75),
        boxShadow: `0 8px 24px ${hexWithAlpha(Colors.TelemetryCyan, 0.2)}`,
      }}
    >
      <MapPreviewCanvas
        map={activeMap}
        weather={weather}
        timeOfDay={timeOfDay}
        className="absolute inset-0"
      />
      <div
        className="absolute inset-0"
        style={{
          background: `linear-gradient(90deg, ${hexWithAlpha(Colors.CarbonVoid, 0.94)}, ${hexWithAlpha(Colors.CarbonVoid, 0.72)}, ${hexWithAlpha(Colors.CarbonVoid, 0.4)})`,
        }}
      />
      <div className="relative z-10 h-full px-3.5 py-2 flex items-center justify-between gap-2">
        <div className="min-w-0 flex-1 flex flex-col justify-center gap-0.5">
          <div className="flex items-center gap-1.5 min-w-0">
            <span
              className="rounded-[5px] border px-1.5 py-0.5 font-orbitron font-bold uppercase shrink-0"
              style={{
                fontSize: '8px',
                backgroundColor: hexWithAlpha(modeAccent, 0.18),
                borderColor: hexWithAlpha(modeAccent, 0.55),
                color: modeAccent,
              }}
            >
              {modeTitle}
            </span>
            <span
              className="font-rajdhani font-semibold uppercase truncate"
              style={{ fontSize: '9px', color: Colors.SteelMist }}
            >
              {`${weatherMeta.label.toUpperCase()} • ${timeMeta.label.toUpperCase()}`}
            </span>
          </div>

          <div className="font-orbitron font-extrabold text-base text-white truncate">
            {activeMap.name}
          </div>

          <div className="flex items-center gap-1.5">
            <span
              className="font-rajdhani font-bold uppercase"
              style={{ fontSize: '10px', color: diffMeta.accentColor }}
            >
              {diffMeta.label}
            </span>
            <span style={{ color: Colors.DimSteel, fontSize: '10px' }}>•</span>
            <span
              className="font-rajdhani font-semibold"
              style={{ fontSize: '10px', color: Colors.SteelMist }}
            >
              BEST {bestDistanceMeters}m
            </span>
          </div>
        </div>

        <div
          className="shrink-0 rounded-[10px] border px-2.5 py-1.5 font-orbitron font-bold uppercase"
          style={{
            backgroundColor: hexWithAlpha(Colors.CarbonVoid, 0.85),
            borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.65),
            color: Colors.TelemetryCyan,
            fontSize: '9px',
            letterSpacing: '0.8px',
          }}
        >
          CHANGE
        </div>
      </div>
    </button>
  );
};

const HeroCarShowcaseCard: React.FC<{
  car: RaceCar;
  map: GameMap;
  glowAlpha: number;
  ambientPhase: number;
  onMapsClick: () => void;
  className?: string;
}> = ({ car, map, glowAlpha, ambientPhase, onMapsClick, className = '' }) => {
  return (
    <div
      data-testid="hero_car_showcase"
      className={`flex flex-col overflow-hidden rounded-[22px] border-[1.5px] ${className}`}
      style={{
        backgroundColor: Colors.CarbonPanel,
        borderColor: hexWithAlpha(Colors.RacingRedBright, glowAlpha),
        boxShadow: `0 14px 32px ${hexWithAlpha(Colors.RacingRed, glowAlpha * 0.35)}`,
      }}
    >
      <div className="relative flex-1 min-h-[140px]">
        <CarPreviewCanvas car={car} ambientPhase={ambientPhase} className="w-full h-full" />

        {/* Bottom contrast scrim */}
        <div
          className="pointer-events-none absolute bottom-0 inset-x-0 h-[74px]"
          style={{
            background: `linear-gradient(180deg, transparent, ${hexWithAlpha(Colors.CarbonVoid, 0.82)})`,
          }}
        />

        {/* Top-left Active Machine badge */}
        <div
          className="absolute top-2.5 left-2.5 flex items-center gap-1.5 rounded-lg border px-2.5 py-1"
          style={{
            backgroundColor: hexWithAlpha(Colors.CarbonVoid, 0.85),
            borderColor: hexWithAlpha(Colors.RacingRed, 0.7),
          }}
        >
          <span
            className="h-1.5 w-1.5 rounded-full"
            style={{ backgroundColor: Colors.RacingRedBright }}
          />
          <span
            className="font-orbitron font-bold uppercase"
            style={{ fontSize: '9px', letterSpacing: '1px', color: Colors.RacingRedBright }}
          >
            ACTIVE MACHINE
          </span>
        </div>

        {/* Top-right Active Track pill */}
        <button
          type="button"
          onClick={onMapsClick}
          className="absolute top-2.5 right-2.5 flex items-center gap-1 rounded-lg border px-2.5 py-1 cursor-pointer hover:bg-white/5"
          style={{
            backgroundColor: hexWithAlpha(Colors.CarbonVoid, 0.85),
            borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.6),
          }}
        >
          <MapIcon size={12} style={{ color: Colors.TelemetryCyan }} />
          <span className="font-orbitron font-bold uppercase text-[9px] text-white">
            {map.name}
          </span>
        </button>

        {/* Bottom-left Car Name + Class */}
        <div className="absolute bottom-2 inset-x-3.5 flex items-end justify-between">
          <div className="min-w-0">
            <div className="font-orbitron font-extrabold text-[19px] text-white truncate">
              {car.name}
            </div>
            <div
              className="font-rajdhani font-semibold uppercase"
              style={{ fontSize: '9.5px', letterSpacing: '1.4px', color: Colors.TelemetryCyan }}
            >
              {car.category} SPEC
            </div>
          </div>
        </div>
      </div>

      {/* Bottom Telemetry Deck */}
      <div
        className="grid grid-cols-5 gap-2.5 px-3.5 py-2.5 border-t"
        style={{
          background: `linear-gradient(180deg, ${Colors.PitCharcoal}, ${Colors.CarbonVoid})`,
          borderColor: hexWithAlpha(Colors.CarbonStroke, 0.55),
        }}
      >
        <PerformanceStatBar label="SPD" value={car.topSpeedStat} color={Colors.RacingRedBright} largeReadout />
        <PerformanceStatBar label="ACC" value={car.accelerationStat} color={Colors.CoinGold} largeReadout />
        <PerformanceStatBar label="BRK" value={car.brakingStat} color={Colors.EmeraldCheck} largeReadout />
        <PerformanceStatBar label="HDL" value={car.handlingStat} color={Colors.TelemetryCyan} largeReadout />
        <PerformanceStatBar label="N2O" value={car.nitroStat} color={Colors.NitroViolet} largeReadout />
      </div>
    </div>
  );
};
