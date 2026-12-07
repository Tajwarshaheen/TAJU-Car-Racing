import React, { useState } from 'react';
import { Car, CheckCircle2, Coins, Lock, Map as MapIcon } from 'lucide-react';
import { CarPreviewCanvas } from '../components/PreviewCanvases';
import {
  PerformanceStatBar,
  RacingGridBackground,
  ScreenTopBar,
  useAmbientMenuPhase,
} from '../components/RacingComponents';
import { CarCatalog, MapCatalog } from '../data/catalogs';
import { Colors, hexWithAlpha } from '../theme/colors';
import { GameUiState, RaceCar } from '../types/racing';

interface GarageScreenProps {
  uiState: GameUiState;
  onSelectCar: (carId: string) => void;
  onPurchaseCar: (carId: string) => void;
  onOpenCustomizeClick: () => void;
  onOpenMapsClick: () => void;
  onBackClick: () => void;
}

export const GarageScreen: React.FC<GarageScreenProps> = ({
  uiState,
  onSelectCar,
  onPurchaseCar,
  onOpenCustomizeClick,
  onOpenMapsClick,
  onBackClick,
}) => {
  const [selectedCategory, setSelectedCategory] = useState<string>('All');
  const [focusedCarId, setFocusedCarId] = useState<string>(uiState.selectedCarId);
  const ambientPhase = useAmbientMenuPhase(true);

  const activeMap = MapCatalog.getById(uiState.selectedMapId);
  const unlockedCarsCount = CarCatalog.cars.filter((c) =>
    uiState.unlockedCarIds.includes(c.id)
  ).length;
  const filteredCars = (
    selectedCategory === 'All'
      ? CarCatalog.cars
      : CarCatalog.cars.filter((c) => c.category === selectedCategory)
  ).map((car) => CarCatalog.getCustomizedCar(uiState, car.id));

  const focusedCar =
    filteredCars.find((c) => c.id === focusedCarId) ??
    filteredCars[0] ??
    CarCatalog.getCustomizedCar(uiState);

  const focusedUnlocked = uiState.unlockedCarIds.includes(focusedCar.id);
  const focusedSelected = focusedCar.id === uiState.selectedCarId;

  return (
    <RacingGridBackground ambientPhase={ambientPhase} className="min-h-screen">
      <div className="w-full max-w-[1160px] mx-auto h-full flex flex-col px-4 sm:px-5 py-2.5 overflow-hidden">
        {/* Top Header */}
        <div className="flex flex-wrap items-center gap-2.5">
          <div className="flex-1 min-w-[240px]">
            <ScreenTopBar
              title="TAJU GARAGE"
              subtitle="15 STREET, MUSCLE, SUPERCAR & PROTO SPEC"
              onBackClick={onBackClick}
              backTestId="garage_back_button"
            />
          </div>

          <button
            type="button"
            data-testid="garage_maps_button"
            onClick={onOpenMapsClick}
            className="h-12 px-3 rounded-[13px] border flex items-center gap-1.5 cursor-pointer hover:bg-white/5"
            style={{
              backgroundColor: Colors.CarbonElevated,
              borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.7),
            }}
          >
            <MapIcon size={16} style={{ color: Colors.TelemetryCyan }} />
            <span className="font-orbitron font-bold text-[11px] text-white">
              {activeMap.name}
            </span>
          </button>

          <div
            className="h-12 px-3 rounded-[13px] border flex items-center gap-3"
            style={{
              backgroundColor: Colors.CarbonPanel,
              borderColor: Colors.MetallicRim,
            }}
          >
            <div className="flex items-center gap-1">
              <Car size={16} style={{ color: Colors.RacingRedBright }} />
              <span className="font-orbitron font-bold text-xs text-white">
                {unlockedCarsCount}/{CarCatalog.cars.length}
              </span>
            </div>
            <div className="flex items-center gap-1">
              <Coins size={16} style={{ color: Colors.CoinGold }} />
              <span className="font-orbitron font-bold text-xs" style={{ color: Colors.CoinGold }}>
                {uiState.coins.toLocaleString('en-US')}
              </span>
            </div>
          </div>
        </div>

        {/* Category Filter Chips */}
        <div className="mt-2 flex items-center gap-2 overflow-x-auto pb-1 shrink-0">
          {CarCatalog.categories.map((category) => {
            const isSelectedChip = category === selectedCategory;
            return (
              <button
                key={category}
                type="button"
                data-testid={`garage_filter_${category.toLowerCase()}`}
                onClick={() => setSelectedCategory(category)}
                className="h-11 px-3.5 rounded-xl border shrink-0 font-orbitron font-bold text-[11px] uppercase tracking-wider transition-all cursor-pointer"
                style={{
                  background: isSelectedChip
                    ? `linear-gradient(135deg, ${Colors.RacingRedDark}, ${Colors.RacingRed}, ${Colors.RacingRedBright})`
                    : `linear-gradient(180deg, ${hexWithAlpha(Colors.CarbonElevated, 0.85)}, ${Colors.CarbonPanel})`,
                  borderColor: isSelectedChip ? Colors.RacingRedBright : Colors.MetallicRim,
                  color: isSelectedChip ? Colors.PureWhite : Colors.SteelMist,
                }}
              >
                {category}
              </button>
            );
          })}
        </div>

        {/* Main Split Layout (or stacked on narrow mobile) */}
        <div className="mt-2.5 flex-1 min-h-0 flex flex-col md:flex-row gap-3.5 overflow-y-auto md:overflow-hidden">
          {/* Left Roster List */}
          <div className="md:w-[45%] flex flex-col gap-2.5 md:overflow-y-auto pr-0.5">
            {filteredCars.map((car) => {
              const isUnlocked = uiState.unlockedCarIds.includes(car.id);
              const isSelected = car.id === uiState.selectedCarId;
              const isFocused = car.id === focusedCar.id;
              return (
                <GarageRosterTile
                  key={car.id}
                  car={car}
                  isUnlocked={isUnlocked}
                  isSelected={isSelected}
                  isFocused={isFocused}
                  coinsAvailable={uiState.coins}
                  onFocus={() => setFocusedCarId(car.id)}
                  onActionClick={() => {
                    setFocusedCarId(car.id);
                    if (isUnlocked) onSelectCar(car.id);
                    else onPurchaseCar(car.id);
                  }}
                />
              );
            })}
          </div>

          {/* Right Showcase Panel */}
          <GarageShowcasePanel
            car={focusedCar}
            isUnlocked={focusedUnlocked}
            isSelected={focusedSelected}
            coinsAvailable={uiState.coins}
            ambientPhase={ambientPhase}
            onActionClick={() => {
              if (focusedUnlocked) onSelectCar(focusedCar.id);
              else onPurchaseCar(focusedCar.id);
            }}
            onCustomizeClick={() => {
              if (focusedUnlocked) {
                onSelectCar(focusedCar.id);
                onOpenCustomizeClick();
              }
            }}
            className="flex-1 min-h-[340px]"
          />
        </div>
      </div>
    </RacingGridBackground>
  );
};

const GarageRosterTile: React.FC<{
  car: RaceCar;
  isUnlocked: boolean;
  isSelected: boolean;
  isFocused: boolean;
  coinsAvailable: number;
  onFocus: () => void;
  onActionClick: () => void;
}> = ({
  car,
  isUnlocked,
  isSelected,
  isFocused,
  coinsAvailable,
  onFocus,
  onActionClick,
}) => {
  const canAfford = coinsAvailable >= car.unlockCost;
  const topBorder = isSelected
    ? Colors.RacingRedBright
    : isFocused
      ? Colors.TelemetryCyan
      : isUnlocked
        ? Colors.MetallicRim
        : hexWithAlpha(Colors.CarbonStroke, 0.7);

  return (
    <div
      role="button"
      tabIndex={0}
      data-testid={`garage_car_${car.id}`}
      onClick={onFocus}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          onFocus();
        }
      }}
      className="w-full rounded-[15px] border px-3 py-2.5 flex items-center gap-2.5 cursor-pointer transition-all"
      style={{
        backgroundColor: isFocused ? Colors.CarbonElevated : Colors.CarbonPanel,
        borderColor: topBorder,
        backgroundImage: `linear-gradient(90deg, ${hexWithAlpha(car.primaryColor, isFocused ? 0.14 : 0.06)}, transparent)`,
      }}
    >
      {/* Paint swatch */}
      <div
        className="w-2 h-[42px] rounded shrink-0 border border-white/25"
        style={{
          background: `linear-gradient(180deg, ${car.primaryColor}, ${car.stripeColor})`,
        }}
      />

      <div className="min-w-0 flex-1">
        <div className="font-orbitron font-bold text-sm text-white truncate">{car.name}</div>
        <div className="flex items-center gap-1.5 text-[10px] font-rajdhani font-bold uppercase">
          <span style={{ color: Colors.TelemetryCyan }}>{car.category}</span>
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
            {isSelected ? 'SELECTED' : isUnlocked ? 'UNLOCKED' : `${car.unlockCost} COINS`}
          </span>
        </div>
      </div>

      <button
        type="button"
        data-testid={`select_car_${car.id}`}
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

const GarageShowcasePanel: React.FC<{
  car: RaceCar;
  isUnlocked: boolean;
  isSelected: boolean;
  coinsAvailable: number;
  ambientPhase: number;
  onActionClick: () => void;
  onCustomizeClick: () => void;
  className?: string;
}> = ({
  car,
  isUnlocked,
  isSelected,
  coinsAvailable,
  ambientPhase,
  onActionClick,
  onCustomizeClick,
  className = '',
}) => {
  const canAfford = coinsAvailable >= car.unlockCost;

  return (
    <div
      className={`flex flex-col overflow-hidden rounded-[22px] border-[1.5px] ${className}`}
      style={{
        backgroundColor: Colors.CarbonPanel,
        borderColor: isSelected ? Colors.RacingRedBright : Colors.MetallicRim,
        boxShadow: isSelected
          ? `0 14px 30px ${hexWithAlpha(Colors.RacingRed, 0.3)}`
          : '0 14px 28px rgba(0,0,0,0.45)',
      }}
    >
      <div className="relative flex-1 min-h-[160px]">
        <CarPreviewCanvas car={car} ambientPhase={ambientPhase} className="w-full h-full" />

        <div
          className="pointer-events-none absolute bottom-0 inset-x-0 h-12"
          style={{
            background: `linear-gradient(180deg, transparent, ${hexWithAlpha(Colors.PitCharcoal, 0.85)})`,
          }}
        />

        <div
          className="absolute top-3 left-3 flex items-center gap-1.5 rounded-lg border px-2.5 py-1"
          style={{
            backgroundColor: hexWithAlpha(Colors.CarbonVoid, 0.85),
            borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.5),
          }}
        >
          <span
            className="h-1.5 w-1.5 rounded-full"
            style={{ backgroundColor: Colors.TelemetryCyan }}
          />
          <span
            className="font-orbitron font-bold uppercase text-[10px]"
            style={{ color: Colors.TelemetryCyan }}
          >
            {car.category}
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
              borderColor: hexWithAlpha(Colors.CoinGold, 0.65),
            }}
          >
            <Lock size={14} style={{ color: Colors.CoinGold }} />
            <span className="font-orbitron font-bold text-[10px]" style={{ color: Colors.CoinGold }}>
              {car.unlockCost} COINS
            </span>
          </div>
        ) : null}
      </div>

      <div
        className="px-4 py-3 space-y-2.5 border-t"
        style={{
          background: `linear-gradient(180deg, ${Colors.PitCharcoal}, ${Colors.CarbonVoid})`,
          borderColor: Colors.CarbonStroke,
        }}
      >
        <div className="font-orbitron font-extrabold text-[19px] text-white truncate">
          {car.name}
        </div>

        <div className="grid grid-cols-3 gap-2.5">
          <PerformanceStatBar label="SPEED" value={car.topSpeedStat} color={Colors.RacingRedBright} largeReadout />
          <PerformanceStatBar label="ACCEL" value={car.accelerationStat} color={Colors.CoinGold} largeReadout />
          <PerformanceStatBar label="BRAKE" value={car.brakingStat} color={Colors.EmeraldCheck} largeReadout />
        </div>
        <div className="grid grid-cols-2 gap-2.5">
          <PerformanceStatBar label="HANDLING" value={car.handlingStat} color={Colors.TelemetryCyan} largeReadout />
          <PerformanceStatBar label="NITRO" value={car.nitroStat} color={Colors.NitroViolet} largeReadout />
        </div>

        <div className="flex items-center gap-2 pt-0.5">
          <button
            type="button"
            data-testid="garage_preview_action_button"
            disabled={isUnlocked ? isSelected : !canAfford}
            onClick={onActionClick}
            className="flex-1 h-12 rounded-xl font-orbitron font-bold text-xs cursor-pointer disabled:cursor-not-allowed"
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
                ? 'SELECT CAR'
                : canAfford
                  ? `UNLOCK (${car.unlockCost}c)`
                  : `NEED ${car.unlockCost}c`}
          </button>

          {isUnlocked && (
            <button
              type="button"
              data-testid="garage_customize_button"
              onClick={onCustomizeClick}
              className="flex-1 h-12 rounded-xl border font-orbitron font-bold text-xs cursor-pointer hover:bg-amber-400/10"
              style={{
                backgroundColor: Colors.CarbonElevated,
                borderColor: hexWithAlpha(Colors.CoinGold, 0.7),
                color: Colors.CoinGold,
              }}
            >
              CUSTOMIZE
            </button>
          )}
        </div>
      </div>
    </div>
  );
};
