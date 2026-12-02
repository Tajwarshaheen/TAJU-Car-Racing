package com.example.game

import com.example.model.GameMode
import com.example.model.RaceCar
import com.example.model.RaceOutcome
import com.example.model.TimeOfDay
import com.example.model.WeatherType
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class SteerInput {
    NONE,
    LEFT,
    RIGHT
}

data class SpeedConfig(
    val minSpeedKmh: Float = 25f,
    val startSpeedKmh: Float = 50f,
    val baseMaxSpeedKmh: Float = 215f,
    val nitroBonusKmh: Float = 40f,
    val maxSafeSpeedKmh: Float = 275f,
    val accelRatePerSec: Float = 78f,
    val coastDecelPerSec: Float = 24f,
    val brakeDecelPerSec: Float = 135f
)

data class TrafficVehicle(
    val id: Int,
    val lane: Int,
    val xNorm: Float, // 0f..1f across road width
    val yNorm: Float, // 0f (horizon) .. 1f (camera bottom)
    val speedNormPerSec: Float, // positive = player direction, negative = oncoming
    val styleIndex: Int,
    val isOncoming: Boolean = false,
    val isBraking: Boolean = false
)

data class TrackCoin(
    val id: Int,
    val lane: Int,
    val xNorm: Float,
    val yNorm: Float
)

data class RacingSessionState(
    val playerXNorm: Float = 0.625f, // Starts in Lane 2 (right-hand player-direction inner lane)
    val smoothSteer: Float = 0f, // -1f..+1f for smooth car tilt & camera parallax
    val roadOffsetNorm: Float = 0f,
    val roadCurvePhase: Float = 0f,
    val roadCurveOffset: Float = 0f,
    val elapsedSeconds: Float = 0f,
    val distanceMeters: Float = 0f,
    val score: Int = 0,
    val coinsCollected: Int = 0,
    val overtakesCount: Int = 0,
    val nearMissCount: Int = 0,
    val nearMissCombo: Int = 0,
    val nearMissBonusScore: Int = 0,
    val lastNearMissBonus: Int = 0,
    val nearMissBannerTimer: Float = 0f,
    val nearMissBurstTimer: Float = 0f,
    val speedFloatKmh: Float = 50f,
    val speedKmh: Int = 50,
    val maxSpeedKmh: Int = 228,
    val maxSpeedReachedKmh: Int = 50,
    val rpmNorm: Float = 0.25f,
    val nitroEnergy: Float = 1f,
    val nitroUsedSeconds: Float = 0f,
    val isNitroActive: Boolean = false,
    val isAccelerating: Boolean = false,
    val isBraking: Boolean = false,
    val traffic: List<TrafficVehicle> = emptyList(),
    val coins: List<TrackCoin> = emptyList(),
    val gameMode: GameMode = GameMode.ENDLESS,
    val mapId: String = "city_highway",
    val weather: WeatherType = WeatherType.SUNNY,
    val timeOfDay: TimeOfDay = TimeOfDay.DAY,
    val nightBlend: Float = 0f,
    val countdownSecondsRemaining: Float = 0f,
    val countdownGoBannerTimer: Float = 0f,
    val targetDistanceMeters: Float = 0f,
    val remainingTimeSeconds: Float = 0f,
    val isGameOver: Boolean = false,
    val outcome: RaceOutcome = RaceOutcome.CRASHED,
    val modeBonusCoins: Int = 0,
    val collisionFlashAlpha: Float = 0f,
    val coinPickupEventCount: Int = 0,
    val nearMissEventCount: Int = 0,
    val crashEventCount: Int = 0,
    val checkpointMessage: String? = null,
    val checkpointBannerTimer: Float = 0f
)

class RacingEngine(
    private val random: Random = Random.Default,
    val speedConfig: SpeedConfig = SpeedConfig(),
    var roadCurvatureStrength: Float = 0.22f
) {
    private var nextId = 1
    private var spawnTimer = 0.25f
    private var coinTimer = 0.6f
    private val passedVehicleIds = HashSet<Int>()
    private var activeTrafficDensityMultiplier: Float = 1.0f
    private var activeStageRewardCoins: Int = 0
    private var nextCheckpointMeters: Float = 500f
    private var mapDefaultNight: Boolean = false

    var state: RacingSessionState = RacingSessionState(
        speedFloatKmh = speedConfig.startSpeedKmh,
        speedKmh = speedConfig.startSpeedKmh.toInt(),
        maxSpeedKmh = speedConfig.baseMaxSpeedKmh.toInt()
    )
        private set

    fun reset(
        newCurvatureStrength: Float = roadCurvatureStrength,
        gameMode: GameMode = GameMode.ENDLESS,
        mapId: String = "city_highway",
        weather: WeatherType = WeatherType.SUNNY,
        timeOfDay: TimeOfDay = TimeOfDay.DAY,
        mapIsNight: Boolean = false,
        targetDistanceMeters: Float = 0f,
        timeLimitSeconds: Float = 0f,
        trafficDensityMultiplier: Float = 1.0f,
        modeRewardCoins: Int = 0,
        enableCountdown: Boolean = false
    ) {
        roadCurvatureStrength = newCurvatureStrength
        activeTrafficDensityMultiplier = trafficDensityMultiplier.coerceAtLeast(0f)
        activeStageRewardCoins = modeRewardCoins.coerceAtLeast(0)
        mapDefaultNight = mapIsNight
        nextId = 1
        spawnTimer = 0.25f
        coinTimer = 0.6f
        nextCheckpointMeters = 500f
        passedVehicleIds.clear()

        val initialNightBlend = when {
            mapIsNight || timeOfDay == TimeOfDay.NIGHT -> 1f
            else -> 0f
        }
        val effectiveTarget = when (gameMode) {
            GameMode.TIME_TRIAL -> if (targetDistanceMeters > 0f) targetDistanceMeters else 1500f
            GameMode.CAREER -> if (targetDistanceMeters > 0f) targetDistanceMeters else 1000f
            else -> 0f
        }
        val effectiveTime = when (gameMode) {
            GameMode.TIME_TRIAL -> if (timeLimitSeconds > 0f) timeLimitSeconds else 55f
            GameMode.CAREER -> if (timeLimitSeconds > 0f) timeLimitSeconds else 52f
            GameMode.TRAFFIC_CHALLENGE -> if (timeLimitSeconds > 0f) timeLimitSeconds else 60f
            else -> 0f
        }
        if (gameMode == GameMode.TRAFFIC_CHALLENGE && trafficDensityMultiplier == 1.0f) {
            activeTrafficDensityMultiplier = 1.35f
        }

        state = RacingSessionState(
            speedFloatKmh = speedConfig.startSpeedKmh,
            speedKmh = speedConfig.startSpeedKmh.toInt(),
            maxSpeedKmh = speedConfig.baseMaxSpeedKmh.toInt(),
            maxSpeedReachedKmh = speedConfig.startSpeedKmh.toInt(),
            gameMode = gameMode,
            mapId = mapId,
            weather = weather,
            timeOfDay = timeOfDay,
            nightBlend = initialNightBlend,
            countdownSecondsRemaining = if (enableCountdown) 2.4f else 0f,
            targetDistanceMeters = effectiveTarget,
            remainingTimeSeconds = effectiveTime
        )
    }

    fun endFreeDrive(): RacingSessionState {
        if (state.isGameOver) return state
        state = state.copy(
            isGameOver = true,
            outcome = RaceOutcome.FREE_ENDED,
            speedFloatKmh = 0f,
            speedKmh = 0,
            rpmNorm = 0f,
            isNitroActive = false,
            isAccelerating = false,
            isBraking = false
        )
        return state
    }

    fun step(
        deltaSeconds: Float,
        steer: SteerInput,
        car: RaceCar,
        accelerate: Boolean = false,
        brake: Boolean = false,
        nitro: Boolean = false,
        steeringSensitivity: Float = 1.0f
    ): RacingSessionState {
        return step(
            deltaSeconds = deltaSeconds,
            steer = steer,
            topSpeedBonus = 0.85f + car.topSpeedStat * 0.27f,
            handlingBonus = 0.88f + car.handlingStat * 0.32f,
            accelerate = accelerate,
            brake = brake,
            nitro = nitro,
            accelerationBonus = 0.85f + car.accelerationStat * 0.34f,
            brakingBonus = 0.85f + car.brakingStat * 0.36f,
            nitroCapacityBonus = 0.80f + car.nitroStat * 0.50f,
            steeringSensitivity = steeringSensitivity
        )
    }

    fun step(
        deltaSeconds: Float,
        steer: SteerInput,
        topSpeedBonus: Float = 1f,
        handlingBonus: Float = 1f,
        accelerate: Boolean = false,
        brake: Boolean = false,
        nitro: Boolean = false,
        accelerationBonus: Float = 1f,
        brakingBonus: Float = 1f,
        nitroCapacityBonus: Float = 1f,
        steeringSensitivity: Float = 1.0f
    ): RacingSessionState {
        if (state.isGameOver) return state

        val dt = deltaSeconds.coerceIn(0f, 0.05f)
        if (dt <= 0f) return state

        // Handle 3..2..1..GO countdown before engaging live race movement
        if (state.countdownSecondsRemaining > 0f) {
            val nextCountdown = (state.countdownSecondsRemaining - dt).coerceAtLeast(0f)
            val goTimer = if (nextCountdown <= 0f) 0.75f else 0f
            val revRpm = if (accelerate) 0.58f else 0.22f
            state = state.copy(
                countdownSecondsRemaining = nextCountdown,
                countdownGoBannerTimer = goTimer,
                rpmNorm = revRpm,
                isAccelerating = accelerate
            )
            return state
        }

        val normalMaxSpeed = (speedConfig.baseMaxSpeedKmh * topSpeedBonus)
            .coerceAtMost(speedConfig.maxSafeSpeedKmh)
        val nitroMaxSpeed = (normalMaxSpeed + speedConfig.nitroBonusKmh)
            .coerceAtMost(speedConfig.maxSafeSpeedKmh)

        val weather = state.weather
        val effectiveBrake = brake
        val effectiveNitro = nitro && !effectiveBrake && state.nitroEnergy > 0.01f
        val effectiveAccelerate = (accelerate || effectiveNitro) && !effectiveBrake

        val currentSpeed = state.speedFloatKmh
        val nextSpeedFloat = when {
            effectiveBrake -> {
                (currentSpeed - speedConfig.brakeDecelPerSec * brakingBonus * weather.brakeMultiplier * dt)
                    .coerceAtLeast(speedConfig.minSpeedKmh)
            }
            effectiveNitro -> {
                val boostRate = speedConfig.accelRatePerSec * accelerationBonus * 1.65f
                (currentSpeed + boostRate * dt).coerceAtMost(nitroMaxSpeed)
            }
            effectiveAccelerate -> {
                if (currentSpeed <= normalMaxSpeed) {
                    val headroom = ((normalMaxSpeed - currentSpeed) / normalMaxSpeed)
                        .coerceIn(0.45f, 1f)
                    (currentSpeed + speedConfig.accelRatePerSec * accelerationBonus * headroom * dt)
                        .coerceAtMost(normalMaxSpeed)
                } else {
                    (currentSpeed - speedConfig.coastDecelPerSec * dt)
                        .coerceAtLeast(normalMaxSpeed)
                }
            }
            else -> {
                (currentSpeed - speedConfig.coastDecelPerSec * dt)
                    .coerceAtLeast(speedConfig.minSpeedKmh)
            }
        }.coerceIn(0f, speedConfig.maxSafeSpeedKmh)

        val currentKmh = nextSpeedFloat.toInt()
        val nextMaxSpeedReached = maxOf(state.maxSpeedReachedKmh, currentKmh)
        val baseScrollSpeed = (nextSpeedFloat / 200f).coerceAtLeast(0.10f)

        val speedSpan = (normalMaxSpeed - speedConfig.minSpeedKmh).coerceAtLeast(1f)
        val normalizedSpeed = ((nextSpeedFloat - speedConfig.minSpeedKmh) / speedSpan).coerceIn(0f, 1f)
        val nextRpmNorm = (0.14f + 0.78f * normalizedSpeed + if (effectiveNitro) 0.08f else 0f)
            .coerceIn(0f, 1f)

        val targetSteer = when (steer) {
            SteerInput.LEFT -> -1f
            SteerInput.RIGHT -> 1f
            SteerInput.NONE -> 0f
        }
        val lerpFactor = (dt * (9f + handlingBonus * 1.2f)).coerceAtMost(1f)
        val nextSmoothSteer = state.smoothSteer + (targetSteer - state.smoothSteer) * lerpFactor

        val clampedSens = steeringSensitivity.coerceIn(0.6f, 1.5f)
        val steerSpeed = 0.96f * handlingBonus * clampedSens * weather.gripMultiplier
        val dx = when (steer) {
            SteerInput.LEFT -> -steerSpeed * dt
            SteerInput.RIGHT -> steerSpeed * dt
            SteerInput.NONE -> 0f
        }
        val nextPlayerX = (state.playerXNorm + dx).coerceIn(MIN_PLAYER_X, MAX_PLAYER_X)

        val nextRoadOffset = (state.roadOffsetNorm + baseScrollSpeed * dt) % 1f
        val nextCurvePhase = state.roadCurvePhase + baseScrollSpeed * dt * 1.25f
        val nextCurveOffset = sin(nextCurvePhase) * roadCurvatureStrength

        val nextElapsed = state.elapsedSeconds + dt
        val distanceGain = dt * (nextSpeedFloat / 3.6f) * 0.45f
        val nextDistance = state.distanceMeters + distanceGain

        val nextNightBlend = when {
            mapDefaultNight || state.timeOfDay == TimeOfDay.NIGHT -> 1f
            state.timeOfDay == TimeOfDay.DYNAMIC_CYCLE -> {
                // Smooth cycle every ~50 seconds of driving: Day -> Sunset/Dusk -> Night -> Dawn
                (0.5f - 0.5f * cos(nextElapsed * 0.125f)).coerceIn(0f, 1f)
            }
            else -> 0f
        }

        val difficultyBoost = (state.distanceMeters / 1200f).coerceIn(0f, 0.75f)

        // Update vehicle positions & smart same-lane AI spacing/braking
        val movedTraffic = state.traffic
            .map { car ->
                val deltaY = (baseScrollSpeed - car.speedNormPerSec) * dt
                val nextY = if (!car.isOncoming && car.yNorm > PLAYER_Y_NORM + CAR_HIT_HALF_H && deltaY < 0f) {
                    car.yNorm
                } else {
                    car.yNorm + deltaY
                }
                car.copy(
                    xNorm = laneCenter(car.lane),
                    yNorm = nextY,
                    isBraking = false
                )
            }
            .filter { it.yNorm in -0.05f..1.20f }

        val updatedTraffic = ArrayList<TrafficVehicle>(movedTraffic.size + 2)
        for (lane in 0 until LANE_COUNT) {
            val laneCars = movedTraffic
                .filter { it.lane == lane }
                .sortedByDescending { it.yNorm } // Closest to bottom first
            var aheadCar: TrafficVehicle? = null
            for (laneCar in laneCars) {
                var adjusted = laneCar
                if (aheadCar != null) {
                    val gap = aheadCar.yNorm - laneCar.yNorm
                    if (gap < MIN_SAME_LANE_GAP) {
                        val safeY = (aheadCar.yNorm - MIN_SAME_LANE_GAP).coerceAtLeast(-0.04f)
                        adjusted = adjusted.copy(
                            yNorm = safeY,
                            speedNormPerSec = if (!laneCar.isOncoming) {
                                minOf(laneCar.speedNormPerSec, aheadCar.speedNormPerSec)
                            } else {
                                laneCar.speedNormPerSec
                            },
                            isBraking = !laneCar.isOncoming
                        )
                    } else if (!laneCar.isOncoming && gap < 0.28f && laneCar.speedNormPerSec > aheadCar.speedNormPerSec) {
                        // Gentle deceleration + brake lights before tailgating
                        adjusted = adjusted.copy(
                            speedNormPerSec = (laneCar.speedNormPerSec - 0.08f * dt).coerceAtLeast(aheadCar.speedNormPerSec),
                            isBraking = true
                        )
                    }
                }
                updatedTraffic.add(adjusted)
                aheadCar = adjusted
            }
        }

        val activeIds = updatedTraffic.map { it.id }.toHashSet()
        passedVehicleIds.retainAll(activeIds)

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            val densityMult = activeTrafficDensityMultiplier
            if (densityMult > 0f) {
                val baseInterval = (0.94f - difficultyBoost * 0.36f).coerceAtLeast(0.42f)
                spawnTimer = (baseInterval / densityMult.coerceIn(0.45f, 1.6f)) + random.nextFloat() * 0.25f

                if (baseScrollSpeed > 0.14f) {
                    val occupiedTopLanes = updatedTraffic
                        .filter { it.yNorm < TOP_SPAWN_CLEARANCE_Y }
                        .map { it.lane }
                        .toSet()

                    val freeLanes = (0 until LANE_COUNT).filter { it !in occupiedTopLanes }
                    if (freeLanes.isNotEmpty() && occupiedTopLanes.size < LANE_COUNT - 1) {
                        val lane = freeLanes[random.nextInt(freeLanes.size)]
                        updatedTraffic.add(createTrafficVehicle(lane))

                        val pairChance = if (state.gameMode == GameMode.TRAFFIC_CHALLENGE) 0.48f else 0.32f
                        if (occupiedTopLanes.size + 1 < LANE_COUNT - 1 && random.nextFloat() < pairChance) {
                            val oppositeBandLanes = if (isOncomingLane(lane)) listOf(2, 3) else listOf(0, 1)
                            val pairedCandidates = oppositeBandLanes.filter { it !in occupiedTopLanes }
                            if (pairedCandidates.isNotEmpty()) {
                                val secondLane = pairedCandidates[random.nextInt(pairedCandidates.size)]
                                updatedTraffic.add(createTrafficVehicle(secondLane))
                            }
                        }
                    }
                }
            } else {
                spawnTimer = 1.0f
            }
        }

        val updatedCoins = state.coins
            .map { coin -> coin.copy(yNorm = coin.yNorm + baseScrollSpeed * dt) }
            .filter { it.yNorm <= 1.15f }
            .toMutableList()

        coinTimer -= dt
        if (coinTimer <= 0f) {
            coinTimer = 1.00f + random.nextFloat() * 0.75f
            val lane = random.nextInt(LANE_COUNT)
            val blockedByTraffic = updatedTraffic.any {
                it.lane == lane && it.yNorm < 0.16f
            }
            if (!blockedByTraffic) {
                updatedCoins.add(
                    TrackCoin(
                        id = nextId++,
                        lane = lane,
                        xNorm = laneCenter(lane),
                        yNorm = 0.0f
                    )
                )
            }
        }

        var coinsGained = 0
        val remainingCoins = updatedCoins.filter { coin ->
            val hitX = abs(coin.xNorm - nextPlayerX) < COIN_HIT_HALF_W
            val hitY = abs(coin.yNorm - PLAYER_Y_NORM) < COIN_HIT_HALF_H
            if (hitX && hitY) {
                coinsGained++
                false
            } else {
                true
            }
        }

        val hitVehicle = updatedTraffic.firstOrNull { car ->
            val hitX = abs(car.xNorm - nextPlayerX) < CAR_HIT_HALF_W
            val hitY = abs(car.yNorm - PLAYER_Y_NORM) < CAR_HIT_HALF_H
            hitX && hitY
        }

        // In Free Drive, traffic bumps deflect speed gently instead of forcing Game Over
        val isFreeDriveBump = hitVehicle != null && state.gameMode == GameMode.FREE_DRIVE
        val crashed = hitVehicle != null && state.gameMode != GameMode.FREE_DRIVE

        val adjustedSpeedAfterBump = if (isFreeDriveBump) {
            passedVehicleIds.add(hitVehicle!!.id)
            (nextSpeedFloat * 0.55f).coerceAtLeast(speedConfig.minSpeedKmh)
        } else {
            nextSpeedFloat
        }

        // Overtaking & near-miss scoring
        var gainedOvertakes = 0
        var gainedNearMisses = 0
        var gainedNearMissScore = 0
        var nextCombo = state.nearMissCombo
        var latestNearMissBonus = state.lastNearMissBonus
        var nextBannerTimer = (state.nearMissBannerTimer - dt).coerceAtLeast(0f)
        var nextBurstTimer = (state.nearMissBurstTimer - dt).coerceAtLeast(0f)

        if (!crashed && !isFreeDriveBump) {
            for (car in updatedTraffic) {
                if (car.id !in passedVehicleIds &&
                    car.yNorm > PLAYER_Y_NORM + CAR_HIT_HALF_H &&
                    car.yNorm < PLAYER_Y_NORM + 0.25f
                ) {
                    passedVehicleIds.add(car.id)
                    gainedOvertakes++
                    val dxCar = abs(car.xNorm - nextPlayerX)
                    if (dxCar in CAR_HIT_HALF_W..NEAR_MISS_HALF_W) {
                        val baseBonus = if (car.isOncoming) NEAR_MISS_BONUS_ONCOMING else NEAR_MISS_BONUS_SAME_DIR
                        val comboMult = if (state.nearMissBannerTimer > 0f) (nextCombo + 1).coerceAtMost(4) else 1
                        val bonus = baseBonus + (comboMult - 1) * 25
                        nextCombo = comboMult
                        gainedNearMisses++
                        gainedNearMissScore += bonus
                        latestNearMissBonus = bonus
                        nextBannerTimer = 1.35f
                        nextBurstTimer = 0.55f
                    }
                }
            }
        }
        if (nextBannerTimer <= 0f) {
            nextCombo = 0
        }

        val nextNitroUsedSeconds = if (effectiveNitro) state.nitroUsedSeconds + dt else state.nitroUsedSeconds
        val nextNitroEnergy = if (effectiveNitro) {
            val drainRate = NITRO_DRAIN_PER_SEC / nitroCapacityBonus.coerceAtLeast(0.6f)
            (state.nitroEnergy - dt * drainRate).coerceIn(0f, 1f)
        } else {
            val passiveRecharge = if (adjustedSpeedAfterBump > speedConfig.minSpeedKmh) dt * NITRO_RECHARGE_PER_SEC else 0f
            (state.nitroEnergy + passiveRecharge + coinsGained * COIN_NITRO_BONUS).coerceIn(0f, 1f)
        }

        // Mode-specific timer, checkpoint & completion checks
        var nextRemainingTime = state.remainingTimeSeconds
        var nextCheckpointMsg = state.checkpointMessage
        var nextCheckpointTimer = (state.checkpointBannerTimer - dt).coerceAtLeast(0f)
        if (nextCheckpointTimer <= 0f) nextCheckpointMsg = null

        if (!crashed && (state.gameMode == GameMode.TIME_TRIAL ||
                state.gameMode == GameMode.CAREER ||
                state.gameMode == GameMode.TRAFFIC_CHALLENGE)
        ) {
            nextRemainingTime = (nextRemainingTime - dt).coerceAtLeast(0f)
            if (state.gameMode == GameMode.TIME_TRIAL && nextDistance >= nextCheckpointMeters) {
                nextCheckpointMeters += 500f
                nextRemainingTime += 5f
                nextCheckpointMsg = "CHECKPOINT +5s!"
                nextCheckpointTimer = 1.6f
            }
        }

        val totalCoins = state.coinsCollected + coinsGained
        val totalOvertakes = state.overtakesCount + gainedOvertakes
        val totalNearMisses = state.nearMissCount + gainedNearMisses
        val totalNearMissBonus = state.nearMissBonusScore + gainedNearMissScore
        val challengePassBonus = if (state.gameMode == GameMode.TRAFFIC_CHALLENGE) totalOvertakes * 25 else 0
        val finalScore = (nextDistance * 2.5f).toInt() + totalCoins * 50 + totalNearMissBonus + challengePassBonus

        val reachedTarget = (state.gameMode == GameMode.CAREER || state.gameMode == GameMode.TIME_TRIAL) &&
            state.targetDistanceMeters > 0f &&
            nextDistance >= state.targetDistanceMeters

        val challengeTimerFinished = state.gameMode == GameMode.TRAFFIC_CHALLENGE && nextRemainingTime <= 0f
        val timedOut = (state.gameMode == GameMode.CAREER || state.gameMode == GameMode.TIME_TRIAL) &&
            nextRemainingTime <= 0f && !reachedTarget

        val isFinished = crashed || reachedTarget || challengeTimerFinished || timedOut
        val outcome = when {
            crashed -> RaceOutcome.CRASHED
            reachedTarget || challengeTimerFinished -> RaceOutcome.COMPLETED
            timedOut -> RaceOutcome.TIME_UP
            else -> state.outcome
        }
        val modeBonusCoins = when {
            outcome == RaceOutcome.COMPLETED && state.gameMode == GameMode.CAREER ->
                activeStageRewardCoins
            outcome == RaceOutcome.COMPLETED && state.gameMode == GameMode.TIME_TRIAL ->
                220 + (nextRemainingTime.toInt() * 5)
            outcome == RaceOutcome.COMPLETED && state.gameMode == GameMode.TRAFFIC_CHALLENGE ->
                120 + totalOvertakes * 6 + totalNearMisses * 15
            else -> 0
        }

        val nextGoBannerTimer = (state.countdownGoBannerTimer - dt).coerceAtLeast(0f)
        val nextFlashAlpha = when {
            crashed -> 0.75f
            isFreeDriveBump -> 0.45f
            else -> (state.collisionFlashAlpha - dt * 2.2f).coerceAtLeast(0f)
        }

        state = state.copy(
            playerXNorm = nextPlayerX,
            smoothSteer = nextSmoothSteer,
            roadOffsetNorm = nextRoadOffset,
            roadCurvePhase = nextCurvePhase,
            roadCurveOffset = nextCurveOffset,
            elapsedSeconds = nextElapsed,
            distanceMeters = nextDistance,
            score = finalScore,
            coinsCollected = totalCoins,
            overtakesCount = totalOvertakes,
            nearMissCount = totalNearMisses,
            nearMissCombo = nextCombo,
            nearMissBonusScore = totalNearMissBonus,
            lastNearMissBonus = latestNearMissBonus,
            nearMissBannerTimer = nextBannerTimer,
            nearMissBurstTimer = nextBurstTimer,
            speedFloatKmh = if (isFinished) 0f else adjustedSpeedAfterBump,
            speedKmh = if (isFinished) 0 else adjustedSpeedAfterBump.toInt(),
            maxSpeedKmh = if (effectiveNitro) nitroMaxSpeed.toInt() else normalMaxSpeed.toInt(),
            maxSpeedReachedKmh = nextMaxSpeedReached,
            rpmNorm = if (isFinished) 0f else nextRpmNorm,
            nitroEnergy = nextNitroEnergy,
            nitroUsedSeconds = nextNitroUsedSeconds,
            isNitroActive = effectiveNitro && !isFinished,
            isAccelerating = effectiveAccelerate && !isFinished,
            isBraking = effectiveBrake && !isFinished,
            traffic = updatedTraffic,
            coins = remainingCoins,
            nightBlend = nextNightBlend,
            countdownGoBannerTimer = nextGoBannerTimer,
            remainingTimeSeconds = nextRemainingTime,
            isGameOver = isFinished,
            outcome = outcome,
            modeBonusCoins = modeBonusCoins,
            collisionFlashAlpha = nextFlashAlpha,
            coinPickupEventCount = state.coinPickupEventCount + coinsGained,
            nearMissEventCount = state.nearMissEventCount + gainedNearMisses,
            crashEventCount = state.crashEventCount + if (crashed || isFreeDriveBump) 1 else 0,
            checkpointMessage = nextCheckpointMsg,
            checkpointBannerTimer = nextCheckpointTimer
        )
        return state
    }

    private fun createTrafficVehicle(lane: Int): TrafficVehicle {
        val oncoming = isOncomingLane(lane)
        val speedNorm = when (lane) {
            0 -> -(0.24f + random.nextFloat() * 0.14f)
            1 -> -(0.19f + random.nextFloat() * 0.12f)
            2 -> 0.11f + random.nextFloat() * 0.11f
            else -> 0.06f + random.nextFloat() * 0.08f
        }
        return TrafficVehicle(
            id = nextId++,
            lane = lane,
            xNorm = laneCenter(lane),
            yNorm = 0.0f,
            speedNormPerSec = speedNorm,
            styleIndex = random.nextInt(4),
            isOncoming = oncoming
        )
    }

    companion object {
        const val LANE_COUNT = 4
        const val PLAYER_Y_NORM = 0.80f
        const val MIN_PLAYER_X = 0.12f
        const val MAX_PLAYER_X = 0.88f
        const val CAR_HIT_HALF_W = 0.105f
        const val CAR_HIT_HALF_H = 0.085f
        const val COIN_HIT_HALF_W = 0.105f
        const val COIN_HIT_HALF_H = 0.075f
        const val NEAR_MISS_HALF_W = 0.21f
        const val NEAR_MISS_BONUS_SAME_DIR = 75
        const val NEAR_MISS_BONUS_ONCOMING = 125
        const val TOP_SPAWN_CLEARANCE_Y = 0.28f
        const val MIN_SAME_LANE_GAP = 0.18f
        const val NITRO_DRAIN_PER_SEC = 0.28f
        const val NITRO_RECHARGE_PER_SEC = 0.06f
        const val COIN_NITRO_BONUS = 0.15f

        fun isOncomingLane(lane: Int): Boolean = lane in 0..1

        fun laneCenter(lane: Int): Float = when (lane) {
            0 -> 0.125f
            1 -> 0.375f
            2 -> 0.625f
            else -> 0.875f
        }
    }
}
