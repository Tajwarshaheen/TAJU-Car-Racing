package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CoinGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan

@Composable
fun GameHudOverlay(
    score: Int,
    distanceMeters: Int,
    coins: Int,
    speedKmh: Int,
    isPaused: Boolean,
    onBackClick: () -> Unit,
    onTogglePause: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
            HudMetricPill(
                label = stringResource(R.string.hud_speed),
                value = "$speedKmh",
                icon = Icons.Filled.Speed,
                accent = TelemetryCyan,
                testTag = "hud_speed_value"
            )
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
