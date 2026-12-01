package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.ControlScheme
import com.example.model.GameSettings
import com.example.model.GameUiState
import com.example.model.GraphicsQuality

class GameStorageRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadState(): GameUiState {
        val bestScore = prefs.getInt(KEY_BEST_SCORE, 0)
        val coins = prefs.getInt(KEY_COINS, 0)
        val selectedCarId = prefs.getString(KEY_SELECTED_CAR, "taju_redline") ?: "taju_redline"
        val unlockedCars = prefs.getStringSet(KEY_UNLOCKED_CARS, null)?.toSet()
            ?: setOf("taju_redline", "taju_stealth")

        val controlSchemeName = prefs.getString(KEY_CONTROL_SCHEME, ControlScheme.TOUCH_LANES.name)
        val controlScheme = ControlScheme.entries.firstOrNull { it.name == controlSchemeName }
            ?: ControlScheme.TOUCH_LANES

        val qualityName = prefs.getString(KEY_GRAPHICS_QUALITY, GraphicsQuality.HIGH.name)
        val quality = GraphicsQuality.entries.firstOrNull { it.name == qualityName }
            ?: GraphicsQuality.HIGH

        val settings = GameSettings(
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
            musicEnabled = prefs.getBoolean(KEY_MUSIC_ENABLED, true),
            vibrationEnabled = prefs.getBoolean(KEY_VIBRATION_ENABLED, true),
            controlScheme = controlScheme,
            graphicsQuality = quality
        )

        return GameUiState(
            bestScore = bestScore,
            coins = coins,
            selectedCarId = selectedCarId,
            unlockedCarIds = unlockedCars,
            settings = settings
        )
    }

    fun saveSelectedCar(carId: String) {
        prefs.edit().putString(KEY_SELECTED_CAR, carId).apply()
    }

    fun saveSettings(settings: GameSettings) {
        prefs.edit()
            .putBoolean(KEY_SOUND_ENABLED, settings.soundEnabled)
            .putBoolean(KEY_MUSIC_ENABLED, settings.musicEnabled)
            .putBoolean(KEY_VIBRATION_ENABLED, settings.vibrationEnabled)
            .putString(KEY_CONTROL_SCHEME, settings.controlScheme.name)
            .putString(KEY_GRAPHICS_QUALITY, settings.graphicsQuality.name)
            .apply()
    }

    fun saveBestScore(score: Int) {
        prefs.edit().putInt(KEY_BEST_SCORE, score).apply()
    }

    fun saveCoins(coins: Int) {
        prefs.edit().putInt(KEY_COINS, coins).apply()
    }

    fun resetProgress() {
        prefs.edit()
            .putInt(KEY_BEST_SCORE, 0)
            .putInt(KEY_COINS, 0)
            .putString(KEY_SELECTED_CAR, "taju_redline")
            .putStringSet(KEY_UNLOCKED_CARS, setOf("taju_redline", "taju_stealth"))
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "taju_car_racing_storage"
        private const val KEY_BEST_SCORE = "best_score"
        private const val KEY_COINS = "coin_balance"
        private const val KEY_SELECTED_CAR = "selected_car_id"
        private const val KEY_UNLOCKED_CARS = "unlocked_car_ids"
        private const val KEY_SOUND_ENABLED = "setting_sound"
        private const val KEY_MUSIC_ENABLED = "setting_music"
        private const val KEY_VIBRATION_ENABLED = "setting_vibration"
        private const val KEY_CONTROL_SCHEME = "setting_control_scheme"
        private const val KEY_GRAPHICS_QUALITY = "setting_graphics_quality"
    }
}
