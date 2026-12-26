package com.app.ai_compressor.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

val LocalAppColors = staticCompositionLocalOf<AppColors> { DarkAppColors }
val LocalAppTypography = staticCompositionLocalOf<AppTypographyData> { AppTypography }
val LocalAppShapes = staticCompositionLocalOf<AppShapes> { DefaultAppShapes }

@Composable
fun AppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalAppColors provides if (darkTheme) DarkAppColors else LightAppColors,
        LocalAppTypography provides AppTypography,
        LocalAppShapes provides DefaultAppShapes,
        content = content
    )
}

@Composable fun appColors() = LocalAppColors.current
@Composable fun appTypography() = LocalAppTypography.current
@Composable fun appShapes() = LocalAppShapes.current
