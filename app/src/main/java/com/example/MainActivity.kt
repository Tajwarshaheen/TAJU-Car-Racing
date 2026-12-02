package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.MusicPlayerDialog
import com.example.ui.screens.CarCustomizationScreen
import com.example.ui.screens.GameCanvasScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MapSelectionScreen
import com.example.ui.screens.MissionsScreen
import com.example.ui.screens.ModeSelectionScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.TajuRacingTheme
import com.example.viewmodel.RacingViewModel

object RacingRoutes {
    const val MAIN_MENU = "main_menu"
    const val MODE_SELECTION = "mode_selection"
    const val GAME_CANVAS = "game_canvas"
    const val GARAGE = "garage"
    const val CUSTOMIZATION = "customization"
    const val MAP_SELECTION = "map_selection"
    const val MISSIONS = "missions"
    const val SETTINGS = "settings"
    const val GAME_OVER = "game_over"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            TajuRacingTheme {
                TajuCarRacingApp()
            }
        }
    }
}

@Composable
fun TajuCarRacingApp(viewModel: RacingViewModel = viewModel()) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sessionState by viewModel.raceSessionState.collectAsStateWithLifecycle()
    val isRacePaused by viewModel.isRacePaused.collectAsStateWithLifecycle()
    val isMusicPreviewPlaying by viewModel.isMusicPreviewPlaying.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.pauseAllAudioOnBackground()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    NavHost(
        navController = navController,
        startDestination = RacingRoutes.MAIN_MENU
    ) {
        composable(RacingRoutes.MAIN_MENU) {
            MainMenuScreen(
                uiState = uiState,
                onPlayClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        viewModel.dismissNotifications()
                        viewModel.startNewRace()
                        navController.navigate(RacingRoutes.GAME_CANVAS)
                    }
                },
                onModesClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        navController.navigate(RacingRoutes.MODE_SELECTION)
                    }
                },
                onGarageClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        navController.navigate(RacingRoutes.GARAGE)
                    }
                },
                onCustomizeClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        navController.navigate(RacingRoutes.CUSTOMIZATION)
                    }
                },
                onMapsClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        navController.navigate(RacingRoutes.MAP_SELECTION)
                    }
                },
                onMissionsClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        navController.navigate(RacingRoutes.MISSIONS)
                    }
                },
                onSettingsClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        navController.navigate(RacingRoutes.SETTINGS)
                    }
                }
            )
        }
        composable(RacingRoutes.MODE_SELECTION) {
            ModeSelectionScreen(
                uiState = uiState,
                onSelectMode = viewModel::selectGameMode,
                onSelectCareerStage = viewModel::selectCareerStage,
                onSelectWeather = viewModel::selectWeather,
                onSelectTimeOfDay = viewModel::selectTimeOfDay,
                onSelectFreeDriveTraffic = viewModel::setFreeDriveTraffic,
                onStartRaceClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MODE_SELECTION) {
                        viewModel.dismissNotifications()
                        viewModel.startNewRace()
                        navController.navigate(RacingRoutes.GAME_CANVAS) {
                            popUpTo(RacingRoutes.MODE_SELECTION) { inclusive = true }
                        }
                    }
                },
                onBackClick = {
                    navController.popBackStack(RacingRoutes.MAIN_MENU, inclusive = false)
                }
            )
        }
        composable(RacingRoutes.GAME_CANVAS) {
            var showPauseMusicPlayer by remember { mutableStateOf(false) }

            GameCanvasScreen(
                uiState = uiState,
                sessionState = sessionState,
                isPaused = isRacePaused,
                onStepRace = viewModel::stepRace,
                onSetPaused = viewModel::setRacePaused,
                onPauseAudio = viewModel::pauseRaceAudio,
                onEndFreeDrive = viewModel::endFreeDriveCruise,
                onRestartRace = viewModel::startNewRace,
                onBackClick = {
                    showPauseMusicPlayer = false
                    viewModel.stopMusicPreview()
                    viewModel.pauseRaceAudio()
                    navController.popBackStack(RacingRoutes.MAIN_MENU, inclusive = false)
                },
                onCycleCamera = viewModel::cycleCameraMode,
                onOpenMusicPlayer = { showPauseMusicPlayer = true },
                onGameOver = {
                    showPauseMusicPlayer = false
                    viewModel.stopMusicPreview()
                    viewModel.finishCurrentRaceIfNeeded()
                    navController.navigate(RacingRoutes.GAME_OVER) {
                        popUpTo(RacingRoutes.GAME_CANVAS) { inclusive = true }
                    }
                }
            )

            if (showPauseMusicPlayer) {
                MusicPlayerDialog(
                    settings = uiState.settings,
                    isMusicPreviewPlaying = isMusicPreviewPlaying,
                    onToggleMusicPreview = viewModel::toggleMusicPreview,
                    onSelectBundledTrack = viewModel::selectBundledMusicTrack,
                    onSelectCustomMusicFile = viewModel::selectCustomMusicFile,
                    onClearCustomMusicFile = viewModel::clearCustomMusicFile,
                    onMusicVolumeChange = viewModel::setMusicVolume,
                    onDismiss = { showPauseMusicPlayer = false }
                )
            }
        }
        composable(RacingRoutes.GARAGE) {
            GarageScreen(
                uiState = uiState,
                onSelectCar = viewModel::selectCar,
                onPurchaseCar = viewModel::purchaseCar,
                onOpenCustomizeClick = {
                    if (navController.currentDestination?.route == RacingRoutes.GARAGE) {
                        navController.navigate(RacingRoutes.CUSTOMIZATION)
                    }
                },
                onOpenMapsClick = {
                    if (navController.currentDestination?.route == RacingRoutes.GARAGE) {
                        navController.navigate(RacingRoutes.MAP_SELECTION)
                    }
                },
                onBackClick = {
                    navController.popBackStack(RacingRoutes.MAIN_MENU, inclusive = false)
                }
            )
        }
        composable(RacingRoutes.CUSTOMIZATION) {
            CarCustomizationScreen(
                uiState = uiState,
                onPurchaseOrSelectPaint = viewModel::purchaseOrSelectPaint,
                onPurchaseOrSelectRim = viewModel::purchaseOrSelectRim,
                onPurchaseOrSelectSpoiler = viewModel::purchaseOrSelectSpoiler,
                onPurchaseOrSelectNeon = viewModel::purchaseOrSelectNeon,
                onPurchaseOrSelectWindowTint = viewModel::purchaseOrSelectWindowTint,
                onPurchaseUpgrade = viewModel::purchaseCarUpgrade,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(RacingRoutes.MAP_SELECTION) {
            MapSelectionScreen(
                uiState = uiState,
                onSelectMap = viewModel::selectMap,
                onPurchaseMap = viewModel::purchaseMap,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
        composable(RacingRoutes.MISSIONS) {
            MissionsScreen(
                uiState = uiState,
                onClaimDailyLogin = viewModel::claimDailyLogin,
                onClaimMission = viewModel::claimMission,
                onClaimAchievement = viewModel::claimAchievement,
                onBackClick = {
                    navController.popBackStack(RacingRoutes.MAIN_MENU, inclusive = false)
                }
            )
        }
        composable(RacingRoutes.SETTINGS) {
            SettingsScreen(
                uiState = uiState,
                isMusicPreviewPlaying = isMusicPreviewPlaying,
                onToggleMusicEngineMix = viewModel::toggleMusicEngineMix,
                onSelectAudioMixPreset = viewModel::selectAudioMixPreset,
                onMasterVolumeChange = viewModel::setMasterVolume,
                onToggleSound = viewModel::toggleSound,
                onToggleMusic = viewModel::toggleMusic,
                onToggleEngineSound = viewModel::toggleEngineSound,
                onToggleVibration = viewModel::toggleVibration,
                onSoundVolumeChange = viewModel::setSoundVolume,
                onMusicVolumeChange = viewModel::setMusicVolume,
                onEngineVolumeChange = viewModel::setEngineVolume,
                onToggleMusicPreview = viewModel::toggleMusicPreview,
                onSelectBundledMusicTrack = viewModel::selectBundledMusicTrack,
                onSelectCustomMusicFile = viewModel::selectCustomMusicFile,
                onClearCustomMusicFile = viewModel::clearCustomMusicFile,
                onSteeringSensitivityChange = viewModel::setSteeringSensitivity,
                onSelectControlScheme = viewModel::setControlScheme,
                onSelectControlLayout = viewModel::setControlLayout,
                onSelectGraphicsQuality = viewModel::setGraphicsQuality,
                onResetProgress = viewModel::resetProgress,
                onBackClick = {
                    navController.popBackStack(RacingRoutes.MAIN_MENU, inclusive = false)
                }
            )
        }
        composable(RacingRoutes.GAME_OVER) {
            GameOverScreen(
                uiState = uiState,
                onRetryClick = {
                    viewModel.dismissNotifications()
                    viewModel.startNewRace()
                    navController.navigate(RacingRoutes.GAME_CANVAS) {
                        popUpTo(RacingRoutes.GAME_OVER) { inclusive = true }
                    }
                },
                onMainMenuClick = {
                    viewModel.dismissNotifications()
                    navController.popBackStack(RacingRoutes.MAIN_MENU, inclusive = false)
                }
            )
        }
    }
}
