package com.woofon.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    background = Color(0xFF232222),
    onBackground = Color(0xFFC1BEC9),
    surfaceContainerHighest = Color(0xFF232222),
    onSurfaceVariant = Color(0xFFC1BEC9),
    surface = Color(0xFF3B2D2D),
    onSurface = Color(0xFFC1BEC9),
    primary = Color(0xFF3B2D2D),
    onPrimary = Color(0xFFC1BEC9),
    onPrimaryContainer = Color(0xFFC1BEC9),
    primaryContainer = Color(0xFF523838),
    onSecondary = Color.White,
    onSecondaryContainer = Color(0xFFC1BEC9),
    secondaryContainer = Color(0xFF3B2D2D),
    onTertiary = Color.White,
)

private val LightColorScheme = lightColorScheme(
    background = Color(0xFFFFF3E0),
    surface = Color(0xFFFFE0B2),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1A1919),
)

@Composable
fun WoofOnTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}