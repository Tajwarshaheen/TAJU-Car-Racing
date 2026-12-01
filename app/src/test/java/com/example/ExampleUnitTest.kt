package com.example

import com.example.game.RacingEngine
import com.example.game.SteerInput
import com.example.model.CarCatalog
import com.example.model.ControlScheme
import com.example.model.GameUiState
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun catalogHasExpectedCarsAndDefaults() {
        assertEquals(3, CarCatalog.cars.size)
        val defaultCar = CarCatalog.getById("taju_redline")
        assertEquals("TAJU GT-R Redline", defaultCar.name)
        assertTrue(defaultCar.defaultUnlocked)
    }

    @Test
    fun initialUiStateHasZeroScoreAndValidSettings() {
        val state = GameUiState()
        assertEquals(0, state.bestScore)
        assertEquals(0, state.coins)
        assertEquals("taju_redline", state.selectedCarId)
        assertEquals(ControlScheme.TOUCH_LANES, state.settings.controlScheme)
        assertTrue(state.settings.soundEnabled)
    }

    @Test
    fun engineAdvancesRoadScrollDistanceAndScoreOnTick() {
        val engine = RacingEngine(Random(42))
        val initial = engine.state

        val next = engine.step(deltaSeconds = 0.03f, steer = SteerInput.NONE)
        assertTrue(next.roadOffsetNorm > initial.roadOffsetNorm)
        assertTrue(next.distanceMeters > 0f)
        assertTrue(next.score > 0)
        assertTrue(next.elapsedSeconds > 0f)
        assertFalse(next.isGameOver)
    }

    @Test
    fun engineInterpolatesSmoothSteerTiltAndClampsBounds() {
        val engine = RacingEngine(Random(7))
        repeat(40) {
            engine.step(deltaSeconds = 0.03f, steer = SteerInput.LEFT)
        }
        assertEquals(RacingEngine.MIN_PLAYER_X, engine.state.playerXNorm, 0.001f)
        assertTrue("Expected negative smoothSteer tilt on left turn", engine.state.smoothSteer < -0.5f)

        repeat(80) {
            engine.step(deltaSeconds = 0.03f, steer = SteerInput.RIGHT)
        }
        assertEquals(RacingEngine.MAX_PLAYER_X, engine.state.playerXNorm, 0.001f)
        assertTrue("Expected positive smoothSteer tilt on right turn", engine.state.smoothSteer > 0.5f)
    }

    @Test
    fun engineSpawnsTrafficAndDetectsCollisionThenResets() {
        val engine = RacingEngine(Random(123))
        var collided = false
        for (i in 0 until 400) {
            val state = engine.step(deltaSeconds = 0.04f, steer = SteerInput.NONE)
            if (state.isGameOver) {
                collided = true
                break
            }
        }
        assertTrue("Expected traffic collision when staying in center lane", collided)

        engine.reset()
        assertFalse(engine.state.isGameOver)
        assertEquals(0, engine.state.score)
        assertEquals(0f, engine.state.distanceMeters, 0.001f)
        assertEquals(0f, engine.state.smoothSteer, 0.001f)
        assertTrue(engine.state.traffic.isEmpty())
    }

    @Test
    fun engineCollectsCoinsAndAddsCoinScoreBonus() {
        val engine = RacingEngine(Random(99))
        var sawCoinCollected = false
        for (i in 0 until 400) {
            val current = engine.state
            if (current.isGameOver) {
                engine.reset()
                continue
            }
            val targetCoin = current.coins.firstOrNull()
            val dangerAhead = current.traffic.any {
                kotlin.math.abs(it.xNorm - current.playerXNorm) < 0.2f && it.yNorm in 0.45f..0.78f
            }
            val steer = when {
                dangerAhead && current.playerXNorm < 0.5f -> SteerInput.RIGHT
                dangerAhead -> SteerInput.LEFT
                targetCoin != null && targetCoin.xNorm < current.playerXNorm - 0.04f -> SteerInput.LEFT
                targetCoin != null && targetCoin.xNorm > current.playerXNorm + 0.04f -> SteerInput.RIGHT
                else -> SteerInput.NONE
            }
            val next = engine.step(deltaSeconds = 0.03f, steer = steer)
            if (next.coinsCollected > 0) {
                sawCoinCollected = true
                val expectedScore = (next.distanceMeters * 2.5f).toInt() + next.coinsCollected * 50
                assertEquals(expectedScore, next.score)
                break
            }
        }
        assertTrue("Expected at least one coin to be collected", sawCoinCollected)
    }
}
