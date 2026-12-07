import React, { useState } from 'react';
import { CheckCircle2, Coins, Lock, Map as MapIcon } from 'lucide-react';
import { MapPreviewCanvas } from '../components/PreviewCanvases';
import {
  RacingGridBackground,
  ScreenTopBar,
  useAmbientMenuPhase,
} from '../components/RacingComponents';
import { MapCatalog } from '../data/catalogs';
import { WeatherCatalog } from '../data/progression';
import { Colors, hexWithAlpha } from '../theme/colors';
import { GameMap, GameUiState, MAP_DIFFICULTY_META, WEATHER_META } from '../types/racing';

interface MapSelectionScreenProps {
  uiState: GameUiState;
  onSelectMap: (mapId: string) => void;
  onPurchaseMap: (mapId: string) => void;
  onBackClick: () => void;
}

export const MapSelectionScreen: React.FC<MapSelectionScreenProps> = ({
  uiState,
  onSelectMap,
  onPurchaseMap,
  onBackClick,
}) => {
  const unlockedCount = MapCatalog.maps.filter((m) =>
    uiState.unlockedMapIds.includes(m.id)
  ).length;
  const [focusedMapId, setFocusedMapId] = useState<string>(uiState.selectedMapId);
  const focusedMap = MapCatalog.getById(focusedMapId);
  const ambientPhase = useAmbientMenuPhase(true);

  const focusedUnlocked = uiState.unlockedMapIds.includes(focusedMap.id);
  const focusedSelected = focusedMap.id === uiState.selectedMapId;

  return (
    <RacingGridBackground ambientPhase={ambientPhase} className="min-h-screen">
      <div className="w-full max-w-[1160px] mx-auto h-full flex flex-col px-4 sm:px-5 py-2.5 overflow-hidden">
        <div className="flex flex-wrap items-center gap-3">
          <div className="flex-1 min-w-[220px]">
            <ScreenTopBar
              title="HIGHWAY TRACKS"
              subtitle="SELECT OR UNLOCK RACING ROUTES"
              onBackClick={onBackClick}
              backTestId="maps_back_button"
            />
          </div>

          <div
            className="h-12 px-3.5 rounded-[13px] border flex items-center gap-3"
            style={{
              backgroundColor: Colors.CarbonPanel,
              borderColor: Colors.MetallicRim,
            }}
          >
            <div className="flex items-center gap-1.5">
              <MapIcon size={16} style={{ color: Colors.TelemetryCyan }} />
              <span className="font-orbitron font-bold text-xs text-white">
                {unlockedCount}/{MapCatalog.maps.length}
              </span>
            </div>
            <div className="flex items-center gap-1.5">
              <Coins size={16} style={{ color: Colors.CoinGold }} />
              <span className="font-orbitron font-bold text-xs" style={{ color: Colors.CoinGold }}>
                {uiState.coins.toLocaleString('en-US')}
              </span>
            </div>
          </div>
        </div>

        <div className="mt-2.5 flex-1 min-h-0 flex flex-col md:flex-row gap-3.5 overflow-y-auto md:overflow-hidden">
          {/* Left Map Roster */}
          <div className="md:w-[45%] flex flex-col gap-2.5 md:overflow-y-auto pr-0.5">
            {MapCatalog.maps.map((map) => {
              const isUnlocked = uiState.unlockedMapIds.includes(map.id);
              const isSelected = map.id === uiState.selectedMapId;
              const isFocused = map.id === focusedMap.id;
              return (
                <MapRosterTile
                  key={map.id}
                  map={map}
                  isUnlocked={isUnlocked}
                  isSelected={isSelected}
                  isFocused={isFocused}
                  coinsAvailable={uiState.coins}
                  onFocus={() => setFocusedMapId(map.id)}
                  onActionClick={() => {
                    setFocusedMapId(map.id);
                    if (isUnlocked) onSelectMap(map.id);
                    else onPurchaseMap(map.id);
                  }}
                />
              );
            })}
          </div>

          {/* Right Map Showcase */}
          <MapShowcasePanel
            map={focusedMap}
            isUnlocked={focusedUnlocked}
            isSelected={focusedSelected}
            coinsAvailable={uiState.coins}
            onActionClick={() => {
              if (focusedUnlocked) onSelectMap(focusedMap.id);
              else onPurchaseMap(focusedMap.id);
            }}
            className="flex-1 min-h-[320px]"
          />
        </div>
      </div>
    </RacingGridBackground>
  );
};

const MapRosterTile: React.FC<{
  map: GameMap;
  isUnlocked: boolean;
  isSelected: boolean;
  isFocused: boolean;
  coinsAvailable: number;
  onFocus: () => void;
  onActionClick: () => void;
}> = ({
  map,
  isUnlocked,
  isSelected,
  isFocused,
  coinsAvailable,
  onFocus,
  onActionClick,
}) => {
  const canAfford = coinsAvailable >= map.unlockCost;
  const diffMeta = MAP_DIFFICULTY_META[map.difficulty];
  const topBorder = isSelected
    ? Colors.RacingRedBright
    : isFocused
      ? Colors.TelemetryCyan
      : isUnlocked
        ? Colors.MetallicRim
        : hexWithAlpha(Colors.CarbonStroke, 0.65);

  return (
    <div
      role="button"
      tabIndex={0}
      data-testid={`map_card_${map.id}`}
      onClick={onFocus}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          onFocus();
        }
      }}
      className="w-full rounded-[15px] border px-2.5 py-2 flex items-center gap-2.5 cursor-pointer transition-all"
      style={{
        backgroundColor: isFocused ? Colors.CarbonElevated : Colors.CarbonPanel,
        borderColor: topBorder,
      }}
    >
      <div
        className="w-[76px] h-12 rounded-[10px] overflow-hidden border shrink-0"
        style={{ borderColor: Colors.MetallicRim }}
      >
        <MapPreviewCanvas map={map} />
      </div>

      <div className="min-w-0 flex-1">
        <div className="font-orbitron font-bold text-sm text-white truncate">{map.name}</div>
        <div className="flex items-center gap-1.5 text-[10px] font-rajdhani font-bold uppercase">
          <span style={{ color: diffMeta.accentColor }}>{diffMeta.label}</span>
          <span style={{ color: Colors.SteelMist }}>•</span>
          <span
            style={{
              color: isSelected
                ? Colors.EmeraldCheck
                : isUnlocked
                  ? Colors.SteelMist
                  : Colors.CoinGold,
            }}
          >
            {isSelected ? 'SELECTED' : isUnlocked ? 'UNLOCKED' : `${map.unlockCost} COINS`}
          </span>
        </div>
      </div>

      <button
        type="button"
        data-testid={`select_map_${map.id}`}
        disabled={isUnlocked ? isSelected : !canAfford}
        onClick={(e) => {
          e.stopPropagation();
          onActionClick();
        }}
        className="h-11 px-3.5 rounded-[11px] font-orbitron font-bold text-[11px] shrink-0 cursor-pointer disabled:cursor-not-allowed"
        style={{
          backgroundColor: isSelected
            ? hexWithAlpha(Colors.EmeraldCheck, 0.18)
            : isUnlocked
              ? Colors.RacingRed
              : canAfford
                ? Colors.CoinGold
                : Colors.CarbonVoid,
          color: isSelected
            ? Colors.EmeraldCheck
            : isUnlocked
              ? Colors.PureWhite
              : canAfford
                ? Colors.CarbonVoid
                : Colors.SteelMist,
        }}
      >
        {isSelected ? 'SELECTED' : isUnlocked ? 'SELECT' : 'BUY'}
      </button>
    </div>
  );
};

const MapShowcasePanel: React.FC<{
  map: GameMap;
  isUnlocked: boolean;
  isSelected: boolean;
  coinsAvailable: number;
  onActionClick: () => void;
  className?: string;
}> = ({
  map,
  isUnlocked,
  isSelected,
  coinsAvailable,
  onActionClick,
  className = '',
}) => {
  const canAfford = coinsAvailable >= map.unlockCost;
  const supportedWeather = WeatherCatalog.compatibleWeatherFor(map);
  const diffMeta = MAP_DIFFICULTY_META[map.difficulty];

  return (
    <div
      className={`flex flex-col overflow-hidden rounded-[22px] border-[1.5px] ${className}`}
      style={{
        backgroundColor: Colors.CarbonPanel,
        borderColor: isSelected ? Colors.RacingRedBright : Colors.MetallicRim,
        boxShadow: isSelected
          ? `0 14px 28px ${hexWithAlpha(Colors.RacingRed, 0.25)}`
          : `0 14px 28px ${hexWithAlpha(Colors.TelemetryCyan, 0.16)}`,
      }}
    >
      <div className="relative flex-1 min-h-[150px]">
        <MapPreviewCanvas map={map} className="w-full h-full" />

        <div
          className="pointer-events-none absolute bottom-0 inset-x-0 h-11"
          style={{
            background: `linear-gradient(180deg, transparent, ${hexWithAlpha(Colors.PitCharcoal, 0.9)})`,
          }}
        />

        <div
          className="absolute top-3 left-3 flex items-center gap-1.5 rounded-lg border px-2.5 py-1"
          style={{
            backgroundColor: hexWithAlpha(Colors.CarbonVoid, 0.85),
            borderColor: hexWithAlpha(diffMeta.accentColor, 0.7),
          }}
        >
          <span
            className="h-1.5 w-1.5 rounded-full"
            style={{ backgroundColor: diffMeta.accentColor }}
          />
          <span
            className="font-orbitron font-bold text-[10px]"
            style={{ color: diffMeta.accentColor }}
          >
            {`${diffMeta.label} • ${map.isNight ? 'NIGHT' : 'DAYLIGHT'}`}
          </span>
        </div>

        {isSelected ? (
          <div
            className="absolute top-3 right-3 flex items-center gap-1 rounded-lg px-2.5 py-1"
            style={{
              background: `linear-gradient(90deg, ${Colors.RacingRedDark}, ${Colors.RacingRedBright})`,
            }}
          >
            <CheckCircle2 size={14} className="text-white" />
            <span className="font-orbitron font-bold text-[10px] text-white">SELECTED</span>
          </div>
        ) : !isUnlocked ? (
          <div
            className="absolute top-3 right-3 flex items-center gap-1 rounded-lg border px-2.5 py-1"
            style={{
              backgroundColor: hexWithAlpha(Colors.CarbonVoid, 0.88),
              borderColor: hexWithAlpha(Colors.CoinGold, 0.7),
            }}
          >
            <Lock size={14} style={{ color: Colors.CoinGold }} />
            <span className="font-orbitron font-bold text-[10px]" style={{ color: Colors.CoinGold }}>
              {map.unlockCost} COINS
            </span>
          </div>
        ) : null}
      </div>

      <div
        className="px-4 py-3 space-y-2 border-t"
        style={{
          background: `linear-gradient(180deg, ${Colors.PitCharcoal}, ${Colors.CarbonVoid})`,
          borderColor: Colors.CarbonStroke,
        }}
      >
        <div>
          <div className="font-orbitron font-extrabold text-xl text-white">{map.name}</div>
          <div className="font-inter text-xs mt-0.5" style={{ color: Colors.SteelMist }}>
            {map.subtitle}
          </div>
        </div>

        <div className="flex flex-wrap gap-1.5">
          {supportedWeather.map((w) => (
            <span
              key={w}
              className="rounded-md border px-2 py-0.5 font-orbitron font-semibold text-[9px] uppercase"
              style={{
                backgroundColor: Colors.CarbonElevated,
                borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.45),
                color: Colors.TelemetryCyan,
              }}
            >
              {WEATHER_META[w].label}
            </span>
          ))}
        </div>

        <button
          type="button"
          data-testid="map_preview_action_button"
          disabled={isUnlocked ? isSelected : !canAfford}
          onClick={onActionClick}
          className="w-full h-12 rounded-xl font-orbitron font-bold text-xs cursor-pointer disabled:cursor-not-allowed"
          style={{
            backgroundColor: isSelected
              ? hexWithAlpha(Colors.EmeraldCheck, 0.18)
              : isUnlocked
                ? Colors.RacingRed
                : canAfford
                  ? Colors.CoinGold
                  : Colors.CarbonElevated,
            color: isSelected
              ? Colors.EmeraldCheck
              : isUnlocked
                ? Colors.PureWhite
                : canAfford
                  ? Colors.CarbonVoid
                  : Colors.SteelMist,
          }}
        >
          {isSelected
            ? 'SELECTED'
            : isUnlocked
              ? 'SELECT TRACK'
              : canAfford
                ? `UNLOCK TRACK (${map.unlockCost} COINS)`
                : `NEED ${map.unlockCost} COINS`}
        </button>
      </div>
    </div>
  );
};
