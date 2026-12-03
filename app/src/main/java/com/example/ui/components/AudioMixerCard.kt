package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AudioMixPreset
import com.example.model.BundledMusicTrack
import com.example.model.GameUiState
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.EmeraldCheck
import com.example.ui.theme.MetallicRim
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan
import kotlin.math.roundToInt

@Composable
fun AudioMixerCard(
    uiState: GameUiState,
    isMusicPreviewPlaying: Boolean,
    onToggleMusicEngineMix: (Boolean) -> Unit,
    onSelectPreset: (AudioMixPreset) -> Unit,
    onMasterVolumeChange: (Float) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onToggleEngineSound: (Boolean) -> Unit,
    onEngineVolumeChange: (Float) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onSoundVolumeChange: (Float) -> Unit,
    onToggleVibration: (Boolean) -> Unit,
    onToggleMusicPreview: () -> Unit,
    onOpenMusicPlayer: () -> Unit
) {
    val settings = uiState.settings
    val activeTrack = BundledMusicTrack.getById(settings.selectedMusicTrackId)
    val trackTitle = if (!settings.customMusicUri.isNullOrBlank()) {
        settings.customMusicTitle ?: "Local Audio Track"
    } else {
        activeTrack.title
    }

    Column {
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
                text = "AUDIO MIXER & HAPTICS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = RacingRedBright
            )
        }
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
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Dedicated Music + Engine Mix Highlight Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (settings.musicEngineMixEnabled) {
                        TelemetryCyan.copy(alpha = 0.12f)
                    } else {
                        CarbonElevated
                    },
                    border = BorderStroke(
                        1.dp,
                        if (settings.musicEngineMixEnabled) TelemetryCyan.copy(alpha = 0.65f) else CarbonStroke
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Equalizer,
                                contentDescription = null,
                                tint = if (settings.musicEngineMixEnabled) TelemetryCyan else SteelMist,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.setting_music_engine_mix),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PureWhite
                                )
                                Text(
                                    text = if (settings.musicEngineMixEnabled) {
                                        stringResource(R.string.setting_music_engine_mix_on)
                                    } else {
                                        stringResource(R.string.setting_music_engine_mix_off)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (settings.musicEngineMixEnabled) TelemetryCyan else SteelMist
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.musicEngineMixEnabled,
                            onCheckedChange = onToggleMusicEngineMix,
                            modifier = Modifier.testTag("setting_music_engine_mix_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CarbonPanel,
                                checkedTrackColor = TelemetryCyan,
                                uncheckedThumbColor = SteelMist,
                                uncheckedTrackColor = CarbonPanel
                            )
                        )
                    }
                }

                // Audio Mixing Presets (2x2 clean landscape grid)
                Text(
                    text = stringResource(R.string.audio_presets_label),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = PureWhite
                )
                val presetRows = AudioMixPreset.entries.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    presetRows.forEach { rowPresets ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPresets.forEach { preset ->
                                val selected = settings.audioMixPreset == preset
                                val chipAccent = if (preset == AudioMixPreset.CUSTOM) TelemetryCyan else RacingRed
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectPreset(preset) },
                                    label = {
                                        Text(
                                            text = preset.label,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("preset_${preset.name.lowercase()}"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = chipAccent,
                                        selectedLabelColor = if (chipAccent == TelemetryCyan) CarbonPanel else PureWhite,
                                        containerColor = CarbonElevated,
                                        labelColor = SteelMist
                                    )
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = CarbonStroke.copy(alpha = 0.7f))

                // 1. Master Volume
                AudioSliderRow(
                    label = stringResource(R.string.setting_master_volume),
                    icon = Icons.Filled.Tune,
                    value = settings.masterVolume,
                    enabled = true,
                    accentColor = TelemetryCyan,
                    onValueChange = onMasterVolumeChange,
                    testTag = "setting_master_volume_slider"
                )

                // 2. Background Music
                AudioSwitchRow(
                    title = stringResource(R.string.setting_music),
                    icon = Icons.Filled.MusicNote,
                    checked = settings.musicEnabled,
                    onCheckedChange = onToggleMusic,
                    testTag = "setting_music_switch"
                )
                AudioSliderRow(
                    label = stringResource(R.string.setting_music_volume),
                    icon = null,
                    value = settings.musicVolume,
                    enabled = settings.musicEnabled,
                    accentColor = RacingRed,
                    onValueChange = onMusicVolumeChange,
                    testTag = "setting_music_volume_slider"
                )

                // 3. Engine Sound
                AudioSwitchRow(
                    title = stringResource(R.string.setting_engine_sound),
                    icon = Icons.Filled.DirectionsCar,
                    checked = settings.engineEnabled,
                    onCheckedChange = onToggleEngineSound,
                    testTag = "setting_engine_switch"
                )
                AudioSliderRow(
                    label = stringResource(R.string.setting_engine_volume),
                    icon = null,
                    value = settings.engineVolume,
                    enabled = settings.engineEnabled,
                    accentColor = RacingRed,
                    onValueChange = onEngineVolumeChange,
                    testTag = "setting_engine_volume_slider"
                )

                // 4. Sound Effects
                AudioSwitchRow(
                    title = stringResource(R.string.setting_sound_fx),
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    checked = settings.soundEnabled,
                    onCheckedChange = onToggleSound,
                    testTag = "setting_sound_switch"
                )
                AudioSliderRow(
                    label = stringResource(R.string.setting_sfx_volume),
                    icon = null,
                    value = settings.soundVolume,
                    enabled = settings.soundEnabled,
                    accentColor = RacingRed,
                    onValueChange = onSoundVolumeChange,
                    testTag = "setting_sound_volume_slider"
                )

                HorizontalDivider(color = CarbonStroke.copy(alpha = 0.7f))

                // Music Player Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CarbonElevated,
                    border = BorderStroke(
                        1.dp,
                        Brush.verticalGradient(listOf(MetallicRim, CarbonStroke))
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = onToggleMusicPreview,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("settings_music_preview_toggle")
                            ) {
                                Icon(
                                    imageVector = if (isMusicPreviewPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (isMusicPreviewPlaying) "Pause Music Preview" else "Play Music Preview",
                                    tint = if (isMusicPreviewPlaying) EmeraldCheck else TelemetryCyan
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = trackTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("settings_active_music_track")
                                )
                                Text(
                                    text = if (isMusicPreviewPlaying) "Preview playing" else "Select synth or local audio",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMusicPreviewPlaying) EmeraldCheck else SteelMist
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = onOpenMusicPlayer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_music_player_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TelemetryCyan)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.LibraryMusic,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.music_player_open), fontSize = 12.sp)
                        }
                    }
                }

                // Haptic Kerb Feedback
                AudioSwitchRow(
                    title = stringResource(R.string.setting_vibration),
                    icon = Icons.Filled.Vibration,
                    checked = settings.vibrationEnabled,
                    onCheckedChange = onToggleVibration,
                    testTag = "setting_vibration_switch"
                )
            }
        }
    }
}

@Composable
private fun AudioSwitchRow(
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
            Spacer(modifier = Modifier.size(10.dp))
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

@Composable
private fun AudioSliderRow(
    label: String,
    icon: ImageVector?,
    value: Float,
    enabled: Boolean,
    accentColor: Color,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (enabled) accentColor else SteelMist.copy(alpha = 0.45f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (enabled) SteelMist else SteelMist.copy(alpha = 0.45f)
                )
            }
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) TelemetryCyan else SteelMist.copy(alpha = 0.45f),
                modifier = Modifier.testTag("${testTag}_value")
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            enabled = enabled,
            modifier = Modifier.testTag(testTag),
            colors = SliderDefaults.colors(
                thumbColor = if (accentColor == TelemetryCyan) TelemetryCyan else RacingRedBright,
                activeTrackColor = accentColor,
                inactiveTrackColor = CarbonElevated
            )
        )
    }
}
