package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.GameStorageRepository
import com.example.model.ControlScheme
import com.example.model.GameSettings
import com.example.model.GameUiState
import com.example.model.GraphicsQuality
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class RacingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameStorageRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(repository.loadState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun selectCar(carId: String) {
        val current = _uiState.value
        if (carId in current.unlockedCarIds) {
            repository.saveSelectedCar(carId)
            _uiState.update { it.copy(selectedCarId = carId) }
        }
    }

    fun recordRaceResult(score: Int, coinsEarned: Int, distanceMeters: Int) {
        _uiState.update { state ->
            val isNewBest = score > state.bestScore
            val updatedBest = maxOf(state.bestScore, score)
            val updatedCoins = state.coins + coinsEarned
            if (isNewBest) {
                repository.saveBestScore(updatedBest)
            }
            if (coinsEarned > 0) {
                repository.saveCoins(updatedCoins)
            }
            state.copy(
                bestScore = updatedBest,
                coins = updatedCoins,
                lastSessionScore = score,
                lastSessionCoins = coinsEarned,
                lastSessionDistance = distanceMeters,
                isNewBestScore = isNewBest
            )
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
        _uiState.value = repository.loadState()
    }

    private fun updateSettings(transform: (GameSettings) -> GameSettings) {
        _uiState.update { state ->
            val updated = transform(state.settings)
            repository.saveSettings(updated)
            state.copy(settings = updated)
        }
    }
}
