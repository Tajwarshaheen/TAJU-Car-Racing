import React, { useEffect, useState } from 'react';
import { Coins, Palette, Wrench } from 'lucide-react';
import { CarPreviewCanvas } from '../components/PreviewCanvases';
import {
  PerformanceStatBar,
  RacingGridBackground,
  ScreenTopBar,
  useAmbientMenuPhase,
} from '../components/RacingComponents';
import { CarCatalog } from '../data/catalogs';
import { CustomizationCatalog } from '../data/progression';
import { Colors, hexWithAlpha } from '../theme/colors';
import {
  CarCustomization,
  GameUiState,
  NEON_META,
  NeonColor,
  RIM_META,
  RimStyle,
  SPOILER_META,
  SpoilerStyle,
  UPGRADE_META,
  UpgradeType,
  WINDOW_TINT_META,
  WindowTint,
  defaultCarCustomization,
} from '../types/racing';

interface CarCustomizationScreenProps {
  uiState: GameUiState;
  onPurchaseOrSelectPaint: (carId: string, paintId: string) => void;
  onPurchaseOrSelectRim: (carId: string, rim: RimStyle) => void;
  onPurchaseOrSelectSpoiler: (carId: string, spoiler: SpoilerStyle) => void;
  onPurchaseOrSelectNeon: (carId: string, neon: NeonColor) => void;
  onPurchaseOrSelectWindowTint: (carId: string, tint: WindowTint) => void;
  onPurchaseUpgrade: (carId: string, type: UpgradeType) => void;
  onBackClick: () => void;
}

export const CarCustomizationScreen: React.FC<CarCustomizationScreenProps> = ({
  uiState,
  onPurchaseOrSelectPaint,
  onPurchaseOrSelectRim,
  onPurchaseOrSelectSpoiler,
  onPurchaseOrSelectNeon,
  onPurchaseOrSelectWindowTint,
  onPurchaseUpgrade,
  onBackClick,
}) => {
  const carId = uiState.selectedCarId;
  const baseCar = CarCatalog.getById(carId);
  const savedCustom = uiState.carCustomizations[carId] ?? defaultCarCustomization();
  const ambientPhase = useAmbientMenuPhase(true);

  const [activeTab, setActiveTab] = useState<'UPGRADES' | 'STYLING'>('UPGRADES');
  const [previewCustom, setPreviewCustom] = useState<CarCustomization>(savedCustom);

  useEffect(() => {
    setPreviewCustom(savedCustom);
  }, [carId, savedCustom]);

  const previewCar = CarCatalog.applyCustomization(baseCar, previewCustom);
  const allowedSpoilers = CustomizationCatalog.allowedSpoilersFor(baseCar);

  const upgradeTypes = Object.values(UpgradeType);
  const rimStyles = Object.values(RimStyle);
  const neonColors = Object.values(NeonColor);
  const windowTints = Object.values(WindowTint);

  return (
    <RacingGridBackground ambientPhase={ambientPhase} className="min-h-screen">
      <div className="w-full max-w-[1160px] mx-auto h-full flex flex-col px-4 sm:px-5 py-2.5 overflow-hidden">
        {/* Header */}
        <div className="flex items-center gap-3">
          <div className="flex-1 min-w-0">
            <ScreenTopBar
              title="CUSTOMIZE & UPGRADE"
              subtitle={baseCar.name.toUpperCase()}
              onBackClick={onBackClick}
              backTestId="customize_back_button"
            />
          </div>
          <div
            className="h-12 px-3.5 rounded-[13px] border flex items-center gap-1.5 shrink-0"
            style={{
              backgroundColor: Colors.CarbonPanel,
              borderColor: hexWithAlpha(Colors.CoinGold, 0.6),
            }}
          >
            <Coins size={16} style={{ color: Colors.CoinGold }} />
            <span
              data-testid="customize_coins"
              className="font-orbitron font-bold text-sm"
              style={{ color: Colors.CoinGold }}
            >
              {uiState.coins.toLocaleString('en-US')}
            </span>
          </div>
        </div>

        {/* Main Split */}
        <div className="mt-2.5 flex-1 min-h-0 flex flex-col md:flex-row gap-3.5 overflow-y-auto md:overflow-hidden">
          {/* Live Preview & Stats */}
          <div
            className="md:w-[45%] flex flex-col overflow-hidden rounded-[22px] border-[1.5px] min-h-[260px]"
            style={{
              backgroundColor: Colors.CarbonPanel,
              borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.55),
            }}
          >
            <div className="relative flex-1 min-h-[150px]" data-testid="customize_live_preview">
              <CarPreviewCanvas car={previewCar} ambientPhase={ambientPhase} className="w-full h-full" />
              <div
                className="absolute top-2.5 left-2.5 flex items-center gap-1.5 rounded-lg border px-2.5 py-1"
                style={{
                  backgroundColor: hexWithAlpha(Colors.CarbonVoid, 0.85),
                  borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.65),
                }}
              >
                <span
                  className="h-1.5 w-1.5 rounded-full"
                  style={{ backgroundColor: Colors.TelemetryCyan }}
                />
                <span
                  className="font-orbitron font-bold text-[10px]"
                  style={{ color: Colors.TelemetryCyan }}
                >
                  LIVE TUNING BAY
                </span>
              </div>
            </div>

            <div
              className="px-3.5 py-2.5 space-y-1.5 border-t"
              style={{
                background: `linear-gradient(180deg, ${Colors.PitCharcoal}, ${Colors.CarbonVoid})`,
                borderColor: Colors.CarbonStroke,
              }}
            >
              <div className="grid grid-cols-3 gap-2.5">
                <PerformanceStatBar label="SPEED" value={previewCar.topSpeedStat} color={Colors.RacingRedBright} largeReadout />
                <PerformanceStatBar label="ACCEL" value={previewCar.accelerationStat} color={Colors.CoinGold} largeReadout />
                <PerformanceStatBar label="BRAKE" value={previewCar.brakingStat} color={Colors.EmeraldCheck} largeReadout />
              </div>
              <div className="grid grid-cols-2 gap-2.5">
                <PerformanceStatBar label="HANDLING" value={previewCar.handlingStat} color={Colors.TelemetryCyan} largeReadout />
                <PerformanceStatBar label="NITRO" value={previewCar.nitroStat} color={Colors.NitroViolet} largeReadout />
              </div>
            </div>
          </div>

          {/* Right: Upgrades & Visual Styling Tabs */}
          <div
            className="flex-1 min-h-0 flex flex-col rounded-[22px] border-[1.5px] p-3.5"
            style={{
              backgroundColor: Colors.CarbonPanel,
              borderColor: Colors.MetallicRim,
            }}
          >
            <div className="grid grid-cols-2 gap-2.5 shrink-0">
              <TabButton
                label="PERFORMANCE"
                icon={Wrench}
                selected={activeTab === 'UPGRADES'}
                onClick={() => setActiveTab('UPGRADES')}
                testId="tab_upgrades"
              />
              <TabButton
                label="VISUAL STYLING"
                icon={Palette}
                selected={activeTab === 'STYLING'}
                onClick={() => setActiveTab('STYLING')}
                testId="tab_styling"
              />
            </div>

            <div className="mt-2.5 flex-1 overflow-y-auto pr-0.5">
              {activeTab === 'UPGRADES' ? (
                <div className="space-y-2.5">
                  {upgradeTypes.map((type) => {
                    const level =
                      type === UpgradeType.ENGINE
                        ? savedCustom.engineLevel
                        : type === UpgradeType.BRAKES
                          ? savedCustom.brakeLevel
                          : type === UpgradeType.HANDLING
                            ? savedCustom.handlingLevel
                            : savedCustom.nitroLevel;
                    const isMax = level >= CustomizationCatalog.MAX_UPGRADE_LEVEL;
                    const cost = CustomizationCatalog.upgradeCost(type, level);
                    const canAfford = uiState.coins >= cost;

                    return (
                      <div
                        key={type}
                        className="rounded-[15px] border px-3 py-2.5 flex items-center justify-between gap-2.5"
                        style={{
                          backgroundColor: Colors.CarbonElevated,
                          borderColor: isMax
                            ? hexWithAlpha(Colors.EmeraldCheck, 0.6)
                            : Colors.MetallicRim,
                        }}
                      >
                        <div className="min-w-0 flex-1">
                          <div className="font-orbitron font-bold text-sm text-white">
                            {UPGRADE_META[type].label}
                          </div>
                          <div className="mt-1.5 flex items-center gap-1 flex-wrap">
                            {[1, 2, 3, 4, 5].map((pip) => (
                              <span
                                key={pip}
                                className="h-[7px] w-6 rounded-full border"
                                style={{
                                  borderColor: Colors.CarbonStroke,
                                  background:
                                    pip <= level
                                      ? `linear-gradient(90deg, ${Colors.TelemetryCyan}, rgba(255,255,255,0.85))`
                                      : Colors.CarbonVoid,
                                }}
                              />
                            ))}
                            <span
                              className="ml-1.5 font-orbitron font-bold text-[10px]"
                              style={{ color: isMax ? Colors.EmeraldCheck : Colors.SteelMist }}
                            >
                              LV.{level}/{CustomizationCatalog.MAX_UPGRADE_LEVEL}
                            </span>
                          </div>
                        </div>

                        <button
                          type="button"
                          data-testid={`upgrade_${type.toLowerCase()}`}
                          disabled={isMax || !canAfford}
                          onClick={() => onPurchaseUpgrade(carId, type)}
                          className="h-11 px-3.5 rounded-[11px] font-orbitron font-bold text-xs shrink-0 cursor-pointer disabled:cursor-not-allowed"
                          style={{
                            backgroundColor: isMax
                              ? hexWithAlpha(Colors.EmeraldCheck, 0.2)
                              : canAfford
                                ? Colors.CoinGold
                                : Colors.CarbonVoid,
                            color: isMax
                              ? Colors.EmeraldCheck
                              : canAfford
                                ? Colors.CarbonVoid
                                : Colors.SteelMist,
                          }}
                        >
                          {isMax ? 'MAXED' : `${cost}c`}
                        </button>
                      </div>
                    );
                  })}
                </div>
              ) : (
                <div className="space-y-3">
                  <SectionSubHeader text="BODY PAINT (TAP TO PREVIEW)" />
                  <div className="flex gap-2 overflow-x-auto pb-1">
                    {CustomizationCatalog.paints.map((paint) => {
                      const key = CustomizationCatalog.optionKey(carId, 'paint', paint.id);
                      const owned =
                        paint.cost === 0 || uiState.purchasedCustomizationKeys.includes(key);
                      const equipped = savedCustom.paintId === paint.id;
                      const previewing = previewCustom.paintId === paint.id;
                      const swatch = paint.id === 'stock' ? baseCar.primaryColor : paint.primary;
                      return (
                        <StyleOptionChip
                          key={paint.id}
                          title={paint.label}
                          price={paint.cost}
                          owned={owned}
                          equipped={equipped}
                          previewing={previewing}
                          swatchColor={swatch}
                          canAfford={uiState.coins >= paint.cost}
                          testId={`paint_${paint.id}`}
                          onSelectOrBuy={() => {
                            setPreviewCustom((prev) => ({ ...prev, paintId: paint.id }));
                            if (owned || uiState.coins >= paint.cost) {
                              onPurchaseOrSelectPaint(carId, paint.id);
                            }
                          }}
                        />
                      );
                    })}
                  </div>

                  <SectionSubHeader text="WHEEL RIMS" />
                  <div className="flex gap-2 overflow-x-auto pb-1">
                    {rimStyles.map((rim) => {
                      const meta = RIM_META[rim];
                      const key = CustomizationCatalog.optionKey(carId, 'rim', rim);
                      const owned =
                        meta.cost === 0 || uiState.purchasedCustomizationKeys.includes(key);
                      const equipped = savedCustom.rimStyle === rim;
                      const previewing = previewCustom.rimStyle === rim;
                      return (
                        <StyleOptionChip
                          key={rim}
                          title={meta.label}
                          price={meta.cost}
                          owned={owned}
                          equipped={equipped}
                          previewing={previewing}
                          canAfford={uiState.coins >= meta.cost}
                          testId={`rim_${rim.toLowerCase()}`}
                          onSelectOrBuy={() => {
                            setPreviewCustom((prev) => ({ ...prev, rimStyle: rim }));
                            if (owned || uiState.coins >= meta.cost) {
                              onPurchaseOrSelectRim(carId, rim);
                            }
                          }}
                        />
                      );
                    })}
                  </div>

                  <SectionSubHeader text="AERO & SPOILERS" />
                  <div className="flex gap-2 overflow-x-auto pb-1">
                    {allowedSpoilers.map((spoiler) => {
                      const meta = SPOILER_META[spoiler];
                      const key = CustomizationCatalog.optionKey(carId, 'spoiler', spoiler);
                      const owned =
                        spoiler === baseCar.spoilerStyle ||
                        uiState.purchasedCustomizationKeys.includes(key);
                      const currentSpoiler = savedCustom.spoilerOverride ?? baseCar.spoilerStyle;
                      const previewSpoiler = previewCustom.spoilerOverride ?? baseCar.spoilerStyle;
                      return (
                        <StyleOptionChip
                          key={spoiler}
                          title={meta.label}
                          price={meta.cost}
                          owned={owned}
                          equipped={currentSpoiler === spoiler}
                          previewing={previewSpoiler === spoiler}
                          canAfford={uiState.coins >= meta.cost}
                          testId={`spoiler_${spoiler.toLowerCase()}`}
                          onSelectOrBuy={() => {
                            setPreviewCustom((prev) => ({ ...prev, spoilerOverride: spoiler }));
                            if (owned || uiState.coins >= meta.cost) {
                              onPurchaseOrSelectSpoiler(carId, spoiler);
                            }
                          }}
                        />
                      );
                    })}
                  </div>

                  <SectionSubHeader text="NEON UNDERGLOW" />
                  <div className="flex gap-2 overflow-x-auto pb-1">
                    {neonColors.map((neon) => {
                      const meta = NEON_META[neon];
                      const key = CustomizationCatalog.optionKey(carId, 'neon', neon);
                      const owned =
                        meta.cost === 0 || uiState.purchasedCustomizationKeys.includes(key);
                      return (
                        <StyleOptionChip
                          key={neon}
                          title={meta.label}
                          price={meta.cost}
                          owned={owned}
                          equipped={savedCustom.neonColor === neon}
                          previewing={previewCustom.neonColor === neon}
                          swatchColor={meta.color ?? Colors.CarbonVoid}
                          canAfford={uiState.coins >= meta.cost}
                          testId={`neon_${neon.toLowerCase()}`}
                          onSelectOrBuy={() => {
                            setPreviewCustom((prev) => ({ ...prev, neonColor: neon }));
                            if (owned || uiState.coins >= meta.cost) {
                              onPurchaseOrSelectNeon(carId, neon);
                            }
                          }}
                        />
                      );
                    })}
                  </div>

                  <SectionSubHeader text="WINDOW TINT" />
                  <div className="flex gap-2 overflow-x-auto pb-1">
                    {windowTints.map((tint) => {
                      const meta = WINDOW_TINT_META[tint];
                      const key = CustomizationCatalog.optionKey(carId, 'tint', tint);
                      const owned =
                        meta.cost === 0 || uiState.purchasedCustomizationKeys.includes(key);
                      return (
                        <StyleOptionChip
                          key={tint}
                          title={meta.label}
                          price={meta.cost}
                          owned={owned}
                          equipped={savedCustom.windowTint === tint}
                          previewing={previewCustom.windowTint === tint}
                          canAfford={uiState.coins >= meta.cost}
                          testId={`tint_${tint.toLowerCase()}`}
                          onSelectOrBuy={() => {
                            setPreviewCustom((prev) => ({ ...prev, windowTint: tint }));
                            if (owned || uiState.coins >= meta.cost) {
                              onPurchaseOrSelectWindowTint(carId, tint);
                            }
                          }}
                        />
                      );
                    })}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
      </div>
    </RacingGridBackground>
  );
};

const TabButton: React.FC<{
  label: string;
  icon: React.FC<{ size?: number; className?: string }>;
  selected: boolean;
  onClick: () => void;
  testId: string;
}> = ({ label, icon: Icon, selected, onClick, testId }) => (
  <button
    type="button"
    data-testid={testId}
    onClick={onClick}
    className="h-12 rounded-xl border flex items-center justify-center gap-1.5 font-orbitron font-bold text-[11px] tracking-wider text-white cursor-pointer"
    style={{
      background: selected
        ? `linear-gradient(135deg, ${Colors.RacingRedDark}, ${Colors.RacingRed}, ${Colors.RacingRedBright})`
        : `linear-gradient(180deg, ${Colors.CarbonElevated}, ${Colors.CarbonPanel})`,
      borderColor: selected ? Colors.RacingRedBright : Colors.MetallicRim,
    }}
  >
    <Icon size={16} />
    <span className="truncate">{label}</span>
  </button>
);

const SectionSubHeader: React.FC<{ text: string }> = ({ text }) => (
  <div className="flex items-center gap-1.5">
    <span
      className="h-[2.5px] w-2.5 rounded-full"
      style={{ backgroundColor: Colors.TelemetryCyan }}
    />
    <span
      className="font-rajdhani font-bold uppercase"
      style={{ fontSize: '10px', letterSpacing: '1.2px', color: Colors.TelemetryCyan }}
    >
      {text}
    </span>
  </div>
);

const StyleOptionChip: React.FC<{
  title: string;
  price: number;
  owned: boolean;
  equipped: boolean;
  previewing: boolean;
  canAfford: boolean;
  testId: string;
  swatchColor?: string;
  onSelectOrBuy: () => void;
}> = ({
  title,
  price,
  owned,
  equipped,
  previewing,
  canAfford,
  testId,
  swatchColor,
  onSelectOrBuy,
}) => {
  const borderColor = equipped
    ? Colors.EmeraldCheck
    : previewing
      ? Colors.TelemetryCyan
      : Colors.MetallicRim;

  return (
    <button
      type="button"
      data-testid={testId}
      onClick={onSelectOrBuy}
      className="shrink-0 rounded-[13px] border px-3 py-2 flex items-center gap-2 text-left cursor-pointer"
      style={{
        backgroundColor: Colors.CarbonElevated,
        borderColor,
        borderWidth: equipped || previewing ? '1.5px' : '1px',
      }}
    >
      {swatchColor && (
        <span
          className="h-[18px] w-[18px] rounded-full border border-white/50 shrink-0"
          style={{ backgroundColor: swatchColor }}
        />
      )}
      <div>
        <div className="font-orbitron font-bold text-[11px] text-white whitespace-nowrap">
          {title}
        </div>
        <div
          className="font-rajdhani font-bold text-[10px] whitespace-nowrap"
          style={{
            color: equipped
              ? Colors.EmeraldCheck
              : owned
                ? Colors.TelemetryCyan
                : canAfford
                  ? Colors.CoinGold
                  : Colors.SteelMist,
          }}
        >
          {equipped
            ? 'EQUIPPED'
            : owned
              ? 'OWNED'
              : canAfford
                ? `BUY ${price}c`
                : `${price}c (NEED COINS)`}
        </div>
      </div>
    </button>
  );
};
