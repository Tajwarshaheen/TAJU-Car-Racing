import { RacingEngine, RacingSessionState } from '../game/RacingEngine';
import { Colors, hexWithAlpha, lerpColor } from '../theme/colors';
import {
  CarBodyStyle,
  GRAPHICS_QUALITY_META,
  GameMap,
  GraphicsQuality,
  NEON_META,
  RaceCar,
  SceneryTheme,
  SpoilerStyle,
  WINDOW_TINT_META,
  WeatherType,
} from '../types/racing';

const LANE_DIVIDER_OFFSETS = [-0.25, 0.25];
const clamp = (v: number, min: number, max: number) => Math.max(min, Math.min(max, v));

function perspectiveProgress(z: number): number {
  const c = clamp(z, 0, 1.2);
  return 0.24 * c + 0.76 * c * c;
}

function perspectiveY(z: number, horizonY: number, totalH: number): number {
  return horizonY + (totalH - horizonY) * perspectiveProgress(z);
}

function perspectiveRoadWidth(z: number, topW: number, bottomW: number): number {
  return topW + (bottomW - topW) * perspectiveProgress(z);
}

function perspectiveCenterX(
  z: number,
  vanishX: number,
  baseCenterX: number,
  curveOffset: number,
  viewportWidth: number
): number {
  const linearCenter = vanishX + (baseCenterX - vanishX) * perspectiveProgress(z);
  const curveFactor = clamp(1 - z, 0, 1);
  return linearCenter + curveOffset * viewportWidth * 0.2 * curveFactor * curveFactor;
}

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
  ctx.ellipse(
    left + width / 2,
    top + height / 2,
    Math.max(0.5, width / 2),
    Math.max(0.5, height / 2),
    0,
    0,
    Math.PI * 2
  );
  ctx.fill();
}

export interface HighwayRenderParams {
  ctx: CanvasRenderingContext2D;
  w: number;
  h: number;
  sessionState: RacingSessionState;
  map: GameMap;
  car: RaceCar;
  graphicsQuality: GraphicsQuality;
  horizonRatio: number;
  roadWidthScale: number;
  camTrackMult: number;
  chaseAlpha: number;
  hoodAlpha: number;
  cockpitAlpha: number;
}

export function drawPseudo3DHighway({
  ctx,
  w,
  h,
  sessionState,
  map,
  car,
  graphicsQuality,
  horizonRatio,
  roadWidthScale,
  camTrackMult,
  chaseAlpha,
  hoodAlpha,
  cockpitAlpha,
}: HighwayRenderParams): void {
  if (w <= 0 || h <= 0) return;

  const horizonY = h * horizonRatio;
  const camShift = (sessionState.playerXNorm - 0.5) * w * camTrackMult;
  const vanishX = w * 0.5 - camShift;
  const baseCenterX = w * 0.5 - camShift * (0.25 + (roadWidthScale - 1) * 1.2);
  const curveOffset = sessionState.roadCurveOffset;

  const nightBlend = clamp(sessionState.nightBlend, 0, 1);
  const effectiveNight = nightBlend > 0.45;
  const weather = sessionState.weather;
  const weatherOvercast =
    weather === WeatherType.RAIN
      ? 0.34
      : weather === WeatherType.FOG
        ? 0.28
        : weather === WeatherType.SNOW
          ? 0.2
          : 0;

  const skyDarkT = map.isNight ? 0 : nightBlend * 0.92;
  const effSkyTop = lerpColor(lerpColor(map.skyTop, '#02040A', skyDarkT), '#334155', weatherOvercast);
  const effSkyMid = lerpColor(lerpColor(map.skyMid, '#090D1C', skyDarkT), '#475569', weatherOvercast);
  const effSkyHorizon = lerpColor(
    lerpColor(map.skyHorizon, '#1E1B4B', skyDarkT),
    '#94A3B8',
    weatherOvercast
  );
  const effTerrainLight = lerpColor(map.terrainLightColor, '#0B101B', skyDarkT * 0.85);
  const effTerrainDark = lerpColor(map.terrainDarkColor, '#060911', skyDarkT * 0.85);
  const effShoulder = lerpColor(
    lerpColor(map.shoulderColor, '#1E293B', skyDarkT * 0.7),
    '#CBD5E1',
    weather === WeatherType.SNOW ? 0.42 : 0
  );
  const effRoadTop = lerpColor(map.roadTopColor, '#121622', skyDarkT * 0.8);
  const effRoadBottom = lerpColor(map.roadBottomColor, '#07090F', skyDarkT * 0.8);

  const isLandscapeViewport = w > h;
  const bottomRoadW = isLandscapeViewport ? w * 0.84 * roadWidthScale : w * 0.94 * roadWidthScale;
  const topRoadW = w * (isLandscapeViewport ? 0.135 : 0.145) * (0.85 + 0.15 * roadWidthScale);

  // 1. Sky & celestial glow
  const skyGrad = ctx.createLinearGradient(0, 0, 0, horizonY);
  skyGrad.addColorStop(0, effSkyTop);
  skyGrad.addColorStop(0.5, effSkyMid);
  skyGrad.addColorStop(1, effSkyHorizon);
  ctx.fillStyle = skyGrad;
  ctx.fillRect(0, 0, w, horizonY + 2);

  if (effectiveNight) {
    const starAlpha = clamp((nightBlend - 0.4) * 1.4, 0, 0.78);
    const starCoords = [
      0.08, 0.14, 0.19, 0.28, 0.31, 0.11, 0.46, 0.22,
      0.58, 0.13, 0.72, 0.25, 0.86, 0.16, 0.93, 0.3,
    ];
    ctx.fillStyle = hexWithAlpha(Colors.PureWhite, starAlpha);
    for (let i = 0; i < starCoords.length; i += 2) {
      ctx.beginPath();
      ctx.arc(w * starCoords[i], horizonY * starCoords[i + 1] * 2.1, 1.8, 0, Math.PI * 2);
      ctx.fill();
    }
  }

  const sunX = vanishX + w * 0.14 + curveOffset * w * 0.08;
  const sunY = horizonY * 0.7;
  const sunR = w * 0.24;
  const sunGrad = ctx.createRadialGradient(sunX, sunY, 0, sunX, sunY, sunR);
  sunGrad.addColorStop(0, hexWithAlpha(map.sunOrMoonColor, effectiveNight ? 0.75 : 0.88));
  sunGrad.addColorStop(0.5, hexWithAlpha(map.sunOrMoonColor, 0.25));
  sunGrad.addColorStop(1, 'rgba(0,0,0,0)');
  ctx.fillStyle = sunGrad;
  ctx.beginPath();
  ctx.arc(sunX, sunY, sunR, 0, Math.PI * 2);
  ctx.fill();

  if (effectiveNight) {
    ctx.fillStyle = map.sunOrMoonColor;
    ctx.beginPath();
    ctx.arc(sunX, sunY, Math.min(w, h) * 0.032, 0, Math.PI * 2);
    ctx.fill();
  }

  // 2. Environment-specific Horizon Skyline
  drawEnvironmentHorizon(ctx, map, effectiveNight, w, h, horizonY, camShift, curveOffset);

  // 3. Perspective ground bands
  const qualityMeta = GRAPHICS_QUALITY_META[graphicsQuality];
  const segmentCount = Math.max(8, qualityMeta.roadSlices);
  const offset = sessionState.roadOffsetNorm;
  for (let i = 0; i < segmentCount; i++) {
    const z0 = i / segmentCount;
    const z1 = (i + 1) / segmentCount;
    const y0 = perspectiveY(z0, horizonY, h);
    const y1 = perspectiveY(z1, horizonY, h);
    const bandIndex = (i - Math.trunc(offset * segmentCount) + segmentCount * 4) % 2;
    ctx.fillStyle = bandIndex === 0 ? effTerrainLight : effTerrainDark;
    ctx.fillRect(0, y0, w, y1 - y0 + 1.5);

    if (map.sceneryTheme === SceneryTheme.COASTAL_OCEAN) {
      const cMid = perspectiveCenterX((z0 + z1) * 0.5, vanishX, baseCenterX, curveOffset, w);
      const rwMid = perspectiveRoadWidth((z0 + z1) * 0.5, topRoadW, bottomRoadW);
      const beachColor = bandIndex === 0 ? '#E7D09E' : '#D6BA84';
      const seaColor = bandIndex === 0 ? '#0284C7' : '#0369A1';
      const leftW = Math.max(0, cMid - rwMid * 0.5);
      if (leftW > 0) {
        ctx.fillStyle = beachColor;
        ctx.fillRect(0, y0, leftW, y1 - y0 + 1.5);
      }
      const rightStart = clamp(cMid + rwMid * 0.59, 0, w);
      if (rightStart < w) {
        ctx.fillStyle = seaColor;
        ctx.fillRect(rightStart, y0, w - rightStart, y1 - y0 + 1.5);
        if (bandIndex === 0) {
          ctx.strokeStyle = 'rgba(186, 230, 253, 0.45)';
          ctx.lineWidth = 2;
          ctx.beginPath();
          ctx.moveTo(rightStart + 6, (y0 + y1) * 0.5);
          ctx.lineTo(w, (y0 + y1) * 0.5);
          ctx.stroke();
        }
      }
    }
  }

  // 4. Curved Road Shoulders & Asphalt Surface Slices
  const roadSlices = Math.max(8, qualityMeta.roadSlices);
  for (let i = 0; i < roadSlices; i++) {
    const z0 = i / roadSlices;
    const z1 = (i + 1) / roadSlices;
    const y0 = perspectiveY(z0, horizonY, h);
    const y1 = perspectiveY(z1, horizonY, h);
    const rw0 = perspectiveRoadWidth(z0, topRoadW, bottomRoadW);
    const rw1 = perspectiveRoadWidth(z1, topRoadW, bottomRoadW);
    const c0 = perspectiveCenterX(z0, vanishX, baseCenterX, curveOffset, w);
    const c1 = perspectiveCenterX(z1, vanishX, baseCenterX, curveOffset, w);
    const sh0 = rw0 * 0.065;
    const sh1 = rw1 * 0.065;

    ctx.beginPath();
    ctx.moveTo(c0 - rw0 * 0.5 - sh0, y0);
    ctx.lineTo(c0 + rw0 * 0.5 + sh0, y0);
    ctx.lineTo(c1 + rw1 * 0.5 + sh1, y1 + 1);
    ctx.lineTo(c1 - rw1 * 0.5 - sh1, y1 + 1);
    ctx.closePath();
    ctx.fillStyle = effShoulder;
    ctx.fill();

    const t = (z0 + z1) * 0.5;
    ctx.beginPath();
    ctx.moveTo(c0 - rw0 * 0.5, y0);
    ctx.lineTo(c0 + rw0 * 0.5, y0);
    ctx.lineTo(c1 + rw1 * 0.5, y1 + 1);
    ctx.lineTo(c1 - rw1 * 0.5, y1 + 1);
    ctx.closePath();
    ctx.fillStyle = lerpColor(effRoadTop, effRoadBottom, t);
    ctx.fill();
  }

  if (weather === WeatherType.RAIN) {
    const wetGrad = ctx.createLinearGradient(0, horizonY, 0, h);
    wetGrad.addColorStop(0, 'rgba(56, 189, 248, 0.08)');
    wetGrad.addColorStop(1, 'rgba(14, 165, 233, 0.16)');
    ctx.fillStyle = wetGrad;
    ctx.fillRect(0, horizonY, w, h - horizonY);
  }

  // Tire tracks, Edge lines & Double Central Divider
  const centerDividerColor = map.isNight ? '#F59E0B' : '#FACC15';
  const outerColor = map.isNight
    ? hexWithAlpha(Colors.TelemetryCyan, 0.7)
    : hexWithAlpha(Colors.PureWhite, 0.85);
  for (let i = 0; i < roadSlices; i++) {
    const z0 = i / roadSlices;
    const z1 = (i + 1) / roadSlices;
    const y0 = perspectiveY(z0, horizonY, h);
    const y1 = perspectiveY(z1, horizonY, h);
    const rw0 = perspectiveRoadWidth(z0, topRoadW, bottomRoadW);
    const rw1 = perspectiveRoadWidth(z1, topRoadW, bottomRoadW);
    const c0 = perspectiveCenterX(z0, vanishX, baseCenterX, curveOffset, w);
    const c1 = perspectiveCenterX(z1, vanishX, baseCenterX, curveOffset, w);

    ctx.strokeStyle = 'rgba(0, 0, 0, 0.14)';
    ctx.lineWidth = 5 + 13 * z1;
    for (let lane = 0; lane < RacingEngine.LANE_COUNT; lane++) {
      const laneNorm = RacingEngine.laneCenter(lane) - 0.5;
      ctx.beginPath();
      ctx.moveTo(c0 + rw0 * laneNorm, y0);
      ctx.lineTo(c1 + rw1 * laneNorm, y1);
      ctx.stroke();
    }

    ctx.strokeStyle = 'rgba(10, 13, 18, 0.72)';
    ctx.lineWidth = 4 + 11 * z1;
    ctx.beginPath();
    ctx.moveTo(c0, y0);
    ctx.lineTo(c1, y1);
    ctx.stroke();

    ctx.strokeStyle = centerDividerColor;
    ctx.lineWidth = 1.6 + 3 * z1;
    ctx.beginPath();
    ctx.moveTo(c0 - rw0 * 0.011, y0);
    ctx.lineTo(c1 - rw1 * 0.011, y1);
    ctx.moveTo(c0 + rw0 * 0.011, y0);
    ctx.lineTo(c1 + rw1 * 0.011, y1);
    ctx.stroke();

    const edgeStroke = 2 + 4.2 * z1;
    ctx.strokeStyle = map.edgeLineColor;
    ctx.lineWidth = edgeStroke;
    ctx.beginPath();
    ctx.moveTo(c0 - rw0 * 0.492, y0);
    ctx.lineTo(c1 - rw1 * 0.492, y1);
    ctx.moveTo(c0 + rw0 * 0.492, y0);
    ctx.lineTo(c1 + rw1 * 0.492, y1);
    ctx.stroke();

    ctx.strokeStyle = outerColor;
    ctx.lineWidth = edgeStroke * 0.8;
    ctx.beginPath();
    ctx.moveTo(c0 - rw0 * 0.532, y0);
    ctx.lineTo(c1 - rw1 * 0.532, y1);
    ctx.moveTo(c0 + rw0 * 0.532, y0);
    ctx.lineTo(c1 + rw1 * 0.532, y1);
    ctx.stroke();
  }

  // 5. Animated scrolling dashed lane dividers
  const dashCount = 7;
  const dashStep = 1 / dashCount;
  const scrollZ = (sessionState.roadOffsetNorm * 2.5) % dashStep;
  const dashColor = map.isNight
    ? hexWithAlpha(Colors.TelemetryCyan, 0.92)
    : hexWithAlpha(Colors.PureWhite, 0.9);
  for (let d = 0; d <= dashCount; d++) {
    const zStart = Math.max(0, d * dashStep + scrollZ - dashStep);
    const zEnd = Math.min(1.02, zStart + dashStep * 0.52);
    if (zEnd <= 0 || zStart >= 1) continue;

    for (const laneOffset of LANE_DIVIDER_OFFSETS) {
      drawPerspectiveQuadSegment(
        ctx,
        zStart,
        zEnd,
        laneOffset,
        0.0065,
        vanishX,
        baseCenterX,
        curveOffset,
        w,
        topRoadW,
        bottomRoadW,
        horizonY,
        h,
        dashColor
      );
    }

    const studEnd = Math.min(1.02, zStart + dashStep * 0.14);
    drawPerspectiveQuadSegment(
      ctx,
      zStart,
      studEnd,
      0,
      0.0035,
      vanishX,
      baseCenterX,
      curveOffset,
      w,
      topRoadW,
      bottomRoadW,
      horizonY,
      h,
      'rgba(254, 240, 138, 0.92)'
    );
  }

  // 6. Curved Guardrails
  drawCurvedGuardrail(
    ctx,
    vanishX,
    baseCenterX,
    curveOffset,
    w,
    topRoadW,
    bottomRoadW,
    horizonY,
    h,
    true,
    sessionState.roadOffsetNorm,
    map.guardrailColor
  );
  drawCurvedGuardrail(
    ctx,
    vanishX,
    baseCenterX,
    curveOffset,
    w,
    topRoadW,
    bottomRoadW,
    horizonY,
    h,
    false,
    sessionState.roadOffsetNorm,
    map.guardrailColor
  );

  // 7. Environment-specific Roadside Scenery & Props
  const propCount = 6;
  const propStep = 1 / propCount;
  const propScroll = (sessionState.roadOffsetNorm * 1.8) % propStep;
  for (let i = 0; i < propCount; i++) {
    const z = clamp(i * propStep + propScroll, 0.02, 1.05);
    const py = perspectiveY(z, horizonY, h);
    const rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW);
    const cx = perspectiveCenterX(z, vanishX, baseCenterX, curveOffset, w);
    const scale = 0.16 + 0.94 * perspectiveProgress(z);
    drawEnvironmentProps(ctx, map.sceneryTheme, cx, py, rw, scale, i, map.guardrailColor);
  }

  // 8. Collectible spinning 3D gold coins
  const spinFactor = Math.max(0.28, Math.abs(Math.cos(sessionState.elapsedSeconds * 5.5)));
  for (const coin of sessionState.coins) {
    const z = clamp(coin.yNorm, 0, 1.08);
    const cy = perspectiveY(z, horizonY, h);
    const rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW);
    const cxRoad = perspectiveCenterX(z, vanishX, baseCenterX, curveOffset, w);
    const cx = cxRoad + (coin.xNorm - 0.5) * rw;
    const radius = clamp(rw * 0.042, 4, 20);

    ctx.fillStyle = 'rgba(0, 0, 0, 0.45)';
    drawOvalFill(ctx, cx - radius * 0.8, cy + radius * 0.65, radius * 1.6, radius * 0.45);

    ctx.fillStyle = hexWithAlpha(Colors.CoinGold, map.isNight ? 0.42 : 0.25);
    ctx.beginPath();
    ctx.arc(cx, cy, radius * 1.45, 0, Math.PI * 2);
    ctx.fill();

    ctx.fillStyle = Colors.CoinGold;
    drawOvalFill(ctx, cx - radius * spinFactor, cy - radius, radius * 2 * spinFactor, radius * 2);

    ctx.fillStyle = '#FFF3C4';
    drawOvalFill(
      ctx,
      cx - radius * 0.45 * spinFactor,
      cy - radius * 0.55,
      radius * 0.9 * spinFactor,
      radius * 1.1
    );
  }

  // 9. Perspective Traffic Vehicles (sorted back-to-front by z)
  const sortedTraffic = [...sessionState.traffic].sort((a, b) => a.yNorm - b.yNorm);
  for (const trafficCar of sortedTraffic) {
    const z = clamp(trafficCar.yNorm, 0, 1.15);
    const cy = perspectiveY(z, horizonY, h);
    const rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW);
    const cxRoad = perspectiveCenterX(z, vanishX, baseCenterX, curveOffset, w);
    const cx = cxRoad + (trafficCar.xNorm - 0.5) * rw;
    const depthScale = Math.max(0.14, perspectiveProgress(z));
    const carW = Math.min(rw * 0.155, h * 0.3 * depthScale);
    const carH = Math.min(carW * 0.88, h * 0.21 * depthScale);

    const bodyColor = trafficCar.isOncoming
      ? trafficCar.styleIndex === 0
        ? '#E2E8F0'
        : trafficCar.styleIndex === 1
          ? '#DC2626'
          : trafficCar.styleIndex === 2
            ? '#3B82F6'
            : '#F59E0B'
      : trafficCar.styleIndex === 0
        ? '#2563EB'
        : trafficCar.styleIndex === 1
          ? '#D97706'
          : trafficCar.styleIndex === 2
            ? '#94A3B8'
            : '#059669';

    drawPerspectiveTrafficCar(
      ctx,
      cx,
      cy,
      carW,
      carH,
      bodyColor,
      effectiveNight,
      trafficCar.isOncoming,
      trafficCar.isBraking
    );
  }

  // 10. Camera-Mode Vehicle / Cockpit Rendering
  const pz = RacingEngine.PLAYER_Y_NORM;
  const py = perspectiveY(pz, horizonY, h);
  const pRoadW = perspectiveRoadWidth(pz, topRoadW, bottomRoadW);
  const pRoadCenter = perspectiveCenterX(pz, vanishX, baseCenterX, curveOffset, w);
  const px = pRoadCenter + (sessionState.playerXNorm - 0.5) * pRoadW;
  const rawCarW =
    pRoadW * (car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV ? 0.168 : 0.16);
  const pCarW = Math.min(rawCarW, h * 0.27);
  const aspectRatio = car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV ? 0.96 : 0.84;
  const pCarH = Math.min(pCarW * aspectRatio, h * 0.2);
  const tiltDegrees = sessionState.smoothSteer * 5.5;
  const bounceAmplitude = 0.6 + (sessionState.speedFloatKmh / 240) * 1;
  const bounceOffset = Math.sin(sessionState.elapsedSeconds * 28) * bounceAmplitude;

  if (chaseAlpha > 0.02) {
    drawPerspectivePlayerCar(
      ctx,
      px,
      py + bounceOffset,
      pCarW,
      pCarH,
      car,
      effectiveNight || weather === WeatherType.FOG,
      tiltDegrees,
      sessionState.smoothSteer,
      sessionState.isBraking,
      sessionState.isNitroActive,
      chaseAlpha
    );
  }

  if (hoodAlpha > 0.02) {
    drawHoodCameraOverlay(
      ctx,
      w,
      h,
      px,
      pRoadW,
      car.primaryColor,
      car.stripeColor,
      sessionState.smoothSteer,
      bounceOffset,
      sessionState.isNitroActive,
      effectiveNight,
      hoodAlpha
    );
  }

  if (cockpitAlpha > 0.02) {
    drawCockpitCameraOverlay(
      ctx,
      w,
      h,
      car.primaryColor,
      car.stripeColor,
      sessionState.smoothSteer,
      bounceOffset,
      sessionState.isBraking,
      sessionState.isNitroActive,
      cockpitAlpha
    );
  }

  // Atmospheric horizon blend line
  ctx.strokeStyle = hexWithAlpha(effSkyHorizon, 0.42);
  ctx.lineWidth = 2;
  ctx.beginPath();
  ctx.moveTo(0, horizonY);
  ctx.lineTo(w, horizonY);
  ctx.stroke();

  // Weather particles & fog
  if (weather === WeatherType.FOG) {
    const fogGrad = ctx.createLinearGradient(0, horizonY * 0.55, 0, h * 0.84);
    fogGrad.addColorStop(0, 'rgba(203, 213, 225, 0.3)');
    fogGrad.addColorStop(0.5, 'rgba(226, 232, 240, 0.56)');
    fogGrad.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = fogGrad;
    ctx.fillRect(0, 0, w, h);
  } else if (weather === WeatherType.RAIN) {
    const dropCount = Math.trunc(44 * qualityMeta.particleScale);
    if (dropCount > 0) {
      const t = sessionState.elapsedSeconds;
      ctx.strokeStyle = 'rgba(186, 230, 253, 0.48)';
      ctx.lineWidth = 2;
      for (let d = 0; d < dropCount; d++) {
        const rx = ((d * 0.173 + t * 0.45) % 1) * w;
        const ry = ((d * 0.291 + t * (1.8 + (d % 3) * 0.35)) % 1) * h;
        ctx.beginPath();
        ctx.moveTo(rx, ry);
        ctx.lineTo(rx - 10, ry + 24);
        ctx.stroke();
      }
    }
  } else if (weather === WeatherType.SNOW) {
    const flakeCount = Math.trunc(40 * qualityMeta.particleScale);
    if (flakeCount > 0) {
      const t = sessionState.elapsedSeconds;
      ctx.fillStyle = hexWithAlpha(Colors.PureWhite, 0.72);
      for (let s = 0; s < flakeCount; s++) {
        const drift = Math.sin(t * 2 + s) * 18;
        const sx = ((s * 0.217) % 1) * w + drift;
        const sy = ((s * 0.313 + t * (0.42 + (s % 4) * 0.12)) % 1) * h;
        ctx.beginPath();
        ctx.arc(sx, sy, 2.2 + (s % 3) * 1.1, 0, Math.PI * 2);
        ctx.fill();
      }
    }
  }

  // Near-miss burst streak vignette
  if (sessionState.nearMissBurstTimer > 0) {
    const burstAlpha = clamp(sessionState.nearMissBurstTimer / 0.55, 0, 1) * 0.55;
    const rad = Math.max(w, h) * 0.72;
    const grad = ctx.createRadialGradient(w * 0.5, h * 0.55, 0, w * 0.5, h * 0.55, rad);
    grad.addColorStop(0, 'rgba(0,0,0,0)');
    grad.addColorStop(1, hexWithAlpha(Colors.CoinGold, burstAlpha));
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, w, h);
  }

  // Nitro vignette
  if (sessionState.isNitroActive) {
    const rad = Math.max(w, h) * 0.72;
    const grad = ctx.createRadialGradient(w * 0.5, h * 0.55, 0, w * 0.5, h * 0.55, rad);
    grad.addColorStop(0, 'rgba(0,0,0,0)');
    grad.addColorStop(1, hexWithAlpha(Colors.TelemetryCyan, 0.16));
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, w, h);
  }

  // Crash flash
  if (sessionState.collisionFlashAlpha > 0) {
    ctx.fillStyle = hexWithAlpha(Colors.RacingRedBright, sessionState.collisionFlashAlpha * 0.45);
    ctx.fillRect(0, 0, w, h);
  }
}

function drawEnvironmentHorizon(
  ctx: CanvasRenderingContext2D,
  map: GameMap,
  isNightLit: boolean,
  w: number,
  h: number,
  horizonY: number,
  camShift: number,
  curveOffset: number
) {
  const parallaxBack = -camShift * 0.35 + curveOffset * w * 0.05;
  const parallaxFront = -camShift * 0.55 + curveOffset * w * 0.09;

  if (
    map.sceneryTheme === SceneryTheme.CITY_SKYLINE ||
    map.sceneryTheme === SceneryTheme.NIGHT_METROPOLIS
  ) {
    const heights = [0.08, 0.14, 0.1, 0.17, 0.12, 0.19, 0.11, 0.15, 0.09, 0.13];
    const stepW = w / heights.length;
    for (let i = 0; i < heights.length; i++) {
      const bx = i * stepW + parallaxFront * 0.45;
      const bh = h * heights[i];
      ctx.fillStyle = map.mountainBackColor;
      ctx.fillRect(bx - stepW * 0.1, horizonY - bh * 1.15, stepW * 0.9, bh * 1.15 + 2);
      ctx.fillStyle = map.mountainFrontColor;
      ctx.fillRect(bx + stepW * 0.1, horizonY - bh * 0.85, stepW * 0.78, bh * 0.85 + 2);

      if (isNightLit) {
        ctx.fillStyle =
          i % 3 === 0
            ? hexWithAlpha(Colors.TelemetryCyan, 0.65)
            : hexWithAlpha(Colors.CoinGold, 0.6);
        for (let r = 1; r <= 4; r++) {
          const wy = horizonY - bh * 0.8 + r * (bh * 0.16);
          if (wy < horizonY - 4) {
            ctx.fillRect(bx + stepW * 0.25, wy, stepW * 0.44, 3);
          }
        }
      }
    }
  } else if (map.sceneryTheme === SceneryTheme.DESERT_DUNES) {
    ctx.beginPath();
    ctx.moveTo(-50, horizonY);
    ctx.lineTo(w * 0.08 + parallaxBack, horizonY - h * 0.09);
    ctx.lineTo(w * 0.26 + parallaxBack, horizonY - h * 0.09);
    ctx.lineTo(w * 0.34 + parallaxBack, horizonY - h * 0.025);
    ctx.lineTo(w * 0.6 + parallaxBack, horizonY - h * 0.11);
    ctx.lineTo(w * 0.8 + parallaxBack, horizonY - h * 0.11);
    ctx.lineTo(w * 0.92 + parallaxBack, horizonY - h * 0.03);
    ctx.lineTo(w + 50, horizonY);
    ctx.closePath();
    ctx.fillStyle = hexWithAlpha(map.mountainBackColor, 0.9);
    ctx.fill();
  } else if (map.sceneryTheme === SceneryTheme.COASTAL_OCEAN) {
    ctx.beginPath();
    ctx.moveTo(-40, horizonY);
    ctx.lineTo(w * 0.14 + parallaxFront, horizonY - h * 0.085);
    ctx.lineTo(w * 0.38 + parallaxFront, horizonY - h * 0.05);
    ctx.lineTo(w * 0.56 + parallaxFront, horizonY);
    ctx.closePath();
    ctx.fillStyle = map.mountainFrontColor;
    ctx.fill();
  } else {
    ctx.beginPath();
    ctx.moveTo(-40, horizonY);
    ctx.lineTo(w * 0.1 + parallaxBack, horizonY - h * 0.09);
    ctx.lineTo(w * 0.28 + parallaxBack, horizonY - h * 0.03);
    ctx.lineTo(w * 0.48 + parallaxBack, horizonY - h * 0.12);
    ctx.lineTo(w * 0.7 + parallaxBack, horizonY - h * 0.04);
    ctx.lineTo(w * 0.9 + parallaxBack, horizonY - h * 0.1);
    ctx.lineTo(w + 40, horizonY);
    ctx.closePath();
    ctx.fillStyle = hexWithAlpha(map.mountainBackColor, 0.9);
    ctx.fill();

    ctx.beginPath();
    ctx.moveTo(-40, horizonY);
    ctx.lineTo(w * 0.18 + parallaxFront, horizonY - h * 0.06);
    ctx.lineTo(w * 0.36 + parallaxFront, horizonY - h * 0.02);
    ctx.lineTo(w * 0.6 + parallaxFront, horizonY - h * 0.075);
    ctx.lineTo(w * 0.82 + parallaxFront, horizonY - h * 0.03);
    ctx.lineTo(w + 40, horizonY);
    ctx.closePath();
    ctx.fillStyle = map.mountainFrontColor;
    ctx.fill();

    if (map.sceneryTheme === SceneryTheme.SNOW_ALPINE) {
      ctx.beginPath();
      ctx.moveTo(w * 0.42 + parallaxBack, horizonY - h * 0.08);
      ctx.lineTo(w * 0.48 + parallaxBack, horizonY - h * 0.12);
      ctx.lineTo(w * 0.54 + parallaxBack, horizonY - h * 0.08);
      ctx.closePath();
      ctx.fillStyle = hexWithAlpha(Colors.PureWhite, 0.88);
      ctx.fill();
    }
  }
}

function drawEnvironmentProps(
  ctx: CanvasRenderingContext2D,
  theme: SceneryTheme,
  cx: number,
  py: number,
  rw: number,
  scale: number,
  index: number,
  guardrailColor: string
) {
  const leftX = cx - rw * 0.67 - scale * 20;
  const rightX = cx + rw * 0.67 + scale * 20;

  if (theme === SceneryTheme.CITY_SKYLINE) {
    drawStreetLamp(ctx, cx - rw * 0.57, py, scale, false, false);
    drawStreetLamp(ctx, cx + rw * 0.57, py, scale, true, false);
    drawCityBlock(ctx, leftX - scale * 16, py, scale, false);
    drawCityBlock(ctx, rightX + scale * 16, py, scale, false);
  } else if (theme === SceneryTheme.NIGHT_METROPOLIS) {
    drawStreetLamp(ctx, cx - rw * 0.57, py, scale, false, true);
    drawStreetLamp(ctx, cx + rw * 0.57, py, scale, true, true);
    drawCityBlock(ctx, leftX - scale * 16, py, scale, true);
    drawCityBlock(ctx, rightX + scale * 16, py, scale, true);
  } else if (theme === SceneryTheme.DESERT_DUNES) {
    drawDesertCactus(ctx, leftX, py, scale);
    drawDesertRock(ctx, rightX, py, scale, '#9A3412');
    if (index % 2 === 0) drawRoadSign(ctx, cx - rw * 0.58, py, scale, Colors.CoinGold);
  } else if (theme === SceneryTheme.MOUNTAIN_CLIFFS) {
    drawConiferTree(ctx, leftX, py, scale, false);
    drawDesertRock(ctx, rightX, py, scale * 1.15, '#475569');
    drawRoadSign(ctx, cx + (index % 2 === 0 ? -0.58 : 0.58) * rw, py, scale, Colors.RacingRed);
  } else if (theme === SceneryTheme.FOREST_WOODS) {
    drawConiferTree(ctx, leftX, py, scale * 1.1, false);
    drawConiferTree(ctx, rightX, py, scale * 1.1, false);
    drawRoadsideTree(ctx, leftX - scale * 24, py, scale * 0.9);
    drawRoadsideTree(ctx, rightX + scale * 24, py, scale * 0.9);
  } else if (theme === SceneryTheme.COASTAL_OCEAN) {
    drawPalmTree(ctx, leftX, py, scale);
    ctx.fillStyle = guardrailColor;
    ctx.fillRect(cx + rw * 0.58, py - 24 * scale, 3 * scale, 24 * scale);
  } else if (theme === SceneryTheme.SNOW_ALPINE) {
    drawConiferTree(ctx, leftX, py, scale, true);
    drawConiferTree(ctx, rightX, py, scale, true);
    if (index % 2 === 1) drawRoadSign(ctx, cx - rw * 0.58, py, scale, Colors.TelemetryCyan);
  }
}

function drawStreetLamp(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  scale: number,
  isRightSide: boolean,
  isNight: boolean
) {
  const poleH = 62 * scale;
  const armLen = (isRightSide ? -18 : 18) * scale;
  ctx.fillStyle = '#64748B';
  ctx.fillRect(x - 1.8 * scale, y - poleH, 3.6 * scale, poleH);
  ctx.strokeStyle = '#94A3B8';
  ctx.lineWidth = 3 * scale;
  ctx.beginPath();
  ctx.moveTo(x, y - poleH);
  ctx.lineTo(x + armLen, y - poleH + 4 * scale);
  ctx.stroke();

  const bx = x + armLen;
  const by = y - poleH + 5 * scale;
  if (isNight) {
    ctx.fillStyle = hexWithAlpha(Colors.TelemetryCyan, 0.25);
    ctx.beginPath();
    ctx.arc(bx, by, 20 * scale, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = Colors.PureWhite;
    ctx.beginPath();
    ctx.arc(bx, by, 5 * scale, 0, Math.PI * 2);
    ctx.fill();
  } else {
    ctx.fillStyle = '#FEF08A';
    ctx.beginPath();
    ctx.arc(bx, by, 3.8 * scale, 0, Math.PI * 2);
    ctx.fill();
  }
}

function drawCityBlock(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  scale: number,
  isNight: boolean
) {
  const bw = 38 * scale;
  const bh = 74 * scale;
  ctx.fillStyle = isNight ? '#0F172A' : '#1E293B';
  ctx.fillRect(x - bw * 0.5, y - bh, bw, bh);
  ctx.fillStyle = isNight
    ? hexWithAlpha(Colors.TelemetryCyan, 0.55)
    : 'rgba(147, 197, 253, 0.35)';
  for (let r = 1; r <= 3; r++) {
    ctx.fillRect(x - bw * 0.32, y - bh + r * 15 * scale, bw * 0.64, 4 * scale);
  }
}

function drawDesertCactus(ctx: CanvasRenderingContext2D, x: number, y: number, scale: number) {
  const w = 8 * scale;
  const h = 38 * scale;
  ctx.fillStyle = '#15803D';
  fillRoundRect(ctx, x - w * 0.5, y - h, w, h, 4 * scale);
  fillRoundRect(ctx, x - w * 1.7, y - h * 0.68, w * 1.4, w * 0.7, 3 * scale);
  fillRoundRect(ctx, x + w * 0.3, y - h * 0.52, w * 1.4, w * 0.7, 3 * scale);
}

function drawDesertRock(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  scale: number,
  rockColor: string
) {
  const rw = 30 * scale;
  const rh = 20 * scale;
  ctx.fillStyle = rockColor;
  drawOvalFill(ctx, x - rw * 0.5, y - rh, rw, rh);
}

function drawConiferTree(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  scale: number,
  snowy: boolean
) {
  const trunkW = 7 * scale;
  const trunkH = 16 * scale;
  ctx.fillStyle = '#452719';
  ctx.fillRect(x - trunkW * 0.5, y - trunkH, trunkW, trunkH);

  const crownW = 34 * scale;
  const crownH = 44 * scale;
  ctx.fillStyle = snowy ? '#1E3A5F' : '#14532D';
  ctx.beginPath();
  ctx.arc(x, y - trunkH - crownH * 0.28, crownW * 0.52, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = snowy ? Colors.PureWhite : '#16A34A';
  ctx.beginPath();
  ctx.arc(x, y - trunkH - crownH * 0.56, crownW * 0.36, 0, Math.PI * 2);
  ctx.fill();
}

function drawPalmTree(ctx: CanvasRenderingContext2D, x: number, y: number, scale: number) {
  const trunkH = 48 * scale;
  ctx.fillStyle = '#78350F';
  ctx.fillRect(x - 3 * scale, y - trunkH, 6 * scale, trunkH);
  const topY = y - trunkH;
  ctx.fillStyle = '#16A34A';
  drawOvalFill(ctx, x - 22 * scale, topY - 6 * scale, 44 * scale, 12 * scale);
  ctx.fillStyle = '#22C55E';
  drawOvalFill(ctx, x - 14 * scale, topY - 14 * scale, 28 * scale, 10 * scale);
}

function drawRoadsideTree(ctx: CanvasRenderingContext2D, x: number, y: number, scale: number) {
  const trunkW = 8 * scale;
  const trunkH = 22 * scale;
  const crownR = 26 * scale;

  ctx.fillStyle = 'rgba(0, 0, 0, 0.28)';
  drawOvalFill(ctx, x - crownR * 0.7, y - 3 * scale, crownR * 1.4, 8 * scale);
  ctx.fillStyle = '#452719';
  ctx.fillRect(x - trunkW / 2, y - trunkH, trunkW, trunkH);

  ctx.fillStyle = '#14532D';
  ctx.beginPath();
  ctx.arc(x, y - trunkH - crownR * 0.65, crownR, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = '#16A34A';
  ctx.beginPath();
  ctx.arc(x - crownR * 0.14, y - trunkH - crownR * 0.95, crownR * 0.78, 0, Math.PI * 2);
  ctx.fill();
}

function drawRoadSign(
  ctx: CanvasRenderingContext2D,
  x: number,
  y: number,
  scale: number,
  boardColor: string
) {
  const poleH = 30 * scale;
  const boardW = 14 * scale;
  const boardH = 18 * scale;
  ctx.fillStyle = '#94A3B8';
  ctx.fillRect(x - 1.5 * scale, y - poleH, 3 * scale, poleH);
  ctx.fillStyle = boardColor;
  ctx.fillRect(x - boardW / 2, y - poleH - boardH, boardW, boardH);
  ctx.fillStyle = Colors.PureWhite;
  ctx.fillRect(x - boardW * 0.3, y - poleH - boardH * 0.75, boardW * 0.6, boardH * 0.5);
}

function drawPerspectiveQuadSegment(
  ctx: CanvasRenderingContext2D,
  z0: number,
  z1: number,
  xNormFromCenter: number,
  halfWidthNorm: number,
  vanishX: number,
  baseCenterX: number,
  curveOffset: number,
  viewportWidth: number,
  topW: number,
  bottomW: number,
  horizonY: number,
  totalH: number,
  color: string
) {
  const y0 = perspectiveY(z0, horizonY, totalH);
  const y1 = perspectiveY(z1, horizonY, totalH);
  const w0 = perspectiveRoadWidth(z0, topW, bottomW);
  const w1 = perspectiveRoadWidth(z1, topW, bottomW);
  const c0 = perspectiveCenterX(z0, vanishX, baseCenterX, curveOffset, viewportWidth);
  const c1 = perspectiveCenterX(z1, vanishX, baseCenterX, curveOffset, viewportWidth);

  ctx.beginPath();
  ctx.moveTo(c0 + w0 * (xNormFromCenter - halfWidthNorm), y0);
  ctx.lineTo(c0 + w0 * (xNormFromCenter + halfWidthNorm), y0);
  ctx.lineTo(c1 + w1 * (xNormFromCenter + halfWidthNorm), y1);
  ctx.lineTo(c1 + w1 * (xNormFromCenter - halfWidthNorm), y1);
  ctx.closePath();
  ctx.fillStyle = color;
  ctx.fill();
}

function drawCurvedGuardrail(
  ctx: CanvasRenderingContext2D,
  vanishX: number,
  baseCenterX: number,
  curveOffset: number,
  viewportWidth: number,
  topW: number,
  bottomW: number,
  horizonY: number,
  totalH: number,
  isLeft: boolean,
  scrollNorm: number,
  railColor: string
) {
  const edgeMult = isLeft ? -0.56 : 0.56;
  const segments = 10;
  ctx.strokeStyle = railColor;
  for (let i = 0; i < segments; i++) {
    const z0 = i / segments;
    const z1 = (i + 1) / segments;
    const y0 = perspectiveY(z0, horizonY, totalH) - 3;
    const y1 = perspectiveY(z1, horizonY, totalH) - 18 * z1;
    const x0 =
      perspectiveCenterX(z0, vanishX, baseCenterX, curveOffset, viewportWidth) +
      perspectiveRoadWidth(z0, topW, bottomW) * edgeMult;
    const x1 =
      perspectiveCenterX(z1, vanishX, baseCenterX, curveOffset, viewportWidth) +
      perspectiveRoadWidth(z1, topW, bottomW) * edgeMult;
    ctx.lineWidth = 3 + 3.5 * z1;
    ctx.beginPath();
    ctx.moveTo(x0, y0);
    ctx.lineTo(x1, y1);
    ctx.stroke();
  }

  const postCount = 8;
  const step = 1 / postCount;
  const scrollZ = (scrollNorm * 2.2) % step;
  ctx.fillStyle = '#475569';
  for (let i = 0; i < postCount; i++) {
    const z = clamp(i * step + scrollZ, 0.02, 1.05);
    const py = perspectiveY(z, horizonY, totalH);
    const rw = perspectiveRoadWidth(z, topW, bottomW);
    const cx = perspectiveCenterX(z, vanishX, baseCenterX, curveOffset, viewportWidth);
    const px = cx + rw * edgeMult;
    const prog = perspectiveProgress(z);
    const postH = 6 + 22 * prog;
    const postW = 2 + 4 * prog;
    ctx.fillRect(px - postW / 2, py - postH, postW, postH);
  }
}

function drawPerspectiveTrafficCar(
  ctx: CanvasRenderingContext2D,
  cx: number,
  cy: number,
  w: number,
  h: number,
  bodyColor: string,
  isNight: boolean,
  isOncoming: boolean,
  isBraking: boolean
) {
  const left = cx - w / 2;
  const top = cy - h;

  if (isOncoming) {
    const beamAlpha = isNight ? 0.36 : 0.14;
    ctx.beginPath();
    ctx.moveTo(left + w * 0.1, top + h * 0.62);
    ctx.lineTo(left + w * 0.9, top + h * 0.62);
    ctx.lineTo(left + w * 1.32, cy + h * 0.95);
    ctx.lineTo(left - w * 0.32, cy + h * 0.95);
    ctx.closePath();
    const beamGrad = ctx.createLinearGradient(0, top + h * 0.62, 0, cy + h * 0.95);
    beamGrad.addColorStop(0, `rgba(254, 249, 195, ${beamAlpha})`);
    beamGrad.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = beamGrad;
    ctx.fill();
  }

  ctx.fillStyle = 'rgba(0, 0, 0, 0.55)';
  drawOvalFill(ctx, left - w * 0.08, cy - h * 0.16, w * 1.16, h * 0.28);

  const wheelW = w * 0.18;
  const wheelH = h * 0.28;
  ctx.fillStyle = '#090A0D';
  fillRoundRect(ctx, left + w * 0.04, cy - wheelH * 0.9, wheelW, wheelH, 3);
  fillRoundRect(ctx, left + w - wheelW - w * 0.04, cy - wheelH * 0.9, wheelW, wheelH, 3);

  ctx.fillStyle = bodyColor;
  fillRoundRect(ctx, left, top + h * 0.34, w, h * 0.58, w * 0.12);

  // Cabin
  ctx.beginPath();
  ctx.moveTo(left + w * 0.12, top + h * 0.38);
  ctx.lineTo(left + w * 0.22, top);
  ctx.lineTo(left + w * 0.78, top);
  ctx.lineTo(left + w * 0.88, top + h * 0.38);
  ctx.closePath();
  ctx.fillStyle = hexWithAlpha(bodyColor, 0.88);
  ctx.fill();

  // Glass
  ctx.beginPath();
  ctx.moveTo(left + w * 0.18, top + h * 0.36);
  ctx.lineTo(left + w * 0.25, top + h * 0.08);
  ctx.lineTo(left + w * 0.75, top + h * 0.08);
  ctx.lineTo(left + w * 0.82, top + h * 0.36);
  ctx.closePath();
  ctx.fillStyle = isOncoming ? '#1E293B' : '#0F172A';
  ctx.fill();

  if (isOncoming) {
    ctx.fillStyle = '#0F172A';
    fillRoundRect(ctx, left + w * 0.3, top + h * 0.54, w * 0.4, h * 0.2, 4);
    ctx.fillStyle = '#1E293B';
    ctx.fillRect(left + w * 0.08, top + h * 0.78, w * 0.84, h * 0.12);

    const glowAlpha = isNight ? 0.58 : 0.3;
    ctx.fillStyle = `rgba(254, 249, 195, ${glowAlpha})`;
    ctx.beginPath();
    ctx.arc(left + w * 0.18, top + h * 0.58, w * 0.2, 0, Math.PI * 2);
    ctx.arc(left + w * 0.82, top + h * 0.58, w * 0.2, 0, Math.PI * 2);
    ctx.fill();

    ctx.fillStyle = Colors.PureWhite;
    fillRoundRect(ctx, left + w * 0.07, top + h * 0.5, w * 0.2, h * 0.14, 3);
    fillRoundRect(ctx, left + w * 0.73, top + h * 0.5, w * 0.2, h * 0.14, 3);
  } else {
    ctx.fillStyle = '#111318';
    ctx.fillRect(left + w * 0.05, top + h * 0.74, w * 0.9, h * 0.16);
    if (isNight || isBraking) {
      const tailGlow = isBraking ? 0.55 : 0.35;
      ctx.fillStyle = hexWithAlpha(Colors.RacingRedBright, tailGlow);
      ctx.beginPath();
      ctx.arc(left + w * 0.19, top + h * 0.55, w * 0.19, 0, Math.PI * 2);
      ctx.arc(left + w * 0.81, top + h * 0.55, w * 0.19, 0, Math.PI * 2);
      ctx.fill();
    }
    const lampColor = isBraking ? '#FF4D42' : Colors.RacingRedBright;
    ctx.fillStyle = lampColor;
    fillRoundRect(ctx, left + w * 0.08, top + h * 0.48, w * 0.22, h * 0.14, 3);
    fillRoundRect(ctx, left + w * 0.7, top + h * 0.48, w * 0.22, h * 0.14, 3);
    if (isBraking) {
      ctx.fillStyle = '#FF4D42';
      ctx.fillRect(left + w * 0.38, top + h * 0.39, w * 0.24, h * 0.06);
    }
  }
}

function drawPerspectivePlayerCar(
  ctx: CanvasRenderingContext2D,
  cx: number,
  cy: number,
  w: number,
  h: number,
  car: RaceCar,
  isNight: boolean,
  tiltDegrees: number,
  smoothSteer: number,
  isBraking: boolean,
  isNitroActive: boolean,
  alpha: number
) {
  const left = cx - w / 2;
  const top = cy - h;

  // Headlight cone glow onto asphalt
  const coneAlpha = (isNight ? 0.44 : 0.2) * alpha;
  ctx.beginPath();
  ctx.moveTo(left + w * 0.15, top + h * 0.15);
  ctx.lineTo(left + w * 0.85, top + h * 0.15);
  ctx.lineTo(left + w * 1.45, top - h * 1.65);
  ctx.lineTo(left - w * 0.45, top - h * 1.65);
  ctx.closePath();
  const coneGrad = ctx.createLinearGradient(0, top - h * 1.65, 0, top + h * 0.15);
  coneGrad.addColorStop(0, 'rgba(0,0,0,0)');
  coneGrad.addColorStop(1, hexWithAlpha(isNight ? '#E0F2FE' : Colors.TelemetryCyan, coneAlpha));
  ctx.fillStyle = coneGrad;
  ctx.fill();

  // Neon underglow
  const neonHex = NEON_META[car.neonColor].color;
  if (neonHex) {
    ctx.fillStyle = hexWithAlpha(neonHex, (isNight ? 0.58 : 0.38) * alpha);
    drawOvalFill(ctx, left - w * 0.18, cy - h * 0.22, w * 1.36, h * 0.36);
  }

  // Contact shadow
  ctx.fillStyle = `rgba(0, 0, 0, ${(0.65 * alpha).toFixed(3)})`;
  drawOvalFill(ctx, left - w * 0.12 - smoothSteer * 6, cy - h * 0.18, w * 1.24, h * 0.3);

  ctx.save();
  const pivX = cx;
  const pivY = cy - h * 0.4;
  ctx.translate(pivX, pivY);
  ctx.rotate((tiltDegrees * Math.PI) / 180);
  ctx.translate(-pivX, -pivY);

  const wheelW = w * 0.19;
  const wheelH = h * 0.3;
  ctx.fillStyle = hexWithAlpha('#07080B', alpha);
  fillRoundRect(ctx, left - w * 0.02, cy - wheelH * 0.92, wheelW, wheelH, 5);
  fillRoundRect(ctx, left + w - wheelW + w * 0.02, cy - wheelH * 0.92, wheelW, wheelH, 5);

  ctx.fillStyle = hexWithAlpha(car.primaryColor, alpha);
  fillRoundRect(ctx, left, top + h * 0.3, w, h * 0.6, w * 0.16);

  const cabinInset =
    car.bodyStyle === CarBodyStyle.PERFORMANCE_SUV
      ? 0.1
      : car.bodyStyle === CarBodyStyle.HYPER_PROTO
        ? 0.22
        : 0.14;

  ctx.beginPath();
  ctx.moveTo(left + w * cabinInset, top + h * 0.36);
  ctx.lineTo(left + w * (cabinInset + 0.12), top + h * 0.02);
  ctx.lineTo(left + w * (1 - cabinInset - 0.12), top + h * 0.02);
  ctx.lineTo(left + w * (1 - cabinInset), top + h * 0.36);
  ctx.closePath();
  ctx.fillStyle = hexWithAlpha(car.primaryColor, alpha);
  ctx.fill();

  ctx.beginPath();
  ctx.moveTo(left + w * (cabinInset + 0.06), top + h * 0.34);
  ctx.lineTo(left + w * (cabinInset + 0.15), top + h * 0.08);
  ctx.lineTo(left + w * (1 - cabinInset - 0.15), top + h * 0.08);
  ctx.lineTo(left + w * (1 - cabinInset - 0.06), top + h * 0.34);
  ctx.closePath();
  const glassTint = WINDOW_TINT_META[car.windowTint].darknessAlpha * alpha;
  const glassGrad = ctx.createLinearGradient(0, top + h * 0.08, 0, top + h * 0.34);
  glassGrad.addColorStop(0, hexWithAlpha('#1E293B', glassTint));
  glassGrad.addColorStop(1, hexWithAlpha('#04070D', glassTint));
  ctx.fillStyle = glassGrad;
  ctx.fill();

  // Center racing stripe
  ctx.fillStyle = hexWithAlpha(car.stripeColor, 0.88 * alpha);
  ctx.fillRect(cx - w * 0.055, top + h * 0.03, w * 0.11, h * 0.84);

  // Spoiler / Roof Rack
  ctx.fillStyle = hexWithAlpha(car.secondaryColor, alpha);
  if (car.spoilerStyle === SpoilerStyle.GT_WING) {
    ctx.fillRect(left + w * 0.22, top + h * 0.19, w * 0.06, h * 0.15);
    ctx.fillRect(left + w * 0.72, top + h * 0.19, w * 0.06, h * 0.15);
    fillRoundRect(ctx, left + w * 0.02, top + h * 0.12, w * 0.96, h * 0.09, 4);
  } else if (car.spoilerStyle === SpoilerStyle.LIP) {
    fillRoundRect(ctx, left + w * 0.08, top + h * 0.3, w * 0.84, h * 0.05, 3);
  } else if (car.spoilerStyle === SpoilerStyle.ROOF_RACK) {
    fillRoundRect(ctx, left + w * 0.22, top - h * 0.02, w * 0.56, h * 0.05, 3);
  }

  // Diffuser & Exhausts
  fillRoundRect(ctx, left + w * 0.08, top + h * 0.72, w * 0.84, h * 0.18, 4);
  ctx.fillStyle = hexWithAlpha('#94A3B8', alpha);
  ctx.beginPath();
  ctx.arc(left + w * 0.24, top + h * 0.82, w * 0.045, 0, Math.PI * 2);
  ctx.arc(left + w * 0.76, top + h * 0.82, w * 0.045, 0, Math.PI * 2);
  ctx.fill();
  if (car.quadExhaust) {
    ctx.fillStyle = hexWithAlpha('#CBD5E1', alpha);
    ctx.beginPath();
    ctx.arc(left + w * 0.34, top + h * 0.82, w * 0.036, 0, Math.PI * 2);
    ctx.arc(left + w * 0.66, top + h * 0.82, w * 0.036, 0, Math.PI * 2);
    ctx.fill();
  }

  // Nitro flames
  if (isNitroActive) {
    const exhaustOffsets = car.quadExhaust
      ? [left + w * 0.24, left + w * 0.34, left + w * 0.66, left + w * 0.76]
      : [left + w * 0.24, left + w * 0.76];
    ctx.fillStyle = hexWithAlpha(Colors.TelemetryCyan, 0.9 * alpha);
    for (const ex of exhaustOffsets) {
      ctx.beginPath();
      ctx.moveTo(ex - w * 0.04, top + h * 0.85);
      ctx.lineTo(ex + w * 0.04, top + h * 0.85);
      ctx.lineTo(ex, top + h * 1.18);
      ctx.closePath();
      ctx.fill();
    }
  }

  // Taillights
  const taillightColor = isBraking ? '#FF4D42' : Colors.RacingRedBright;
  if (isBraking || isNight) {
    const glowA = (isBraking ? 0.42 : 0.24) * alpha;
    ctx.fillStyle = hexWithAlpha(Colors.RacingRedBright, glowA);
    ctx.beginPath();
    ctx.arc(left + w * 0.22, top + h * 0.55, w * 0.2, 0, Math.PI * 2);
    ctx.arc(left + w * 0.78, top + h * 0.55, w * 0.2, 0, Math.PI * 2);
    ctx.fill();
  }
  ctx.fillStyle = hexWithAlpha(taillightColor, alpha);
  fillRoundRect(ctx, left + w * 0.09, top + h * 0.5, w * 0.26, h * 0.11, 4);
  fillRoundRect(ctx, left + w * 0.65, top + h * 0.5, w * 0.26, h * 0.11, 4);

  ctx.fillStyle = hexWithAlpha(taillightColor, (isBraking ? 0.95 : 0.65) * alpha);
  ctx.fillRect(left + w * 0.35, top + h * 0.53, w * 0.3, h * 0.04);

  ctx.restore();
}

function drawHoodCameraOverlay(
  ctx: CanvasRenderingContext2D,
  w: number,
  h: number,
  centerX: number,
  roadWidth: number,
  primaryColor: string,
  stripeColor: string,
  smoothSteer: number,
  bounceOffset: number,
  isNitroActive: boolean,
  isNight: boolean,
  alpha: number
) {
  const hoodTopY = h * 0.78 + bounceOffset * 1.4;
  const hoodHalfTopW = clamp(roadWidth * 0.18, w * 0.13, w * 0.26);
  const hoodHalfBotW = clamp(roadWidth * 0.28, w * 0.2, w * 0.38);

  ctx.beginPath();
  ctx.moveTo(centerX - hoodHalfTopW * 0.85, hoodTopY + 4);
  ctx.lineTo(centerX + hoodHalfTopW * 0.85, hoodTopY + 4);
  ctx.lineTo(centerX + hoodHalfTopW * 1.95, h * 0.44);
  ctx.lineTo(centerX - hoodHalfTopW * 1.95, h * 0.44);
  ctx.closePath();
  const beamGrad = ctx.createLinearGradient(0, h * 0.44, 0, hoodTopY + 4);
  beamGrad.addColorStop(0, 'rgba(0,0,0,0)');
  beamGrad.addColorStop(
    1,
    hexWithAlpha(isNitroActive ? Colors.TelemetryCyan : '#E0F2FE', (isNight ? 0.36 : 0.22) * alpha)
  );
  ctx.fillStyle = beamGrad;
  ctx.fill();

  ctx.save();
  ctx.translate(centerX, h);
  ctx.rotate((smoothSteer * 2.2 * Math.PI) / 180);
  ctx.translate(-centerX, -h);

  ctx.beginPath();
  ctx.moveTo(centerX - hoodHalfBotW, h + 12);
  ctx.lineTo(centerX - hoodHalfTopW, hoodTopY);
  ctx.quadraticCurveTo(centerX, hoodTopY - 14, centerX + hoodHalfTopW, hoodTopY);
  ctx.lineTo(centerX + hoodHalfBotW, h + 12);
  ctx.closePath();
  const hoodGrad = ctx.createLinearGradient(0, hoodTopY - 14, 0, h);
  hoodGrad.addColorStop(0, hexWithAlpha(primaryColor, alpha));
  hoodGrad.addColorStop(1, hexWithAlpha(primaryColor, 0.82 * alpha));
  ctx.fillStyle = hoodGrad;
  ctx.fill();

  const stripeTopW = hoodHalfTopW * 0.24;
  const stripeBotW = hoodHalfBotW * 0.24;
  ctx.beginPath();
  ctx.moveTo(centerX - stripeBotW, h + 12);
  ctx.lineTo(centerX - stripeTopW, hoodTopY - 5);
  ctx.lineTo(centerX + stripeTopW, hoodTopY - 5);
  ctx.lineTo(centerX + stripeBotW, h + 12);
  ctx.closePath();
  ctx.fillStyle = hexWithAlpha(stripeColor, 0.9 * alpha);
  ctx.fill();

  const ventW = hoodHalfTopW * 0.26;
  const ventH = h * 0.038;
  ctx.fillStyle = hexWithAlpha('#0A0C10', 0.9 * alpha);
  fillRoundRect(ctx, centerX - hoodHalfTopW * 0.62, hoodTopY + h * 0.045, ventW, ventH, 6);
  fillRoundRect(ctx, centerX + hoodHalfTopW * 0.62 - ventW, hoodTopY + h * 0.045, ventW, ventH, 6);

  ctx.restore();
}

function drawCockpitCameraOverlay(
  ctx: CanvasRenderingContext2D,
  w: number,
  h: number,
  primaryColor: string,
  stripeColor: string,
  smoothSteer: number,
  bounceOffset: number,
  isBraking: boolean,
  isNitroActive: boolean,
  alpha: number
) {
  const dashTopY = h * 0.77 + bounceOffset * 1.1;
  const hoodPeekTopY = dashTopY - h * 0.055;

  ctx.beginPath();
  ctx.moveTo(w * 0.22, dashTopY + 4);
  ctx.lineTo(w * 0.3, hoodPeekTopY);
  ctx.lineTo(w * 0.7, hoodPeekTopY);
  ctx.lineTo(w * 0.78, dashTopY + 4);
  ctx.closePath();
  ctx.fillStyle = hexWithAlpha(primaryColor, 0.92 * alpha);
  ctx.fill();

  ctx.fillStyle = hexWithAlpha(stripeColor, 0.85 * alpha);
  ctx.fillRect(w * 0.475, hoodPeekTopY, w * 0.05, dashTopY - hoodPeekTopY + 4);

  const pillarW = w * 0.07;
  ctx.fillStyle = hexWithAlpha('#090B0F', 0.92 * alpha);
  ctx.beginPath();
  ctx.moveTo(0, 0);
  ctx.lineTo(w * 0.14, 0);
  ctx.lineTo(pillarW, dashTopY);
  ctx.lineTo(0, dashTopY);
  ctx.closePath();
  ctx.fill();

  ctx.beginPath();
  ctx.moveTo(w, 0);
  ctx.lineTo(w * 0.86, 0);
  ctx.lineTo(w - pillarW, dashTopY);
  ctx.lineTo(w, dashTopY);
  ctx.closePath();
  ctx.fill();

  ctx.fillStyle = hexWithAlpha('#07090C', 0.72 * alpha);
  ctx.fillRect(0, 0, w, h * 0.06);

  ctx.beginPath();
  ctx.moveTo(0, dashTopY + h * 0.03);
  ctx.quadraticCurveTo(w * 0.5, dashTopY - h * 0.04, w, dashTopY + h * 0.03);
  ctx.lineTo(w, h);
  ctx.lineTo(0, h);
  ctx.closePath();
  const dashGrad = ctx.createLinearGradient(0, dashTopY - h * 0.04, 0, h);
  dashGrad.addColorStop(0, hexWithAlpha('#1A1E28', 0.96 * alpha));
  dashGrad.addColorStop(1, hexWithAlpha('#0A0C10', 0.98 * alpha));
  ctx.fillStyle = dashGrad;
  ctx.fill();

  const dashAccent = isNitroActive
    ? Colors.TelemetryCyan
    : isBraking
      ? Colors.RacingRedBright
      : Colors.RacingRed;
  ctx.strokeStyle = hexWithAlpha(dashAccent, 0.75 * alpha);
  ctx.lineWidth = 4;
  ctx.beginPath();
  ctx.moveTo(w * 0.12, dashTopY + h * 0.025);
  ctx.lineTo(w * 0.88, dashTopY + h * 0.025);
  ctx.stroke();

  const wx = w * 0.5;
  const wy = h * 0.91;
  const wheelRadius = Math.min(w * 0.16, h * 0.14);
  const wheelAngle = smoothSteer * 32;

  ctx.save();
  ctx.translate(wx, wy);
  ctx.rotate((wheelAngle * Math.PI) / 180);
  ctx.translate(-wx, -wy);

  ctx.strokeStyle = hexWithAlpha('#0D1016', 0.96 * alpha);
  ctx.lineWidth = wheelRadius * 0.22;
  ctx.beginPath();
  ctx.arc(wx, wy, wheelRadius, 0, Math.PI * 2);
  ctx.stroke();

  ctx.strokeStyle = hexWithAlpha(Colors.RacingRedBright, alpha);
  ctx.lineWidth = 7;
  ctx.beginPath();
  ctx.moveTo(wx, wy - wheelRadius - wheelRadius * 0.1);
  ctx.lineTo(wx, wy - wheelRadius + wheelRadius * 0.12);
  ctx.stroke();

  ctx.strokeStyle = hexWithAlpha('#2D3342', alpha);
  ctx.lineWidth = wheelRadius * 0.18;
  ctx.beginPath();
  ctx.moveTo(wx - wheelRadius * 0.88, wy);
  ctx.lineTo(wx + wheelRadius * 0.88, wy);
  ctx.moveTo(wx, wy);
  ctx.lineTo(wx, wy + wheelRadius * 0.88);
  ctx.stroke();

  ctx.fillStyle = hexWithAlpha('#191C24', alpha);
  ctx.beginPath();
  ctx.arc(wx, wy, wheelRadius * 0.28, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = hexWithAlpha(Colors.RacingRed, alpha);
  ctx.beginPath();
  ctx.arc(wx, wy, wheelRadius * 0.12, 0, Math.PI * 2);
  ctx.fill();

  ctx.restore();
}
