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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import com.example.ui.components.MapPreviewCanvas
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.racingGridBackground
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldCheck
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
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

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        val isLandscapeSplit = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .widthIn(max = 1140.dp)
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
                    shape = RoundedCornerShape(12.dp),
                    color = CarbonPanel,
                    border = BorderStroke(1.dp, CarbonStroke)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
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
    val borderColor = when {
        isSelected -> RacingRedBright
        isFocused -> TelemetryCyan
        isUnlocked -> CarbonStroke
        else -> CarbonStroke.copy(alpha = 0.6f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("map_card_${map.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isFocused) CarbonElevated else CarbonPanel,
        border = BorderStroke(if (isSelected || isFocused) 1.5.dp else 1.dp, borderColor),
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
                    .size(width = 72.dp, height = 46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, CarbonStroke, RoundedCornerShape(10.dp))
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = map.name,
                    style = MaterialTheme.typography.titleMedium,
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
                shape = RoundedCornerShape(10.dp),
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

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = CarbonPanel,
        border = BorderStroke(1.5.dp, if (isSelected) RacingRedBright else CarbonStroke)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                MapPreviewCanvas(
                    map = map,
                    modifier = Modifier.fillMaxSize()
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .background(CarbonVoid.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                        .border(1.dp, map.difficulty.accentColor.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                            .background(RacingRed, RoundedCornerShape(8.dp))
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = map.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${map.subtitle} • Weather: ${com.example.model.WeatherCatalog.compatibleWeatherFor(map).joinToString(", ") { it.label }}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = SteelMist
                )
                Spacer(modifier = Modifier.height(12.dp))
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
