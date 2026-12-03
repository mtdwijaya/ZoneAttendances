package com.example.zonaabsensi.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = BrandPrimaryStrong,
    onPrimaryContainer = Color.White,
    secondary = BgNavInactive,
    onSecondary = TextPrimary,
    background = Color(0xFF12151A),
    onBackground = Color.White,
    surface = Color(0xFF1C2128),
    onSurface = Color.White,
    onSurfaceVariant = TextMuted,
    outline = BorderLight,
    error = ErrorRed
)

private val LightColorScheme = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color.White,
    primaryContainer = BgCanvas,
    onPrimaryContainer = BrandPrimaryStrong,
    secondary = BrandPrimaryStrong,
    onSecondary = Color.White,
    background = BgGradientStart,
    onBackground = TextPrimary,
    surface = SurfacePrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = BorderLight,
    error = ErrorRed,
    surfaceVariant = SurfaceSubtle
)

@Composable
fun ZonaAbsensiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
