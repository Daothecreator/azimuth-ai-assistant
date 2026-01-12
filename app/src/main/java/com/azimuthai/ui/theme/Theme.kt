package com.azimuthai.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Dark color scheme - Professional and modern
private val DarkColorScheme = darkColorScheme(
    primary = AzimuthColors.PrimaryDark,
    secondary = AzimuthColors.SecondaryDark,
    tertiary = AzimuthColors.TertiaryDark,
    background = AzimuthColors.BackgroundDark,
    surface = AzimuthColors.SurfaceDark,
    onPrimary = AzimuthColors.OnPrimaryDark,
    onSecondary = AzimuthColors.OnSecondaryDark,
    onTertiary = AzimuthColors.OnTertiaryDark,
    onBackground = AzimuthColors.OnBackgroundDark,
    onSurface = AzimuthColors.OnSurfaceDark,
    primaryContainer = AzimuthColors.PrimaryContainerDark,
    onPrimaryContainer = AzimuthColors.OnPrimaryContainerDark,
    secondaryContainer = AzimuthColors.SecondaryContainerDark,
    onSecondaryContainer = AzimuthColors.OnSecondaryContainerDark,
    tertiaryContainer = AzimuthColors.TertiaryContainerDark,
    onTertiaryContainer = AzimuthColors.OnTertiaryContainerDark,
    surfaceVariant = AzimuthColors.SurfaceVariantDark,
    onSurfaceVariant = AzimuthColors.OnSurfaceVariantDark,
    outline = AzimuthColors.OutlineDark,
    outlineVariant = AzimuthColors.OutlineVariantDark,
    error = AzimuthColors.ErrorDark,
    onError = AzimuthColors.OnErrorDark,
    errorContainer = AzimuthColors.ErrorContainerDark,
    onErrorContainer = AzimuthColors.OnErrorContainerDark
)

// Light color scheme - Clean and minimal
private val LightColorScheme = lightColorScheme(
    primary = AzimuthColors.PrimaryLight,
    secondary = AzimuthColors.SecondaryLight,
    tertiary = AzimuthColors.TertiaryLight,
    background = AzimuthColors.BackgroundLight,
    surface = AzimuthColors.SurfaceLight,
    onPrimary = AzimuthColors.OnPrimaryLight,
    onSecondary = AzimuthColors.OnSecondaryLight,
    onTertiary = AzimuthColors.OnTertiaryLight,
    onBackground = AzimuthColors.OnBackgroundLight,
    onSurface = AzimuthColors.OnSurfaceLight,
    primaryContainer = AzimuthColors.PrimaryContainerLight,
    onPrimaryContainer = AzimuthColors.OnPrimaryContainerLight,
    secondaryContainer = AzimuthColors.SecondaryContainerLight,
    onSecondaryContainer = AzimuthColors.OnSecondaryContainerLight,
    tertiaryContainer = AzimuthColors.TertiaryContainerLight,
    onTertiaryContainer = AzimuthColors.OnTertiaryContainerLight,
    surfaceVariant = AzimuthColors.SurfaceVariantLight,
    onSurfaceVariant = AzimuthColors.OnSurfaceVariantLight,
    outline = AzimuthColors.OutlineLight,
    outlineVariant = AzimuthColors.OutlineVariantLight,
    error = AzimuthColors.ErrorLight,
    onError = AzimuthColors.OnErrorLight,
    errorContainer = AzimuthColors.ErrorContainerLight,
    onErrorContainer = AzimuthColors.OnErrorContainerLight
)

/**
 * Azimuth Theme - Professional AI Assistant Theme
 * Supports dark/light modes with privacy-focused design
 */
@Composable
fun AzimuthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeOverride: String? = null, // "light", "dark", or null for system
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeOverride) {
        "light" -> false
        "dark" -> true
        else -> darkTheme
    }

    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (useDarkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        useDarkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AzimuthTypography,
        shapes = AzimuthShapes,
        content = content
    )
}