package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PremiumDarkColorScheme = lightColorScheme(
    primary = MinimalistText,
    onPrimary = Color.White,
    secondary = MinimalistSand,
    onSecondary = MinimalistText,
    tertiary = MinimalisLavender,
    onTertiary = MinimalistText,
    background = MinimalistBg,
    onBackground = MinimalistText,
    surface = Color.White,
    onSurface = MinimalistText,
    surfaceVariant = MinimalistLightSand,
    onSurfaceVariant = MinimalistSteel,
    outline = MinimalistBorder
)

private val PremiumLightColorScheme = lightColorScheme(
    primary = MinimalistText,
    onPrimary = Color.White,
    secondary = MinimalistSand,
    onSecondary = MinimalistText,
    tertiary = MinimalisLavender,
    onTertiary = MinimalistText,
    background = MinimalistBg,
    onBackground = MinimalistText,
    surface = Color.White,
    onSurface = MinimalistText,
    surfaceVariant = MinimalistLightSand,
    onSurfaceVariant = MinimalistSteel,
    outline = MinimalistBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = false, // Default is false to favor the Clean Minimalism light vibe
    dynamicColor: Boolean = false, // Disable to preserve custom identity
    content: @Composable () -> Unit
) {
    val colorScheme = PremiumLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
