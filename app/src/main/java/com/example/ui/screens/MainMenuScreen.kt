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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CarCatalog
import com.example.model.GameUiState
import com.example.model.MapCatalog
import com.example.ui.components.CarPreviewCanvas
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
    onGarageClick: () -> Unit,
    onMapsClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeCar = CarCatalog.getById(uiState.selectedCarId)
    val activeMap = MapCatalog.getById(uiState.selectedMapId)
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TajuBrandHeader()
                Spacer(modifier = Modifier.height(14.dp))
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
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Hero Car Showcase Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_car_showcase"),
                shape = RoundedCornerShape(22.dp),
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
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(175.dp)
                    ) {
                        CarPreviewCanvas(
                            car = activeCar,
                            modifier = Modifier.fillMaxSize()
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CarbonVoid.copy(alpha = 0.85f))
                                .border(1.dp, RacingRed.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.label_active_car),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = RacingRedBright
                            )
                        }

                        // Active Map quick chip
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(CarbonVoid.copy(alpha = 0.85f))
                                .border(1.dp, TelemetryCyan.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                .clickable(onClick = onMapsClick)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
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
                                text = activeMap.name.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = PureWhite
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = activeCar.name,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${activeCar.category.uppercase()} • ${activeMap.name.uppercase()}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        letterSpacing = 1.2.sp
                                    ),
                                    color = SteelMist
                                )
                            }
                            Text(
                                text = activeMap.difficulty.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = activeMap.difficulty.accentColor
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PerformanceStatBar("SPEED", activeCar.topSpeedStat, RacingRedBright, Modifier.weight(1f))
                            PerformanceStatBar("ACCEL", activeCar.accelerationStat, CoinGold, Modifier.weight(1f))
                            PerformanceStatBar("BRAKE", activeCar.brakingStat, EmeraldCheck, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PerformanceStatBar("HANDLING", activeCar.handlingStat, TelemetryCyan, Modifier.weight(1f))
                            PerformanceStatBar("NITRO", activeCar.nitroStat, Color(0xFFA855F7), Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TajuPrimaryButton(
                    text = stringResource(R.string.action_play),
                    subtitle = "${stringResource(R.string.action_play_subtitle)} • ${activeMap.name.uppercase()}",
                    icon = Icons.Filled.PlayArrow,
                    onClick = onPlayClick,
                    testTag = "play_button"
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TajuSecondaryButton(
                        text = stringResource(R.string.action_garage),
                        icon = Icons.Filled.DirectionsCar,
                        onClick = onGarageClick,
                        testTag = "garage_button",
                        accentColor = RacingRedBright,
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
                Spacer(modifier = Modifier.height(10.dp))
                TajuSecondaryButton(
                    text = stringResource(R.string.action_settings),
                    icon = Icons.Filled.Settings,
                    onClick = onSettingsClick,
                    testTag = "settings_button",
                    accentColor = SteelMist,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "TAJU MOTORSPORT • com.taju.carracing",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = DimSteel
                )
            }
        }
    }
}
