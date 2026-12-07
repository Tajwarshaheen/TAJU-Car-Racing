import React, { useEffect, useState } from 'react';
import { ArrowLeft, ChevronRight, LucideIcon } from 'lucide-react';
import { Colors, hexWithAlpha } from '../theme/colors';

export function useAmbientMenuPhase(active = true): number {
  const [phase, setPhase] = useState(0);

  useEffect(() => {
    if (!active) return;
    let rafId = 0;
    let start = performance.now();
    const durationMs = 10000;

    const tick = (now: number) => {
      const elapsed = (now - start) % durationMs;
      setPhase((elapsed / durationMs) * Math.PI * 2);
      rafId = requestAnimationFrame(tick);
    };
    rafId = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(rafId);
  }, [active]);

  return phase;
}

export const TajuLogoEmblem: React.FC<{ compact?: boolean; className?: string }> = ({
  compact = false,
  className = '',
}) => {
  return (
    <div
      className={`inline-flex items-center ${compact ? 'gap-2.5' : 'gap-3'} ${className}`}
    >
      {/* Skewed motorsport shield badge */}
      <div
        className="relative flex items-center justify-center"
        style={{
          padding: compact ? '5px 13px' : '7px 16px',
        }}
      >
        <div
          className="pointer-events-none absolute -inset-1.5 rounded-xl blur-md"
          style={{
            background: `radial-gradient(circle, ${hexWithAlpha(Colors.RacingRed, 0.42)}, transparent 75%)`,
          }}
        />
        <div
          className="relative flex items-center justify-center border-t border-white/50 shadow-lg"
          style={{
            transform: 'skewX(-12deg)',
            background: `linear-gradient(135deg, ${Colors.RacingRedDark}, ${Colors.RacingRed}, ${Colors.RacingRedBright})`,
            padding: compact ? '4px 12px' : '6px 15px',
            borderRadius: '4px',
          }}
        >
          <span
            className="font-orbitron font-extrabold text-white select-none"
            style={{
              transform: 'skewX(12deg)',
              fontSize: compact ? '20px' : '24px',
              letterSpacing: '3.2px',
              lineHeight: 1.1,
            }}
          >
            TAJU
          </span>
        </div>
      </div>

      <div className="flex flex-col justify-center min-w-0">
        <span
          className="font-orbitron font-bold text-white truncate"
          style={{
            fontSize: compact ? '16px' : '20px',
            letterSpacing: '2.6px',
            lineHeight: 1.1,
          }}
        >
          CAR RACING
        </span>
        <div className="mt-1 flex items-center gap-1.5">
          <span
            className="inline-block h-[3px] w-4 rounded-full shrink-0"
            style={{
              background: `linear-gradient(90deg, ${Colors.RacingRedBright}, ${Colors.TelemetryCyan})`,
            }}
          />
          <span
            className="font-rajdhani font-semibold uppercase truncate"
            style={{
              fontSize: compact ? '9px' : '10px',
              letterSpacing: '1.2px',
              color: Colors.SteelMist,
            }}
          >
            ARCADE HIGHWAY EDITION
          </span>
        </div>
      </div>
    </div>
  );
};

export const TajuBrandHeader: React.FC<{ badgeText?: string; className?: string }> = ({
  badgeText = 'ARCADE HIGHWAY EDITION',
  className = '',
}) => {
  return (
    <div className={`w-full flex flex-col items-center ${className}`}>
      <TajuLogoEmblem compact={false} />
      <div
        className="mt-1.5 inline-flex items-center gap-1.5 rounded-full px-3 py-1 border"
        style={{
          backgroundColor: 'rgba(22, 26, 35, 0.92)',
          borderColor: 'rgba(62, 71, 92, 0.7)',
        }}
      >
        <span
          className="h-[7px] w-[7px] rounded-full"
          style={{ backgroundColor: Colors.TelemetryCyan }}
        />
        <span
          className="font-rajdhani font-semibold uppercase"
          style={{ fontSize: '10px', letterSpacing: '1.4px', color: Colors.SteelMist }}
        >
          {badgeText}
        </span>
      </div>
    </div>
  );
};

export const TelemetryStatCard: React.FC<{
  label: string;
  value: string;
  icon: LucideIcon;
  accentColor: string;
  testId?: string;
  className?: string;
}> = ({ label, value, icon: Icon, accentColor, testId, className = '' }) => {
  return (
    <div
      data-testid={testId}
      className={`relative overflow-hidden rounded-2xl border ${className}`}
      style={{
        backgroundColor: Colors.CarbonPanel,
        borderColor: Colors.MetallicRim,
        boxShadow: `0 6px 20px ${hexWithAlpha(accentColor, 0.18)}`,
      }}
    >
      <div
        className="pointer-events-none absolute top-0 left-5 right-5 h-[2px]"
        style={{
          background: `linear-gradient(90deg, transparent, ${hexWithAlpha(accentColor, 0.9)}, transparent)`,
        }}
      />
      <div
        className="flex items-center px-3.5 py-3"
        style={{
          background: `linear-gradient(180deg, rgba(31,36,48,0.55), ${Colors.CarbonPanel})`,
        }}
      >
        <div
          className="flex h-[38px] w-[38px] shrink-0 items-center justify-center rounded-[11px] border"
          style={{
            background: `linear-gradient(135deg, ${hexWithAlpha(accentColor, 0.22)}, ${hexWithAlpha(accentColor, 0.08)})`,
            borderColor: hexWithAlpha(accentColor, 0.45),
          }}
        >
          <Icon size={20} style={{ color: accentColor }} />
        </div>
        <div className="ml-2.5 min-w-0">
          <div
            className="font-rajdhani font-semibold uppercase truncate"
            style={{ fontSize: '10px', letterSpacing: '1.1px', color: Colors.SteelMist }}
          >
            {label}
          </div>
          <div
            className="font-orbitron font-extrabold text-white truncate mt-0.5"
            style={{ fontSize: '20px', lineHeight: 1.15 }}
          >
            {value}
          </div>
        </div>
      </div>
    </div>
  );
};

export const TajuPrimaryButton: React.FC<{
  text: string;
  subtitle?: string;
  icon: LucideIcon;
  onClick: () => void;
  testId?: string;
  className?: string;
  height?: number;
}> = ({ text, subtitle, icon: Icon, onClick, testId, className = '', height = 66 }) => {
  return (
    <button
      type="button"
      data-testid={testId}
      onClick={onClick}
      className={`group relative w-full overflow-hidden rounded-[18px] px-[18px] flex items-center justify-between transition-transform duration-150 active:scale-[0.97] cursor-pointer ${className}`}
      style={{
        height: `${height}px`,
        background: `linear-gradient(135deg, ${Colors.RacingRedDark}, ${Colors.RacingRed}, ${Colors.RacingRedBright})`,
        border: `1.5px solid ${hexWithAlpha(Colors.RacingRedBright, 0.85)}`,
        boxShadow: `0 10px 26px ${hexWithAlpha(Colors.RacingRedBright, 0.36)}`,
      }}
    >
      {/* Sweeping metallic sheen */}
      <span
        className="animate-taju-sheen pointer-events-none absolute inset-y-0 w-1/3"
        style={{
          background:
            'linear-gradient(105deg, transparent, rgba(255,255,255,0.16), transparent)',
        }}
      />
      {/* Top specular bevel */}
      <span
        className="pointer-events-none absolute top-0 left-4 right-4 h-[2px]"
        style={{
          background:
            'linear-gradient(90deg, rgba(255,255,255,0.15), rgba(255,255,255,0.55), rgba(255,255,255,0.15))',
        }}
      />

      <div className="relative flex items-center min-w-0 flex-1">
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-white/15 border border-white/30">
          <Icon size={22} className="text-white" />
        </div>
        <div className="ml-3 text-left min-w-0">
          <div
            className="font-orbitron font-extrabold text-white truncate"
            style={{ fontSize: '20px', letterSpacing: '2.2px', lineHeight: 1.15 }}
          >
            {text}
          </div>
          {subtitle && (
            <div
              className="font-rajdhani font-semibold truncate text-white/90"
              style={{ fontSize: '10px', letterSpacing: '1.1px' }}
            >
              {subtitle}
            </div>
          )}
        </div>
      </div>

      <div
        className="relative flex h-[30px] w-[30px] shrink-0 items-center justify-center rounded-full"
        style={{ backgroundColor: 'rgba(7, 8, 11, 0.28)' }}
      >
        <ChevronRight size={18} className="text-white" />
      </div>
    </button>
  );
};

export const TajuSecondaryButton: React.FC<{
  text: string;
  icon: LucideIcon;
  onClick: () => void;
  testId?: string;
  className?: string;
  accentColor?: string;
  hasBadgeDot?: boolean;
}> = ({
  text,
  icon: Icon,
  onClick,
  testId,
  className = '',
  accentColor = Colors.PureWhite,
  hasBadgeDot = false,
}) => {
  return (
    <button
      type="button"
      data-testid={testId}
      onClick={onClick}
      className={`relative w-full h-[54px] overflow-hidden rounded-[15px] px-3 flex items-center justify-center border transition-transform duration-150 active:scale-[0.97] cursor-pointer ${className}`}
      style={{
        background: `linear-gradient(180deg, rgba(31,36,48,0.95), ${Colors.CarbonPanel})`,
        borderColor: Colors.MetallicRim,
        boxShadow: `0 6px 16px ${hexWithAlpha(accentColor, 0.14)}`,
      }}
    >
      <span
        className="pointer-events-none absolute top-0 left-3.5 right-3.5 h-[2px]"
        style={{
          background: `linear-gradient(90deg, transparent, ${hexWithAlpha(accentColor, 0.48)}, transparent)`,
        }}
      />
      <div
        className="flex h-[30px] w-[30px] shrink-0 items-center justify-center rounded-[9px] border"
        style={{
          backgroundColor: hexWithAlpha(accentColor, 0.14),
          borderColor: hexWithAlpha(accentColor, 0.35),
        }}
      >
        <Icon size={17} style={{ color: accentColor }} />
      </div>
      <span
        className="ml-2 font-orbitron font-bold text-white truncate"
        style={{ fontSize: '12.5px', letterSpacing: '1.1px' }}
      >
        {text}
      </span>
      {hasBadgeDot && (
        <span
          className="ml-1.5 h-2 w-2 rounded-full shrink-0"
          style={{ backgroundColor: accentColor }}
        />
      )}
    </button>
  );
};

export const ScreenTopBar: React.FC<{
  title: string;
  subtitle: string;
  onBackClick: () => void;
  backTestId?: string;
  rightSlot?: React.ReactNode;
}> = ({ title, subtitle, onBackClick, backTestId, rightSlot }) => {
  return (
    <div className="w-full flex items-center justify-between py-1.5 gap-3">
      <div className="flex items-center min-w-0">
        <button
          type="button"
          data-testid={backTestId}
          aria-label="Back"
          onClick={onBackClick}
          className="flex h-12 w-12 shrink-0 items-center justify-center rounded-[13px] border shadow-md transition-transform active:scale-95 cursor-pointer"
          style={{
            backgroundColor: Colors.CarbonPanel,
            borderColor: Colors.MetallicRim,
          }}
        >
          <ArrowLeft size={20} className="text-white" />
        </button>
        <div className="ml-3.5 min-w-0">
          <h1
            className="font-orbitron font-bold text-white truncate"
            style={{ fontSize: '20px', letterSpacing: '1.2px', lineHeight: 1.2 }}
          >
            {title}
          </h1>
          <div className="mt-0.5 flex items-center gap-1.5">
            <span
              className="h-[2.5px] w-3.5 rounded-full shrink-0"
              style={{ backgroundColor: Colors.RacingRedBright }}
            />
            <span
              className="font-rajdhani font-semibold uppercase truncate"
              style={{ fontSize: '11px', letterSpacing: '1.2px', color: Colors.RacingRedBright }}
            >
              {subtitle}
            </span>
          </div>
        </div>
      </div>
      {rightSlot && <div className="shrink-0">{rightSlot}</div>}
    </div>
  );
};

export const PerformanceStatBar: React.FC<{
  label: string;
  value: number;
  color?: string;
  largeReadout?: boolean;
  className?: string;
}> = ({ label, value, color = Colors.RacingRedBright, largeReadout = false, className = '' }) => {
  const clamped = Math.max(0, Math.min(1, value));
  const numeric = Math.trunc(clamped * 100);

  return (
    <div className={`w-full ${className}`}>
      <div className="flex items-end justify-between">
        <span
          className="font-rajdhani font-semibold uppercase"
          style={{ fontSize: '10px', letterSpacing: '0.8px', color: Colors.SteelMist }}
        >
          {label}
        </span>
        <span
          className="font-orbitron font-extrabold text-white"
          style={{ fontSize: largeReadout ? '14px' : '11px' }}
        >
          {numeric}
        </span>
      </div>
      <div
        className="mt-1 w-full rounded-full overflow-hidden border"
        style={{
          height: largeReadout ? '8px' : '6px',
          backgroundColor: Colors.CarbonVoid,
          borderColor: Colors.CarbonStroke,
        }}
      >
        <div
          className="h-full rounded-full transition-all duration-300"
          style={{
            width: `${clamped * 100}%`,
            background: `linear-gradient(90deg, ${hexWithAlpha(color, 0.65)}, ${color}, rgba(255,255,255,0.85))`,
          }}
        />
      </div>
    </div>
  );
};

export const RacingGridBackground: React.FC<{
  ambientPhase?: number;
  className?: string;
  children: React.ReactNode;
}> = ({ ambientPhase = 0, className = '', children }) => {
  const driftX = Math.cos(ambientPhase) * 8;
  const driftY = Math.sin(ambientPhase) * 5;

  return (
    <div
      className={`relative w-full h-full overflow-hidden ${className}`}
      style={{
        background: `linear-gradient(180deg, ${Colors.CarbonVoid} 0%, ${Colors.PitCharcoal} 50%, ${Colors.CarbonVoid} 100%)`,
      }}
    >
      {/* Primary crimson ambient aura */}
      <div
        className="pointer-events-none absolute inset-0"
        style={{
          background: `radial-gradient(circle at ${34 + driftX}% ${36 + driftY}%, ${hexWithAlpha(Colors.RacingRed, 0.17)} 0%, ${hexWithAlpha(Colors.RacingRedDark, 0.06)} 42%, transparent 72%)`,
        }}
      />
      {/* Secondary subtle cyan telemetry aura */}
      <div
        className="pointer-events-none absolute inset-0"
        style={{
          background: `radial-gradient(circle at ${78 - driftX}% ${25 - driftY}%, ${hexWithAlpha(Colors.TelemetryCyan, 0.09)} 0%, transparent 50%)`,
        }}
      />
      {/* Subtle precision telemetry grid */}
      <div
        className="pointer-events-none absolute inset-0"
        style={{
          backgroundImage:
            'linear-gradient(to right, rgba(255,255,255,0.025) 1px, transparent 1px), linear-gradient(to bottom, rgba(255,255,255,0.025) 1px, transparent 1px)',
          backgroundSize: '52px 52px',
        }}
      />
      {/* Diagonal motorsport speed streaks */}
      <div
        className="pointer-events-none absolute inset-0 opacity-60"
        style={{
          backgroundImage:
            'repeating-linear-gradient(102deg, transparent, transparent 24px, rgba(225,6,0,0.05) 24px, rgba(225,6,0,0.05) 26px)',
          maskImage: 'linear-gradient(90deg, transparent 45%, black 75%, transparent 95%)',
        }}
      />
      <div className="relative z-10 w-full h-full flex flex-col min-h-0">{children}</div>
    </div>
  );
};
