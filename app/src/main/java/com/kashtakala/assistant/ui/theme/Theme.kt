package com.kashtakala.assistant.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val WoodDark = Color(0xFF3E2723)
val WoodMedium = Color(0xFF5D4037)
val WoodLight = Color(0xFF8D6E63)
val OrangeAccent = Color(0xFFE64A19)
val CreamBG = Color(0xFFFFF8E1)

private val DarkColorScheme = darkColorScheme(
    primary = WoodLight,
    secondary = WoodMedium,
    tertiary = OrangeAccent,
    background = Color(0xFF1B110B),
    surface = Color(0xFF2C1D14)
)

private val LightColorScheme = lightColorScheme(
    primary = WoodDark,
    secondary = WoodMedium,
    tertiary = OrangeAccent,
    background = CreamBG,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = WoodDark,
    onSurface = WoodDark
)

@Composable
fun KashtaKalaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
