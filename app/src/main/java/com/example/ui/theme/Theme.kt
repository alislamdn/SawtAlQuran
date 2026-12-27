package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SawtColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = Color(0xFF1E2A26),
    primaryContainer = TealContainer,
    onPrimaryContainer = TextPrimary,
    secondary = GoldSecondary,
    onSecondary = Color(0xFF1E2A26),
    secondaryContainer = GoldContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = TealSoft,
    background = CreamBackground,
    surface = CardSurface,
    surfaceVariant = CardElevated,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF2E5C4E)
)

@Composable
fun MyApplicationTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SawtColorScheme, typography = Typography, content = content)
}
