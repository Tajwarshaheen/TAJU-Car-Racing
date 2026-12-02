package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CarCatalog
import com.example.model.GameMap
import com.example.model.GameUiState
import com.example.model.MapCatalog
import com.example.model.RaceCar
import com.example.ui.components.CarPreviewCanvas
import com.example.ui.components.MapPreviewCanvas
import com.example.ui.components.PerformanceStatBar
import com.example.ui.components.TajuBrandHeader
import com.example.ui.components.TajuPrimaryButton
import com.example.ui.components.TajuSecondaryButton
import com.example.ui.components.TelemetryStatCard
import com.example.ui.components.racingGridBackground
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DimSteel
import com.example.ui.theme.EmeraldCheck
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MainMenuScreen(
    uiState: GameUiState,
    onPlayClick: () -> Unit,
    onModesClick: () -> Unit,
    onGarageClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    onMapsClick: () -> Unit,
    onMissionsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCar = CarCatalog.getCustomizedCar(uiState)
    val activeMap = MapCatalog.getById(uiState.selectedMapId)
    val today = com.example.model.MissionsEngine.currentEpochDay()
    val hasClaimableRewards = uiState.dailyLoginState.canClaimToday(today) ||
        uiState.dailyMissions.any { it.canClaim } ||
        uiState.weeklyChallenges.any { it.canClaim } ||
        uiState.achievements.any { it.canClaim }
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    val infiniteTransition = rememberInfiniteTransition(label = "hero_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        val isLandscapeWide = maxWidth >= 560.dp

        if (isLandscapeWide) {
            Row(
                modifier = Modifier
                    .widthIn(max = 1120.dp)
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Pane: Brand + Telemetry + Car Showcase
                Column(
                    modifier = Modifier
                        .weight(1.32f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(RacingRed, RacingRedBright)
                                        )
                                    )
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.brand_taju),
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontSize = 18.sp,
                                        letterSpacing = 2.4.sp
                                    ),
                                    color = PureWhite
                                )
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.brand_subtitle),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = 15.sp,
                                        letterSpacing = 2.sp
                                    ),
                                    color = PureWhite
                                )
                                Text(
                                    text = stringResource(R.string.phase_badge),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = SteelMist
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CompactMenuMetric(
                                label = stringResource(R.string.label_best_score),
                                value = formatter.format(uiState.bestScore),
                                icon = Icons.Filled.EmojiEvents,
                                accent = RacingRedBright,
                                testTag = "best_score_card"
                            )
                            CompactMenuMetric(
                                label = stringResource(R.string.label_coin_balance),
                                value = formatter.format(uiState.coins),
                                icon = Icons.Filled.MonetizationOn,
                                accent = CoinGold,
                                testTag = "coin_balance_card"
                            )
                        }
                    }

                    HeroCarShowcaseCard(
                        car = activeCar,
                        map = activeMap,
                        glowAlpha = glowAlpha,
                        onMapsClick = onMapsClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }

                // Right Pane: Active Track + Mode Card + Command Buttons
                Column(
                    modifier = Modifier
                        .weight(0.92f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Active Track & Mode Banner (Tap to open Map Selection)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                            .testTag("menu_active_map_card"),
                        shape = RoundedCornerShape(16.dp),
                        color = CarbonPanel,
                        border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.55f)),
                        onClick = onMapsClick
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            MapPreviewCanvas(
                                map = activeMap,
                                weather = uiState.selectedWeather,
                                timeOfDay = uiState.selectedTimeOfDay,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                CarbonVoid.copy(alpha = 0.88f),
                                                CarbonVoid.copy(alpha = 0.45f)
                                            )
                                        )
                                    )
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${uiState.selectedMode.title.uppercase()} • ${uiState.selectedWeather.label.uppercase()}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = uiState.selectedMode.accentColor
                                    )
                                    Text(
                                        text = activeMap.name,
                                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 16.sp),
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${activeMap.difficulty.label} • BEST ${uiState.bestDistanceMeters}m",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = SteelMist
                                    )
                                }
                                Text(
                                    text = stringResource(R.string.garage_maps_access),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TelemetryCyan
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TajuPrimaryButton(
                            text = stringResource(R.string.action_play),
                            subtitle = "${uiState.selectedMode.title.uppercase()} • ${activeMap.name.uppercase()}",
                            icon = Icons.Filled.PlayArrow,
                            onClick = onPlayClick,
                            testTag = "play_button"
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TajuSecondaryButton(
                                text = stringResource(R.string.action_modes),
                                icon = Icons.Filled.EmojiEvents,
                                onClick = onModesClick,
                                testTag = "modes_button",
                                accentColor = uiState.selectedMode.accentColor,
                                modifier = Modifier.weight(1f)
                            )
                            TajuSecondaryButton(
                                text = stringResource(R.string.action_garage),
                                icon = Icons.Filled.DirectionsCar,
                                onClick = onGarageClick,
                                testTag = "garage_button",
                                accentColor = RacingRedBright,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TajuSecondaryButton(
                                text = stringResource(R.string.action_customize),
                                icon = Icons.Filled.Settings,
                                onClick = onCustomizeClick,
                                testTag = "customize_button",
                                accentColor = CoinGold,
                                modifier = Modifier.weight(1f)
                            )
                            TajuSecondaryButton(
                                text = stringResource(R.string.action_maps),
                                icon = Icons.Filled.Map,
                                onClick = onMapsClick,
                                testTag = "maps_button",
                                accentColor = TelemetryCyan,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TajuSecondaryButton(
                                text = if (hasClaimableRewards) "${stringResource(R.string.action_missions)} • !" else stringResource(R.string.action_missions),
                                icon = Icons.Filled.EmojiEvents,
                                onClick = onMissionsClick,
                                testTag = "missions_button",
                                accentColor = if (hasClaimableRewards) CoinGold else EmeraldCheck,
                                modifier = Modifier.weight(1f)
                            )
                            TajuSecondaryButton(
                                text = stringResource(R.string.action_settings),
                                icon = Icons.Filled.Settings,
                                onClick = onSettingsClick,
                                testTag = "settings_button",
                                accentColor = SteelMist,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "TAJU MOTORSPORT • com.taju.carracing",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            letterSpacing = 1.2.sp
                        ),
                        color = DimSteel
                    )
                }
            }
        } else {
            // Compact window fallback
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TajuBrandHeader()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryStatCard(
                        label = stringResource(R.string.label_best_score),
                        value = formatter.format(uiState.bestScore),
                        icon = Icons.Filled.EmojiEvents,
                        accentColor = RacingRedBright,
                        testTag = "best_score_card",
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryStatCard(
                        label = stringResource(R.string.label_coin_balance),
                        value = formatter.format(uiState.coins),
                        icon = Icons.Filled.MonetizationOn,
                        accentColor = CoinGold,
                        testTag = "coin_balance_card",
                        modifier = Modifier.weight(1f)
                    )
                }
                HeroCarShowcaseCard(
                    car = activeCar,
                    map = activeMap,
                    glowAlpha = glowAlpha,
                    onMapsClick = onMapsClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(250.dp)
                )
                TajuPrimaryButton(
                    text = stringResource(R.string.action_play),
                    subtitle = "${uiState.selectedMode.title.uppercase()} • ${activeMap.name.uppercase()}",
                    icon = Icons.Filled.PlayArrow,
                    onClick = onPlayClick,
                    testTag = "play_button"
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TajuSecondaryButton(
                        text = stringResource(R.string.action_modes),
                        icon = Icons.Filled.EmojiEvents,
                        onClick = onModesClick,
                        testTag = "modes_button",
                        accentColor = uiState.selectedMode.accentColor,
                        modifier = Modifier.weight(1f)
                    )
                    TajuSecondaryButton(
                        text = stringResource(R.string.action_garage),
                        icon = Icons.Filled.DirectionsCar,
                        onClick = onGarageClick,
                        testTag = "garage_button",
                        accentColor = RacingRedBright,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TajuSecondaryButton(
                        text = stringResource(R.string.action_customize),
                        icon = Icons.Filled.Settings,
                        onClick = onCustomizeClick,
                        testTag = "customize_button",
                        accentColor = CoinGold,
                        modifier = Modifier.weight(1f)
                    )
                    TajuSecondaryButton(
                        text = stringResource(R.string.action_maps),
                        icon = Icons.Filled.Map,
                        onClick = onMapsClick,
                        testTag = "maps_button",
                        accentColor = TelemetryCyan,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TajuSecondaryButton(
                        text = stringResource(R.string.action_missions),
                        icon = Icons.Filled.EmojiEvents,
                        onClick = onMissionsClick,
                        testTag = "missions_button",
                        accentColor = if (hasClaimableRewards) CoinGold else EmeraldCheck,
                        modifier = Modifier.weight(1f)
                    )
                    TajuSecondaryButton(
                        text = stringResource(R.string.action_settings),
                        icon = Icons.Filled.Settings,
                        onClick = onSettingsClick,
                        testTag = "settings_button",
                        accentColor = SteelMist,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactMenuMetric(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    testTag: String
) {
    Surface(
        modifier = Modifier.testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = CarbonPanel,
        border = BorderStroke(1.dp, CarbonStroke)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = SteelMist
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PureWhite
                )
            }
        }
    }
}

@Composable
private fun HeroCarShowcaseCard(
    car: RaceCar,
    map: GameMap,
    glowAlpha: Float,
    onMapsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.testTag("hero_car_showcase"),
        shape = RoundedCornerShape(20.dp),
        color = CarbonPanel,
        border = BorderStroke(
            1.5.dp,
            Brush.verticalGradient(
                colors = listOf(
                    RacingRedBright.copy(alpha = glowAlpha),
                    CarbonStroke
                )
            )
        )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                CarPreviewCanvas(
                    car = car,
                    modifier = Modifier.fillMaxSize()
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CarbonVoid.copy(alpha = 0.85f))
                        .border(1.dp, RacingRed.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.label_active_car),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = RacingRedBright
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CarbonVoid.copy(alpha = 0.85f))
                        .border(1.dp, TelemetryCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onMapsClick)
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Map,
                        contentDescription = stringResource(R.string.action_maps),
                        tint = TelemetryCyan,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = map.name.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = PureWhite
                    )
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = car.name,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 18.sp),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = car.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            letterSpacing = 1.3.sp
                        ),
                        color = TelemetryCyan
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CarbonVoid.copy(alpha = 0.45f))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PerformanceStatBar("SPD", car.topSpeedStat, RacingRedBright, Modifier.weight(1f))
                PerformanceStatBar("ACC", car.accelerationStat, CoinGold, Modifier.weight(1f))
                PerformanceStatBar("BRK", car.brakingStat, EmeraldCheck, Modifier.weight(1f))
                PerformanceStatBar("HDL", car.handlingStat, TelemetryCyan, Modifier.weight(1f))
                PerformanceStatBar("N2O", car.nitroStat, Color(0xFFA855F7), Modifier.weight(1f))
            }
        }
    }
}
