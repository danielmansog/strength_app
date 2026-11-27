package com.strength.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = AccentSuccess,
    onPrimary = AmoledBlack,
    primaryContainer = AccentSuccessMuted,
    onPrimaryContainer = AccentSuccess,
    secondary = AccentSobrio,
    onSecondary = AmoledBlack,
    background = AmoledBlack,
    onBackground = TextPrimary,
    surface = AmoledSurface,
    onSurface = TextPrimary,
    surfaceVariant = AmoledElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = AmoledSurface,
    surfaceContainerHigh = AmoledElevated,
    surfaceContainerHighest = AmoledElevated,
    surfaceContainerLow = AmoledSurface,
    surfaceContainerLowest = AmoledBlack,
    inverseSurface = AmoledElevated,
    inverseOnSurface = TextPrimary,
    inversePrimary = AccentSuccess,
    outline = AmoledBorder,
    outlineVariant = AmoledDivider,
    error = AccentDestructive,
    onError = TextPrimary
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
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        shapes = StrengthShapes,
        content = content
    )
}
