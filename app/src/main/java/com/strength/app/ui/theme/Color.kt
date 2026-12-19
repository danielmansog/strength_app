package com.strength.app.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

data class StrengthColorPalette(
    val background: Color,
    val surface: Color,
    val elevated: Color,
    val input: Color,
    val border: Color,
    val divider: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textDisabled: Color,
    val accentSobrio: Color,
    val accentSuccess: Color,
    val accentSuccessMuted: Color,
    val accentDestructive: Color,
    val accentDestructiveMuted: Color,
    val accentWarning: Color,
    val accentWarningMuted: Color
)

// Superficies AMOLED (tema oscuro: negro puro de fondo, capas apenas elevadas)
val DarkStrengthPalette = StrengthColorPalette(
    background = Color(0xFF000000),
    surface = Color(0xFF0E0E10),
    elevated = Color(0xFF1A1A1D),
    input = Color(0xFF1A1A1D),
    border = Color(0xFF232327),
    divider = Color(0xFF1C1C1F),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFF9A9AA0),
    textDisabled = Color(0xFF636368),
    accentSobrio = Color(0xFFE5E5EA),
    accentSuccess = Color(0xFF30D158),
    accentSuccessMuted = Color(0x2430D158),
    accentDestructive = Color(0xFFFF453A),
    accentDestructiveMuted = Color(0x24FF453A),
    accentWarning = Color(0xFFFFD60A),
    accentWarningMuted = Color(0x24FFD60A)
)

// Tema claro limpio con alto contraste y tarjetas blancas sobre fondo suave
val LightStrengthPalette = StrengthColorPalette(
    background = Color(0xFFF4F4F6),
    surface = Color(0xFFFFFFFF),
    elevated = Color(0xFFEAEAEE),
    input = Color(0xFFF0F0F4),
    border = Color(0xFFDCDCE2),
    divider = Color(0xFFE6E6EC),
    textPrimary = Color(0xFF111114),
    textSecondary = Color(0xFF5A5A62),
    textDisabled = Color(0xFF8E8E96),
    accentSobrio = Color(0xFF2C2C32),
    accentSuccess = Color(0xFF1F9D45),
    accentSuccessMuted = Color(0x221F9D45),
    accentDestructive = Color(0xFFD93025),
    accentDestructiveMuted = Color(0x20D93025),
    accentWarning = Color(0xFFC58700),
    accentWarningMuted = Color(0x24C58700)
)

internal var activeStrengthColors by mutableStateOf(DarkStrengthPalette)

// Tokens reactivos usados por todas las pantallas y gráficos (Canvas incluido)
val AmoledBlack: Color get() = activeStrengthColors.background
val AmoledSurface: Color get() = activeStrengthColors.surface
val AmoledElevated: Color get() = activeStrengthColors.elevated
val AmoledInput: Color get() = activeStrengthColors.input
val AmoledBorder: Color get() = activeStrengthColors.border
val AmoledDivider: Color get() = activeStrengthColors.divider

val TextPrimary: Color get() = activeStrengthColors.textPrimary
val TextSecondary: Color get() = activeStrengthColors.textSecondary
val TextDisabled: Color get() = activeStrengthColors.textDisabled

val AccentSobrio: Color get() = activeStrengthColors.accentSobrio
val AccentSuccess: Color get() = activeStrengthColors.accentSuccess
val AccentSuccessMuted: Color get() = activeStrengthColors.accentSuccessMuted
val AccentDestructive: Color get() = activeStrengthColors.accentDestructive
val AccentDestructiveMuted: Color get() = activeStrengthColors.accentDestructiveMuted
val AccentWarning: Color get() = activeStrengthColors.accentWarning
val AccentWarningMuted: Color get() = activeStrengthColors.accentWarningMuted
