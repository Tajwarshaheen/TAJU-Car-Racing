package com.example.game

import kotlin.math.abs
import kotlin.random.Random

enum class SteerInput {
    NONE,
    LEFT,
    RIGHT
}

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
    val elapsedSeconds: Float = 0f,
    val distanceMeters: Float = 0f,
    val score: Int = 0,
    val coinsCollected: Int = 0,
    val speedKmh: Int = 112,
    val traffic: List<TrafficVehicle> = emptyList(),
    val coins: List<TrackCoin> = emptyList(),
    val isGameOver: Boolean = false,
    val collisionFlashAlpha: Float = 0f
)

class RacingEngine(
    private val random: Random = Random.Default
) {
    private var nextId = 1
    private var spawnTimer = 0.25f
    private var coinTimer = 0.6f

    var state: RacingSessionState = RacingSessionState()
        private set

    fun reset() {
        nextId = 1
        spawnTimer = 0.25f
        coinTimer = 0.6f
        state = RacingSessionState()
    }

    fun step(
        deltaSeconds: Float,
        steer: SteerInput,
        topSpeedBonus: Float = 1f,
        handlingBonus: Float = 1f
    ): RacingSessionState {
        if (state.isGameOver) return state

        val dt = deltaSeconds.coerceIn(0f, 0.05f)
        if (dt <= 0f) return state

        val difficultyBoost = (state.distanceMeters / 1200f).coerceIn(0f, 0.75f)
        val baseScrollSpeed = (0.58f + difficultyBoost * 0.45f) * topSpeedBonus
        val currentKmh = (112 + (difficultyBoost * 115) * topSpeedBonus).toInt()

        val targetSteer = when (steer) {
            SteerInput.LEFT -> -1f
            SteerInput.RIGHT -> 1f
            SteerInput.NONE -> 0f
        }
        val lerpFactor = (dt * 10f).coerceAtMost(1f)
        val nextSmoothSteer = state.smoothSteer + (targetSteer - state.smoothSteer) * lerpFactor

        val steerSpeed = 0.94f * handlingBonus
        val dx = when (steer) {
            SteerInput.LEFT -> -steerSpeed * dt
            SteerInput.RIGHT -> steerSpeed * dt
            SteerInput.NONE -> 0f
        }
        val nextPlayerX = (state.playerXNorm + dx).coerceIn(MIN_PLAYER_X, MAX_PLAYER_X)

        val nextRoadOffset = (state.roadOffsetNorm + baseScrollSpeed * dt) % 1f
        val nextElapsed = state.elapsedSeconds + dt
        val distanceGain = dt * (currentKmh / 3.6f) * 0.45f
        val nextDistance = state.distanceMeters + distanceGain

        val updatedTraffic = state.traffic
            .map { car ->
                car.copy(yNorm = car.yNorm + (baseScrollSpeed - car.speedNormPerSec) * dt)
            }
            .filter { it.yNorm <= 1.18f }
            .toMutableList()

        spawnTimer -= dt
        if (spawnTimer <= 0f) {
            val spawnInterval = (1.12f - difficultyBoost * 0.42f).coerceAtLeast(0.55f)
            spawnTimer = spawnInterval + random.nextFloat() * 0.35f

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
                        speedNormPerSec = 0.16f + random.nextFloat() * 0.14f,
                        styleIndex = random.nextInt(4)
                    )
                )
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

        val totalCoins = state.coinsCollected + coinsGained
        val finalScore = (nextDistance * 2.5f).toInt() + totalCoins * 50

        state = state.copy(
            playerXNorm = nextPlayerX,
            smoothSteer = nextSmoothSteer,
            roadOffsetNorm = nextRoadOffset,
            elapsedSeconds = nextElapsed,
            distanceMeters = nextDistance,
            score = finalScore,
            coinsCollected = totalCoins,
            speedKmh = if (crashed) 0 else currentKmh,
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

        fun laneCenter(lane: Int): Float = when (lane) {
            0 -> 1f / 6f
            1 -> 0.5f
            else -> 5f / 6f
        }
    }
}
