package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.RacingSessionState
import com.example.model.CameraMode
import com.example.model.GameMode
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldCheck
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan
import kotlin.math.ceil

@Composable
fun GameHudOverlay(
    mapName: String,
    sessionState: RacingSessionState,
    cameraMode: CameraMode,
    isPaused: Boolean,
    onBackClick: () -> Unit,
    onCycleCamera: () -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    val distanceMeters = sessionState.distanceMeters.toInt()
    val hasTarget = sessionState.targetDistanceMeters > 0f
    val hasTimer = sessionState.gameMode == GameMode.CAREER ||
        sessionState.gameMode == GameMode.TIME_TRIAL ||
        sessionState.gameMode == GameMode.TRAFFIC_CHALLENGE

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Top-Left: Back + Live Score/Distance/Overtakes/Coins Telemetry
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CarbonPanel.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, CarbonStroke)
                ) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier
                            .testTag("hud_back_button")
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_button),
                            tint = PureWhite
                        )
                    }
                }

                HudMetricPill(
                    label = stringResource(R.string.hud_score),
                    value = sessionState.score.toString(),
                    accent = RacingRedBright,
                    testTag = "hud_score_value"
                )
                HudMetricPill(
                    label = if (hasTarget) "GOAL" else stringResource(R.string.hud_dist),
                    value = if (hasTarget) "${distanceMeters}/${sessionState.targetDistanceMeters.toInt()}m" else "${distanceMeters}m",
                    accent = if (hasTarget) EmeraldCheck else PureWhite,
                    testTag = "hud_distance_value"
                )
                if (sessionState.gameMode == GameMode.TRAFFIC_CHALLENGE || sessionState.overtakesCount > 0) {
                    HudMetricPill(
                        label = "PASS",
                        value = sessionState.overtakesCount.toString(),
                        accent = TelemetryCyan,
                        testTag = "hud_overtakes_value"
                    )
                }
                HudMetricPill(
                    label = stringResource(R.string.hud_coins),
                    value = sessionState.coinsCollected.toString(),
                    icon = Icons.Filled.MonetizationOn,
                    accent = CoinGold,
                    testTag = "hud_coins_value"
                )
            }

            // Top-Center: Active Track + Weather Badge + Timer + Callouts
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CarbonPanel.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, sessionState.gameMode.accentColor.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "${sessionState.gameMode.title.uppercase()} • ${mapName.uppercase()} • ${sessionState.weather.label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = TelemetryCyan,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("hud_map_name")
                        )
                    }

                    if (hasTimer) {
                        val secs = ceil(sessionState.remainingTimeSeconds.toDouble()).toInt().coerceAtLeast(0)
                        val lowTime = secs <= 10
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (lowTime) RacingRedBright.copy(alpha = 0.25f) else CarbonPanel.copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, if (lowTime) RacingRedBright else CoinGold.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = null,
                                    tint = if (lowTime) RacingRedBright else CoinGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${secs}s",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = if (lowTime) RacingRedBright else PureWhite,
                                    modifier = Modifier.testTag("hud_timer_value")
                                )
                            }
                        }
                    }
                }

                if (sessionState.checkpointBannerTimer > 0f && sessionState.checkpointMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CarbonPanel.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, EmeraldCheck)
                    ) {
                        Text(
                            text = sessionState.checkpointMessage,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = EmeraldCheck,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }

                if (sessionState.nearMissBannerTimer > 0f && sessionState.lastNearMissBonus > 0) {
                    val comboText = if (sessionState.nearMissCombo > 1) " x${sessionState.nearMissCombo}" else ""
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CarbonPanel.copy(alpha = 0.90f),
                        border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.85f))
                    ) {
                        Text(
                            text = "${stringResource(R.string.hud_near_miss_prefix)}$comboText +${sessionState.lastNearMissBonus}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = CoinGold,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                                .testTag("hud_near_miss_banner")
                        )
                    }
                }
            }

            // Top-Right: Camera Switch + Pause
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CarbonPanel.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.55f)),
                    onClick = onCycleCamera,
                    modifier = Modifier
                        .testTag("camera_switch_button")
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = stringResource(R.string.cd_switch_camera),
                            tint = TelemetryCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = cameraMode.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = PureWhite
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isPaused) RacingRedBright.copy(alpha = 0.28f) else CarbonPanel.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, if (isPaused) RacingRedBright else CarbonStroke)
                ) {
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier
                            .testTag("hud_pause_button")
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = stringResource(if (isPaused) R.string.hud_resume else R.string.hud_pause),
                            tint = PureWhite
                        )
                    }
                }
            }
        }

        // Countdown Banner (3, 2, 1, GO!)
        if (sessionState.countdownSecondsRemaining > 0f || sessionState.countdownGoBannerTimer > 0f) {
            val label = if (sessionState.countdownSecondsRemaining > 0f) {
                ceil((sessionState.countdownSecondsRemaining / 0.8f).toDouble()).toInt().coerceIn(1, 3).toString()
            } else {
                "GO!"
            }
            val color = if (label == "GO!") EmeraldCheck else CoinGold
            Spacer(modifier = Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CarbonVoid.copy(alpha = 0.86f),
                border = BorderStroke(2.dp, color),
                modifier = Modifier.testTag("hud_countdown_banner")
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 44.sp,
                        fontWeight = FontWeight.Black
                    ),
                    color = color,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun RacingSpeedometerHud(
    speedKmh: Int,
    maxSpeedKmh: Int,
    rpmNorm: Float,
    nitroEnergy: Float,
    isNitroActive: Boolean,
    modifier: Modifier = Modifier
) {
    val speedAccent = when {
        isNitroActive -> TelemetryCyan
        rpmNorm > 0.82f -> RacingRedBright
        rpmNorm > 0.55f -> CoinGold
        else -> TelemetryCyan
    }

    Surface(
        modifier = modifier
            .widthIn(min = 180.dp, max = 230.dp)
            .testTag("speedometer_hud"),
        shape = RoundedCornerShape(14.dp),
        color = CarbonPanel.copy(alpha = 0.84f),
        border = BorderStroke(
            1.dp,
            if (isNitroActive) TelemetryCyan.copy(alpha = 0.85f) else CarbonStroke
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = speedKmh.toString(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (isNitroActive) TelemetryCyan else PureWhite,
                        modifier = Modifier.testTag("hud_speed_value")
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.hud_kmh_unit),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = SteelMist,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }

                Text(
                    text = if (isNitroActive) {
                        "${stringResource(R.string.hud_nitro_active)} • $maxSpeedKmh"
                    } else {
                        "${stringResource(R.string.hud_max_prefix)} $maxSpeedKmh"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = if (isNitroActive) TelemetryCyan else SteelMist,
                    modifier = Modifier.testTag("hud_max_speed_value")
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(CarbonVoid)
                    .border(0.5.dp, CarbonStroke, CircleShape)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(rpmNorm.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(TelemetryCyan, CoinGold, speedAccent)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = stringResource(R.string.control_nitro),
                    tint = if (nitroEnergy > 0.1f) TelemetryCyan else SteelMist,
                    modifier = Modifier.size(12.dp)
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(CarbonElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(nitroEnergy.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(if (isNitroActive) PureWhite else TelemetryCyan)
                    )
                }
            }
        }
    }
}

@Composable
private fun HudMetricPill(
    label: String,
    value: String,
    accent: Color,
    testTag: String,
    icon: ImageVector? = null
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CarbonPanel.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, CarbonStroke)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                    color = SteelMist
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = PureWhite,
                    modifier = Modifier.testTag(testTag)
                )
            }
        }
    }
}
