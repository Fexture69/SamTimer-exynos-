package com.roottimer.app.ui

import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Bg = Color(0xFF0C0E12)
val Surface1 = Color(0xFF14181F)
val Surface2 = Color(0xFF1B212B)
val Accent = Color(0xFF34D399)      // emerald
val AccentDim = Color(0xFF10B981)
val OnAccent = Color(0xFF052E1B)
val TextPrimary = Color(0xFFE6EDF3)
val TextSecondary = Color(0xFFA6B3C1)
val Outline = Color(0xFF2C3541)
val ControlOutline = Color(0xFF708090)
val Danger = Color(0xFFF87171)
val Warn = Color(0xFFFBBF24)
val Term = Color(0xFF0A0C10)

val RootTimerTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.7).sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.4).sp,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    labelMedium = TextStyle(
        fontSize = 12.sp, lineHeight = 17.sp, letterSpacing = 0.5.sp,
        fontWeight = FontWeight.Medium, fontFamily = FontFamily.Monospace
    )
)

val RootTimerColors = darkColorScheme(
    primary = Accent,
    onPrimary = OnAccent,
    primaryContainer = Color(0xFF123527),
    onPrimaryContainer = Accent,
    secondary = AccentDim,
    onSecondary = OnAccent,
    background = Bg,
    onBackground = TextPrimary,
    surface = Surface1,
    onSurface = TextPrimary,
    surfaceVariant = Surface2,
    onSurfaceVariant = TextSecondary,
    surfaceContainerHigh = Surface2,
    outline = ControlOutline,
    outlineVariant = Outline,
    error = Danger,
    onError = Color(0xFF2A0A0A),
)
