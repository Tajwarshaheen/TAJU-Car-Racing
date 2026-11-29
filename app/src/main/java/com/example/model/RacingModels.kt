package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRedBright

enum class ControlScheme(val label: String, val description: String) {
    TOUCH_LANES("Touch Lanes", "Tap left or right side / steering buttons"),
    TILT_STEER("Tilt Steer", "Touch steering enabled in prototype")
}

enum class GraphicsQuality(val label: String) {
    HIGH("High (60 FPS)"),
    BALANCED("Balanced (Battery)")
}

data class RaceCar(
    val id: String,
    val name: String,
    val category: String,
    val topSpeedStat: Float,
    val accelerationStat: Float,
    val handlingStat: Float,
    val unlockCost: Int,
    val defaultUnlocked: Boolean,
    val primaryColor: Color,
    val stripeColor: Color,
    @DrawableRes val imageRes: Int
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
    val unlockedCarIds: Set<String> = setOf("taju_redline", "taju_stealth"),
    val settings: GameSettings = GameSettings(),
    val lastSessionScore: Int = 0,
    val lastSessionCoins: Int = 0,
    val lastSessionDistance: Int = 0,
    val isNewBestScore: Boolean = false
)

object CarCatalog {
    val cars: List<RaceCar> = listOf(
        RaceCar(
            id = "taju_redline",
            name = "TAJU GT-R Redline",
            category = "FACTORY FLAGSHIP",
            topSpeedStat = 0.84f,
            accelerationStat = 0.88f,
            handlingStat = 0.82f,
            unlockCost = 0,
            defaultUnlocked = true,
            primaryColor = RacingRedBright,
            stripeColor = PureWhite,
            imageRes = R.drawable.img_hero_sports_car_1795947142367
        ),
        RaceCar(
            id = "taju_stealth",
            name = "TAJU Stealth GT",
            category = "CARBON WIDEBODY",
            topSpeedStat = 0.89f,
            accelerationStat = 0.80f,
            handlingStat = 0.90f,
            unlockCost = 0,
            defaultUnlocked = true,
            primaryColor = Color(0xFF2B3140),
            stripeColor = RacingRedBright,
            imageRes = R.drawable.img_car_stealth_gt_1795947160010
        ),
        RaceCar(
            id = "taju_apex",
            name = "TAJU Apex Proto",
            category = "TRACK PROTOTYPE",
            topSpeedStat = 0.97f,
            accelerationStat = 0.94f,
            handlingStat = 0.92f,
            unlockCost = 1500,
            defaultUnlocked = false,
            primaryColor = Color(0xFFD1D5DB),
            stripeColor = RacingRedBright,
            imageRes = R.drawable.img_car_apex_proto_1795947160561
        )
    )

    fun getById(id: String): RaceCar = cars.firstOrNull { it.id == id } ?: cars.first()
}
