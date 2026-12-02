package com.example

import android.content.SharedPreferences
import com.example.data.GameStorageRepository
import com.example.game.RacingEngine
import com.example.game.SpeedConfig
import com.example.game.SteerInput
import com.example.model.CameraMode
import com.example.model.CarBodyStyle
import com.example.model.CarCatalog
import com.example.model.ControlScheme
import com.example.model.GameSettings
import com.example.model.GameUiState
import com.example.model.GraphicsQuality
import com.example.model.MapCatalog
import com.example.model.RaceCar
import com.example.model.RacingStateActions
import com.example.model.SceneryTheme
import androidx.compose.ui.graphics.Color
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun mapCatalogHasSevenDistinctMapsAndDefaultUnlocked() {
        assertEquals(7, MapCatalog.maps.size)
        val expectedNames = listOf(
            "City Highway",
            "Desert Highway",
            "Mountain Road",
            "Forest Road",
            "Coastal Highway",
            "Snow Road",
            "Night Highway"
        )
        assertEquals(expectedNames, MapCatalog.maps.map { it.name })
        assertEquals(7, MapCatalog.maps.map { it.sceneryTheme }.distinct().size)
        assertTrue(MapCatalog.getById("city_highway").defaultUnlocked)
        assertTrue(MapCatalog.getById("night_highway").isNight)
    }

    @Test
    fun carCatalogHasFifteenDistinctCarsWithFiveValidStatsAndThreeStarterUnlocks() {
        assertEquals(15, CarCatalog.cars.size)
        assertEquals(15, CarCatalog.cars.map { it.id }.distinct().size)
        assertEquals(15, CarCatalog.cars.map { it.name }.distinct().size)

        val starterCars = CarCatalog.cars.filter { it.defaultUnlocked }
        assertTrue("Expected at least 3 starter unlocked cars", starterCars.size >= 3)

        CarCatalog.cars.forEach { car ->
            assertTrue(car.topSpeedStat in 0f..1f)
            assertTrue(car.accelerationStat in 0f..1f)
            assertTrue(car.brakingStat in 0f..1f)
            assertTrue(car.handlingStat in 0f..1f)
            assertTrue(car.nitroStat in 0f..1f)
            if (!car.defaultUnlocked) {
                assertTrue("Locked car ${car.id} should have positive price", car.unlockCost > 0)
            }
        }
    }

    @Test
    fun initialUiStateHasExpectedDefaults() {
        val state = GameUiState()
        assertEquals(0, state.bestScore)
        assertEquals(0, state.coins)
        assertEquals("taju_redline", state.selectedCarId)
        assertEquals("city_highway", state.selectedMapId)
        assertTrue(state.unlockedCarIds.containsAll(listOf("taju_redline", "taju_stealth", "taju_ranger_suv")))
        assertTrue("city_highway" in state.unlockedMapIds)
        assertEquals(ControlScheme.TOUCH_LANES, state.settings.controlScheme)
        assertTrue(state.settings.soundEnabled)
        assertEquals(CameraMode.CHASE, state.cameraMode)
    }

    @Test
    fun mapUnlockAndSelectionPreventsDuplicatePurchaseAndNegativeCoins() {
        val desertCost = MapCatalog.getById("desert_highway").unlockCost
        val poorState = GameUiState(coins = desertCost - 10)
        val afterPoorPurchase = RacingStateActions.purchaseMap(poorState, "desert_highway")
        assertEquals(desertCost - 10, afterPoorPurchase.coins)
        assertFalse("desert_highway" in afterPoorPurchase.unlockedMapIds)
        assertEquals("city_highway", afterPoorPurchase.selectedMapId)

        val cannotSelectLocked = RacingStateActions.selectMap(poorState, "desert_highway")
        assertEquals("city_highway", cannotSelectLocked.selectedMapId)

        val richState = GameUiState(coins = desertCost + 100)
        val purchased = RacingStateActions.purchaseMap(richState, "desert_highway")
        assertEquals(100, purchased.coins)
        assertTrue("desert_highway" in purchased.unlockedMapIds)
        assertEquals("desert_highway", purchased.selectedMapId)

        // Duplicate purchase must not deduct coins again
        val duplicateAttempt = RacingStateActions.purchaseMap(purchased, "desert_highway")
        assertEquals(100, duplicateAttempt.coins)
        assertEquals("desert_highway", duplicateAttempt.selectedMapId)

        val backToCity = RacingStateActions.selectMap(duplicateAttempt, "city_highway")
        assertEquals("city_highway", backToCity.selectedMapId)
    }

    @Test
    fun carPurchaseAndSelectionPreventsDuplicatePurchaseAndNegativeCoins() {
        val targetCar = CarCatalog.getById("taju_cobalt_rs")
        val poorState = GameUiState(coins = targetCar.unlockCost - 1)
        val failedBuy = RacingStateActions.purchaseCar(poorState, targetCar.id)
        assertEquals(targetCar.unlockCost - 1, failedBuy.coins)
        assertFalse(targetCar.id in failedBuy.unlockedCarIds)

        val cannotSelectLocked = RacingStateActions.selectCar(poorState, targetCar.id)
        assertEquals("taju_redline", cannotSelectLocked.selectedCarId)

        val richState = GameUiState(coins = targetCar.unlockCost + 250)
        val bought = RacingStateActions.purchaseCar(richState, targetCar.id)
        assertEquals(250, bought.coins)
        assertTrue(targetCar.id in bought.unlockedCarIds)
        assertEquals(targetCar.id, bought.selectedCarId)

        val duplicateBuy = RacingStateActions.purchaseCar(bought, targetCar.id)
        assertEquals(250, duplicateBuy.coins)
        assertEquals(targetCar.id, duplicateBuy.selectedCarId)
    }

    @Test
    fun storageRepositoryPersistsCoinsUnlocksSelectionsAndSettings() {
        val prefs = InMemorySharedPreferences()
        val repo = GameStorageRepository(prefs)

        repo.saveBestScore(4200)
        repo.saveCoins(1850)
        repo.saveUnlockedCars(setOf("taju_redline", "taju_stealth", "taju_ranger_suv", "taju_apex"))
        repo.saveSelectedCar("taju_apex")
        repo.saveUnlockedMaps(setOf("city_highway", "desert_highway", "night_highway"))
        repo.saveSelectedMap("night_highway")
        repo.saveSettings(
            GameSettings(
                soundEnabled = false,
                musicEnabled = false,
                vibrationEnabled = true,
                controlScheme = ControlScheme.TILT_STEER,
                graphicsQuality = GraphicsQuality.MEDIUM
            )
        )

        val reloadedRepo = GameStorageRepository(prefs)
        val loaded = reloadedRepo.loadState()
        assertEquals(4200, loaded.bestScore)
        assertEquals(1850, loaded.coins)
        assertEquals("taju_apex", loaded.selectedCarId)
        assertTrue("taju_apex" in loaded.unlockedCarIds)
        assertEquals("night_highway", loaded.selectedMapId)
        assertTrue("night_highway" in loaded.unlockedMapIds)
        assertFalse(loaded.settings.soundEnabled)
        assertFalse(loaded.settings.musicEnabled)
        assertEquals(ControlScheme.TILT_STEER, loaded.settings.controlScheme)
        assertEquals(GraphicsQuality.MEDIUM, loaded.settings.graphicsQuality)

        reloadedRepo.resetProgress()
        val resetState = reloadedRepo.loadState()
        assertEquals(0, resetState.bestScore)
        assertEquals(0, resetState.coins)
        assertEquals("taju_redline", resetState.selectedCarId)
        assertEquals("city_highway", resetState.selectedMapId)
        assertEquals(setOf("city_highway"), resetState.unlockedMapIds)
    }

    @Test
    fun vehiclePerformanceStatsAffectSpeedAccelerationBrakingHandlingAndNitro() {
        val lowStatCar = RaceCar(
            id = "test_low",
            name = "Low Spec",
            category = "SUV",
            bodyStyle = CarBodyStyle.PERFORMANCE_SUV,
            topSpeedStat = 0.25f,
            accelerationStat = 0.25f,
            brakingStat = 0.25f,
            handlingStat = 0.25f,
            nitroStat = 0.25f,
            unlockCost = 0,
            defaultUnlocked = true,
            primaryColor = Color.Gray,
            secondaryColor = Color.Black,
            stripeColor = Color.White
        )
        val highStatCar = lowStatCar.copy(
            id = "test_high",
            name = "High Spec",
            topSpeedStat = 0.98f,
            accelerationStat = 0.98f,
            brakingStat = 0.98f,
            handlingStat = 0.98f,
            nitroStat = 0.98f
        )

        // Acceleration & Top Speed comparison
        val lowEngine = RacingEngine(Random(17))
        val highEngine = RacingEngine(Random(17))
        lowEngine.step(0.04f, SteerInput.LEFT, lowStatCar, accelerate = true)
        highEngine.step(0.04f, SteerInput.LEFT, highStatCar, accelerate = true)
        assertTrue("Higher accelerationStat should accelerate faster", highEngine.state.speedFloatKmh > lowEngine.state.speedFloatKmh)
        assertTrue("Higher handlingStat should steer faster", highEngine.state.playerXNorm < lowEngine.state.playerXNorm)

        repeat(150) {
            lowEngine.step(0.04f, safeSteerAwayFromTraffic(lowEngine), lowStatCar, accelerate = true)
            highEngine.step(0.04f, safeSteerAwayFromTraffic(highEngine), highStatCar, accelerate = true)
        }
        assertTrue("Higher topSpeedStat should reach higher top speed", highEngine.state.speedFloatKmh > lowEngine.state.speedFloatKmh)

        // Braking & Nitro drain comparison from matching speed
        val lowBrake = RacingEngine(Random(33))
        val highBrake = RacingEngine(Random(33))
        repeat(40) {
            lowBrake.step(0.04f, SteerInput.NONE, lowStatCar, accelerate = true)
            highBrake.step(0.04f, SteerInput.NONE, lowStatCar, accelerate = true)
        }
        repeat(6) {
            lowBrake.step(0.04f, SteerInput.NONE, lowStatCar, brake = true)
            highBrake.step(0.04f, SteerInput.NONE, highStatCar, brake = true)
        }
        assertTrue("Higher brakingStat should slow down faster", highBrake.state.speedFloatKmh < lowBrake.state.speedFloatKmh)

        val lowNitro = RacingEngine(Random(55))
        val highNitro = RacingEngine(Random(55))
        repeat(10) {
            lowNitro.step(0.04f, SteerInput.NONE, lowStatCar, accelerate = true, nitro = true)
            highNitro.step(0.04f, SteerInput.NONE, highStatCar, accelerate = true, nitro = true)
        }
        assertTrue("Higher nitroStat should preserve more nitro energy", highNitro.state.nitroEnergy > lowNitro.state.nitroEnergy)
    }

    private fun safeSteerAwayFromTraffic(engine: RacingEngine): SteerInput {
        val s = engine.state
        val safestLane = (0 until RacingEngine.LANE_COUNT).maxByOrNull { lane ->
            val lx = RacingEngine.laneCenter(lane)
            val nearestDanger = s.traffic
                .filter { kotlin.math.abs(it.xNorm - lx) < 0.18f && it.yNorm <= RacingEngine.PLAYER_Y_NORM + 0.06f }
                .maxOfOrNull { it.yNorm }
            val clearanceScore = if (nearestDanger == null) 10f else (RacingEngine.PLAYER_Y_NORM - nearestDanger)
            val directionBias = if (RacingEngine.isOncomingLane(lane)) 0f else 0.15f
            clearanceScore + directionBias
        } ?: 2
        val targetX = RacingEngine.laneCenter(safestLane)
        return when {
            s.playerXNorm < targetX - 0.025f -> SteerInput.RIGHT
            s.playerXNorm > targetX + 0.025f -> SteerInput.LEFT
            else -> SteerInput.NONE
        }
    }

    @Test
    fun raceBeginsAtLowSpeedAndAcceleratesSmoothlyWhenHeld() {
        val config = SpeedConfig(startSpeedKmh = 50f, minSpeedKmh = 25f, baseMaxSpeedKmh = 215f)
        val engine = RacingEngine(Random(42), config)

        assertEquals(50, engine.state.speedKmh)

        val firstTick = engine.step(deltaSeconds = 0.04f, steer = SteerInput.NONE, accelerate = true)
        assertTrue("Expected smooth incremental acceleration, not instant max jump", firstTick.speedFloatKmh > 50f && firstTick.speedFloatKmh < 65f)
        assertTrue(firstTick.isAccelerating)
        assertFalse(firstTick.isBraking)

        repeat(120) {
            engine.step(deltaSeconds = 0.04f, steer = safeSteerAwayFromTraffic(engine), accelerate = true)
        }
        assertFalse(engine.state.isGameOver)
        assertTrue("Speed should rise significantly when holding accelerator", engine.state.speedFloatKmh > 180f)
        assertTrue("Speed must not exceed normal max without nitro", engine.state.speedFloatKmh <= config.baseMaxSpeedKmh + 0.01f)
    }

    @Test
    fun releasingAcceleratorCoastsDownAndBrakeReducesSpeedFasterWithoutNegativeValues() {
        val config = SpeedConfig(startSpeedKmh = 50f, minSpeedKmh = 25f)
        val coastEngine = RacingEngine(Random(11), config)
        val brakeEngine = RacingEngine(Random(11), config)

        repeat(60) {
            val steer = safeSteerAwayFromTraffic(coastEngine)
            coastEngine.step(deltaSeconds = 0.04f, steer = steer, accelerate = true)
            brakeEngine.step(deltaSeconds = 0.04f, steer = steer, accelerate = true)
        }
        val peakSpeed = coastEngine.state.speedFloatKmh
        assertTrue("Expected peakSpeed > 120f, got $peakSpeed", peakSpeed > 120f)

        repeat(12) {
            coastEngine.step(deltaSeconds = 0.04f, steer = SteerInput.NONE, accelerate = false, brake = false)
            brakeEngine.step(deltaSeconds = 0.04f, steer = SteerInput.NONE, accelerate = false, brake = true)
        }

        assertTrue("Coasting should gradually reduce speed", coastEngine.state.speedFloatKmh < peakSpeed)
        assertTrue("Braking must reduce speed faster than coasting", brakeEngine.state.speedFloatKmh < coastEngine.state.speedFloatKmh)
        assertTrue(brakeEngine.state.isBraking)

        repeat(80) {
            brakeEngine.step(deltaSeconds = 0.04f, steer = SteerInput.NONE, brake = true)
        }
        assertEquals(config.minSpeedKmh, brakeEngine.state.speedFloatKmh, 0.001f)
        assertTrue(brakeEngine.state.speedKmh >= 0)
    }

    @Test
    fun holdingAcceleratorAndBrakeSimultaneouslyPrioritizesBrakeWithoutContradiction() {
        val engine = RacingEngine(Random(5))
        repeat(40) {
            engine.step(deltaSeconds = 0.04f, steer = safeSteerAwayFromTraffic(engine), accelerate = true)
        }
        val speedBefore = engine.state.speedFloatKmh

        val afterBoth = engine.step(
            deltaSeconds = 0.04f,
            steer = SteerInput.NONE,
            accelerate = true,
            brake = true,
            nitro = true
        )

        assertTrue("Brake must reduce speed even if accelerator/nitro are held", afterBoth.speedFloatKmh < speedBefore)
        assertTrue(afterBoth.isBraking)
        assertFalse(afterBoth.isAccelerating)
        assertFalse(afterBoth.isNitroActive)
    }

    @Test
    fun nitroIncreasesSpeedBeyondNormalMaxWithinSafeCapAndDrainsMeter() {
        val config = SpeedConfig(baseMaxSpeedKmh = 215f, nitroBonusKmh = 40f, maxSafeSpeedKmh = 260f)
        val engine = RacingEngine(Random(8), config)

        repeat(120) {
            engine.step(deltaSeconds = 0.04f, steer = safeSteerAwayFromTraffic(engine), accelerate = true)
        }
        assertFalse(engine.state.isGameOver)
        val initialNitro = engine.state.nitroEnergy
        assertTrue(initialNitro > 0.8f)

        repeat(25) {
            engine.step(deltaSeconds = 0.04f, steer = safeSteerAwayFromTraffic(engine), accelerate = true, nitro = true)
        }
        assertFalse(engine.state.isGameOver)
        assertTrue("Nitro should push speed above baseMaxSpeedKmh, got ${engine.state.speedFloatKmh}", engine.state.speedFloatKmh > config.baseMaxSpeedKmh)
        assertTrue("Nitro must respect maxSafeSpeedKmh", engine.state.speedFloatKmh <= config.maxSafeSpeedKmh + 0.01f)
        assertTrue("Nitro meter should drain while boosting", engine.state.nitroEnergy < initialNitro)
    }

    @Test
    fun engineAdvancesRoadScrollDistanceAndScoreOnTick() {
        val engine = RacingEngine(Random(42))
        val initial = engine.state

        repeat(5) {
            engine.step(deltaSeconds = 0.04f, steer = SteerInput.NONE, accelerate = true)
        }
        val next = engine.state
        assertTrue(next.roadOffsetNorm > initial.roadOffsetNorm)
        assertTrue(next.distanceMeters > 0f)
        assertTrue(next.score > 0)
        assertTrue(next.elapsedSeconds > 0f)
        assertFalse(next.isGameOver)
    }

    @Test
    fun engineInterpolatesSmoothSteerTiltAndClampsBounds() {
        val engine = RacingEngine(Random(7))
        repeat(25) {
            engine.step(deltaSeconds = 0.03f, steer = SteerInput.LEFT, accelerate = false)
        }
        assertFalse(engine.state.isGameOver)
        assertEquals(RacingEngine.MIN_PLAYER_X, engine.state.playerXNorm, 0.001f)
        assertTrue("Expected negative smoothSteer tilt on left turn", engine.state.smoothSteer < -0.5f)

        engine.reset()
        repeat(20) {
            engine.step(deltaSeconds = 0.03f, steer = SteerInput.RIGHT, accelerate = false)
        }
        assertFalse(engine.state.isGameOver)
        assertEquals(RacingEngine.MAX_PLAYER_X, engine.state.playerXNorm, 0.001f)
        assertTrue("Expected positive smoothSteer tilt on right turn", engine.state.smoothSteer > 0.5f)
    }

    @Test
    fun engineSpawnsTrafficAndDetectsCollisionThenResets() {
        val engine = RacingEngine(Random(123))
        var collided = false
        for (i in 0 until 400) {
            val state = engine.step(deltaSeconds = 0.04f, steer = SteerInput.NONE, accelerate = true)
            if (state.isGameOver) {
                collided = true
                break
            }
        }
        assertTrue("Expected traffic collision when staying in center lane", collided)

        engine.reset()
        assertFalse(engine.state.isGameOver)
        assertEquals(0, engine.state.score)
        assertEquals(50, engine.state.speedKmh)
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
            val next = engine.step(deltaSeconds = 0.03f, steer = steer, accelerate = true)
            if (next.coinsCollected > 0) {
                sawCoinCollected = true
                val expectedScore = (next.distanceMeters * 2.5f).toInt() + next.coinsCollected * 50 + next.nearMissBonusScore
                assertEquals(expectedScore, next.score)
                break
            }
        }
        assertTrue("Expected at least one coin to be collected", sawCoinCollected)
    }

    @Test
    fun fourLaneHighwayStartsPlayerOnRightSideAndDefinesFourDistinctLanes() {
        val engine = RacingEngine(Random(7))
        assertEquals(4, RacingEngine.LANE_COUNT)
        assertEquals(0.125f, RacingEngine.laneCenter(0), 0.0001f)
        assertEquals(0.375f, RacingEngine.laneCenter(1), 0.0001f)
        assertEquals(0.625f, RacingEngine.laneCenter(2), 0.0001f)
        assertEquals(0.875f, RacingEngine.laneCenter(3), 0.0001f)
        assertEquals(0.625f, engine.state.playerXNorm, 0.0001f)
        assertTrue(RacingEngine.isOncomingLane(0))
        assertTrue(RacingEngine.isOncomingLane(1))
        assertFalse(RacingEngine.isOncomingLane(2))
        assertFalse(RacingEngine.isOncomingLane(3))
    }

    @Test
    fun twoWayTrafficSpawnsInBothDirectionsMaintainsLanesAndLeavesOvertakingPath() {
        val engine = RacingEngine(Random(2026))
        var sawOncoming = false
        var sawSameDirection = false
        var sawNearMiss = false

        repeat(450) {
            val state = engine.step(
                deltaSeconds = 0.04f,
                steer = safeSteerAwayFromTraffic(engine),
                accelerate = true
            )
            if (state.isGameOver) {
                engine.reset()
                return@repeat
            }

            // Guarantee all 4 lanes never become simultaneously blocked in spawn band
            val topBlockedLanes = state.traffic
                .filter { it.yNorm < RacingEngine.TOP_SPAWN_CLEARANCE_Y }
                .map { it.lane }
                .distinct()
            assertTrue("Expected at least one open lane for overtaking", topBlockedLanes.size < RacingEngine.LANE_COUNT)

            for (car in state.traffic) {
                // Vehicles stay strictly in their assigned lane without crossing center divider
                assertEquals(RacingEngine.laneCenter(car.lane), car.xNorm, 0.0001f)
                if (RacingEngine.isOncomingLane(car.lane)) {
                    assertTrue(car.isOncoming)
                    assertTrue("Oncoming vehicle speedNorm must be negative", car.speedNormPerSec < 0f)
                    sawOncoming = true
                } else {
                    assertFalse(car.isOncoming)
                    assertTrue("Same-direction vehicle speedNorm must be positive", car.speedNormPerSec > 0f)
                    sawSameDirection = true
                }
            }

            // Verify vehicles in the same lane do not overlap
            for (lane in 0 until RacingEngine.LANE_COUNT) {
                val laneCars = state.traffic.filter { it.lane == lane }.sortedBy { it.yNorm }
                for (i in 0 until laneCars.size - 1) {
                    val gap = laneCars[i + 1].yNorm - laneCars[i].yNorm
                    assertTrue("Same-lane spacing too small ($gap) in lane $lane", gap >= RacingEngine.MIN_SAME_LANE_GAP - 0.01f)
                }
            }

            if (state.nearMissCount > 0) {
                sawNearMiss = true
                val expectedScore = (state.distanceMeters * 2.5f).toInt() + state.coinsCollected * 50 + state.nearMissBonusScore
                assertEquals(expectedScore, state.score)
                assertTrue(state.nearMissBonusScore >= RacingEngine.NEAR_MISS_BONUS_SAME_DIR)
            }
        }

        assertTrue("Expected opposite-direction traffic in lanes 0..1", sawOncoming)
        assertTrue("Expected player-direction traffic in lanes 2..3", sawSameDirection)
        assertTrue("Expected near-miss overtake bonus during 4-lane pass", sawNearMiss)
    }

    @Test
    fun cameraModesCycleInExpectedOrder() {
        val modes = CameraMode.entries
        assertEquals(listOf(CameraMode.CHASE, CameraMode.HOOD, CameraMode.COCKPIT), modes)
    }

    private class InMemorySharedPreferences : SharedPreferences {
        private val data = mutableMapOf<String, Any?>()

        override fun getAll(): MutableMap<String, *> = data.toMutableMap()
        override fun getString(key: String?, defValue: String?): String? = data[key] as? String ?: defValue
        override fun getStringSet(key: String?, defValues: MutableSet<String>?): MutableSet<String>? {
            @Suppress("UNCHECKED_CAST")
            val stored = data[key] as? Set<String> ?: return defValues
            return HashSet(stored)
        }
        override fun getInt(key: String?, defValue: Int): Int = data[key] as? Int ?: defValue
        override fun getLong(key: String?, defValue: Long): Long = data[key] as? Long ?: defValue
        override fun getFloat(key: String?, defValue: Float): Float = data[key] as? Float ?: defValue
        override fun getBoolean(key: String?, defValue: Boolean): Boolean = data[key] as? Boolean ?: defValue
        override fun contains(key: String?): Boolean = data.containsKey(key)

        override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor {
            private val pending = mutableMapOf<String, Any?>()
            private var clearAll = false

            override fun putString(key: String?, value: String?) = apply { if (key != null) pending[key] = value }
            override fun putStringSet(key: String?, values: MutableSet<String>?) = apply {
                if (key != null) pending[key] = values?.let { HashSet(it) }
            }
            override fun putInt(key: String?, value: Int) = apply { if (key != null) pending[key] = value }
            override fun putLong(key: String?, value: Long) = apply { if (key != null) pending[key] = value }
            override fun putFloat(key: String?, value: Float) = apply { if (key != null) pending[key] = value }
            override fun putBoolean(key: String?, value: Boolean) = apply { if (key != null) pending[key] = value }
            override fun remove(key: String?) = apply { if (key != null) pending[key] = null }
            override fun clear() = apply { clearAll = true }

            override fun commit(): Boolean {
                apply()
                return true
            }

            override fun apply() {
                if (clearAll) data.clear()
                pending.forEach { (k, v) ->
                    if (v == null) data.remove(k) else data[k] = v
                }
            }
        }

        override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
        override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) = Unit
    }
}
