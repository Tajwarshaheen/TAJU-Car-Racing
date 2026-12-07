import React, { useEffect, useRef } from 'react';
import { Colors, hexWithAlpha, lerpColor } from '../theme/colors';
import {
  CarBodyStyle,
  GameMap,
  NEON_META,
  RaceCar,
  RimStyle,
  SceneryTheme,
  SpoilerStyle,
  TimeOfDay,
  WINDOW_TINT_META,
  WeatherType,
} from '../types/racing';

function fillRoundRect(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  w: number,
  h: number,
  r: number
) {
  const radius = Math.min(r, w / 2, h / 2);
  ctx.beginPath();
  ctx.moveTo(x + radius, y);
  ctx.lineTo(x + w - radius, y);
  ctx.quadraticCurveTo(x + w, y, x + w, y + radius);
  ctx.lineTo(x + w, y + h - radius);
  ctx.quadraticCurveTo(x + w, y + h, x + w - radius, y + h);
  ctx.lineTo(x + radius, y + h);
  ctx.quadraticCurveTo(x, y + h, x, y + h - radius);
  ctx.lineTo(x, y + radius);
  ctx.quadraticCurveTo(x, y, x + radius, y);
  ctx.closePath();
  ctx.fill();
}

function drawOvalFill(
  ctx: CanvasRenderingContext2D,
  left: number,
  top: number,
  width: number,
  height: number
) {
  ctx.beginPath();
  ctx.ellipse(left + width / 2, top + height / 2, Math.max(0.5, width / 2), Math.max(0.5, height / 2), 0, 0, Math.PI * 2);
  ctx.fill();
}

function drawOvalStroke(
  ctx: CanvasRenderingContext2D,
  left: number,
  top: number,
  width: number,
  height: number,
  lineWidth: number
) {
  ctx.beginPath();
  ctx.ellipse(left + width / 2, top + height / 2, Math.max(0.5, width / 2), Math.max(0.5, height / 2), 0, 0, Math.PI * 2);
  ctx.lineWidth = lineWidth;
  ctx.stroke();
}

function drawWheelArchWell(ctx: CanvasRenderingContext2D, cx: number, cy: number, wheelRadius: number) {
  const archRadius = wheelRadius * 1.18;
  ctx.fillStyle = '#04060A';
  ctx.beginPath();
  ctx.arc(cx, cy, archRadius, 0, Math.PI * 2);
  ctx.fill();

  ctx.strokeStyle = 'rgba(255, 255, 255, 0.14)';
  ctx.lineWidth = 2;
  ctx.beginPath();
  ctx.arc(cx, cy, archRadius, 0, Math.PI * 2);
  ctx.stroke();
}

function drawStudioWheel(
  ctx: CanvasRenderingContext2D,
  cx: number,
  cy: number,
  radius: number,
  caliperColor: string,
  rimStyle: RimStyle
) {
  // Tire outer rubber + shoulder tread highlight
  ctx.fillStyle = '#07090C';
  ctx.beginPath();
  ctx.arc(cx, cy, radius, 0, Math.PI * 2);
  ctx.fill();

  ctx.strokeStyle = '#2B3445';
  ctx.lineWidth = 2.4;
  ctx.beginPath();
  ctx.arc(cx, cy, radius * 0.89, 0, Math.PI * 2);
  ctx.stroke();

  const rimColor =
    rimStyle === RimStyle.STOCK
      ? '#94A3B8'
      : rimStyle === RimStyle.SPORT_FIVE
        ? '#E2E8F0'
        : rimStyle === RimStyle.TRACK_MULTI
          ? Colors.CoinGold
          : rimStyle === RimStyle.DEEP_DISH
            ? Colors.PureWhite
            : Colors.TelemetryCyan;

  // Brake disc rotor
  ctx.fillStyle = '#1A202C';
  ctx.beginPath();
  ctx.arc(cx, cy, radius * 0.66, 0, Math.PI * 2);
  ctx.fill();

  ctx.strokeStyle = '#475569';
  ctx.lineWidth = 4;
  ctx.beginPath();
  ctx.arc(cx, cy, radius * 0.5, 0, Math.PI * 2);
  ctx.stroke();

  // Performance brake caliper
  ctx.fillStyle = hexWithAlpha(caliperColor, 0.92);
  ctx.beginPath();
  ctx.arc(cx + radius * 0.22, cy - radius * 0.06, radius * 0.25, 0, Math.PI * 2);
  ctx.fill();

  const spokeCount =
    rimStyle === RimStyle.STOCK
      ? 5
      : rimStyle === RimStyle.SPORT_FIVE
        ? 5
        : rimStyle === RimStyle.TRACK_MULTI
          ? 9
          : rimStyle === RimStyle.DEEP_DISH
            ? 6
            : 4;
  const innerR = radius * 0.17;
  const outerR = radius * 0.64;
  ctx.strokeStyle = rimColor;
  ctx.lineWidth = rimStyle === RimStyle.AERO_BLADE ? 3.8 : 2.5;
  for (let i = 0; i < spokeCount; i++) {
    const angle = (2 * Math.PI * i) / spokeCount;
    const dx = Math.cos(angle);
    const dy = Math.sin(angle);
    ctx.beginPath();
    ctx.moveTo(cx + dx * innerR, cy + dy * innerR);
    ctx.lineTo(cx + dx * outerR, cy + dy * outerR);
    ctx.stroke();
  }

  // Outer alloy lip & center-lock hub
  ctx.strokeStyle = hexWithAlpha(rimColor, rimStyle === RimStyle.DEEP_DISH ? 0.95 : 0.55);
  ctx.lineWidth = rimStyle === RimStyle.DEEP_DISH ? 3.4 : 1.8;
  ctx.beginPath();
  ctx.arc(cx, cy, radius * 0.65, 0, Math.PI * 2);
  ctx.stroke();

  ctx.fillStyle = '#CBD5E1';
  ctx.beginPath();
  ctx.arc(cx, cy, radius * 0.18, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = caliperColor;
  ctx.beginPath();
  ctx.arc(cx, cy, radius * 0.08, 0, Math.PI * 2);
  ctx.fill();
}

function drawStyledSideCar(
  ctx: CanvasRenderingContext2D,
  car: RaceCar,
  w: number,
  h: number,
  floorY: number
) {
  const left = w * 0.09;
  const right = w * 0.91;
  const carW = right - left;
  const groundY = floorY + h * 0.015;

  const rideHeight =
    car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV
      ? h * 0.125
      : car.bodyStyle === CarBodyStyle.MUSCLE_CAR
        ? h * 0.082
        : car.bodyStyle === CarBodyStyle.SPORT_COUPE
          ? h * 0.068
          : car.bodyStyle === CarBodyStyle.SUPERCAR
            ? h * 0.05
            : car.bodyStyle === CarBodyStyle.RACE_GT
              ? h * 0.046
              : h * 0.042;

  const bodyBottom = groundY - rideHeight;
  const beltY =
    bodyBottom -
    (car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV
      ? h * 0.25
      : car.bodyStyle === CarBodyStyle.MUSCLE_CAR
        ? h * 0.21
        : car.bodyStyle === CarBodyStyle.SPORT_COUPE
          ? h * 0.19
          : car.bodyStyle === CarBodyStyle.SUPERCAR
            ? h * 0.17
            : car.bodyStyle === CarBodyStyle.RACE_GT
              ? h * 0.18
              : h * 0.16);
  const roofY =
    beltY -
    (car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV
      ? h * 0.2
      : car.bodyStyle === CarBodyStyle.MUSCLE_CAR
        ? h * 0.155
        : car.bodyStyle === CarBodyStyle.SPORT_COUPE
          ? h * 0.15
          : car.bodyStyle === CarBodyStyle.SUPERCAR
            ? h * 0.13
            : car.bodyStyle === CarBodyStyle.RACE_GT
              ? h * 0.14
              : h * 0.12);

  const highlightPaint = lerpColor(car.primaryColor, Colors.PureWhite, 0.26);
  const shadowPaint = lerpColor(car.primaryColor, '#000000', 0.34);

  // Rear spoiler or roof rack
  if (car.spoilerStyle === SpoilerStyle.GT_WING) {
    const wingX = left + carW * 0.05;
    ctx.strokeStyle = car.secondaryColor;
    ctx.lineWidth = 6;
    ctx.beginPath();
    ctx.moveTo(wingX + carW * 0.05, beltY + 4);
    ctx.lineTo(wingX + carW * 0.025, beltY - h * 0.12);
    ctx.stroke();

    ctx.fillStyle = car.secondaryColor;
    fillRoundRect(ctx, wingX - carW * 0.025, beltY - h * 0.145, carW * 0.155, h * 0.038, 4);

    ctx.fillStyle = car.stripeColor;
    ctx.fillRect(wingX - carW * 0.025, beltY - h * 0.145, carW * 0.032, h * 0.038);
  } else if (car.spoilerStyle === SpoilerStyle.LIP) {
    ctx.fillStyle = car.secondaryColor;
    fillRoundRect(ctx, left + carW * 0.008, beltY - h * 0.038, carW * 0.095, h * 0.038, 4);
  } else if (car.spoilerStyle === SpoilerStyle.ROOF_RACK) {
    ctx.fillStyle = car.secondaryColor;
    fillRoundRect(ctx, left + carW * 0.22, roofY - h * 0.032, carW * 0.38, h * 0.025, 3);
  }

  // Cabin silhouette
  ctx.beginPath();
  if (car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV) {
    ctx.moveTo(left + carW * 0.08, beltY + 3);
    ctx.lineTo(left + carW * 0.14, roofY);
    ctx.lineTo(left + carW * 0.58, roofY);
    ctx.lineTo(left + carW * 0.74, beltY + 3);
  } else if (car.bodyStyle === CarBodyStyle.MUSCLE_CAR) {
    ctx.moveTo(left + carW * 0.16, beltY + 3);
    ctx.lineTo(left + carW * 0.29, roofY);
    ctx.lineTo(left + carW * 0.54, roofY);
    ctx.lineTo(left + carW * 0.67, beltY + 3);
  } else if (car.bodyStyle === CarBodyStyle.HYPER_PROTO) {
    ctx.moveTo(left + carW * 0.19, beltY + 3);
    ctx.quadraticCurveTo(left + carW * 0.44, roofY - h * 0.025, left + carW * 0.71, beltY + 3);
  } else {
    ctx.moveTo(left + carW * 0.16, beltY + 3);
    ctx.lineTo(left + carW * 0.32, roofY);
    ctx.lineTo(left + carW * 0.56, roofY);
    ctx.lineTo(left + carW * 0.72, beltY + 3);
  }
  ctx.closePath();
  const cabinGrad = ctx.createLinearGradient(0, roofY, 0, beltY);
  cabinGrad.addColorStop(0, highlightPaint);
  cabinGrad.addColorStop(1, car.primaryColor);
  ctx.fillStyle = cabinGrad;
  ctx.fill();

  // Tinted glass greenhouse
  ctx.beginPath();
  if (car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV) {
    ctx.moveTo(left + carW * 0.13, beltY - 1);
    ctx.lineTo(left + carW * 0.17, roofY + h * 0.03);
    ctx.lineTo(left + carW * 0.55, roofY + h * 0.03);
    ctx.lineTo(left + carW * 0.7, beltY - 1);
  } else if (car.bodyStyle === CarBodyStyle.HYPER_PROTO) {
    ctx.moveTo(left + carW * 0.24, beltY - 1);
    ctx.quadraticCurveTo(left + carW * 0.45, roofY + h * 0.01, left + carW * 0.68, beltY - 1);
  } else {
    ctx.moveTo(left + carW * 0.21, beltY - 1);
    ctx.lineTo(left + carW * 0.34, roofY + h * 0.028);
    ctx.lineTo(left + carW * 0.54, roofY + h * 0.028);
    ctx.lineTo(left + carW * 0.68, beltY - 1);
  }
  ctx.closePath();
  const tintAlpha = WINDOW_TINT_META[car.windowTint].darknessAlpha;
  const winGrad = ctx.createLinearGradient(left + carW * 0.3, roofY, left + carW * 0.56, beltY);
  winGrad.addColorStop(0, hexWithAlpha('#64748B', Math.max(0.2, Math.min(0.85, 1.38 - tintAlpha))));
  winGrad.addColorStop(0.5, hexWithAlpha('#0A111D', tintAlpha));
  winGrad.addColorStop(1, hexWithAlpha('#020408', tintAlpha));
  ctx.fillStyle = winGrad;
  ctx.fill();

  // Specular glass streak
  ctx.strokeStyle = hexWithAlpha(Colors.PureWhite, Math.max(0.12, 0.45 - tintAlpha * 0.25));
  ctx.lineWidth = 3;
  ctx.beginPath();
  ctx.moveTo(left + carW * 0.36, roofY + h * 0.035);
  ctx.lineTo(left + carW * 0.46, beltY - 3);
  ctx.stroke();

  if (car.bodyStyle !== CarBodyStyle.HYPER_PROTO) {
    ctx.strokeStyle = '#0B0E14';
    ctx.lineWidth = 3.2;
    ctx.beginPath();
    ctx.moveTo(left + carW * 0.43, roofY + h * 0.025);
    ctx.lineTo(left + carW * 0.42, beltY);
    ctx.stroke();
  }

  // Main lower body silhouette
  ctx.beginPath();
  if (car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV) {
    ctx.moveTo(left, bodyBottom - h * 0.04);
    ctx.lineTo(left + carW * 0.02, beltY);
    ctx.lineTo(left + carW * 0.74, beltY);
    ctx.lineTo(right - carW * 0.02, beltY + h * 0.06);
    ctx.lineTo(right, bodyBottom - h * 0.03);
    ctx.lineTo(left, bodyBottom);
  } else if (car.bodyStyle === CarBodyStyle.MUSCLE_CAR) {
    ctx.moveTo(left, bodyBottom - h * 0.03);
    ctx.lineTo(left + carW * 0.02, beltY - h * 0.015);
    ctx.lineTo(left + carW * 0.64, beltY);
    ctx.lineTo(left + carW * 0.96, beltY + h * 0.025);
    ctx.lineTo(right, bodyBottom - h * 0.02);
    ctx.lineTo(left, bodyBottom);
  } else if (
    car.bodyStyle === CarBodyStyle.SUPERCAR ||
    car.bodyStyle === CarBodyStyle.HYPER_PROTO
  ) {
    ctx.moveTo(left, bodyBottom - h * 0.03);
    ctx.lineTo(left + carW * 0.04, beltY - h * 0.01);
    ctx.lineTo(left + carW * 0.7, beltY + h * 0.015);
    ctx.quadraticCurveTo(right - carW * 0.04, beltY + h * 0.055, right, bodyBottom - h * 0.01);
    ctx.lineTo(left, bodyBottom);
  } else {
    ctx.moveTo(left, bodyBottom - h * 0.03);
    ctx.lineTo(left + carW * 0.03, beltY);
    ctx.lineTo(left + carW * 0.7, beltY + h * 0.01);
    ctx.lineTo(right - carW * 0.03, beltY + h * 0.065);
    ctx.lineTo(right, bodyBottom - h * 0.015);
    ctx.lineTo(left, bodyBottom);
  }
  ctx.closePath();
  const bodyGrad = ctx.createLinearGradient(0, beltY, 0, bodyBottom);
  bodyGrad.addColorStop(0, highlightPaint);
  bodyGrad.addColorStop(0.5, car.primaryColor);
  bodyGrad.addColorStop(1, shadowPaint);
  ctx.fillStyle = bodyGrad;
  ctx.fill();

  // Lacquer reflection sweep
  const midBodyY = beltY + (bodyBottom - beltY) * 0.36;
  ctx.beginPath();
  ctx.moveTo(left + carW * 0.1, beltY + h * 0.02);
  ctx.lineTo(left + carW * 0.72, beltY + h * 0.025);
  ctx.lineTo(left + carW * 0.64, midBodyY);
  ctx.lineTo(left + carW * 0.14, midBodyY - h * 0.01);
  ctx.closePath();
  const sheenGrad = ctx.createLinearGradient(0, beltY, 0, midBodyY);
  sheenGrad.addColorStop(0, 'rgba(255, 255, 255, 0.22)');
  sheenGrad.addColorStop(1, 'rgba(255, 255, 255, 0)');
  ctx.fillStyle = sheenGrad;
  ctx.fill();

  // Crisp beltline crease highlight & door seam
  ctx.strokeStyle = 'rgba(255, 255, 255, 0.36)';
  ctx.lineWidth = 1.6;
  ctx.beginPath();
  ctx.moveTo(left + carW * 0.05, beltY + h * 0.014);
  ctx.lineTo(left + carW * 0.72, beltY + h * 0.024);
  ctx.stroke();

  ctx.strokeStyle = 'rgba(0, 0, 0, 0.35)';
  ctx.lineWidth = 1.6;
  ctx.beginPath();
  ctx.moveTo(left + carW * 0.37, beltY + h * 0.02);
  ctx.lineTo(left + carW * 0.36, bodyBottom - h * 0.035);
  ctx.stroke();

  // Racing stripe / side livery accent
  const stripeGrad = ctx.createLinearGradient(left + carW * 0.06, 0, left + carW * 0.88, 0);
  stripeGrad.addColorStop(0, hexWithAlpha(car.stripeColor, 0.75));
  stripeGrad.addColorStop(0.5, car.stripeColor);
  stripeGrad.addColorStop(1, hexWithAlpha(car.stripeColor, 0.85));
  ctx.fillStyle = stripeGrad;
  fillRoundRect(
    ctx,
    left + carW * 0.06,
    beltY + (bodyBottom - beltY) * 0.44,
    carW * 0.82,
    h * 0.028,
    3
  );

  // Side wing mirror
  ctx.fillStyle = highlightPaint;
  fillRoundRect(ctx, left + carW * 0.58, beltY - h * 0.022, carW * 0.042, h * 0.026, 4);

  // Carbon side skirt / diffuser
  ctx.fillStyle = car.secondaryColor;
  ctx.fillRect(left + carW * 0.02, bodyBottom - h * 0.034, carW * 0.96, h * 0.034);
  if (car.bodyStyle === CarBodyStyle.RACE_GT || car.bodyStyle === CarBodyStyle.HYPER_PROTO) {
    ctx.fillStyle = car.stripeColor;
    ctx.fillRect(right - carW * 0.065, bodyBottom - h * 0.026, carW * 0.085, h * 0.02);
  }

  // Side air intake scoop
  if (
    car.bodyStyle === CarBodyStyle.SUPERCAR ||
    car.bodyStyle === CarBodyStyle.RACE_GT ||
    car.bodyStyle === CarBodyStyle.HYPER_PROTO
  ) {
    ctx.fillStyle = '#06080D';
    fillRoundRect(ctx, left + carW * 0.34, beltY + h * 0.045, carW * 0.145, h * 0.08, 6);
    ctx.strokeStyle = hexWithAlpha(car.stripeColor, 0.65);
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.moveTo(left + carW * 0.35, beltY + h * 0.085);
    ctx.lineTo(left + carW * 0.47, beltY + h * 0.085);
    ctx.stroke();
  }

  // Headlight & DRL beam glow
  const hx = right - carW * 0.055;
  const hy = beltY + h * 0.068;
  const hlGlow = ctx.createRadialGradient(hx, hy, 0, hx, hy, h * 0.13);
  hlGlow.addColorStop(0, 'rgba(255, 255, 255, 0.48)');
  hlGlow.addColorStop(0.5, hexWithAlpha(Colors.TelemetryCyan, 0.18));
  hlGlow.addColorStop(1, 'rgba(0, 0, 0, 0)');
  ctx.fillStyle = hlGlow;
  ctx.beginPath();
  ctx.arc(hx, hy, h * 0.13, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = Colors.PureWhite;
  fillRoundRect(ctx, right - carW * 0.09, beltY + h * 0.055, carW * 0.075, h * 0.03, 4);

  // Taillight LED + crimson bloom
  const tx = left + carW * 0.035;
  const ty = beltY + h * 0.045;
  const tlGlow = ctx.createRadialGradient(tx, ty, 0, tx, ty, h * 0.09);
  tlGlow.addColorStop(0, hexWithAlpha(Colors.RacingRedBright, 0.45));
  tlGlow.addColorStop(1, 'rgba(0, 0, 0, 0)');
  ctx.fillStyle = tlGlow;
  ctx.beginPath();
  ctx.arc(tx, ty, h * 0.09, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = Colors.RacingRedBright;
  fillRoundRect(ctx, left + carW * 0.01, beltY + h * 0.032, carW * 0.058, h * 0.03, 3);

  // Exhaust tip(s)
  ctx.fillStyle = '#CBD5E1';
  ctx.beginPath();
  ctx.arc(left + carW * 0.02, bodyBottom - h * 0.016, h * 0.017, 0, Math.PI * 2);
  ctx.fill();
  if (car.quadExhaust) {
    ctx.fillStyle = '#94A3B8';
    ctx.beginPath();
    ctx.arc(left + carW * 0.052, bodyBottom - h * 0.016, h * 0.015, 0, Math.PI * 2);
    ctx.fill();
  }

  // Wheel arches & wheels
  const wheelRadius = car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV ? h * 0.138 : h * 0.122;
  const rearWx = left + carW * 0.22;
  const frontWx = left + carW * 0.78;
  const wy = groundY - wheelRadius;

  drawWheelArchWell(ctx, rearWx, wy, wheelRadius);
  drawWheelArchWell(ctx, frontWx, wy, wheelRadius);
  drawStudioWheel(ctx, rearWx, wy, wheelRadius, car.stripeColor, car.rimStyle);
  drawStudioWheel(ctx, frontWx, wy, wheelRadius, car.stripeColor, car.rimStyle);
}

export const CarPreviewCanvas: React.FC<{
  car: RaceCar;
  ambientPhase?: number;
  className?: string;
}> = ({ car, ambientPhase = 0, className = '' }) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;

    const render = () => {
      const rect = canvas.getBoundingClientRect();
      const w = rect.width;
      const h = rect.height;
      if (w <= 0 || h <= 0) return;
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const targetW = Math.round(w * dpr);
      const targetH = Math.round(h * dpr);
      if (canvas.width !== targetW || canvas.height !== targetH) {
        canvas.width = targetW;
        canvas.height = targetH;
      }

      const ctx = canvas.getContext('2d');
      if (!ctx) return;
      ctx.save();
      ctx.scale(dpr, dpr);

      const floorY = h * 0.77;
      const pulse = 0.5 + 0.5 * Math.sin(ambientPhase);

      // 1. Deep showroom dome backdrop
      const bgGrad = ctx.createLinearGradient(0, 0, 0, h);
      bgGrad.addColorStop(0, '#06080D');
      bgGrad.addColorStop(0.35, '#0E131E');
      bgGrad.addColorStop(0.7, '#151B28');
      bgGrad.addColorStop(1, Colors.ShowroomFloor);
      ctx.fillStyle = bgGrad;
      ctx.fillRect(0, 0, w, h);

      // 2. Overhead studio light beam cone
      ctx.beginPath();
      ctx.moveTo(w * 0.24, 0);
      ctx.lineTo(w * 0.76, 0);
      ctx.lineTo(w * 0.94, floorY);
      ctx.lineTo(w * 0.06, floorY);
      ctx.closePath();
      const coneGrad = ctx.createLinearGradient(0, 0, 0, floorY);
      coneGrad.addColorStop(0, hexWithAlpha(Colors.PureWhite, 0.07 + pulse * 0.025));
      coneGrad.addColorStop(0.5, hexWithAlpha(car.primaryColor, 0.06));
      coneGrad.addColorStop(1, 'rgba(0,0,0,0)');
      ctx.fillStyle = coneGrad;
      ctx.fill();

      // 3. Ambient colored halo behind car
      const haloR = Math.max(w, h) * 0.58;
      const haloGrad = ctx.createRadialGradient(w * 0.5, h * 0.48, 0, w * 0.5, h * 0.48, haloR);
      haloGrad.addColorStop(0, hexWithAlpha(car.primaryColor, 0.3 + pulse * 0.06));
      haloGrad.addColorStop(0.5, hexWithAlpha(car.stripeColor, 0.1));
      haloGrad.addColorStop(1, 'rgba(0,0,0,0)');
      ctx.fillStyle = haloGrad;
      ctx.beginPath();
      ctx.arc(w * 0.5, h * 0.48, haloR, 0, Math.PI * 2);
      ctx.fill();

      // Horizon strip
      const horGrad = ctx.createLinearGradient(0, 0, w, 0);
      horGrad.addColorStop(0, 'rgba(0,0,0,0)');
      horGrad.addColorStop(0.25, hexWithAlpha(Colors.TelemetryCyan, 0.28));
      horGrad.addColorStop(0.5, hexWithAlpha(car.stripeColor, 0.38));
      horGrad.addColorStop(0.75, hexWithAlpha(Colors.TelemetryCyan, 0.28));
      horGrad.addColorStop(1, 'rgba(0,0,0,0)');
      ctx.strokeStyle = horGrad;
      ctx.lineWidth = 1.5;
      ctx.beginPath();
      ctx.moveTo(0, floorY - h * 0.06);
      ctx.lineTo(w, floorY - h * 0.06);
      ctx.stroke();

      // 4. Reflective showroom floor
      const floorGrad = ctx.createLinearGradient(0, floorY - h * 0.06, 0, h);
      floorGrad.addColorStop(0, '#0A0D14');
      floorGrad.addColorStop(1, Colors.ShowroomFloor);
      ctx.fillStyle = floorGrad;
      ctx.fillRect(0, floorY - h * 0.06, w, h - (floorY - h * 0.06));

      // Outer turntable ring
      const ringGrad = ctx.createLinearGradient(w * 0.05, 0, w * 0.95, 0);
      ringGrad.addColorStop(0, 'rgba(0,0,0,0)');
      ringGrad.addColorStop(0.25, hexWithAlpha(Colors.TelemetryCyan, 0.34));
      ringGrad.addColorStop(0.5, 'rgba(255,255,255,0.26)');
      ringGrad.addColorStop(0.75, hexWithAlpha(car.stripeColor, 0.38));
      ringGrad.addColorStop(1, 'rgba(0,0,0,0)');
      ctx.strokeStyle = ringGrad;
      drawOvalStroke(ctx, w * 0.05, floorY - h * 0.045, w * 0.9, h * 0.19, 2.2);

      ctx.strokeStyle = 'rgba(255, 255, 255, 0.05)';
      drawOvalStroke(ctx, w * 0.1, floorY - h * 0.025, w * 0.8, h * 0.14, 1.2);

      // Perspective floor grid lines
      ctx.strokeStyle = 'rgba(255, 255, 255, 0.04)';
      ctx.lineWidth = 1;
      for (let i = 1; i <= 4; i++) {
        const gy = floorY + (h - floorY) * (i / 4);
        ctx.beginPath();
        ctx.moveTo(0, gy);
        ctx.lineTo(w, gy);
        ctx.stroke();
      }

      // 5. Soft showroom reflection
      const reflGrad = ctx.createLinearGradient(0, floorY, 0, h * 0.94);
      reflGrad.addColorStop(0, hexWithAlpha(car.primaryColor, 0.18));
      reflGrad.addColorStop(1, 'rgba(0,0,0,0)');
      ctx.fillStyle = reflGrad;
      drawOvalFill(ctx, w * 0.12, floorY, w * 0.76, h * 0.15);

      // 6. Neon underglow aura
      const neonHex = NEON_META[car.neonColor].color;
      if (neonHex) {
        const neonGrad = ctx.createRadialGradient(
          w * 0.5,
          floorY + h * 0.01,
          0,
          w * 0.5,
          floorY + h * 0.01,
          w * 0.46
        );
        neonGrad.addColorStop(0, hexWithAlpha(neonHex, 0.72));
        neonGrad.addColorStop(0.5, hexWithAlpha(neonHex, 0.25));
        neonGrad.addColorStop(1, 'rgba(0,0,0,0)');
        ctx.fillStyle = neonGrad;
        drawOvalFill(ctx, w * 0.06, floorY - h * 0.07, w * 0.88, h * 0.2);
      }

      // 7. Contact shadows
      ctx.fillStyle = 'rgba(0, 0, 0, 0.45)';
      drawOvalFill(ctx, w * 0.06, floorY - h * 0.04, w * 0.88, h * 0.16);
      ctx.fillStyle = 'rgba(0, 0, 0, 0.82)';
      drawOvalFill(ctx, w * 0.11, floorY - h * 0.015, w * 0.78, h * 0.095);

      // 8. Car illustration
      drawStyledSideCar(ctx, car, w, h, floorY);

      ctx.restore();
    };

    render();
    const ro = new ResizeObserver(render);
    ro.observe(canvas);
    return () => ro.disconnect();
  }, [car, ambientPhase]);

  return <canvas ref={canvasRef} className={`w-full h-full block ${className}`} />;
};

export const MapPreviewCanvas: React.FC<{
  map: GameMap;
  weather?: WeatherType;
  timeOfDay?: TimeOfDay;
  className?: string;
}> = ({
  map,
  weather = WeatherType.SUNNY,
  timeOfDay = map.isNight ? TimeOfDay.NIGHT : TimeOfDay.DAY,
  className = '',
}) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    const showNight = map.isNight || timeOfDay === TimeOfDay.NIGHT;

    const render = () => {
      const rect = canvas.getBoundingClientRect();
      const w = rect.width;
      const h = rect.height;
      if (w <= 0 || h <= 0) return;
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const targetW = Math.round(w * dpr);
      const targetH = Math.round(h * dpr);
      if (canvas.width !== targetW || canvas.height !== targetH) {
        canvas.width = targetW;
        canvas.height = targetH;
      }

      const ctx = canvas.getContext('2d');
      if (!ctx) return;
      ctx.save();
      ctx.scale(dpr, dpr);

      const horizonY = h * 0.44;
      const skyTop = showNight && !map.isNight ? '#02040A' : map.skyTop;
      const skyMid = showNight && !map.isNight ? '#0F172A' : map.skyMid;
      const skyHor = showNight && !map.isNight ? '#1E1B4B' : map.skyHorizon;

      const skyGrad = ctx.createLinearGradient(0, 0, 0, horizonY);
      skyGrad.addColorStop(0, skyTop);
      skyGrad.addColorStop(0.5, skyMid);
      skyGrad.addColorStop(1, skyHor);
      ctx.fillStyle = skyGrad;
      ctx.fillRect(0, 0, w, horizonY + 2);

      if (showNight) {
        const stars = [0.12, 0.16, 0.27, 0.09, 0.42, 0.2, 0.65, 0.12, 0.84, 0.18];
        ctx.fillStyle = hexWithAlpha(Colors.PureWhite, 0.65);
        for (let i = 0; i < stars.length; i += 2) {
          ctx.beginPath();
          ctx.arc(w * stars[i], horizonY * stars[i + 1] * 2.5, 1.8, 0, Math.PI * 2);
          ctx.fill();
        }
      }

      // Sun / Moon
      const cx = w * 0.76;
      const cy = horizonY * 0.42;
      const sunGrad = ctx.createRadialGradient(cx, cy, 0, cx, cy, w * 0.18);
      sunGrad.addColorStop(0, hexWithAlpha(map.sunOrMoonColor, 0.9));
      sunGrad.addColorStop(0.5, hexWithAlpha(map.sunOrMoonColor, 0.22));
      sunGrad.addColorStop(1, 'rgba(0,0,0,0)');
      ctx.fillStyle = sunGrad;
      ctx.beginPath();
      ctx.arc(cx, cy, w * 0.18, 0, Math.PI * 2);
      ctx.fill();

      ctx.fillStyle = map.sunOrMoonColor;
      ctx.beginPath();
      ctx.arc(cx, cy, h * 0.065, 0, Math.PI * 2);
      ctx.fill();

      // 2. Horizon silhouette
      if (
        map.sceneryTheme === SceneryTheme.CITY_SKYLINE ||
        map.sceneryTheme === SceneryTheme.NIGHT_METROPOLIS
      ) {
        const bwList = [0.08, 0.07, 0.09, 0.06, 0.1, 0.07, 0.08, 0.09, 0.07];
        const bhList = [0.16, 0.26, 0.2, 0.3, 0.18, 0.28, 0.22, 0.25, 0.15];
        let bx = 0.04;
        for (let i = 0; i < bwList.length; i++) {
          const bw = w * bwList[i];
          const bh = h * bhList[i];
          ctx.fillStyle = map.mountainFrontColor;
          ctx.fillRect(w * bx, horizonY - bh, bw * 0.92, bh + 2);
          if (map.isNight || showNight) {
            ctx.fillStyle =
              i % 2 === 0
                ? hexWithAlpha(Colors.CoinGold, 0.65)
                : hexWithAlpha(Colors.TelemetryCyan, 0.65);
            for (let row = 1; row <= 3; row++) {
              ctx.fillRect(w * bx + bw * 0.24, horizonY - bh + row * 12, bw * 0.42, 3);
            }
          }
          bx += bwList[i] + 0.015;
        }
      } else if (map.sceneryTheme === SceneryTheme.DESERT_DUNES) {
        ctx.beginPath();
        ctx.moveTo(0, horizonY);
        ctx.lineTo(w * 0.12, horizonY - h * 0.14);
        ctx.lineTo(w * 0.3, horizonY - h * 0.14);
        ctx.lineTo(w * 0.38, horizonY - h * 0.04);
        ctx.lineTo(w * 0.62, horizonY - h * 0.16);
        ctx.lineTo(w * 0.82, horizonY - h * 0.16);
        ctx.lineTo(w, horizonY - h * 0.06);
        ctx.lineTo(w, horizonY);
        ctx.closePath();
        ctx.fillStyle = map.mountainFrontColor;
        ctx.fill();
      } else {
        ctx.beginPath();
        ctx.moveTo(0, horizonY);
        ctx.lineTo(w * 0.16, horizonY - h * 0.16);
        ctx.lineTo(w * 0.34, horizonY - h * 0.07);
        ctx.lineTo(w * 0.54, horizonY - h * 0.2);
        ctx.lineTo(w * 0.74, horizonY - h * 0.08);
        ctx.lineTo(w * 0.9, horizonY - h * 0.15);
        ctx.lineTo(w, horizonY - h * 0.04);
        ctx.lineTo(w, horizonY);
        ctx.closePath();
        ctx.fillStyle = map.mountainFrontColor;
        ctx.fill();

        if (map.sceneryTheme === SceneryTheme.SNOW_ALPINE) {
          ctx.beginPath();
          ctx.moveTo(w * 0.49, horizonY - h * 0.14);
          ctx.lineTo(w * 0.54, horizonY - h * 0.2);
          ctx.lineTo(w * 0.59, horizonY - h * 0.14);
          ctx.closePath();
          ctx.fillStyle = hexWithAlpha(Colors.PureWhite, 0.9);
          ctx.fill();
        }
      }

      // 3. Terrain
      const terGrad = ctx.createLinearGradient(0, horizonY, 0, h);
      terGrad.addColorStop(0, map.terrainDarkColor);
      terGrad.addColorStop(1, map.terrainLightColor);
      ctx.fillStyle = terGrad;
      ctx.fillRect(0, horizonY, w, h - horizonY);

      if (map.sceneryTheme === SceneryTheme.COASTAL_OCEAN) {
        const seaGrad = ctx.createLinearGradient(0, horizonY, 0, h);
        seaGrad.addColorStop(0, '#0369A1');
        seaGrad.addColorStop(1, '#0EA5E9');
        ctx.fillStyle = seaGrad;
        ctx.fillRect(w * 0.52, horizonY, w * 0.48, h - horizonY);

        ctx.fillStyle = '#E5C794';
        ctx.fillRect(0, horizonY, w * 0.52, h - horizonY);
      }

      // 4. Curved 4-lane two-way road preview
      const curveShift = w * 0.09 * map.roadCurvatureStrength;
      const topCenter = w * 0.5 + curveShift;
      const botCenter = w * 0.5;
      const topRoadW = w * 0.14;
      const botRoadW = w * 0.72;

      ctx.beginPath();
      ctx.moveTo(topCenter - topRoadW * 0.56, horizonY);
      ctx.lineTo(topCenter + topRoadW * 0.56, horizonY);
      ctx.lineTo(botCenter + botRoadW * 0.55, h);
      ctx.lineTo(botCenter - botRoadW * 0.55, h);
      ctx.closePath();
      ctx.fillStyle = map.shoulderColor;
      ctx.fill();

      ctx.beginPath();
      ctx.moveTo(topCenter - topRoadW * 0.5, horizonY);
      ctx.lineTo(topCenter + topRoadW * 0.5, horizonY);
      ctx.lineTo(botCenter + botRoadW * 0.5, h);
      ctx.lineTo(botCenter - botRoadW * 0.5, h);
      ctx.closePath();
      const roadGrad = ctx.createLinearGradient(0, horizonY, 0, h);
      roadGrad.addColorStop(0, map.roadTopColor);
      roadGrad.addColorStop(1, map.roadBottomColor);
      ctx.fillStyle = roadGrad;
      ctx.fill();

      // Edge lines
      ctx.strokeStyle = map.edgeLineColor;
      ctx.lineWidth = 2.5;
      ctx.beginPath();
      ctx.moveTo(topCenter - topRoadW * 0.47, horizonY);
      ctx.lineTo(botCenter - botRoadW * 0.47, h);
      ctx.moveTo(topCenter + topRoadW * 0.47, horizonY);
      ctx.lineTo(botCenter + botRoadW * 0.47, h);
      ctx.stroke();

      // Lane dashes
      ctx.strokeStyle =
        map.isNight || showNight
          ? hexWithAlpha(Colors.TelemetryCyan, 0.85)
          : hexWithAlpha(Colors.PureWhite, 0.8);
      ctx.lineWidth = 1.8;
      for (const laneOffset of [-0.25, 0.25]) {
        for (let seg = 0; seg < 4; seg++) {
          const t0 = seg * 0.25 + 0.04;
          const t1 = t0 + 0.14;
          const x0 =
            topCenter +
            topRoadW * laneOffset +
            (botCenter + botRoadW * laneOffset - (topCenter + topRoadW * laneOffset)) * t0;
          const y0 = horizonY + (h - horizonY) * t0;
          const x1 =
            topCenter +
            topRoadW * laneOffset +
            (botCenter + botRoadW * laneOffset - (topCenter + topRoadW * laneOffset)) * t1;
          const y1 = horizonY + (h - horizonY) * t1;
          ctx.beginPath();
          ctx.moveTo(x0, y0);
          ctx.lineTo(x1, y1);
          ctx.stroke();
        }
      }

      // Double center divider
      ctx.strokeStyle = map.isNight || showNight ? '#F59E0B' : '#FACC15';
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.moveTo(topCenter - topRoadW * 0.02, horizonY);
      ctx.lineTo(botCenter - botRoadW * 0.015, h);
      ctx.moveTo(topCenter + topRoadW * 0.02, horizonY);
      ctx.lineTo(botCenter + botRoadW * 0.015, h);
      ctx.stroke();

      // Foreground prop accent
      if (map.sceneryTheme === SceneryTheme.DESERT_DUNES) {
        ctx.fillStyle = '#15803D';
        ctx.beginPath();
        ctx.arc(w * 0.14, h * 0.7, 6, 0, Math.PI * 2);
        ctx.fill();
        ctx.fillRect(w * 0.14 - 3, h * 0.63, 6, 22);
      } else if (map.sceneryTheme === SceneryTheme.COASTAL_OCEAN) {
        ctx.fillStyle = '#78350F';
        ctx.fillRect(w * 0.16, h * 0.56, 4, 28);
        ctx.fillStyle = '#16A34A';
        ctx.beginPath();
        ctx.arc(w * 0.18, h * 0.54, 9, 0, Math.PI * 2);
        ctx.fill();
      } else if (
        map.sceneryTheme === SceneryTheme.FOREST_WOODS ||
        map.sceneryTheme === SceneryTheme.MOUNTAIN_CLIFFS
      ) {
        ctx.fillStyle = '#14532D';
        ctx.beginPath();
        ctx.arc(w * 0.15, h * 0.64, 10, 0, Math.PI * 2);
        ctx.arc(w * 0.85, h * 0.66, 10, 0, Math.PI * 2);
        ctx.fill();
      } else if (map.sceneryTheme === SceneryTheme.SNOW_ALPINE) {
        ctx.fillStyle = '#1E3A5F';
        ctx.beginPath();
        ctx.arc(w * 0.15, h * 0.65, 10, 0, Math.PI * 2);
        ctx.fill();
        ctx.fillStyle = Colors.PureWhite;
        ctx.beginPath();
        ctx.arc(w * 0.15, h * 0.61, 5, 0, Math.PI * 2);
        ctx.fill();
      } else {
        ctx.fillStyle = map.guardrailColor;
        ctx.fillRect(w * 0.16, h * 0.5, 3, 34);
        ctx.fillStyle =
          map.isNight || showNight ? Colors.TelemetryCyan : Colors.CoinGold;
        ctx.beginPath();
        ctx.arc(w * 0.19, h * 0.5, 5, 0, Math.PI * 2);
        ctx.fill();
      }

      // Weather preview overlay
      if (weather === WeatherType.RAIN) {
        ctx.fillStyle = 'rgba(15, 23, 42, 0.24)';
        ctx.fillRect(0, 0, w, h);
        ctx.strokeStyle = 'rgba(186, 230, 253, 0.55)';
        ctx.lineWidth = 1.6;
        for (let r = 0; r <= 14; r++) {
          const rx = w * ((r * 0.073 + 0.04) % 1);
          const ry = h * ((r * 0.19 + 0.08) % 0.85);
          ctx.beginPath();
          ctx.moveTo(rx, ry);
          ctx.lineTo(rx - 6, ry + 14);
          ctx.stroke();
        }
      } else if (weather === WeatherType.FOG) {
        const fogGrad = ctx.createLinearGradient(0, horizonY * 0.4, 0, h * 0.85);
        fogGrad.addColorStop(0, 'rgba(203, 213, 225, 0.2)');
        fogGrad.addColorStop(0.5, 'rgba(226, 232, 240, 0.42)');
        fogGrad.addColorStop(1, 'rgba(0,0,0,0)');
        ctx.fillStyle = fogGrad;
        ctx.fillRect(0, 0, w, h);
      } else if (weather === WeatherType.SNOW) {
        ctx.fillStyle = hexWithAlpha(Colors.PureWhite, 0.78);
        for (let s = 0; s <= 14; s++) {
          const sx = w * ((s * 0.089 + 0.05) % 1);
          const sy = h * ((s * 0.17 + 0.06) % 0.88);
          ctx.beginPath();
          ctx.arc(sx, sy, 2.2, 0, Math.PI * 2);
          ctx.fill();
        }
      }

      // Bottom fade
      const fadeGrad = ctx.createLinearGradient(0, h * 0.65, 0, h);
      fadeGrad.addColorStop(0, 'rgba(0,0,0,0)');
      fadeGrad.addColorStop(1, hexWithAlpha(Colors.CarbonPanel, 0.88));
      ctx.fillStyle = fadeGrad;
      ctx.fillRect(0, h * 0.65, w, h * 0.35);

      ctx.restore();
    };

    render();
    const ro = new ResizeObserver(render);
    ro.observe(canvas);
    return () => ro.disconnect();
  }, [map, weather, timeOfDay]);

  return <canvas ref={canvasRef} className={`w-full h-full block ${className}`} />;
};
