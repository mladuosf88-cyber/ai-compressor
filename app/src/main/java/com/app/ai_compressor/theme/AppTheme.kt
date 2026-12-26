package com.app.ai_compressor.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Fixed brand schemes: dynamic color is intentionally disabled.
private val DarkColors = darkColorScheme(
    primary = Color(0xFF00D46A),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF00391A),
    onPrimaryContainer = Color(0xFF80FFB8),
    secondary = Color(0xFF22D3EE),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF003642),
    onSecondaryContainer = Color(0xFF9EEBFF),
    tertiary = Color(0xFF818CF8),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF252A6B),
    onTertiaryContainer = Color(0xFFDFE0FF),
    background = Color(0xFF060709),
    onBackground = Color(0xFFF5F7FA),
    surface = Color(0xFF0E1116),
    onSurface = Color(0xFFF5F7FA),
    surfaceVariant = Color(0xFF151922),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF222834),
    outlineVariant = Color(0xFF1A2029),
    error = Color(0xFFFB7185),
    onError = Color.Black,
    errorContainer = Color(0xFF4A0D16),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF007A4D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFA6F4C5),
    onPrimaryContainer = Color(0xFF00210F),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCBE6FF),
    onSecondaryContainer = Color(0xFF001E30),
    tertiary = Color(0xFF4F46E5),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0E0FF),
    onTertiaryContainer = Color(0xFF07006C),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0B0F14),
    surface = Color(0xFFF5F7FA),
    onSurface = Color(0xFF0B0F14),
    surfaceVariant = Color(0xFFECEFF4),
    onSurfaceVariant = Color(0xFF4B5565),
    outline = Color(0xFFDCE2EA),
    outlineVariant = Color(0xFFEEF1F5),
    error = Color(0xFFBE123C),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002)
)

@Composable
fun AppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
