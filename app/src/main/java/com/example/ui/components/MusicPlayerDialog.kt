package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.BundledMusicTrack
import com.example.model.GameSettings
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CarbonPanel
import com.example.ui.theme.CarbonStroke
import com.example.ui.theme.EmeraldCheck
import com.example.ui.theme.MetallicRim
import com.example.ui.theme.PitCharcoal
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RacingRed
import com.example.ui.theme.RacingRedBright
import com.example.ui.theme.SteelMist
import com.example.ui.theme.TelemetryCyan
import kotlin.math.roundToInt

@Composable
fun MusicPlayerDialog(
    settings: GameSettings,
    isMusicPreviewPlaying: Boolean,
    onToggleMusicPreview: () -> Unit,
    onSelectBundledTrack: (String) -> Unit,
    onSelectCustomMusicFile: (uriString: String, displayName: String?) -> Unit,
    onClearCustomMusicFile: () -> Unit,
    onMusicVolumeChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val customAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val displayName = queryAudioDisplayName(context, uri)
            onSelectCustomMusicFile(uri.toString(), displayName)
        }
    }

    val activeBundledTrack = BundledMusicTrack.getById(settings.selectedMusicTrackId)
    val usingCustomTrack = !settings.customMusicUri.isNullOrBlank()
    val nowPlayingTitle = if (usingCustomTrack) {
        settings.customMusicTitle ?: "Local Audio Track"
    } else {
        activeBundledTrack.title
    }
    val nowPlayingSubtitle = if (usingCustomTrack) {
        "Local Device Audio • Simultaneous Mix Ready"
    } else {
        activeBundledTrack.subtitle
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 14.dp)
                .widthIn(max = 620.dp)
                .fillMaxWidth()
                .heightIn(max = 390.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = TelemetryCyan.copy(alpha = 0.25f)
                )
                .testTag("music_player_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = CarbonPanel,
            border = BorderStroke(
                1.5.dp,
                Brush.verticalGradient(listOf(TelemetryCyan.copy(alpha = 0.7f), CarbonStroke))
            )
        ) {
            Column(
                modifier = Modifier
                    .background(Brush.verticalGradient(listOf(CarbonElevated.copy(alpha = 0.35f), CarbonPanel)))
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            tint = TelemetryCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.music_player_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = PureWhite
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("music_player_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close Music Player",
                            tint = SteelMist
                        )
                    }
                }

                // Active Now-Playing Deck
                Surface(
                    shape = RoundedCornerShape(15.dp),
                    color = PitCharcoal,
                    border = BorderStroke(
                        1.dp,
                        Brush.verticalGradient(listOf(MetallicRim, CarbonStroke))
                    ),
                    modifier = Modifier.fillMaxWidth()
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
                                text = if (isMusicPreviewPlaying) "PLAYING NOW" else "SELECTED TRACK",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    letterSpacing = 1.1.sp
                                ),
                                color = if (isMusicPreviewPlaying) EmeraldCheck else TelemetryCyan
                            )
                            Text(
                                text = nowPlayingTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = nowPlayingSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = SteelMist,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = onToggleMusicPreview,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("music_player_play_pause_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isMusicPreviewPlaying) RacingRed else TelemetryCyan,
                                contentColor = if (isMusicPreviewPlaying) PureWhite else CarbonPanel
                            )
                        ) {
                            Icon(
                                imageVector = if (isMusicPreviewPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = if (isMusicPreviewPlaying) "Pause Music" else "Play Music"
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isMusicPreviewPlaying) "PAUSE" else "PLAY",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Inline Music Volume + Local File Picker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Music Volume",
                                style = MaterialTheme.typography.labelSmall,
                                color = SteelMist
                            )
                            Text(
                                text = "${(settings.musicVolume * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = TelemetryCyan
                            )
                        }
                        Slider(
                            value = settings.musicVolume,
                            onValueChange = onMusicVolumeChange,
                            valueRange = 0f..1f,
                            modifier = Modifier.testTag("music_player_volume_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = TelemetryCyan,
                                activeTrackColor = TelemetryCyan,
                                inactiveTrackColor = CarbonElevated
                            )
                        )
                    }

                    OutlinedButton(
                        onClick = { customAudioLauncher.launch(arrayOf("audio/*")) },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("music_player_pick_file_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TelemetryCyan)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.music_player_pick_file),
                            fontSize = 12.sp
                        )
                    }
                }

                if (usingCustomTrack) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = TelemetryCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AudioFile,
                                    contentDescription = null,
                                    tint = TelemetryCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Custom: $nowPlayingTitle",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TextButton(
                                onClick = onClearCustomMusicFile,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("music_player_clear_custom_button")
                            ) {
                                Text("USE SYNTH", color = RacingRedBright, fontSize = 11.sp)
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.music_player_bundled_tracks).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = RacingRedBright
                )

                BundledMusicTrack.entries.forEach { track ->
                    val isSelected = !usingCustomTrack && settings.selectedMusicTrackId == track.id
                    Surface(
                        shape = RoundedCornerShape(13.dp),
                        color = if (isSelected) RacingRed.copy(alpha = 0.16f) else CarbonElevated,
                        border = BorderStroke(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(if (isSelected) RacingRedBright else MetallicRim, CarbonStroke)
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("music_track_${track.id}")
                            .clickable { onSelectBundledTrack(track.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = PureWhite
                                )
                                Text(
                                    text = track.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SteelMist
                                )
                            }
                            Icon(
                                imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = if (isSelected) "Selected Track" else "Select Track",
                                tint = if (isSelected) RacingRedBright else SteelMist,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun queryAudioDisplayName(context: Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0) cursor.getString(idx) else null
            } else {
                null
            }
        }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/')
}
