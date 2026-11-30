package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BreathPhase
import com.example.data.model.GuidedJourney
import com.example.data.model.NostrilSide
import com.example.ui.PranayamaUiState
import com.example.ui.SessionStatus
import com.example.ui.components.GuidedAtmosphereCanvas
import com.example.ui.theme.LocalPranaChannelColors

@Composable
fun GuidedPlayerScreen(
    journey: GuidedJourney,
    uiState: PranayamaUiState,
    onToggleChimes: () -> Unit,
    onToggleVoice: () -> Unit,
    onToggleHaptics: () -> Unit,
    onOpenVoiceSettings: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        onEnd()
    }

    val channels = LocalPranaChannelColors.current
    val isPaused = uiState.status == SessionStatus.Paused
    val isRunningOrPreparing =
        uiState.status == SessionStatus.Running || uiState.status == SessionStatus.Preparing

    val phaseLabel = when (uiState.activePhase) {
        BreathPhase.READY -> stringResource(R.string.phase_ready)
        BreathPhase.PREPARE -> stringResource(R.string.phase_prepare)
        BreathPhase.INHALE_LEFT -> stringResource(R.string.phase_inhale_left)
        BreathPhase.HOLD_INTERNAL_LEFT,
        BreathPhase.HOLD_INTERNAL_RIGHT,
        BreathPhase.HOLD_EXTERNAL_RIGHT,
        BreathPhase.HOLD_EXTERNAL_LEFT -> stringResource(R.string.phase_hold_left)
        BreathPhase.EXHALE_RIGHT -> stringResource(R.string.phase_exhale_right)
        BreathPhase.INHALE_RIGHT -> stringResource(R.string.phase_inhale_right)
        BreathPhase.EXHALE_LEFT -> stringResource(R.string.phase_exhale_left)
    }

    val nostrilIndicator = when (uiState.activePhase.activeNostril) {
        NostrilSide.LEFT -> "Left Nostril · Ida"
        NostrilSide.RIGHT -> "Right Nostril · Pingala"
        NostrilSide.BOTH -> "Both Closed · Sushumna"
        NostrilSide.NONE -> "Vishnu Mudra"
    }

    val phaseAccent = when (uiState.activePhase) {
        BreathPhase.INHALE_LEFT,
        BreathPhase.EXHALE_LEFT -> channels.idaLunar
        BreathPhase.INHALE_RIGHT,
        BreathPhase.EXHALE_RIGHT -> channels.pingalaSolar
        BreathPhase.HOLD_INTERNAL_LEFT,
        BreathPhase.HOLD_INTERNAL_RIGHT,
        BreathPhase.HOLD_EXTERNAL_RIGHT,
        BreathPhase.HOLD_EXTERNAL_LEFT -> channels.sushumnaHold
        BreathPhase.READY,
        BreathPhase.PREPARE -> MaterialTheme.colorScheme.primary
    }

    Box(modifier = modifier.fillMaxSize()) {
        GuidedAtmosphereCanvas(
            palette = journey.palette,
            activePhase = uiState.activePhase,
            phaseProgress = uiState.phaseProgress,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onEnd,
                    modifier = Modifier.testTag("guided_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = journey.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = journey.preset.ratioLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleChimes,
                        modifier = Modifier.testTag("guided_toggle_chimes"),
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.chimesEnabled) Icons.Rounded.MusicNote else Icons.Outlined.MusicNote,
                            contentDescription = stringResource(R.string.toggle_chimes),
                            tint = if (uiState.settings.chimesEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onToggleVoice,
                        modifier = Modifier.testTag("guided_toggle_voice"),
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.voiceEnabled) Icons.Rounded.GraphicEq else Icons.Outlined.GraphicEq,
                            contentDescription = stringResource(R.string.toggle_voice),
                            tint = if (uiState.settings.voiceEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onToggleHaptics,
                        modifier = Modifier.testTag("guided_toggle_haptics"),
                    ) {
                        Icon(
                            imageVector = if (uiState.settings.hapticsEnabled) Icons.Rounded.Vibration else Icons.Outlined.Vibration,
                            contentDescription = stringResource(R.string.toggle_haptics),
                            tint = if (uiState.settings.hapticsEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = onOpenVoiceSettings,
                        modifier = Modifier.testTag("guided_voice_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.cd_voice_settings),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Center Breath Countdown & Poetic Visualization Stage
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, phaseAccent.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = nostrilIndicator,
                        style = MaterialTheme.typography.labelLarge,
                        color = phaseAccent,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = phaseLabel,
                    style = MaterialTheme.typography.displayMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${uiState.phaseRemainingSec}s",
                    style = MaterialTheme.typography.displayLarge,
                    color = phaseAccent,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (uiState.status == SessionStatus.Preparing) {
                        stringResource(R.string.phase_prepare)
                    } else {
                        stringResource(R.string.round_progress, uiState.currentRound, uiState.totalRounds)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Spacer(modifier = Modifier.height(14.dp))

                LinearProgressIndicator(
                    progress = { uiState.phaseProgress.coerceIn(0f, 1f) },
                    color = phaseAccent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth(0.55f)
                        .height(4.dp),
                )

                Spacer(modifier = Modifier.height(28.dp))

                val stage = uiState.currentVisualization ?: journey.stages.first()
                AnimatedContent(
                    targetState = stage,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "viz_stage_transition",
                ) { activeStage ->
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = "${stringResource(R.string.journey_stage_label, activeStage.stageNumber)} · ${activeStage.stageTitle}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = activeStage.prompt,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            // Bottom Pause / End Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedButton(
                    onClick = onEnd,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("guided_end_button"),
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
                    modifier = Modifier
                        .weight(1.5f)
                        .height(54.dp)
                        .testTag("guided_pause_resume_button"),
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
}
