package com.example.soul.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SoulDarkColorScheme = darkColorScheme(
    primary = SoulAccentGreen,
    onPrimary = Color(0xFF003300),
    primaryContainer = Color(0xFF003D1F),
    onPrimaryContainer = Color(0xFFB7F7C8),
    secondary = SoulAccentBlue,
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF00325A),
    onSecondaryContainer = Color(0xFFCBE6FF),
    tertiary = PrepBackground,
    onTertiary = Color(0xFF2B2357),
    background = SoulNavy,
    onBackground = SoulTextPrimary,
    surface = SoulDarkSurface,
    onSurface = SoulTextPrimary,
    surfaceVariant = SoulCardSurface,
    onSurfaceVariant = SoulTextSecondary,
    outline = SoulDivider,
    error = Color(0xFFCF6679),
    onError = Color(0xFF000000),
)

@Composable
fun SoulTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SoulDarkColorScheme,
        typography = SoulTypography,
        content = content
    )
}
