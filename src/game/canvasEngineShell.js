/**
 * TAJU Car Racing — Pseudo-3D Perspective HTML5 Canvas Engine
 * Renders an 88%-width 3-lane highway with vanishing point, sky, mountains,
 * roadside trees, guardrails, perspective-scaled traffic, shadows, and tilting player car.
 */

export const STEER = {
  NONE: 0,
  LEFT: -1,
  RIGHT: 1
};

const PLAYER_Y_NORM = 0.80;
const MIN_PLAYER_X = 0.15;
const MAX_PLAYER_X = 0.85;
const CAR_HIT_HALF_W = 0.135;
const CAR_HIT_HALF_H = 0.095;
const COIN_HIT_HALF_W = 0.12;
const COIN_HIT_HALF_H = 0.075;

function laneCenter(lane) {
  if (lane === 0) return 1 / 6;
  if (lane === 1) return 0.5;
  return 5 / 6;
}

function perspectiveProgress(z) {
  const clamped = Math.min(Math.max(z, 0), 1.2);
  return 0.24 * clamped + 0.76 * clamped * clamped;
}

function perspectiveY(z, horizonY, totalH) {
  return horizonY + (totalH - horizonY) * perspectiveProgress(z);
}

function perspectiveRoadWidth(z, topW, bottomW) {
  return topW + (bottomW - topW) * perspectiveProgress(z);
}

function perspectiveCenterX(z, vanishX, baseCenterX) {
  return vanishX + (baseCenterX - vanishX) * perspectiveProgress(z);
}

export function createInitialRaceState() {
  return {
    playerXNorm: 0.5,
    smoothSteer: 0,
    roadOffsetNorm: 0,
    elapsedSeconds: 0,
    distanceMeters: 0,
    score: 0,
    coinsCollected: 0,
    speedKmh: 112,
    traffic: [],
    coins: [],
    spawnTimer: 0.25,
    coinTimer: 0.65,
    nextId: 1,
    isGameOver: false
  };
}

export function stepRaceState(state, deltaSeconds, steerDir, carStats = {}) {
  if (state.isGameOver) return state;

  const dt = Math.min(Math.max(deltaSeconds, 0), 0.05);
  if (dt <= 0) return state;

  const topSpeedBonus = 0.85 + ((carStats.topSpeed || 84) / 100) * 0.25;
  const handlingBonus = 0.85 + ((carStats.handling || 82) / 100) * 0.25;

  const difficultyBoost = Math.min(state.distanceMeters / 1200, 0.75);
  const baseScrollSpeed = (0.58 + difficultyBoost * 0.45) * topSpeedBonus;
  const currentKmh = Math.round(112 + difficultyBoost * 115 * topSpeedBonus);

  const lerpFactor = Math.min(dt * 10, 1);
  const nextSmoothSteer = state.smoothSteer + (steerDir - state.smoothSteer) * lerpFactor;

  const steerSpeed = 0.94 * handlingBonus;
  const nextPlayerX = Math.min(
    MAX_PLAYER_X,
    Math.max(MIN_PLAYER_X, state.playerXNorm + steerDir * steerSpeed * dt)
  );

  const nextRoadOffset = (state.roadOffsetNorm + baseScrollSpeed * dt) % 1;
  const nextElapsed = state.elapsedSeconds + dt;
  const nextDistance = state.distanceMeters + dt * (currentKmh / 3.6) * 0.45;

  let nextId = state.nextId;
  let spawnTimer = state.spawnTimer - dt;
  let coinTimer = state.coinTimer - dt;

  const traffic = state.traffic
    .map((car) => ({
      ...car,
      yNorm: car.yNorm + (baseScrollSpeed - car.speedNormPerSec) * dt
    }))
    .filter((car) => car.yNorm <= 1.18);

  if (spawnTimer <= 0) {
    const interval = Math.max(0.55, 1.12 - difficultyBoost * 0.42);
    spawnTimer = interval + Math.random() * 0.35;

    const occupiedTop = new Set(traffic.filter((c) => c.yNorm < 0.25).map((c) => c.lane));
    const freeLanes = [0, 1, 2].filter((lane) => !occupiedTop.has(lane));
    if (freeLanes.length > 0 && occupiedTop.size < 2) {
      const lane = freeLanes[Math.floor(Math.random() * freeLanes.length)];
      traffic.push({
        id: nextId++,
        lane,
        xNorm: laneCenter(lane),
        yNorm: 0.0,
        speedNormPerSec: 0.16 + Math.random() * 0.14,
        styleIndex: Math.floor(Math.random() * 4)
      });
    }
  }

  let coins = state.coins
    .map((coin) => ({
      ...coin,
      yNorm: coin.yNorm + baseScrollSpeed * dt
    }))
    .filter((coin) => coin.yNorm <= 1.15);

  if (coinTimer <= 0) {
    coinTimer = 1.05 + Math.random() * 0.8;
    const lane = Math.floor(Math.random() * 3);
    const blocked = traffic.some((c) => c.lane === lane && c.yNorm < 0.14);
    if (!blocked) {
      coins.push({
        id: nextId++,
        lane,
        xNorm: laneCenter(lane),
        yNorm: 0.0
      });
    }
  }

  let coinsGained = 0;
  coins = coins.filter((coin) => {
    const hitX = Math.abs(coin.xNorm - nextPlayerX) < COIN_HIT_HALF_W;
    const hitY = Math.abs(coin.yNorm - PLAYER_Y_NORM) < COIN_HIT_HALF_H;
    if (hitX && hitY) {
      coinsGained += 1;
      return false;
    }
    return true;
  });

  const crashed = traffic.some((car) => {
    const hitX = Math.abs(car.xNorm - nextPlayerX) < CAR_HIT_HALF_W;
    const hitY = Math.abs(car.yNorm - PLAYER_Y_NORM) < CAR_HIT_HALF_H;
    return hitX && hitY;
  });

  const coinsCollected = state.coinsCollected + coinsGained;
  const score = Math.floor(nextDistance * 2.5) + coinsCollected * 50;

  return {
    playerXNorm: nextPlayerX,
    smoothSteer: nextSmoothSteer,
    roadOffsetNorm: nextRoadOffset,
    elapsedSeconds: nextElapsed,
    distanceMeters: nextDistance,
    score,
    coinsCollected,
    speedKmh: crashed ? 0 : currentKmh,
    traffic,
    coins,
    spawnTimer,
    coinTimer,
    nextId,
    isGameOver: crashed
  };
}

export function renderRaceFrame(canvas, state, options = {}) {
  if (!canvas) return;
  const ctx = canvas.getContext('2d');
  if (!ctx) return;

  const dpr = window.devicePixelRatio || 1;
  const rect = canvas.getBoundingClientRect();
  const width = Math.max(1, Math.floor(rect.width));
  const height = Math.max(1, Math.floor(rect.height));

  if (canvas.width !== width * dpr || canvas.height !== height * dpr) {
    canvas.width = width * dpr;
    canvas.height = height * dpr;
  }

  ctx.save();
  ctx.scale(dpr, dpr);

  const horizonY = height * 0.27;
  const camShift = (state.playerXNorm - 0.5) * width * 0.11;
  const vanishX = width * 0.5 - camShift;
  const baseCenterX = width * 0.5 - camShift * 0.25;
  const bottomRoadW = Math.min(width * 0.88, 520);
  const topRoadW = width * 0.12;

  // 1. Sky gradient
  const sky = ctx.createLinearGradient(0, 0, 0, horizonY);
  sky.addColorStop(0, '#0A1D47');
  sky.addColorStop(0.45, '#1D4ED8');
  sky.addColorStop(0.82, '#60A5FA');
  sky.addColorStop(1, '#BAE6FD');
  ctx.fillStyle = sky;
  ctx.fillRect(0, 0, width, horizonY + 2);

  // Atmospheric sun orb
  const sunX = vanishX + width * 0.12;
  const sunY = horizonY * 0.76;
  const sunGlow = ctx.createRadialGradient(sunX, sunY, 2, sunX, sunY, width * 0.26);
  sunGlow.addColorStop(0, 'rgba(255, 247, 214, 0.85)');
  sunGlow.addColorStop(0.45, 'rgba(253, 230, 138, 0.28)');
  sunGlow.addColorStop(1, 'rgba(253, 230, 138, 0)');
  ctx.fillStyle = sunGlow;
  ctx.beginPath();
  ctx.arc(sunX, sunY, width * 0.26, 0, Math.PI * 2);
  ctx.fill();

  // 2. Parallax mountains
  drawMountains(ctx, width, horizonY, -camShift * 0.35, 'rgba(30, 58, 95, 0.88)', 0.085);
  drawMountains(ctx, width, horizonY, -camShift * 0.55, '#14273D', 0.055);

  // 3. Perspective grass bands
  const segCount = 14;
  for (let i = 0; i < segCount; i++) {
    const y0 = perspectiveY(i / segCount, horizonY, height);
    const y1 = perspectiveY((i + 1) / segCount, horizonY, height);
    const bandIdx = (i - Math.floor(state.roadOffsetNorm * segCount) + segCount * 4) % 2;
    ctx.fillStyle = bandIdx === 0 ? '#1A3A24' : '#132D1B';
    ctx.fillRect(0, y0, width, y1 - y0 + 1.5);
  }

  // 4. Shoulders & 88%-width asphalt road trapezoid
  const shoulderTop = topRoadW * 0.14;
  const shoulderBot = bottomRoadW * 0.07;
  ctx.fillStyle = '#2B2F3A';
  ctx.beginPath();
  ctx.moveTo(vanishX - topRoadW * 0.5 - shoulderTop, horizonY);
  ctx.lineTo(vanishX + topRoadW * 0.5 + shoulderTop, horizonY);
  ctx.lineTo(baseCenterX + bottomRoadW * 0.5 + shoulderBot, height);
  ctx.lineTo(baseCenterX - bottomRoadW * 0.5 - shoulderBot, height);
  ctx.closePath();
  ctx.fill();

  const roadGrad = ctx.createLinearGradient(0, horizonY, 0, height);
  roadGrad.addColorStop(0, '#232732');
  roadGrad.addColorStop(0.5, '#181B22');
  roadGrad.addColorStop(1, '#12141A');
  ctx.fillStyle = roadGrad;
  ctx.beginPath();
  ctx.moveTo(vanishX - topRoadW * 0.5, horizonY);
  ctx.lineTo(vanishX + topRoadW * 0.5, horizonY);
  ctx.lineTo(baseCenterX + bottomRoadW * 0.5, height);
  ctx.lineTo(baseCenterX - bottomRoadW * 0.5, height);
  ctx.closePath();
  ctx.fill();

  // 5. Yellow inner & white outer road edge markings
  drawPerspectiveStripe(ctx, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, height, -0.495, 0.012, '#FACC15');
  drawPerspectiveStripe(ctx, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, height, 0.495, 0.012, '#FACC15');
  drawPerspectiveStripe(ctx, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, height, -0.545, 0.010, 'rgba(255,255,255,0.85)');
  drawPerspectiveStripe(ctx, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, height, 0.545, 0.010, 'rgba(255,255,255,0.85)');

  // 6. Animated 3-lane white dashed dividers
  const dashCount = 7;
  const dashStep = 1 / dashCount;
  const scrollZ = (state.roadOffsetNorm * 2.5) % dashStep;
  for (let d = 0; d <= dashCount; d++) {
    const z0 = Math.max(0, d * dashStep + scrollZ - dashStep);
    const z1 = Math.min(1.02, z0 + dashStep * 0.52);
    if (z1 <= 0 || z0 >= 1) continue;
    drawPerspectiveQuad(ctx, z0, z1, -1 / 6, 0.008, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, height, 'rgba(255,255,255,0.9)');
    drawPerspectiveQuad(ctx, z0, z1, 1 / 6, 0.008, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, height, 'rgba(255,255,255,0.9)');
  }

  // 7. Highway guardrails
  drawGuardrail(ctx, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, height, true, state.roadOffsetNorm);
  drawGuardrail(ctx, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, height, false, state.roadOffsetNorm);

  // 8. Perspective roadside trees & signs
  const propCount = 6;
  const propStep = 1 / propCount;
  const propScroll = (state.roadOffsetNorm * 1.8) % propStep;
  for (let i = 0; i < propCount; i++) {
    const z = Math.min(1.05, Math.max(0.02, i * propStep + propScroll));
    const py = perspectiveY(z, horizonY, height);
    const rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW);
    const cx = perspectiveCenterX(z, vanishX, baseCenterX);
    const scale = 0.16 + 0.94 * perspectiveProgress(z);
    drawRoadsideTree(ctx, cx - rw * 0.72 - scale * 18, py, scale);
    drawRoadsideTree(ctx, cx + rw * 0.72 + scale * 18, py, scale);
    drawRoadSign(ctx, cx + (i % 2 === 0 ? -rw * 0.61 : rw * 0.61), py, scale);
  }

  // 9. Spinning 3D gold coins
  const spin = Math.max(0.28, Math.abs(Math.cos(state.elapsedSeconds * 5.5)));
  state.coins.forEach((coin) => {
    const z = Math.min(1.08, Math.max(0, coin.yNorm));
    const cy = perspectiveY(z, horizonY, height);
    const rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW);
    const cx = perspectiveCenterX(z, vanishX, baseCenterX) + (coin.xNorm - 0.5) * rw;
    const r = Math.max(5, Math.min(18, rw * 0.052));

    ctx.fillStyle = 'rgba(0,0,0,0.45)';
    ctx.beginPath();
    ctx.ellipse(cx, cy + r * 0.9, r * 0.8, r * 0.24, 0, 0, Math.PI * 2);
    ctx.fill();

    ctx.fillStyle = '#FFB800';
    ctx.beginPath();
    ctx.ellipse(cx, cy, r * spin, r, 0, 0, Math.PI * 2);
    ctx.fill();

    ctx.fillStyle = '#FFF3C4';
    ctx.beginPath();
    ctx.ellipse(cx, cy, r * 0.45 * spin, r * 0.55, 0, 0, Math.PI * 2);
    ctx.fill();
  });

  // 10. Perspective-scaled traffic vehicles (back-to-front)
  const palette = ['#2563EB', '#D97706', '#94A3B8', '#059669'];
  [...state.traffic]
    .sort((a, b) => a.yNorm - b.yNorm)
    .forEach((car) => {
      const z = Math.min(1.15, Math.max(0, car.yNorm));
      const cy = perspectiveY(z, horizonY, height);
      const rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW);
      const cx = perspectiveCenterX(z, vanishX, baseCenterX) + (car.xNorm - 0.5) * rw;
      const carW = rw * 0.225;
      const carH = carW * 0.86;
      drawPerspectiveTrafficCar(ctx, cx, cy, carW, carH, palette[car.styleIndex % 4]);
    });

  // 11. Player 3D sports car with steering tilt & ground shadow
  const pz = PLAYER_Y_NORM;
  const py = perspectiveY(pz, horizonY, height) + Math.sin(state.elapsedSeconds * 28) * 1.1;
  const pRoadW = perspectiveRoadWidth(pz, topRoadW, bottomRoadW);
  const px = perspectiveCenterX(pz, vanishX, baseCenterX) + (state.playerXNorm - 0.5) * pRoadW;
  const pCarW = pRoadW * 0.245;
  const pCarH = pCarW * 0.84;
  const playerColor =
    options.carId === 'taju_stealth'
      ? '#2B3140'
      : options.carId === 'taju_apex'
        ? '#D1D5DB'
        : '#FF2A1F';
  const stripeColor = options.carId === 'taju_redline' ? '#FFFFFF' : '#FF2A1F';

  drawPerspectivePlayerCar(ctx, px, py, pCarW, pCarH, playerColor, stripeColor, state.smoothSteer);

  if (state.isGameOver) {
    ctx.fillStyle = 'rgba(255, 42, 31, 0.28)';
    ctx.fillRect(0, 0, width, height);
  }

  ctx.restore();
}

function drawMountains(ctx, width, horizonY, parallax, color, peakRatio) {
  ctx.fillStyle = color;
  ctx.beginPath();
  ctx.moveTo(-40, horizonY);
  ctx.lineTo(width * 0.12 + parallax, horizonY - width * peakRatio * 1.4);
  ctx.lineTo(width * 0.30 + parallax, horizonY - width * peakRatio * 0.6);
  ctx.lineTo(width * 0.52 + parallax, horizonY - width * peakRatio * 1.8);
  ctx.lineTo(width * 0.74 + parallax, horizonY - width * peakRatio * 0.7);
  ctx.lineTo(width * 0.92 + parallax, horizonY - width * peakRatio * 1.5);
  ctx.lineTo(width + 40, horizonY);
  ctx.closePath();
  ctx.fill();
}

function drawPerspectiveStripe(ctx, vanishX, baseCenterX, topW, bottomW, horizonY, totalH, xNorm, halfW, color) {
  ctx.fillStyle = color;
  ctx.beginPath();
  ctx.moveTo(vanishX + topW * (xNorm - halfW), horizonY);
  ctx.lineTo(vanishX + topW * (xNorm + halfW), horizonY);
  ctx.lineTo(baseCenterX + bottomW * (xNorm + halfW), totalH);
  ctx.lineTo(baseCenterX + bottomW * (xNorm - halfW), totalH);
  ctx.closePath();
  ctx.fill();
}

function drawPerspectiveQuad(ctx, z0, z1, xNorm, halfW, vanishX, baseCenterX, topW, bottomW, horizonY, totalH, color) {
  const y0 = perspectiveY(z0, horizonY, totalH);
  const y1 = perspectiveY(z1, horizonY, totalH);
  const w0 = perspectiveRoadWidth(z0, topW, bottomW);
  const w1 = perspectiveRoadWidth(z1, topW, bottomW);
  const c0 = perspectiveCenterX(z0, vanishX, baseCenterX);
  const c1 = perspectiveCenterX(z1, vanishX, baseCenterX);
  ctx.fillStyle = color;
  ctx.beginPath();
  ctx.moveTo(c0 + w0 * (xNorm - halfW), y0);
  ctx.lineTo(c0 + w0 * (xNorm + halfW), y0);
  ctx.lineTo(c1 + w1 * (xNorm + halfW), y1);
  ctx.lineTo(c1 + w1 * (xNorm - halfW), y1);
  ctx.closePath();
  ctx.fill();
}

function drawGuardrail(ctx, vanishX, baseCenterX, topW, bottomW, horizonY, totalH, isLeft, scrollNorm) {
  const edge = isLeft ? -0.585 : 0.585;
  const topX = vanishX + topW * edge;
  const botX = baseCenterX + bottomW * edge;

  ctx.strokeStyle = '#94A3B8';
  ctx.lineWidth = 4;
  ctx.beginPath();
  ctx.moveTo(topX, horizonY - 2);
  ctx.lineTo(botX, totalH - 14);
  ctx.stroke();

  const postCount = 8;
  const step = 1 / postCount;
  const scrollZ = (scrollNorm * 2.2) % step;
  ctx.fillStyle = '#475569';
  for (let i = 0; i < postCount; i++) {
    const z = Math.min(1.05, Math.max(0.02, i * step + scrollZ));
    const py = perspectiveY(z, horizonY, totalH);
    const rw = perspectiveRoadWidth(z, topW, bottomW);
    const px = perspectiveCenterX(z, vanishX, baseCenterX) + rw * edge;
    const p = perspectiveProgress(z);
    const postH = 5 + 18 * p;
    const postW = 1.5 + 3.5 * p;
    ctx.fillRect(px - postW / 2, py - postH, postW, postH);
  }
}

function drawRoadsideTree(ctx, x, y, scale) {
  const trunkW = 6 * scale;
  const trunkH = 18 * scale;
  const crownR = 20 * scale;

  ctx.fillStyle = 'rgba(0,0,0,0.28)';
  ctx.beginPath();
  ctx.ellipse(x, y, crownR * 0.7, 3 * scale, 0, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = '#452719';
  ctx.fillRect(x - trunkW / 2, y - trunkH, trunkW, trunkH);

  ctx.fillStyle = '#14532D';
  ctx.beginPath();
  ctx.arc(x, y - trunkH - crownR * 0.65, crownR, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = '#16A34A';
  ctx.beginPath();
  ctx.arc(x - crownR * 0.14, y - trunkH - crownR * 0.95, crownR * 0.76, 0, Math.PI * 2);
  ctx.fill();
}

function drawRoadSign(ctx, x, y, scale) {
  const poleH = 24 * scale;
  const bw = 11 * scale;
  const bh = 14 * scale;
  ctx.fillStyle = '#94A3B8';
  ctx.fillRect(x - scale, y - poleH, 2 * scale, poleH);
  ctx.fillStyle = '#E10600';
  ctx.fillRect(x - bw / 2, y - poleH - bh, bw, bh);
  ctx.fillStyle = '#FFFFFF';
  ctx.fillRect(x - bw * 0.3, y - poleH - bh * 0.75, bw * 0.6, bh * 0.5);
}

function drawPerspectiveTrafficCar(ctx, cx, cy, w, h, bodyColor) {
  const left = cx - w / 2;
  const top = cy - h;

  ctx.fillStyle = 'rgba(0,0,0,0.55)';
  ctx.beginPath();
  ctx.ellipse(cx, cy - h * 0.05, w * 0.56, h * 0.14, 0, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = '#090A0D';
  ctx.fillRect(left + w * 0.05, cy - h * 0.25, w * 0.18, h * 0.25);
  ctx.fillRect(left + w * 0.77, cy - h * 0.25, w * 0.18, h * 0.25);

  ctx.fillStyle = bodyColor;
  ctx.beginPath();
  ctx.roundRect(left, top + h * 0.34, w, h * 0.58, w * 0.12);
  ctx.fill();

  ctx.beginPath();
  ctx.moveTo(left + w * 0.12, top + h * 0.38);
  ctx.lineTo(left + w * 0.22, top);
  ctx.lineTo(left + w * 0.78, top);
  ctx.lineTo(left + w * 0.88, top + h * 0.38);
  ctx.closePath();
  ctx.fill();

  ctx.fillStyle = '#0F172A';
  ctx.beginPath();
  ctx.moveTo(left + w * 0.18, top + h * 0.36);
  ctx.lineTo(left + w * 0.25, top + h * 0.08);
  ctx.lineTo(left + w * 0.75, top + h * 0.08);
  ctx.lineTo(left + w * 0.82, top + h * 0.36);
  ctx.closePath();
  ctx.fill();

  ctx.fillStyle = '#FF2A1F';
  ctx.fillRect(left + w * 0.08, top + h * 0.48, w * 0.22, h * 0.14);
  ctx.fillRect(left + w * 0.70, top + h * 0.48, w * 0.22, h * 0.14);
}

function drawPerspectivePlayerCar(ctx, cx, cy, w, h, primaryColor, stripeColor, smoothSteer) {
  const left = cx - w / 2;
  const top = cy - h;

  // Headlight beams onto asphalt
  const beam = ctx.createLinearGradient(0, top - h * 1.4, 0, top + h * 0.15);
  beam.addColorStop(0, 'rgba(0, 229, 255, 0)');
  beam.addColorStop(1, 'rgba(0, 229, 255, 0.20)');
  ctx.fillStyle = beam;
  ctx.beginPath();
  ctx.moveTo(left + w * 0.15, top + h * 0.15);
  ctx.lineTo(left + w * 0.85, top + h * 0.15);
  ctx.lineTo(left + w * 1.35, top - h * 1.4);
  ctx.lineTo(left - w * 0.35, top - h * 1.4);
  ctx.closePath();
  ctx.fill();

  // Ground shadow
  ctx.fillStyle = 'rgba(0,0,0,0.65)';
  ctx.beginPath();
  ctx.ellipse(cx - smoothSteer * 5, cy - h * 0.05, w * 0.62, h * 0.15, 0, 0, Math.PI * 2);
  ctx.fill();

  ctx.save();
  ctx.translate(cx, cy - h * 0.4);
  ctx.rotate((smoothSteer * 5.5 * Math.PI) / 180);
  ctx.translate(-cx, -(cy - h * 0.4));

  // Wheels
  ctx.fillStyle = '#07080B';
  ctx.fillRect(left - w * 0.02, cy - h * 0.28, w * 0.19, h * 0.28);
  ctx.fillRect(left + w * 0.83, cy - h * 0.28, w * 0.19, h * 0.28);

  // Body
  ctx.fillStyle = primaryColor;
  ctx.beginPath();
  ctx.roundRect(left, top + h * 0.30, w, h * 0.60, w * 0.16);
  ctx.fill();

  // Cockpit
  ctx.beginPath();
  ctx.moveTo(left + w * 0.14, top + h * 0.36);
  ctx.lineTo(left + w * 0.26, top + h * 0.02);
  ctx.lineTo(left + w * 0.74, top + h * 0.02);
  ctx.lineTo(left + w * 0.86, top + h * 0.36);
  ctx.closePath();
  ctx.fill();

  // Rear glass
  ctx.fillStyle = '#0F172A';
  ctx.beginPath();
  ctx.moveTo(left + w * 0.20, top + h * 0.34);
  ctx.lineTo(left + w * 0.29, top + h * 0.08);
  ctx.lineTo(left + w * 0.71, top + h * 0.08);
  ctx.lineTo(left + w * 0.80, top + h * 0.34);
  ctx.closePath();
  ctx.fill();

  // Center stripe
  ctx.fillStyle = stripeColor;
  ctx.fillRect(cx - w * 0.055, top + h * 0.03, w * 0.11, h * 0.84);

  // Carbon spoiler
  ctx.fillStyle = '#0F1218';
  ctx.fillRect(left + w * 0.06, top + h * 0.14, w * 0.88, h * 0.08);

  // Taillights
  ctx.fillStyle = '#FF2A1F';
  ctx.fillRect(left + w * 0.09, top + h * 0.50, w * 0.26, h * 0.11);
  ctx.fillRect(left + w * 0.65, top + h * 0.50, w * 0.26, h * 0.11);

  ctx.restore();
}
