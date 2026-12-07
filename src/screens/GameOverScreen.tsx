import React from 'react';
import { Car, Coins, Gauge, Home, RotateCcw, Trophy } from 'lucide-react';
import {
  RacingGridBackground,
  TajuPrimaryButton,
  TajuSecondaryButton,
  TelemetryStatCard,
  useAmbientMenuPhase,
} from '../components/RacingComponents';
import { MapCatalog } from '../data/catalogs';
import { Colors, hexWithAlpha } from '../theme/colors';
import {
  GAME_MODE_META,
  GameUiState,
  RACE_OUTCOME_TITLE,
  RaceOutcome,
} from '../types/racing';

interface GameOverScreenProps {
  uiState: GameUiState;
  onRetryClick: () => void;
  onMainMenuClick: () => void;
}

export const GameOverScreen: React.FC<GameOverScreenProps> = ({
  uiState,
  onRetryClick,
  onMainMenuClick,
}) => {
  const sessionMap = MapCatalog.getById(uiState.lastSessionMapId);
  const isVictory =
    uiState.lastSessionOutcome === RaceOutcome.COMPLETED ||
    uiState.lastSessionOutcome === RaceOutcome.FREE_ENDED;
  const accentBorder = isVictory ? Colors.EmeraldCheck : Colors.RacingRed;
  const accentText = isVictory ? Colors.EmeraldCheck : Colors.RacingRedBright;
  const ambientPhase = useAmbientMenuPhase(true);

  const modeMeta = GAME_MODE_META[uiState.lastSessionMode];
  const outcomeTitle = RACE_OUTCOME_TITLE[uiState.lastSessionOutcome];

  const distanceDisplay =
    uiState.lastSessionTargetMeters > 0
      ? `${uiState.lastSessionDistance} / ${uiState.lastSessionTargetMeters}m`
      : `${uiState.lastSessionDistance}m`;
  const coinsDisplay =
    uiState.lastSessionModeBonusCoins > 0
      ? `+${uiState.lastSessionCoins} (+${uiState.lastSessionModeBonusCoins})`
      : `+${uiState.lastSessionCoins}`;

  return (
    <RacingGridBackground ambientPhase={ambientPhase} className="min-h-screen">
      <div className="w-full h-full flex items-center justify-center p-4 overflow-y-auto">
        <div
          data-testid="game_over_card"
          className="w-full max-w-[840px] rounded-[24px] border-[1.5px] overflow-hidden shadow-2xl"
          style={{
            background: `linear-gradient(180deg, ${Colors.PitCharcoal}, ${Colors.CarbonPanel})`,
            borderColor: hexWithAlpha(accentBorder, 0.9),
            boxShadow: `0 18px 40px ${hexWithAlpha(accentBorder, 0.35)}`,
          }}
        >
          <div className="p-5 sm:p-6 flex flex-col md:flex-row gap-5 items-center">
            {/* Left Side: Outcome Header + Notifications + Actions */}
            <div className="w-full md:flex-[0.95] flex flex-col items-center text-center">
              <div className="flex items-center gap-1.5 flex-wrap justify-center">
                <span
                  className="rounded-full px-2.5 py-1 font-orbitron font-extrabold text-[10px] uppercase"
                  style={{
                    backgroundColor: hexWithAlpha(modeMeta.accentColor, 0.22),
                    color: modeMeta.accentColor,
                  }}
                >
                  {modeMeta.title}
                </span>
                {(uiState.isNewBestScore || uiState.isNewBestDistance) && (
                  <span
                    className="rounded-full px-2.5 py-1 font-orbitron font-extrabold text-[10px] uppercase"
                    style={{
                      backgroundColor: Colors.CoinGold,
                      color: Colors.CarbonVoid,
                    }}
                  >
                    NEW RECORD
                  </span>
                )}
              </div>

              <h1 className="mt-2.5 font-orbitron font-extrabold text-[22px] text-white">
                {outcomeTitle}
              </h1>
              <p
                className="mt-1 font-rajdhani font-semibold uppercase text-xs"
                style={{ color: accentText }}
              >
                {`${sessionMap.name.toUpperCase()} • SESSION TELEMETRY`}
              </p>

              {uiState.newlyCompletedNotifications.length > 0 && (
                <div className="w-full mt-2.5">
                  <NotificationsBanner notifications={uiState.newlyCompletedNotifications} />
                </div>
              )}

              <div className="w-full mt-4 space-y-2.5">
                <TajuPrimaryButton
                  text="RACE AGAIN"
                  icon={RotateCcw}
                  onClick={onRetryClick}
                  testId="gameover_retry_button"
                  height={60}
                />
                <TajuSecondaryButton
                  text="MAIN MENU"
                  icon={Home}
                  onClick={onMainMenuClick}
                  testId="gameover_menu_button"
                />
              </div>
            </div>

            {/* Right Side: 2x2 Race Results Telemetry Grid + Micro Badges */}
            <div className="w-full md:flex-[1.15] space-y-2.5">
              <div className="grid grid-cols-2 gap-2.5">
                <TelemetryStatCard
                  label="SESSION SCORE"
                  value={String(uiState.lastSessionScore)}
                  icon={Gauge}
                  accentColor={Colors.RacingRedBright}
                  testId="gameover_session_score"
                />
                <TelemetryStatCard
                  label="DISTANCE"
                  value={distanceDisplay}
                  icon={Car}
                  accentColor={Colors.TelemetryCyan}
                  testId="gameover_distance"
                />
                <TelemetryStatCard
                  label="BEST SCORE"
                  value={String(uiState.bestScore)}
                  icon={Trophy}
                  accentColor={accentText}
                  testId="gameover_best_score"
                />
                <TelemetryStatCard
                  label="COINS EARNED"
                  value={coinsDisplay}
                  icon={Coins}
                  accentColor={Colors.CoinGold}
                  testId="gameover_coins"
                />
              </div>

              <div className="grid grid-cols-3 gap-2">
                <ResultMiniPill
                  label="OVERTAKES"
                  value={String(uiState.lastSessionOvertakes)}
                  accent={Colors.TelemetryCyan}
                />
                <ResultMiniPill
                  label="NEAR MISS"
                  value={String(uiState.lastSessionNearMisses)}
                  accent={Colors.CoinGold}
                />
                <ResultMiniPill
                  label="TOP SPEED"
                  value={`${uiState.lastSessionMaxSpeed} KM/H`}
                  accent={Colors.RacingRedBright}
                />
              </div>
            </div>
          </div>
        </div>
      </div>
    </RacingGridBackground>
  );
};

const ResultMiniPill: React.FC<{ label: string; value: string; accent: string }> = ({
  label,
  value,
  accent,
}) => (
  <div
    className="rounded-[13px] border px-2 py-1.5 text-center"
    style={{
      backgroundColor: Colors.CarbonElevated,
      borderColor: Colors.MetallicRim,
    }}
  >
    <div className="font-rajdhani font-semibold text-[9px]" style={{ color: Colors.SteelMist }}>
      {label}
    </div>
    <div className="font-orbitron font-extrabold text-[13px] truncate" style={{ color: accent }}>
      {value}
    </div>
  </div>
);

const NotificationsBanner: React.FC<{ notifications: string[] }> = ({ notifications }) => (
  <div
    data-testid="gameover_notifications_banner"
    className="rounded-[13px] border px-3 py-2 text-left space-y-0.5"
    style={{
      backgroundColor: hexWithAlpha(Colors.EmeraldCheck, 0.14),
      borderColor: hexWithAlpha(Colors.EmeraldCheck, 0.7),
    }}
  >
    <div
      className="font-orbitron font-extrabold text-[10px]"
      style={{ color: Colors.EmeraldCheck }}
    >
      REWARDS UNLOCKED
    </div>
    {notifications.slice(0, 3).map((note, idx) => (
      <div key={idx} className="font-inter text-[11px] text-white">
        • {note}
      </div>
    ))}
  </div>
);
