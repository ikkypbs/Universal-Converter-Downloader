package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val BlueDarkColorScheme = darkColorScheme(
  primary = PrimaryBlue,
  secondary = AccentBlue,
  tertiary = AccentCyan,
  background = BackgroundDark,
  surface = SurfaceDark,
  onPrimary = androidx.compose.ui.graphics.Color.White,
  onSecondary = androidx.compose.ui.graphics.Color.White,
  onTertiary = androidx.compose.ui.graphics.Color.White,
  onBackground = TextPrimary,
  onSurface = TextPrimary,
  surfaceVariant = SurfaceDarkVariant,
  onSurfaceVariant = TextSecondary,
  outline = BorderColor
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force dark-blue theme as requested
  dynamicColor: Boolean = false, // Disable dynamic colors to maintain custom brand identity
  content: @Composable () -> Unit,
) {
  val colorScheme = BlueDarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
