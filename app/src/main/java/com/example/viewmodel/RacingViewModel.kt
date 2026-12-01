package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.GameStorageRepository
import com.example.game.RacingEngine
import com.example.game.RacingSessionState
import com.example.game.SteerInput
import com.example.model.CameraMode
import com.example.model.CarCatalog
import com.example.model.ControlScheme
import com.example.model.GameSettings
import com.example.model.GameUiState
import com.example.model.GraphicsQuality
import com.example.model.MapCatalog
import com.example.model.RacingStateActions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RacingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameStorageRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(repository.loadState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val racingEngine = RacingEngine(
        roadCurvatureStrength = MapCatalog.getById(_uiState.value.selectedMapId).roadCurvatureStrength
    )

    private val _raceSessionState = MutableStateFlow(racingEngine.state)
    val raceSessionState: StateFlow<RacingSessionState> = _raceSessionState.asStateFlow()

    private val _isRacePaused = MutableStateFlow(false)
    val isRacePaused: StateFlow<Boolean> = _isRacePaused.asStateFlow()

    private var raceResultRecorded = false

    fun startNewRace() {
        val activeMap = MapCatalog.getById(_uiState.value.selectedMapId)
        raceResultRecorded = false
        _isRacePaused.value = false
        racingEngine.reset(newCurvatureStrength = activeMap.roadCurvatureStrength)
        _raceSessionState.value = racingEngine.state
    }

    fun stepRace(
        deltaSeconds: Float,
        steer: SteerInput,
        accelerate: Boolean,
        brake: Boolean,
        nitro: Boolean
    ) {
        if (_isRacePaused.value || racingEngine.state.isGameOver) return
        val activeCar = CarCatalog.getById(_uiState.value.selectedCarId)
        _raceSessionState.value = racingEngine.step(
            deltaSeconds = deltaSeconds,
            steer = steer,
            car = activeCar,
            accelerate = accelerate,
            brake = brake,
            nitro = nitro
        )
    }

    fun setRacePaused(paused: Boolean) {
        if (!racingEngine.state.isGameOver) {
            _isRacePaused.value = paused
        }
    }

    fun finishCurrentRaceIfNeeded() {
        if (raceResultRecorded) return
        val session = racingEngine.state
        if (!session.isGameOver) return
        raceResultRecorded = true
        recordRaceResult(
            score = session.score,
            coinsEarned = session.coinsCollected,
            distanceMeters = session.distanceMeters.toInt()
        )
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
            }
            updated
        }
    }

    fun selectMap(mapId: String) {
        _uiState.update { current ->
            val updated = RacingStateActions.selectMap(current, mapId)
            if (updated !== current) {
                repository.saveSelectedMap(updated.selectedMapId)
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
            }
            updated
        }
    }

    fun cycleCameraMode() {
        _uiState.update { state ->
            val modes = CameraMode.entries
            val nextIndex = (modes.indexOf(state.cameraMode) + 1) % modes.size
            state.copy(cameraMode = modes[nextIndex])
        }
    }

    fun recordRaceResult(score: Int, coinsEarned: Int, distanceMeters: Int) {
        _uiState.update { state ->
            val updated = RacingStateActions.applyRaceResult(
                state = state,
                score = score,
                coinsEarned = coinsEarned,
                distanceMeters = distanceMeters,
                mapId = state.selectedMapId
            )
            if (updated.isNewBestScore) {
                repository.saveBestScore(updated.bestScore)
            }
            if (updated.coins != state.coins) {
                repository.saveCoins(updated.coins)
            }
            updated
        }
    }

    fun toggleSound(enabled: Boolean) {
        updateSettings { it.copy(soundEnabled = enabled) }
    }

    fun toggleMusic(enabled: Boolean) {
        updateSettings { it.copy(musicEnabled = enabled) }
    }

    fun toggleVibration(enabled: Boolean) {
        updateSettings { it.copy(vibrationEnabled = enabled) }
    }

    fun setControlScheme(scheme: ControlScheme) {
        updateSettings { it.copy(controlScheme = scheme) }
    }

    fun setGraphicsQuality(quality: GraphicsQuality) {
        updateSettings { it.copy(graphicsQuality = quality) }
    }

    fun resetProgress() {
        repository.resetProgress()
        val reloaded = repository.loadState()
        _uiState.value = reloaded
        racingEngine.reset(MapCatalog.getById(reloaded.selectedMapId).roadCurvatureStrength)
        _raceSessionState.value = racingEngine.state
        _isRacePaused.value = false
        raceResultRecorded = false
    }

    private fun updateSettings(transform: (GameSettings) -> GameSettings) {
        _uiState.update { state ->
            val updated = transform(state.settings)
            repository.saveSettings(updated)
            state.copy(settings = updated)
        }
    }
}
