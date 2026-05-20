package com.example.fution.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

val LocalFutionColors = staticCompositionLocalOf<FutionColors> {
    error("No FutionColors provided")
}

enum class AppTheme {
    DARK, LIGHT, BLUE, PURPLE, GREEN
}

val LocalThemeController = compositionLocalOf { mutableStateOf(AppTheme.BLUE) }

@Composable
fun FutionTheme(
    appTheme: AppTheme = AppTheme.BLUE,
    content: @Composable () -> Unit
) {
    val themeState = remember { mutableStateOf(appTheme) }
    
    val futionColors = when (themeState.value) {
        AppTheme.LIGHT -> futionLightColors
        AppTheme.BLUE -> futionBlueColors
        AppTheme.PURPLE -> futionPurpleColors
        AppTheme.GREEN -> futionGreenColors
        else -> futionDarkColors
    }
    
    val darkTheme = themeState.value != AppTheme.LIGHT
    
    // We can still pass some colors to Material Theme for fallback standard components
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            background = futionColors.appBg,
            surface = futionColors.panelBg,
            primary = futionColors.ctaBg,
            onPrimary = futionColors.ctaText,
            onBackground = futionColors.appText,
            onSurface = futionColors.appText,
            surfaceVariant = futionColors.appSurface,
            onSurfaceVariant = futionColors.appMuted,
            outline = futionColors.appBorder,
            outlineVariant = futionColors.panelBorder
        )
    } else {
        lightColorScheme(
            background = futionColors.appBg,
            surface = futionColors.panelBg,
            primary = futionColors.ctaBg,
            onPrimary = futionColors.ctaText,
            onBackground = futionColors.appText,
            onSurface = futionColors.appText,
            surfaceVariant = futionColors.appSurface,
            onSurfaceVariant = futionColors.appMuted,
            outline = futionColors.appBorder,
            outlineVariant = futionColors.panelBorder
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = futionColors.appBg.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(
        LocalFutionColors provides futionColors,
        LocalThemeController provides themeState
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

object FutionTheme {
    val colors: FutionColors
        @Composable
        get() = LocalFutionColors.current
    val typography: androidx.compose.material3.Typography
        @Composable
        get() = MaterialTheme.typography
}
