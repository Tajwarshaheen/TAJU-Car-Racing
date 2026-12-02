package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.AchievementItem
import com.example.model.AudioMixPreset
import com.example.model.BundledMusicTrack
import com.example.model.CarCatalog
import com.example.model.CarCustomization
import com.example.model.CareerCatalog
import com.example.model.ControlLayout
import com.example.model.ControlScheme
import com.example.model.CustomizationCatalog
import com.example.model.DailyLoginState
import com.example.model.GameMode
import com.example.model.GameSettings
import com.example.model.GameUiState
import com.example.model.GraphicsQuality
import com.example.model.MapCatalog
import com.example.model.MissionMetric
import com.example.model.MissionProgressItem
import com.example.model.MissionsEngine
import com.example.model.NeonColor
import com.example.model.RimStyle
import com.example.model.SpoilerStyle
import com.example.model.TimeOfDay
import com.example.model.TrafficDensity
import com.example.model.WeatherCatalog
import com.example.model.WeatherType
import com.example.model.WindowTint

class GameStorageRepository(
    private val prefs: SharedPreferences
) {
    constructor(context: Context) : this(
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    )

    private val defaultUnlockedCars: Set<String> =
        CarCatalog.cars.filter { it.defaultUnlocked }.map { it.id }.toSet()

    private val defaultUnlockedMaps: Set<String> =
        MapCatalog.maps.filter { it.defaultUnlocked }.map { it.id }.toSet()

    fun loadState(todayEpochDay: Long = MissionsEngine.currentEpochDay()): GameUiState {
        val bestScore = safeInt(KEY_BEST_SCORE, 0).coerceAtLeast(0)
        val bestDistanceMeters = safeInt(KEY_BEST_DISTANCE, 0).coerceAtLeast(0)
        val coins = safeInt(KEY_COINS, 0).coerceAtLeast(0)

        val storedUnlockedCars = safeStringSet(KEY_UNLOCKED_CARS)
        val unlockedCars = defaultUnlockedCars + storedUnlockedCars

        val rawSelectedCar = safeString(KEY_SELECTED_CAR, "taju_redline")
        val selectedCarId = if (rawSelectedCar in unlockedCars) rawSelectedCar else "taju_redline"

        val storedUnlockedMaps = safeStringSet(KEY_UNLOCKED_MAPS)
        val unlockedMaps = defaultUnlockedMaps + storedUnlockedMaps

        val rawSelectedMap = safeString(KEY_SELECTED_MAP, "city_highway")
        val selectedMapId = if (rawSelectedMap in unlockedMaps) rawSelectedMap else "city_highway"
        val activeMap = MapCatalog.getById(selectedMapId)

        val selectedMode = enumOrDefault(safeString(KEY_SELECTED_MODE, GameMode.ENDLESS.name), GameMode.ENDLESS)
        val highestCareer = safeInt(KEY_HIGHEST_CAREER_STAGE, 0).coerceIn(0, CareerCatalog.stages.size)
        val selectedCareerStage = safeInt(KEY_SELECTED_CAREER_STAGE, 1).coerceIn(1, CareerCatalog.stages.size)

        val rawWeather = enumOrDefault(safeString(KEY_SELECTED_WEATHER, WeatherType.SUNNY.name), WeatherType.SUNNY)
        val selectedWeather = WeatherCatalog.resolveCompatibleWeather(activeMap, rawWeather)

        val rawTime = enumOrDefault(safeString(KEY_SELECTED_TIME_OF_DAY, TimeOfDay.DAY.name), TimeOfDay.DAY)
        val selectedTime = WeatherCatalog.resolveCompatibleTime(activeMap, rawTime)

        val freeDriveTraffic = enumOrDefault(
            safeString(KEY_FREE_DRIVE_TRAFFIC, TrafficDensity.NORMAL.name),
            TrafficDensity.NORMAL
        )

        val controlScheme = enumOrDefault(
            safeString(KEY_CONTROL_SCHEME, ControlScheme.TOUCH_LANES.name),
            ControlScheme.TOUCH_LANES
        )
        val controlLayout = enumOrDefault(
            safeString(KEY_CONTROL_LAYOUT, ControlLayout.STANDARD.name),
            ControlLayout.STANDARD
        )

        val qualityName = safeString(KEY_GRAPHICS_QUALITY, GraphicsQuality.HIGH.name)
        val quality = when (qualityName) {
            "BALANCED" -> GraphicsQuality.MEDIUM // Safe migration from Stage 1 enum name
            else -> enumOrDefault(qualityName, GraphicsQuality.HIGH)
        }

        val settings = GameSettings(
            soundEnabled = safeBoolean(KEY_SOUND_ENABLED, true),
            musicEnabled = safeBoolean(KEY_MUSIC_ENABLED, true),
            vibrationEnabled = safeBoolean(KEY_VIBRATION_ENABLED, true),
            controlScheme = controlScheme,
            graphicsQuality = quality,
            soundVolume = safeFloat(KEY_SOUND_VOLUME, 0.80f).coerceIn(0f, 1f),
            musicVolume = safeFloat(KEY_MUSIC_VOLUME, 0.50f).coerceIn(0f, 1f),
            steeringSensitivity = safeFloat(KEY_STEERING_SENSITIVITY, 1.0f).coerceIn(0.6f, 1.5f),
            controlLayout = controlLayout,
            masterVolume = safeFloat(KEY_MASTER_VOLUME, 1.0f).coerceIn(0f, 1f),
            engineVolume = safeFloat(KEY_ENGINE_VOLUME, 0.80f).coerceIn(0f, 1f),
            engineEnabled = safeBoolean(KEY_ENGINE_ENABLED, true),
            musicEngineMixEnabled = safeBoolean(KEY_MUSIC_ENGINE_MIX, true),
            audioMixPreset = enumOrDefault(
                safeString(KEY_AUDIO_MIX_PRESET, AudioMixPreset.BALANCED_RACING.name),
                AudioMixPreset.BALANCED_RACING
            ),
            selectedMusicTrackId = BundledMusicTrack.getById(
                safeString(KEY_SELECTED_MUSIC_TRACK, BundledMusicTrack.NIGHT_DRIVE.id)
            ).id,
            customMusicUri = safeNullableString(KEY_CUSTOM_MUSIC_URI),
            customMusicTitle = safeNullableString(KEY_CUSTOM_MUSIC_TITLE)
        )

        val customizations = decodeCustomizations(safeString(KEY_CAR_CUSTOMIZATIONS, ""))
        val purchasedKeys = safeStringSet(KEY_PURCHASED_CUSTOMIZATIONS)

        val dailyLogin = DailyLoginState(
            lastClaimEpochDay = safeLong(KEY_DAILY_LAST_CLAIM_DAY, -1L),
            streakDay = safeInt(KEY_DAILY_STREAK_DAY, 0).coerceIn(0, 7)
        )

        val lastMissionDay = safeLong(KEY_LAST_MISSION_DAY, -1L)
        val lastChallengeWeek = safeLong(KEY_LAST_CHALLENGE_WEEK, -1L)
        val dailyMissions = decodeMissions(safeString(KEY_DAILY_MISSIONS, ""))
        val weeklyChallenges = decodeMissions(safeString(KEY_WEEKLY_CHALLENGES, ""))
        val achievements = decodeAchievements(safeString(KEY_ACHIEVEMENTS, ""))

        val baseState = GameUiState(
            bestScore = bestScore,
            bestDistanceMeters = bestDistanceMeters,
            coins = coins,
            selectedCarId = selectedCarId,
            unlockedCarIds = unlockedCars,
            selectedMapId = selectedMapId,
            unlockedMapIds = unlockedMaps,
            selectedMode = selectedMode,
            selectedCareerStage = selectedCareerStage,
            highestCareerStageCompleted = highestCareer,
            selectedWeather = selectedWeather,
            selectedTimeOfDay = selectedTime,
            freeDriveTraffic = freeDriveTraffic,
            carCustomizations = customizations,
            purchasedCustomizationKeys = purchasedKeys,
            settings = settings,
            totalDistanceMeters = safeLong(KEY_TOTAL_DISTANCE, 0L).coerceAtLeast(0L),
            totalRacesPlayed = safeInt(KEY_TOTAL_RACES, 0).coerceAtLeast(0),
            totalNearMisses = safeInt(KEY_TOTAL_NEAR_MISSES, 0).coerceAtLeast(0),
            totalOvertakes = safeInt(KEY_TOTAL_OVERTAKES, 0).coerceAtLeast(0),
            totalCoinsEarnedAllTime = safeInt(KEY_TOTAL_COINS_EARNED, coins).coerceAtLeast(0),
            maxSpeedReachedKmh = safeInt(KEY_MAX_SPEED_REACHED, 0).coerceAtLeast(0),
            dailyLoginState = dailyLogin,
            lastMissionEpochDay = lastMissionDay,
            lastChallengeEpochWeek = lastChallengeWeek,
            dailyMissions = dailyMissions,
            weeklyChallenges = weeklyChallenges,
            achievements = achievements
        )

        val synced = MissionsEngine.syncDateState(baseState, todayEpochDay)
        if (synced.lastMissionEpochDay != baseState.lastMissionEpochDay ||
            synced.lastChallengeEpochWeek != baseState.lastChallengeEpochWeek ||
            synced.dailyMissions != baseState.dailyMissions ||
            synced.weeklyChallenges != baseState.weeklyChallenges
        ) {
            saveProgressionState(synced)
        }
        return synced
    }

    fun saveSelectedCar(carId: String) {
        prefs.edit().putString(KEY_SELECTED_CAR, carId).apply()
    }

    fun saveUnlockedCars(unlockedCarIds: Set<String>) {
        prefs.edit().putStringSet(KEY_UNLOCKED_CARS, HashSet(unlockedCarIds)).apply()
    }

    fun saveSelectedMap(mapId: String) {
        prefs.edit().putString(KEY_SELECTED_MAP, mapId).apply()
    }

    fun saveUnlockedMaps(unlockedMapIds: Set<String>) {
        prefs.edit().putStringSet(KEY_UNLOCKED_MAPS, HashSet(unlockedMapIds)).apply()
    }

    fun saveModeAndEnvironment(state: GameUiState) {
        prefs.edit()
            .putString(KEY_SELECTED_MODE, state.selectedMode.name)
            .putInt(KEY_SELECTED_CAREER_STAGE, state.selectedCareerStage)
            .putInt(KEY_HIGHEST_CAREER_STAGE, state.highestCareerStageCompleted)
            .putString(KEY_SELECTED_WEATHER, state.selectedWeather.name)
            .putString(KEY_SELECTED_TIME_OF_DAY, state.selectedTimeOfDay.name)
            .putString(KEY_FREE_DRIVE_TRAFFIC, state.freeDriveTraffic.name)
            .apply()
    }

    fun saveCustomizations(state: GameUiState) {
        prefs.edit()
            .putString(KEY_CAR_CUSTOMIZATIONS, encodeCustomizations(state.carCustomizations))
            .putStringSet(KEY_PURCHASED_CUSTOMIZATIONS, HashSet(state.purchasedCustomizationKeys))
            .apply()
    }

    fun saveProgressionState(state: GameUiState) {
        prefs.edit()
            .putInt(KEY_BEST_SCORE, state.bestScore.coerceAtLeast(0))
            .putInt(KEY_BEST_DISTANCE, state.bestDistanceMeters.coerceAtLeast(0))
            .putInt(KEY_COINS, state.coins.coerceAtLeast(0))
            .putInt(KEY_HIGHEST_CAREER_STAGE, state.highestCareerStageCompleted)
            .putInt(KEY_SELECTED_CAREER_STAGE, state.selectedCareerStage)
            .putLong(KEY_TOTAL_DISTANCE, state.totalDistanceMeters.coerceAtLeast(0L))
            .putInt(KEY_TOTAL_RACES, state.totalRacesPlayed.coerceAtLeast(0))
            .putInt(KEY_TOTAL_NEAR_MISSES, state.totalNearMisses.coerceAtLeast(0))
            .putInt(KEY_TOTAL_OVERTAKES, state.totalOvertakes.coerceAtLeast(0))
            .putInt(KEY_TOTAL_COINS_EARNED, state.totalCoinsEarnedAllTime.coerceAtLeast(0))
            .putInt(KEY_MAX_SPEED_REACHED, state.maxSpeedReachedKmh.coerceAtLeast(0))
            .putLong(KEY_DAILY_LAST_CLAIM_DAY, state.dailyLoginState.lastClaimEpochDay)
            .putInt(KEY_DAILY_STREAK_DAY, state.dailyLoginState.streakDay)
            .putLong(KEY_LAST_MISSION_DAY, state.lastMissionEpochDay)
            .putLong(KEY_LAST_CHALLENGE_WEEK, state.lastChallengeEpochWeek)
            .putString(KEY_DAILY_MISSIONS, encodeMissions(state.dailyMissions))
            .putString(KEY_WEEKLY_CHALLENGES, encodeMissions(state.weeklyChallenges))
            .putString(KEY_ACHIEVEMENTS, encodeAchievements(state.achievements))
            .apply()
    }

    fun saveSettings(settings: GameSettings) {
        prefs.edit()
            .putBoolean(KEY_SOUND_ENABLED, settings.soundEnabled)
            .putBoolean(KEY_MUSIC_ENABLED, settings.musicEnabled)
            .putBoolean(KEY_VIBRATION_ENABLED, settings.vibrationEnabled)
            .putString(KEY_CONTROL_SCHEME, settings.controlScheme.name)
            .putString(KEY_GRAPHICS_QUALITY, settings.graphicsQuality.name)
            .putFloat(KEY_SOUND_VOLUME, settings.soundVolume.coerceIn(0f, 1f))
            .putFloat(KEY_MUSIC_VOLUME, settings.musicVolume.coerceIn(0f, 1f))
            .putFloat(KEY_STEERING_SENSITIVITY, settings.steeringSensitivity.coerceIn(0.6f, 1.5f))
            .putString(KEY_CONTROL_LAYOUT, settings.controlLayout.name)
            .putFloat(KEY_MASTER_VOLUME, settings.masterVolume.coerceIn(0f, 1f))
            .putFloat(KEY_ENGINE_VOLUME, settings.engineVolume.coerceIn(0f, 1f))
            .putBoolean(KEY_ENGINE_ENABLED, settings.engineEnabled)
            .putBoolean(KEY_MUSIC_ENGINE_MIX, settings.musicEngineMixEnabled)
            .putString(KEY_AUDIO_MIX_PRESET, settings.audioMixPreset.name)
            .putString(KEY_SELECTED_MUSIC_TRACK, settings.selectedMusicTrackId)
            .putString(KEY_CUSTOM_MUSIC_URI, settings.customMusicUri)
            .putString(KEY_CUSTOM_MUSIC_TITLE, settings.customMusicTitle)
            .apply()
    }

    fun saveBestScore(score: Int) {
        prefs.edit().putInt(KEY_BEST_SCORE, score.coerceAtLeast(0)).apply()
    }

    fun saveCoins(coins: Int) {
        prefs.edit().putInt(KEY_COINS, coins.coerceAtLeast(0)).apply()
    }

    fun resetProgress() {
        prefs.edit()
            .putInt(KEY_BEST_SCORE, 0)
            .putInt(KEY_BEST_DISTANCE, 0)
            .putInt(KEY_COINS, 0)
            .putString(KEY_SELECTED_CAR, "taju_redline")
            .putStringSet(KEY_UNLOCKED_CARS, HashSet(defaultUnlockedCars))
            .putString(KEY_SELECTED_MAP, "city_highway")
            .putStringSet(KEY_UNLOCKED_MAPS, HashSet(defaultUnlockedMaps))
            .putString(KEY_SELECTED_MODE, GameMode.ENDLESS.name)
            .putInt(KEY_SELECTED_CAREER_STAGE, 1)
            .putInt(KEY_HIGHEST_CAREER_STAGE, 0)
            .putString(KEY_SELECTED_WEATHER, WeatherType.SUNNY.name)
            .putString(KEY_SELECTED_TIME_OF_DAY, TimeOfDay.DAY.name)
            .putString(KEY_FREE_DRIVE_TRAFFIC, TrafficDensity.NORMAL.name)
            .remove(KEY_CAR_CUSTOMIZATIONS)
            .remove(KEY_PURCHASED_CUSTOMIZATIONS)
            .putLong(KEY_TOTAL_DISTANCE, 0L)
            .putInt(KEY_TOTAL_RACES, 0)
            .putInt(KEY_TOTAL_NEAR_MISSES, 0)
            .putInt(KEY_TOTAL_OVERTAKES, 0)
            .putInt(KEY_TOTAL_COINS_EARNED, 0)
            .putInt(KEY_MAX_SPEED_REACHED, 0)
            .putLong(KEY_DAILY_LAST_CLAIM_DAY, -1L)
            .putInt(KEY_DAILY_STREAK_DAY, 0)
            .putLong(KEY_LAST_MISSION_DAY, -1L)
            .putLong(KEY_LAST_CHALLENGE_WEEK, -1L)
            .remove(KEY_DAILY_MISSIONS)
            .remove(KEY_WEEKLY_CHALLENGES)
            .remove(KEY_ACHIEVEMENTS)
            .apply()
    }

    private fun encodeCustomizations(map: Map<String, CarCustomization>): String {
        val entries = map.entries.joinToString(",") { (carId, custom) ->
            val obj = listOf(
                "\"paintId\":${jsonStr(custom.paintId)}",
                "\"rimStyle\":${jsonStr(custom.rimStyle.name)}",
                "\"spoiler\":${jsonStr(custom.spoilerOverride?.name ?: "")}",
                "\"neon\":${jsonStr(custom.neonColor.name)}",
                "\"tint\":${jsonStr(custom.windowTint.name)}",
                "\"eng\":${custom.engineLevel}",
                "\"brk\":${custom.brakeLevel}",
                "\"hdl\":${custom.handlingLevel}",
                "\"n2o\":${custom.nitroLevel}"
            ).joinToString(",", "{", "}")
            "${jsonStr(carId)}:$obj"
        }
        return "{$entries}"
    }

    private fun decodeCustomizations(raw: String): Map<String, CarCustomization> {
        if (raw.isBlank()) return emptyMap()
        return runCatching {
            val root = MiniJson.parseObject(raw) ?: return emptyMap()
            val result = mutableMapOf<String, CarCustomization>()
            for ((carId, value) in root) {
                @Suppress("UNCHECKED_CAST")
                val obj = value as? Map<String, Any?> ?: continue
                val spoilerName = obj["spoiler"] as? String ?: ""
                val spoiler = if (spoilerName.isNotBlank()) {
                    SpoilerStyle.entries.firstOrNull { it.name == spoilerName }
                } else {
                    null
                }
                result[carId] = CarCustomization(
                    paintId = (obj["paintId"] as? String).orEmpty().ifBlank { "stock" },
                    rimStyle = enumOrDefault(obj["rimStyle"] as? String ?: RimStyle.STOCK.name, RimStyle.STOCK),
                    spoilerOverride = spoiler,
                    neonColor = enumOrDefault(obj["neon"] as? String ?: NeonColor.NONE.name, NeonColor.NONE),
                    windowTint = enumOrDefault(obj["tint"] as? String ?: WindowTint.CLEAR.name, WindowTint.CLEAR),
                    engineLevel = (obj["eng"] as? Number)?.toInt()?.coerceIn(0, CustomizationCatalog.MAX_UPGRADE_LEVEL) ?: 0,
                    brakeLevel = (obj["brk"] as? Number)?.toInt()?.coerceIn(0, CustomizationCatalog.MAX_UPGRADE_LEVEL) ?: 0,
                    handlingLevel = (obj["hdl"] as? Number)?.toInt()?.coerceIn(0, CustomizationCatalog.MAX_UPGRADE_LEVEL) ?: 0,
                    nitroLevel = (obj["n2o"] as? Number)?.toInt()?.coerceIn(0, CustomizationCatalog.MAX_UPGRADE_LEVEL) ?: 0
                )
            }
            result
        }.getOrDefault(emptyMap())
    }

    private fun encodeMissions(items: List<MissionProgressItem>): String {
        val objects = items.joinToString(",") { item ->
            listOf(
                "\"id\":${jsonStr(item.id)}",
                "\"title\":${jsonStr(item.title)}",
                "\"desc\":${jsonStr(item.description)}",
                "\"metric\":${jsonStr(item.metric.name)}",
                "\"target\":${item.target}",
                "\"progress\":${item.progress}",
                "\"reward\":${item.rewardCoins}",
                "\"claimed\":${item.isClaimed}"
            ).joinToString(",", "{", "}")
        }
        return "[$objects]"
    }

    private fun decodeMissions(raw: String): List<MissionProgressItem> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = MiniJson.parseArray(raw) ?: return emptyList()
            buildList {
                arr.forEachIndexed { i, elem ->
                    @Suppress("UNCHECKED_CAST")
                    val obj = elem as? Map<String, Any?> ?: return@forEachIndexed
                    val metricName = obj["metric"] as? String ?: MissionMetric.DISTANCE_METERS.name
                    val metric = enumOrDefault(metricName, MissionMetric.DISTANCE_METERS)
                    add(
                        MissionProgressItem(
                            id = obj["id"] as? String ?: "m_$i",
                            title = obj["title"] as? String ?: "Mission",
                            description = obj["desc"] as? String ?: "",
                            metric = metric,
                            target = ((obj["target"] as? Number)?.toInt() ?: 1).coerceAtLeast(1),
                            progress = ((obj["progress"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
                            rewardCoins = ((obj["reward"] as? Number)?.toInt() ?: 100).coerceAtLeast(0),
                            isClaimed = obj["claimed"] as? Boolean ?: false
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeAchievements(items: List<AchievementItem>): String {
        val objects = items.joinToString(",") { item ->
            listOf(
                "\"id\":${jsonStr(item.id)}",
                "\"progress\":${item.progress}",
                "\"unlocked\":${item.isUnlocked}",
                "\"claimed\":${item.isClaimed}"
            ).joinToString(",", "{", "}")
        }
        return "[$objects]"
    }

    private fun decodeAchievements(raw: String): List<AchievementItem> {
        if (raw.isBlank()) return MissionsEngine.defaultAchievements()
        val parsed = runCatching {
            val arr = MiniJson.parseArray(raw) ?: return MissionsEngine.defaultAchievements()
            val map = mutableMapOf<String, Triple<Int, Boolean, Boolean>>()
            for (elem in arr) {
                @Suppress("UNCHECKED_CAST")
                val obj = elem as? Map<String, Any?> ?: continue
                val id = obj["id"] as? String ?: ""
                if (id.isNotBlank()) {
                    map[id] = Triple(
                        ((obj["progress"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
                        obj["unlocked"] as? Boolean ?: false,
                        obj["claimed"] as? Boolean ?: false
                    )
                }
            }
            MissionsEngine.defaultAchievements().map { tpl ->
                val saved = map[tpl.id]
                if (saved != null) {
                    tpl.copy(
                        progress = saved.first.coerceAtMost(tpl.target),
                        isUnlocked = saved.second || saved.first >= tpl.target,
                        isClaimed = saved.third
                    )
                } else {
                    tpl
                }
            }
        }
        return parsed.getOrDefault(MissionsEngine.defaultAchievements())
    }

    private fun jsonStr(value: String): String {
        val sb = StringBuilder(value.length + 2)
        sb.append('"')
        for (ch in value) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> sb.append(ch)
            }
        }
        sb.append('"')
        return sb.toString()
    }

    private fun safeInt(key: String, default: Int): Int =
        runCatching { prefs.getInt(key, default) }.getOrDefault(default)

    private fun safeLong(key: String, default: Long): Long =
        runCatching { prefs.getLong(key, default) }.getOrDefault(default)

    private fun safeFloat(key: String, default: Float): Float =
        runCatching { prefs.getFloat(key, default) }.getOrDefault(default)

    private fun safeBoolean(key: String, default: Boolean): Boolean =
        runCatching { prefs.getBoolean(key, default) }.getOrDefault(default)

    private fun safeString(key: String, default: String): String =
        runCatching { prefs.getString(key, default) ?: default }.getOrDefault(default)

    private fun safeNullableString(key: String): String? =
        runCatching { prefs.getString(key, null)?.takeIf { it.isNotBlank() } }.getOrNull()

    private fun safeStringSet(key: String): Set<String> =
        runCatching { prefs.getStringSet(key, null)?.toSet() ?: emptySet() }.getOrDefault(emptySet())

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, default: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: default

    companion object {
        private const val PREFS_NAME = "taju_car_racing_storage"
        private const val KEY_BEST_SCORE = "best_score"
        private const val KEY_BEST_DISTANCE = "best_distance_meters"
        private const val KEY_COINS = "coin_balance"
        private const val KEY_SELECTED_CAR = "selected_car_id"
        private const val KEY_UNLOCKED_CARS = "unlocked_car_ids"
        private const val KEY_SELECTED_MAP = "selected_map_id"
        private const val KEY_UNLOCKED_MAPS = "unlocked_map_ids"
        private const val KEY_SOUND_ENABLED = "setting_sound"
        private const val KEY_MUSIC_ENABLED = "setting_music"
        private const val KEY_VIBRATION_ENABLED = "setting_vibration"
        private const val KEY_CONTROL_SCHEME = "setting_control_scheme"
        private const val KEY_GRAPHICS_QUALITY = "setting_graphics_quality"
        private const val KEY_SOUND_VOLUME = "setting_sound_volume"
        private const val KEY_MUSIC_VOLUME = "setting_music_volume"
        private const val KEY_MASTER_VOLUME = "setting_master_volume"
        private const val KEY_ENGINE_VOLUME = "setting_engine_volume"
        private const val KEY_ENGINE_ENABLED = "setting_engine_enabled"
        private const val KEY_MUSIC_ENGINE_MIX = "setting_music_engine_mix"
        private const val KEY_AUDIO_MIX_PRESET = "setting_audio_mix_preset"
        private const val KEY_SELECTED_MUSIC_TRACK = "setting_selected_music_track"
        private const val KEY_CUSTOM_MUSIC_URI = "setting_custom_music_uri"
        private const val KEY_CUSTOM_MUSIC_TITLE = "setting_custom_music_title"
        private const val KEY_STEERING_SENSITIVITY = "setting_steering_sensitivity"
        private const val KEY_CONTROL_LAYOUT = "setting_control_layout"
        private const val KEY_SELECTED_MODE = "selected_mode"
        private const val KEY_SELECTED_CAREER_STAGE = "selected_career_stage"
        private const val KEY_HIGHEST_CAREER_STAGE = "highest_career_stage"
        private const val KEY_SELECTED_WEATHER = "selected_weather"
        private const val KEY_SELECTED_TIME_OF_DAY = "selected_time_of_day"
        private const val KEY_FREE_DRIVE_TRAFFIC = "free_drive_traffic"
        private const val KEY_CAR_CUSTOMIZATIONS = "car_customizations_json"
        private const val KEY_PURCHASED_CUSTOMIZATIONS = "purchased_customization_keys"
        private const val KEY_TOTAL_DISTANCE = "total_distance_meters"
        private const val KEY_TOTAL_RACES = "total_races_played"
        private const val KEY_TOTAL_NEAR_MISSES = "total_near_misses"
        private const val KEY_TOTAL_OVERTAKES = "total_overtakes"
        private const val KEY_TOTAL_COINS_EARNED = "total_coins_earned_all_time"
        private const val KEY_MAX_SPEED_REACHED = "max_speed_reached_kmh"
        private const val KEY_DAILY_LAST_CLAIM_DAY = "daily_last_claim_day"
        private const val KEY_DAILY_STREAK_DAY = "daily_streak_day"
        private const val KEY_LAST_MISSION_DAY = "last_mission_day"
        private const val KEY_LAST_CHALLENGE_WEEK = "last_challenge_week"
        private const val KEY_DAILY_MISSIONS = "daily_missions_json"
        private const val KEY_WEEKLY_CHALLENGES = "weekly_challenges_json"
        private const val KEY_ACHIEVEMENTS = "achievements_json"
    }
}

private object MiniJson {
    fun parseObject(src: String): Map<String, Any?>? {
        val parser = Parser(src)
        val parsed = parser.parseValue()
        parser.skipWhitespace()
        return if (!parser.isAtEnd()) null else parsed as? Map<String, Any?>
    }

    fun parseArray(src: String): List<Any?>? {
        val parser = Parser(src)
        val parsed = parser.parseValue()
        parser.skipWhitespace()
        return if (!parser.isAtEnd()) null else parsed as? List<Any?>
    }

    private class Parser(private val s: String) {
        private var pos = 0

        fun isAtEnd(): Boolean = pos >= s.length

        fun skipWhitespace() {
            while (pos < s.length && s[pos].isWhitespace()) pos++
        }

        fun parseValue(): Any? {
            skipWhitespace()
            if (pos >= s.length) throw IllegalArgumentException("Unexpected end")
            return when (val ch = s[pos]) {
                '{' -> parseObject()
                '[' -> parseArray()
                '"' -> parseString()
                't', 'f' -> parseBoolean()
                'n' -> parseNull()
                '-', in '0'..'9' -> parseNumber()
                else -> throw IllegalArgumentException("Unexpected char: $ch")
            }
        }

        private fun parseObject(): Map<String, Any?> {
            pos++ // '{'
            val map = LinkedHashMap<String, Any?>()
            skipWhitespace()
            if (pos < s.length && s[pos] == '}') {
                pos++
                return map
            }
            while (true) {
                skipWhitespace()
                if (pos >= s.length || s[pos] != '"') throw IllegalArgumentException("Expected string key")
                val key = parseString()
                skipWhitespace()
                if (pos >= s.length || s[pos] != ':') throw IllegalArgumentException("Expected ':'")
                pos++
                val value = parseValue()
                map[key] = value
                skipWhitespace()
                if (pos >= s.length) throw IllegalArgumentException("Unterminated object")
                when (s[pos]) {
                    ',' -> pos++
                    '}' -> {
                        pos++
                        return map
                    }
                    else -> throw IllegalArgumentException("Expected ',' or '}'")
                }
            }
        }

        private fun parseArray(): List<Any?> {
            pos++ // '['
            val list = ArrayList<Any?>()
            skipWhitespace()
            if (pos < s.length && s[pos] == ']') {
                pos++
                return list
            }
            while (true) {
                list.add(parseValue())
                skipWhitespace()
                if (pos >= s.length) throw IllegalArgumentException("Unterminated array")
                when (s[pos]) {
                    ',' -> pos++
                    ']' -> {
                        pos++
                        return list
                    }
                    else -> throw IllegalArgumentException("Expected ',' or ']'")
                }
            }
        }

        private fun parseString(): String {
            pos++ // '"'
            val sb = StringBuilder()
            while (pos < s.length) {
                val ch = s[pos++]
                when (ch) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (pos >= s.length) throw IllegalArgumentException("Bad escape")
                        when (val esc = s[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                val hex = s.substring(pos, pos + 4)
                                sb.append(hex.toInt(16).toChar())
                                pos += 4
                            }
                            else -> throw IllegalArgumentException("Unknown escape: $esc")
                        }
                    }
                    else -> sb.append(ch)
                }
            }
            throw IllegalArgumentException("Unterminated string")
        }

        private fun parseBoolean(): Boolean {
            return if (s.startsWith("true", pos)) {
                pos += 4
                true
            } else if (s.startsWith("false", pos)) {
                pos += 5
                false
            } else {
                throw IllegalArgumentException("Invalid boolean")
            }
        }

        private fun parseNull(): Any? {
            if (s.startsWith("null", pos)) {
                pos += 4
                return null
            }
            throw IllegalArgumentException("Invalid null")
        }

        private fun parseNumber(): Number {
            val start = pos
            if (s[pos] == '-') pos++
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.' || s[pos] == 'e' || s[pos] == 'E' || s[pos] == '+' || s[pos] == '-')) {
                pos++
            }
            val token = s.substring(start, pos)
            return if ('.' in token || 'e' in token || 'E' in token) {
                token.toDouble()
            } else {
                token.toLong()
            }
        }
    }
}

