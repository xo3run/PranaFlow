package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.BreathPhase
import com.example.data.model.JourneyMoodPalette
import com.example.ui.theme.LocalPranaChannelColors
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun GuidedAtmosphereCanvas(
    palette: JourneyMoodPalette,
    activePhase: BreathPhase,
    phaseProgress: Float,
    modifier: Modifier = Modifier,
) {
    val channels = LocalPranaChannelColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "guided_drift")
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift",
    )

    val eased = sin(phaseProgress.coerceIn(0f, 1f) * PI / 2.0).toFloat()
    val targetBreathExpansion = when {
        activePhase.isInhale -> 0.45f + 0.55f * eased
        activePhase.isHold -> 1.0f
        activePhase.isExhale -> 1.0f - 0.55f * eased
        else -> 0.50f + 0.12f * drift
    }
    val breathExpansion by animateFloatAsState(
        targetValue = targetBreathExpansion,
        animationSpec = spring(stiffness = 220f, dampingRatio = 0.85f),
        label = "guided_breath_expansion",
    )

    val primaryGlow = when (palette) {
        JourneyMoodPalette.DAWN_SAGE -> channels.idaLunar
        JourneyMoodPalette.LUNAR_MIST -> MaterialTheme.colorScheme.tertiary
        JourneyMoodPalette.SOLAR_AMBER -> channels.pingalaSolar
        JourneyMoodPalette.BROW_GOLD -> channels.sushumnaHold
        JourneyMoodPalette.TWILIGHT_EARTH -> MaterialTheme.colorScheme.primary
    }
    val secondaryGlow = when (palette) {
        JourneyMoodPalette.DAWN_SAGE -> channels.pingalaSolar
        JourneyMoodPalette.LUNAR_MIST -> channels.idaLunar
        JourneyMoodPalette.SOLAR_AMBER -> channels.sushumnaHold
        JourneyMoodPalette.BROW_GOLD -> channels.idaLunar
        JourneyMoodPalette.TWILIGHT_EARTH -> channels.pingalaSolar
    }
    val bgTop = channels.sandGradientStart
    val bgBottom = channels.sandGradientEnd

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(colors = listOf(bgTop, bgBottom))
        )

        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h * 0.40f
        val baseRadius = size.minDimension * 0.46f * (0.72f + 0.28f * breathExpansion)

        // Concentric breathing light halos
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    primaryGlow.copy(alpha = 0.24f),
                    secondaryGlow.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
                center = Offset(cx, cy),
                radius = baseRadius * 1.45f,
            ),
            radius = baseRadius * 1.45f,
            center = Offset(cx, cy),
        )

        drawCircle(
            color = primaryGlow.copy(alpha = 0.20f),
            radius = baseRadius * 0.82f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5.dp.toPx()),
        )
        drawCircle(
            color = secondaryGlow.copy(alpha = 0.25f),
            radius = baseRadius * 0.56f,
            center = Offset(cx, cy),
        )

        // Flowing organic horizon ribbons
        for (layer in 0..2) {
            val layerY = h * (0.64f + layer * 0.09f)
            val amp = h * (0.035f + 0.02f * breathExpansion)
            val phaseShift = (drift + layer * 0.32f) * 2f * PI.toFloat()
            val path = Path().apply {
                moveTo(0f, layerY)
                val steps = 24
                for (i in 1..steps) {
                    val x = w * i / steps.toFloat()
                    val y = layerY + sin((i / steps.toFloat()) * PI.toFloat() * 2f + phaseShift) * amp
                    lineTo(x, y)
                }
            }
            drawPath(
                path = path,
                color = (if (layer % 2 == 0) primaryGlow else secondaryGlow).copy(
                    alpha = 0.14f - layer * 0.02f
                ),
                style = Stroke(width = (3 - layer * 0.5f).dp.toPx()),
            )
        }
    }
}
