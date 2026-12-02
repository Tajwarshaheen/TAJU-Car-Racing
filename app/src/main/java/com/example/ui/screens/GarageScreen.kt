package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CarCatalog
import com.example.model.GameUiState
import com.example.model.MapCatalog
import com.example.model.RaceCar
import com.example.ui.components.CarPreviewCanvas
import com.example.ui.components.PerformanceStatBar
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
fun GarageScreen(
    uiState: GameUiState,
    onSelectCar: (String) -> Unit,
    onPurchaseCar: (String) -> Unit,
    onOpenCustomizeClick: () -> Unit,
    onOpenMapsClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var focusedCarId by rememberSaveable(uiState.selectedCarId) { mutableStateOf(uiState.selectedCarId) }

    val activeMap = MapCatalog.getById(uiState.selectedMapId)
    val unlockedCarsCount = CarCatalog.cars.count { it.id in uiState.unlockedCarIds }
    val filteredCars = (if (selectedCategory == "All") {
        CarCatalog.cars
    } else {
        CarCatalog.cars.filter { it.category == selectedCategory }
    }).map { CarCatalog.getCustomizedCar(uiState, it.id) }
    val focusedCar = filteredCars.firstOrNull { it.id == focusedCarId }
        ?: filteredCars.firstOrNull()
        ?: CarCatalog.getCustomizedCar(uiState)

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
            // Compact Top Header Row with Maps Shortcut + Car Count + Coins
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ScreenTopBar(
                    title = stringResource(R.string.garage_title),
                    subtitle = stringResource(R.string.garage_subtitle),
                    onBackClick = onBackClick,
                    backTestTag = "garage_back_button",
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CarbonElevated,
                    border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.55f)),
                    onClick = onOpenMapsClick,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("garage_maps_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Map,
                            contentDescription = stringResource(R.string.action_maps),
                            tint = TelemetryCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = activeMap.name,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = PureWhite
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CarbonPanel,
                    border = BorderStroke(1.dp, CarbonStroke)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.DirectionsCar,
                                contentDescription = null,
                                tint = RacingRedBright,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$unlockedCarsCount/${CarCatalog.cars.size}",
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
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatter.format(uiState.coins),
                                style = MaterialTheme.typography.labelLarge,
                                color = CoinGold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Category Filter Chips
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CarCatalog.categories) { category ->
                    val isSelectedChip = category == selectedCategory
                    Box(
                        modifier = Modifier
                            .testTag("garage_filter_${category.lowercase()}")
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelectedChip) RacingRed else CarbonPanel)
                            .border(
                                width = 1.dp,
                                color = if (isSelectedChip) RacingRedBright else CarbonStroke,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isSelectedChip) PureWhite else SteelMist
                        )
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
                    // Left Roster List
                    LazyColumn(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredCars, key = { it.id }) { car ->
                            val isUnlocked = car.id in uiState.unlockedCarIds
                            val isSelected = car.id == uiState.selectedCarId
                            val isFocused = car.id == focusedCar.id
                            GarageRosterTile(
                                car = car,
                                isUnlocked = isUnlocked,
                                isSelected = isSelected,
                                isFocused = isFocused,
                                coinsAvailable = uiState.coins,
                                onFocus = { focusedCarId = car.id },
                                onActionClick = {
                                    focusedCarId = car.id
                                    if (isUnlocked) onSelectCar(car.id) else onPurchaseCar(car.id)
                                }
                            )
                        }
                    }

                    // Right Showcase Panel
                    val focusedUnlocked = focusedCar.id in uiState.unlockedCarIds
                    val focusedSelected = focusedCar.id == uiState.selectedCarId
                    GarageShowcasePanel(
                        car = focusedCar,
                        isUnlocked = focusedUnlocked,
                        isSelected = focusedSelected,
                        coinsAvailable = uiState.coins,
                        onActionClick = {
                            if (focusedUnlocked) onSelectCar(focusedCar.id) else onPurchaseCar(focusedCar.id)
                        },
                        onCustomizeClick = {
                            if (focusedUnlocked) {
                                onSelectCar(focusedCar.id)
                                onOpenCustomizeClick()
                            }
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
                    items(filteredCars, key = { it.id }) { car ->
                        val isUnlocked = car.id in uiState.unlockedCarIds
                        val isSelected = car.id == uiState.selectedCarId
                        GarageRosterTile(
                            car = car,
                            isUnlocked = isUnlocked,
                            isSelected = isSelected,
                            isFocused = isSelected,
                            coinsAvailable = uiState.coins,
                            onFocus = { focusedCarId = car.id },
                            onActionClick = {
                                if (isUnlocked) onSelectCar(car.id) else onPurchaseCar(car.id)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GarageRosterTile(
    car: RaceCar,
    isUnlocked: Boolean,
    isSelected: Boolean,
    isFocused: Boolean,
    coinsAvailable: Int,
    onFocus: () -> Unit,
    onActionClick: () -> Unit
) {
    val canAfford = coinsAvailable >= car.unlockCost
    val borderColor = when {
        isSelected -> RacingRedBright
        isFocused -> TelemetryCyan
        isUnlocked -> CarbonStroke
        else -> CarbonStroke.copy(alpha = 0.6f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("garage_car_${car.id}"),
        shape = RoundedCornerShape(14.dp),
        color = if (isFocused) CarbonElevated else CarbonPanel,
        border = BorderStroke(if (isSelected || isFocused) 1.5.dp else 1.dp, borderColor),
        onClick = onFocus
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Paint swatch indicator
            Box(
                modifier = Modifier
                    .size(width = 8.dp, height = 42.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(car.primaryColor)
                    .border(1.dp, car.stripeColor.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
            )

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = car.name,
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
                        text = car.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = TelemetryCyan
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelMist
                    )
                    Text(
                        text = when {
                            isSelected -> stringResource(R.string.label_selected)
                            isUnlocked -> "UNLOCKED"
                            else -> "${car.unlockCost} COINS"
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
                    .testTag("select_car_${car.id}"),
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
private fun GarageShowcasePanel(
    car: RaceCar,
    isUnlocked: Boolean,
    isSelected: Boolean,
    coinsAvailable: Int,
    onActionClick: () -> Unit,
    onCustomizeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canAfford = coinsAvailable >= car.unlockCost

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
                CarPreviewCanvas(
                    car = car,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .background(CarbonVoid.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                        .border(1.dp, CarbonStroke, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = car.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = TelemetryCyan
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
                            .border(1.dp, CoinGold.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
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
                            text = "${car.unlockCost} COINS",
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
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = car.name,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 19.sp),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PerformanceStatBar("SPEED", car.topSpeedStat, RacingRedBright, Modifier.weight(1f))
                    PerformanceStatBar("ACCEL", car.accelerationStat, CoinGold, Modifier.weight(1f))
                    PerformanceStatBar("BRAKE", car.brakingStat, EmeraldCheck, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PerformanceStatBar("HANDLING", car.handlingStat, TelemetryCyan, Modifier.weight(1f))
                    PerformanceStatBar("NITRO", car.nitroStat, Color(0xFFA855F7), Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onActionClick,
                        enabled = if (isUnlocked) !isSelected else canAfford,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("garage_preview_action_button"),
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
                                isUnlocked -> stringResource(R.string.action_select_car)
                                canAfford -> "UNLOCK (${car.unlockCost}c)"
                                else -> "NEED ${car.unlockCost}c"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (isUnlocked) {
                        Button(
                            onClick = onCustomizeClick,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("garage_customize_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CarbonElevated,
                                contentColor = CoinGold
                            ),
                            border = BorderStroke(1.dp, CoinGold.copy(alpha = 0.7f))
                        ) {
                            Text(
                                text = "CUSTOMIZE",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}
