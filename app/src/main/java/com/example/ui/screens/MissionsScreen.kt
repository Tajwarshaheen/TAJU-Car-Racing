package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameUiState
import com.example.model.MissionsEngine
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.racingGridBackground
import com.example.ui.components.rememberAmbientMenuPhase
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldCheck
import com.example.ui.theme.MetallicRim
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MissionsScreen(
    uiState: GameUiState,
    onClaimDailyLogin: () -> Unit,
    onClaimMission: (missionId: String, isWeekly: Boolean) -> Unit,
    onClaimAchievement: (achievementId: String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    val today = MissionsEngine.currentEpochDay()
    val canClaimDaily = uiState.dailyLoginState.canClaimToday(today)
    val nextDay = uiState.dailyLoginState.nextDayIndex(today)
    val ambientPhase = rememberAmbientMenuPhase()

    var selectedTab by rememberSaveable { mutableStateOf("DAILY") } // DAILY | WEEKLY | ACHIEVEMENTS

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground(ambientPhase)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 1160.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScreenTopBar(
                    title = stringResource(R.string.missions_title),
                    subtitle = stringResource(R.string.missions_subtitle),
                    onBackClick = onBackClick,
                    backTestTag = "missions_back_button",
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = CarbonPanel,
                    border = BorderStroke(
                        1.dp,
                        Brush.verticalGradient(listOf(CoinGold.copy(alpha = 0.6f), CarbonStroke))
                    ),
                    modifier = Modifier.shadow(6.dp, RoundedCornerShape(13.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(CarbonElevated.copy(alpha = 0.6f), CarbonPanel)))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatter.format(uiState.coins),
                            style = MaterialTheme.typography.labelLarge,
                            color = CoinGold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 7-Day Daily Login Reward Strip
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = if (canClaimDaily) 10.dp else 4.dp,
                        shape = RoundedCornerShape(17.dp),
                        ambientColor = if (canClaimDaily) CoinGold.copy(alpha = 0.3f) else androidx.compose.ui.graphics.Color.Black
                    ),
                shape = RoundedCornerShape(17.dp),
                color = CarbonPanel,
                border = BorderStroke(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(if (canClaimDaily) CoinGold.copy(alpha = 0.85f) else MetallicRim, CarbonStroke)
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.CardGiftcard, contentDescription = null, tint = CoinGold, modifier = Modifier.size(22.dp))
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items((1..7).toList()) { day ->
                            val reward = MissionsEngine.DAILY_LOGIN_REWARDS[day - 1]
                            val claimed = !canClaimDaily && day <= uiState.dailyLoginState.streakDay ||
                                (canClaimDaily && uiState.dailyLoginState.lastClaimEpochDay == today - 1L && day <= uiState.dailyLoginState.streakDay)
                            val isTodayNext = canClaimDaily && day == nextDay
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        when {
                                            isTodayNext -> CoinGold.copy(alpha = 0.22f)
                                            claimed -> EmeraldCheck.copy(alpha = 0.16f)
                                            else -> CarbonElevated
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        when {
                                            isTodayNext -> CoinGold
                                            claimed -> EmeraldCheck
                                            else -> CarbonStroke
                                        },
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "DAY $day",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = SteelMist
                                    )
                                    Text(
                                        text = if (claimed) "DONE" else "+${reward}c",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                        color = if (claimed) EmeraldCheck else CoinGold
                                    )
                                }
                            }
                        }
                    }
                    Button(
                        onClick = onClaimDailyLogin,
                        enabled = canClaimDaily,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("claim_daily_login_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoinGold,
                            contentColor = CarbonVoid,
                            disabledContainerColor = CarbonElevated,
                            disabledContentColor = SteelMist
                        )
                    ) {
                        Text(
                            text = if (canClaimDaily) "CLAIM DAY $nextDay" else "CLAIMED TODAY",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category Tabs
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val tabs = listOf(
                    "DAILY" to "DAILY MISSIONS",
                    "WEEKLY" to "WEEKLY CHALLENGES",
                    "ACHIEVEMENTS" to "ACHIEVEMENTS"
                )
                tabs.forEach { (id, label) ->
                    FilterChip(
                        selected = selectedTab == id,
                        onClick = { selectedTab = id },
                        label = { Text(label) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("missions_tab_${id.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RacingRed,
                            selectedLabelColor = PureWhite,
                            containerColor = CarbonPanel,
                            labelColor = SteelMist
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when (selectedTab) {
                    "DAILY" -> {
                        items(uiState.dailyMissions, key = { it.id }) { mission ->
                            MissionProgressCard(
                                title = mission.title,
                                description = mission.description,
                                progressText = "${mission.progress} / ${mission.target}",
                                fraction = mission.fraction,
                                rewardCoins = mission.rewardCoins,
                                isCompleted = mission.isCompleted,
                                isClaimed = mission.isClaimed,
                                canClaim = mission.canClaim,
                                testTag = "claim_mission_${mission.id}",
                                onClaim = { onClaimMission(mission.id, false) }
                            )
                        }
                    }
                    "WEEKLY" -> {
                        items(uiState.weeklyChallenges, key = { it.id }) { challenge ->
                            MissionProgressCard(
                                title = challenge.title,
                                description = challenge.description,
                                progressText = "${challenge.progress} / ${challenge.target}",
                                fraction = challenge.fraction,
                                rewardCoins = challenge.rewardCoins,
                                isCompleted = challenge.isCompleted,
                                isClaimed = challenge.isClaimed,
                                canClaim = challenge.canClaim,
                                testTag = "claim_weekly_${challenge.id}",
                                onClaim = { onClaimMission(challenge.id, true) }
                            )
                        }
                    }
                    else -> {
                        items(uiState.achievements, key = { it.id }) { ach ->
                            MissionProgressCard(
                                title = ach.title,
                                description = ach.description,
                                progressText = "${ach.progress} / ${ach.target}",
                                fraction = ach.fraction,
                                rewardCoins = ach.rewardCoins,
                                isCompleted = ach.isUnlocked,
                                isClaimed = ach.isClaimed,
                                canClaim = ach.canClaim,
                                testTag = "claim_achievement_${ach.id}",
                                onClaim = { onClaimAchievement(ach.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MissionProgressCard(
    title: String,
    description: String,
    progressText: String,
    fraction: Float,
    rewardCoins: Int,
    isCompleted: Boolean,
    isClaimed: Boolean,
    canClaim: Boolean,
    testTag: String,
    onClaim: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (canClaim) 8.dp else 3.dp, RoundedCornerShape(15.dp)),
        shape = RoundedCornerShape(15.dp),
        color = CarbonPanel,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                listOf(
                    when {
                        canClaim -> CoinGold
                        isClaimed -> EmeraldCheck.copy(alpha = 0.65f)
                        else -> MetallicRim
                    },
                    CarbonStroke
                )
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (isCompleted) Icons.Filled.EmojiEvents else Icons.Filled.Flag,
                contentDescription = null,
                tint = when {
                    isClaimed -> EmeraldCheck
                    canClaim -> CoinGold
                    else -> TelemetryCyan
                },
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PureWhite
                    )
                    Text(
                        text = progressText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (isCompleted) EmeraldCheck else TelemetryCyan
                    )
                }
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = SteelMist
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(CarbonVoid)
                        .border(0.5.dp, CarbonStroke, CircleShape)
                ) {
                    val barColor = if (isCompleted) EmeraldCheck else TelemetryCyan
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(listOf(barColor.copy(alpha = 0.7f), barColor, PureWhite.copy(alpha = 0.8f)))
                            )
                    )
                }
            }
            Button(
                onClick = onClaim,
                enabled = canClaim,
                modifier = Modifier
                    .height(48.dp)
                    .testTag(testTag),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoinGold,
                    contentColor = CarbonVoid,
                    disabledContainerColor = CarbonElevated,
                    disabledContentColor = if (isClaimed) EmeraldCheck else SteelMist
                )
            ) {
                Text(
                    text = when {
                        isClaimed -> "CLAIMED"
                        canClaim -> "CLAIM +${rewardCoins}c"
                        else -> "+${rewardCoins}c"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
