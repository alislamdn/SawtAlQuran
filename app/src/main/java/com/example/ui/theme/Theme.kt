package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LuxuryYellowBlackColorScheme =
  darkColorScheme(
      primary = GoldPrimary,
      onPrimary = JetBlack,
      primaryContainer = GoldContainer,
      onPrimaryContainer = GoldPrimary,
      secondary = GoldSecondary,
      onSecondary = JetBlack,
      secondaryContainer = CardElevated,
      onSecondaryContainer = GoldPrimary,
      tertiary = GoldPrimary,
      background = JetBlack,
      surface = CardSurface,
      surfaceVariant = CardElevated,
      onBackground = TextPrimary,
      onSurface = TextPrimary
  )

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
  MaterialTheme(
      colorScheme = LuxuryYellowBlackColorScheme,
      typography = Typography,
      content = content
  )
}
