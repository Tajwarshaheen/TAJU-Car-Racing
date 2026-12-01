package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.R

object MapCatalog {
    val maps: List<GameMap> = listOf(
        GameMap(
            id = "city_highway",
            name = "City Highway",
            subtitle = "Modern city skyline, streetlights & express lanes",
            difficulty = MapDifficulty.EASY,
            sceneryTheme = SceneryTheme.CITY_SKYLINE,
            isNight = false,
            roadCurvatureStrength = 0.22f,
            skyTop = Color(0xFF0A1D47),
            skyMid = Color(0xFF1D4ED8),
            skyHorizon = Color(0xFFBAE6FD),
            sunOrMoonColor = Color(0xFFFFF7D6),
            mountainBackColor = Color(0xFF1E3A5F),
            mountainFrontColor = Color(0xFF111827),
            terrainLightColor = Color(0xFF1E293B),
            terrainDarkColor = Color(0xFF141B26),
            shoulderColor = Color(0xFF334155),
            roadTopColor = Color(0xFF262B36),
            roadBottomColor = Color(0xFF13161D),
            edgeLineColor = Color(0xFFFACC15),
            guardrailColor = Color(0xFF94A3B8),
            unlockCost = 0,
            defaultUnlocked = true
        ),
        GameMap(
            id = "desert_highway",
            name = "Desert Highway",
            subtitle = "Golden sand dunes, red canyons & dusty straights",
            difficulty = MapDifficulty.EASY,
            sceneryTheme = SceneryTheme.DESERT_DUNES,
            isNight = false,
            roadCurvatureStrength = 0.38f,
            skyTop = Color(0xFF7C2D12),
            skyMid = Color(0xFFEA580C),
            skyHorizon = Color(0xFFFDE68A),
            sunOrMoonColor = Color(0xFFFFEDD5),
            mountainBackColor = Color(0xFF9A3412),
            mountainFrontColor = Color(0xFF78350F),
            terrainLightColor = Color(0xFFD97706),
            terrainDarkColor = Color(0xFFB45309),
            shoulderColor = Color(0xFF92400E),
            roadTopColor = Color(0xFF362F2B),
            roadBottomColor = Color(0xFF1F1B18),
            edgeLineColor = Color(0xFFFDE047),
            guardrailColor = Color(0xFFD6D3D1),
            unlockCost = 350,
            defaultUnlocked = false
        ),
        GameMap(
            id = "mountain_road",
            name = "Mountain Road",
            subtitle = "Alpine cliffs, elevated bridges & sweeping bends",
            difficulty = MapDifficulty.MEDIUM,
            sceneryTheme = SceneryTheme.MOUNTAIN_CLIFFS,
            isNight = false,
            roadCurvatureStrength = 0.82f,
            skyTop = Color(0xFF0F172A),
            skyMid = Color(0xFF334155),
            skyHorizon = Color(0xFFCBD5E1),
            sunOrMoonColor = Color(0xFFF1F5F9),
            mountainBackColor = Color(0xFF334155),
            mountainFrontColor = Color(0xFF1E293B),
            terrainLightColor = Color(0xFF3F4E4F),
            terrainDarkColor = Color(0xFF2C3639),
            shoulderColor = Color(0xFF475569),
            roadTopColor = Color(0xFF272C35),
            roadBottomColor = Color(0xFF161920),
            edgeLineColor = Color(0xFFF59E0B),
            guardrailColor = Color(0xFFCBD5E1),
            unlockCost = 600,
            defaultUnlocked = false
        ),
        GameMap(
            id = "forest_road",
            name = "Forest Road",
            subtitle = "Dense timberland, emerald shade & winding tarmac",
            difficulty = MapDifficulty.MEDIUM,
            sceneryTheme = SceneryTheme.FOREST_WOODS,
            isNight = false,
            roadCurvatureStrength = 0.65f,
            skyTop = Color(0xFF064E3B),
            skyMid = Color(0xFF0F766E),
            skyHorizon = Color(0xFFA7F3D0),
            sunOrMoonColor = Color(0xFFFEF3C7),
            mountainBackColor = Color(0xFF065F46),
            mountainFrontColor = Color(0xFF022C22),
            terrainLightColor = Color(0xFF1A4D2E),
            terrainDarkColor = Color(0xFF11351F),
            shoulderColor = Color(0xFF2F3E34),
            roadTopColor = Color(0xFF222A27),
            roadBottomColor = Color(0xFF111614),
            edgeLineColor = Color(0xFFFACC15),
            guardrailColor = Color(0xFFA16207),
            unlockCost = 850,
            defaultUnlocked = false
        ),
        GameMap(
            id = "coastal_highway",
            name = "Coastal Highway",
            subtitle = "Ocean horizon, coastal palms & sunlit sea bridges",
            difficulty = MapDifficulty.HARD,
            sceneryTheme = SceneryTheme.COASTAL_OCEAN,
            isNight = false,
            roadCurvatureStrength = 0.50f,
            skyTop = Color(0xFF0369A1),
            skyMid = Color(0xFF0EA5E9),
            skyHorizon = Color(0xFFE0F2FE),
            sunOrMoonColor = Color(0xFFFFFBEB),
            mountainBackColor = Color(0xFF0284C7),
            mountainFrontColor = Color(0xFF0E7490),
            terrainLightColor = Color(0xFF0284C7),
            terrainDarkColor = Color(0xFF0369A1),
            shoulderColor = Color(0xFFD6B98C),
            roadTopColor = Color(0xFF2B323C),
            roadBottomColor = Color(0xFF181D24),
            edgeLineColor = Color(0xFFFDE047),
            guardrailColor = Color(0xFFE2E8F0),
            unlockCost = 1100,
            defaultUnlocked = false
        ),
        GameMap(
            id = "snow_road",
            name = "Snow Road",
            subtitle = "Frozen alpine peaks, snow-laden pines & crisp air",
            difficulty = MapDifficulty.HARD,
            sceneryTheme = SceneryTheme.SNOW_ALPINE,
            isNight = false,
            roadCurvatureStrength = 0.70f,
            skyTop = Color(0xFF1E3A8A),
            skyMid = Color(0xFF64748B),
            skyHorizon = Color(0xFFE2E8F0),
            sunOrMoonColor = Color(0xFFFFFFFF),
            mountainBackColor = Color(0xFF94A3B8),
            mountainFrontColor = Color(0xFFCBD5E1),
            terrainLightColor = Color(0xFFE2E8F0),
            terrainDarkColor = Color(0xFFCBD5E1),
            shoulderColor = Color(0xFF94A3B8),
            roadTopColor = Color(0xFF334155),
            roadBottomColor = Color(0xFF1E293B),
            edgeLineColor = Color(0xFF38BDF8),
            guardrailColor = Color(0xFFF8FAFC),
            unlockCost = 1400,
            defaultUnlocked = false
        ),
        GameMap(
            id = "night_highway",
            name = "Night Highway",
            subtitle = "Midnight skyline, lit road markings & glowing lamps",
            difficulty = MapDifficulty.EXTREME,
            sceneryTheme = SceneryTheme.NIGHT_METROPOLIS,
            isNight = true,
            roadCurvatureStrength = 0.56f,
            skyTop = Color(0xFF02040A),
            skyMid = Color(0xFF090D1C),
            skyHorizon = Color(0xFF1E1B4B),
            sunOrMoonColor = Color(0xFFE2E8F0),
            mountainBackColor = Color(0xFF0F172A),
            mountainFrontColor = Color(0xFF05070E),
            terrainLightColor = Color(0xFF0C101B),
            terrainDarkColor = Color(0xFF070A12),
            shoulderColor = Color(0xFF1E293B),
            roadTopColor = Color(0xFF151926),
            roadBottomColor = Color(0xFF090B12),
            edgeLineColor = Color(0xFF22D3EE),
            guardrailColor = Color(0xFF64748B),
            unlockCost = 1750,
            defaultUnlocked = false
        )
    )

    fun getById(id: String): GameMap = maps.firstOrNull { it.id == id } ?: maps.first()
}

object CarCatalog {
    val cars: List<RaceCar> = listOf(
        // 1. Starter Sports
        RaceCar(
            id = "taju_redline",
            name = "TAJU GT-R Redline",
            category = "Sports",
            bodyStyle = CarBodyStyle.SPORT_COUPE,
            topSpeedStat = 0.72f,
            accelerationStat = 0.70f,
            brakingStat = 0.72f,
            handlingStat = 0.76f,
            nitroStat = 0.68f,
            unlockCost = 0,
            defaultUnlocked = true,
            primaryColor = Color(0xFFD91E18),
            secondaryColor = Color(0xFF1A1E28),
            stripeColor = Color(0xFFF8FAFC),
            spoilerStyle = SpoilerStyle.LIP,
            imageRes = R.drawable.img_hero_sports_car_1795947142367
        ),
        // 2. Starter Muscle
        RaceCar(
            id = "taju_stealth",
            name = "TAJU Stealth V8",
            category = "Muscle",
            bodyStyle = CarBodyStyle.MUSCLE_CAR,
            topSpeedStat = 0.75f,
            accelerationStat = 0.74f,
            brakingStat = 0.65f,
            handlingStat = 0.68f,
            nitroStat = 0.74f,
            unlockCost = 0,
            defaultUnlocked = true,
            primaryColor = Color(0xFF1E293B),
            secondaryColor = Color(0xFF0F172A),
            stripeColor = Color(0xFFFF3B30),
            spoilerStyle = SpoilerStyle.LIP,
            quadExhaust = true,
            imageRes = R.drawable.img_car_stealth_gt_1795947160010
        ),
        // 3. Starter SUV
        RaceCar(
            id = "taju_ranger_suv",
            name = "TAJU Trailblazer X",
            category = "SUV",
            bodyStyle = CarBodyStyle.PERFORMANCE_SUV,
            topSpeedStat = 0.64f,
            accelerationStat = 0.68f,
            brakingStat = 0.78f,
            handlingStat = 0.74f,
            nitroStat = 0.70f,
            unlockCost = 0,
            defaultUnlocked = true,
            primaryColor = Color(0xFF15803D),
            secondaryColor = Color(0xFF1F2937),
            stripeColor = Color(0xFFFACC15),
            spoilerStyle = SpoilerStyle.ROOF_RACK
        ),
        // 4. Sports
        RaceCar(
            id = "taju_cobalt_rs",
            name = "TAJU Cobalt RS",
            category = "Sports",
            bodyStyle = CarBodyStyle.SPORT_COUPE,
            topSpeedStat = 0.76f,
            accelerationStat = 0.75f,
            brakingStat = 0.75f,
            handlingStat = 0.80f,
            nitroStat = 0.72f,
            unlockCost = 450,
            defaultUnlocked = false,
            primaryColor = Color(0xFF2563EB),
            secondaryColor = Color(0xFF0F172A),
            stripeColor = Color(0xFF38BDF8),
            spoilerStyle = SpoilerStyle.LIP
        ),
        // 5. Muscle
        RaceCar(
            id = "taju_iron_bull",
            name = "TAJU Iron Bull 427",
            category = "Muscle",
            bodyStyle = CarBodyStyle.MUSCLE_CAR,
            topSpeedStat = 0.80f,
            accelerationStat = 0.82f,
            brakingStat = 0.66f,
            handlingStat = 0.66f,
            nitroStat = 0.80f,
            unlockCost = 650,
            defaultUnlocked = false,
            primaryColor = Color(0xFFEA580C),
            secondaryColor = Color(0xFF18181B),
            stripeColor = Color(0xFF111827),
            spoilerStyle = SpoilerStyle.LIP,
            quadExhaust = true
        ),
        // 6. SUV
        RaceCar(
            id = "taju_atlas_4x4",
            name = "TAJU Atlas Storm",
            category = "SUV",
            bodyStyle = CarBodyStyle.PERFORMANCE_SUV,
            topSpeedStat = 0.72f,
            accelerationStat = 0.76f,
            brakingStat = 0.82f,
            handlingStat = 0.77f,
            nitroStat = 0.75f,
            unlockCost = 800,
            defaultUnlocked = false,
            primaryColor = Color(0xFF475569),
            secondaryColor = Color(0xFF0F172A),
            stripeColor = Color(0xFFF97316),
            spoilerStyle = SpoilerStyle.ROOF_RACK
        ),
        // 7. Sports
        RaceCar(
            id = "taju_zephyr_s",
            name = "TAJU Zephyr Drift",
            category = "Sports",
            bodyStyle = CarBodyStyle.SPORT_COUPE,
            topSpeedStat = 0.80f,
            accelerationStat = 0.79f,
            brakingStat = 0.78f,
            handlingStat = 0.88f,
            nitroStat = 0.76f,
            unlockCost = 1050,
            defaultUnlocked = false,
            primaryColor = Color(0xFF0D9488),
            secondaryColor = Color(0xFF0F172A),
            stripeColor = Color(0xFFECFEFF),
            spoilerStyle = SpoilerStyle.GT_WING
        ),
        // 8. Racing
        RaceCar(
            id = "taju_apex",
            name = "TAJU Apex Proto",
            category = "Racing",
            bodyStyle = CarBodyStyle.RACE_GT,
            topSpeedStat = 0.85f,
            accelerationStat = 0.83f,
            brakingStat = 0.84f,
            handlingStat = 0.86f,
            nitroStat = 0.82f,
            unlockCost = 1500,
            defaultUnlocked = false,
            primaryColor = Color(0xFFF59E0B),
            secondaryColor = Color(0xFF18181B),
            stripeColor = Color(0xFF0F172A),
            spoilerStyle = SpoilerStyle.GT_WING,
            quadExhaust = true,
            imageRes = R.drawable.img_car_apex_proto_1795947160561
        ),
        // 9. Supercar
        RaceCar(
            id = "taju_viper_gt",
            name = "TAJU Crimson Venom",
            category = "Supercar",
            bodyStyle = CarBodyStyle.SUPERCAR,
            topSpeedStat = 0.88f,
            accelerationStat = 0.86f,
            brakingStat = 0.82f,
            handlingStat = 0.84f,
            nitroStat = 0.84f,
            unlockCost = 1850,
            defaultUnlocked = false,
            primaryColor = Color(0xFFB91C1C),
            secondaryColor = Color(0xFF090D16),
            stripeColor = Color(0xFFFACC15),
            spoilerStyle = SpoilerStyle.GT_WING,
            quadExhaust = true
        ),
        // 10. Muscle
        RaceCar(
            id = "taju_phantom_hemi",
            name = "TAJU Nightwing SS",
            category = "Muscle",
            bodyStyle = CarBodyStyle.MUSCLE_CAR,
            topSpeedStat = 0.86f,
            accelerationStat = 0.90f,
            brakingStat = 0.74f,
            handlingStat = 0.74f,
            nitroStat = 0.88f,
            unlockCost = 2100,
            defaultUnlocked = false,
            primaryColor = Color(0xFF6D28D9),
            secondaryColor = Color(0xFF09090B),
            stripeColor = Color(0xFFC4B5FD),
            spoilerStyle = SpoilerStyle.LIP,
            quadExhaust = true
        ),
        // 11. Racing
        RaceCar(
            id = "taju_lm_track",
            name = "TAJU Circuit LM3",
            category = "Racing",
            bodyStyle = CarBodyStyle.RACE_GT,
            topSpeedStat = 0.90f,
            accelerationStat = 0.87f,
            brakingStat = 0.92f,
            handlingStat = 0.91f,
            nitroStat = 0.85f,
            unlockCost = 2500,
            defaultUnlocked = false,
            primaryColor = Color(0xFFF8FAFC),
            secondaryColor = Color(0xFF0F172A),
            stripeColor = Color(0xFFE11D48),
            spoilerStyle = SpoilerStyle.GT_WING,
            quadExhaust = true
        ),
        // 12. Supercar
        RaceCar(
            id = "taju_solar_spyder",
            name = "TAJU Solar Evo",
            category = "Supercar",
            bodyStyle = CarBodyStyle.SUPERCAR,
            topSpeedStat = 0.92f,
            accelerationStat = 0.91f,
            brakingStat = 0.86f,
            handlingStat = 0.89f,
            nitroStat = 0.88f,
            unlockCost = 2900,
            defaultUnlocked = false,
            primaryColor = Color(0xFF84CC16),
            secondaryColor = Color(0xFF111827),
            stripeColor = Color(0xFF111827),
            spoilerStyle = SpoilerStyle.GT_WING,
            quadExhaust = true
        ),
        // 13. Racing
        RaceCar(
            id = "taju_monza_gt",
            name = "TAJU Endurance R1",
            category = "Racing",
            bodyStyle = CarBodyStyle.RACE_GT,
            topSpeedStat = 0.94f,
            accelerationStat = 0.90f,
            brakingStat = 0.93f,
            handlingStat = 0.94f,
            nitroStat = 0.90f,
            unlockCost = 3400,
            defaultUnlocked = false,
            primaryColor = Color(0xFF0284C7),
            secondaryColor = Color(0xFF090D16),
            stripeColor = Color(0xFFFACC15),
            spoilerStyle = SpoilerStyle.GT_WING,
            quadExhaust = true
        ),
        // 14. Premium
        RaceCar(
            id = "taju_obsidian_x",
            name = "TAJU Obsidian X9",
            category = "Premium",
            bodyStyle = CarBodyStyle.HYPER_PROTO,
            topSpeedStat = 0.96f,
            accelerationStat = 0.95f,
            brakingStat = 0.91f,
            handlingStat = 0.92f,
            nitroStat = 0.95f,
            unlockCost = 4200,
            defaultUnlocked = false,
            primaryColor = Color(0xFF0F172A),
            secondaryColor = Color(0xFF020617),
            stripeColor = Color(0xFF22D3EE),
            spoilerStyle = SpoilerStyle.GT_WING,
            quadExhaust = true
        ),
        // 15. Premium Flagship
        RaceCar(
            id = "taju_valkyrie_zero",
            name = "TAJU Hyperion Zero",
            category = "Premium",
            bodyStyle = CarBodyStyle.HYPER_PROTO,
            topSpeedStat = 0.98f,
            accelerationStat = 0.97f,
            brakingStat = 0.95f,
            handlingStat = 0.96f,
            nitroStat = 0.98f,
            unlockCost = 5200,
            defaultUnlocked = false,
            primaryColor = Color(0xFFEC4899),
            secondaryColor = Color(0xFF090D16),
            stripeColor = Color(0xFF38BDF8),
            spoilerStyle = SpoilerStyle.GT_WING,
            quadExhaust = true
        )
    )

    val categories: List<String> = listOf("All", "Sports", "Muscle", "SUV", "Supercar", "Racing", "Premium")

    fun getById(id: String): RaceCar = cars.firstOrNull { it.id == id } ?: cars.first()
}

object RacingStateActions {
    fun selectCar(state: GameUiState, carId: String): GameUiState {
        return if (carId in state.unlockedCarIds) {
            state.copy(selectedCarId = carId)
        } else {
            state
        }
    }

    fun purchaseCar(state: GameUiState, carId: String): GameUiState {
        if (carId in state.unlockedCarIds) {
            return state.copy(selectedCarId = carId)
        }
        val car = CarCatalog.cars.firstOrNull { it.id == carId } ?: return state
        if (car.unlockCost <= 0) {
            return state.copy(
                unlockedCarIds = state.unlockedCarIds + carId,
                selectedCarId = carId
            )
        }
        if (state.coins < car.unlockCost) return state
        return state.copy(
            coins = (state.coins - car.unlockCost).coerceAtLeast(0),
            unlockedCarIds = state.unlockedCarIds + carId,
            selectedCarId = carId
        )
    }

    fun selectMap(state: GameUiState, mapId: String): GameUiState {
        return if (mapId in state.unlockedMapIds) {
            state.copy(selectedMapId = mapId)
        } else {
            state
        }
    }

    fun purchaseMap(state: GameUiState, mapId: String): GameUiState {
        if (mapId in state.unlockedMapIds) {
            return state.copy(selectedMapId = mapId)
        }
        val map = MapCatalog.maps.firstOrNull { it.id == mapId } ?: return state
        if (map.unlockCost <= 0) {
            return state.copy(
                unlockedMapIds = state.unlockedMapIds + mapId,
                selectedMapId = mapId
            )
        }
        if (state.coins < map.unlockCost) return state
        return state.copy(
            coins = (state.coins - map.unlockCost).coerceAtLeast(0),
            unlockedMapIds = state.unlockedMapIds + mapId,
            selectedMapId = mapId
        )
    }

    fun applyRaceResult(
        state: GameUiState,
        score: Int,
        coinsEarned: Int,
        distanceMeters: Int,
        mapId: String
    ): GameUiState {
        val safeCoins = coinsEarned.coerceAtLeast(0)
        val isNewBest = score > state.bestScore
        return state.copy(
            bestScore = maxOf(state.bestScore, score),
            coins = (state.coins + safeCoins).coerceAtLeast(0),
            lastSessionScore = score,
            lastSessionCoins = safeCoins,
            lastSessionDistance = distanceMeters,
            lastSessionMapId = mapId,
            isNewBestScore = isNewBest
        )
    }
}
