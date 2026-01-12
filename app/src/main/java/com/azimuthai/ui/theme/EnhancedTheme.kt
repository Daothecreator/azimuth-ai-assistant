package com.azimuthai.ui.theme

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Enhanced theme system for Azimuth AI with customization support
 */
object EnhancedTheme {
    
    // Custom theme colors
    data class CustomColors(
        val accent: Color,
        val success: Color,
        val warning: Color,
        val info: Color,
        val surfaceElevated: Color,
        val textSecondary: Color,
        val border: Color,
        val shadow: Color
    )
    
    // Custom theme typography
    data class CustomTypography(
        val displayExtraLarge: androidx.compose.ui.text.TextStyle,
        val labelExtraSmall: androidx.compose.ui.text.TextStyle,
        val code: androidx.compose.ui.text.TextStyle
    )
    
    // Custom theme shapes
    data class CustomShapes(
        val extraSmall: androidx.compose.foundation.shape.CornerBasedShape,
        val extraLarge: androidx.compose.foundation.shape.CornerBasedShape,
        val circle: androidx.compose.foundation.shape.CornerBasedShape
    )
    
    // Animation specs
    data class AnimationSpecs(
        val defaultSpring: SpringSpec<Float>,
        val defaultTween: TweenSpec<Float>,
        val defaultDuration: Int
    )
    
    // Local providers
    val LocalCustomColors = staticCompositionLocalOf {
        CustomColors(
            accent = AzimuthColors.PrimaryLight,
            success = Color(0xFF10B981),
            warning = Color(0xFFF59E0B),
            info = Color(0xFF3B82F6),
            surfaceElevated = Color(0xFFFFFFFF),
            textSecondary = Color(0xFF6B7280),
            border = Color(0xFFE5E7EB),
            shadow = Color(0x1A000000)
        )
    }
    
    val LocalAnimationSpecs = staticCompositionLocalOf {
        AnimationSpecs(
            defaultSpring = spring(
                dampingRatio = Spring.DampingRatioMediumBounce,
                stiffness = Spring.StiffnessLow
            ),
            defaultTween = tween(
                durationMillis = 300,
                easing = FastOutSlowInEasing
            ),
            defaultDuration = 300
        )
    }
}

/**
 * Enhanced Azimuth Theme with customization support
 */
@Composable
fun EnhancedAzimuthTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    customColors: EnhancedTheme.CustomColors? = null,
    content: @Composable () -> Unit
) {
    // Base Material Theme
    AzimuthTheme(darkTheme = darkTheme) {
        // Custom colors based on theme
        val colors = if (darkTheme) {
            EnhancedTheme.CustomColors(
                accent = AzimuthColors.PrimaryDark,
                success = Color(0xFF34D399),
                warning = Color(0xFFFBBF24),
                info = Color(0xFF60A5FA),
                surfaceElevated = Color(0xFF1F2937),
                textSecondary = Color(0xFF9CA3AF),
                border = Color(0xFF374151),
                shadow = Color(0x4A000000)
            )
        } else {
            EnhancedTheme.CustomColors(
                accent = AzimuthColors.PrimaryLight,
                success = Color(0xFF10B981),
                warning = Color(0xFFF59E0B),
                info = Color(0xFF3B82F6),
                surfaceElevated = Color(0xFFFFFFFF),
                textSecondary = Color(0xFF6B7280),
                border = Color(0xFFE5E7EB),
                shadow = Color(0x1A000000)
            )
        }.let { customColors ?: it }
        
        CompositionLocalProvider(
            EnhancedTheme.LocalCustomColors provides colors,
            EnhancedTheme.LocalAnimationSpecs provides EnhancedTheme.LocalAnimationSpecs.current
        ) {
            content()
        }
    }
}

/**
 * Theme customization options
 */
@Composable
fun rememberThemeCustomization(): ThemeCustomization {
    return remember {
        ThemeCustomization()
    }
}

class ThemeCustomization {
    // Color customization
    var accentColor: Color? = null
    var backgroundColor: Color? = null
    var surfaceColor: Color? = null
    
    // Animation customization
    var animationSpeed: Float = 1.0f
    var reducedMotion: Boolean = false
    
    // Layout customization
    var compactMode: Boolean = false
    var highContrast: Boolean = false
    
    // Font customization
    var fontSizeScale: Float = 1.0f
    var fontFamily: String? = null
}

/**
 * Animation utilities
 */
@Composable
fun <T> animatedValue(
    targetValue: T,
    animationSpec: AnimationSpec<T> = EnhancedTheme.LocalAnimationSpecs.current.defaultTween
): State<T> where T : androidx.compose.animation.core.AnimationVector, T : androidx.compose.animation.core.VectorConverter {
    return animateValueAsState(
        targetValue = targetValue,
        typeConverter = targetValue.getConverter(),
        animationSpec = animationSpec
    )
}

/**
 * Fade in animation
 */
@Composable
fun fadeInAnimation(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(),
        exit = fadeOut() + slideOutVertically()
    ) {
        content()
    }
}

/**
 * Scale animation
 */
@Composable
fun scaleAnimation(
    visible: Boolean,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = scaleIn() + fadeIn(),
        exit = scaleOut() + fadeOut()
    ) {
        content()
    }
}