package com.woofon.theme

import android.content.Context
import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.sqlite.db.SupportSQLiteOpenHelper
import com.woofon.data.viewmodels.MainViewModel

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

private val LightColorScheme =  lightColorScheme(
    background = Color(0xFFE0D9D9),
    onBackground = Color(0xFFADA5A5),
    surfaceContainerHighest = Color(0xFFE0D9D9),
    onSurfaceVariant = Color(0xFFADA5A5),
    surface = Color(0xFFA45F5F),
    onSurface = Color(0xFFADA5A5),
    primary = Color(0xFFA45F5F),
    onPrimary = Color(0xFFC1BEC9),
    onPrimaryContainer = Color(0xFFC1BEC9),
    primaryContainer = Color(0xFFBE6E6E),
    onSecondary = Color.White,
    onSecondaryContainer = Color(0xFFC1BEC9),
    secondaryContainer = Color(0xFFA45F5F),
    onTertiary = Color.White,
)

@Composable
fun WoofOnTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? ComponentActivity
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    SideEffect {
        activity?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                lightScrim = Color.Transparent.toArgb(),
                darkScrim = Color.Transparent.toArgb(),
                detectDarkMode = { darkTheme }
            )
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

fun isSystemInDarkTheme(context: Context): Boolean {
    val darkMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    return darkMode == Configuration.UI_MODE_NIGHT_YES
}