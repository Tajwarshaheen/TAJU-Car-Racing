package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameUiState
import com.example.model.MapCatalog
import com.example.ui.components.TajuPrimaryButton
import com.example.ui.components.TajuSecondaryButton
import com.example.ui.components.TelemetryStatCard
import com.example.ui.components.racingGridBackground
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.CoinGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.TelemetryCyan

@Composable
fun GameOverScreen(
    uiState: GameUiState,
    onRetryClick: () -> Unit,
    onMainMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sessionMap = MapCatalog.getById(uiState.lastSessionMapId)

    Box(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .testTag("game_over_card"),
            shape = RoundedCornerShape(22.dp),
            color = CarbonPanel,
            border = BorderStroke(1.5.dp, RacingRed.copy(alpha = 0.75f))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (uiState.isNewBestScore) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(CoinGold)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "NEW BEST RECORD",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CarbonVoid
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                Text(
                    text = stringResource(R.string.game_over_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${sessionMap.name.uppercase()} • ${stringResource(R.string.game_over_subtitle)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = RacingRedBright,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                        value = "${uiState.lastSessionDistance}m",
                        icon = Icons.Filled.DirectionsCar,
                        accentColor = TelemetryCyan,
                        testTag = "gameover_distance",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryStatCard(
                        label = stringResource(R.string.label_best_score),
                        value = uiState.bestScore.toString(),
                        icon = Icons.Filled.EmojiEvents,
                        accentColor = RacingRedBright,
                        testTag = "gameover_best_score",
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryStatCard(
                        label = stringResource(R.string.label_coins_earned),
                        value = "+${uiState.lastSessionCoins}",
                        icon = Icons.Filled.MonetizationOn,
                        accentColor = CoinGold,
                        testTag = "gameover_coins",
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                TajuPrimaryButton(
                    text = stringResource(R.string.action_restart),
                    icon = Icons.Filled.Refresh,
                    onClick = onRetryClick,
                    testTag = "gameover_retry_button"
                )
                Spacer(modifier = Modifier.height(12.dp))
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
