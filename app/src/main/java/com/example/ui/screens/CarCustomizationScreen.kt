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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Palette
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
import androidx.compose.runtime.remember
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
import com.example.model.CarCatalog
import com.example.model.CarCustomization
import com.example.model.CustomizationCatalog
import com.example.model.GameUiState
import com.example.model.NeonColor
import com.example.model.RimStyle
import com.example.model.SpoilerStyle
import com.example.model.UpgradeType
import com.example.model.WindowTint
import com.example.ui.components.CarPreviewCanvas
import com.example.ui.components.PerformanceStatBar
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
import com.example.ui.theme.NitroViolet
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
fun CarCustomizationScreen(
    uiState: GameUiState,
    onPurchaseOrSelectPaint: (carId: String, paintId: String) -> Unit,
    onPurchaseOrSelectRim: (carId: String, rim: RimStyle) -> Unit,
    onPurchaseOrSelectSpoiler: (carId: String, spoiler: SpoilerStyle) -> Unit,
    onPurchaseOrSelectNeon: (carId: String, neon: NeonColor) -> Unit,
    onPurchaseOrSelectWindowTint: (carId: String, tint: WindowTint) -> Unit,
    onPurchaseUpgrade: (carId: String, type: UpgradeType) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    val carId = uiState.selectedCarId
    val baseCar = CarCatalog.getById(carId)
    val savedCustom = uiState.carCustomizations[carId] ?: CarCustomization()
    val ambientPhase = rememberAmbientMenuPhase()

    var activeTab by rememberSaveable { mutableStateOf("UPGRADES") } // UPGRADES | STYLING
    var previewCustom by remember(carId, savedCustom) { mutableStateOf(savedCustom) }
    val previewCar = CarCatalog.applyCustomization(baseCar, previewCustom)
    val allowedSpoilers = CustomizationCatalog.allowedSpoilersFor(baseCar)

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScreenTopBar(
                    title = stringResource(R.string.customize_title),
                    subtitle = baseCar.name.uppercase(),
                    onBackClick = onBackClick,
                    backTestTag = "customize_back_button",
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
                            color = CoinGold,
                            modifier = Modifier.testTag("customize_coins")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Left Live Preview & Stats
                if (isWide) {
                    Surface(
                        modifier = Modifier
                            .weight(0.95f)
                            .fillMaxHeight()
                            .shadow(12.dp, RoundedCornerShape(22.dp)),
                        shape = RoundedCornerShape(22.dp),
                        color = CarbonPanel,
                        border = BorderStroke(
                            1.5.dp,
                            Brush.verticalGradient(listOf(TelemetryCyan.copy(alpha = 0.55f), CarbonStroke))
                        )
                    ) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                CarPreviewCanvas(
                                    car = previewCar,
                                    ambientPhase = ambientPhase,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .testTag("customize_live_preview")
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(10.dp)
                                        .background(CarbonVoid.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                                        .border(1.dp, TelemetryCyan.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(TelemetryCyan)
                                    )
                                    Text(
                                        text = "LIVE TUNING BAY",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = TelemetryCyan
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Brush.verticalGradient(listOf(PitCharcoal, CarbonVoid)))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PerformanceStatBar("SPEED", previewCar.topSpeedStat, RacingRedBright, Modifier.weight(1f), largeReadout = true)
                                    PerformanceStatBar("ACCEL", previewCar.accelerationStat, CoinGold, Modifier.weight(1f), largeReadout = true)
                                    PerformanceStatBar("BRAKE", previewCar.brakingStat, EmeraldCheck, Modifier.weight(1f), largeReadout = true)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    PerformanceStatBar("HANDLING", previewCar.handlingStat, TelemetryCyan, Modifier.weight(1f), largeReadout = true)
                                    PerformanceStatBar("NITRO", previewCar.nitroStat, NitroViolet, Modifier.weight(1f), largeReadout = true)
                                }
                            }
                        }
                    }
                }

                // Right Upgrades & Visual Styling Tabs
                Surface(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight()
                        .shadow(12.dp, RoundedCornerShape(22.dp)),
                    shape = RoundedCornerShape(22.dp),
                    color = CarbonPanel,
                    border = BorderStroke(
                        1.5.dp,
                        Brush.verticalGradient(listOf(MetallicRim, CarbonStroke))
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TabButton(
                                label = "PERFORMANCE",
                                icon = Icons.Filled.Build,
                                selected = activeTab == "UPGRADES",
                                onClick = { activeTab = "UPGRADES" },
                                testTag = "tab_upgrades",
                                modifier = Modifier.weight(1f)
                            )
                            TabButton(
                                label = "VISUAL STYLING",
                                icon = Icons.Filled.Palette,
                                selected = activeTab == "STYLING",
                                onClick = { activeTab = "STYLING" },
                                testTag = "tab_styling",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (activeTab == "UPGRADES") {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UpgradeType.entries.forEach { type ->
                                    val level = when (type) {
                                        UpgradeType.ENGINE -> savedCustom.engineLevel
                                        UpgradeType.BRAKES -> savedCustom.brakeLevel
                                        UpgradeType.HANDLING -> savedCustom.handlingLevel
                                        UpgradeType.NITRO -> savedCustom.nitroLevel
                                    }
                                    val isMax = level >= CustomizationCatalog.MAX_UPGRADE_LEVEL
                                    val cost = CustomizationCatalog.upgradeCost(type, level)
                                    val canAfford = uiState.coins >= cost
                                    Surface(
                                        shape = RoundedCornerShape(15.dp),
                                        color = CarbonElevated,
                                        border = BorderStroke(
                                            1.dp,
                                            Brush.verticalGradient(
                                                listOf(
                                                    if (isMax) EmeraldCheck.copy(alpha = 0.6f) else MetallicRim,
                                                    CarbonStroke
                                                )
                                            )
                                        ),
                                        modifier = Modifier.shadow(4.dp, RoundedCornerShape(15.dp))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = type.label,
                                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = PureWhite
                                                )
                                                Spacer(modifier = Modifier.height(5.dp))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    for (pip in 1..CustomizationCatalog.MAX_UPGRADE_LEVEL) {
                                                        Box(
                                                            modifier = Modifier
                                                                .width(24.dp)
                                                                .height(7.dp)
                                                                .clip(CircleShape)
                                                                .background(
                                                                    if (pip <= level) {
                                                                        Brush.horizontalGradient(listOf(TelemetryCyan, PureWhite.copy(alpha = 0.85f)))
                                                                    } else {
                                                                        Brush.horizontalGradient(listOf(CarbonVoid, CarbonVoid))
                                                                    }
                                                                )
                                                                .border(0.5.dp, CarbonStroke, CircleShape)
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = "LV.$level/${CustomizationCatalog.MAX_UPGRADE_LEVEL}",
                                                        style = MaterialTheme.typography.labelSmall.copy(
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = if (isMax) EmeraldCheck else SteelMist
                                                    )
                                                }
                                            }
                                            Button(
                                                onClick = { onPurchaseUpgrade(carId, type) },
                                                enabled = !isMax && canAfford,
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("upgrade_${type.name.lowercase()}"),
                                                shape = RoundedCornerShape(11.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = CoinGold,
                                                    contentColor = CarbonVoid,
                                                    disabledContainerColor = if (isMax) EmeraldCheck.copy(alpha = 0.2f) else CarbonVoid,
                                                    disabledContentColor = if (isMax) EmeraldCheck else SteelMist
                                                )
                                            ) {
                                                Text(
                                                    text = if (isMax) "MAXED" else "${cost}c",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                SectionSubHeader("BODY PAINT (TAP TO PREVIEW)")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(CustomizationCatalog.paints) { paint ->
                                        val key = CustomizationCatalog.optionKey(carId, "paint", paint.id)
                                        val owned = paint.cost == 0 || key in uiState.purchasedCustomizationKeys
                                        val equipped = savedCustom.paintId == paint.id
                                        val previewing = previewCustom.paintId == paint.id
                                        val swatch = if (paint.id == "stock") baseCar.primaryColor else paint.primary
                                        StyleOptionChip(
                                            title = paint.label,
                                            price = paint.cost,
                                            owned = owned,
                                            equipped = equipped,
                                            previewing = previewing,
                                            swatchColor = swatch,
                                            canAfford = uiState.coins >= paint.cost,
                                            testTag = "paint_${paint.id}",
                                            onSelectOrBuy = {
                                                previewCustom = previewCustom.copy(paintId = paint.id)
                                                if (owned || uiState.coins >= paint.cost) {
                                                    onPurchaseOrSelectPaint(carId, paint.id)
                                                }
                                            }
                                        )
                                    }
                                }

                                SectionSubHeader("WHEEL RIMS")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(RimStyle.entries) { rim ->
                                        val key = CustomizationCatalog.optionKey(carId, "rim", rim.name)
                                        val owned = rim.cost == 0 || key in uiState.purchasedCustomizationKeys
                                        val equipped = savedCustom.rimStyle == rim
                                        val previewing = previewCustom.rimStyle == rim
                                        StyleOptionChip(
                                            title = rim.label,
                                            price = rim.cost,
                                            owned = owned,
                                            equipped = equipped,
                                            previewing = previewing,
                                            canAfford = uiState.coins >= rim.cost,
                                            testTag = "rim_${rim.name.lowercase()}",
                                            onSelectOrBuy = {
                                                previewCustom = previewCustom.copy(rimStyle = rim)
                                                if (owned || uiState.coins >= rim.cost) {
                                                    onPurchaseOrSelectRim(carId, rim)
                                                }
                                            }
                                        )
                                    }
                                }

                                SectionSubHeader("AERO & SPOILERS")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(allowedSpoilers) { spoiler ->
                                        val key = CustomizationCatalog.optionKey(carId, "spoiler", spoiler.name)
                                        val owned = spoiler == baseCar.spoilerStyle || key in uiState.purchasedCustomizationKeys
                                        val currentSpoiler = savedCustom.spoilerOverride ?: baseCar.spoilerStyle
                                        val previewSpoiler = previewCustom.spoilerOverride ?: baseCar.spoilerStyle
                                        StyleOptionChip(
                                            title = spoiler.label,
                                            price = spoiler.cost,
                                            owned = owned,
                                            equipped = currentSpoiler == spoiler,
                                            previewing = previewSpoiler == spoiler,
                                            canAfford = uiState.coins >= spoiler.cost,
                                            testTag = "spoiler_${spoiler.name.lowercase()}",
                                            onSelectOrBuy = {
                                                previewCustom = previewCustom.copy(spoilerOverride = spoiler)
                                                if (owned || uiState.coins >= spoiler.cost) {
                                                    onPurchaseOrSelectSpoiler(carId, spoiler)
                                                }
                                            }
                                        )
                                    }
                                }

                                SectionSubHeader("NEON UNDERGLOW")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(NeonColor.entries) { neon ->
                                        val key = CustomizationCatalog.optionKey(carId, "neon", neon.name)
                                        val owned = neon.cost == 0 || key in uiState.purchasedCustomizationKeys
                                        StyleOptionChip(
                                            title = neon.label,
                                            price = neon.cost,
                                            owned = owned,
                                            equipped = savedCustom.neonColor == neon,
                                            previewing = previewCustom.neonColor == neon,
                                            swatchColor = neon.color ?: CarbonVoid,
                                            canAfford = uiState.coins >= neon.cost,
                                            testTag = "neon_${neon.name.lowercase()}",
                                            onSelectOrBuy = {
                                                previewCustom = previewCustom.copy(neonColor = neon)
                                                if (owned || uiState.coins >= neon.cost) {
                                                    onPurchaseOrSelectNeon(carId, neon)
                                                }
                                            }
                                        )
                                    }
                                }

                                SectionSubHeader("WINDOW TINT")
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(WindowTint.entries) { tint ->
                                        val key = CustomizationCatalog.optionKey(carId, "tint", tint.name)
                                        val owned = tint.cost == 0 || key in uiState.purchasedCustomizationKeys
                                        StyleOptionChip(
                                            title = tint.label,
                                            price = tint.cost,
                                            owned = owned,
                                            equipped = savedCustom.windowTint == tint,
                                            previewing = previewCustom.windowTint == tint,
                                            canAfford = uiState.coins >= tint.cost,
                                            testTag = "tint_${tint.name.lowercase()}",
                                            onSelectOrBuy = {
                                                previewCustom = previewCustom.copy(windowTint = tint)
                                                if (owned || uiState.coins >= tint.cost) {
                                                    onPurchaseOrSelectWindowTint(carId, tint)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .height(48.dp)
            .shadow(if (selected) 6.dp else 2.dp, RoundedCornerShape(12.dp))
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) RacingRed else CarbonElevated,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(
                if (selected) listOf(PureWhite.copy(alpha = 0.35f), RacingRedBright)
                else listOf(MetallicRim, CarbonStroke)
            )
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (selected) Brush.linearGradient(listOf(RacingRedDark, RacingRed, RacingRedBright))
                    else Brush.verticalGradient(listOf(CarbonElevated, CarbonPanel))
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                ),
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SectionSubHeader(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 10.dp, height = 2.5.dp)
                .clip(CircleShape)
                .background(TelemetryCyan)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.Bold
            ),
            color = TelemetryCyan
        )
    }
}

@Composable
private fun StyleOptionChip(
    title: String,
    price: Int,
    owned: Boolean,
    equipped: Boolean,
    previewing: Boolean,
    canAfford: Boolean,
    testTag: String,
    swatchColor: Color? = null,
    onSelectOrBuy: () -> Unit
) {
    val borderColor = when {
        equipped -> EmeraldCheck
        previewing -> TelemetryCyan
        else -> MetallicRim
    }
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = CarbonElevated,
        border = BorderStroke(
            width = if (equipped || previewing) 1.5.dp else 1.dp,
            brush = Brush.verticalGradient(listOf(borderColor, CarbonStroke))
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .shadow(3.dp, RoundedCornerShape(13.dp))
            .clickable(onClick = onSelectOrBuy)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (swatchColor != null) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(1.dp, PureWhite.copy(alpha = 0.5f), CircleShape)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
                Text(
                    text = when {
                        equipped -> "EQUIPPED"
                        owned -> "OWNED"
                        canAfford -> "BUY ${price}c"
                        else -> "${price}c (NEED COINS)"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                    color = when {
                        equipped -> EmeraldCheck
                        owned -> TelemetryCyan
                        canAfford -> CoinGold
                        else -> SteelMist
                    }
                )
            }
        }
    }
}
