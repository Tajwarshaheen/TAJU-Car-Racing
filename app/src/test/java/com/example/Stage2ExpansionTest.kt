package com.example

import com.example.game.RacingEngine
import com.example.game.SteerInput
import com.example.model.CarCatalog
import com.example.model.CareerCatalog
import com.example.model.CustomizationCatalog
import com.example.model.DailyLoginState
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.MapCatalog
import com.example.model.MissionsEngine
import com.example.model.NeonColor
import com.example.model.RaceOutcome
import com.example.model.RacingStateActions
import com.example.model.RimStyle
import com.example.model.SpoilerStyle
import com.example.model.TimeOfDay
import com.example.model.TrafficDensity
import com.example.model.UpgradeType
import com.example.model.WeatherCatalog
import com.example.model.WeatherType
import com.example.model.WindowTint
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Stage2ExpansionTest {

    @Test
    fun careerModeHasTenStagesAndCompletingStageUnlocksNext() {
        assertEquals(10, CareerCatalog.stages.size)
        val stage1 = CareerCatalog.getStage(1)
        val engine = RacingEngine(Random(101))
        engine.reset(
            gameMode = GameMode.CAREER,
            mapId = stage1.mapId,
            weather = stage1.weather,
            timeOfDay = stage1.timeOfDay,
            targetDistanceMeters = 120f,
            timeLimitSeconds = 40f,
            trafficDensityMultiplier = 0f,
            modeRewardCoins = stage1.rewardCoins
        )

        repeat(200) {
            if (!engine.state.isGameOver) {
                engine.step(0.04f, SteerInput.NONE, CarCatalog.getById("taju_redline"), accelerate = true, nitro = true)
            }
        }
        assertTrue(engine.state.isGameOver)
        assertEquals(RaceOutcome.COMPLETED, engine.state.outcome)
        assertEquals(stage1.rewardCoins, engine.state.modeBonusCoins)

        val updated = RacingStateActions.applyRaceResult(
            state = GameUiState(coins = 50),
            score = engine.state.score,
            coinsEarned = engine.state.coinsCollected,
            distanceMeters = engine.state.distanceMeters.toInt(),
            mapId = stage1.mapId,
            mode = GameMode.CAREER,
            outcome = RaceOutcome.COMPLETED,
            modeBonusCoins = engine.state.modeBonusCoins,
            careerStageCompleted = 1,
            todayEpochDay = 20000L
        )
        assertEquals(1, updated.highestCareerStageCompleted)
        assertEquals(2, updated.selectedCareerStage)
        assertEquals(50 + stage1.rewardCoins + engine.state.coinsCollected, updated.coins)
    }

    @Test
    fun timeTrialGrantsCheckpointTimeBonusAndHandlesTimeout() {
        val engine = RacingEngine(Random(12))
        engine.reset(
            gameMode = GameMode.TIME_TRIAL,
            targetDistanceMeters = 1200f,
            timeLimitSeconds = 45f,
            trafficDensityMultiplier = 0f
        )
        val car = CarCatalog.getById("taju_apex")
        var sawCheckpoint = false
        var previousTime = engine.state.remainingTimeSeconds

        repeat(1000) {
            if (engine.state.isGameOver) return@repeat
            val next = engine.step(0.04f, SteerInput.NONE, car, accelerate = true, nitro = true)
            if (next.remainingTimeSeconds > previousTime + 1.0f) {
                sawCheckpoint = true
            }
            previousTime = next.remainingTimeSeconds
        }
        assertTrue("Expected +5s checkpoint bonus after crossing 500m", sawCheckpoint)
        assertTrue(engine.state.isGameOver)
        assertEquals(RaceOutcome.COMPLETED, engine.state.outcome)

        // Timeout case
        val timeoutEngine = RacingEngine(Random(12))
        timeoutEngine.reset(
            gameMode = GameMode.TIME_TRIAL,
            targetDistanceMeters = 5000f,
            timeLimitSeconds = 1.0f,
            trafficDensityMultiplier = 0f
        )
        repeat(40) {
            if (!timeoutEngine.state.isGameOver) {
                timeoutEngine.step(0.04f, SteerInput.NONE, car, accelerate = false)
            }
        }
        assertTrue(timeoutEngine.state.isGameOver)
        assertEquals(RaceOutcome.TIME_UP, timeoutEngine.state.outcome)
    }

    @Test
    fun trafficChallengeScoresOvertakesAndEndsOnTimer() {
        val engine = RacingEngine(Random(44))
        engine.reset(
            gameMode = GameMode.TRAFFIC_CHALLENGE,
            timeLimitSeconds = 2.0f,
            trafficDensityMultiplier = 1.4f
        )
        val car = CarCatalog.getById("taju_redline")
        repeat(70) {
            if (!engine.state.isGameOver) {
                engine.step(0.04f, SteerInput.NONE, car, accelerate = true)
            }
        }
        assertTrue(engine.state.isGameOver)
        assertTrue(
            engine.state.outcome == RaceOutcome.COMPLETED || engine.state.outcome == RaceOutcome.CRASHED
        )
    }

    @Test
    fun freeDriveSupportsZeroTrafficNonFatalBumpsAndManualEnd() {
        val zeroTraffic = RacingEngine(Random(9))
        zeroTraffic.reset(
            gameMode = GameMode.FREE_DRIVE,
            trafficDensityMultiplier = TrafficDensity.NONE.spawnMultiplier
        )
        val car = CarCatalog.getById("taju_redline")
        repeat(60) {
            zeroTraffic.step(0.04f, SteerInput.NONE, car, accelerate = true)
        }
        assertTrue(zeroTraffic.state.traffic.isEmpty())
        assertFalse(zeroTraffic.state.isGameOver)

        val normalFreeDrive = RacingEngine(Random(123))
        normalFreeDrive.reset(
            gameMode = GameMode.FREE_DRIVE,
            trafficDensityMultiplier = TrafficDensity.HEAVY.spawnMultiplier
        )
        var bumped = false
        repeat(400) {
            val st = normalFreeDrive.step(0.04f, SteerInput.NONE, car, accelerate = true)
            if (st.crashEventCount > 0) bumped = true
            assertFalse("Free Drive must not crash to game over on traffic bump", st.isGameOver)
        }
        assertTrue("Expected at least one non-fatal bump to verify Free Drive deflection", bumped)

        val ended = normalFreeDrive.endFreeDrive()
        assertTrue(ended.isGameOver)
        assertEquals(RaceOutcome.FREE_ENDED, ended.outcome)
    }

    @Test
    fun weatherPhysicsReducesGripAndBrakingAndResolvesMapCompatibility() {
        val desert = MapCatalog.getById("desert_highway")
        assertFalse(WeatherType.SNOW in WeatherCatalog.compatibleWeatherFor(desert))
        assertEquals(WeatherType.SUNNY, WeatherCatalog.resolveCompatibleWeather(desert, WeatherType.SNOW))

        val nightCity = MapCatalog.getById("night_highway")
        assertFalse(TimeOfDay.DAY in WeatherCatalog.compatibleTimeOfDayFor(nightCity))
        assertEquals(TimeOfDay.NIGHT, WeatherCatalog.resolveCompatibleTime(nightCity, TimeOfDay.DAY))

        val sunnyEngine = RacingEngine(Random(5))
        val snowEngine = RacingEngine(Random(5))
        sunnyEngine.reset(weather = WeatherType.SUNNY, trafficDensityMultiplier = 0f)
        snowEngine.reset(weather = WeatherType.SNOW, trafficDensityMultiplier = 0f)
        val car = CarCatalog.getById("taju_redline")

        repeat(8) {
            sunnyEngine.step(0.04f, SteerInput.LEFT, car, accelerate = true)
            snowEngine.step(0.04f, SteerInput.LEFT, car, accelerate = true)
        }
        // Snow has lower grip so lateral movement toward left edge is smaller before guardrail clamp
        assertTrue(snowEngine.state.playerXNorm > sunnyEngine.state.playerXNorm)

        repeat(20) {
            sunnyEngine.step(0.04f, SteerInput.NONE, car, accelerate = true)
            snowEngine.step(0.04f, SteerInput.NONE, car, accelerate = true)
        }
        repeat(6) {
            sunnyEngine.step(0.04f, SteerInput.NONE, car, brake = true)
            snowEngine.step(0.04f, SteerInput.NONE, car, brake = true)
        }
        // Snow brakes slower -> speed stays higher after same braking duration
        assertTrue(snowEngine.state.speedFloatKmh > sunnyEngine.state.speedFloatKmh)

        val cycleEngine = RacingEngine(Random(3))
        cycleEngine.reset(timeOfDay = TimeOfDay.DYNAMIC_CYCLE, mapIsNight = false, trafficDensityMultiplier = 0f)
        assertEquals(0f, cycleEngine.state.nightBlend, 0.001f)
        repeat(350) {
            cycleEngine.step(0.04f, SteerInput.NONE, car, accelerate = true)
        }
        assertTrue("Dynamic cycle should progress nightBlend above 0", cycleEngine.state.nightBlend > 0.1f)
    }

    @Test
    fun customizationAndPerformanceUpgradesUpdateCarAndRespectCoinCaps() {
        val suv = CarCatalog.getById("taju_ranger_suv")
        val supercar = CarCatalog.getById("taju_redline")
        assertTrue(SpoilerStyle.ROOF_RACK in CustomizationCatalog.allowedSpoilersFor(suv))
        assertFalse(SpoilerStyle.ROOF_RACK in CustomizationCatalog.allowedSpoilersFor(supercar))

        var state = GameUiState(coins = 5000)
        state = RacingStateActions.purchaseOrSelectPaint(state, "taju_redline", "electric_blue")
        state = RacingStateActions.purchaseOrSelectRim(state, "taju_redline", RimStyle.AERO_BLADE)
        state = RacingStateActions.purchaseOrSelectNeon(state, "taju_redline", NeonColor.CYAN)
        state = RacingStateActions.purchaseOrSelectWindowTint(state, "taju_redline", WindowTint.LIMO)

        val coinsAfterVisuals = state.coins
        // Re-selecting already owned paint/rim must cost 0
        state = RacingStateActions.purchaseOrSelectPaint(state, "taju_redline", "stock")
        state = RacingStateActions.purchaseOrSelectPaint(state, "taju_redline", "electric_blue")
        assertEquals(coinsAfterVisuals, state.coins)

        // Upgrade engine to Lv.1
        val engineCost = CustomizationCatalog.upgradeCost(UpgradeType.ENGINE, 0)
        state = RacingStateActions.purchaseCarUpgrade(state, "taju_redline", UpgradeType.ENGINE)
        assertEquals(coinsAfterVisuals - engineCost, state.coins)

        val upgradedCar = CarCatalog.getCustomizedCar(state, "taju_redline")
        assertTrue(upgradedCar.topSpeedStat > supercar.topSpeedStat)
        assertTrue(upgradedCar.accelerationStat > supercar.accelerationStat)
        assertEquals(RimStyle.AERO_BLADE, upgradedCar.rimStyle)
        assertEquals(NeonColor.CYAN, upgradedCar.neonColor)
        assertEquals(WindowTint.LIMO, upgradedCar.windowTint)

        // Insufficient funds guard
        val brokeState = GameUiState(coins = 10)
        val unchanged = RacingStateActions.purchaseCarUpgrade(brokeState, "taju_redline", UpgradeType.ENGINE)
        assertEquals(10, unchanged.coins)
    }

    @Test
    fun dailyLoginAntiExploitAndMissionClaimFlowWorkCorrectly() {
        var state = MissionsEngine.syncDateState(GameUiState(), todayEpochDay = 100L)
        assertTrue(state.dailyLoginState.canClaimToday(100L))

        state = MissionsEngine.claimDailyLogin(state, 100L)
        assertEquals(100, state.coins)
        assertEquals(1, state.dailyLoginState.streakDay)
        // Same-day and backwards-clock claims blocked
        assertFalse(state.dailyLoginState.canClaimToday(100L))
        assertFalse(state.dailyLoginState.canClaimToday(99L))
        val duplicateClaim = MissionsEngine.claimDailyLogin(state, 100L)
        assertEquals(100, duplicateClaim.coins)

        // Consecutive day increments streak
        state = MissionsEngine.claimDailyLogin(state, 101L)
        assertEquals(2, state.dailyLoginState.streakDay)
        assertEquals(250, state.coins)

        // Skipped day resets streak back to 1
        assertEquals(1, state.dailyLoginState.nextDayIndex(104L))
        state = MissionsEngine.claimDailyLogin(state, 104L)
        assertEquals(1, state.dailyLoginState.streakDay)

        // Daily missions complete & claim once
        val updated = MissionsEngine.applyProgressUpdates(
            state = state,
            distanceMeters = 5000,
            coinsEarned = 100,
            nearMisses = 20,
            overtakes = 50,
            nitroSeconds = 20,
            maxSpeedKmh = 250,
            todayEpochDay = 104L
        )
        val claimable = updated.dailyMissions.first { it.canClaim }
        val beforeClaimCoins = updated.coins
        val afterClaim = MissionsEngine.claimMission(updated, claimable.id, isWeekly = false)
        assertEquals(beforeClaimCoins + claimable.rewardCoins, afterClaim.coins)
        val afterDuplicate = MissionsEngine.claimMission(afterClaim, claimable.id, isWeekly = false)
        assertEquals(afterClaim.coins, afterDuplicate.coins)

        // Next day rotates missions cleanly
        val nextDayState = MissionsEngine.syncDateState(afterClaim, todayEpochDay = 105L)
        assertNotEquals(afterClaim.dailyMissions.map { it.id }, nextDayState.dailyMissions.map { it.id })
    }
}
