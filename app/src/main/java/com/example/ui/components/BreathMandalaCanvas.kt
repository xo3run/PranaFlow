package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BreathPhase
import com.example.data.model.NostrilSide
import com.example.ui.SessionStatus
import com.example.ui.theme.LocalPranaChannelColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun BreathMandalaCanvas(
    status: SessionStatus,
    activePhase: BreathPhase,
    phaseProgress: Float,
    phaseRemainingSec: Int,
    currentRound: Int,
    totalRounds: Int,
    ratioLabel: String,
    onCircleClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val channels = LocalPranaChannelColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "idle_breath")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 0.0f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "idle_pulse",
    )

    val easedProgress = sin((phaseProgress.coerceIn(0f, 1f) * PI / 2.0)).toFloat()

    val targetOrbScale = when (activePhase) {
        BreathPhase.READY -> 0.64f + 0.10f * idlePulse
        BreathPhase.PREPARE -> 0.66f + 0.08f * sin(phaseProgress * PI).toFloat()
        BreathPhase.INHALE_LEFT,
        BreathPhase.INHALE_RIGHT -> 0.56f + 0.44f * easedProgress
        BreathPhase.HOLD_INTERNAL_LEFT,
        BreathPhase.HOLD_INTERNAL_RIGHT -> 1.0f - 0.03f * sin(phaseProgress * PI * 2).toFloat()
        BreathPhase.EXHALE_RIGHT,
        BreathPhase.EXHALE_LEFT -> 1.0f - 0.44f * easedProgress
        BreathPhase.HOLD_EXTERNAL_RIGHT,
        BreathPhase.HOLD_EXTERNAL_LEFT -> 0.56f
    }

    val animatedScale by animateFloatAsState(
        targetValue = targetOrbScale,
        animationSpec = spring(stiffness = 240f, dampingRatio = 0.85f),
        label = "orb_scale",
    )

    val targetChannelColor = when (activePhase) {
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

    val activeColor by animateColorAsState(
        targetValue = targetChannelColor,
        animationSpec = tween(durationMillis = 450),
        label = "channel_color",
    )

    val phaseTitle = when (activePhase) {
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

    val trackColor = channels.auraTrack
    val idaColor = channels.idaLunar
    val pingalaColor = channels.pingalaSolar
    val sushumnaColor = channels.sushumnaHold
    val surfaceColor = MaterialTheme.colorScheme.surface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 310.dp)
            .aspectRatio(1f)
            .clip(CircleShape)
            .clickable(
                enabled = onCircleClick != null,
                role = Role.Button,
                onClickLabel = if (status == SessionStatus.Idle) {
                    stringResource(R.string.action_begin)
                } else {
                    null
                },
                onClick = { onCircleClick?.invoke() },
            )
            .testTag("mandala_start_area")
            .semantics {
                contentDescription = if (status == SessionStatus.Idle) {
                    "$phaseTitle, $ratioLabel, tap to begin"
                } else {
                    "$phaseTitle, $phaseRemainingSec seconds remaining"
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val minDim = size.minDimension
            val outerRadius = minDim * 0.44f
            val crownPoint = Offset(cx, cy - outerRadius * 0.88f)
            val basePoint = Offset(cx, cy + outerRadius * 0.88f)
            val leftControl = Offset(cx - outerRadius * 1.12f, cy)
            val rightControl = Offset(cx + outerRadius * 1.12f, cy)

            // Outer ambient halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        activeColor.copy(alpha = 0.22f * animatedScale),
                        activeColor.copy(alpha = 0.06f),
                        Color.Transparent,
                    ),
                    center = Offset(cx, cy),
                    radius = outerRadius * 1.12f,
                ),
                radius = outerRadius * 1.12f,
                center = Offset(cx, cy),
            )

            // Subtle geometric lotus aura rings
            val ringRadius = outerRadius * (0.48f + 0.34f * animatedScale)
            drawCircle(
                color = activeColor.copy(alpha = 0.14f),
                radius = ringRadius * 1.18f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.5.dp.toPx()),
            )

            // Breathing inner core orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        surfaceColor.copy(alpha = 0.96f),
                        activeColor.copy(alpha = 0.28f),
                        activeColor.copy(alpha = 0.12f),
                    ),
                    center = Offset(cx, cy),
                    radius = ringRadius,
                ),
                radius = ringRadius,
                center = Offset(cx, cy),
            )
            drawCircle(
                color = activeColor.copy(alpha = 0.45f),
                radius = ringRadius,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx()),
            )

            // Left channel arc (Ida - Lunar)
            val leftPath = Path().apply {
                moveTo(basePoint.x, basePoint.y)
                quadraticTo(leftControl.x, leftControl.y, crownPoint.x, crownPoint.y)
            }
            val leftActive = activePhase == BreathPhase.INHALE_LEFT ||
                activePhase == BreathPhase.EXHALE_LEFT
            drawPath(
                path = leftPath,
                color = if (leftActive) idaColor else trackColor.copy(alpha = 0.75f),
                style = Stroke(
                    width = if (leftActive) 5.dp.toPx() else 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                ),
            )

            // Right channel arc (Pingala - Solar)
            val rightPath = Path().apply {
                moveTo(basePoint.x, basePoint.y)
                quadraticTo(rightControl.x, rightControl.y, crownPoint.x, crownPoint.y)
            }
            val rightActive = activePhase == BreathPhase.INHALE_RIGHT ||
                activePhase == BreathPhase.EXHALE_RIGHT
            drawPath(
                path = rightPath,
                color = if (rightActive) pingalaColor else trackColor.copy(alpha = 0.75f),
                style = Stroke(
                    width = if (rightActive) 5.dp.toPx() else 2.5.dp.toPx(),
                    cap = StrokeCap.Round,
                ),
            )

            // Crown Ajna & Base Muladhara nodes
            val isHold = activePhase.isHold
            drawCircle(
                color = if (isHold) sushumnaColor else trackColor,
                radius = if (isHold) 8.dp.toPx() else 5.dp.toPx(),
                center = crownPoint,
            )
            drawCircle(
                color = trackColor,
                radius = 4.5.dp.toPx(),
                center = basePoint,
            )

            // Traveling Prana light bead along active nostril arc
            if (status == SessionStatus.Running || status == SessionStatus.Paused) {
                val beadT = when (activePhase) {
                    BreathPhase.INHALE_LEFT, BreathPhase.INHALE_RIGHT -> easedProgress
                    BreathPhase.EXHALE_RIGHT, BreathPhase.EXHALE_LEFT -> 1f - easedProgress
                    BreathPhase.HOLD_INTERNAL_LEFT, BreathPhase.HOLD_INTERNAL_RIGHT -> 1f
                    BreathPhase.HOLD_EXTERNAL_RIGHT, BreathPhase.HOLD_EXTERNAL_LEFT -> 0f
                    else -> 0.5f
                }

                if (activePhase.isHold) {
                    // Luminous stillness ring at Ajna crown or base
                    val anchor = if (activePhase == BreathPhase.HOLD_INTERNAL_LEFT ||
                        activePhase == BreathPhase.HOLD_INTERNAL_RIGHT
                    ) crownPoint else basePoint

                    val pulseAngle = phaseProgress * 2f * PI.toFloat()
                    val haloR = 16.dp.toPx() + 4.dp.toPx() * cos(pulseAngle)
                    drawCircle(
                        color = sushumnaColor.copy(alpha = 0.35f),
                        radius = haloR,
                        center = anchor,
                    )
                    drawCircle(
                        color = sushumnaColor,
                        radius = 8.dp.toPx(),
                        center = anchor,
                    )
                } else if (leftActive || rightActive) {
                    val ctrl = if (leftActive) leftControl else rightControl
                    val beadColor = if (leftActive) idaColor else pingalaColor
                    val beadPos = evalQuadraticBezier(basePoint, ctrl, crownPoint, beadT)
                    drawCircle(
                        color = beadColor.copy(alpha = 0.32f),
                        radius = 16.dp.toPx(),
                        center = beadPos,
                    )
                    drawCircle(
                        color = beadColor,
                        radius = 8.dp.toPx(),
                        center = beadPos,
                    )
                }
            }
        }

        // Left & Right Nostril Badges
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NostrilBadge(
                label = "L",
                isActive = activePhase.activeNostril == NostrilSide.LEFT ||
                    activePhase.activeNostril == NostrilSide.BOTH,
                activeColor = channels.idaLunar,
            )
            NostrilBadge(
                label = "R",
                isActive = activePhase.activeNostril == NostrilSide.RIGHT ||
                    activePhase.activeNostril == NostrilSide.BOTH,
                activeColor = channels.pingalaSolar,
            )
        }

        // Center Timer & Phase Display
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 48.dp),
        ) {
            Text(
                text = phaseTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (status == SessionStatus.Idle) {
                Text(
                    text = ratioLabel,
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = MaterialTheme.typography.headlineLarge.fontSize),
                    color = activeColor,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.rounds_label, totalRounds),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = activeColor.copy(alpha = 0.14f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = activeColor,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.tap_to_begin),
                            style = MaterialTheme.typography.labelMedium,
                            color = activeColor,
                        )
                    }
                }
            } else {
                Text(
                    text = "${phaseRemainingSec}s",
                    style = MaterialTheme.typography.displayLarge,
                    color = activeColor,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (status == SessionStatus.Preparing) {
                        stringResource(R.string.phase_prepare)
                    } else {
                        stringResource(R.string.round_progress, currentRound, totalRounds)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun NostrilBadge(
    label: String,
    isActive: Boolean,
    activeColor: Color,
) {
    val container by animateColorAsState(
        targetValue = if (isActive) activeColor else MaterialTheme.colorScheme.surfaceVariant,
        animationSpec = tween(300),
        label = "nostril_bg",
    )
    val content by animateColorAsState(
        targetValue = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(300),
        label = "nostril_fg",
    )

    Surface(
        shape = CircleShape,
        color = container,
        tonalElevation = if (isActive) 4.dp else 0.dp,
        modifier = Modifier.size(34.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = content,
            )
        }
    }
}

private fun evalQuadraticBezier(p0: Offset, p1: Offset, p2: Offset, t: Float): Offset {
    val u = 1f - t
    val x = u * u * p0.x + 2f * u * t * p1.x + t * t * p2.x
    val y = u * u * p0.y + 2f * u * t * p1.y + t * t * p2.y
    return Offset(x, y)
}
