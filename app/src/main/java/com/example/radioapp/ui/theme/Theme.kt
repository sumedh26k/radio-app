package com.example.radioapp.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RadioDarkColorScheme = darkColorScheme(

    // Primary accent
    primary = Primary,
    onPrimary = OnPrimary,

    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,

    // Main background
    background = Background,
    onBackground = TextPrimary,

    // Surfaces
    surface = Surface,
    onSurface = TextPrimary,

    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,

    // Borders
    outline = Outline,

    // Errors
    error = Error,
    onError = OnError
)

@Composable
fun RadioAppTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RadioDarkColorScheme,
        typography = Typography,
        shapes = RadioShapes,
        content = content
    )
}