package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
import com.example.model.MissionsEngine
import com.example.model.RaceCar
import com.example.model.TimeOfDay
import com.example.model.WeatherType
import com.example.ui.components.CarPreviewCanvas
import com.example.ui.components.MapPreviewCanvas
import com.example.ui.components.PerformanceStatBar
import com.example.ui.components.TajuBrandHeader
import com.example.ui.components.TajuLogoEmblem
import com.example.ui.components.TajuPrimaryButton
import com.example.ui.components.TajuSecondaryButton
import com.example.ui.components.TelemetryStatCard
import com.example.ui.components.racingGridBackground
import com.example.ui.components.rememberAmbientMenuPhase
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DimSteel
import com.example.ui.theme.EmeraldCheck
import com.example.ui.theme.MetallicRim
import com.example.ui.theme.NitroViolet
import com.example.ui.theme.PitCharcoal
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
    val today = MissionsEngine.currentEpochDay()
    val hasClaimableRewards = uiState.dailyLoginState.canClaimToday(today) ||
        uiState.dailyMissions.any { it.canClaim } ||
        uiState.weeklyChallenges.any { it.canClaim } ||
        uiState.achievements.any { it.canClaim }
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    val ambientPhase = rememberAmbientMenuPhase()
    val infiniteTransition = rememberInfiniteTransition(label = "hero_glow")
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground(ambientPhase)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center
    ) {
        val isLandscapeWide = maxWidth >= 560.dp

        if (isLandscapeWide) {
            Row(
                modifier = Modifier
                    .widthIn(max = 1160.dp)
                    .fillMaxSize()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Pane: Brand + Telemetry Metrics + Hero Car Showroom
                Column(
                    modifier = Modifier
                        .weight(1.30f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TajuLogoEmblem(compact = true)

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
                        ambientPhase = ambientPhase,
                        onMapsClick = onMapsClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    )
                }

                // Right Pane: Active Track Card + Play + 2x3 Command Grid
                Column(
                    modifier = Modifier
                        .weight(0.94f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ActiveTrackBannerCard(
                        activeMap = activeMap,
                        modeTitle = uiState.selectedMode.title,
                        modeAccent = uiState.selectedMode.accentColor,
                        weather = uiState.selectedWeather,
                        timeOfDay = uiState.selectedTimeOfDay,
                        bestDistanceMeters = uiState.bestDistanceMeters,
                        onClick = onMapsClick
                    )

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
                            testTag = "play_button",
                            height = 60.dp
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
                                icon = Icons.Filled.Build,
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
                                text = stringResource(R.string.action_missions),
                                icon = Icons.Filled.EmojiEvents,
                                onClick = onMissionsClick,
                                testTag = "missions_button",
                                accentColor = if (hasClaimableRewards) CoinGold else EmeraldCheck,
                                hasBadgeDot = hasClaimableRewards,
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

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(RacingRedBright)
                        )
                        Text(
                            text = "TAJU MOTORSPORT • RACING EDITION",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 1.4.sp
                            ),
                            color = DimSteel
                        )
                    }
                }
            }
        } else {
            // Compact portrait/narrow window fallback
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TajuBrandHeader()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                    ambientPhase = ambientPhase,
                    onMapsClick = onMapsClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(256.dp)
                )
                ActiveTrackBannerCard(
                    activeMap = activeMap,
                    modeTitle = uiState.selectedMode.title,
                    modeAccent = uiState.selectedMode.accentColor,
                    weather = uiState.selectedWeather,
                    timeOfDay = uiState.selectedTimeOfDay,
                    bestDistanceMeters = uiState.bestDistanceMeters,
                    onClick = onMapsClick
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
                        icon = Icons.Filled.Build,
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
                        hasBadgeDot = hasClaimableRewards,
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
        modifier = Modifier
            .testTag(testTag)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(13.dp),
                ambientColor = accent.copy(alpha = 0.24f),
                spotColor = accent.copy(alpha = 0.24f)
            )
            .drawBehind {
                drawLine(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, accent.copy(alpha = 0.85f), Color.Transparent)
                    ),
                    start = Offset(12f, 1.5f),
                    end = Offset(size.width - 12f, 1.5f),
                    strokeWidth = 2.5f
                )
            },
        shape = RoundedCornerShape(13.dp),
        color = CarbonPanel,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(listOf(MetallicRim, CarbonStroke))
        )
    ) {
        Row(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CarbonElevated.copy(alpha = 0.7f), CarbonPanel)
                    )
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 8.sp,
                        letterSpacing = 0.9.sp
                    ),
                    color = SteelMist
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PureWhite
                )
            }
        }
    }
}

@Composable
private fun ActiveTrackBannerCard(
    activeMap: GameMap,
    modeTitle: String,
    modeAccent: Color,
    weather: WeatherType,
    timeOfDay: TimeOfDay,
    bestDistanceMeters: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .testTag("menu_active_map_card")
            .shadow(
                elevation = 10.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = TelemetryCyan.copy(alpha = 0.2f),
                spotColor = TelemetryCyan.copy(alpha = 0.2f)
            ),
        shape = RoundedCornerShape(16.dp),
        color = CarbonPanel,
        border = BorderStroke(
            1.25.dp,
            Brush.verticalGradient(
                listOf(TelemetryCyan.copy(alpha = 0.75f), CarbonStroke)
            )
        ),
        onClick = onClick
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            MapPreviewCanvas(
                map = activeMap,
                weather = weather,
                timeOfDay = timeOfDay,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                CarbonVoid.copy(alpha = 0.94f),
                                CarbonVoid.copy(alpha = 0.72f),
                                CarbonVoid.copy(alpha = 0.40f)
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
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(modeAccent.copy(alpha = 0.18f))
                                .border(0.75.dp, modeAccent.copy(alpha = 0.55f), RoundedCornerShape(5.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = modeTitle.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = modeAccent,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "${weather.label.uppercase()} • ${timeOfDay.label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = SteelMist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = activeMap.name,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = activeMap.difficulty.label.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = activeMap.difficulty.accentColor
                        )
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.labelSmall,
                            color = DimSteel
                        )
                        Text(
                            text = "BEST ${bestDistanceMeters}m",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = SteelMist
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CarbonVoid.copy(alpha = 0.85f))
                        .border(1.dp, TelemetryCyan.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.garage_maps_access),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        color = TelemetryCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroCarShowcaseCard(
    car: RaceCar,
    map: GameMap,
    glowAlpha: Float,
    ambientPhase: Float,
    onMapsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag("hero_car_showcase")
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = RacingRed.copy(alpha = glowAlpha * 0.35f),
                spotColor = RacingRed.copy(alpha = glowAlpha * 0.35f)
            ),
        shape = RoundedCornerShape(22.dp),
        color = CarbonPanel,
        border = BorderStroke(
            1.5.dp,
            Brush.verticalGradient(
                colors = listOf(
                    RacingRedBright.copy(alpha = glowAlpha),
                    MetallicRim.copy(alpha = 0.7f),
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
                AnimatedContent(
                    targetState = car.id,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(220)) +
                            slideInHorizontally(animationSpec = tween(220)) { it / 16 })
                            .togetherWith(
                                fadeOut(animationSpec = tween(160)) +
                                    slideOutHorizontally(animationSpec = tween(160)) { -it / 16 }
                            )
                    },
                    label = "hero_car_transition",
                    modifier = Modifier.fillMaxSize()
                ) { _ ->
                    CarPreviewCanvas(
                        car = car,
                        ambientPhase = ambientPhase,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Bottom floor contrast scrim for crisp car typography
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(74.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    CarbonVoid.copy(alpha = 0.82f)
                                )
                            )
                        )
                )

                // Top-left Active Machine badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CarbonVoid.copy(alpha = 0.85f))
                        .border(1.dp, RacingRed.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(RacingRedBright)
                    )
                    Text(
                        text = stringResource(R.string.label_active_car),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        ),
                        color = RacingRedBright
                    )
                }

                // Top-right Active Track pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(CarbonVoid.copy(alpha = 0.85f))
                        .border(1.dp, TelemetryCyan.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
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

                // Bottom-left Car Name + Class Pill
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = car.name,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = PureWhite,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${car.category.uppercase()} SPEC",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 1.4.sp
                            ),
                            color = TelemetryCyan
                        )
                    }
                }
            }

            // Bottom Car Performance Stats Telemetry Deck
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PitCharcoal, CarbonVoid)
                        )
                    )
                    .border(0.5.dp, CarbonStroke.copy(alpha = 0.55f))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PerformanceStatBar("SPD", car.topSpeedStat, RacingRedBright, Modifier.weight(1f), largeReadout = true)
                PerformanceStatBar("ACC", car.accelerationStat, CoinGold, Modifier.weight(1f), largeReadout = true)
                PerformanceStatBar("BRK", car.brakingStat, EmeraldCheck, Modifier.weight(1f), largeReadout = true)
                PerformanceStatBar("HDL", car.handlingStat, TelemetryCyan, Modifier.weight(1f), largeReadout = true)
                PerformanceStatBar("N2O", car.nitroStat, NitroViolet, Modifier.weight(1f), largeReadout = true)
            }
        }
    }
}
