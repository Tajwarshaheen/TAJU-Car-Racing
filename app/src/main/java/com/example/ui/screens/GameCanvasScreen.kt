package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.RacingEngine
import com.example.game.SteerInput
import com.example.model.CarCatalog
import com.example.model.GameUiState
import com.example.ui.components.TajuPrimaryButton
import com.example.ui.components.TajuSecondaryButton
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.CoinGold
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlinx.coroutines.delay

@Composable
fun GameCanvasScreen(
    uiState: GameUiState,
    onBackClick: () -> Unit,
    onGameOver: (score: Int, coinsEarned: Int, distanceMeters: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedCar = CarCatalog.getById(uiState.selectedCarId)
    val engine = remember { RacingEngine() }
    var sessionState by remember { mutableStateOf(engine.state) }
    var isPaused by remember { mutableStateOf(false) }

    var touchSteer by remember { mutableStateOf(SteerInput.NONE) }
    var leftKeyDown by remember { mutableStateOf(false) }
    var rightKeyDown by remember { mutableStateOf(false) }

    val activeSteer = when {
        leftKeyDown && !rightKeyDown -> SteerInput.LEFT
        rightKeyDown && !leftKeyDown -> SteerInput.RIGHT
        else -> touchSteer
    }
    val currentSteer by rememberUpdatedState(activeSteer)
    val currentCar by rememberUpdatedState(selectedCar)

    // Pre-allocated Path objects to avoid per-frame GC allocations
    val scratchPath = remember { Path() }
    val mountainPathBack = remember { Path() }
    val mountainPathFront = remember { Path() }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && !sessionState.isGameOver) {
                isPaused = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // 60 FPS Racing Loop — reads currentSteer via rememberUpdatedState so steering is always live
    LaunchedEffect(isPaused, sessionState.isGameOver) {
        if (isPaused || sessionState.isGameOver) {
            touchSteer = SteerInput.NONE
            leftKeyDown = false
            rightKeyDown = false
            return@LaunchedEffect
        }

        var lastFrameNanos = 0L
        while (!isPaused && !engine.state.isGameOver) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSeconds = (frameNanos - lastFrameNanos) / 1_000_000_000f
                    val speedBonus = 0.85f + currentCar.topSpeedStat * 0.25f
                    val handlingBonus = 0.90f + currentCar.handlingStat * 0.30f
                    sessionState = engine.step(
                        deltaSeconds = deltaSeconds,
                        steer = currentSteer,
                        topSpeedBonus = speedBonus,
                        handlingBonus = handlingBonus
                    )
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    LaunchedEffect(sessionState.isGameOver) {
        if (sessionState.isGameOver) {
            delay(340L)
            onGameOver(
                sessionState.score,
                sessionState.coinsCollected,
                sessionState.distanceMeters.toInt()
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CarbonVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                val isDown = keyEvent.type == KeyEventType.KeyDown
                val isUp = keyEvent.type == KeyEventType.KeyUp
                when (keyEvent.key) {
                    Key.DirectionLeft, Key.A -> {
                        if (isDown) leftKeyDown = true
                        if (isUp) leftKeyDown = false
                        true
                    }
                    Key.DirectionRight, Key.D -> {
                        if (isDown) rightKeyDown = true
                        if (isUp) rightKeyDown = false
                        true
                    }
                    Key.Escape, Key.P -> {
                        if (isDown && !sessionState.isGameOver) {
                            isPaused = !isPaused
                        }
                        true
                    }
                    else -> false
                }
            }
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("game_canvas_surface")
                .pointerInput(isPaused, sessionState.isGameOver) {
                    if (isPaused || sessionState.isGameOver) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val activePointer = event.changes.firstOrNull { it.pressed }
                            if (activePointer == null || event.type == PointerEventType.Release) {
                                touchSteer = SteerInput.NONE
                            } else {
                                val deltaX = activePointer.position.x - activePointer.previousPosition.x
                                touchSteer = when {
                                    abs(deltaX) > 2.5f -> if (deltaX < 0f) SteerInput.LEFT else SteerInput.RIGHT
                                    activePointer.position.x < size.width / 2f -> SteerInput.LEFT
                                    else -> SteerInput.RIGHT
                                }
                            }
                        }
                    }
                }
        ) {
            drawPseudo3DHighway(
                sessionState = sessionState,
                carPrimary = selectedCar.primaryColor,
                carStripe = selectedCar.stripeColor,
                scratchPath = scratchPath,
                mountainPathBack = mountainPathBack,
                mountainPathFront = mountainPathFront
            )
        }

        // Top Live Telemetry HUD (stays cleanly in upper sky zone above horizon)
        GameHudOverlay(
            score = sessionState.score,
            distanceMeters = sessionState.distanceMeters.toInt(),
            coins = sessionState.coinsCollected,
            speedKmh = sessionState.speedKmh,
            isPaused = isPaused,
            onBackClick = onBackClick,
            onTogglePause = {
                if (!sessionState.isGameOver) {
                    isPaused = !isPaused
                }
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Responsive Left & Right Touch Steering Pads
        if (!isPaused && !sessionState.isGameOver) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SteerTouchPad(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.cd_steer_left),
                    isActive = activeSteer == SteerInput.LEFT,
                    testTag = "steer_left_button",
                    onPressChange = { pressed ->
                        touchSteer = if (pressed) SteerInput.LEFT else SteerInput.NONE
                    }
                )
                SteerTouchPad(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.cd_steer_right),
                    isActive = activeSteer == SteerInput.RIGHT,
                    testTag = "steer_right_button",
                    onPressChange = { pressed ->
                        touchSteer = if (pressed) SteerInput.RIGHT else SteerInput.NONE
                    }
                )
            }
        }

        // Pause Overlay Modal
        if (isPaused && !sessionState.isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CarbonVoid.copy(alpha = 0.72f))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .testTag("pause_overlay_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = CarbonPanel,
                    border = BorderStroke(1.5.dp, RacingRed.copy(alpha = 0.75f))
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.game_paused_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = stringResource(R.string.game_paused_subtitle),
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelMist,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        TajuPrimaryButton(
                            text = stringResource(R.string.hud_resume),
                            icon = Icons.Filled.PlayArrow,
                            onClick = { isPaused = false },
                            testTag = "resume_race_button"
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TajuSecondaryButton(
                                text = stringResource(R.string.action_restart),
                                icon = Icons.Filled.Refresh,
                                onClick = {
                                    engine.reset()
                                    sessionState = engine.state
                                    isPaused = false
                                },
                                testTag = "pause_restart_button",
                                accentColor = RacingRedBright,
                                modifier = Modifier.weight(1f)
                            )
                            TajuSecondaryButton(
                                text = stringResource(R.string.action_main_menu),
                                icon = Icons.Filled.Home,
                                onClick = onBackClick,
                                testTag = "pause_menu_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SteerTouchPad(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    isActive: Boolean,
    testTag: String,
    onPressChange: (Boolean) -> Unit
) {
    val latestOnPressChange by rememberUpdatedState(onPressChange)
    Box(
        modifier = Modifier
            .testTag(testTag)
            .size(72.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isActive) RacingRed.copy(alpha = 0.88f) else CarbonElevated.copy(alpha = 0.68f)
            )
            .border(
                width = 1.5.dp,
                color = if (isActive) RacingRedBright else CarbonStroke.copy(alpha = 0.9f),
                shape = RoundedCornerShape(18.dp)
            )
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val anyPressed = event.changes.any { it.pressed }
                        latestOnPressChange(anyPressed)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = PureWhite,
            modifier = Modifier.size(36.dp)
        )
    }
}

/**
 * Perspective mapping helpers for the Pseudo-3D Highway
 */
private fun perspectiveProgress(z: Float): Float {
    val clamped = z.coerceIn(0f, 1.2f)
    return 0.24f * clamped + 0.76f * clamped * clamped
}

private fun perspectiveY(z: Float, horizonY: Float, totalH: Float): Float {
    return horizonY + (totalH - horizonY) * perspectiveProgress(z)
}

private fun perspectiveRoadWidth(z: Float, topW: Float, bottomW: Float): Float {
    return topW + (bottomW - topW) * perspectiveProgress(z)
}

private fun perspectiveCenterX(z: Float, vanishX: Float, baseCenterX: Float): Float {
    return vanishX + (baseCenterX - vanishX) * perspectiveProgress(z)
}

private val LANE_DIVIDER_OFFSETS = floatArrayOf(-1f / 6f, 1f / 6f)

private fun DrawScope.drawPseudo3DHighway(
    sessionState: com.example.game.RacingSessionState,
    carPrimary: Color,
    carStripe: Color,
    scratchPath: Path,
    mountainPathBack: Path,
    mountainPathFront: Path
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return
    val horizonY = h * 0.27f

    // Subtle vanishing point camera shift when steering
    val camShift = (sessionState.playerXNorm - 0.5f) * w * 0.11f
    val vanishX = w * 0.5f - camShift
    val baseCenterX = w * 0.5f - camShift * 0.25f

    // Wide highway: ~88% of playable screen width at the bottom, tapering to horizon
    val bottomRoadW = (w * 0.88f).coerceAtMost(920f)
    val topRoadW = w * 0.12f

    // 1. Sky & atmospheric sun glow
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0A1D47),
                Color(0xFF1D4ED8),
                Color(0xFF60A5FA),
                Color(0xFFBAE6FD)
            ),
            startY = 0f,
            endY = horizonY
        ),
        topLeft = Offset.Zero,
        size = Size(w, horizonY + 2f)
    )

    // Atmospheric sun orb on horizon
    val sunCenter = Offset(vanishX + w * 0.12f, horizonY * 0.76f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF7D6).copy(alpha = 0.85f),
                Color(0xFFFDE68A).copy(alpha = 0.30f),
                Color.Transparent
            ),
            center = sunCenter,
            radius = w * 0.26f
        ),
        radius = w * 0.26f,
        center = sunCenter
    )

    // 2. Layered parallax mountains along horizon
    val parallaxBack = -camShift * 0.35f
    mountainPathBack.reset()
    mountainPathBack.moveTo(-40f, horizonY)
    mountainPathBack.lineTo(w * 0.10f + parallaxBack, horizonY - h * 0.08f)
    mountainPathBack.lineTo(w * 0.28f + parallaxBack, horizonY - h * 0.03f)
    mountainPathBack.lineTo(w * 0.48f + parallaxBack, horizonY - h * 0.11f)
    mountainPathBack.lineTo(w * 0.70f + parallaxBack, horizonY - h * 0.04f)
    mountainPathBack.lineTo(w * 0.90f + parallaxBack, horizonY - h * 0.09f)
    mountainPathBack.lineTo(w + 40f, horizonY)
    mountainPathBack.close()
    drawPath(mountainPathBack, color = Color(0xFF1E3A5F).copy(alpha = 0.88f))

    val parallaxFront = -camShift * 0.55f
    mountainPathFront.reset()
    mountainPathFront.moveTo(-40f, horizonY)
    mountainPathFront.lineTo(w * 0.18f + parallaxFront, horizonY - h * 0.055f)
    mountainPathFront.lineTo(w * 0.36f + parallaxFront, horizonY - h * 0.015f)
    mountainPathFront.lineTo(w * 0.60f + parallaxFront, horizonY - h * 0.065f)
    mountainPathFront.lineTo(w * 0.82f + parallaxFront, horizonY - h * 0.025f)
    mountainPathFront.lineTo(w + 40f, horizonY)
    mountainPathFront.close()
    drawPath(mountainPathFront, color = Color(0xFF14273D))

    // 3. Perspective ground / grass bands for strong forward motion
    val segmentCount = 14
    val offset = sessionState.roadOffsetNorm
    for (i in 0 until segmentCount) {
        val z0 = (i.toFloat() / segmentCount)
        val z1 = ((i + 1).toFloat() / segmentCount)
        val y0 = perspectiveY(z0, horizonY, h)
        val y1 = perspectiveY(z1, horizonY, h)
        val bandIndex = (i - (offset * segmentCount).toInt() + segmentCount * 4) % 2
        val grassColor = if (bandIndex == 0) Color(0xFF1A3A24) else Color(0xFF132D1B)
        drawRect(
            color = grassColor,
            topLeft = Offset(0f, y0),
            size = Size(w, (y1 - y0) + 1.5f)
        )
    }

    // 4. Road shoulders & asphalt surface trapezoid
    val shoulderExtraTop = topRoadW * 0.14f
    val shoulderExtraBottom = bottomRoadW * 0.07f

    scratchPath.reset()
    scratchPath.moveTo(vanishX - topRoadW * 0.5f - shoulderExtraTop, horizonY)
    scratchPath.lineTo(vanishX + topRoadW * 0.5f + shoulderExtraTop, horizonY)
    scratchPath.lineTo(baseCenterX + bottomRoadW * 0.5f + shoulderExtraBottom, h)
    scratchPath.lineTo(baseCenterX - bottomRoadW * 0.5f - shoulderExtraBottom, h)
    scratchPath.close()
    drawPath(scratchPath, color = Color(0xFF2B2F3A))

    scratchPath.reset()
    scratchPath.moveTo(vanishX - topRoadW * 0.5f, horizonY)
    scratchPath.lineTo(vanishX + topRoadW * 0.5f, horizonY)
    scratchPath.lineTo(baseCenterX + bottomRoadW * 0.5f, h)
    scratchPath.lineTo(baseCenterX - bottomRoadW * 0.5f, h)
    scratchPath.close()
    drawPath(
        path = scratchPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color(0xFF232732), Color(0xFF181B22), Color(0xFF12141A)),
            startY = horizonY,
            endY = h
        )
    )

    // Subtle asphalt longitudinal tire-wear tracks in all 3 lanes
    for (lane in 0..2) {
        val laneNorm = RacingEngine.laneCenter(lane) - 0.5f
        val topX = vanishX + topRoadW * laneNorm
        val botX = baseCenterX + bottomRoadW * laneNorm
        drawLine(
            color = Color.Black.copy(alpha = 0.22f),
            start = Offset(topX, horizonY),
            end = Offset(botX, h),
            strokeWidth = 22f
        )
    }

    // 5. Yellow left/right inner edge lines & White outer shoulder lines
    drawPerspectiveStripe(scratchPath, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, h, -0.495f, 0.012f, Color(0xFFFACC15))
    drawPerspectiveStripe(scratchPath, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, h, 0.495f, 0.012f, Color(0xFFFACC15))
    drawPerspectiveStripe(scratchPath, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, h, -0.545f, 0.010f, PureWhite.copy(alpha = 0.85f))
    drawPerspectiveStripe(scratchPath, vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, h, 0.545f, 0.010f, PureWhite.copy(alpha = 0.85f))

    // 6. Animated scrolling white dashed lane dividers (3 clear lanes)
    val dashCount = 7
    val dashStep = 1f / dashCount
    val scrollZ = (sessionState.roadOffsetNorm * 2.5f) % dashStep
    for (d in 0..dashCount) {
        val zStart = (d * dashStep + scrollZ - dashStep).coerceAtLeast(0f)
        val zEnd = (zStart + dashStep * 0.52f).coerceAtMost(1.02f)
        if (zEnd <= 0f || zStart >= 1f) continue

        for (laneOffset in LANE_DIVIDER_OFFSETS) {
            drawPerspectiveQuadSegment(
                path = scratchPath,
                z0 = zStart,
                z1 = zEnd,
                xNormFromCenter = laneOffset,
                halfWidthNorm = 0.008f,
                vanishX = vanishX,
                baseCenterX = baseCenterX,
                topW = topRoadW,
                bottomW = bottomRoadW,
                horizonY = horizonY,
                totalH = h,
                color = PureWhite.copy(alpha = 0.9f)
            )
        }
    }

    // 7. Highway guardrails (metallic rails + perspective posts)
    drawGuardrail(vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, h, isLeft = true, scrollNorm = sessionState.roadOffsetNorm)
    drawGuardrail(vanishX, baseCenterX, topRoadW, bottomRoadW, horizonY, h, isLeft = false, scrollNorm = sessionState.roadOffsetNorm)

    // 8. Roadside trees & highway chevron signs (back-to-front in perspective)
    val propCount = 6
    val propStep = 1f / propCount
    val propScroll = (sessionState.roadOffsetNorm * 1.8f) % propStep
    for (i in 0 until propCount) {
        val z = (i * propStep + propScroll).coerceIn(0.02f, 1.05f)
        val py = perspectiveY(z, horizonY, h)
        val rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW)
        val cx = perspectiveCenterX(z, vanishX, baseCenterX)
        val scale = 0.16f + 0.94f * perspectiveProgress(z)

        // Left & Right trees
        drawRoadsideTree(
            basePos = Offset(cx - rw * 0.72f - scale * 24f, py),
            scale = scale
        )
        drawRoadsideTree(
            basePos = Offset(cx + rw * 0.72f + scale * 24f, py),
            scale = scale
        )

        // Alternating highway chevron signposts
        if (i % 2 == 0) {
            drawRoadSign(
                basePos = Offset(cx - rw * 0.61f, py),
                scale = scale
            )
        } else {
            drawRoadSign(
                basePos = Offset(cx + rw * 0.61f, py),
                scale = scale
            )
        }
    }

    // 9. Collectible spinning 3D gold coins
    val spinFactor = abs(cos(sessionState.elapsedSeconds * 5.5f)).coerceAtLeast(0.28f)
    sessionState.coins.forEach { coin ->
        val z = coin.yNorm.coerceIn(0f, 1.08f)
        val cy = perspectiveY(z, horizonY, h)
        val rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW)
        val cxRoad = perspectiveCenterX(z, vanishX, baseCenterX)
        val cx = cxRoad + (coin.xNorm - 0.5f) * rw
        val radius = (rw * 0.055f).coerceIn(5f, 24f)

        // Ground shadow
        drawOval(
            color = Color.Black.copy(alpha = 0.45f),
            topLeft = Offset(cx - radius * 0.8f, cy + radius * 0.65f),
            size = Size(radius * 1.6f, radius * 0.45f)
        )
        // Outer glow
        drawCircle(
            color = CoinGold.copy(alpha = 0.25f),
            radius = radius * 1.4f,
            center = Offset(cx, cy)
        )
        // Spinning 3D coin face
        drawOval(
            color = CoinGold,
            topLeft = Offset(cx - radius * spinFactor, cy - radius),
            size = Size(radius * 2f * spinFactor, radius * 2f)
        )
        drawOval(
            color = Color(0xFFFFF3C4),
            topLeft = Offset(cx - radius * 0.45f * spinFactor, cy - radius * 0.55f),
            size = Size(radius * 0.9f * spinFactor, radius * 1.1f)
        )
    }

    // 10. Perspective Traffic Vehicles (sorted back-to-front by z)
    val sortedTraffic = sessionState.traffic.sortedBy { it.yNorm }
    sortedTraffic.forEach { car ->
        val z = car.yNorm.coerceIn(0f, 1.15f)
        val cy = perspectiveY(z, horizonY, h)
        val rw = perspectiveRoadWidth(z, topRoadW, bottomRoadW)
        val cxRoad = perspectiveCenterX(z, vanishX, baseCenterX)
        val cx = cxRoad + (car.xNorm - 0.5f) * rw
        val carW = rw * 0.225f
        val carH = carW * 0.86f // 3D rear-chase foreshortened height

        val bodyColor = when (car.styleIndex) {
            0 -> Color(0xFF2563EB)
            1 -> Color(0xFFD97706)
            2 -> Color(0xFF94A3B8)
            else -> Color(0xFF059669)
        }
        drawPerspectiveTrafficCar(
            centerBottom = Offset(cx, cy),
            carSize = Size(carW, carH),
            bodyColor = bodyColor,
            scratchPath = scratchPath
        )
    }

    // 11. Player 3D Sports Car at bottom of road with steering tilt & shadow
    val pz = RacingEngine.PLAYER_Y_NORM
    val py = perspectiveY(pz, horizonY, h)
    val pRoadW = perspectiveRoadWidth(pz, topRoadW, bottomRoadW)
    val pRoadCenter = perspectiveCenterX(pz, vanishX, baseCenterX)
    val px = pRoadCenter + (sessionState.playerXNorm - 0.5f) * pRoadW
    val pCarW = pRoadW * 0.245f
    val pCarH = pCarW * 0.84f
    val tiltDegrees = sessionState.smoothSteer * 5.5f
    val bounceOffset = sin(sessionState.elapsedSeconds * 28f) * 1.2f

    drawPerspectivePlayerCar(
        centerBottom = Offset(px, py + bounceOffset),
        carSize = Size(pCarW, pCarH),
        primaryColor = carPrimary,
        stripeColor = carStripe,
        tiltDegrees = tiltDegrees,
        smoothSteer = sessionState.smoothSteer,
        scratchPath = scratchPath
    )

    // Atmospheric horizon blend line
    drawLine(
        color = Color(0xFFBAE6FD).copy(alpha = 0.35f),
        start = Offset(0f, horizonY),
        end = Offset(w, horizonY),
        strokeWidth = 2f
    )

    // Crash flash
    if (sessionState.collisionFlashAlpha > 0f) {
        drawRect(
            color = RacingRedBright.copy(alpha = sessionState.collisionFlashAlpha * 0.45f),
            size = size
        )
    }
}

private fun DrawScope.drawPerspectiveStripe(
    path: Path,
    vanishX: Float,
    baseCenterX: Float,
    topW: Float,
    bottomW: Float,
    horizonY: Float,
    totalH: Float,
    xNormFromCenter: Float,
    halfWidthNorm: Float,
    color: Color
) {
    path.reset()
    path.moveTo(vanishX + topW * (xNormFromCenter - halfWidthNorm), horizonY)
    path.lineTo(vanishX + topW * (xNormFromCenter + halfWidthNorm), horizonY)
    path.lineTo(baseCenterX + bottomW * (xNormFromCenter + halfWidthNorm), totalH)
    path.lineTo(baseCenterX + bottomW * (xNormFromCenter - halfWidthNorm), totalH)
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawPerspectiveQuadSegment(
    path: Path,
    z0: Float,
    z1: Float,
    xNormFromCenter: Float,
    halfWidthNorm: Float,
    vanishX: Float,
    baseCenterX: Float,
    topW: Float,
    bottomW: Float,
    horizonY: Float,
    totalH: Float,
    color: Color
) {
    val y0 = perspectiveY(z0, horizonY, totalH)
    val y1 = perspectiveY(z1, horizonY, totalH)
    val w0 = perspectiveRoadWidth(z0, topW, bottomW)
    val w1 = perspectiveRoadWidth(z1, topW, bottomW)
    val c0 = perspectiveCenterX(z0, vanishX, baseCenterX)
    val c1 = perspectiveCenterX(z1, vanishX, baseCenterX)

    path.reset()
    path.moveTo(c0 + w0 * (xNormFromCenter - halfWidthNorm), y0)
    path.lineTo(c0 + w0 * (xNormFromCenter + halfWidthNorm), y0)
    path.lineTo(c1 + w1 * (xNormFromCenter + halfWidthNorm), y1)
    path.lineTo(c1 + w1 * (xNormFromCenter - halfWidthNorm), y1)
    path.close()
    drawPath(path, color = color)
}

private fun DrawScope.drawGuardrail(
    vanishX: Float,
    baseCenterX: Float,
    topW: Float,
    bottomW: Float,
    horizonY: Float,
    totalH: Float,
    isLeft: Boolean,
    scrollNorm: Float
) {
    val edgeMult = if (isLeft) -0.585f else 0.585f
    val topX = vanishX + topW * edgeMult
    val botX = baseCenterX + bottomW * edgeMult
    val topRailY = horizonY - 3f
    val botRailY = totalH - 18f

    // Continuous metallic steel beam
    drawLine(
        color = Color(0xFF94A3B8),
        start = Offset(topX, topRailY),
        end = Offset(botX, botRailY),
        strokeWidth = 6f
    )
    drawLine(
        color = Color(0xFFE2E8F0),
        start = Offset(topX, topRailY - 1.5f),
        end = Offset(botX, botRailY - 2f),
        strokeWidth = 2f
    )

    // Scrolling guardrail posts
    val postCount = 8
    val step = 1f / postCount
    val scrollZ = (scrollNorm * 2.2f) % step
    for (i in 0 until postCount) {
        val z = (i * step + scrollZ).coerceIn(0.02f, 1.05f)
        val py = perspectiveY(z, horizonY, totalH)
        val rw = perspectiveRoadWidth(z, topW, bottomW)
        val cx = perspectiveCenterX(z, vanishX, baseCenterX)
        val px = cx + rw * edgeMult
        val postH = 6f + 22f * perspectiveProgress(z)
        val postW = 2f + 4f * perspectiveProgress(z)
        drawRect(
            color = Color(0xFF475569),
            topLeft = Offset(px - postW / 2f, py - postH),
            size = Size(postW, postH)
        )
    }
}

private fun DrawScope.drawRoadsideTree(basePos: Offset, scale: Float) {
    val trunkW = 8f * scale
    val trunkH = 22f * scale
    val crownR = 26f * scale

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.28f),
        topLeft = Offset(basePos.x - crownR * 0.7f, basePos.y - 3f * scale),
        size = Size(crownR * 1.4f, 8f * scale)
    )
    // Trunk
    drawRect(
        color = Color(0xFF452719),
        topLeft = Offset(basePos.x - trunkW / 2f, basePos.y - trunkH),
        size = Size(trunkW, trunkH)
    )
    // Layered foliage
    drawCircle(
        color = Color(0xFF14532D),
        radius = crownR,
        center = Offset(basePos.x, basePos.y - trunkH - crownR * 0.65f)
    )
    drawCircle(
        color = Color(0xFF16A34A),
        radius = crownR * 0.78f,
        center = Offset(basePos.x - crownR * 0.14f, basePos.y - trunkH - crownR * 0.95f)
    )
}

private fun DrawScope.drawRoadSign(basePos: Offset, scale: Float) {
    val poleH = 30f * scale
    val boardW = 14f * scale
    val boardH = 18f * scale
    drawRect(
        color = Color(0xFF94A3B8),
        topLeft = Offset(basePos.x - 1.5f * scale, basePos.y - poleH),
        size = Size(3f * scale, poleH)
    )
    drawRect(
        color = RacingRed,
        topLeft = Offset(basePos.x - boardW / 2f, basePos.y - poleH - boardH),
        size = Size(boardW, boardH)
    )
    drawRect(
        color = PureWhite,
        topLeft = Offset(basePos.x - boardW * 0.3f, basePos.y - poleH - boardH * 0.75f),
        size = Size(boardW * 0.6f, boardH * 0.5f)
    )
}

private fun DrawScope.drawPerspectiveTrafficCar(
    centerBottom: Offset,
    carSize: Size,
    bodyColor: Color,
    scratchPath: Path
) {
    val w = carSize.width
    val h = carSize.height
    val left = centerBottom.x - w / 2f
    val top = centerBottom.y - h

    // Ground shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.55f),
        topLeft = Offset(left - w * 0.08f, centerBottom.y - h * 0.16f),
        size = Size(w * 1.16f, h * 0.28f)
    )

    // Rear wheels
    val wheelW = w * 0.18f
    val wheelH = h * 0.28f
    drawRoundRect(Color(0xFF090A0D), Offset(left + w * 0.04f, centerBottom.y - wheelH * 0.9f), Size(wheelW, wheelH), CornerRadius(3f, 3f))
    drawRoundRect(Color(0xFF090A0D), Offset(left + w - wheelW - w * 0.04f, centerBottom.y - wheelH * 0.9f), Size(wheelW, wheelH), CornerRadius(3f, 3f))

    // Lower body chassis
    drawRoundRect(
        color = bodyColor,
        topLeft = Offset(left, top + h * 0.34f),
        size = Size(w, h * 0.58f),
        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
    )

    // Tapered 3D cabin & roof
    scratchPath.reset()
    scratchPath.moveTo(left + w * 0.12f, top + h * 0.38f)
    scratchPath.lineTo(left + w * 0.22f, top)
    scratchPath.lineTo(left + w * 0.78f, top)
    scratchPath.lineTo(left + w * 0.88f, top + h * 0.38f)
    scratchPath.close()
    drawPath(scratchPath, color = bodyColor.copy(alpha = 0.88f))

    // Rear windshield
    scratchPath.reset()
    scratchPath.moveTo(left + w * 0.18f, top + h * 0.36f)
    scratchPath.lineTo(left + w * 0.25f, top + h * 0.08f)
    scratchPath.lineTo(left + w * 0.75f, top + h * 0.08f)
    scratchPath.lineTo(left + w * 0.82f, top + h * 0.36f)
    scratchPath.close()
    drawPath(scratchPath, color = Color(0xFF0F172A))

    // Rear bumper & glowing taillights
    drawRect(
        color = Color(0xFF111318),
        topLeft = Offset(left + w * 0.05f, top + h * 0.74f),
        size = Size(w * 0.90f, h * 0.16f)
    )
    drawRoundRect(
        color = RacingRedBright,
        topLeft = Offset(left + w * 0.08f, top + h * 0.48f),
        size = Size(w * 0.22f, h * 0.14f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    drawRoundRect(
        color = RacingRedBright,
        topLeft = Offset(left + w * 0.70f, top + h * 0.48f),
        size = Size(w * 0.22f, h * 0.14f),
        cornerRadius = CornerRadius(3f, 3f)
    )
}

private fun DrawScope.drawPerspectivePlayerCar(
    centerBottom: Offset,
    carSize: Size,
    primaryColor: Color,
    stripeColor: Color,
    tiltDegrees: Float,
    smoothSteer: Float,
    scratchPath: Path
) {
    val w = carSize.width
    val h = carSize.height
    val left = centerBottom.x - w / 2f
    val top = centerBottom.y - h

    // Forward headlight cone glow onto asphalt
    scratchPath.reset()
    scratchPath.moveTo(left + w * 0.15f, top + h * 0.15f)
    scratchPath.lineTo(left + w * 0.85f, top + h * 0.15f)
    scratchPath.lineTo(left + w * 1.35f, top - h * 1.45f)
    scratchPath.lineTo(left - w * 0.35f, top - h * 1.45f)
    scratchPath.close()
    drawPath(
        path = scratchPath,
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, TelemetryCyan.copy(alpha = 0.20f)),
            startY = top - h * 1.45f,
            endY = top + h * 0.15f
        )
    )

    // Ground shadow shifted subtly opposite to steering
    drawOval(
        color = Color.Black.copy(alpha = 0.65f),
        topLeft = Offset(left - w * 0.12f - smoothSteer * 6f, centerBottom.y - h * 0.18f),
        size = Size(w * 1.24f, h * 0.30f)
    )

    rotate(degrees = tiltDegrees, pivot = Offset(centerBottom.x, centerBottom.y - h * 0.4f)) {
        // Wide rear performance tires
        val wheelW = w * 0.19f
        val wheelH = h * 0.30f
        drawRoundRect(Color(0xFF07080B), Offset(left - w * 0.02f, centerBottom.y - wheelH * 0.92f), Size(wheelW, wheelH), CornerRadius(5f, 5f))
        drawRoundRect(Color(0xFF07080B), Offset(left + w - wheelW + w * 0.02f, centerBottom.y - wheelH * 0.92f), Size(wheelW, wheelH), CornerRadius(5f, 5f))

        // Main sculpted sports car body
        drawRoundRect(
            color = primaryColor,
            topLeft = Offset(left, top + h * 0.30f),
            size = Size(w, h * 0.60f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )

        // Tapered aerodynamic cockpit
        scratchPath.reset()
        scratchPath.moveTo(left + w * 0.14f, top + h * 0.36f)
        scratchPath.lineTo(left + w * 0.26f, top + h * 0.02f)
        scratchPath.lineTo(left + w * 0.74f, top + h * 0.02f)
        scratchPath.lineTo(left + w * 0.86f, top + h * 0.36f)
        scratchPath.close()
        drawPath(scratchPath, color = primaryColor)

        // Rear windshield with subtle sky reflection
        scratchPath.reset()
        scratchPath.moveTo(left + w * 0.20f, top + h * 0.34f)
        scratchPath.lineTo(left + w * 0.29f, top + h * 0.08f)
        scratchPath.lineTo(left + w * 0.71f, top + h * 0.08f)
        scratchPath.lineTo(left + w * 0.80f, top + h * 0.34f)
        scratchPath.close()
        drawPath(
            path = scratchPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1E293B), Color(0xFF090D16)),
                startY = top + h * 0.08f,
                endY = top + h * 0.34f
            )
        )

        // Center racing stripe across roof & decklid
        drawRect(
            color = stripeColor.copy(alpha = 0.88f),
            topLeft = Offset(centerBottom.x - w * 0.055f, top + h * 0.03f),
            size = Size(w * 0.11f, h * 0.84f)
        )

        // Carbon rear spoiler wing & uprights
        drawRect(Color(0xFF0A0B0E), Offset(left + w * 0.24f, top + h * 0.20f), Size(w * 0.06f, h * 0.14f))
        drawRect(Color(0xFF0A0B0E), Offset(left + w * 0.70f, top + h * 0.20f), Size(w * 0.06f, h * 0.14f))
        drawRoundRect(
            color = Color(0xFF0F1218),
            topLeft = Offset(left + w * 0.06f, top + h * 0.14f),
            size = Size(w * 0.88f, h * 0.08f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Rear diffuser + twin exhausts
        drawRoundRect(
            color = Color(0xFF0C0E13),
            topLeft = Offset(left + w * 0.08f, top + h * 0.72f),
            size = Size(w * 0.84f, h * 0.18f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawCircle(Color(0xFF94A3B8), radius = w * 0.045f, center = Offset(left + w * 0.24f, top + h * 0.82f))
        drawCircle(Color(0xFF94A3B8), radius = w * 0.045f, center = Offset(left + w * 0.76f, top + h * 0.82f))

        // Glowing full-width crimson LED taillight signature
        drawRoundRect(
            color = RacingRedBright,
            topLeft = Offset(left + w * 0.09f, top + h * 0.50f),
            size = Size(w * 0.26f, h * 0.11f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = RacingRedBright,
            topLeft = Offset(left + w * 0.65f, top + h * 0.50f),
            size = Size(w * 0.26f, h * 0.11f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRect(
            color = RacingRedBright.copy(alpha = 0.65f),
            topLeft = Offset(left + w * 0.35f, top + h * 0.53f),
            size = Size(w * 0.30f, h * 0.04f)
        )
    }
}
