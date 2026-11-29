package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ControlScheme
import com.example.model.GameUiState
import com.example.model.GraphicsQuality
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.racingGridBackground
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist

@Composable
fun SettingsScreen(
    uiState: GameUiState,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onSelectControlScheme: (ControlScheme) -> Unit,
    onSelectGraphicsQuality: (GraphicsQuality) -> Unit,
    onResetProgress: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showResetDialog by remember { mutableStateOf(false) }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            ScreenTopBar(
                title = stringResource(R.string.settings_title),
                subtitle = stringResource(R.string.settings_subtitle),
                onBackClick = onBackClick,
                backTestTag = "settings_back_button"
            )

            Spacer(modifier = Modifier.height(12.dp))

            SectionHeader("AUDIO & HAPTICS")
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CarbonPanel,
                border = BorderStroke(1.dp, CarbonStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingsSwitchRow(
                        title = stringResource(R.string.setting_sound_fx),
                        icon = Icons.Filled.VolumeUp,
                        checked = uiState.settings.soundEnabled,
                        onCheckedChange = onToggleSound,
                        testTag = "setting_sound_switch"
                    )
                    SettingsSwitchRow(
                        title = stringResource(R.string.setting_music),
                        icon = Icons.Filled.MusicNote,
                        checked = uiState.settings.musicEnabled,
                        onCheckedChange = onToggleMusic,
                        testTag = "setting_music_switch"
                    )
                    SettingsSwitchRow(
                        title = stringResource(R.string.setting_vibration),
                        icon = Icons.Filled.Vibration,
                        checked = uiState.settings.vibrationEnabled,
                        onCheckedChange = onToggleVibration,
                        testTag = "setting_vibration_switch"
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            SectionHeader("DRIVING & CANVAS")
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CarbonPanel,
                border = BorderStroke(1.dp, CarbonStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.setting_control_scheme),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ControlScheme.entries.forEach { scheme ->
                            val selected = uiState.settings.controlScheme == scheme
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectControlScheme(scheme) },
                                label = { Text(scheme.label) },
                                modifier = Modifier
                                    .weight(1f)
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

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.setting_graphics),
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GraphicsQuality.entries.forEach { quality ->
                            val selected = uiState.settings.graphicsQuality == quality
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectGraphicsQuality(quality) },
                                label = { Text(quality.label) },
                                modifier = Modifier
                                    .weight(1f)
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

            Spacer(modifier = Modifier.height(18.dp))

            SectionHeader("LOCAL STORAGE")
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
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

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = CarbonPanel,
            titleContentColor = PureWhite,
            textContentColor = SteelMist,
            title = { Text("Reset Local Data?") },
            text = { Text("This clears your stored best score, coin balance, and selected car back to defaults.") },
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
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.sp,
            letterSpacing = 1.4.sp
        ),
        color = RacingRedBright
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SteelMist,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.size(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = PureWhite
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = RacingRed,
                uncheckedThumbColor = SteelMist,
                uncheckedTrackColor = CarbonElevated
            )
        )
    }
}
