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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CareerCatalog
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.MapCatalog
import com.example.model.TimeOfDay
import com.example.model.TrafficDensity
import com.example.model.WeatherCatalog
import com.example.model.WeatherType
import com.example.ui.components.MapPreviewCanvas
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.TajuPrimaryButton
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
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan

@Composable
fun ModeSelectionScreen(
    uiState: GameUiState,
    onSelectMode: (GameMode) -> Unit,
    onSelectCareerStage: (Int) -> Unit,
    onSelectWeather: (WeatherType) -> Unit,
    onSelectTimeOfDay: (TimeOfDay) -> Unit,
    onSelectFreeDriveTraffic: (TrafficDensity) -> Unit,
    onStartRaceClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeMode = uiState.selectedMode
    val careerStage = CareerCatalog.getStage(uiState.selectedCareerStage)
    val previewMap = if (activeMode == GameMode.CAREER) {
        MapCatalog.getById(careerStage.mapId)
    } else {
        MapCatalog.getById(uiState.selectedMapId)
    }
    val supportedWeather = WeatherCatalog.compatibleWeatherFor(previewMap)
    val supportedTimes = WeatherCatalog.compatibleTimeOfDayFor(previewMap)
    val displayWeather = if (activeMode == GameMode.CAREER) careerStage.weather else uiState.selectedWeather
    val displayTime = if (activeMode == GameMode.CAREER) careerStage.timeOfDay else uiState.selectedTimeOfDay
    val ambientPhase = rememberAmbientMenuPhase()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground(ambientPhase)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .widthIn(max = 1160.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            ScreenTopBar(
                title = stringResource(R.string.modes_title),
                subtitle = stringResource(R.string.modes_subtitle),
                onBackClick = onBackClick,
                backTestTag = "modes_back_button"
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Left: 5 Game Modes
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.9f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(GameMode.entries) { mode ->
                            ModeCardItem(
                                mode = mode,
                                selected = mode == activeMode,
                                onClick = { onSelectMode(mode) }
                            )
                        }
                    }

                    // Right: Environment, Career Stage / Free Drive options + Launch
                    Surface(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(22.dp),
                                ambientColor = activeMode.accentColor.copy(alpha = 0.22f)
                            ),
                        shape = RoundedCornerShape(22.dp),
                        color = CarbonPanel,
                        border = BorderStroke(
                            1.5.dp,
                            Brush.verticalGradient(listOf(activeMode.accentColor.copy(alpha = 0.78f), CarbonStroke))
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Track + Weather Mini Banner
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(94.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .border(
                                            1.dp,
                                            Brush.verticalGradient(listOf(MetallicRim, CarbonStroke)),
                                            RoundedCornerShape(15.dp)
                                        )
                                ) {
                                    MapPreviewCanvas(
                                        map = previewMap,
                                        weather = displayWeather,
                                        timeOfDay = displayTime,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = listOf(
                                                        CarbonVoid.copy(alpha = 0.90f),
                                                        CarbonVoid.copy(alpha = 0.42f)
                                                    )
                                                )
                                            )
                                    )
                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.CenterStart)
                                            .padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = activeMode.title.uppercase(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = activeMode.accentColor
                                        )
                                        Text(
                                            text = if (activeMode == GameMode.CAREER) {
                                                "STAGE ${careerStage.stageNumber}: ${careerStage.title}"
                                            } else {
                                                previewMap.name
                                            },
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                            color = PureWhite
                                        )
                                        Text(
                                            text = activeMode.description,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = SteelMist,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (activeMode == GameMode.CAREER) {
                                    ModeSectionHeader("CAREER STAGES (${uiState.highestCareerStageCompleted}/${CareerCatalog.stages.size} CLEARED)")
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(CareerCatalog.stages) { stage ->
                                            val isUnlocked = stage.stageNumber <= uiState.highestCareerStageCompleted + 1
                                            val isCompleted = stage.stageNumber <= uiState.highestCareerStageCompleted
                                            val isSelected = stage.stageNumber == uiState.selectedCareerStage
                                            Surface(
                                                onClick = { if (isUnlocked) onSelectCareerStage(stage.stageNumber) },
                                                enabled = isUnlocked,
                                                shape = RoundedCornerShape(13.dp),
                                                color = when {
                                                    isSelected -> RacingRed.copy(alpha = 0.25f)
                                                    isUnlocked -> CarbonElevated
                                                    else -> CarbonVoid
                                                },
                                                border = BorderStroke(
                                                    1.dp,
                                                    when {
                                                        isSelected -> RacingRedBright
                                                        isCompleted -> EmeraldCheck
                                                        isUnlocked -> MetallicRim
                                                        else -> CarbonStroke.copy(alpha = 0.4f)
                                                    }
                                                ),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .width(128.dp)
                                                    .testTag("career_stage_${stage.stageNumber}")
                                            ) {
                                                Column(modifier = Modifier.padding(9.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "STAGE ${stage.stageNumber}",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = PureWhite
                                                        )
                                                        if (!isUnlocked) {
                                                            Icon(Icons.Filled.Lock, contentDescription = null, tint = SteelMist, modifier = Modifier.size(13.dp))
                                                        } else if (isCompleted) {
                                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldCheck, modifier = Modifier.size(13.dp))
                                                        }
                                                    }
                                                    Text(
                                                        text = "${stage.targetDistanceMeters}m • ${stage.timeLimitSeconds.toInt()}s",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                        color = SteelMist
                                                    )
                                                    Text(
                                                        text = "+${stage.rewardCoins}c • ${stage.weather.label}",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                        color = CoinGold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    ModeSectionHeader("WEATHER CONDITION (${previewMap.name.uppercase()})")
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        WeatherType.entries.forEach { weather ->
                                            val compatible = weather in supportedWeather
                                            val selected = uiState.selectedWeather == weather
                                            FilterChip(
                                                selected = selected,
                                                enabled = compatible,
                                                onClick = { onSelectWeather(weather) },
                                                label = { Text(weather.label, fontSize = 11.sp) },
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("weather_${weather.name.lowercase()}"),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = RacingRed,
                                                    selectedLabelColor = PureWhite,
                                                    containerColor = CarbonElevated,
                                                    labelColor = SteelMist
                                                )
                                            )
                                        }
                                    }

                                    ModeSectionHeader("TIME OF DAY")
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TimeOfDay.entries.forEach { time ->
                                            val compatible = time in supportedTimes
                                            val selected = uiState.selectedTimeOfDay == time
                                            FilterChip(
                                                selected = selected,
                                                enabled = compatible,
                                                onClick = { onSelectTimeOfDay(time) },
                                                label = { Text(time.label, fontSize = 11.sp) },
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("time_${time.name.lowercase()}"),
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = RacingRed,
                                                    selectedLabelColor = PureWhite,
                                                    containerColor = CarbonElevated,
                                                    labelColor = SteelMist
                                                )
                                            )
                                        }
                                    }

                                    if (activeMode == GameMode.FREE_DRIVE) {
                                        ModeSectionHeader("TRAFFIC DENSITY", accent = EmeraldCheck)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            TrafficDensity.entries.forEach { density ->
                                                val selected = uiState.freeDriveTraffic == density
                                                FilterChip(
                                                    selected = selected,
                                                    onClick = { onSelectFreeDriveTraffic(density) },
                                                    label = { Text(density.label, fontSize = 10.sp) },
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("traffic_${density.name.lowercase()}"),
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = EmeraldCheck,
                                                        selectedLabelColor = CarbonVoid,
                                                        containerColor = CarbonElevated,
                                                        labelColor = SteelMist
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            TajuPrimaryButton(
                                text = stringResource(R.string.action_start_race),
                                subtitle = "${activeMode.title.uppercase()} • ${displayWeather.label.uppercase()} • ${displayTime.label.uppercase()}",
                                icon = Icons.Filled.PlayArrow,
                                onClick = onStartRaceClick,
                                testTag = "mode_start_race_button",
                                height = 60.dp
                            )
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GameMode.entries.forEach { mode ->
                        ModeCardItem(
                            mode = mode,
                            selected = mode == activeMode,
                            onClick = { onSelectMode(mode) }
                        )
                    }
                    TajuPrimaryButton(
                        text = stringResource(R.string.action_start_race),
                        subtitle = activeMode.title.uppercase(),
                        icon = Icons.Filled.PlayArrow,
                        onClick = onStartRaceClick,
                        testTag = "mode_start_race_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSectionHeader(
    text: String,
    accent: Color = TelemetryCyan
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 10.dp, height = 2.5.dp)
                .clip(CircleShape)
                .background(accent)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                letterSpacing = 1.1.sp,
                fontWeight = FontWeight.Bold
            ),
            color = accent
        )
    }
}

@Composable
private fun ModeCardItem(
    mode: GameMode,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (selected) 8.dp else 3.dp,
                shape = RoundedCornerShape(15.dp),
                ambientColor = if (selected) mode.accentColor.copy(alpha = 0.25f) else Color.Black
            )
            .testTag("mode_card_${mode.name.lowercase()}"),
        shape = RoundedCornerShape(15.dp),
        color = if (selected) CarbonElevated else CarbonPanel,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            brush = Brush.verticalGradient(
                listOf(if (selected) mode.accentColor else MetallicRim, CarbonStroke)
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            mode.accentColor.copy(alpha = if (selected) 0.14f else 0.04f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 6.dp, height = 38.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(mode.accentColor)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
                Text(
                    text = mode.tagline,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = if (selected) mode.accentColor else SteelMist
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = stringResource(R.string.label_selected),
                    tint = mode.accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
