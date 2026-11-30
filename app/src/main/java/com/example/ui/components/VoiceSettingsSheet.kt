package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.VoiceOption
import com.example.data.local.SensorySettings
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VoiceSettingsSheet(
    settings: SensorySettings,
    availableVoices: List<VoiceOption>,
    onSelectVoice: (String?) -> Unit,
    onSetSpeechRate: (Float) -> Unit,
    onSetPitch: (Float) -> Unit,
    onSetSoothingCadence: (Boolean) -> Unit,
    onPreviewVoice: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    val paceLabel = when {
        settings.voiceSpeechRate <= 0.62f -> "Very Slow (${formatRate(settings.voiceSpeechRate)})"
        settings.voiceSpeechRate <= 0.74f -> "Calm (${formatRate(settings.voiceSpeechRate)})"
        settings.voiceSpeechRate <= 0.86f -> "Steady (${formatRate(settings.voiceSpeechRate)})"
        else -> "Natural (${formatRate(settings.voiceSpeechRate)})"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = stringResource(R.string.voice_sheet_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.voice_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Speaking Pace Slider & Quick Presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.voice_pace_label),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = paceLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                value = settings.voiceSpeechRate,
                onValueChange = onSetSpeechRate,
                onValueChangeFinished = { onPreviewVoice(settings.selectedVoiceId) },
                valueRange = 0.50f..1.00f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("voice_pace_slider"),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    0.58f to "Deep Slow",
                    0.68f to "Calm",
                    0.78f to "Steady",
                    0.90f to "Normal",
                ).forEach { (rate, label) ->
                    FilterChip(
                        selected = kotlin.math.abs(settings.voiceSpeechRate - rate) < 0.04f,
                        onClick = {
                            onSetSpeechRate(rate)
                            onPreviewVoice(settings.selectedVoiceId)
                        },
                        label = { Text(label) },
                        modifier = Modifier.testTag("pace_chip_${(rate * 100).roundToInt()}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Voice Warmth (Pitch)
            Text(
                text = stringResource(R.string.voice_tone_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    0.84f to "Warm & Deep",
                    0.90f to "Soft",
                    1.00f to "Neutral",
                ).forEach { (pitch, label) ->
                    FilterChip(
                        selected = kotlin.math.abs(settings.voicePitch - pitch) < 0.04f,
                        onClick = {
                            onSetPitch(pitch)
                            onPreviewVoice(settings.selectedVoiceId)
                        },
                        label = { Text(label) },
                        modifier = Modifier.testTag("pitch_chip_${(pitch * 100).roundToInt()}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cue Phrasing Style
            Text(
                text = stringResource(R.string.voice_phrasing_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.voiceSoothingCadence,
                    onClick = {
                        onSetSoothingCadence(true)
                        onPreviewVoice(settings.selectedVoiceId)
                    },
                    label = { Text(stringResource(R.string.voice_phrasing_soothing)) },
                    modifier = Modifier.testTag("phrasing_soothing_chip"),
                )
                FilterChip(
                    selected = !settings.voiceSoothingCadence,
                    onClick = {
                        onSetSoothingCadence(false)
                        onPreviewVoice(settings.selectedVoiceId)
                    },
                    label = { Text(stringResource(R.string.voice_phrasing_minimal)) },
                    modifier = Modifier.testTag("phrasing_minimal_chip"),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = { onPreviewVoice(settings.selectedVoiceId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("preview_current_voice_button"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.action_preview_voice))
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Installed System Voices List
            Text(
                text = stringResource(R.string.voice_list_label),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))

            VoiceChoiceCard(
                title = stringResource(R.string.voice_auto_title),
                subtitle = stringResource(R.string.voice_auto_subtitle),
                selected = settings.selectedVoiceId == null,
                onSelect = { onSelectVoice(null) },
                onPreview = { onPreviewVoice(null) },
                testTag = "voice_option_auto",
            )

            availableVoices.forEachIndexed { index, voice ->
                Spacer(modifier = Modifier.height(8.dp))
                VoiceChoiceCard(
                    title = voice.displayName,
                    subtitle = voice.localeLabel,
                    selected = settings.selectedVoiceId == voice.id,
                    onSelect = { onSelectVoice(voice.id) },
                    onPreview = { onPreviewVoice(voice.id) },
                    testTag = "voice_option_$index",
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = stringResource(R.string.voice_system_tip),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent("com.android.settings.TTS_SETTINGS")
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            }
                        },
                        modifier = Modifier.testTag("open_system_tts_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_open_tts_settings))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("close_voice_settings_button"),
            ) {
                Text(stringResource(R.string.action_done))
            }
        }
    }
}

@Composable
private fun VoiceChoiceCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onSelect: () -> Unit,
    onPreview: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
        },
        border = if (selected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector = if (selected) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.RadioButtonUnchecked
                    },
                    contentDescription = null,
                    tint = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            IconButton(
                onClick = onPreview,
                modifier = Modifier.testTag("${testTag}_preview"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = stringResource(R.string.cd_preview_voice),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

private fun formatRate(rate: Float): String {
    val formatted = ((rate * 100).roundToInt() / 100f)
    return "${formatted}x"
}
