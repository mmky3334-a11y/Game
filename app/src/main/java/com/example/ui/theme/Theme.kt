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
    primary = Color(0xFF00ACC1),       // Neon Light Blue
    secondary = Color(0xFFFDD835),     // Bright Yellow
    tertiary = Color(0xFFE53935),      // Imposter Red
    background = Color(0xFF07050E),    // True Space Dark Black
    surface = Color(0xFF131024),       // Space Blue Card Surface
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = Color(0xFFECEFF1),
    onSurface = Color(0xFFECEFF1)
  )

private val LightColorScheme = DarkColorScheme // Keep dark space theme unified

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark space theme always!
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
