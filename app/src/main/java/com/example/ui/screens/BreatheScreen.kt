package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BreathPhase
import com.example.data.model.BreathingPreset
import com.example.ui.PranayamaUiState
import com.example.ui.SessionStatus
import com.example.ui.components.BreathMandalaCanvas
import com.example.ui.components.CustomRatioSheet
import com.example.ui.theme.LocalPranaChannelColors

@Composable
fun BreatheScreen(
    uiState: PranayamaUiState,
    onSelectPreset: (BreathingPreset) -> Unit,
    onSelectRounds: (Int) -> Unit,
    onSaveCustomPreset: (String, Int, Int, Int, Int, Int) -> Unit,
    onDeleteCustomPreset: (BreathingPreset) -> Unit,
    onToggleChimes: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleHaptics: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onBegin: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCustomSheet by remember { mutableStateOf(false) }
    val channels = LocalPranaChannelColors.current
    val isIdle = uiState.status == SessionStatus.Idle
    val isRunningOrPreparing = uiState.status == SessionStatus.Running || uiState.status == SessionStatus.Preparing
    val isPaused = uiState.status == SessionStatus.Paused
    val selectedPreset = uiState.selectedPreset

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(channels.sandGradientStart, channels.sandGradientEnd)
                )
            ),
    ) {
        val isWideLayout = maxWidth >= 680.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Editorial Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.brand_subtitle),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                StreakPill(streakDays = uiState.streakDays)
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isWideLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        BreathMandalaCanvas(
                            status = uiState.status,
                            activePhase = uiState.activePhase,
                            phaseProgress = uiState.phaseProgress,
                            phaseRemainingSec = uiState.phaseRemainingSec,
                            currentRound = uiState.currentRound,
                            totalRounds = uiState.totalRounds,
                            ratioLabel = selectedPreset?.ratioLabel ?: "4-0-4",
                            onCircleClick = {
                                when {
                                    isIdle -> onBegin()
                                    isRunningOrPreparing -> onPause()
                                    isPaused -> onResume()
                                }
                            },
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        NostrilGuidanceCard(activePhase = uiState.activePhase)
                        Spacer(modifier = Modifier.height(16.dp))
                        SensoryTogglesRow(
                            chimesEnabled = uiState.settings.chimesEnabled,
                            voiceEnabled = uiState.settings.voiceEnabled,
                            hapticsEnabled = uiState.settings.hapticsEnabled,
                            speechRate = uiState.settings.voiceSpeechRate,
                            onToggleChimes = onToggleChimes,
                            onToggleVoice = onToggleVoice,
                            onToggleHaptics = onToggleHaptics,
                            onOpenVoiceSettings = onOpenVoiceSettings,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        AnimatedVisibility(visible = isIdle, enter = fadeIn(), exit = fadeOut()) {
                            ConfigurationPanel(
                                presets = uiState.presets,
                                selectedPreset = selectedPreset,
                                selectedRounds = uiState.selectedRounds,
                                onSelectPreset = onSelectPreset,
                                onDeleteCustomPreset = onDeleteCustomPreset,
                                onOpenCustomSheet = { showCustomSheet = true },
                                onSelectRounds = onSelectRounds,
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        PrimaryPracticeControls(
                            isIdle = isIdle,
                            isRunningOrPreparing = isRunningOrPreparing,
                            isPaused = isPaused,
                            onBegin = onBegin,
                            onPause = onPause,
                            onResume = onResume,
                            onEnd = onEnd,
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BreathMandalaCanvas(
                        status = uiState.status,
                        activePhase = uiState.activePhase,
                        phaseProgress = uiState.phaseProgress,
                        phaseRemainingSec = uiState.phaseRemainingSec,
                        currentRound = uiState.currentRound,
                        totalRounds = uiState.totalRounds,
                        ratioLabel = selectedPreset?.ratioLabel ?: "4-0-4",
                        onCircleClick = {
                            when {
                                isIdle -> onBegin()
                                isRunningOrPreparing -> onPause()
                                isPaused -> onResume()
                            }
                        },
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    NostrilGuidanceCard(activePhase = uiState.activePhase)

                    Spacer(modifier = Modifier.height(10.dp))

                    SensoryTogglesRow(
                        chimesEnabled = uiState.settings.chimesEnabled,
                        voiceEnabled = uiState.settings.voiceEnabled,
                        hapticsEnabled = uiState.settings.hapticsEnabled,
                        speechRate = uiState.settings.voiceSpeechRate,
                        onToggleChimes = onToggleChimes,
                        onToggleVoice = onToggleVoice,
                        onToggleHaptics = onToggleHaptics,
                        onOpenVoiceSettings = onOpenVoiceSettings,
                    )

                    AnimatedVisibility(visible = isIdle, enter = fadeIn(), exit = fadeOut()) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            ConfigurationPanel(
                                presets = uiState.presets,
                                selectedPreset = selectedPreset,
                                selectedRounds = uiState.selectedRounds,
                                onSelectPreset = onSelectPreset,
                                onDeleteCustomPreset = onDeleteCustomPreset,
                                onOpenCustomSheet = { showCustomSheet = true },
                                onSelectRounds = onSelectRounds,
                            )
                        }
                    }

                    if (!isIdle) {
                        Spacer(modifier = Modifier.height(18.dp))
                        PrimaryPracticeControls(
                            isIdle = false,
                            isRunningOrPreparing = isRunningOrPreparing,
                            isPaused = isPaused,
                            onBegin = onBegin,
                            onPause = onPause,
                            onResume = onResume,
                            onEnd = onEnd,
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    if (showCustomSheet) {
        CustomRatioSheet(
            initialInhale = selectedPreset?.inhaleSec ?: 4,
            initialHoldInternal = selectedPreset?.holdInternalSec ?: 4,
            initialExhale = selectedPreset?.exhaleSec ?: 6,
            initialHoldExternal = selectedPreset?.holdExternalSec ?: 0,
            initialRounds = uiState.selectedRounds,
            onDismiss = { showCustomSheet = false },
            onSave = { name, inhale, holdIn, exhale, holdOut, rounds ->
                onSaveCustomPreset(name, inhale, holdIn, exhale, holdOut, rounds)
                showCustomSheet = false
            },
        )
    }
}

@Composable
private fun StreakPill(streakDays: Int) {
    val label = when {
        streakDays <= 0 -> stringResource(R.string.streak_start_today)
        streakDays == 1 -> stringResource(R.string.streak_day_single)
        else -> stringResource(R.string.streak_days_plural, streakDays)
    }
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun NostrilGuidanceCard(activePhase: BreathPhase) {
    val cueText = when (activePhase) {
        BreathPhase.READY -> stringResource(R.string.cue_ready)
        BreathPhase.PREPARE -> stringResource(R.string.cue_prepare)
        BreathPhase.INHALE_LEFT -> stringResource(R.string.cue_inhale_left)
        BreathPhase.HOLD_INTERNAL_LEFT,
        BreathPhase.HOLD_INTERNAL_RIGHT,
        BreathPhase.HOLD_EXTERNAL_RIGHT,
        BreathPhase.HOLD_EXTERNAL_LEFT -> stringResource(R.string.cue_hold_internal)
        BreathPhase.EXHALE_RIGHT -> stringResource(R.string.cue_exhale_right)
        BreathPhase.INHALE_RIGHT -> stringResource(R.string.cue_inhale_right)
        BreathPhase.EXHALE_LEFT -> stringResource(R.string.cue_exhale_left)
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = cueText,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun SensoryTogglesRow(
    chimesEnabled: Boolean,
    voiceEnabled: Boolean,
    hapticsEnabled: Boolean,
    speechRate: Float,
    onToggleChimes: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleHaptics: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
) {
    val rateRounded = kotlin.math.round(speechRate * 100) / 100f
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SensoryToggleChip(
                label = stringResource(R.string.toggle_chimes),
                enabled = chimesEnabled,
                activeIcon = Icons.Rounded.MusicNote,
                inactiveIcon = Icons.Outlined.MusicNote,
                testTag = "toggle_chimes_chip",
                onClick = onToggleChimes,
            )
            Spacer(modifier = Modifier.width(8.dp))
            SensoryToggleChip(
                label = stringResource(R.string.toggle_voice),
                enabled = voiceEnabled,
                activeIcon = Icons.Rounded.GraphicEq,
                inactiveIcon = Icons.Outlined.GraphicEq,
                testTag = "toggle_voice_chip",
                onClick = onToggleVoice,
            )
            Spacer(modifier = Modifier.width(8.dp))
            SensoryToggleChip(
                label = stringResource(R.string.toggle_haptics),
                enabled = hapticsEnabled,
                activeIcon = Icons.Rounded.Vibration,
                inactiveIcon = Icons.Outlined.Vibration,
                testTag = "toggle_haptics_chip",
                onClick = onToggleHaptics,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        AssistChip(
            onClick = onOpenVoiceSettings,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.RecordVoiceOver,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            },
            label = {
                Text(
                    text = "${stringResource(R.string.voice_settings_button)} · ${rateRounded}x",
                    style = MaterialTheme.typography.labelMedium,
                )
            },
            modifier = Modifier.testTag("open_voice_settings_button"),
        )
    }
}

@Composable
fun SensoryToggleChip(
    label: String,
    enabled: Boolean,
    activeIcon: ImageVector,
    inactiveIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = enabled,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
        leadingIcon = {
            Icon(
                imageVector = if (enabled) activeIcon else inactiveIcon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        },
        modifier = Modifier.testTag(testTag),
    )
}

@Composable
private fun ConfigurationPanel(
    presets: List<BreathingPreset>,
    selectedPreset: BreathingPreset?,
    selectedRounds: Int,
    onSelectPreset: (BreathingPreset) -> Unit,
    onDeleteCustomPreset: (BreathingPreset) -> Unit,
    onOpenCustomSheet: () -> Unit,
    onSelectRounds: (Int) -> Unit,
) {
    val roundChoices = listOf(6, 9, 12, 18, 24)
    val estMinutes = selectedPreset?.let {
        ((it.roundDurationSec * selectedRounds + 30) / 60).coerceAtLeast(1)
    } ?: 3

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = selectedPreset?.subtitle ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.minutes_estimate, estMinutes),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(end = 8.dp),
        ) {
            items(presets, key = { it.id }) { preset ->
                val isSelected = selectedPreset?.id == preset.id
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectPreset(preset) },
                    label = {
                        Text("${preset.name} (${preset.ratioLabel})")
                    },
                    trailingIcon = if (!preset.isBuiltIn) {
                        {
                            IconButton(
                                onClick = { onDeleteCustomPreset(preset) },
                                modifier = Modifier.size(20.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_delete_preset),
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    } else null,
                    modifier = Modifier.testTag("preset_chip_${preset.id}"),
                )
            }
            item {
                FilterChip(
                    selected = false,
                    onClick = onOpenCustomSheet,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                    label = { Text(stringResource(R.string.action_custom_ratio)) },
                    modifier = Modifier.testTag("open_custom_ratio_button"),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(roundChoices) { count ->
                FilterChip(
                    selected = selectedRounds == count,
                    onClick = { onSelectRounds(count) },
                    label = { Text(stringResource(R.string.rounds_label, count)) },
                    modifier = Modifier.testTag("round_chip_$count"),
                )
            }
        }
    }
}

@Composable
private fun PrimaryPracticeControls(
    isIdle: Boolean,
    isRunningOrPreparing: Boolean,
    isPaused: Boolean,
    onBegin: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onEnd: () -> Unit,
) {
    if (!isIdle) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onEnd,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("end_practice_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.action_end))
            }
            Button(
                onClick = if (isRunningOrPreparing) onPause else onResume,
                shape = MaterialTheme.shapes.large,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier
                    .weight(1.5f)
                    .height(54.dp)
                    .testTag("pause_resume_practice_button"),
            ) {
                Icon(
                    imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(
                        if (isPaused) R.string.action_resume else R.string.action_pause
                    ),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
