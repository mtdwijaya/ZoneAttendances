package com.example.zonaabsensi.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalDarkTheme = staticCompositionLocalOf { false }

private val DarkColorScheme = darkColorScheme(
    primary = BrandPrimaryOnDark,
    onPrimary = Color(0xFF0F1724),
    primaryContainer = BrandPrimaryStrong,
    onPrimaryContainer = Color.White,
    secondary = BgNavInactive,
    onSecondary = TextPrimary,
    background = DarkBgGradientStart,
    onBackground = Color.White,
    surface = Color(0xFF1C2128),
    onSurface = Color.White,
    onSurfaceVariant = TextMuted,
    outline = BorderDark,
    error = ErrorRed,
    surfaceVariant = Color(0xFF252B34)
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
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content
        )
    }
}

val isAppDarkTheme: Boolean
    @Composable
    @ReadOnlyComposable
    get() = LocalDarkTheme.current

@Composable
@ReadOnlyComposable
fun appGradientColors(): Pair<Color, Color> {
    return if (LocalDarkTheme.current) {
        DarkBgGradientStart to DarkBgGradientEnd
    } else {
        BgGradientStart to BgGradientEnd
    }
}
