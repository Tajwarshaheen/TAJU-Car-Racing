package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.audio.AudioMixCalculator
import com.example.audio.RaceAudioManager
import com.example.data.GameStorageRepository
import com.example.game.RacingEngine
import com.example.game.RacingSessionState
import com.example.game.SteerInput
import com.example.model.AudioMixPreset
import com.example.model.BundledMusicTrack
import com.example.model.CameraMode
import com.example.model.CarCatalog
import com.example.model.CareerCatalog
import com.example.model.ControlLayout
import com.example.model.ControlScheme
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.GameUiState
import com.example.model.GraphicsQuality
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
import kotlin.math.ceil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RacingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameStorageRepository(application.applicationContext)
    private val audioManager = RaceAudioManager(application.applicationContext)

    private val _uiState = MutableStateFlow(repository.loadState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val racingEngine = RacingEngine(
        roadCurvatureStrength = MapCatalog.getById(_uiState.value.selectedMapId).roadCurvatureStrength
    )

    private val _raceSessionState = MutableStateFlow(racingEngine.state)
    val raceSessionState: StateFlow<RacingSessionState> = _raceSessionState.asStateFlow()

    private val _isRacePaused = MutableStateFlow(false)
    val isRacePaused: StateFlow<Boolean> = _isRacePaused.asStateFlow()

    private val _isMusicPreviewPlaying = MutableStateFlow(false)
    val isMusicPreviewPlaying: StateFlow<Boolean> = _isMusicPreviewPlaying.asStateFlow()

    private var raceResultRecorded = false
    private var lastCountdownBeepStep = 3
    private var lastCoinEventCount = 0
    private var lastNearMissEventCount = 0
    private var lastCrashEventCount = 0

    init {
        audioManager.updateSettings(_uiState.value.settings)
    }

    fun startNewRace() {
        val snapshot = _uiState.value
        val mode = snapshot.selectedMode
        val careerStage = if (mode == GameMode.CAREER) {
            CareerCatalog.getStage(snapshot.selectedCareerStage)
        } else {
            null
        }
        val activeMap = if (careerStage != null) {
            MapCatalog.getById(careerStage.mapId)
        } else {
            MapCatalog.getById(snapshot.selectedMapId)
        }
        val raceWeather = careerStage?.weather
            ?: WeatherCatalog.resolveCompatibleWeather(activeMap, snapshot.selectedWeather)
        val raceTime = careerStage?.timeOfDay
            ?: WeatherCatalog.resolveCompatibleTime(activeMap, snapshot.selectedTimeOfDay)

        val targetMeters = when (mode) {
            GameMode.CAREER -> careerStage?.targetDistanceMeters?.toFloat() ?: 1000f
            GameMode.TIME_TRIAL -> 1500f
            else -> 0f
        }
        val timeLimit = when (mode) {
            GameMode.CAREER -> careerStage?.timeLimitSeconds ?: 52f
            GameMode.TIME_TRIAL -> 50f
            GameMode.TRAFFIC_CHALLENGE -> 60f
            else -> 0f
        }
        val trafficMultiplier = when (mode) {
            GameMode.CAREER -> careerStage?.trafficDensityMultiplier ?: 1.0f
            GameMode.TRAFFIC_CHALLENGE -> 1.38f
            GameMode.FREE_DRIVE -> snapshot.freeDriveTraffic.spawnMultiplier
            else -> 1.0f
        }
        val stageReward = careerStage?.rewardCoins ?: 0

        raceResultRecorded = false
        _isRacePaused.value = false
        lastCountdownBeepStep = 3
        lastCoinEventCount = 0
        lastNearMissEventCount = 0
        lastCrashEventCount = 0

        racingEngine.reset(
            newCurvatureStrength = activeMap.roadCurvatureStrength,
            gameMode = mode,
            mapId = activeMap.id,
            weather = raceWeather,
            timeOfDay = raceTime,
            mapIsNight = activeMap.isNight,
            targetDistanceMeters = targetMeters,
            timeLimitSeconds = timeLimit,
            trafficDensityMultiplier = trafficMultiplier,
            modeRewardCoins = stageReward,
            enableCountdown = true
        )
        _raceSessionState.value = racingEngine.state
        audioManager.updateSettings(snapshot.settings)
        audioManager.startRaceAudio()
        if (_isMusicPreviewPlaying.value) {
            audioManager.stopMusicPreview()
            _isMusicPreviewPlaying.value = false
        }
        audioManager.playCountdownBeep(isGo = false)
    }

    fun stepRace(
        deltaSeconds: Float,
        steer: SteerInput,
        accelerate: Boolean,
        brake: Boolean,
        nitro: Boolean
    ) {
        if (_isRacePaused.value || racingEngine.state.isGameOver) return
        val snapshot = _uiState.value
        val activeCar = CarCatalog.getCustomizedCar(snapshot)
        val prevCountdown = racingEngine.state.countdownSecondsRemaining

        val next = racingEngine.step(
            deltaSeconds = deltaSeconds,
            steer = steer,
            car = activeCar,
            accelerate = accelerate,
            brake = brake,
            nitro = nitro,
            steeringSensitivity = snapshot.settings.steeringSensitivity
        )
        _raceSessionState.value = next

        // Countdown audio cues
        if (next.countdownSecondsRemaining > 0f) {
            val step = ceil((next.countdownSecondsRemaining / 0.8f).toDouble()).toInt().coerceIn(1, 3)
            if (step < lastCountdownBeepStep) {
                lastCountdownBeepStep = step
                audioManager.playCountdownBeep(isGo = false)
            }
        } else if (prevCountdown > 0f && next.countdownSecondsRemaining <= 0f) {
            lastCountdownBeepStep = 0
            audioManager.playCountdownBeep(isGo = true)
        }

        // Event SFX & Haptics
        if (next.coinPickupEventCount > lastCoinEventCount) {
            lastCoinEventCount = next.coinPickupEventCount
            audioManager.playCoinPickup()
        }
        if (next.nearMissEventCount > lastNearMissEventCount) {
            lastNearMissEventCount = next.nearMissEventCount
            audioManager.playNearMiss()
        }
        if (next.crashEventCount > lastCrashEventCount) {
            lastCrashEventCount = next.crashEventCount
            audioManager.playCollision()
        }

        audioManager.updateTelemetry(
            rpm = next.rpmNorm,
            speed = next.speedKmh,
            accelerating = next.isAccelerating,
            braking = next.isBraking,
            nitro = next.isNitroActive
        )

        if (next.isGameOver) {
            audioManager.pauseAudio()
            if (next.outcome == RaceOutcome.COMPLETED || next.outcome == RaceOutcome.FREE_ENDED) {
                audioManager.playVictory()
            }
        }
    }

    fun setRacePaused(paused: Boolean) {
        if (!racingEngine.state.isGameOver) {
            _isRacePaused.value = paused
            if (paused) {
                audioManager.pauseAudio()
            } else {
                audioManager.startRaceAudio()
                if (_isMusicPreviewPlaying.value) {
                    audioManager.stopMusicPreview()
                    _isMusicPreviewPlaying.value = false
                }
            }
        } else {
            audioManager.pauseAudio()
        }
    }

    fun pauseRaceAudio() {
        audioManager.pauseAudio()
    }

    fun pauseAllAudioOnBackground() {
        audioManager.pauseAllAudio()
        _isMusicPreviewPlaying.value = false
    }

    fun endFreeDriveCruise() {
        if (racingEngine.state.gameMode != GameMode.FREE_DRIVE) return
        val ended = racingEngine.endFreeDrive()
        _raceSessionState.value = ended
        _isRacePaused.value = false
        audioManager.pauseAudio()
        audioManager.playVictory()
    }

    fun finishCurrentRaceIfNeeded() {
        audioManager.pauseAudio()
        if (raceResultRecorded) return
        val session = racingEngine.state
        if (!session.isGameOver) return
        raceResultRecorded = true
        val completedStage = if (session.gameMode == GameMode.CAREER && session.outcome == RaceOutcome.COMPLETED) {
            _uiState.value.selectedCareerStage
        } else {
            null
        }
        recordRaceResult(
            score = session.score,
            coinsEarned = session.coinsCollected,
            distanceMeters = session.distanceMeters.toInt(),
            mapId = session.mapId,
            mode = session.gameMode,
            outcome = session.outcome,
            overtakes = session.overtakesCount,
            nearMisses = session.nearMissCount,
            maxSpeedKmh = session.maxSpeedReachedKmh,
            targetMeters = session.targetDistanceMeters.toInt(),
            modeBonusCoins = session.modeBonusCoins,
            nitroSeconds = session.nitroUsedSeconds.toInt(),
            careerStageCompleted = completedStage
        )
    }

    fun selectGameMode(mode: GameMode) {
        _uiState.update { current ->
            if (current.selectedMode == mode) return@update current
            val updated = current.copy(selectedMode = mode)
            repository.saveModeAndEnvironment(updated)
            updated
        }
    }

    fun selectCareerStage(stageNumber: Int) {
        _uiState.update { current ->
            val maxUnlocked = (current.highestCareerStageCompleted + 1).coerceIn(1, CareerCatalog.stages.size)
            if (stageNumber !in 1..maxUnlocked) return@update current
            val updated = current.copy(selectedCareerStage = stageNumber)
            repository.saveModeAndEnvironment(updated)
            updated
        }
    }

    fun selectWeather(weather: WeatherType) {
        _uiState.update { current ->
            val map = MapCatalog.getById(current.selectedMapId)
            val resolved = WeatherCatalog.resolveCompatibleWeather(map, weather)
            val updated = current.copy(selectedWeather = resolved)
            repository.saveModeAndEnvironment(updated)
            updated
        }
    }

    fun selectTimeOfDay(timeOfDay: TimeOfDay) {
        _uiState.update { current ->
            val map = MapCatalog.getById(current.selectedMapId)
            val resolved = WeatherCatalog.resolveCompatibleTime(map, timeOfDay)
            val updated = current.copy(selectedTimeOfDay = resolved)
            repository.saveModeAndEnvironment(updated)
            updated
        }
    }

    fun setFreeDriveTraffic(density: TrafficDensity) {
        _uiState.update { current ->
            val updated = current.copy(freeDriveTraffic = density)
            repository.saveModeAndEnvironment(updated)
            updated
        }
    }

    fun selectCar(carId: String) {
        _uiState.update { current ->
            val updated = RacingStateActions.selectCar(current, carId)
            if (updated !== current) {
                repository.saveSelectedCar(updated.selectedCarId)
            }
            updated
        }
    }

    fun purchaseCar(carId: String) {
        _uiState.update { current ->
            val updated = RacingStateActions.purchaseCar(current, carId)
            if (updated !== current) {
                repository.saveCoins(updated.coins)
                repository.saveUnlockedCars(updated.unlockedCarIds)
                repository.saveSelectedCar(updated.selectedCarId)
                repository.saveProgressionState(updated)
            }
            updated
        }
    }

    fun selectMap(mapId: String) {
        _uiState.update { current ->
            val updated = RacingStateActions.selectMap(current, mapId)
            if (updated !== current) {
                repository.saveSelectedMap(updated.selectedMapId)
                repository.saveModeAndEnvironment(updated)
            }
            updated
        }
    }

    fun purchaseMap(mapId: String) {
        _uiState.update { current ->
            val updated = RacingStateActions.purchaseMap(current, mapId)
            if (updated !== current) {
                repository.saveCoins(updated.coins)
                repository.saveUnlockedMaps(updated.unlockedMapIds)
                repository.saveSelectedMap(updated.selectedMapId)
                repository.saveModeAndEnvironment(updated)
                repository.saveProgressionState(updated)
            }
            updated
        }
    }

    fun purchaseOrSelectPaint(carId: String, paintId: String) {
        _uiState.update { current ->
            val updated = RacingStateActions.purchaseOrSelectPaint(current, carId, paintId)
            if (updated !== current) {
                repository.saveCoins(updated.coins)
                repository.saveCustomizations(updated)
            }
            updated
        }
    }

    fun purchaseOrSelectRim(carId: String, rim: RimStyle) {
        _uiState.update { current ->
            val updated = RacingStateActions.purchaseOrSelectRim(current, carId, rim)
            if (updated !== current) {
                repository.saveCoins(updated.coins)
                repository.saveCustomizations(updated)
            }
            updated
        }
    }

    fun purchaseOrSelectSpoiler(carId: String, spoiler: SpoilerStyle) {
        _uiState.update { current ->
            val updated = RacingStateActions.purchaseOrSelectSpoiler(current, carId, spoiler)
            if (updated !== current) {
                repository.saveCoins(updated.coins)
                repository.saveCustomizations(updated)
            }
            updated
        }
    }

    fun purchaseOrSelectNeon(carId: String, neon: NeonColor) {
        _uiState.update { current ->
            val updated = RacingStateActions.purchaseOrSelectNeon(current, carId, neon)
            if (updated !== current) {
                repository.saveCoins(updated.coins)
                repository.saveCustomizations(updated)
            }
            updated
        }
    }

    fun purchaseOrSelectWindowTint(carId: String, tint: WindowTint) {
        _uiState.update { current ->
            val updated = RacingStateActions.purchaseOrSelectWindowTint(current, carId, tint)
            if (updated !== current) {
                repository.saveCoins(updated.coins)
                repository.saveCustomizations(updated)
            }
            updated
        }
    }

    fun purchaseCarUpgrade(carId: String, upgradeType: UpgradeType) {
        _uiState.update { current ->
            val updated = RacingStateActions.purchaseCarUpgrade(current, carId, upgradeType)
            if (updated !== current) {
                repository.saveCoins(updated.coins)
                repository.saveCustomizations(updated)
                repository.saveProgressionState(updated)
            }
            updated
        }
    }

    fun claimDailyLogin() {
        _uiState.update { current ->
            val today = MissionsEngine.currentEpochDay()
            val updated = MissionsEngine.claimDailyLogin(current, today)
            if (updated !== current) {
                repository.saveProgressionState(updated)
                audioManager.playVictory()
            }
            updated
        }
    }

    fun claimMission(missionId: String, isWeekly: Boolean) {
        _uiState.update { current ->
            val updated = MissionsEngine.claimMission(current, missionId, isWeekly)
            if (updated !== current) {
                repository.saveProgressionState(updated)
                audioManager.playCoinPickup()
            }
            updated
        }
    }

    fun claimAchievement(achievementId: String) {
        _uiState.update { current ->
            val updated = MissionsEngine.claimAchievement(current, achievementId)
            if (updated !== current) {
                repository.saveProgressionState(updated)
                audioManager.playVictory()
            }
            updated
        }
    }

    fun dismissNotifications() {
        _uiState.update { it.copy(newlyCompletedNotifications = emptyList()) }
    }

    fun cycleCameraMode() {
        _uiState.update { state ->
            val modes = CameraMode.entries
            val nextIndex = (modes.indexOf(state.cameraMode) + 1) % modes.size
            state.copy(cameraMode = modes[nextIndex])
        }
    }

    fun recordRaceResult(
        score: Int,
        coinsEarned: Int,
        distanceMeters: Int,
        mapId: String = _uiState.value.selectedMapId,
        mode: GameMode = _uiState.value.selectedMode,
        outcome: RaceOutcome = RaceOutcome.CRASHED,
        overtakes: Int = 0,
        nearMisses: Int = 0,
        maxSpeedKmh: Int = 0,
        targetMeters: Int = 0,
        modeBonusCoins: Int = 0,
        nitroSeconds: Int = 0,
        careerStageCompleted: Int? = null
    ) {
        _uiState.update { state ->
            val updated = RacingStateActions.applyRaceResult(
                state = state,
                score = score,
                coinsEarned = coinsEarned,
                distanceMeters = distanceMeters,
                mapId = mapId,
                mode = mode,
                outcome = outcome,
                overtakes = overtakes,
                nearMisses = nearMisses,
                maxSpeedKmh = maxSpeedKmh,
                targetMeters = targetMeters,
                modeBonusCoins = modeBonusCoins,
                nitroSeconds = nitroSeconds,
                careerStageCompleted = careerStageCompleted
            )
            repository.saveProgressionState(updated)
            updated
        }
    }

    fun toggleSound(enabled: Boolean) {
        updateSettings { it.copy(soundEnabled = enabled) }
    }

    fun toggleMusic(enabled: Boolean) {
        updateSettings { it.copy(musicEnabled = enabled) }
        if (!enabled && _isMusicPreviewPlaying.value) {
            audioManager.stopMusicPreview()
            _isMusicPreviewPlaying.value = false
        }
    }

    fun toggleEngineSound(enabled: Boolean) {
        updateSettings { it.copy(engineEnabled = enabled) }
    }

    fun toggleMusicEngineMix(enabled: Boolean) {
        updateSettings { it.copy(musicEngineMixEnabled = enabled) }
    }

    fun toggleVibration(enabled: Boolean) {
        updateSettings { it.copy(vibrationEnabled = enabled) }
    }

    fun setMasterVolume(volume: Float) {
        updateSettings { it.copy(masterVolume = volume.coerceIn(0f, 1f)) }
    }

    fun setSoundVolume(volume: Float) {
        updateSettings { AudioMixCalculator.withSoundVolume(it, volume) }
    }

    fun setMusicVolume(volume: Float) {
        updateSettings { AudioMixCalculator.withMusicVolume(it, volume) }
    }

    fun setEngineVolume(volume: Float) {
        updateSettings { AudioMixCalculator.withEngineVolume(it, volume) }
    }

    fun selectAudioMixPreset(preset: AudioMixPreset) {
        updateSettings { AudioMixCalculator.applyPreset(it, preset) }
    }

    fun selectBundledMusicTrack(trackId: String) {
        val resolved = BundledMusicTrack.getById(trackId)
        updateSettings {
            it.copy(
                selectedMusicTrackId = resolved.id,
                customMusicUri = null,
                customMusicTitle = null,
                musicEnabled = true
            )
        }
    }

    fun selectCustomMusicFile(uriString: String, displayName: String?) {
        val resolvedName = displayName?.takeIf { it.isNotBlank() } ?: "Local Audio Track"
        updateSettings {
            it.copy(
                customMusicUri = uriString,
                customMusicTitle = resolvedName,
                musicEnabled = true
            )
        }
    }

    fun clearCustomMusicFile() {
        updateSettings { it.copy(customMusicUri = null, customMusicTitle = null) }
    }

    fun toggleMusicPreview() {
        if (_isMusicPreviewPlaying.value) {
            stopMusicPreview()
        } else {
            startMusicPreview()
        }
    }

    fun startMusicPreview() {
        if (!_uiState.value.settings.musicEnabled) {
            updateSettings { it.copy(musicEnabled = true) }
        }
        _isMusicPreviewPlaying.value = true
        audioManager.startMusicPreview()
    }

    fun stopMusicPreview() {
        _isMusicPreviewPlaying.value = false
        audioManager.stopMusicPreview()
    }

    fun setSteeringSensitivity(sensitivity: Float) {
        updateSettings { it.copy(steeringSensitivity = sensitivity.coerceIn(0.6f, 1.5f)) }
    }

    fun setControlScheme(scheme: ControlScheme) {
        updateSettings { it.copy(controlScheme = scheme) }
    }

    fun setControlLayout(layout: ControlLayout) {
        updateSettings { it.copy(controlLayout = layout) }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        updateSettings { it.copy(graphicsQuality = quality) }
    }

    fun resetProgress() {
        audioManager.pauseAudio()
        repository.resetProgress()
        val reloaded = repository.loadState()
        _uiState.value = reloaded
        racingEngine.reset(
            newCurvatureStrength = MapCatalog.getById(reloaded.selectedMapId).roadCurvatureStrength,
            gameMode = reloaded.selectedMode,
            mapId = reloaded.selectedMapId
        )
        _raceSessionState.value = racingEngine.state
        _isRacePaused.value = false
        raceResultRecorded = false
    }

    private fun updateSettings(transform: (GameSettings) -> GameSettings) {
        _uiState.update { state ->
            val updated = transform(state.settings)
            repository.saveSettings(updated)
            audioManager.updateSettings(updated)
            state.copy(settings = updated)
        }
    }

    override fun onCleared() {
        audioManager.release()
        super.onCleared()
    }
}
