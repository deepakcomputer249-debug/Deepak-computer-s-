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
    primary = BoldPrimary,
    secondary = BoldSecondary,
    background = Color(0xFF111318),
    surface = Color(0xFF111318),
    onPrimary = BoldOnPrimary,
    onSecondary = BoldOnSecondary,
    onBackground = Color(0xFFE2E2E6),
    onSurface = Color(0xFFE2E2E6),
    primaryContainer = Color(0xFF004A87),
    onPrimaryContainer = BoldPrimaryContainer,
    surfaceVariant = Color(0xFF43474E),
    onSurfaceVariant = Color(0xFFC3C6CF),
    outline = Color(0xFF8E9099)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = BoldPrimary,
    onPrimary = BoldOnPrimary,
    primaryContainer = BoldPrimaryContainer,
    onPrimaryContainer = BoldOnPrimaryContainer,
    secondary = BoldSecondary,
    onSecondary = BoldOnSecondary,
    secondaryContainer = BoldSecondaryContainer,
    onSecondaryContainer = BoldOnSecondaryContainer,
    background = BoldBackground,
    onBackground = BoldOnBackground,
    surface = BoldSurface,
    onSurface = BoldOnSurface,
    surfaceVariant = BoldSurfaceVariant,
    onSurfaceVariant = BoldOnSurfaceVariant,
    outline = BoldOutline
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic colors disabled by default to stay true to "Bold Typography" design spec
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
