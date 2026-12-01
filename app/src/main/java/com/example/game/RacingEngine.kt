package com.example.game

import com.example.model.RaceCar
import kotlin.math.abs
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
    val speedNormPerSec: Float,
    val styleIndex: Int
)

data class TrackCoin(
    val id: Int,
    val lane: Int,
    val xNorm: Float,
    val yNorm: Float
)

data class RacingSessionState(
    val playerXNorm: Float = 0.5f,
    val smoothSteer: Float = 0f, // -1f..+1f for smooth car tilt & camera parallax
    val roadOffsetNorm: Float = 0f,
    val roadCurvePhase: Float = 0f,
    val roadCurveOffset: Float = 0f,
    val elapsedSeconds: Float = 0f,
    val distanceMeters: Float = 0f,
    val score: Int = 0,
    val coinsCollected: Int = 0,
    val speedFloatKmh: Float = 50f,
    val speedKmh: Int = 50,
    val maxSpeedKmh: Int = 228,
    val rpmNorm: Float = 0.25f,
    val nitroEnergy: Float = 1f,
    val isNitroActive: Boolean = false,
    val isAccelerating: Boolean = false,
    val isBraking: Boolean = false,
    val traffic: List<TrafficVehicle> = emptyList(),
    val coins: List<TrackCoin> = emptyList(),
    val isGameOver: Boolean = false,
    val collisionFlashAlpha: Float = 0f
)

class RacingEngine(
    private val random: Random = Random.Default,
    val speedConfig: SpeedConfig = SpeedConfig(),
    var roadCurvatureStrength: Float = 0.22f
) {
    private var nextId = 1
    private var spawnTimer = 0.25f
    private var coinTimer = 0.6f

    var state: RacingSessionState = RacingSessionState(
        speedFloatKmh = speedConfig.startSpeedKmh,
        speedKmh = speedConfig.startSpeedKmh.toInt(),
        maxSpeedKmh = speedConfig.baseMaxSpeedKmh.toInt()
    )
        private set

    fun reset(newCurvatureStrength: Float = roadCurvatureStrength) {
        roadCurvatureStrength = newCurvatureStrength
        nextId = 1
        spawnTimer = 0.25f
        coinTimer = 0.6f
        state = RacingSessionState(
            speedFloatKmh = speedConfig.startSpeedKmh,
            speedKmh = speedConfig.startSpeedKmh.toInt(),
            maxSpeedKmh = speedConfig.baseMaxSpeedKmh.toInt()
        )
    }

    fun step(
        deltaSeconds: Float,
        steer: SteerInput,
        car: RaceCar,
        accelerate: Boolean = false,
        brake: Boolean = false,
        nitro: Boolean = false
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
            nitroCapacityBonus = 0.80f + car.nitroStat * 0.50f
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
        nitroCapacityBonus: Float = 1f
    ): RacingSessionState {
        if (state.isGameOver) return state

        val dt = deltaSeconds.coerceIn(0f, 0.05f)
        if (dt <= 0f) return state

        val normalMaxSpeed = (speedConfig.baseMaxSpeedKmh * topSpeedBonus)
            .coerceAtMost(speedConfig.maxSafeSpeedKmh)
        val nitroMaxSpeed = (normalMaxSpeed + speedConfig.nitroBonusKmh)
            .coerceAtMost(speedConfig.maxSafeSpeedKmh)

        // Brake overrides throttle and nitro so simultaneous inputs never contradict
        val effectiveBrake = brake
        val effectiveNitro = nitro && !effectiveBrake && state.nitroEnergy > 0.01f
        val effectiveAccelerate = (accelerate || effectiveNitro) && !effectiveBrake

        val currentSpeed = state.speedFloatKmh
        val nextSpeedFloat = when {
            effectiveBrake -> {
                (currentSpeed - speedConfig.brakeDecelPerSec * brakingBonus * dt)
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
                    // Smoothly coast back down to normalMaxSpeed after releasing nitro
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

        val steerSpeed = 0.94f * handlingBonus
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

        val difficultyBoost = (state.distanceMeters / 1200f).coerceIn(0f, 0.75f)

        val updatedTraffic = state.traffic
            .map { car ->
                val deltaY = (baseScrollSpeed - car.speedNormPerSec) * dt
                val nextY = if (car.yNorm > PLAYER_Y_NORM + CAR_HIT_HALF_H && deltaY < 0f) {
                    // Already-passed vehicles behind the camera do not reverse into the player on braking
                    car.yNorm
                } else {
                    car.yNorm + deltaY
                }
                car.copy(yNorm = nextY)
            }
            .filter { it.yNorm in -0.05f..1.18f }
            .toMutableList()

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            val spawnInterval = (1.12f - difficultyBoost * 0.42f).coerceAtLeast(0.55f)
            spawnTimer = spawnInterval + random.nextFloat() * 0.35f

            if (baseScrollSpeed > 0.16f) {
                val occupiedTopLanes = updatedTraffic
                    .filter { it.yNorm < 0.25f }
                    .map { it.lane }
                    .toSet()

                val freeLanes = listOf(0, 1, 2).filter { it !in occupiedTopLanes }
                if (freeLanes.isNotEmpty() && occupiedTopLanes.size < 2) {
                    val lane = freeLanes[random.nextInt(freeLanes.size)]
                    updatedTraffic.add(
                        TrafficVehicle(
                            id = nextId++,
                            lane = lane,
                            xNorm = laneCenter(lane),
                            yNorm = 0.0f,
                            speedNormPerSec = 0.08f + random.nextFloat() * 0.07f,
                            styleIndex = random.nextInt(4)
                        )
                    )
                }
            }
        }

        val updatedCoins = state.coins
            .map { coin -> coin.copy(yNorm = coin.yNorm + baseScrollSpeed * dt) }
            .filter { it.yNorm <= 1.15f }
            .toMutableList()

        coinTimer -= dt
        if (coinTimer <= 0f) {
            coinTimer = 1.05f + random.nextFloat() * 0.8f
            val lane = random.nextInt(3)
            val blockedByTraffic = updatedTraffic.any {
                it.lane == lane && it.yNorm < 0.14f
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

        val crashed = updatedTraffic.any { car ->
            val hitX = abs(car.xNorm - nextPlayerX) < CAR_HIT_HALF_W
            val hitY = abs(car.yNorm - PLAYER_Y_NORM) < CAR_HIT_HALF_H
            hitX && hitY
        }

        val nextNitroEnergy = if (effectiveNitro) {
            val drainRate = NITRO_DRAIN_PER_SEC / nitroCapacityBonus.coerceAtLeast(0.6f)
            (state.nitroEnergy - dt * drainRate).coerceIn(0f, 1f)
        } else {
            val passiveRecharge = if (nextSpeedFloat > speedConfig.minSpeedKmh) dt * NITRO_RECHARGE_PER_SEC else 0f
            (state.nitroEnergy + passiveRecharge + coinsGained * COIN_NITRO_BONUS).coerceIn(0f, 1f)
        }

        val totalCoins = state.coinsCollected + coinsGained
        val finalScore = (nextDistance * 2.5f).toInt() + totalCoins * 50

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
            speedFloatKmh = if (crashed) 0f else nextSpeedFloat,
            speedKmh = if (crashed) 0 else currentKmh,
            maxSpeedKmh = if (effectiveNitro) nitroMaxSpeed.toInt() else normalMaxSpeed.toInt(),
            rpmNorm = if (crashed) 0f else nextRpmNorm,
            nitroEnergy = nextNitroEnergy,
            isNitroActive = effectiveNitro && !crashed,
            isAccelerating = effectiveAccelerate && !crashed,
            isBraking = effectiveBrake && !crashed,
            traffic = updatedTraffic,
            coins = remainingCoins,
            isGameOver = crashed,
            collisionFlashAlpha = if (crashed) 0.7f else 0f
        )
        return state
    }

    companion object {
        const val PLAYER_Y_NORM = 0.80f
        const val MIN_PLAYER_X = 0.15f
        const val MAX_PLAYER_X = 0.85f
        const val CAR_HIT_HALF_W = 0.135f
        const val CAR_HIT_HALF_H = 0.095f
        const val COIN_HIT_HALF_W = 0.12f
        const val COIN_HIT_HALF_H = 0.075f
        const val NITRO_DRAIN_PER_SEC = 0.28f
        const val NITRO_RECHARGE_PER_SEC = 0.06f
        const val COIN_NITRO_BONUS = 0.15f

        fun laneCenter(lane: Int): Float = when (lane) {
            0 -> 1f / 6f
            1 -> 0.5f
            else -> 5f / 6f
        }
    }
}
