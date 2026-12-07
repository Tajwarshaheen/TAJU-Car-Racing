import {
  GameMode,
  RaceCar,
  RaceOutcome,
  TimeOfDay,
  WEATHER_META,
  WeatherType,
} from '../types/racing';

export enum SteerInput {
  NONE = 'NONE',
  LEFT = 'LEFT',
  RIGHT = 'RIGHT',
}

export interface SpeedConfig {
  minSpeedKmh: number;
  startSpeedKmh: number;
  baseMaxSpeedKmh: number;
  nitroBonusKmh: number;
  maxSafeSpeedKmh: number;
  accelRatePerSec: number;
  coastDecelPerSec: number;
  brakeDecelPerSec: number;
}

export const DEFAULT_SPEED_CONFIG: SpeedConfig = {
  minSpeedKmh: 25,
  startSpeedKmh: 50,
  baseMaxSpeedKmh: 215,
  nitroBonusKmh: 40,
  maxSafeSpeedKmh: 275,
  accelRatePerSec: 78,
  coastDecelPerSec: 24,
  brakeDecelPerSec: 135,
};

export interface TrafficVehicle {
  id: number;
  lane: number;
  xNorm: number;
  yNorm: number;
  speedNormPerSec: number;
  styleIndex: number;
  isOncoming: boolean;
  isBraking: boolean;
}

export interface TrackCoin {
  id: number;
  lane: number;
  xNorm: number;
  yNorm: number;
}

export interface RacingSessionState {
  playerXNorm: number;
  smoothSteer: number;
  roadOffsetNorm: number;
  roadCurvePhase: number;
  roadCurveOffset: number;
  elapsedSeconds: number;
  distanceMeters: number;
  score: number;
  coinsCollected: number;
  overtakesCount: number;
  nearMissCount: number;
  nearMissCombo: number;
  nearMissBonusScore: number;
  lastNearMissBonus: number;
  nearMissBannerTimer: number;
  nearMissBurstTimer: number;
  speedFloatKmh: number;
  speedKmh: number;
  maxSpeedKmh: number;
  maxSpeedReachedKmh: number;
  rpmNorm: number;
  nitroEnergy: number;
  nitroUsedSeconds: number;
  isNitroActive: boolean;
  isAccelerating: boolean;
  isBraking: boolean;
  traffic: TrafficVehicle[];
  coins: TrackCoin[];
  gameMode: GameMode;
  mapId: string;
  weather: WeatherType;
  timeOfDay: TimeOfDay;
  nightBlend: number;
  countdownSecondsRemaining: number;
  countdownGoBannerTimer: number;
  targetDistanceMeters: number;
  remainingTimeSeconds: number;
  isGameOver: boolean;
  outcome: RaceOutcome;
  modeBonusCoins: number;
  collisionFlashAlpha: number;
  coinPickupEventCount: number;
  nearMissEventCount: number;
  crashEventCount: number;
  checkpointMessage: string | null;
  checkpointBannerTimer: number;
}

function createInitialSessionState(speedConfig: SpeedConfig): RacingSessionState {
  return {
    playerXNorm: 0.625,
    smoothSteer: 0,
    roadOffsetNorm: 0,
    roadCurvePhase: 0,
    roadCurveOffset: 0,
    elapsedSeconds: 0,
    distanceMeters: 0,
    score: 0,
    coinsCollected: 0,
    overtakesCount: 0,
    nearMissCount: 0,
    nearMissCombo: 0,
    nearMissBonusScore: 0,
    lastNearMissBonus: 0,
    nearMissBannerTimer: 0,
    nearMissBurstTimer: 0,
    speedFloatKmh: speedConfig.startSpeedKmh,
    speedKmh: Math.trunc(speedConfig.startSpeedKmh),
    maxSpeedKmh: Math.trunc(speedConfig.baseMaxSpeedKmh),
    maxSpeedReachedKmh: Math.trunc(speedConfig.startSpeedKmh),
    rpmNorm: 0.25,
    nitroEnergy: 1,
    nitroUsedSeconds: 0,
    isNitroActive: false,
    isAccelerating: false,
    isBraking: false,
    traffic: [],
    coins: [],
    gameMode: GameMode.ENDLESS,
    mapId: 'city_highway',
    weather: WeatherType.SUNNY,
    timeOfDay: TimeOfDay.DAY,
    nightBlend: 0,
    countdownSecondsRemaining: 0,
    countdownGoBannerTimer: 0,
    targetDistanceMeters: 0,
    remainingTimeSeconds: 0,
    isGameOver: false,
    outcome: RaceOutcome.CRASHED,
    modeBonusCoins: 0,
    collisionFlashAlpha: 0,
    coinPickupEventCount: 0,
    nearMissEventCount: 0,
    crashEventCount: 0,
    checkpointMessage: null,
    checkpointBannerTimer: 0,
  };
}

const clamp = (val: number, min: number, max: number) => Math.max(min, Math.min(max, val));

export class RacingEngine {
  static readonly LANE_COUNT = 4;
  static readonly PLAYER_Y_NORM = 0.8;
  static readonly MIN_PLAYER_X = 0.12;
  static readonly MAX_PLAYER_X = 0.88;
  static readonly CAR_HIT_HALF_W = 0.105;
  static readonly CAR_HIT_HALF_H = 0.085;
  static readonly COIN_HIT_HALF_W = 0.105;
  static readonly COIN_HIT_HALF_H = 0.075;
  static readonly NEAR_MISS_HALF_W = 0.21;
  static readonly NEAR_MISS_BONUS_SAME_DIR = 75;
  static readonly NEAR_MISS_BONUS_ONCOMING = 125;
  static readonly TOP_SPAWN_CLEARANCE_Y = 0.28;
  static readonly MIN_SAME_LANE_GAP = 0.18;
  static readonly NITRO_DRAIN_PER_SEC = 0.28;
  static readonly NITRO_RECHARGE_PER_SEC = 0.06;
  static readonly COIN_NITRO_BONUS = 0.15;

  static isOncomingLane(lane: number): boolean {
    return lane === 0 || lane === 1;
  }

  static laneCenter(lane: number): number {
    switch (lane) {
      case 0:
        return 0.125;
      case 1:
        return 0.375;
      case 2:
        return 0.625;
      default:
        return 0.875;
    }
  }

  readonly speedConfig: SpeedConfig;
  roadCurvatureStrength: number;
  state: RacingSessionState;

  private nextId = 1;
  private spawnTimer = 0.25;
  private coinTimer = 0.6;
  private passedVehicleIds = new Set<number>();
  private activeTrafficDensityMultiplier = 1.0;
  private activeStageRewardCoins = 0;
  private nextCheckpointMeters = 500;
  private mapDefaultNight = false;

  constructor(roadCurvatureStrength = 0.22, speedConfig: SpeedConfig = DEFAULT_SPEED_CONFIG) {
    this.speedConfig = speedConfig;
    this.roadCurvatureStrength = roadCurvatureStrength;
    this.state = createInitialSessionState(speedConfig);
  }

  reset(params: {
    newCurvatureStrength?: number;
    gameMode?: GameMode;
    mapId?: string;
    weather?: WeatherType;
    timeOfDay?: TimeOfDay;
    mapIsNight?: boolean;
    targetDistanceMeters?: number;
    timeLimitSeconds?: number;
    trafficDensityMultiplier?: number;
    modeRewardCoins?: number;
    enableCountdown?: boolean;
  }): void {
    const {
      newCurvatureStrength = this.roadCurvatureStrength,
      gameMode = GameMode.ENDLESS,
      mapId = 'city_highway',
      weather = WeatherType.SUNNY,
      timeOfDay = TimeOfDay.DAY,
      mapIsNight = false,
      targetDistanceMeters = 0,
      timeLimitSeconds = 0,
      trafficDensityMultiplier = 1.0,
      modeRewardCoins = 0,
      enableCountdown = false,
    } = params;

    this.roadCurvatureStrength = newCurvatureStrength;
    this.activeTrafficDensityMultiplier = Math.max(0, trafficDensityMultiplier);
    this.activeStageRewardCoins = Math.max(0, modeRewardCoins);
    this.mapDefaultNight = mapIsNight;
    this.nextId = 1;
    this.spawnTimer = 0.25;
    this.coinTimer = 0.6;
    this.nextCheckpointMeters = 500;
    this.passedVehicleIds.clear();

    const initialNightBlend = mapIsNight || timeOfDay === TimeOfDay.NIGHT ? 1 : 0;
    const effectiveTarget =
      gameMode === GameMode.TIME_TRIAL
        ? targetDistanceMeters > 0
          ? targetDistanceMeters
          : 1500
        : gameMode === GameMode.CAREER
          ? targetDistanceMeters > 0
            ? targetDistanceMeters
            : 1000
          : 0;
    const effectiveTime =
      gameMode === GameMode.TIME_TRIAL
        ? timeLimitSeconds > 0
          ? timeLimitSeconds
          : 55
        : gameMode === GameMode.CAREER
          ? timeLimitSeconds > 0
            ? timeLimitSeconds
            : 52
          : gameMode === GameMode.TRAFFIC_CHALLENGE
            ? timeLimitSeconds > 0
              ? timeLimitSeconds
              : 60
            : 0;

    if (gameMode === GameMode.TRAFFIC_CHALLENGE && trafficDensityMultiplier === 1.0) {
      this.activeTrafficDensityMultiplier = 1.35;
    }

    this.state = {
      ...createInitialSessionState(this.speedConfig),
      gameMode,
      mapId,
      weather,
      timeOfDay,
      nightBlend: initialNightBlend,
      countdownSecondsRemaining: enableCountdown ? 2.4 : 0,
      targetDistanceMeters: effectiveTarget,
      remainingTimeSeconds: effectiveTime,
    };
  }

  endFreeDrive(): RacingSessionState {
    if (this.state.isGameOver) return this.state;
    this.state = {
      ...this.state,
      isGameOver: true,
      outcome: RaceOutcome.FREE_ENDED,
      speedFloatKmh: 0,
      speedKmh: 0,
      rpmNorm: 0,
      isNitroActive: false,
      isAccelerating: false,
      isBraking: false,
    };
    return this.state;
  }

  stepCar(params: {
    deltaSeconds: number;
    steer: SteerInput;
    car: RaceCar;
    accelerate?: boolean;
    brake?: boolean;
    nitro?: boolean;
    steeringSensitivity?: number;
  }): RacingSessionState {
    const {
      deltaSeconds,
      steer,
      car,
      accelerate = false,
      brake = false,
      nitro = false,
      steeringSensitivity = 1.0,
    } = params;

    return this.step({
      deltaSeconds,
      steer,
      topSpeedBonus: 0.85 + car.topSpeedStat * 0.27,
      handlingBonus: 0.88 + car.handlingStat * 0.32,
      accelerate,
      brake,
      nitro,
      accelerationBonus: 0.85 + car.accelerationStat * 0.34,
      brakingBonus: 0.85 + car.brakingStat * 0.36,
      nitroCapacityBonus: 0.8 + car.nitroStat * 0.5,
      steeringSensitivity,
    });
  }

  step(params: {
    deltaSeconds: number;
    steer: SteerInput;
    topSpeedBonus?: number;
    handlingBonus?: number;
    accelerate?: boolean;
    brake?: boolean;
    nitro?: boolean;
    accelerationBonus?: number;
    brakingBonus?: number;
    nitroCapacityBonus?: number;
    steeringSensitivity?: number;
  }): RacingSessionState {
    if (this.state.isGameOver) return this.state;

    const {
      deltaSeconds,
      steer,
      topSpeedBonus = 1,
      handlingBonus = 1,
      accelerate = false,
      brake = false,
      nitro = false,
      accelerationBonus = 1,
      brakingBonus = 1,
      nitroCapacityBonus = 1,
      steeringSensitivity = 1.0,
    } = params;

    const dt = clamp(deltaSeconds, 0, 0.05);
    if (dt <= 0) return this.state;

    // Handle 3..2..1..GO countdown before engaging live race movement
    if (this.state.countdownSecondsRemaining > 0) {
      const nextCountdown = Math.max(0, this.state.countdownSecondsRemaining - dt);
      const goTimer = nextCountdown <= 0 ? 0.75 : 0;
      const revRpm = accelerate ? 0.58 : 0.22;
      this.state = {
        ...this.state,
        countdownSecondsRemaining: nextCountdown,
        countdownGoBannerTimer: goTimer,
        rpmNorm: revRpm,
        isAccelerating: accelerate,
      };
      return this.state;
    }

    const normalMaxSpeed = Math.min(
      this.speedConfig.baseMaxSpeedKmh * topSpeedBonus,
      this.speedConfig.maxSafeSpeedKmh
    );
    const nitroMaxSpeed = Math.min(
      normalMaxSpeed + this.speedConfig.nitroBonusKmh,
      this.speedConfig.maxSafeSpeedKmh
    );

    const weatherMeta = WEATHER_META[this.state.weather];
    const effectiveBrake = brake;
    const effectiveNitro = nitro && !effectiveBrake && this.state.nitroEnergy > 0.01;
    const effectiveAccelerate = (accelerate || effectiveNitro) && !effectiveBrake;

    const currentSpeed = this.state.speedFloatKmh;
    let nextSpeedFloat: number;
    if (effectiveBrake) {
      nextSpeedFloat = Math.max(
        this.speedConfig.minSpeedKmh,
        currentSpeed -
          this.speedConfig.brakeDecelPerSec * brakingBonus * weatherMeta.brakeMultiplier * dt
      );
    } else if (effectiveNitro) {
      const boostRate = this.speedConfig.accelRatePerSec * accelerationBonus * 1.65;
      nextSpeedFloat = Math.min(nitroMaxSpeed, currentSpeed + boostRate * dt);
    } else if (effectiveAccelerate) {
      if (currentSpeed <= normalMaxSpeed) {
        const headroom = clamp((normalMaxSpeed - currentSpeed) / normalMaxSpeed, 0.45, 1);
        nextSpeedFloat = Math.min(
          normalMaxSpeed,
          currentSpeed + this.speedConfig.accelRatePerSec * accelerationBonus * headroom * dt
        );
      } else {
        nextSpeedFloat = Math.max(
          normalMaxSpeed,
          currentSpeed - this.speedConfig.coastDecelPerSec * dt
        );
      }
    } else {
      nextSpeedFloat = Math.max(
        this.speedConfig.minSpeedKmh,
        currentSpeed - this.speedConfig.coastDecelPerSec * dt
      );
    }
    nextSpeedFloat = clamp(nextSpeedFloat, 0, this.speedConfig.maxSafeSpeedKmh);

    const currentKmh = Math.trunc(nextSpeedFloat);
    const nextMaxSpeedReached = Math.max(this.state.maxSpeedReachedKmh, currentKmh);
    const baseScrollSpeed = Math.max(0.1, nextSpeedFloat / 200);

    const speedSpan = Math.max(1, normalMaxSpeed - this.speedConfig.minSpeedKmh);
    const normalizedSpeed = clamp((nextSpeedFloat - this.speedConfig.minSpeedKmh) / speedSpan, 0, 1);
    const nextRpmNorm = clamp(0.14 + 0.78 * normalizedSpeed + (effectiveNitro ? 0.08 : 0), 0, 1);

    const targetSteer =
      steer === SteerInput.LEFT ? -1 : steer === SteerInput.RIGHT ? 1 : 0;
    const lerpFactor = Math.min(1, dt * (9 + handlingBonus * 1.2));
    const nextSmoothSteer =
      this.state.smoothSteer + (targetSteer - this.state.smoothSteer) * lerpFactor;

    const clampedSens = clamp(steeringSensitivity, 0.6, 1.5);
    const steerSpeed = 0.96 * handlingBonus * clampedSens * weatherMeta.gripMultiplier;
    const dx =
      steer === SteerInput.LEFT ? -steerSpeed * dt : steer === SteerInput.RIGHT ? steerSpeed * dt : 0;
    const nextPlayerX = clamp(
      this.state.playerXNorm + dx,
      RacingEngine.MIN_PLAYER_X,
      RacingEngine.MAX_PLAYER_X
    );

    const nextRoadOffset = (this.state.roadOffsetNorm + baseScrollSpeed * dt) % 1;
    const nextCurvePhase = this.state.roadCurvePhase + baseScrollSpeed * dt * 1.25;
    const nextCurveOffset = Math.sin(nextCurvePhase) * this.roadCurvatureStrength;

    const nextElapsed = this.state.elapsedSeconds + dt;
    const distanceGain = dt * (nextSpeedFloat / 3.6) * 0.45;
    const nextDistance = this.state.distanceMeters + distanceGain;

    let nextNightBlend = 0;
    if (this.mapDefaultNight || this.state.timeOfDay === TimeOfDay.NIGHT) {
      nextNightBlend = 1;
    } else if (this.state.timeOfDay === TimeOfDay.DYNAMIC_CYCLE) {
      nextNightBlend = clamp(0.5 - 0.5 * Math.cos(nextElapsed * 0.125), 0, 1);
    }

    const difficultyBoost = clamp(this.state.distanceMeters / 1200, 0, 0.75);

    // Update vehicle positions & smart same-lane AI spacing/braking
    const movedTraffic = this.state.traffic
      .map((car) => {
        const deltaY = (baseScrollSpeed - car.speedNormPerSec) * dt;
        const nextY =
          !car.isOncoming &&
          car.yNorm > RacingEngine.PLAYER_Y_NORM + RacingEngine.CAR_HIT_HALF_H &&
          deltaY < 0
            ? car.yNorm
            : car.yNorm + deltaY;
        return {
          ...car,
          xNorm: RacingEngine.laneCenter(car.lane),
          yNorm: nextY,
          isBraking: false,
        };
      })
      .filter((car) => car.yNorm >= -0.05 && car.yNorm <= 1.2);

    const updatedTraffic: TrafficVehicle[] = [];
    for (let lane = 0; lane < RacingEngine.LANE_COUNT; lane++) {
      const laneCars = movedTraffic
        .filter((c) => c.lane === lane)
        .sort((a, b) => b.yNorm - a.yNorm);
      let aheadCar: TrafficVehicle | null = null;
      for (const laneCar of laneCars) {
        let adjusted = laneCar;
        if (aheadCar !== null) {
          const gap = aheadCar.yNorm - laneCar.yNorm;
          if (gap < RacingEngine.MIN_SAME_LANE_GAP) {
            const safeY = Math.max(-0.04, aheadCar.yNorm - RacingEngine.MIN_SAME_LANE_GAP);
            adjusted = {
              ...adjusted,
              yNorm: safeY,
              speedNormPerSec: !laneCar.isOncoming
                ? Math.min(laneCar.speedNormPerSec, aheadCar.speedNormPerSec)
                : laneCar.speedNormPerSec,
              isBraking: !laneCar.isOncoming,
            };
          } else if (
            !laneCar.isOncoming &&
            gap < 0.28 &&
            laneCar.speedNormPerSec > aheadCar.speedNormPerSec
          ) {
            adjusted = {
              ...adjusted,
              speedNormPerSec: Math.max(aheadCar.speedNormPerSec, laneCar.speedNormPerSec - 0.08 * dt),
              isBraking: true,
            };
          }
        }
        updatedTraffic.push(adjusted);
        aheadCar = adjusted;
      }
    }

    const activeIds = new Set(updatedTraffic.map((c) => c.id));
    for (const id of Array.from(this.passedVehicleIds)) {
      if (!activeIds.has(id)) this.passedVehicleIds.delete(id);
    }

    this.spawnTimer -= dt;
    if (this.spawnTimer <= 0) {
      const densityMult = this.activeTrafficDensityMultiplier;
      if (densityMult > 0) {
        const baseInterval = Math.max(0.42, 0.94 - difficultyBoost * 0.36);
        this.spawnTimer = baseInterval / clamp(densityMult, 0.45, 1.6) + Math.random() * 0.25;

        if (baseScrollSpeed > 0.14) {
          const occupiedTopLanes = new Set(
            updatedTraffic
              .filter((c) => c.yNorm < RacingEngine.TOP_SPAWN_CLEARANCE_Y)
              .map((c) => c.lane)
          );
          const freeLanes = [0, 1, 2, 3].filter((l) => !occupiedTopLanes.has(l));
          if (freeLanes.length > 0 && occupiedTopLanes.size < RacingEngine.LANE_COUNT - 1) {
            const lane = freeLanes[Math.floor(Math.random() * freeLanes.length)];
            updatedTraffic.push(this.createTrafficVehicle(lane));

            const pairChance = this.state.gameMode === GameMode.TRAFFIC_CHALLENGE ? 0.48 : 0.32;
            if (
              occupiedTopLanes.size + 1 < RacingEngine.LANE_COUNT - 1 &&
              Math.random() < pairChance
            ) {
              const oppositeBandLanes = RacingEngine.isOncomingLane(lane) ? [2, 3] : [0, 1];
              const pairedCandidates = oppositeBandLanes.filter((l) => !occupiedTopLanes.has(l));
              if (pairedCandidates.length > 0) {
                const secondLane =
                  pairedCandidates[Math.floor(Math.random() * pairedCandidates.length)];
                updatedTraffic.push(this.createTrafficVehicle(secondLane));
              }
            }
          }
        }
      } else {
        this.spawnTimer = 1.0;
      }
    }

    const updatedCoins = this.state.coins
      .map((coin) => ({ ...coin, yNorm: coin.yNorm + baseScrollSpeed * dt }))
      .filter((coin) => coin.yNorm <= 1.15);

    this.coinTimer -= dt;
    if (this.coinTimer <= 0) {
      this.coinTimer = 1.0 + Math.random() * 0.75;
      const lane = Math.floor(Math.random() * RacingEngine.LANE_COUNT);
      const blockedByTraffic = updatedTraffic.some((c) => c.lane === lane && c.yNorm < 0.16);
      if (!blockedByTraffic) {
        updatedCoins.push({
          id: this.nextId++,
          lane,
          xNorm: RacingEngine.laneCenter(lane),
          yNorm: 0,
        });
      }
    }

    let coinsGained = 0;
    const remainingCoins = updatedCoins.filter((coin) => {
      const hitX = Math.abs(coin.xNorm - nextPlayerX) < RacingEngine.COIN_HIT_HALF_W;
      const hitY = Math.abs(coin.yNorm - RacingEngine.PLAYER_Y_NORM) < RacingEngine.COIN_HIT_HALF_H;
      if (hitX && hitY) {
        coinsGained++;
        return false;
      }
      return true;
    });

    const hitVehicle =
      updatedTraffic.find((car) => {
        const hitX = Math.abs(car.xNorm - nextPlayerX) < RacingEngine.CAR_HIT_HALF_W;
        const hitY = Math.abs(car.yNorm - RacingEngine.PLAYER_Y_NORM) < RacingEngine.CAR_HIT_HALF_H;
        return hitX && hitY;
      }) ?? null;

    const isFreeDriveBump = hitVehicle !== null && this.state.gameMode === GameMode.FREE_DRIVE;
    const crashed = hitVehicle !== null && this.state.gameMode !== GameMode.FREE_DRIVE;

    let adjustedSpeedAfterBump = nextSpeedFloat;
    if (isFreeDriveBump && hitVehicle) {
      this.passedVehicleIds.add(hitVehicle.id);
      adjustedSpeedAfterBump = Math.max(this.speedConfig.minSpeedKmh, nextSpeedFloat * 0.55);
    }

    // Overtaking & near-miss scoring
    let gainedOvertakes = 0;
    let gainedNearMisses = 0;
    let gainedNearMissScore = 0;
    let nextCombo = this.state.nearMissCombo;
    let latestNearMissBonus = this.state.lastNearMissBonus;
    let nextBannerTimer = Math.max(0, this.state.nearMissBannerTimer - dt);
    let nextBurstTimer = Math.max(0, this.state.nearMissBurstTimer - dt);

    if (!crashed && !isFreeDriveBump) {
      for (const car of updatedTraffic) {
        if (
          !this.passedVehicleIds.has(car.id) &&
          car.yNorm > RacingEngine.PLAYER_Y_NORM + RacingEngine.CAR_HIT_HALF_H &&
          car.yNorm < RacingEngine.PLAYER_Y_NORM + 0.25
        ) {
          this.passedVehicleIds.add(car.id);
          gainedOvertakes++;
          const dxCar = Math.abs(car.xNorm - nextPlayerX);
          if (dxCar >= RacingEngine.CAR_HIT_HALF_W && dxCar <= RacingEngine.NEAR_MISS_HALF_W) {
            const baseBonus = car.isOncoming
              ? RacingEngine.NEAR_MISS_BONUS_ONCOMING
              : RacingEngine.NEAR_MISS_BONUS_SAME_DIR;
            const comboMult =
              this.state.nearMissBannerTimer > 0 ? Math.min(4, nextCombo + 1) : 1;
            const bonus = baseBonus + (comboMult - 1) * 25;
            nextCombo = comboMult;
            gainedNearMisses++;
            gainedNearMissScore += bonus;
            latestNearMissBonus = bonus;
            nextBannerTimer = 1.35;
            nextBurstTimer = 0.55;
          }
        }
      }
    }
    if (nextBannerTimer <= 0) {
      nextCombo = 0;
    }

    const nextNitroUsedSeconds = effectiveNitro
      ? this.state.nitroUsedSeconds + dt
      : this.state.nitroUsedSeconds;
    let nextNitroEnergy: number;
    if (effectiveNitro) {
      const drainRate = RacingEngine.NITRO_DRAIN_PER_SEC / Math.max(0.6, nitroCapacityBonus);
      nextNitroEnergy = clamp(this.state.nitroEnergy - dt * drainRate, 0, 1);
    } else {
      const passiveRecharge =
        adjustedSpeedAfterBump > this.speedConfig.minSpeedKmh
          ? dt * RacingEngine.NITRO_RECHARGE_PER_SEC
          : 0;
      nextNitroEnergy = clamp(
        this.state.nitroEnergy + passiveRecharge + coinsGained * RacingEngine.COIN_NITRO_BONUS,
        0,
        1
      );
    }

    // Mode-specific timer, checkpoint & completion checks
    let nextRemainingTime = this.state.remainingTimeSeconds;
    let nextCheckpointMsg = this.state.checkpointMessage;
    let nextCheckpointTimer = Math.max(0, this.state.checkpointBannerTimer - dt);
    if (nextCheckpointTimer <= 0) nextCheckpointMsg = null;

    if (
      !crashed &&
      (this.state.gameMode === GameMode.TIME_TRIAL ||
        this.state.gameMode === GameMode.CAREER ||
        this.state.gameMode === GameMode.TRAFFIC_CHALLENGE)
    ) {
      nextRemainingTime = Math.max(0, nextRemainingTime - dt);
      if (this.state.gameMode === GameMode.TIME_TRIAL && nextDistance >= this.nextCheckpointMeters) {
        this.nextCheckpointMeters += 500;
        nextRemainingTime += 5;
        nextCheckpointMsg = 'CHECKPOINT +5s!';
        nextCheckpointTimer = 1.6;
      }
    }

    const totalCoins = this.state.coinsCollected + coinsGained;
    const totalOvertakes = this.state.overtakesCount + gainedOvertakes;
    const totalNearMisses = this.state.nearMissCount + gainedNearMisses;
    const totalNearMissBonus = this.state.nearMissBonusScore + gainedNearMissScore;
    const challengePassBonus =
      this.state.gameMode === GameMode.TRAFFIC_CHALLENGE ? totalOvertakes * 25 : 0;
    const finalScore =
      Math.trunc(nextDistance * 2.5) + totalCoins * 50 + totalNearMissBonus + challengePassBonus;

    const reachedTarget =
      (this.state.gameMode === GameMode.CAREER || this.state.gameMode === GameMode.TIME_TRIAL) &&
      this.state.targetDistanceMeters > 0 &&
      nextDistance >= this.state.targetDistanceMeters;

    const challengeTimerFinished =
      this.state.gameMode === GameMode.TRAFFIC_CHALLENGE && nextRemainingTime <= 0;
    const timedOut =
      (this.state.gameMode === GameMode.CAREER || this.state.gameMode === GameMode.TIME_TRIAL) &&
      nextRemainingTime <= 0 &&
      !reachedTarget;

    const isFinished = crashed || reachedTarget || challengeTimerFinished || timedOut;
    const outcome = crashed
      ? RaceOutcome.CRASHED
      : reachedTarget || challengeTimerFinished
        ? RaceOutcome.COMPLETED
        : timedOut
          ? RaceOutcome.TIME_UP
          : this.state.outcome;

    let modeBonusCoins = 0;
    if (outcome === RaceOutcome.COMPLETED) {
      if (this.state.gameMode === GameMode.CAREER) {
        modeBonusCoins = this.activeStageRewardCoins;
      } else if (this.state.gameMode === GameMode.TIME_TRIAL) {
        modeBonusCoins = 220 + Math.trunc(nextRemainingTime) * 5;
      } else if (this.state.gameMode === GameMode.TRAFFIC_CHALLENGE) {
        modeBonusCoins = 120 + totalOvertakes * 6 + totalNearMisses * 15;
      }
    }

    const nextGoBannerTimer = Math.max(0, this.state.countdownGoBannerTimer - dt);
    const nextFlashAlpha = crashed
      ? 0.75
      : isFreeDriveBump
        ? 0.45
        : Math.max(0, this.state.collisionFlashAlpha - dt * 2.2);

    this.state = {
      ...this.state,
      playerXNorm: nextPlayerX,
      smoothSteer: nextSmoothSteer,
      roadOffsetNorm: nextRoadOffset,
      roadCurvePhase: nextCurvePhase,
      roadCurveOffset: nextCurveOffset,
      elapsedSeconds: nextElapsed,
      distanceMeters: nextDistance,
      score: finalScore,
      coinsCollected: totalCoins,
      overtakesCount: totalOvertakes,
      nearMissCount: totalNearMisses,
      nearMissCombo: nextCombo,
      nearMissBonusScore: totalNearMissBonus,
      lastNearMissBonus: latestNearMissBonus,
      nearMissBannerTimer: nextBannerTimer,
      nearMissBurstTimer: nextBurstTimer,
      speedFloatKmh: isFinished ? 0 : adjustedSpeedAfterBump,
      speedKmh: isFinished ? 0 : Math.trunc(adjustedSpeedAfterBump),
      maxSpeedKmh: Math.trunc(effectiveNitro ? nitroMaxSpeed : normalMaxSpeed),
      maxSpeedReachedKmh: nextMaxSpeedReached,
      rpmNorm: isFinished ? 0 : nextRpmNorm,
      nitroEnergy: nextNitroEnergy,
      nitroUsedSeconds: nextNitroUsedSeconds,
      isNitroActive: effectiveNitro && !isFinished,
      isAccelerating: effectiveAccelerate && !isFinished,
      isBraking: effectiveBrake && !isFinished,
      traffic: updatedTraffic,
      coins: remainingCoins,
      nightBlend: nextNightBlend,
      countdownGoBannerTimer: nextGoBannerTimer,
      remainingTimeSeconds: nextRemainingTime,
      isGameOver: isFinished,
      outcome,
      modeBonusCoins,
      collisionFlashAlpha: nextFlashAlpha,
      coinPickupEventCount: this.state.coinPickupEventCount + coinsGained,
      nearMissEventCount: this.state.nearMissEventCount + gainedNearMisses,
      crashEventCount: this.state.crashEventCount + (crashed || isFreeDriveBump ? 1 : 0),
      checkpointMessage: nextCheckpointMsg,
      checkpointBannerTimer: nextCheckpointTimer,
    };

    return this.state;
  }

  private createTrafficVehicle(lane: number): TrafficVehicle {
    const oncoming = RacingEngine.isOncomingLane(lane);
    let speedNorm: number;
    if (lane === 0) {
      speedNorm = -(0.24 + Math.random() * 0.14);
    } else if (lane === 1) {
      speedNorm = -(0.19 + Math.random() * 0.12);
    } else if (lane === 2) {
      speedNorm = 0.11 + Math.random() * 0.11;
    } else {
      speedNorm = 0.06 + Math.random() * 0.08;
    }

    return {
      id: this.nextId++,
      lane,
      xNorm: RacingEngine.laneCenter(lane),
      yNorm: 0,
      speedNormPerSec: speedNorm,
      styleIndex: Math.floor(Math.random() * 4),
      isOncoming: oncoming,
      isBraking: false,
    };
  }
}
