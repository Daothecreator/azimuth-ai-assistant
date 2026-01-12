package com.azimuthai.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Azimuth Shapes - Modern and consistent corner radius
 */
val AzimuthShapes = Shapes(
    // Extra small components (chips, small buttons)
    extraSmall = RoundedCornerShape(4.dp),
    
    // Small components (buttons, cards)
    small = RoundedCornerShape(8.dp),
    
    // Medium components (cards, dialogs)
    medium = RoundedCornerShape(12.dp),
    
    // Large components (sheets, large cards)
    large = RoundedCornerShape(16.dp),
    
    // Extra large components (modals, full-screen sheets)
    extraLarge = RoundedCornerShape(28.dp)
)

// Custom shapes for specific components
val ChatBubbleShape = RoundedCornerShape(
    topStart = 16.dp,
    topEnd = 16.dp,
    bottomStart = 4.dp,
    bottomEnd = 16.dp
)

val UserChatBubbleShape = RoundedCornerShape(
    topStart = 16.dp,
    topEnd = 16.dp,
    bottomStart = 16.dp,
    bottomEnd = 4.dp
)

val CodeBlockShape = RoundedCornerShape(8.dp)

val SettingsCardShape = RoundedCornerShape(12.dp)

val ModelCardShape = RoundedCornerShape(16.dp)

val VoiceButtonShape = RoundedCornerShape(50) // Circle

val PrivacyIndicatorShape = RoundedCornerShape(50) // Circle

val MemoryUsageBarShape = RoundedCornerShape(4.dp)