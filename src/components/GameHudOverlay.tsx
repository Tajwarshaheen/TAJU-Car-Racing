import React from 'react';
import {
  ArrowLeft,
  Coins,
  Pause,
  Play,
  Timer,
  Video,
  Zap,
  LucideIcon,
} from 'lucide-react';
import { RacingSessionState } from '../game/RacingEngine';
import { Colors, hexWithAlpha } from '../theme/colors';
import {
  CAMERA_MODE_META,
  CameraMode,
  GAME_MODE_META,
  GameMode,
  WEATHER_META,
} from '../types/racing';

interface GameHudOverlayProps {
  mapName: string;
  sessionState: RacingSessionState;
  cameraMode: CameraMode;
  isPaused: boolean;
  onBackClick: () => void;
  onCycleCamera: () => void;
  onTogglePause: () => void;
  className?: string;
}

export const GameHudOverlay: React.FC<GameHudOverlayProps> = ({
  mapName,
  sessionState,
  cameraMode,
  isPaused,
  onBackClick,
  onCycleCamera,
  onTogglePause,
  className = '',
}) => {
  const distanceMeters = Math.trunc(sessionState.distanceMeters);
  const hasTarget = sessionState.targetDistanceMeters > 0;
  const hasTimer =
    sessionState.gameMode === GameMode.CAREER ||
    sessionState.gameMode === GameMode.TIME_TRIAL ||
    sessionState.gameMode === GameMode.TRAFFIC_CHALLENGE;

  const modeMeta = GAME_MODE_META[sessionState.gameMode];
  const weatherMeta = WEATHER_META[sessionState.weather];
  const cameraMeta = CAMERA_MODE_META[cameraMode];

  const showCountdown =
    sessionState.countdownSecondsRemaining > 0 || sessionState.countdownGoBannerTimer > 0;
  const countdownLabel =
    sessionState.countdownSecondsRemaining > 0
      ? String(Math.max(1, Math.min(3, Math.ceil(sessionState.countdownSecondsRemaining / 0.8))))
      : 'GO!';
  const countdownColor = countdownLabel === 'GO!' ? Colors.EmeraldCheck : Colors.CoinGold;

  return (
    <div className={`w-full flex flex-col items-center pointer-events-none ${className}`}>
      <div className="w-full px-3.5 py-2 flex items-start justify-between gap-2 flex-wrap">
        {/* Top-Left: Back + Live Score/Distance/Overtakes/Coins */}
        <div className="flex items-center gap-1.5 flex-wrap pointer-events-auto">
          <button
            type="button"
            data-testid="hud_back_button"
            aria-label="Back"
            onClick={onBackClick}
            className="flex h-11 w-11 items-center justify-center rounded-xl border cursor-pointer active:scale-95 transition-transform"
            style={{
              backgroundColor: hexWithAlpha(Colors.CarbonPanel, 0.88),
              borderColor: Colors.CarbonStroke,
            }}
          >
            <ArrowLeft size={18} className="text-white" />
          </button>

          <HudMetricPill
            label="SCORE"
            value={String(sessionState.score)}
            accent={Colors.RacingRedBright}
            testId="hud_score_value"
          />
          <HudMetricPill
            label={hasTarget ? 'GOAL' : 'DIST'}
            value={
              hasTarget
                ? `${distanceMeters}/${Math.trunc(sessionState.targetDistanceMeters)}m`
                : `${distanceMeters}m`
            }
            accent={hasTarget ? Colors.EmeraldCheck : Colors.PureWhite}
            testId="hud_distance_value"
          />
          {(sessionState.gameMode === GameMode.TRAFFIC_CHALLENGE ||
            sessionState.overtakesCount > 0) && (
            <HudMetricPill
              label="PASS"
              value={String(sessionState.overtakesCount)}
              accent={Colors.TelemetryCyan}
              testId="hud_overtakes_value"
            />
          )}
          <HudMetricPill
            label="COINS"
            value={String(sessionState.coinsCollected)}
            icon={Coins}
            accent={Colors.CoinGold}
            testId="hud_coins_value"
          />
        </div>

        {/* Top-Center: Active Track + Weather + Timer + Callouts */}
        <div className="flex flex-col items-center gap-1 mx-auto">
          <div className="flex items-center gap-1.5 flex-wrap justify-center">
            <div
              className="rounded-[10px] border px-2.5 py-1.5"
              style={{
                backgroundColor: hexWithAlpha(Colors.CarbonPanel, 0.82),
                borderColor: hexWithAlpha(modeMeta.accentColor, 0.55),
              }}
            >
              <span
                data-testid="hud_map_name"
                className="font-orbitron font-bold uppercase block"
                style={{
                  fontSize: '9px',
                  letterSpacing: '1px',
                  color: Colors.TelemetryCyan,
                }}
              >
                {`${modeMeta.title.toUpperCase()} • ${mapName.toUpperCase()} • ${weatherMeta.label.toUpperCase()}`}
              </span>
            </div>

            {hasTimer && (
              <TimerBadge seconds={Math.max(0, Math.ceil(sessionState.remainingTimeSeconds))} />
            )}
          </div>

          {sessionState.checkpointBannerTimer > 0 && sessionState.checkpointMessage && (
            <div
              className="rounded-lg border px-2.5 py-0.5"
              style={{
                backgroundColor: hexWithAlpha(Colors.CarbonPanel, 0.9),
                borderColor: Colors.EmeraldCheck,
              }}
            >
              <span
                className="font-orbitron font-extrabold text-[11px]"
                style={{ color: Colors.EmeraldCheck }}
              >
                {sessionState.checkpointMessage}
              </span>
            </div>
          )}

          {sessionState.nearMissBannerTimer > 0 && sessionState.lastNearMissBonus > 0 && (
            <div
              className="rounded-lg border px-2.5 py-0.5"
              style={{
                backgroundColor: hexWithAlpha(Colors.CarbonPanel, 0.9),
                borderColor: hexWithAlpha(Colors.CoinGold, 0.85),
              }}
            >
              <span
                data-testid="hud_near_miss_banner"
                className="font-orbitron font-extrabold text-[10px] tracking-wider"
                style={{ color: Colors.CoinGold }}
              >
                {`NEAR MISS${sessionState.nearMissCombo > 1 ? ` x${sessionState.nearMissCombo}` : ''} +${sessionState.lastNearMissBonus}`}
              </span>
            </div>
          )}
        </div>

        {/* Top-Right: Camera Switch + Pause */}
        <div className="flex items-center gap-1.5 pointer-events-auto">
          <button
            type="button"
            data-testid="camera_switch_button"
            onClick={onCycleCamera}
            className="h-11 px-2.5 rounded-xl border flex items-center gap-1.5 cursor-pointer active:scale-95 transition-transform"
            style={{
              backgroundColor: hexWithAlpha(Colors.CarbonPanel, 0.88),
              borderColor: hexWithAlpha(Colors.TelemetryCyan, 0.55),
            }}
          >
            <Video size={16} style={{ color: Colors.TelemetryCyan }} />
            <span className="font-orbitron font-bold text-[10px] text-white">
              {cameraMeta.shortLabel}
            </span>
          </button>

          <button
            type="button"
            data-testid="hud_pause_button"
            aria-label={isPaused ? 'Resume' : 'Pause'}
            onClick={onTogglePause}
            className="flex h-11 w-11 items-center justify-center rounded-xl border cursor-pointer active:scale-95 transition-transform"
            style={{
              backgroundColor: isPaused
                ? hexWithAlpha(Colors.RacingRedBright, 0.28)
                : hexWithAlpha(Colors.CarbonPanel, 0.88),
              borderColor: isPaused ? Colors.RacingRedBright : Colors.CarbonStroke,
            }}
          >
            {isPaused ? (
              <Play size={18} className="text-white" />
            ) : (
              <Pause size={18} className="text-white" />
            )}
          </button>
        </div>
      </div>

      {/* Countdown Banner (3, 2, 1, GO!) */}
      {showCountdown && (
        <div
          data-testid="hud_countdown_banner"
          className="mt-3 rounded-[18px] border-2 px-7 py-2 shadow-2xl"
          style={{
            backgroundColor: hexWithAlpha(Colors.CarbonVoid, 0.86),
            borderColor: countdownColor,
          }}
        >
          <span
            className="font-orbitron font-black block"
            style={{ fontSize: '42px', color: countdownColor, lineHeight: 1.05 }}
          >
            {countdownLabel}
          </span>
        </div>
      )}
    </div>
  );
};

const TimerBadge: React.FC<{ seconds: number }> = ({ seconds }) => {
  const lowTime = seconds <= 10;
  return (
    <div
      className="rounded-[10px] border px-2.5 py-1 flex items-center gap-1"
      style={{
        backgroundColor: lowTime
          ? hexWithAlpha(Colors.RacingRedBright, 0.25)
          : hexWithAlpha(Colors.CarbonPanel, 0.88),
        borderColor: lowTime ? Colors.RacingRedBright : hexWithAlpha(Colors.CoinGold, 0.7),
      }}
    >
      <Timer size={14} style={{ color: lowTime ? Colors.RacingRedBright : Colors.CoinGold }} />
      <span
        data-testid="hud_timer_value"
        className="font-orbitron font-extrabold text-[13px]"
        style={{ color: lowTime ? Colors.RacingRedBright : Colors.PureWhite }}
      >
        {seconds}s
      </span>
    </div>
  );
};

const HudMetricPill: React.FC<{
  label: string;
  value: string;
  accent: string;
  testId?: string;
  icon?: LucideIcon;
}> = ({ label, value, accent, testId, icon: Icon }) => (
  <div
    className="rounded-[10px] border px-2 py-1 flex items-center gap-1"
    style={{
      backgroundColor: hexWithAlpha(Colors.CarbonPanel, 0.88),
      borderColor: Colors.CarbonStroke,
    }}
  >
    {Icon && <Icon size={14} style={{ color: accent }} />}
    <div className="leading-tight">
      <div className="font-rajdhani font-semibold text-[8px]" style={{ color: Colors.SteelMist }}>
        {label}
      </div>
      <div
        data-testid={testId}
        className="font-orbitron font-bold text-[13px] text-white"
      >
        {value}
      </div>
    </div>
  </div>
);

export const RacingSpeedometerHud: React.FC<{
  speedKmh: number;
  maxSpeedKmh: number;
  rpmNorm: number;
  nitroEnergy: number;
  isNitroActive: boolean;
  className?: string;
}> = ({
  speedKmh,
  maxSpeedKmh,
  rpmNorm,
  nitroEnergy,
  isNitroActive,
  className = '',
}) => {
  const speedAccent = isNitroActive
    ? Colors.TelemetryCyan
    : rpmNorm > 0.82
      ? Colors.RacingRedBright
      : rpmNorm > 0.55
        ? Colors.CoinGold
        : Colors.TelemetryCyan;

  return (
    <div
      data-testid="speedometer_hud"
      className={`min-w-[180px] max-w-[230px] rounded-[14px] border px-3 py-1.5 ${className}`}
      style={{
        backgroundColor: hexWithAlpha(Colors.CarbonPanel, 0.84),
        borderColor: isNitroActive
          ? hexWithAlpha(Colors.TelemetryCyan, 0.85)
          : Colors.CarbonStroke,
      }}
    >
      <div className="flex items-end justify-between">
        <div className="flex items-baseline gap-1">
          <span
            data-testid="hud_speed_value"
            className="font-orbitron font-extrabold text-[22px] leading-none"
            style={{ color: isNitroActive ? Colors.TelemetryCyan : Colors.PureWhite }}
          >
            {speedKmh}
          </span>
          <span className="font-rajdhani font-semibold text-[9px]" style={{ color: Colors.SteelMist }}>
            KM/H
          </span>
        </div>
        <span
          data-testid="hud_max_speed_value"
          className="font-rajdhani font-bold text-[9px]"
          style={{ color: isNitroActive ? Colors.TelemetryCyan : Colors.SteelMist }}
        >
          {isNitroActive ? `NITRO • ${maxSpeedKmh}` : `MAX ${maxSpeedKmh}`}
        </span>
      </div>

      {/* RPM Bar */}
      <div
        className="mt-1 w-full h-1.5 rounded-full overflow-hidden border"
        style={{ backgroundColor: Colors.CarbonVoid, borderColor: Colors.CarbonStroke }}
      >
        <div
          className="h-full rounded-full"
          style={{
            width: `${Math.max(0, Math.min(1, rpmNorm)) * 100}%`,
            background: `linear-gradient(90deg, ${Colors.TelemetryCyan}, ${Colors.CoinGold}, ${speedAccent})`,
          }}
        />
      </div>

      {/* Nitro Bar */}
      <div className="mt-1 flex items-center gap-1.5">
        <Zap
          size={12}
          style={{ color: nitroEnergy > 0.1 ? Colors.TelemetryCyan : Colors.SteelMist }}
        />
        <div
          className="flex-1 h-1 rounded-full overflow-hidden"
          style={{ backgroundColor: Colors.CarbonElevated }}
        >
          <div
            className="h-full rounded-full"
            style={{
              width: `${Math.max(0, Math.min(1, nitroEnergy)) * 100}%`,
              backgroundColor: isNitroActive ? Colors.PureWhite : Colors.TelemetryCyan,
            }}
          />
        </div>
      </div>
    </div>
  );
};
