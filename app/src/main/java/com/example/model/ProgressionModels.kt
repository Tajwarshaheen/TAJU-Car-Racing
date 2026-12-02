package com.example.model

import androidx.compose.ui.graphics.Color
import java.util.TimeZone

object WeatherCatalog {
    fun compatibleWeatherFor(map: GameMap): List<WeatherType> = when (map.sceneryTheme) {
        SceneryTheme.DESERT_DUNES -> listOf(WeatherType.SUNNY, WeatherType.FOG)
        SceneryTheme.SNOW_ALPINE -> listOf(WeatherType.SNOW, WeatherType.FOG, WeatherType.SUNNY)
        SceneryTheme.NIGHT_METROPOLIS -> listOf(WeatherType.SUNNY, WeatherType.RAIN, WeatherType.FOG)
        else -> listOf(WeatherType.SUNNY, WeatherType.RAIN, WeatherType.FOG, WeatherType.SNOW)
    }

    fun resolveCompatibleWeather(map: GameMap, desired: WeatherType): WeatherType {
        val supported = compatibleWeatherFor(map)
        return if (desired in supported) desired else supported.first()
    }

    fun compatibleTimeOfDayFor(map: GameMap): List<TimeOfDay> = when (map.sceneryTheme) {
        SceneryTheme.NIGHT_METROPOLIS -> listOf(TimeOfDay.NIGHT, TimeOfDay.DYNAMIC_CYCLE)
        else -> listOf(TimeOfDay.DAY, TimeOfDay.NIGHT, TimeOfDay.DYNAMIC_CYCLE)
    }

    fun resolveCompatibleTime(map: GameMap, desired: TimeOfDay): TimeOfDay {
        val supported = compatibleTimeOfDayFor(map)
        return if (desired in supported) desired else supported.first()
    }
}

object CareerCatalog {
    val stages: List<CareerStage> = listOf(
        CareerStage(1, "City Warmup", "city_highway", WeatherType.SUNNY, TimeOfDay.DAY, 900, 48f, 0.85f, 180),
        CareerStage(2, "Evening Express", "city_highway", WeatherType.FOG, TimeOfDay.DYNAMIC_CYCLE, 1200, 52f, 0.95f, 240),
        CareerStage(3, "Canyon Heat", "desert_highway", WeatherType.SUNNY, TimeOfDay.DAY, 1450, 56f, 1.00f, 300),
        CareerStage(4, "Alpine Switchback", "mountain_road", WeatherType.RAIN, TimeOfDay.DAY, 1650, 62f, 1.05f, 380),
        CareerStage(5, "Timberline Mist", "forest_road", WeatherType.FOG, TimeOfDay.DAY, 1850, 64f, 1.10f, 460),
        CareerStage(6, "Monsoon Coast", "coastal_highway", WeatherType.RAIN, TimeOfDay.DYNAMIC_CYCLE, 2100, 68f, 1.15f, 550),
        CareerStage(7, "Blizzard Pass", "snow_road", WeatherType.SNOW, TimeOfDay.DAY, 2300, 72f, 1.20f, 650),
        CareerStage(8, "Midnight Rush", "night_highway", WeatherType.SUNNY, TimeOfDay.NIGHT, 2600, 74f, 1.25f, 780),
        CareerStage(9, "Storm Surge", "coastal_highway", WeatherType.RAIN, TimeOfDay.NIGHT, 2900, 78f, 1.32f, 920),
        CareerStage(10, "Apex Finale", "night_highway", WeatherType.RAIN, TimeOfDay.NIGHT, 3400, 84f, 1.40f, 1250)
    )

    fun getStage(stageNumber: Int): CareerStage {
        return stages.firstOrNull { it.stageNumber == stageNumber } ?: stages.first()
    }
}

object CustomizationCatalog {
    const val MAX_UPGRADE_LEVEL = 5

    val paints: List<PaintFinish> = listOf(
        PaintFinish("stock", "Factory Stock", Color.Transparent, Color.Transparent, Color.Transparent, 0),
        PaintFinish("corsa_red", "Corsa Rosso", Color(0xFFDC2626), Color(0xFF0F172A), Color(0xFFF8FAFC), 160),
        PaintFinish("electric_blue", "Cobalt Surge", Color(0xFF2563EB), Color(0xFF090D16), Color(0xFF22D3EE), 180),
        PaintFinish("emerald_gt", "British Emerald", Color(0xFF059669), Color(0xFF111827), Color(0xFFFACC15), 200),
        PaintFinish("solar_amber", "Solar Flare", Color(0xFFF59E0B), Color(0xFF18181B), Color(0xFF0F172A), 220),
        PaintFinish("stealth_matte", "Stealth Graphite", Color(0xFF334155), Color(0xFF020617), Color(0xFFFF3B30), 250),
        PaintFinish("arctic_pearl", "Arctic Pearl", Color(0xFFF1F5F9), Color(0xFF0F172A), Color(0xFF2563EB), 260),
        PaintFinish("hyper_violet", "Hyper Violet", Color(0xFF7C3AED), Color(0xFF09090B), Color(0xFF38BDF8), 320)
    )

    fun getPaint(id: String): PaintFinish = paints.firstOrNull { it.id == id } ?: paints.first()

    fun allowedSpoilersFor(car: RaceCar): List<SpoilerStyle> = when (car.bodyStyle) {
        CarBodyStyle.PERFORMANCE_SUV -> listOf(SpoilerStyle.NONE, SpoilerStyle.LIP, SpoilerStyle.ROOF_RACK)
        else -> listOf(SpoilerStyle.NONE, SpoilerStyle.LIP, SpoilerStyle.GT_WING)
    }

    fun upgradeCost(type: UpgradeType, currentLevel: Int): Int {
        if (currentLevel >= MAX_UPGRADE_LEVEL) return 0
        return type.baseCost + currentLevel * 140
    }

    fun optionKey(carId: String, category: String, itemId: String): String = "$carId:$category:$itemId"
}

object MissionsEngine {
    val DAILY_LOGIN_REWARDS = listOf(100, 150, 225, 300, 400, 550, 800)

    fun currentEpochDay(
        nowMillis: Long = System.currentTimeMillis(),
        offsetMillis: Int = TimeZone.getDefault().getOffset(nowMillis)
    ): Long {
        return ((nowMillis + offsetMillis) / 86_400_000L).coerceAtLeast(0L)
    }

    private data class MissionTemplate(
        val id: String,
        val title: String,
        val description: String,
        val metric: MissionMetric,
        val target: Int,
        val rewardCoins: Int
    )

    private val dailyPool = listOf(
        MissionTemplate("d_dist_1500", "Highway Sprint", "Drive 1,500m across any mode", MissionMetric.DISTANCE_METERS, 1500, 140),
        MissionTemplate("d_coins_15", "Gold Rush", "Collect 15 track coins", MissionMetric.COINS_COLLECTED, 15, 130),
        MissionTemplate("d_nearmiss_6", "Razor Edge", "Perform 6 near-miss passes", MissionMetric.NEAR_MISSES, 6, 175),
        MissionTemplate("d_overtake_18", "Lane Weaver", "Overtake 18 traffic vehicles", MissionMetric.OVERTAKES, 18, 160),
        MissionTemplate("d_races_2", "Track Regular", "Finish 2 race runs", MissionMetric.RACES_COMPLETED, 2, 150),
        MissionTemplate("d_nitro_8", "Boost Junkie", "Use Nitro boost for 8 seconds", MissionMetric.NITRO_SECONDS, 8, 165)
    )

    private val weeklyPool = listOf(
        MissionTemplate("w_dist_12000", "Endurance Tour", "Drive 12,000m total this week", MissionMetric.DISTANCE_METERS, 12000, 550),
        MissionTemplate("w_nearmiss_35", "Daredevil Driver", "Execute 35 near-misses this week", MissionMetric.NEAR_MISSES, 35, 620),
        MissionTemplate("w_overtake_90", "Highway King", "Overtake 90 vehicles this week", MissionMetric.OVERTAKES, 90, 600),
        MissionTemplate("w_coins_80", "Vault Collector", "Collect 80 track coins this week", MissionMetric.COINS_COLLECTED, 80, 520)
    )

    fun generateDailyMissions(epochDay: Long): List<MissionProgressItem> {
        val start = ((epochDay % dailyPool.size) + dailyPool.size).toInt() % dailyPool.size
        return (0 until 3).map { offset ->
            val tpl = dailyPool[(start + offset * 2) % dailyPool.size]
            MissionProgressItem(
                id = "${tpl.id}_$epochDay",
                title = tpl.title,
                description = tpl.description,
                metric = tpl.metric,
                target = tpl.target,
                progress = 0,
                rewardCoins = tpl.rewardCoins
            )
        }
    }

    fun generateWeeklyChallenges(epochWeek: Long): List<MissionProgressItem> {
        val start = ((epochWeek % weeklyPool.size) + weeklyPool.size).toInt() % weeklyPool.size
        return (0 until 3).map { offset ->
            val tpl = weeklyPool[(start + offset) % weeklyPool.size]
            MissionProgressItem(
                id = "${tpl.id}_$epochWeek",
                title = tpl.title,
                description = tpl.description,
                metric = tpl.metric,
                target = tpl.target,
                progress = 0,
                rewardCoins = tpl.rewardCoins
            )
        }
    }

    fun defaultAchievements(): List<AchievementItem> = listOf(
        AchievementItem("ach_first_run", "Green Flag", "Complete your first race run", target = 1, rewardCoins = 150),
        AchievementItem("ach_speed_240", "Velocity 240", "Reach 240 KM/H in a race", target = 240, rewardCoins = 250),
        AchievementItem("ach_dist_10k", "Road Warrior", "Accumulate 10,000m total distance", target = 10000, rewardCoins = 350),
        AchievementItem("ach_nearmiss_30", "Close Call Pro", "Land 30 total near-misses", target = 30, rewardCoins = 400),
        AchievementItem("ach_cars_5", "Garage Builder", "Unlock 5 cars in your garage", target = 5, rewardCoins = 350),
        AchievementItem("ach_maps_4", "Touring Pro", "Unlock 4 highway tracks", target = 4, rewardCoins = 350),
        AchievementItem("ach_career_5", "Stage Contender", "Complete Career Stage 5", target = 5, rewardCoins = 500),
        AchievementItem("ach_tuner_max", "Master Tuner", "Max out any performance upgrade (Lv.5)", target = 5, rewardCoins = 450)
    )

    fun syncDateState(state: GameUiState, todayEpochDay: Long): GameUiState {
        if (todayEpochDay < 0L) return state
        val effectiveWeek = todayEpochDay / 7L
        val nextDaily = if (state.dailyMissions.isEmpty() || todayEpochDay > state.lastMissionEpochDay) {
            generateDailyMissions(todayEpochDay)
        } else {
            state.dailyMissions
        }
        val nextDailyDay = if (todayEpochDay > state.lastMissionEpochDay) todayEpochDay else state.lastMissionEpochDay

        val nextWeekly = if (state.weeklyChallenges.isEmpty() || effectiveWeek > state.lastChallengeEpochWeek) {
            generateWeeklyChallenges(effectiveWeek)
        } else {
            state.weeklyChallenges
        }
        val nextWeeklyWeek = if (effectiveWeek > state.lastChallengeEpochWeek) effectiveWeek else state.lastChallengeEpochWeek

        val nextAchievements = mergeDefaultAchievements(state.achievements)
        return state.copy(
            lastMissionEpochDay = nextDailyDay,
            lastChallengeEpochWeek = nextWeeklyWeek,
            dailyMissions = nextDaily,
            weeklyChallenges = nextWeekly,
            achievements = nextAchievements
        )
    }

    fun mergeDefaultAchievements(existing: List<AchievementItem>): List<AchievementItem> {
        val byId = existing.associateBy { it.id }
        return defaultAchievements().map { template ->
            val saved = byId[template.id]
            if (saved != null) {
                template.copy(
                    progress = saved.progress.coerceAtLeast(0),
                    isUnlocked = saved.isUnlocked || saved.progress >= template.target,
                    isClaimed = saved.isClaimed
                )
            } else {
                template
            }
        }
    }

    fun claimDailyLogin(state: GameUiState, todayEpochDay: Long): GameUiState {
        val login = state.dailyLoginState
        if (!login.canClaimToday(todayEpochDay)) return state
        val claimedDay = login.nextDayIndex(todayEpochDay)
        val reward = DAILY_LOGIN_REWARDS[(claimedDay - 1).coerceIn(0, DAILY_LOGIN_REWARDS.lastIndex)]
        return state.copy(
            coins = (state.coins + reward).coerceAtLeast(0),
            totalCoinsEarnedAllTime = state.totalCoinsEarnedAllTime + reward,
            dailyLoginState = DailyLoginState(
                lastClaimEpochDay = todayEpochDay,
                streakDay = claimedDay
            ),
            newlyCompletedNotifications = listOf("Daily Reward Day $claimedDay: +$reward Coins!")
        )
    }

    fun claimMission(state: GameUiState, missionId: String, isWeekly: Boolean): GameUiState {
        val list = if (isWeekly) state.weeklyChallenges else state.dailyMissions
        var reward = 0
        var changed = false
        val updatedList = list.map { item ->
            if (item.id == missionId && item.canClaim) {
                reward = item.rewardCoins
                changed = true
                item.copy(isClaimed = true)
            } else {
                item
            }
        }
        if (!changed) return state
        return if (isWeekly) {
            state.copy(
                coins = (state.coins + reward).coerceAtLeast(0),
                totalCoinsEarnedAllTime = state.totalCoinsEarnedAllTime + reward,
                weeklyChallenges = updatedList
            )
        } else {
            state.copy(
                coins = (state.coins + reward).coerceAtLeast(0),
                totalCoinsEarnedAllTime = state.totalCoinsEarnedAllTime + reward,
                dailyMissions = updatedList
            )
        }
    }

    fun claimAchievement(state: GameUiState, achievementId: String): GameUiState {
        var reward = 0
        var changed = false
        val updated = state.achievements.map { item ->
            if (item.id == achievementId && item.canClaim) {
                reward = item.rewardCoins
                changed = true
                item.copy(isClaimed = true)
            } else {
                item
            }
        }
        if (!changed) return state
        return state.copy(
            coins = (state.coins + reward).coerceAtLeast(0),
            totalCoinsEarnedAllTime = state.totalCoinsEarnedAllTime + reward,
            achievements = updated
        )
    }

    fun applyProgressUpdates(
        state: GameUiState,
        distanceMeters: Int,
        coinsEarned: Int,
        nearMisses: Int,
        overtakes: Int,
        nitroSeconds: Int,
        maxSpeedKmh: Int,
        todayEpochDay: Long
    ): GameUiState {
        val synced = syncDateState(state, todayEpochDay)
        val notifications = mutableListOf<String>()

        fun updateMissionList(items: List<MissionProgressItem>, prefix: String): List<MissionProgressItem> {
            return items.map { item ->
                if (item.isCompleted) {
                    item
                } else {
                    val delta = when (item.metric) {
                        MissionMetric.DISTANCE_METERS -> distanceMeters.coerceAtLeast(0)
                        MissionMetric.COINS_COLLECTED -> coinsEarned.coerceAtLeast(0)
                        MissionMetric.NEAR_MISSES -> nearMisses.coerceAtLeast(0)
                        MissionMetric.OVERTAKES -> overtakes.coerceAtLeast(0)
                        MissionMetric.RACES_COMPLETED -> 1
                        MissionMetric.NITRO_SECONDS -> nitroSeconds.coerceAtLeast(0)
                    }
                    val nextProgress = (item.progress + delta).coerceAtMost(item.target)
                    val updated = item.copy(progress = nextProgress)
                    if (!item.isCompleted && updated.isCompleted) {
                        notifications.add("$prefix Complete: ${item.title} (+${item.rewardCoins}c)")
                    }
                    updated
                }
            }
        }

        val updatedDaily = updateMissionList(synced.dailyMissions, "Mission")
        val updatedWeekly = updateMissionList(synced.weeklyChallenges, "Challenge")

        val nextTotalRaces = synced.totalRacesPlayed
        val nextTotalDist = synced.totalDistanceMeters.toInt().coerceAtLeast(0)
        val nextTotalNearMisses = synced.totalNearMisses
        val nextMaxSpeed = maxOf(synced.maxSpeedReachedKmh, maxSpeedKmh)
        val maxUpgradeLevel = synced.carCustomizations.values.maxOfOrNull {
            maxOf(it.engineLevel, it.brakeLevel, it.handlingLevel, it.nitroLevel)
        } ?: 0

        val updatedAchievements = synced.achievements.map { ach ->
            val rawProgress = when (ach.id) {
                "ach_first_run" -> nextTotalRaces
                "ach_speed_240" -> nextMaxSpeed
                "ach_dist_10k" -> nextTotalDist
                "ach_nearmiss_30" -> nextTotalNearMisses
                "ach_cars_5" -> synced.unlockedCarIds.size
                "ach_maps_4" -> synced.unlockedMapIds.size
                "ach_career_5" -> synced.highestCareerStageCompleted
                "ach_tuner_max" -> maxUpgradeLevel
                else -> ach.progress
            }
            val nextProg = maxOf(ach.progress, rawProgress).coerceAtMost(ach.target)
            val nowUnlocked = ach.isUnlocked || nextProg >= ach.target
            if (!ach.isUnlocked && nowUnlocked) {
                notifications.add("Achievement Unlocked: ${ach.title} (+${ach.rewardCoins}c)")
            }
            ach.copy(progress = nextProg, isUnlocked = nowUnlocked)
        }

        return synced.copy(
            dailyMissions = updatedDaily,
            weeklyChallenges = updatedWeekly,
            achievements = updatedAchievements,
            newlyCompletedNotifications = notifications
        )
    }

    fun evaluateCollectionAchievements(state: GameUiState): GameUiState {
        val maxUpgradeLevel = state.carCustomizations.values.maxOfOrNull {
            maxOf(it.engineLevel, it.brakeLevel, it.handlingLevel, it.nitroLevel)
        } ?: 0
        val notifications = mutableListOf<String>()
        val updated = mergeDefaultAchievements(state.achievements).map { ach ->
            val raw = when (ach.id) {
                "ach_cars_5" -> state.unlockedCarIds.size
                "ach_maps_4" -> state.unlockedMapIds.size
                "ach_tuner_max" -> maxUpgradeLevel
                else -> ach.progress
            }
            val nextProg = maxOf(ach.progress, raw).coerceAtMost(ach.target)
            val unlocked = ach.isUnlocked || nextProg >= ach.target
            if (!ach.isUnlocked && unlocked) {
                notifications.add("Achievement Unlocked: ${ach.title} (+${ach.rewardCoins}c)")
            }
            ach.copy(progress = nextProg, isUnlocked = unlocked)
        }
        return state.copy(
            achievements = updated,
            newlyCompletedNotifications = if (notifications.isEmpty()) state.newlyCompletedNotifications else notifications
        )
    }
}
