package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameUiState
import com.example.model.MapCatalog
import com.example.model.RaceOutcome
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
import com.example.ui.theme.EmeraldCheck
import com.example.ui.theme.MetallicRim
import com.example.ui.theme.PitCharcoal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan

@Composable
fun GameOverScreen(
    uiState: GameUiState,
    onRetryClick: () -> Unit,
    onMainMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sessionMap = MapCatalog.getById(uiState.lastSessionMapId)
    val isVictory = uiState.lastSessionOutcome == RaceOutcome.COMPLETED ||
        uiState.lastSessionOutcome == RaceOutcome.FREE_ENDED
    val accentBorder = if (isVictory) EmeraldCheck else RacingRed
    val accentText = if (isVictory) EmeraldCheck else RacingRedBright
    val ambientPhase = rememberAmbientMenuPhase()

    val distanceDisplay = if (uiState.lastSessionTargetMeters > 0) {
        "${uiState.lastSessionDistance} / ${uiState.lastSessionTargetMeters}m"
    } else {
        "${uiState.lastSessionDistance}m"
    }
    val coinsDisplay = if (uiState.lastSessionModeBonusCoins > 0) {
        "+${uiState.lastSessionCoins} (+${uiState.lastSessionModeBonusCoins})"
    } else {
        "+${uiState.lastSessionCoins}"
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground(ambientPhase)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val isLandscapeSplit = maxWidth >= 560.dp

        Surface(
            modifier = Modifier
                .widthIn(max = if (isLandscapeSplit) 840.dp else 480.dp)
                .fillMaxWidth()
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = accentBorder.copy(alpha = 0.35f),
                    spotColor = accentBorder.copy(alpha = 0.35f)
                )
                .testTag("game_over_card"),
            shape = RoundedCornerShape(24.dp),
            color = CarbonPanel,
            border = BorderStroke(
                1.5.dp,
                Brush.verticalGradient(listOf(accentBorder.copy(alpha = 0.9f), CarbonStroke))
            )
        ) {
            if (isLandscapeSplit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(PitCharcoal, CarbonPanel)))
                        .verticalScroll(rememberScrollState())
                        .padding(22.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Side: Outcome Header + Notifications + Actions
                    Column(
                        modifier = Modifier.weight(0.95f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(uiState.lastSessionMode.accentColor.copy(alpha = 0.22f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = uiState.lastSessionMode.title.uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    ),
                                    color = uiState.lastSessionMode.accentColor
                                )
                            }
                            if (uiState.isNewBestScore || uiState.isNewBestDistance) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(CoinGold)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "NEW RECORD",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = CarbonVoid
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = uiState.lastSessionOutcome.title,
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 21.sp),
                            color = PureWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${sessionMap.name.uppercase()} • ${stringResource(R.string.game_over_subtitle)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accentText,
                            textAlign = TextAlign.Center
                        )

                        if (uiState.newlyCompletedNotifications.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            NotificationsBanner(notifications = uiState.newlyCompletedNotifications)
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        TajuPrimaryButton(
                            text = stringResource(R.string.action_restart),
                            icon = Icons.Filled.Refresh,
                            onClick = onRetryClick,
                            testTag = "gameover_retry_button",
                            height = 60.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        TajuSecondaryButton(
                            text = stringResource(R.string.action_main_menu),
                            icon = Icons.Filled.Home,
                            onClick = onMainMenuClick,
                            testTag = "gameover_menu_button"
                        )
                    }

                    // Right Side: 2x2 Race Results Telemetry Grid + Micro Badges
                    Column(
                        modifier = Modifier.weight(1.15f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TelemetryStatCard(
                                label = stringResource(R.string.label_session_score),
                                value = uiState.lastSessionScore.toString(),
                                icon = Icons.Filled.Speed,
                                accentColor = RacingRedBright,
                                testTag = "gameover_session_score",
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryStatCard(
                                label = stringResource(R.string.label_distance),
                                value = distanceDisplay,
                                icon = Icons.Filled.DirectionsCar,
                                accentColor = TelemetryCyan,
                                testTag = "gameover_distance",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TelemetryStatCard(
                                label = stringResource(R.string.label_best_score),
                                value = uiState.bestScore.toString(),
                                icon = Icons.Filled.EmojiEvents,
                                accentColor = accentText,
                                testTag = "gameover_best_score",
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryStatCard(
                                label = stringResource(R.string.label_coins_earned),
                                value = coinsDisplay,
                                icon = Icons.Filled.MonetizationOn,
                                accentColor = CoinGold,
                                testTag = "gameover_coins",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ResultMiniPill(
                                label = "OVERTAKES",
                                value = uiState.lastSessionOvertakes.toString(),
                                accent = TelemetryCyan,
                                modifier = Modifier.weight(1f)
                            )
                            ResultMiniPill(
                                label = "NEAR MISS",
                                value = uiState.lastSessionNearMisses.toString(),
                                accent = CoinGold,
                                modifier = Modifier.weight(1f)
                            )
                            ResultMiniPill(
                                label = "TOP SPEED",
                                value = "${uiState.lastSessionMaxSpeed} KM/H",
                                accent = RacingRedBright,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .background(Brush.verticalGradient(listOf(PitCharcoal, CarbonPanel)))
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (uiState.isNewBestScore || uiState.isNewBestDistance) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CoinGold)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "NEW RECORD",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = CarbonVoid
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Text(
                        text = uiState.lastSessionOutcome.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureWhite,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${uiState.lastSessionMode.title.uppercase()} • ${sessionMap.name.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentText,
                        textAlign = TextAlign.Center
                    )
                    if (uiState.newlyCompletedNotifications.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        NotificationsBanner(notifications = uiState.newlyCompletedNotifications)
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryStatCard(
                            label = stringResource(R.string.label_session_score),
                            value = uiState.lastSessionScore.toString(),
                            icon = Icons.Filled.Speed,
                            accentColor = RacingRedBright,
                            testTag = "gameover_session_score",
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryStatCard(
                            label = stringResource(R.string.label_distance),
                            value = distanceDisplay,
                            icon = Icons.Filled.DirectionsCar,
                            accentColor = TelemetryCyan,
                            testTag = "gameover_distance",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryStatCard(
                            label = stringResource(R.string.label_best_score),
                            value = uiState.bestScore.toString(),
                            icon = Icons.Filled.EmojiEvents,
                            accentColor = accentText,
                            testTag = "gameover_best_score",
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryStatCard(
                            label = stringResource(R.string.label_coins_earned),
                            value = coinsDisplay,
                            icon = Icons.Filled.MonetizationOn,
                            accentColor = CoinGold,
                            testTag = "gameover_coins",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ResultMiniPill(
                            label = "OVERTAKES",
                            value = uiState.lastSessionOvertakes.toString(),
                            accent = TelemetryCyan,
                            modifier = Modifier.weight(1f)
                        )
                        ResultMiniPill(
                            label = "NEAR MISS",
                            value = uiState.lastSessionNearMisses.toString(),
                            accent = CoinGold,
                            modifier = Modifier.weight(1f)
                        )
                        ResultMiniPill(
                            label = "MAX",
                            value = "${uiState.lastSessionMaxSpeed} KM/H",
                            accent = RacingRedBright,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    TajuPrimaryButton(
                        text = stringResource(R.string.action_restart),
                        icon = Icons.Filled.Refresh,
                        onClick = onRetryClick,
                        testTag = "gameover_retry_button"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    TajuSecondaryButton(
                        text = stringResource(R.string.action_main_menu),
                        icon = Icons.Filled.Home,
                        onClick = onMainMenuClick,
                        testTag = "gameover_menu_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultMiniPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(13.dp),
        color = CarbonElevated,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(listOf(MetallicRim, CarbonStroke))
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = SteelMist
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = accent
            )
        }
    }
}

@Composable
private fun NotificationsBanner(notifications: List<String>) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gameover_notifications_banner"),
        shape = RoundedCornerShape(13.dp),
        color = EmeraldCheck.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, EmeraldCheck.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "REWARDS UNLOCKED",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = EmeraldCheck
            )
            notifications.take(3).forEach { note ->
                Text(
                    text = "• $note",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = PureWhite
                )
            }
        }
    }
}
