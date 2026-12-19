package com.strength.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DarkStrengthPalette.accentSuccess,
    onPrimary = DarkStrengthPalette.background,
    primaryContainer = DarkStrengthPalette.accentSuccessMuted,
    onPrimaryContainer = DarkStrengthPalette.accentSuccess,
    secondary = DarkStrengthPalette.accentSobrio,
    onSecondary = DarkStrengthPalette.background,
    background = DarkStrengthPalette.background,
    onBackground = DarkStrengthPalette.textPrimary,
    surface = DarkStrengthPalette.surface,
    onSurface = DarkStrengthPalette.textPrimary,
    surfaceVariant = DarkStrengthPalette.elevated,
    onSurfaceVariant = DarkStrengthPalette.textSecondary,
    surfaceContainer = DarkStrengthPalette.surface,
    surfaceContainerHigh = DarkStrengthPalette.elevated,
    surfaceContainerHighest = DarkStrengthPalette.elevated,
    surfaceContainerLow = DarkStrengthPalette.surface,
    surfaceContainerLowest = DarkStrengthPalette.background,
    inverseSurface = DarkStrengthPalette.elevated,
    inverseOnSurface = DarkStrengthPalette.textPrimary,
    inversePrimary = DarkStrengthPalette.accentSuccess,
    outline = DarkStrengthPalette.border,
    outlineVariant = DarkStrengthPalette.divider,
    error = DarkStrengthPalette.accentDestructive,
    onError = DarkStrengthPalette.textPrimary
)

private val LightColorScheme = lightColorScheme(
    primary = LightStrengthPalette.accentSuccess,
    onPrimary = Color.White,
    primaryContainer = LightStrengthPalette.accentSuccessMuted,
    onPrimaryContainer = LightStrengthPalette.accentSuccess,
    secondary = LightStrengthPalette.accentSobrio,
    onSecondary = Color.White,
    background = LightStrengthPalette.background,
    onBackground = LightStrengthPalette.textPrimary,
    surface = LightStrengthPalette.surface,
    onSurface = LightStrengthPalette.textPrimary,
    surfaceVariant = LightStrengthPalette.elevated,
    onSurfaceVariant = LightStrengthPalette.textSecondary,
    surfaceContainer = LightStrengthPalette.surface,
    surfaceContainerHigh = LightStrengthPalette.elevated,
    surfaceContainerHighest = LightStrengthPalette.elevated,
    surfaceContainerLow = LightStrengthPalette.surface,
    surfaceContainerLowest = LightStrengthPalette.background,
    inverseSurface = LightStrengthPalette.accentSobrio,
    inverseOnSurface = Color.White,
    inversePrimary = LightStrengthPalette.accentSuccess,
    outline = LightStrengthPalette.border,
    outlineVariant = LightStrengthPalette.divider,
    error = LightStrengthPalette.accentDestructive,
    onError = Color.White
)

/** Radios de esquina del sistema de diseño. */
object Radius {
    val xs = 6.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 22.dp
}

/** Espaciados del sistema de diseño. */
object Spacing {
    val xxs = 2.dp
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp

    /** Margen lateral estándar de las pantallas. */
    val screen = 16.dp
}

private val StrengthShapes = Shapes(
    extraSmall = RoundedCornerShape(Radius.xs),
    small = RoundedCornerShape(Radius.sm),
    medium = RoundedCornerShape(Radius.md),
    large = RoundedCornerShape(Radius.lg),
    extraLarge = RoundedCornerShape(Radius.xl)
)

@Composable
fun StrengthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkStrengthPalette else LightStrengthPalette
    if (activeStrengthColors != palette) {
        activeStrengthColors = palette
    }
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = remember(palette) { createTypography(palette) }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = StrengthShapes,
        content = content
    )
}
