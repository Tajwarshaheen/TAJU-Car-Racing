package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class ControlScheme(val label: String, val description: String) {
    TOUCH_LANES("Touch Lanes", "Tap left or right side / steering buttons"),
    TILT_STEER("Tilt Steer", "Touch steering enabled in prototype")
}

enum class GraphicsQuality(val label: String) {
    HIGH("High (60 FPS)"),
    BALANCED("Balanced (Battery)")
}

enum class CameraMode(val shortLabel: String, val displayName: String) {
    CHASE("CHASE", "Chase Cam"),
    HOOD("HOOD", "Hood Cam"),
    COCKPIT("COCKPIT", "Cockpit Cam")
}

enum class MapDifficulty(val label: String, val accentColor: Color) {
    EASY("EASY", Color(0xFF10B981)),
    MEDIUM("MEDIUM", Color(0xFFF59E0B)),
    HARD("HARD", Color(0xFFF97316)),
    EXTREME("EXTREME", Color(0xFFFF3B30))
}

enum class SceneryTheme {
    CITY_SKYLINE,
    DESERT_DUNES,
    MOUNTAIN_CLIFFS,
    FOREST_WOODS,
    COASTAL_OCEAN,
    SNOW_ALPINE,
    NIGHT_METROPOLIS
}

data class GameMap(
    val id: String,
    val name: String,
    val subtitle: String,
    val difficulty: MapDifficulty,
    val sceneryTheme: SceneryTheme,
    val isNight: Boolean,
    val roadCurvatureStrength: Float,
    val skyTop: Color,
    val skyMid: Color,
    val skyHorizon: Color,
    val sunOrMoonColor: Color,
    val mountainBackColor: Color,
    val mountainFrontColor: Color,
    val terrainLightColor: Color,
    val terrainDarkColor: Color,
    val shoulderColor: Color,
    val roadTopColor: Color,
    val roadBottomColor: Color,
    val edgeLineColor: Color,
    val guardrailColor: Color,
    val unlockCost: Int,
    val defaultUnlocked: Boolean
)

enum class CarBodyStyle {
    SPORT_COUPE,
    SUPERCAR,
    MUSCLE_CAR,
    RACE_GT,
    PERFORMANCE_SUV,
    HYPER_PROTO
}

enum class SpoilerStyle {
    NONE,
    LIP,
    GT_WING,
    ROOF_RACK
}

data class RaceCar(
    val id: String,
    val name: String,
    val category: String,
    val bodyStyle: CarBodyStyle,
    val topSpeedStat: Float,
    val accelerationStat: Float,
    val brakingStat: Float,
    val handlingStat: Float,
    val nitroStat: Float,
    val unlockCost: Int,
    val defaultUnlocked: Boolean,
    val primaryColor: Color,
    val secondaryColor: Color,
    val stripeColor: Color,
    val spoilerStyle: SpoilerStyle = SpoilerStyle.LIP,
    val quadExhaust: Boolean = false,
    @DrawableRes val imageRes: Int? = null
)

data class GameSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val controlScheme: ControlScheme = ControlScheme.TOUCH_LANES,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH
)

data class GameUiState(
    val bestScore: Int = 0,
    val coins: Int = 0,
    val selectedCarId: String = "taju_redline",
    val unlockedCarIds: Set<String> = setOf("taju_redline", "taju_stealth", "taju_ranger_suv"),
    val selectedMapId: String = "city_highway",
    val unlockedMapIds: Set<String> = setOf("city_highway"),
    val settings: GameSettings = GameSettings(),
    val cameraMode: CameraMode = CameraMode.CHASE,
    val lastSessionScore: Int = 0,
    val lastSessionCoins: Int = 0,
    val lastSessionDistance: Int = 0,
    val lastSessionMapId: String = "city_highway",
    val isNewBestScore: Boolean = false
)
