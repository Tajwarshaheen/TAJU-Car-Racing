package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GameMap
import com.example.model.GameUiState
import com.example.model.MapCatalog
import com.example.model.WeatherCatalog
import com.example.ui.components.MapPreviewCanvas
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
import com.example.ui.theme.PitCharcoal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.RacingRedDark
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MapSelectionScreen(
    uiState: GameUiState,
    onSelectMap: (String) -> Unit,
    onPurchaseMap: (String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    val unlockedCount = MapCatalog.maps.count { it.id in uiState.unlockedMapIds }
    var focusedMapId by rememberSaveable(uiState.selectedMapId) { mutableStateOf(uiState.selectedMapId) }
    val focusedMap = MapCatalog.getById(focusedMapId)
    val ambientPhase = rememberAmbientMenuPhase()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground(ambientPhase)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        val isLandscapeSplit = maxWidth >= 600.dp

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
                    title = stringResource(R.string.maps_title),
                    subtitle = stringResource(R.string.maps_subtitle),
                    onBackClick = onBackClick,
                    backTestTag = "maps_back_button",
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = CarbonPanel,
                    border = BorderStroke(
                        1.dp,
                        Brush.verticalGradient(listOf(MetallicRim, CarbonStroke))
                    ),
                    modifier = Modifier.shadow(6.dp, RoundedCornerShape(13.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(CarbonElevated.copy(alpha = 0.6f), CarbonPanel)))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = null,
                                tint = TelemetryCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "$unlockedCount/${MapCatalog.maps.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureWhite
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.MonetizationOn,
                                contentDescription = null,
                                tint = CoinGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = formatter.format(uiState.coins),
                                style = MaterialTheme.typography.labelLarge,
                                color = CoinGold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isLandscapeSplit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(MapCatalog.maps, key = { it.id }) { map ->
                            val isUnlocked = map.id in uiState.unlockedMapIds
                            val isSelected = map.id == uiState.selectedMapId
                            val isFocused = map.id == focusedMap.id
                            MapRosterTile(
                                map = map,
                                isUnlocked = isUnlocked,
                                isSelected = isSelected,
                                isFocused = isFocused,
                                coinsAvailable = uiState.coins,
                                onFocus = { focusedMapId = map.id },
                                onActionClick = {
                                    focusedMapId = map.id
                                    if (isUnlocked) onSelectMap(map.id) else onPurchaseMap(map.id)
                                }
                            )
                        }
                    }

                    val focusedUnlocked = focusedMap.id in uiState.unlockedMapIds
                    val focusedSelected = focusedMap.id == uiState.selectedMapId
                    MapShowcasePanel(
                        map = focusedMap,
                        isUnlocked = focusedUnlocked,
                        isSelected = focusedSelected,
                        coinsAvailable = uiState.coins,
                        onActionClick = {
                            if (focusedUnlocked) onSelectMap(focusedMap.id) else onPurchaseMap(focusedMap.id)
                        },
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight()
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(MapCatalog.maps, key = { it.id }) { map ->
                        val isUnlocked = map.id in uiState.unlockedMapIds
                        val isSelected = map.id == uiState.selectedMapId
                        MapRosterTile(
                            map = map,
                            isUnlocked = isUnlocked,
                            isSelected = isSelected,
                            isFocused = isSelected,
                            coinsAvailable = uiState.coins,
                            onFocus = { focusedMapId = map.id },
                            onActionClick = {
                                if (isUnlocked) onSelectMap(map.id) else onPurchaseMap(map.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MapRosterTile(
    map: GameMap,
    isUnlocked: Boolean,
    isSelected: Boolean,
    isFocused: Boolean,
    coinsAvailable: Int,
    onFocus: () -> Unit,
    onActionClick: () -> Unit
) {
    val canAfford = coinsAvailable >= map.unlockCost
    val topBorder = when {
        isSelected -> RacingRedBright
        isFocused -> TelemetryCyan
        isUnlocked -> MetallicRim
        else -> CarbonStroke.copy(alpha = 0.65f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isFocused || isSelected) 8.dp else 3.dp,
                shape = RoundedCornerShape(15.dp),
                ambientColor = if (isSelected) RacingRed.copy(alpha = 0.25f) else Color.Black
            )
            .testTag("map_card_${map.id}"),
        shape = RoundedCornerShape(15.dp),
        color = if (isFocused) CarbonElevated else CarbonPanel,
        border = BorderStroke(
            width = if (isSelected || isFocused) 1.5.dp else 1.dp,
            brush = Brush.verticalGradient(listOf(topBorder, CarbonStroke))
        ),
        onClick = onFocus
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MapPreviewCanvas(
                map = map,
                modifier = Modifier
                    .size(width = 76.dp, height = 48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, MetallicRim, RoundedCornerShape(10.dp))
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = map.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = map.difficulty.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = map.difficulty.accentColor
                    )
                    Text("•", style = MaterialTheme.typography.labelSmall, color = SteelMist)
                    Text(
                        text = when {
                            isSelected -> stringResource(R.string.label_selected)
                            isUnlocked -> "UNLOCKED"
                            else -> "${map.unlockCost} COINS"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = when {
                            isSelected -> EmeraldCheck
                            isUnlocked -> SteelMist
                            else -> CoinGold
                        }
                    )
                }
            }

            Button(
                onClick = onActionClick,
                enabled = if (isUnlocked) !isSelected else canAfford,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("select_map_${map.id}"),
                shape = RoundedCornerShape(11.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isUnlocked) RacingRed else CoinGold,
                    contentColor = if (isUnlocked) PureWhite else CarbonVoid,
                    disabledContainerColor = if (isSelected) EmeraldCheck.copy(alpha = 0.18f) else CarbonVoid,
                    disabledContentColor = if (isSelected) EmeraldCheck else SteelMist
                )
            ) {
                Text(
                    text = when {
                        isSelected -> stringResource(R.string.label_selected)
                        isUnlocked -> "SELECT"
                        else -> "BUY"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@Composable
private fun MapShowcasePanel(
    map: GameMap,
    isUnlocked: Boolean,
    isSelected: Boolean,
    coinsAvailable: Int,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canAfford = coinsAvailable >= map.unlockCost
    val supportedWeather = WeatherCatalog.compatibleWeatherFor(map)

    Surface(
        modifier = modifier.shadow(
            elevation = 14.dp,
            shape = RoundedCornerShape(22.dp),
            ambientColor = if (isSelected) RacingRed.copy(alpha = 0.25f) else TelemetryCyan.copy(alpha = 0.16f)
        ),
        shape = RoundedCornerShape(22.dp),
        color = CarbonPanel,
        border = BorderStroke(
            1.5.dp,
            Brush.verticalGradient(
                listOf(if (isSelected) RacingRedBright else MetallicRim, CarbonStroke)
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
                    targetState = map.id,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(160))
                    },
                    label = "map_preview_transition",
                    modifier = Modifier.fillMaxSize()
                ) { _ ->
                    MapPreviewCanvas(
                        map = map,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, PitCharcoal.copy(alpha = 0.9f)))
                        )
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .background(CarbonVoid.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                        .border(1.dp, map.difficulty.accentColor.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(map.difficulty.accentColor)
                    )
                    Text(
                        text = "${map.difficulty.label} • ${if (map.isNight) "NIGHT" else "DAYLIGHT"}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = map.difficulty.accentColor
                    )
                }

                if (isSelected) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(
                                Brush.horizontalGradient(listOf(RacingRedDark, RacingRedBright)),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.label_selected),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = PureWhite
                        )
                    }
                } else if (!isUnlocked) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(CarbonVoid.copy(alpha = 0.88f), RoundedCornerShape(8.dp))
                            .border(1.dp, CoinGold.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = CoinGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${map.unlockCost} COINS",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = CoinGold
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(PitCharcoal, CarbonVoid)))
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = map.name,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = map.subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = SteelMist
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    supportedWeather.forEach { weather ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CarbonElevated)
                                .border(0.75.dp, TelemetryCyan.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = weather.label.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                color = TelemetryCyan
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onActionClick,
                    enabled = if (isUnlocked) !isSelected else canAfford,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("map_preview_action_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isUnlocked) RacingRed else CoinGold,
                        contentColor = if (isUnlocked) PureWhite else CarbonVoid,
                        disabledContainerColor = if (isSelected) EmeraldCheck.copy(alpha = 0.18f) else CarbonElevated,
                        disabledContentColor = if (isSelected) EmeraldCheck else SteelMist
                    )
                ) {
                    Text(
                        text = when {
                            isSelected -> stringResource(R.string.label_selected)
                            isUnlocked -> stringResource(R.string.action_select_map)
                            canAfford -> "UNLOCK TRACK (${map.unlockCost} COINS)"
                            else -> "NEED ${map.unlockCost} COINS"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
