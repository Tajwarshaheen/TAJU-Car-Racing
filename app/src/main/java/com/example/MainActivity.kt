package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.GameCanvasScreen
import com.example.ui.screens.GameOverScreen
import com.example.ui.screens.GarageScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.MapSelectionScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.TajuRacingTheme
import com.example.viewmodel.RacingViewModel

object RacingRoutes {
    const val MAIN_MENU = "main_menu"
    const val GAME_CANVAS = "game_canvas"
    const val GARAGE = "garage"
    const val MAP_SELECTION = "map_selection"
    const val SETTINGS = "settings"
    const val GAME_OVER = "game_over"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

    NavHost(
        navController = navController,
        startDestination = RacingRoutes.MAIN_MENU
    ) {
        composable(RacingRoutes.MAIN_MENU) {
            MainMenuScreen(
                uiState = uiState,
                onPlayClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        viewModel.startNewRace()
                        navController.navigate(RacingRoutes.GAME_CANVAS)
                    }
                },
                onGarageClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        navController.navigate(RacingRoutes.GARAGE)
                    }
                },
                onMapsClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        navController.navigate(RacingRoutes.MAP_SELECTION)
                    }
                },
                onSettingsClick = {
                    if (navController.currentDestination?.route == RacingRoutes.MAIN_MENU) {
                        navController.navigate(RacingRoutes.SETTINGS)
                    }
                }
            )
        }
        composable(RacingRoutes.GAME_CANVAS) {
            GameCanvasScreen(
                uiState = uiState,
                sessionState = sessionState,
                isPaused = isRacePaused,
                onStepRace = viewModel::stepRace,
                onSetPaused = viewModel::setRacePaused,
                onRestartRace = viewModel::startNewRace,
                onBackClick = {
                    navController.popBackStack(RacingRoutes.MAIN_MENU, inclusive = false)
                },
                onCycleCamera = viewModel::cycleCameraMode,
                onGameOver = {
                    viewModel.finishCurrentRaceIfNeeded()
                    navController.navigate(RacingRoutes.GAME_OVER) {
                        popUpTo(RacingRoutes.GAME_CANVAS) { inclusive = true }
                    }
                }
            )
        }
        composable(RacingRoutes.GARAGE) {
            GarageScreen(
                uiState = uiState,
                onSelectCar = viewModel::selectCar,
                onPurchaseCar = viewModel::purchaseCar,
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
        composable(RacingRoutes.SETTINGS) {
            SettingsScreen(
                uiState = uiState,
                onToggleSound = viewModel::toggleSound,
                onToggleMusic = viewModel::toggleMusic,
                onToggleVibration = viewModel::toggleVibration,
                onSelectControlScheme = viewModel::setControlScheme,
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
                    viewModel.startNewRace()
                    navController.navigate(RacingRoutes.GAME_CANVAS) {
                        popUpTo(RacingRoutes.GAME_OVER) { inclusive = true }
                    }
                },
                onMainMenuClick = {
                    navController.popBackStack(RacingRoutes.MAIN_MENU, inclusive = false)
                }
            )
        }
    }
}
