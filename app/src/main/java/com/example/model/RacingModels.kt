package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

enum class ControlScheme(val label: String, val description: String) {
    TOUCH_LANES("Touch Pads", "Dedicated left & right steering pads"),
    SPLIT_TAP("Split Screen", "Hold left or right side of the screen"),
    TILT_STEER("Tilt / Drag", "Accelerometer tilt with touch drag backup")
}

enum class ControlLayout(val label: String, val description: String) {
    STANDARD("Standard", "Steer Left • Pedals Right"),
    SWAPPED("Swapped", "Pedals Left • Steer Right")
}

enum class GraphicsQuality(val label: String, val roadSlices: Int, val particleScale: Float) {
    LOW("Low (Max FPS)", 8, 0f),
    MEDIUM("Medium (Balanced)", 12, 0.55f),
    HIGH("High (Full FX)", 16, 1f)
}

enum class CameraMode(val shortLabel: String, val displayName: String) {
    CHASE("CHASE", "Chase Cam"),
    HOOD("HOOD", "Hood Cam"),
    COCKPIT("COCKPIT", "Cockpit Cam")
}

enum class GameMode(
    val title: String,
    val tagline: String,
    val description: String,
    val accentColor: Color
) {
    CAREER(
        title = "Career",
        tagline = "10 Progressive Stages",
        description = "Beat stage distance targets across escalating maps & weather for trophy bonuses.",
        accentColor = Color(0xFFFF3B30)
    ),
    ENDLESS(
        title = "Endless",
        tagline = "Infinite Highway",
        description = "Survive heavy 4-lane traffic as long as possible and set distance & score records.",
        accentColor = Color(0xFF22D3EE)
    ),
    TIME_TRIAL(
        title = "Time Trial",
        tagline = "Beat The Clock",
        description = "Reach the target distance before the countdown hits zero with bonus time checkpoints.",
        accentColor = Color(0xFFF59E0B)
    ),
    TRAFFIC_CHALLENGE(
        title = "Traffic Challenge",
        tagline = "Overtake Rush",
        description = "Weave through dense two-way traffic in 60s. Chain near-misses for combo rewards.",
        accentColor = Color(0xFFA855F7)
    ),
    FREE_DRIVE(
        title = "Free Drive",
        tagline = "Open Cruise",
        description = "Relaxed cruising with configurable traffic density and zero timer or crash pressure.",
        accentColor = Color(0xFF10B981)
    )
}

enum class WeatherType(
    val label: String,
    val gripMultiplier: Float,
    val brakeMultiplier: Float,
    val accentColor: Color
) {
    SUNNY("Sunny", 1.00f, 1.00f, Color(0xFFFACC15)),
    RAIN("Rain", 0.86f, 0.88f, Color(0xFF38BDF8)),
    FOG("Fog", 0.94f, 0.95f, Color(0xFF94A3B8)),
    SNOW("Snow", 0.82f, 0.84f, Color(0xFFE2E8F0))
}

enum class TimeOfDay(val label: String) {
    DAY("Day"),
    NIGHT("Night"),
    DYNAMIC_CYCLE("Day/Night Cycle")
}

enum class TrafficDensity(val label: String, val spawnMultiplier: Float) {
    NONE("No Traffic", 0f),
    LIGHT("Light", 0.65f),
    NORMAL("Normal", 1.0f),
    HEAVY("Heavy", 1.38f)
}

enum class RaceOutcome(val title: String) {
    CRASHED("CRASHED • GAME OVER"),
    COMPLETED("STAGE COMPLETE"),
    TIME_UP("TIME EXPIRED"),
    FREE_ENDED("CRUISE COMPLETE")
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

enum class SpoilerStyle(val label: String, val cost: Int) {
    NONE("Clean Aero", 120),
    LIP("Street Lip", 180),
    GT_WING("Carbon GT Wing", 320),
    ROOF_RACK("Expedition Rack", 220)
}

enum class RimStyle(val label: String, val cost: Int) {
    STOCK("Factory Alloy", 0),
    SPORT_FIVE("5-Spoke Forged", 180),
    TRACK_MULTI("Multi-Spoke Mesh", 260),
    DEEP_DISH("Chrome Deep Dish", 320),
    AERO_BLADE("Carbon Aero", 400)
}

enum class NeonColor(val label: String, val color: Color?, val cost: Int) {
    NONE("Off", null, 0),
    CYAN("Telemetry Cyan", Color(0xFF22D3EE), 240),
    CRIMSON("Racing Red", Color(0xFFFF3B30), 240),
    GOLD("Solar Gold", Color(0xFFFACC15), 260),
    EMERALD("Nitro Green", Color(0xFF10B981), 260),
    VIOLET("Hyper Violet", Color(0xFFA855F7), 300)
}

enum class WindowTint(val label: String, val darknessAlpha: Float, val cost: Int) {
    CLEAR("Factory Glass", 0.72f, 0),
    SMOKE("Light Smoke", 0.84f, 120),
    DARK("Midnight Dark", 0.93f, 200),
    LIMO("Blackout Limo", 0.99f, 280)
}

enum class UpgradeType(val label: String, val shortCode: String, val baseCost: Int) {
    ENGINE("Engine & Turbo", "ENG", 220),
    BRAKES("Carbon Brakes", "BRK", 180),
    HANDLING("Track Suspension", "HDL", 200),
    NITRO("Nitro Injection", "N2O", 210)
}

data class PaintFinish(
    val id: String,
    val label: String,
    val primary: Color,
    val secondary: Color,
    val stripe: Color,
    val cost: Int
)

data class CarCustomization(
    val paintId: String = "stock",
    val rimStyle: RimStyle = RimStyle.STOCK,
    val spoilerOverride: SpoilerStyle? = null,
    val neonColor: NeonColor = NeonColor.NONE,
    val windowTint: WindowTint = WindowTint.CLEAR,
    val engineLevel: Int = 0,
    val brakeLevel: Int = 0,
    val handlingLevel: Int = 0,
    val nitroLevel: Int = 0
)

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
    @DrawableRes val imageRes: Int? = null,
    val rimStyle: RimStyle = RimStyle.STOCK,
    val neonColor: NeonColor = NeonColor.NONE,
    val windowTint: WindowTint = WindowTint.CLEAR
)

data class CareerStage(
    val stageNumber: Int,
    val title: String,
    val mapId: String,
    val weather: WeatherType,
    val timeOfDay: TimeOfDay,
    val targetDistanceMeters: Int,
    val timeLimitSeconds: Float,
    val trafficDensityMultiplier: Float,
    val rewardCoins: Int
)

enum class MissionMetric {
    DISTANCE_METERS,
    COINS_COLLECTED,
    NEAR_MISSES,
    OVERTAKES,
    RACES_COMPLETED,
    NITRO_SECONDS
}

data class MissionProgressItem(
    val id: String,
    val title: String,
    val description: String,
    val metric: MissionMetric,
    val target: Int,
    val progress: Int = 0,
    val rewardCoins: Int,
    val isClaimed: Boolean = false
) {
    val isCompleted: Boolean get() = progress >= target
    val canClaim: Boolean get() = isCompleted && !isClaimed
    val fraction: Float get() = (progress.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val progress: Int = 0,
    val rewardCoins: Int,
    val isUnlocked: Boolean = false,
    val isClaimed: Boolean = false
) {
    val canClaim: Boolean get() = isUnlocked && !isClaimed
    val fraction: Float get() = (progress.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
}

data class DailyLoginState(
    val lastClaimEpochDay: Long = -1L,
    val streakDay: Int = 0 // 0..7, next claim is (streakDay % 7) + 1
) {
    fun canClaimToday(todayEpochDay: Long): Boolean {
        if (todayEpochDay < 0L) return false
        return lastClaimEpochDay < todayEpochDay
    }

    fun nextDayIndex(todayEpochDay: Long): Int {
        if (lastClaimEpochDay < 0L) return 1
        return if (todayEpochDay == lastClaimEpochDay + 1L) {
            (streakDay % 7) + 1
        } else if (todayEpochDay == lastClaimEpochDay) {
            streakDay.coerceIn(1, 7)
        } else {
            1
        }
    }
}

enum class AudioMixPreset(
    val label: String,
    val musicVolume: Float,
    val engineVolume: Float,
    val soundVolume: Float
) {
    BALANCED_RACING("Balanced Racing", 0.50f, 0.80f, 0.80f),
    MUSIC_LOVER("Music Lover", 0.90f, 0.40f, 0.60f),
    ENGINE_FOCUS("Engine Focus", 0.25f, 1.00f, 0.90f),
    CUSTOM("Custom Mix", 0.50f, 0.80f, 0.80f)
}

enum class BundledMusicTrack(
    val id: String,
    val title: String,
    val subtitle: String,
    val bpm: Int,
    val bassNotes: FloatArray
) {
    NIGHT_DRIVE(
        id = "night_drive",
        title = "TAJU Night Drive",
        subtitle = "124 BPM • Synthwave Cruise",
        bpm = 124,
        bassNotes = floatArrayOf(55f, 55f, 65.4f, 73.4f, 55f, 82.4f, 73.4f, 65.4f)
    ),
    REDLINE_TURBO(
        id = "redline_turbo",
        title = "Redline Turbo",
        subtitle = "136 BPM • High-Octane Bass",
        bpm = 136,
        bassNotes = floatArrayOf(65.4f, 65.4f, 77.8f, 87.3f, 98.0f, 87.3f, 77.8f, 65.4f)
    ),
    MIDNIGHT_PULSE(
        id = "midnight_pulse",
        title = "Midnight Pulse",
        subtitle = "118 BPM • Deep Highway Groove",
        bpm = 118,
        bassNotes = floatArrayOf(49.0f, 49.0f, 58.3f, 65.4f, 49.0f, 73.4f, 65.4f, 58.3f)
    ),
    APEX_GROOVE(
        id = "apex_groove",
        title = "Apex Highway Groove",
        subtitle = "128 BPM • Arcade Rush",
        bpm = 128,
        bassNotes = floatArrayOf(61.7f, 73.4f, 82.4f, 92.5f, 82.4f, 73.4f, 61.7f, 55.0f)
    );

    companion object {
        fun getById(id: String): BundledMusicTrack =
            entries.firstOrNull { it.id == id } ?: NIGHT_DRIVE
    }
}

data class GameSettings(
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val controlScheme: ControlScheme = ControlScheme.TOUCH_LANES,
    val graphicsQuality: GraphicsQuality = GraphicsQuality.HIGH,
    val soundVolume: Float = 0.80f,
    val musicVolume: Float = 0.50f,
    val steeringSensitivity: Float = 1.0f,
    val controlLayout: ControlLayout = ControlLayout.STANDARD,
    val masterVolume: Float = 1.0f,
    val engineVolume: Float = 0.80f,
    val engineEnabled: Boolean = true,
    val musicEngineMixEnabled: Boolean = true,
    val audioMixPreset: AudioMixPreset = AudioMixPreset.BALANCED_RACING,
    val selectedMusicTrackId: String = BundledMusicTrack.NIGHT_DRIVE.id,
    val customMusicUri: String? = null,
    val customMusicTitle: String? = null
)

data class GameUiState(
    val bestScore: Int = 0,
    val bestDistanceMeters: Int = 0,
    val coins: Int = 0,
    val selectedCarId: String = "taju_redline",
    val unlockedCarIds: Set<String> = setOf("taju_redline", "taju_stealth", "taju_ranger_suv"),
    val selectedMapId: String = "city_highway",
    val unlockedMapIds: Set<String> = setOf("city_highway"),
    val selectedMode: GameMode = GameMode.ENDLESS,
    val selectedCareerStage: Int = 1,
    val highestCareerStageCompleted: Int = 0,
    val selectedWeather: WeatherType = WeatherType.SUNNY,
    val selectedTimeOfDay: TimeOfDay = TimeOfDay.DAY,
    val freeDriveTraffic: TrafficDensity = TrafficDensity.NORMAL,
    val carCustomizations: Map<String, CarCustomization> = emptyMap(),
    val purchasedCustomizationKeys: Set<String> = emptySet(),
    val settings: GameSettings = GameSettings(),
    val cameraMode: CameraMode = CameraMode.CHASE,
    val totalDistanceMeters: Long = 0L,
    val totalRacesPlayed: Int = 0,
    val totalNearMisses: Int = 0,
    val totalOvertakes: Int = 0,
    val totalCoinsEarnedAllTime: Int = 0,
    val maxSpeedReachedKmh: Int = 0,
    val dailyLoginState: DailyLoginState = DailyLoginState(),
    val lastMissionEpochDay: Long = -1L,
    val lastChallengeEpochWeek: Long = -1L,
    val dailyMissions: List<MissionProgressItem> = emptyList(),
    val weeklyChallenges: List<MissionProgressItem> = emptyList(),
    val achievements: List<AchievementItem> = emptyList(),
    val lastSessionScore: Int = 0,
    val lastSessionCoins: Int = 0,
    val lastSessionDistance: Int = 0,
    val lastSessionMapId: String = "city_highway",
    val lastSessionMode: GameMode = GameMode.ENDLESS,
    val lastSessionOutcome: RaceOutcome = RaceOutcome.CRASHED,
    val lastSessionOvertakes: Int = 0,
    val lastSessionNearMisses: Int = 0,
    val lastSessionMaxSpeed: Int = 0,
    val lastSessionTargetMeters: Int = 0,
    val lastSessionModeBonusCoins: Int = 0,
    val newlyCompletedNotifications: List<String> = emptyList(),
    val isNewBestScore: Boolean = false,
    val isNewBestDistance: Boolean = false
)
