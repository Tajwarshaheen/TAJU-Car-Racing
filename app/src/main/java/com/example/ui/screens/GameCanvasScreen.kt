package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface as AndroidSurface
import android.view.WindowManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.game.RacingSessionState
import com.example.game.SteerInput
import com.example.model.CameraMode
import com.example.model.CarCatalog
import com.example.model.ControlLayout
import com.example.model.ControlScheme
import com.example.model.GameMode
import com.example.model.GameUiState
import com.example.model.MapCatalog
import com.example.ui.components.TajuPrimaryButton
import com.example.ui.components.TajuSecondaryButton
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.CarbonVoid
import com.example.ui.theme.EmeraldCheck
import com.example.ui.theme.PitCharcoal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan
import kotlin.math.abs
import kotlinx.coroutines.delay

@Composable
fun GameCanvasScreen(
    uiState: GameUiState,
    sessionState: RacingSessionState,
    isPaused: Boolean,
    onStepRace: (
        deltaSeconds: Float,
        steer: SteerInput,
        accelerate: Boolean,
        brake: Boolean,
        nitro: Boolean
    ) -> Unit,
    onSetPaused: (Boolean) -> Unit,
    onPauseAudio: () -> Unit,
    onEndFreeDrive: () -> Unit,
    onRestartRace: () -> Unit,
    onBackClick: () -> Unit,
    onCycleCamera: () -> Unit,
    onGameOver: () -> Unit,
    onOpenMusicPlayer: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val selectedCar = CarCatalog.getCustomizedCar(uiState)
    val selectedMap = MapCatalog.getById(sessionState.mapId)
    val controlScheme = uiState.settings.controlScheme
    val controlLayout = uiState.settings.controlLayout

    var touchSteer by remember { mutableStateOf(SteerInput.NONE) }
    var tiltSteer by remember { mutableStateOf(SteerInput.NONE) }
    var leftKeyDown by remember { mutableStateOf(false) }
    var rightKeyDown by remember { mutableStateOf(false) }

    var touchAccelerate by remember { mutableStateOf(false) }
    var touchBrake by remember { mutableStateOf(false) }
    var touchNitro by remember { mutableStateOf(false) }
    var accelKeyDown by remember { mutableStateOf(false) }
    var brakeKeyDown by remember { mutableStateOf(false) }
    var nitroKeyDown by remember { mutableStateOf(false) }

    val activeSteer = when {
        leftKeyDown && !rightKeyDown -> SteerInput.LEFT
        rightKeyDown && !leftKeyDown -> SteerInput.RIGHT
        touchSteer != SteerInput.NONE -> touchSteer
        controlScheme == ControlScheme.TILT_STEER -> tiltSteer
        else -> SteerInput.NONE
    }
    val isAccelerateHeld = touchAccelerate || accelKeyDown
    val isBrakeHeld = touchBrake || brakeKeyDown
    val isNitroHeld = touchNitro || nitroKeyDown

    val currentSteer by rememberUpdatedState(activeSteer)
    val currentAccelerate by rememberUpdatedState(isAccelerateHeld)
    val currentBrake by rememberUpdatedState(isBrakeHeld)
    val currentNitro by rememberUpdatedState(isNitroHeld)
    val latestOnStepRace by rememberUpdatedState(onStepRace)
    val latestOnSetPaused by rememberUpdatedState(onSetPaused)
    val latestOnPauseAudio by rememberUpdatedState(onPauseAudio)
    val latestIsGameOver by rememberUpdatedState(sessionState.isGameOver)

    val cameraMode = uiState.cameraMode
    val horizonRatio by animateFloatAsState(
        targetValue = when (cameraMode) {
            CameraMode.CHASE -> 0.33f
            CameraMode.HOOD -> 0.35f
            CameraMode.COCKPIT -> 0.34f
        },
        animationSpec = tween(durationMillis = 320),
        label = "cam_horizon"
    )
    val roadWidthScale by animateFloatAsState(
        targetValue = when (cameraMode) {
            CameraMode.CHASE -> 1.0f
            CameraMode.HOOD -> 1.18f
            CameraMode.COCKPIT -> 1.24f
        },
        animationSpec = tween(durationMillis = 320),
        label = "cam_road_scale"
    )
    val camTrackMult by animateFloatAsState(
        targetValue = when (cameraMode) {
            CameraMode.CHASE -> 0.11f
            CameraMode.HOOD -> 0.22f
            CameraMode.COCKPIT -> 0.26f
        },
        animationSpec = tween(durationMillis = 320),
        label = "cam_track_mult"
    )
    val chaseAlpha by animateFloatAsState(
        targetValue = if (cameraMode == CameraMode.CHASE) 1f else 0f,
        animationSpec = tween(durationMillis = 260),
        label = "chase_alpha"
    )
    val hoodAlpha by animateFloatAsState(
        targetValue = if (cameraMode == CameraMode.HOOD) 1f else 0f,
        animationSpec = tween(durationMillis = 260),
        label = "hood_alpha"
    )
    val cockpitAlpha by animateFloatAsState(
        targetValue = if (cameraMode == CameraMode.COCKPIT) 1f else 0f,
        animationSpec = tween(durationMillis = 260),
        label = "cockpit_alpha"
    )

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
            if (event == Lifecycle.Event.ON_PAUSE) {
                latestOnPauseAudio()
                if (!latestIsGameOver) {
                    latestOnSetPaused(true)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            latestOnPauseAudio()
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Accelerometer listener for TILT_STEER mode
    DisposableEffect(controlScheme, isPaused, sessionState.isGameOver, uiState.settings.steeringSensitivity) {
        if (controlScheme != ControlScheme.TILT_STEER || isPaused || sessionState.isGameOver) {
            tiltSteer = SteerInput.NONE
            onDispose { }
        } else {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
            val displayRotation = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    context.display?.rotation ?: AndroidSurface.ROTATION_90
                } else {
                    @Suppress("DEPRECATION")
                    (context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)
                        ?.defaultDisplay?.rotation ?: AndroidSurface.ROTATION_90
                }
            }.getOrDefault(AndroidSurface.ROTATION_90)

            val deadzone = (1.35f / uiState.settings.steeringSensitivity.coerceIn(0.6f, 1.5f))
                .coerceIn(0.75f, 2.2f)

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    if (event.values.size < 2) return
                    val rawY = event.values[1]
                    val tiltAxis = if (displayRotation == AndroidSurface.ROTATION_270) -rawY else rawY
                    tiltSteer = when {
                        tiltAxis > deadzone -> SteerInput.LEFT
                        tiltAxis < -deadzone -> SteerInput.RIGHT
                        else -> SteerInput.NONE
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            if (sensorManager != null && accelerometer != null) {
                sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_GAME)
            }
            onDispose {
                sensorManager?.unregisterListener(listener)
                tiltSteer = SteerInput.NONE
            }
        }
    }

    LaunchedEffect(isPaused, sessionState.isGameOver) {
        if (isPaused || sessionState.isGameOver) {
            touchSteer = SteerInput.NONE
            tiltSteer = SteerInput.NONE
            leftKeyDown = false
            rightKeyDown = false
            touchAccelerate = false
            touchBrake = false
            touchNitro = false
            accelKeyDown = false
            brakeKeyDown = false
            nitroKeyDown = false
            return@LaunchedEffect
        }

        var lastFrameNanos = 0L
        while (!isPaused && !latestIsGameOver) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSeconds = (frameNanos - lastFrameNanos) / 1_000_000_000f
                    latestOnStepRace(
                        deltaSeconds,
                        currentSteer,
                        currentAccelerate,
                        currentBrake,
                        currentNitro
                    )
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    LaunchedEffect(sessionState.isGameOver) {
        if (sessionState.isGameOver) {
            delay(340L)
            onGameOver()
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
                    Key.DirectionUp, Key.W -> {
                        if (isDown) accelKeyDown = true
                        if (isUp) accelKeyDown = false
                        true
                    }
                    Key.DirectionDown, Key.S -> {
                        if (isDown) brakeKeyDown = true
                        if (isUp) brakeKeyDown = false
                        true
                    }
                    Key.Spacebar, Key.ShiftLeft -> {
                        if (isDown) nitroKeyDown = true
                        if (isUp) nitroKeyDown = false
                        true
                    }
                    Key.C -> {
                        if (isDown && !isPaused && !sessionState.isGameOver) {
                            onCycleCamera()
                        }
                        true
                    }
                    Key.Escape, Key.P -> {
                        if (isDown && !sessionState.isGameOver) {
                            onSetPaused(!isPaused)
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
                .pointerInput(isPaused, sessionState.isGameOver, controlScheme) {
                    if (isPaused || sessionState.isGameOver) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            val activePointer = event.changes.firstOrNull { it.pressed }
                            if (activePointer == null || event.type == PointerEventType.Release) {
                                touchSteer = SteerInput.NONE
                            } else {
                                val deltaX = activePointer.position.x - activePointer.previousPosition.x
                                touchSteer = when (controlScheme) {
                                    ControlScheme.SPLIT_TAP -> {
                                        if (activePointer.position.x < size.width / 2f) SteerInput.LEFT else SteerInput.RIGHT
                                    }
                                    ControlScheme.TILT_STEER -> {
                                        if (abs(deltaX) > 3.0f) {
                                            if (deltaX < 0f) SteerInput.LEFT else SteerInput.RIGHT
                                        } else {
                                            SteerInput.NONE
                                        }
                                    }
                                    ControlScheme.TOUCH_LANES -> {
                                        when {
                                            abs(deltaX) > 2.5f -> if (deltaX < 0f) SteerInput.LEFT else SteerInput.RIGHT
                                            activePointer.position.x < size.width / 2f -> SteerInput.LEFT
                                            else -> SteerInput.RIGHT
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
        ) {
            drawPseudo3DHighway(
                sessionState = sessionState,
                map = selectedMap,
                car = selectedCar,
                graphicsQuality = uiState.settings.graphicsQuality,
                horizonRatio = horizonRatio,
                roadWidthScale = roadWidthScale,
                camTrackMult = camTrackMult,
                chaseAlpha = chaseAlpha,
                hoodAlpha = hoodAlpha,
                cockpitAlpha = cockpitAlpha,
                scratchPath = scratchPath,
                mountainPathBack = mountainPathBack,
                mountainPathFront = mountainPathFront
            )
        }

        // Top Live Telemetry Strip + Track Name + Countdown + Mode Timers + Camera & Pause Controls
        GameHudOverlay(
            mapName = selectedMap.name,
            sessionState = sessionState,
            cameraMode = cameraMode,
            isPaused = isPaused,
            onBackClick = onBackClick,
            onCycleCamera = onCycleCamera,
            onTogglePause = {
                if (!sessionState.isGameOver) {
                    onSetPaused(!isPaused)
                }
            },
            modifier = Modifier.align(Alignment.TopCenter)
        )

        // Bottom Landscape Control Deck: Adapts cleanly to ControlScheme & ControlLayout (Standard / Swapped)
        if (!isPaused && !sessionState.isGameOver) {
            val steeringCluster: @Composable () -> Unit = {
                when (controlScheme) {
                    ControlScheme.TOUCH_LANES -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Bottom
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
                    ControlScheme.SPLIT_TAP -> {
                        ControlHintPill(
                            text = "HOLD LEFT / RIGHT TO STEER",
                            isActive = activeSteer != SteerInput.NONE
                        )
                    }
                    ControlScheme.TILT_STEER -> {
                        ControlHintPill(
                            text = "TILT DEVICE OR DRAG TO STEER",
                            isActive = activeSteer != SteerInput.NONE
                        )
                    }
                }
            }

            val pedalsCluster: @Composable () -> Unit = {
                Column(
                    horizontalAlignment = if (controlLayout == ControlLayout.SWAPPED) Alignment.Start else Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NitroTouchButton(
                        nitroEnergy = sessionState.nitroEnergy,
                        isActive = sessionState.isNitroActive,
                        isHeld = isNitroHeld,
                        onPressChange = { pressed -> touchNitro = pressed }
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        PedalTouchButton(
                            label = stringResource(R.string.control_brake),
                            icon = Icons.Filled.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_brake),
                            isActive = isBrakeHeld,
                            activeColor = RacingRed,
                            activeBorder = RacingRedBright,
                            width = 64.dp,
                            height = 62.dp,
                            testTag = "brake_button",
                            onPressChange = { pressed -> touchBrake = pressed }
                        )
                        PedalTouchButton(
                            label = stringResource(R.string.control_gas),
                            icon = Icons.Filled.KeyboardArrowUp,
                            contentDescription = stringResource(R.string.cd_accelerate),
                            isActive = isAccelerateHeld && !isBrakeHeld,
                            activeColor = EmeraldCheck,
                            activeBorder = Color(0xFF34D399),
                            width = 72.dp,
                            height = 76.dp,
                            testTag = "accelerate_button",
                            onPressChange = { pressed -> touchAccelerate = pressed }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                if (controlLayout == ControlLayout.SWAPPED) {
                    pedalsCluster()
                } else {
                    steeringCluster()
                }

                RacingSpeedometerHud(
                    speedKmh = sessionState.speedKmh,
                    maxSpeedKmh = sessionState.maxSpeedKmh,
                    rpmNorm = sessionState.rpmNorm,
                    nitroEnergy = sessionState.nitroEnergy,
                    isNitroActive = sessionState.isNitroActive
                )

                if (controlLayout == ControlLayout.SWAPPED) {
                    steeringCluster()
                } else {
                    pedalsCluster()
                }
            }
        }

        // Landscape Pause Overlay Modal
        if (isPaused && !sessionState.isGameOver) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(CarbonVoid.copy(alpha = 0.72f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .shadow(
                            elevation = 18.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = RacingRed.copy(alpha = 0.35f)
                        )
                        .testTag("pause_overlay_card"),
                    shape = RoundedCornerShape(24.dp),
                    color = CarbonPanel,
                    border = BorderStroke(
                        1.5.dp,
                        Brush.verticalGradient(listOf(RacingRedBright.copy(alpha = 0.85f), CarbonStroke))
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .background(Brush.verticalGradient(listOf(PitCharcoal, CarbonPanel)))
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(R.string.game_paused_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = PureWhite,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${sessionState.gameMode.title.uppercase()} • ${selectedMap.name.uppercase()} • ${sessionState.weather.label.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SteelMist,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        TajuPrimaryButton(
                            text = stringResource(R.string.hud_resume),
                            icon = Icons.Filled.PlayArrow,
                            onClick = { onSetPaused(false) },
                            testTag = "resume_race_button",
                            height = 60.dp
                        )
                        if (sessionState.gameMode == GameMode.FREE_DRIVE) {
                            Spacer(modifier = Modifier.height(10.dp))
                            TajuSecondaryButton(
                                text = stringResource(R.string.finish_cruise),
                                icon = Icons.Filled.Flag,
                                onClick = onEndFreeDrive,
                                testTag = "pause_finish_cruise_button",
                                accentColor = EmeraldCheck
                            )
                        }
                        if (onOpenMusicPlayer != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            TajuSecondaryButton(
                                text = stringResource(R.string.music_player_title),
                                icon = Icons.Filled.LibraryMusic,
                                onClick = onOpenMusicPlayer,
                                testTag = "pause_music_player_button",
                                accentColor = TelemetryCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TajuSecondaryButton(
                                text = stringResource(R.string.action_restart),
                                icon = Icons.Filled.Refresh,
                                onClick = onRestartRace,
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
private fun ControlHintPill(
    text: String,
    isActive: Boolean
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) RacingRed.copy(alpha = 0.85f) else CarbonPanel.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, if (isActive) RacingRedBright else CarbonStroke)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            ),
            color = if (isActive) PureWhite else SteelMist,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun SteerTouchPad(
    icon: ImageVector,
    contentDescription: String,
    isActive: Boolean,
    testTag: String,
    onPressChange: (Boolean) -> Unit
) {
    val latestOnPressChange by rememberUpdatedState(onPressChange)
    Box(
        modifier = Modifier
            .testTag(testTag)
            .size(70.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isActive) RacingRed.copy(alpha = 0.88f) else CarbonElevated.copy(alpha = 0.72f)
            )
            .border(
                width = 1.5.dp,
                color = if (isActive) RacingRedBright else CarbonStroke.copy(alpha = 0.9f),
                shape = RoundedCornerShape(16.dp)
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

@Composable
private fun PedalTouchButton(
    label: String,
    icon: ImageVector,
    contentDescription: String,
    isActive: Boolean,
    activeColor: Color,
    activeBorder: Color,
    width: Dp,
    height: Dp,
    testTag: String,
    onPressChange: (Boolean) -> Unit
) {
    val latestOnPressChange by rememberUpdatedState(onPressChange)
    Box(
        modifier = Modifier
            .testTag(testTag)
            .minimumInteractiveComponentSize()
            .size(width = width, height = height)
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isActive) activeColor.copy(alpha = 0.88f) else CarbonElevated.copy(alpha = 0.74f)
            )
            .border(
                width = 1.5.dp,
                color = if (isActive) activeBorder else CarbonStroke.copy(alpha = 0.95f),
                shape = RoundedCornerShape(16.dp)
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
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = PureWhite,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = PureWhite
            )
        }
    }
}

@Composable
private fun NitroTouchButton(
    nitroEnergy: Float,
    isActive: Boolean,
    isHeld: Boolean,
    onPressChange: (Boolean) -> Unit
) {
    val latestOnPressChange by rememberUpdatedState(onPressChange)
    val hasCharge = nitroEnergy > 0.05f
    Box(
        modifier = Modifier
            .testTag("nitro_button")
            .minimumInteractiveComponentSize()
            .size(width = 146.dp, height = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                when {
                    isActive -> TelemetryCyan.copy(alpha = 0.88f)
                    isHeld && hasCharge -> TelemetryCyan.copy(alpha = 0.6f)
                    hasCharge -> CarbonPanel.copy(alpha = 0.85f)
                    else -> CarbonVoid.copy(alpha = 0.72f)
                }
            )
            .border(
                width = 1.5.dp,
                color = if (hasCharge) TelemetryCyan.copy(alpha = if (isActive) 1f else 0.65f) else CarbonStroke,
                shape = RoundedCornerShape(14.dp)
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Bolt,
                contentDescription = stringResource(R.string.cd_nitro),
                tint = if (isActive) CarbonVoid else if (hasCharge) TelemetryCyan else SteelMist,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.control_nitro),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = if (isActive) CarbonVoid else if (hasCharge) PureWhite else SteelMist
            )
        }
    }
}
