import React from 'react';
import { CheckCircle2, Lock, Play } from 'lucide-react';
import { MapPreviewCanvas } from '../components/PreviewCanvases';
import {
  RacingGridBackground,
  ScreenTopBar,
  TajuPrimaryButton,
  useAmbientMenuPhase,
} from '../components/RacingComponents';
import { MapCatalog } from '../data/catalogs';
import { CareerCatalog, WeatherCatalog } from '../data/progression';
import { Colors, hexWithAlpha } from '../theme/colors';
import {
  GAME_MODE_META,
  GameMode,
  GameUiState,
  TIME_OF_DAY_META,
  TRAFFIC_DENSITY_META,
  TimeOfDay,
  TrafficDensity,
  WEATHER_META,
  WeatherType,
} from '../types/racing';

interface ModeSelectionScreenProps {
  uiState: GameUiState;
  onSelectMode: (mode: GameMode) => void;
  onSelectCareerStage: (stageNumber: number) => void;
  onSelectWeather: (weather: WeatherType) => void;
  onSelectTimeOfDay: (timeOfDay: TimeOfDay) => void;
  onSelectFreeDriveTraffic: (density: TrafficDensity) => void;
  onStartRaceClick: () => void;
  onBackClick: () => void;
}

export const ModeSelectionScreen: React.FC<ModeSelectionScreenProps> = ({
  uiState,
  onSelectMode,
  onSelectCareerStage,
  onSelectWeather,
  onSelectTimeOfDay,
  onSelectFreeDriveTraffic,
  onStartRaceClick,
  onBackClick,
}) => {
  const activeMode = uiState.selectedMode;
  const activeModeMeta = GAME_MODE_META[activeMode];
  const careerStage = CareerCatalog.getStage(uiState.selectedCareerStage);
  const previewMap =
    activeMode === GameMode.CAREER
      ? MapCatalog.getById(careerStage.mapId)
      : MapCatalog.getById(uiState.selectedMapId);
  const supportedWeather = WeatherCatalog.compatibleWeatherFor(previewMap);
  const supportedTimes = WeatherCatalog.compatibleTimeOfDayFor(previewMap);
  const displayWeather =
    activeMode === GameMode.CAREER ? careerStage.weather : uiState.selectedWeather;
  const displayTime =
    activeMode === GameMode.CAREER ? careerStage.timeOfDay : uiState.selectedTimeOfDay;
  const ambientPhase = useAmbientMenuPhase(true);

  const modes = Object.values(GameMode);
  const weathers = Object.values(WeatherType);
  const times = Object.values(TimeOfDay);
  const trafficDensities = Object.values(TrafficDensity);

  const configPanel = (
    <div
      className="flex-1 flex flex-col justify-between rounded-[22px] border-[1.5px] p-3.5 min-h-0"
      style={{
        backgroundColor: Colors.CarbonPanel,
        borderColor: hexWithAlpha(activeModeMeta.accentColor, 0.78),
        boxShadow: `0 12px 30px ${hexWithAlpha(activeModeMeta.accentColor, 0.22)}`,
      }}
    >
      <div className="flex-1 overflow-y-auto space-y-2.5 pr-1">
        {/* Track + Weather Mini Banner */}
        <div
          className="relative w-full h-[94px] rounded-[15px] overflow-hidden border"
          style={{ borderColor: Colors.MetallicRim }}
        >
          <MapPreviewCanvas
            map={previewMap}
            weather={displayWeather}
            timeOfDay={displayTime}
            className="absolute inset-0"
          />
          <div
            className="absolute inset-0"
            style={{
              background: `linear-gradient(90deg, ${hexWithAlpha(Colors.CarbonVoid, 0.9)}, ${hexWithAlpha(Colors.CarbonVoid, 0.42)})`,
            }}
          />
          <div className="relative z-10 h-full px-3.5 flex flex-col justify-center">
            <div
              className="font-orbitron font-bold uppercase text-[10px]"
              style={{ color: activeModeMeta.accentColor }}
            >
              {activeModeMeta.title}
            </div>
            <div className="font-orbitron font-extrabold text-lg text-white truncate">
              {activeMode === GameMode.CAREER
                ? `STAGE ${careerStage.stageNumber}: ${careerStage.title}`
                : previewMap.name}
            </div>
            <div className="font-inter text-[11px] line-clamp-2" style={{ color: Colors.SteelMist }}>
              {activeModeMeta.description}
            </div>
          </div>
        </div>

        {activeMode === GameMode.CAREER ? (
          <div className="space-y-2">
            <ModeSectionHeader
              text={`CAREER STAGES (${uiState.highestCareerStageCompleted}/${CareerCatalog.stages.length} CLEARED)`}
            />
            <div className="flex gap-2 overflow-x-auto pb-1">
              {CareerCatalog.stages.map((stage) => {
                const isUnlocked = stage.stageNumber <= uiState.highestCareerStageCompleted + 1;
                const isCompleted = stage.stageNumber <= uiState.highestCareerStageCompleted;
                const isSelected = stage.stageNumber === uiState.selectedCareerStage;
                return (
                  <button
                    key={stage.stageNumber}
                    type="button"
                    data-testid={`career_stage_${stage.stageNumber}`}
                    disabled={!isUnlocked}
                    onClick={() => isUnlocked && onSelectCareerStage(stage.stageNumber)}
                    className="w-[132px] shrink-0 rounded-[13px] border p-2.5 text-left transition-colors cursor-pointer disabled:cursor-not-allowed"
                    style={{
                      backgroundColor: isSelected
                        ? hexWithAlpha(Colors.RacingRed, 0.25)
                        : isUnlocked
                          ? Colors.CarbonElevated
                          : Colors.CarbonVoid,
                      borderColor: isSelected
                        ? Colors.RacingRedBright
                        : isCompleted
                          ? Colors.EmeraldCheck
                          : isUnlocked
                            ? Colors.MetallicRim
                            : hexWithAlpha(Colors.CarbonStroke, 0.4),
                    }}
                  >
                    <div className="flex items-center justify-between">
                      <span className="font-orbitron font-bold text-xs text-white">
                        STAGE {stage.stageNumber}
                      </span>
                      {!isUnlocked ? (
                        <Lock size={13} style={{ color: Colors.SteelMist }} />
                      ) : isCompleted ? (
                        <CheckCircle2 size={13} style={{ color: Colors.EmeraldCheck }} />
                      ) : null}
                    </div>
                    <div className="font-rajdhani text-[10px] mt-0.5" style={{ color: Colors.SteelMist }}>
                      {stage.targetDistanceMeters}m • {Math.trunc(stage.timeLimitSeconds)}s
                    </div>
                    <div className="font-rajdhani font-bold text-[10px]" style={{ color: Colors.CoinGold }}>
                      +{stage.rewardCoins}c • {WEATHER_META[stage.weather].label}
                    </div>
                  </button>
                );
              })}
            </div>
          </div>
        ) : (
          <div className="space-y-2.5">
            <ModeSectionHeader text={`WEATHER CONDITION (${previewMap.name.toUpperCase()})`} />
            <div className="flex flex-wrap gap-2">
              {weathers.map((weather) => {
                const compatible = supportedWeather.includes(weather);
                const selected = uiState.selectedWeather === weather;
                return (
                  <button
                    key={weather}
                    type="button"
                    disabled={!compatible}
                    data-testid={`weather_${weather.toLowerCase()}`}
                    onClick={() => onSelectWeather(weather)}
                    className="h-11 px-3.5 rounded-xl border font-orbitron font-semibold text-[11px] transition-colors cursor-pointer disabled:opacity-35 disabled:cursor-not-allowed"
                    style={{
                      backgroundColor: selected ? Colors.RacingRed : Colors.CarbonElevated,
                      borderColor: selected ? Colors.RacingRedBright : Colors.CarbonStroke,
                      color: selected ? Colors.PureWhite : Colors.SteelMist,
                    }}
                  >
                    {WEATHER_META[weather].label}
                  </button>
                );
              })}
            </div>

            <ModeSectionHeader text="TIME OF DAY" />
            <div className="flex flex-wrap gap-2">
              {times.map((time) => {
                const compatible = supportedTimes.includes(time);
                const selected = uiState.selectedTimeOfDay === time;
                return (
                  <button
                    key={time}
                    type="button"
                    disabled={!compatible}
                    data-testid={`time_${time.toLowerCase()}`}
                    onClick={() => onSelectTimeOfDay(time)}
                    className="h-11 px-3.5 rounded-xl border font-orbitron font-semibold text-[11px] transition-colors cursor-pointer disabled:opacity-35 disabled:cursor-not-allowed"
                    style={{
                      backgroundColor: selected ? Colors.RacingRed : Colors.CarbonElevated,
                      borderColor: selected ? Colors.RacingRedBright : Colors.CarbonStroke,
                      color: selected ? Colors.PureWhite : Colors.SteelMist,
                    }}
                  >
                    {TIME_OF_DAY_META[time].label}
                  </button>
                );
              })}
            </div>

            {activeMode === GameMode.FREE_DRIVE && (
              <>
                <ModeSectionHeader text="TRAFFIC DENSITY" accent={Colors.EmeraldCheck} />
                <div className="flex flex-wrap gap-2">
                  {trafficDensities.map((density) => {
                    const selected = uiState.freeDriveTraffic === density;
                    return (
                      <button
                        key={density}
                        type="button"
                        data-testid={`traffic_${density.toLowerCase()}`}
                        onClick={() => onSelectFreeDriveTraffic(density)}
                        className="h-11 px-3 rounded-xl border font-orbitron font-semibold text-[10px] transition-colors cursor-pointer"
                        style={{
                          backgroundColor: selected ? Colors.EmeraldCheck : Colors.CarbonElevated,
                          borderColor: selected ? Colors.EmeraldCheck : Colors.CarbonStroke,
                          color: selected ? Colors.CarbonVoid : Colors.SteelMist,
                        }}
                      >
                        {TRAFFIC_DENSITY_META[density].label}
                      </button>
                    );
                  })}
                </div>
              </>
            )}
          </div>
        )}
      </div>

      <div className="pt-2.5">
        <TajuPrimaryButton
          text="START RACE"
          subtitle={`${activeModeMeta.title.toUpperCase()} • ${WEATHER_META[displayWeather].label.toUpperCase()} • ${TIME_OF_DAY_META[displayTime].label.toUpperCase()}`}
          icon={Play}
          onClick={onStartRaceClick}
          testId="mode_start_race_button"
          height={60}
        />
      </div>
    </div>
  );

  return (
    <RacingGridBackground ambientPhase={ambientPhase} className="min-h-screen">
      <div className="w-full max-w-[1160px] mx-auto h-full flex flex-col px-4 sm:px-5 py-2.5 overflow-hidden">
        <ScreenTopBar
          title="RACE MODES"
          subtitle="CAREER • ENDLESS • TIME TRIAL • FREE DRIVE"
          onBackClick={onBackClick}
          backTestId="modes_back_button"
        />

        <div className="mt-2 flex-1 min-h-0 flex flex-col md:flex-row gap-3.5 overflow-y-auto md:overflow-hidden">
          {/* Left: 5 Game Modes */}
          <div className="md:w-[42%] flex flex-col gap-2 md:overflow-y-auto pr-0.5">
            {modes.map((mode) => {
              const meta = GAME_MODE_META[mode];
              const selected = mode === activeMode;
              return (
                <button
                  key={mode}
                  type="button"
                  data-testid={`mode_card_${mode.toLowerCase()}`}
                  onClick={() => onSelectMode(mode)}
                  className="w-full rounded-[15px] border px-3 py-2.5 flex items-center gap-2.5 text-left transition-all cursor-pointer"
                  style={{
                    backgroundColor: selected ? Colors.CarbonElevated : Colors.CarbonPanel,
                    borderColor: selected ? meta.accentColor : Colors.MetallicRim,
                    boxShadow: selected
                      ? `0 8px 18px ${hexWithAlpha(meta.accentColor, 0.25)}`
                      : undefined,
                  }}
                >
                  <span
                    className="w-1.5 h-9 rounded-full shrink-0"
                    style={{ backgroundColor: meta.accentColor }}
                  />
                  <div className="min-w-0 flex-1">
                    <div className="font-orbitron font-bold text-sm text-white truncate">
                      {meta.title}
                    </div>
                    <div
                      className="font-rajdhani font-semibold text-xs truncate"
                      style={{ color: selected ? meta.accentColor : Colors.SteelMist }}
                    >
                      {meta.tagline}
                    </div>
                  </div>
                  {selected && (
                    <CheckCircle2
                      size={18}
                      style={{ color: meta.accentColor }}
                      className="shrink-0"
                    />
                  )}
                </button>
              );
            })}
          </div>

          {/* Right: Config + Launch */}
          <div className="flex-1 flex flex-col min-h-0">{configPanel}</div>
        </div>
      </div>
    </RacingGridBackground>
  );
};

const ModeSectionHeader: React.FC<{ text: string; accent?: string }> = ({
  text,
  accent = Colors.TelemetryCyan,
}) => (
  <div className="flex items-center gap-1.5">
    <span className="h-[2.5px] w-2.5 rounded-full" style={{ backgroundColor: accent }} />
    <span
      className="font-rajdhani font-bold uppercase"
      style={{ fontSize: '10px', letterSpacing: '1.1px', color: accent }}
    >
      {text}
    </span>
  </div>
);
