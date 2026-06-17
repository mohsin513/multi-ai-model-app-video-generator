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
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = CyberCyan,
    secondary = CosmicPurple,
    tertiary = ElectricGold,
    background = SpaceNavy,
    surface = DeepSlateCard,
    outline = DarkBorder,
    onBackground = TextWhite,
    onSurface = TextWhite,
    primaryContainer = CosmicPurple,
    error = ErrorRed
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CosmicPurple,
    secondary = CyberCyan,
    tertiary = ElectricGold,
    background = Color(0xFFF1F5F9),
    surface = Color.White,
    outline = Color(0xFFE2E8F0),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF1E293B),
    error = ErrorRed
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force premium dark theme by default
  dynamicColor: Boolean = false, // Disable dynamic generic colors for consistent visual design
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
