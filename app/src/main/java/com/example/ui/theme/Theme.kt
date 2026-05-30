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

private val SleekBlue = Color(0xFF2563EB)
private val SleekBackground = Color(0xFFF3F5F7)
private val SleekText = Color(0xFF1B1B1F)

private val DarkColorScheme =
  darkColorScheme(
    primary = SleekBlue,
    secondary = Color(0xFF64748B),
    tertiary = Color(0xFF3B82F6),
    background = Color(0xFF0F172A),
    surface = Color(0xFF1E293B)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SleekBlue,
    secondary = Color(0xFF64748B),
    tertiary = Color(0xFF3B82F6),
    background = SleekBackground,
    surface = Color.White,
    onBackground = SleekText,
    onSurface = SleekText
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is available on Android 12+
  dynamicColor: Boolean = true,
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
