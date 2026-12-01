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
import com.example.model.CameraMode
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.CoinGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan

@Composable
fun GameHudOverlay(
    mapName: String,
    score: Int,
    distanceMeters: Int,
    coins: Int,
    speedKmh: Int,
    maxSpeedKmh: Int,
    rpmNorm: Float,
    nitroEnergy: Float,
    isNitroActive: Boolean,
    cameraMode: CameraMode,
    isPaused: Boolean,
    onBackClick: () -> Unit,
    onCycleCamera: () -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CarbonPanel.copy(alpha = 0.9f),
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

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
            ) {
                HudMetricPill(
                    label = stringResource(R.string.hud_score),
                    value = score.toString(),
                    accent = RacingRedBright,
                    testTag = "hud_score_value"
                )
                HudMetricPill(
                    label = stringResource(R.string.hud_dist),
                    value = "${distanceMeters}m",
                    accent = PureWhite,
                    testTag = "hud_distance_value"
                )
                HudMetricPill(
                    label = stringResource(R.string.hud_coins),
                    value = coins.toString(),
                    icon = Icons.Filled.MonetizationOn,
                    accent = CoinGold,
                    testTag = "hud_coins_value"
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CarbonPanel.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.55f)),
                    onClick = onCycleCamera,
                    modifier = Modifier
                        .testTag("camera_switch_button")
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Videocam,
                            contentDescription = stringResource(R.string.cd_switch_camera),
                            tint = TelemetryCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = cameraMode.shortLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = PureWhite
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isPaused) RacingRedBright.copy(alpha = 0.28f) else CarbonPanel.copy(alpha = 0.9f),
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

        Spacer(modifier = Modifier.height(6.dp))

        RacingSpeedometerHud(
            mapName = mapName,
            speedKmh = speedKmh,
            maxSpeedKmh = maxSpeedKmh,
            rpmNorm = rpmNorm,
            nitroEnergy = nitroEnergy,
            isNitroActive = isNitroActive
        )
    }
}

@Composable
private fun RacingSpeedometerHud(
    mapName: String,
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
            .widthIn(max = 270.dp)
            .fillMaxWidth()
            .testTag("speedometer_hud"),
        shape = RoundedCornerShape(14.dp),
        color = CarbonPanel.copy(alpha = 0.88f),
        border = BorderStroke(
            1.dp,
            if (isNitroActive) TelemetryCyan.copy(alpha = 0.8f) else CarbonStroke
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

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = mapName.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = TelemetryCyan,
                        modifier = Modifier.testTag("hud_map_name")
                    )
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
        color = CarbonPanel.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, CarbonStroke)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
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
