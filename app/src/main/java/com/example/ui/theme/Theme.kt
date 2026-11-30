package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class PranaChannelColors(
    val idaLunar: Color,
    val idaSoftGlow: Color,
    val pingalaSolar: Color,
    val pingalaSoftGlow: Color,
    val sushumnaHold: Color,
    val auraTrack: Color,
    val sandGradientStart: Color,
    val sandGradientEnd: Color,
)

private val LightChannelColors = PranaChannelColors(
    idaLunar = Color(0xFF4B6B58),
    idaSoftGlow = Color(0xFFB7D1C1),
    pingalaSolar = Color(0xFFC98245),
    pingalaSoftGlow = Color(0xFFF0CCA8),
    sushumnaHold = Color(0xFFD6A85C),
    auraTrack = Color(0xFFE4DACB),
    sandGradientStart = Color(0xFFFAF6F0),
    sandGradientEnd = Color(0xFFF0E6D7),
)

private val DarkChannelColors = PranaChannelColors(
    idaLunar = Color(0xFF8EC2A2),
    idaSoftGlow = Color(0xFF284635),
    pingalaSolar = Color(0xFFE2A46B),
    pingalaSoftGlow = Color(0xFF533317),
    sushumnaHold = Color(0xFFE7C178),
    auraTrack = Color(0xFF2C3630),
    sandGradientStart = Color(0xFF141A17),
    sandGradientEnd = Color(0xFF1B241E),
)

val LocalPranaChannelColors = staticCompositionLocalOf { LightChannelColors }

private val LightColorScheme = lightColorScheme(
    primary = DawnPrimary,
    onPrimary = DawnOnPrimary,
    primaryContainer = DawnPrimaryContainer,
    onPrimaryContainer = DawnOnPrimaryContainer,
    secondary = DawnSecondary,
    onSecondary = DawnOnSecondary,
    secondaryContainer = DawnSecondaryContainer,
    onSecondaryContainer = DawnOnSecondaryContainer,
    tertiary = DawnTertiary,
    onTertiary = DawnOnTertiary,
    tertiaryContainer = DawnTertiaryContainer,
    onTertiaryContainer = DawnOnTertiaryContainer,
    background = DawnBackground,
    onBackground = DawnOnBackground,
    surface = DawnSurface,
    onSurface = DawnOnSurface,
    surfaceVariant = DawnSurfaceVariant,
    onSurfaceVariant = DawnOnSurfaceVariant,
    surfaceContainerHigh = DawnSurfaceContainerHigh,
    outline = DawnOutline,
    error = DawnError,
    onError = DawnOnError,
)

private val DarkColorScheme = darkColorScheme(
    primary = DuskPrimary,
    onPrimary = DuskOnPrimary,
    primaryContainer = DuskPrimaryContainer,
    onPrimaryContainer = DuskOnPrimaryContainer,
    secondary = DuskSecondary,
    onSecondary = DuskOnSecondary,
    secondaryContainer = DuskSecondaryContainer,
    onSecondaryContainer = DuskOnSecondaryContainer,
    tertiary = DuskTertiary,
    onTertiary = DuskOnTertiary,
    tertiaryContainer = DuskTertiaryContainer,
    onTertiaryContainer = DuskOnTertiaryContainer,
    background = DuskBackground,
    onBackground = DuskOnBackground,
    surface = DuskSurface,
    onSurface = DuskOnSurface,
    surfaceVariant = DuskSurfaceVariant,
    onSurfaceVariant = DuskOnSurfaceVariant,
    surfaceContainerHigh = DuskSurfaceContainerHigh,
    outline = DuskOutline,
    error = DuskError,
    onError = DuskOnError,
)

val PranaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun PranaFlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val channelColors = if (darkTheme) DarkChannelColors else LightChannelColors

    CompositionLocalProvider(LocalPranaChannelColors provides channelColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PranaTypography,
            shapes = PranaShapes,
            content = content,
        )
    }
}
