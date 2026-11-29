package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TajuDarkColorScheme = darkColorScheme(
    primary = RacingRed,
    onPrimary = PureWhite,
    primaryContainer = RacingRedDark,
    onPrimaryContainer = PureWhite,
    secondary = CoinGold,
    onSecondary = CarbonVoid,
    tertiary = TelemetryCyan,
    onTertiary = CarbonVoid,
    background = CarbonVoid,
    onBackground = PureWhite,
    surface = PitCharcoal,
    onSurface = PureWhite,
    surfaceVariant = CarbonPanel,
    onSurfaceVariant = SteelMist,
    outline = CarbonStroke,
    error = RacingRedBright,
    onError = PureWhite
)

private val TajuShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TajuRacingTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TajuDarkColorScheme,
        typography = Typography,
        shapes = TajuShapes,
        content = content
    )
}
