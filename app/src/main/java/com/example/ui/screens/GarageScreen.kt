package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CarCatalog
import com.example.model.GameUiState
import com.example.model.RaceCar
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
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)

    Box(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            ScreenTopBar(
                title = stringResource(R.string.garage_title),
                subtitle = stringResource(R.string.garage_subtitle),
                onBackClick = onBackClick,
                backTestTag = "garage_back_button"
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Coin balance banner
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CarbonPanel,
                border = BorderStroke(1.dp, CarbonStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.label_coin_balance),
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelMist
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MonetizationOn,
                            contentDescription = null,
                            tint = CoinGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = formatter.format(uiState.coins),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(CarCatalog.cars, key = { it.id }) { car ->
                    val isUnlocked = car.id in uiState.unlockedCarIds
                    val isSelected = car.id == uiState.selectedCarId
                    GarageCarCard(
                        car = car,
                        isUnlocked = isUnlocked,
                        isSelected = isSelected,
                        onSelect = { onSelectCar(car.id) }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun GarageCarCard(
    car: RaceCar,
    isUnlocked: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val borderColor = when {
        isSelected -> RacingRedBright
        isUnlocked -> CarbonStroke
        else -> CarbonStroke.copy(alpha = 0.6f)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("garage_car_${car.id}"),
        shape = RoundedCornerShape(20.dp),
        color = CarbonPanel,
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
            ) {
                Image(
                    painter = painterResource(id = car.imageRes),
                    contentDescription = car.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, CarbonPanel)
                            )
                        )
                )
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
                            .background(CarbonVoid.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                            .border(1.dp, CoinGold.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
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
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = car.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PureWhite
                )
                Text(
                    text = car.category,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = SteelMist
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PerformanceStatBar("SPEED", car.topSpeedStat, RacingRedBright, Modifier.weight(1f))
                    PerformanceStatBar("ACCEL", car.accelerationStat, CoinGold, Modifier.weight(1f))
                    PerformanceStatBar("GRIP", car.handlingStat, TelemetryCyan, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onSelect,
                    enabled = isUnlocked && !isSelected,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("select_car_${car.id}"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RacingRed,
                        contentColor = PureWhite,
                        disabledContainerColor = if (isSelected) EmeraldCheck.copy(alpha = 0.18f) else CarbonElevated,
                        disabledContentColor = if (isSelected) EmeraldCheck else SteelMist
                    )
                ) {
                    Text(
                        text = when {
                            isSelected -> stringResource(R.string.label_selected)
                            isUnlocked -> stringResource(R.string.action_select_car)
                            else -> "UNLOCK IN PHASE 2 (${car.unlockCost} COINS)"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
