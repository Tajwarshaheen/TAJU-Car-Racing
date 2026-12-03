package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AudioMixPreset
import com.example.model.ControlLayout
import com.example.model.ControlScheme
import com.example.model.GameUiState
import com.example.model.GraphicsQuality
import com.example.ui.components.AudioMixerCard
import com.example.ui.components.MusicPlayerDialog
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.racingGridBackground
import com.example.ui.components.rememberAmbientMenuPhase
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.MetallicRim
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan
import java.util.Locale

@Composable
fun SettingsScreen(
    uiState: GameUiState,
    isMusicPreviewPlaying: Boolean,
    onToggleMusicEngineMix: (Boolean) -> Unit,
    onSelectAudioMixPreset: (AudioMixPreset) -> Unit,
    onMasterVolumeChange: (Float) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleEngineSound: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onEngineVolumeChange: (Float) -> Unit,
    onToggleMusicPreview: () -> Unit,
    onSelectBundledMusicTrack: (String) -> Unit,
    onSelectCustomMusicFile: (uriString: String, displayName: String?) -> Unit,
    onClearCustomMusicFile: () -> Unit,
    onSteeringSensitivityChange: (Float) -> Unit,
    onSelectControlScheme: (ControlScheme) -> Unit,
    onSelectControlLayout: (ControlLayout) -> Unit,
    onSelectGraphicsQuality: (GraphicsQuality) -> Unit,
    onResetProgress: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by remember { mutableStateOf(false) }
    var showMusicPlayerDialog by remember { mutableStateOf(false) }
    val ambientPhase = rememberAmbientMenuPhase()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .racingGridBackground(ambientPhase)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        val isLandscapeSplit = maxWidth >= 560.dp

        Column(
            modifier = Modifier
                .widthIn(max = 1080.dp)
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            ScreenTopBar(
                title = stringResource(R.string.settings_title),
                subtitle = stringResource(R.string.settings_subtitle),
                onBackClick = onBackClick,
                backTestTag = "settings_back_button"
            )

            Spacer(modifier = Modifier.height(10.dp))

            val audioCard: @Composable () -> Unit = {
                AudioMixerCard(
                    uiState = uiState,
                    isMusicPreviewPlaying = isMusicPreviewPlaying,
                    onToggleMusicEngineMix = onToggleMusicEngineMix,
                    onSelectPreset = onSelectAudioMixPreset,
                    onMasterVolumeChange = onMasterVolumeChange,
                    onToggleMusic = onToggleMusic,
                    onMusicVolumeChange = onMusicVolumeChange,
                    onToggleEngineSound = onToggleEngineSound,
                    onEngineVolumeChange = onEngineVolumeChange,
                    onToggleSound = onToggleSound,
                    onSoundVolumeChange = onSoundVolumeChange,
                    onToggleVibration = onToggleVibration,
                    onToggleMusicPreview = onToggleMusicPreview,
                    onOpenMusicPlayer = { showMusicPlayerDialog = true }
                )
            }

            if (isLandscapeSplit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        audioCard()
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DrivingCanvasCard(
                            uiState = uiState,
                            onSteeringSensitivityChange = onSteeringSensitivityChange,
                            onSelectControlScheme = onSelectControlScheme,
                            onSelectControlLayout = onSelectControlLayout,
                            onSelectGraphicsQuality = onSelectGraphicsQuality
                        )
                        ResetProgressSection(onResetClick = { showResetDialog = true })
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    audioCard()
                    DrivingCanvasCard(
                        uiState = uiState,
                        onSteeringSensitivityChange = onSteeringSensitivityChange,
                        onSelectControlScheme = onSelectControlScheme,
                        onSelectControlLayout = onSelectControlLayout,
                        onSelectGraphicsQuality = onSelectGraphicsQuality
                    )
                    ResetProgressSection(onResetClick = { showResetDialog = true })
                }
            }
        }
    }

    if (showMusicPlayerDialog) {
        MusicPlayerDialog(
            settings = uiState.settings,
            isMusicPreviewPlaying = isMusicPreviewPlaying,
            onToggleMusicPreview = onToggleMusicPreview,
            onSelectBundledTrack = onSelectBundledMusicTrack,
            onSelectCustomMusicFile = onSelectCustomMusicFile,
            onClearCustomMusicFile = onClearCustomMusicFile,
            onMusicVolumeChange = onMusicVolumeChange,
            onDismiss = { showMusicPlayerDialog = false }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = CarbonPanel,
            titleContentColor = PureWhite,
            textContentColor = SteelMist,
            title = { Text("Reset Local Data?") },
            text = { Text("This clears your stored best score, coin balance, unlocked tracks/cars, customizations, missions, and career progress back to defaults.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("RESET", color = RacingRedBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("CANCEL", color = SteelMist)
                }
            }
        )
    }
}

@Composable
private fun DrivingCanvasCard(
    uiState: GameUiState,
    onSteeringSensitivityChange: (Float) -> Unit,
    onSelectControlScheme: (ControlScheme) -> Unit,
    onSelectControlLayout: (ControlLayout) -> Unit,
    onSelectGraphicsQuality: (GraphicsQuality) -> Unit
) {
    Column {
        SectionHeader("CONTROLS & GRAPHICS")
        Spacer(modifier = Modifier.height(6.dp))
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = CarbonPanel,
            border = BorderStroke(
                1.dp,
                Brush.verticalGradient(listOf(MetallicRim, CarbonStroke))
            ),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(18.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = stringResource(R.string.setting_control_scheme),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ControlScheme.entries.forEach { scheme ->
                        val selected = uiState.settings.controlScheme == scheme
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectControlScheme(scheme) },
                            label = { Text(scheme.label, fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("control_${scheme.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RacingRed,
                                selectedLabelColor = PureWhite,
                                containerColor = CarbonElevated,
                                labelColor = SteelMist
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Control Layout",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ControlLayout.entries.forEach { layout ->
                        val selected = uiState.settings.controlLayout == layout
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectControlLayout(layout) },
                            label = { Text("${layout.label} (${layout.description})", fontSize = 10.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("layout_${layout.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TelemetryCyan,
                                selectedLabelColor = CarbonPanel,
                                containerColor = CarbonElevated,
                                labelColor = SteelMist
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Steering Sensitivity",
                        style = MaterialTheme.typography.labelSmall,
                        color = SteelMist
                    )
                    Text(
                        text = "${String.format(Locale.US, "%.2f", uiState.settings.steeringSensitivity)}x",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = TelemetryCyan
                    )
                }
                Slider(
                    value = uiState.settings.steeringSensitivity,
                    onValueChange = onSteeringSensitivityChange,
                    valueRange = 0.6f..1.5f,
                    modifier = Modifier.testTag("setting_sensitivity_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = RacingRedBright,
                        activeTrackColor = RacingRed,
                        inactiveTrackColor = CarbonElevated
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.setting_graphics),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GraphicsQuality.entries.forEach { quality ->
                        val selected = uiState.settings.graphicsQuality == quality
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectGraphicsQuality(quality) },
                            label = { Text(quality.label, fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("quality_${quality.name.lowercase()}"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RacingRed,
                                selectedLabelColor = PureWhite,
                                containerColor = CarbonElevated,
                                labelColor = SteelMist
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResetProgressSection(onResetClick: () -> Unit) {
    Column {
        SectionHeader("LOCAL STORAGE")
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedButton(
            onClick = onResetClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("reset_progress_button"),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, RacingRed.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = RacingRedBright)
        ) {
            Icon(imageVector = Icons.Filled.DeleteForever, contentDescription = null)
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = stringResource(R.string.setting_reset_progress),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 12.dp, height = 2.5.dp)
                .clip(CircleShape)
                .background(RacingRedBright)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                letterSpacing = 1.4.sp,
                fontWeight = FontWeight.Bold
            ),
            color = RacingRedBright
        )
    }
}
