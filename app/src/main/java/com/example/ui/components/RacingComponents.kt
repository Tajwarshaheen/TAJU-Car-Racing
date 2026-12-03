package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.MetallicRim
import com.example.ui.theme.PitCharcoal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.RacingRedDark
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TajuLogoEmblem(
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 12.dp)
    ) {
        // Skewed motorsport shield badge
        Box(
            modifier = Modifier
                .drawBehind {
                    val skew = size.height * 0.22f
                    val path = Path().apply {
                        moveTo(skew, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width - skew, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    // Subtle crimson outer glow
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(RacingRed.copy(alpha = 0.42f), Color.Transparent),
                            center = Offset(size.width * 0.5f, size.height * 0.5f),
                            radius = size.width * 0.85f
                        ),
                        topLeft = Offset(-8f, -6f),
                        size = Size(size.width + 16f, size.height + 12f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawPath(
                        path = path,
                        brush = Brush.linearGradient(
                            colors = listOf(RacingRedDark, RacingRed, RacingRedBright),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height)
                        )
                    )
                    // Specular top bevel
                    drawLine(
                        color = PureWhite.copy(alpha = 0.48f),
                        start = Offset(skew + 2f, 1.5f),
                        end = Offset(size.width - 2f, 1.5f),
                        strokeWidth = 2f
                    )
                }
                .padding(horizontal = if (compact) 13.dp else 16.dp, vertical = if (compact) 5.dp else 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.brand_taju),
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = if (compact) 20.sp else 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 3.2.sp
                ),
                color = PureWhite
            )
        }

        Column(verticalArrangement = Arrangement.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.brand_subtitle),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = if (compact) 16.sp else 20.sp,
                        letterSpacing = 2.6.sp
                    ),
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 16.dp, height = 3.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(RacingRedBright, TelemetryCyan))
                        )
                )
                Text(
                    text = stringResource(R.string.phase_badge),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = if (compact) 9.sp else 10.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = SteelMist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun TajuBrandHeader(
    modifier: Modifier = Modifier,
    badgeText: String = stringResource(R.string.phase_badge)
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TajuLogoEmblem(compact = false)
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .clip(CircleShape)
                .background(CarbonPanel.copy(alpha = 0.92f))
                .border(1.dp, MetallicRim.copy(alpha = 0.7f), CircleShape)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(TelemetryCyan)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp
                ),
                color = SteelMist
            )
        }
    }
}

@Composable
fun TelemetryStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag(testTag)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = accentColor.copy(alpha = 0.25f),
                spotColor = accentColor.copy(alpha = 0.25f)
            )
            .drawBehind {
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color.Transparent, accentColor.copy(alpha = 0.9f), Color.Transparent)
                    ),
                    start = Offset(20f, 1.5f),
                    end = Offset(size.width - 20f, 1.5f),
                    strokeWidth = 3f
                )
            },
        shape = RoundedCornerShape(16.dp),
        color = CarbonPanel,
        border = BorderStroke(
            1.dp,
            Brush.verticalGradient(listOf(MetallicRim, CarbonStroke))
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(CarbonElevated.copy(alpha = 0.55f), CarbonPanel)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(accentColor.copy(alpha = 0.22f), accentColor.copy(alpha = 0.08f))
                        )
                    )
                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 1.1.sp
                    ),
                    color = SteelMist,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = PureWhite,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun TajuPrimaryButton(
    text: String,
    subtitle: String? = null,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    height: Dp = 66.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.968f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 550f),
        label = "primary_btn_scale"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.65f else 0.34f,
        animationSpec = tween(durationMillis = 160),
        label = "primary_btn_glow"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "primary_sheen")
    val sheenOffset by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheen_pos"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .fillMaxWidth()
            .height(height)
            .shadow(
                elevation = if (isPressed) 4.dp else 14.dp,
                shape = RoundedCornerShape(18.dp),
                ambientColor = RacingRedBright.copy(alpha = glowAlpha),
                spotColor = RacingRedBright.copy(alpha = glowAlpha)
            )
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(RacingRedDark, RacingRed, RacingRedBright)
                )
            )
            .drawBehind {
                // Subtle sweeping sheen
                val sheenX = size.width * sheenOffset
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            PureWhite.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        start = Offset(sheenX - size.width * 0.22f, 0f),
                        end = Offset(sheenX + size.width * 0.22f, size.height)
                    )
                )
                // Specular top bevel edge
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            PureWhite.copy(alpha = 0.15f),
                            PureWhite.copy(alpha = 0.55f),
                            PureWhite.copy(alpha = 0.15f)
                        )
                    ),
                    start = Offset(18f, 1.5f),
                    end = Offset(size.width - 18f, 1.5f),
                    strokeWidth = 2.5f
                )
            }
            .border(
                width = 1.5.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        PureWhite.copy(alpha = if (isPressed) 0.65f else 0.35f),
                        RacingRedBright.copy(alpha = 0.85f)
                    )
                ),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = PureWhite),
                onClick = onClick
            )
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.16f))
                        .border(1.dp, PureWhite.copy(alpha = 0.3f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.2.sp
                        ),
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.1.sp
                            ),
                            color = PureWhite.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(CarbonVoid.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun TajuSecondaryButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    accentColor: Color = PureWhite,
    hasBadgeDot: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.968f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 550f),
        label = "secondary_btn_scale"
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.55f else 0.18f,
        animationSpec = tween(durationMillis = 150),
        label = "secondary_btn_glow"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .height(54.dp)
            .shadow(
                elevation = if (isPressed) 2.dp else 8.dp,
                shape = RoundedCornerShape(15.dp),
                ambientColor = accentColor.copy(alpha = glowAlpha),
                spotColor = accentColor.copy(alpha = glowAlpha)
            )
            .clip(RoundedCornerShape(15.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CarbonElevated.copy(alpha = 0.95f),
                        CarbonPanel
                    )
                )
            )
            .drawBehind {
                // Subtle accent top highlight
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            accentColor.copy(alpha = if (isPressed) 0.85f else 0.45f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(14f, 1.5f),
                    end = Offset(size.width - 14f, 1.5f),
                    strokeWidth = 2f
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (isPressed) accentColor.copy(alpha = 0.85f) else MetallicRim,
                        CarbonStroke
                    )
                ),
                shape = RoundedCornerShape(15.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accentColor),
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    letterSpacing = 1.1.sp
                ),
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (hasBadgeDot) {
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }
        }
    }
}

@Composable
fun ScreenTopBar(
    title: String,
    subtitle: String,
    onBackClick: () -> Unit,
    backTestTag: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(13.dp),
            color = CarbonPanel,
            border = BorderStroke(
                1.dp,
                Brush.verticalGradient(listOf(MetallicRim, CarbonStroke))
            ),
            modifier = Modifier.shadow(6.dp, RoundedCornerShape(13.dp))
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .testTag(backTestTag)
                    .size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back_button),
                    tint = PureWhite
                )
            }
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 20.sp),
                color = PureWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 14.dp, height = 2.5.dp)
                        .clip(CircleShape)
                        .background(RacingRedBright)
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp
                    ),
                    color = RacingRedBright,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PerformanceStatBar(
    label: String,
    value: Float,
    color: Color = RacingRedBright,
    modifier: Modifier = Modifier,
    largeReadout: Boolean = false
) {
    val animatedFraction by animateFloatAsState(
        targetValue = value.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 360),
        label = "stat_bar_fill"
    )
    val numericValue = (value.coerceIn(0f, 1f) * 100).toInt()

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = if (largeReadout) 10.sp else 10.sp,
                    letterSpacing = 0.8.sp
                ),
                color = SteelMist,
                maxLines = 1
            )
            Text(
                text = "$numericValue",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = if (largeReadout) 14.sp else 11.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = PureWhite
            )
        }
        Spacer(modifier = Modifier.height(if (largeReadout) 5.dp else 4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (largeReadout) 8.dp else 6.dp)
                .clip(CircleShape)
                .background(CarbonVoid)
                .border(0.75.dp, CarbonStroke, CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFraction)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(color.copy(alpha = 0.65f), color, PureWhite.copy(alpha = 0.85f))
                        )
                    )
            )
        }
    }
}

@Composable
fun rememberAmbientMenuPhase(): Float {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_backdrop")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_phase"
    )
    return phase
}

fun Modifier.racingGridBackground(ambientPhase: Float = 0f): Modifier = this.drawBehind {
    if (size.width <= 0f || size.height <= 0f) return@drawBehind
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(CarbonVoid, PitCharcoal, CarbonVoid)
        )
    )
    val driftX = cos(ambientPhase) * size.width * 0.08f
    val driftY = sin(ambientPhase) * size.height * 0.05f

    // Primary crimson ambient aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                RacingRed.copy(alpha = 0.17f),
                RacingRedDark.copy(alpha = 0.06f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.34f + driftX, size.height * 0.36f + driftY),
            radius = size.width * 0.72f
        ),
        radius = size.width * 0.72f,
        center = Offset(size.width * 0.34f + driftX, size.height * 0.36f + driftY)
    )
    // Secondary subtle cyan telemetry aura
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                TelemetryCyan.copy(alpha = 0.09f),
                Color.Transparent
            ),
            center = Offset(size.width * 0.78f - driftX, size.height * 0.25f - driftY),
            radius = size.width * 0.48f
        ),
        radius = size.width * 0.48f,
        center = Offset(size.width * 0.78f - driftX, size.height * 0.25f - driftY)
    )

    // Subtle precision telemetry grid
    val step = 52f
    var x = 0f
    while (x < size.width) {
        drawLine(
            color = Color.White.copy(alpha = 0.025f),
            start = Offset(x, 0f),
            end = Offset(x, size.height),
            strokeWidth = 1f
        )
        x += step
    }
    var y = 0f
    while (y < size.height) {
        drawLine(
            color = Color.White.copy(alpha = 0.025f),
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1f
        )
        y += step
    }

    // Subtle diagonal motorsport speed streaks at top-left / bottom-right corners
    for (i in 0..2) {
        val offset = i * 26f
        drawLine(
            color = RacingRed.copy(alpha = 0.055f),
            start = Offset(size.width * 0.62f + offset, 0f),
            end = Offset(size.width * 0.48f + offset, size.height),
            strokeWidth = 2f
        )
    }
}
