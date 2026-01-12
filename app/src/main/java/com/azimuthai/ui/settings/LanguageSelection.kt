package com.azimuthai.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.azimuthai.R
import com.azimuthai.backend.services.LanguageSupport

/**
 * Language selection dialog
 */
@Composable
fun LanguageSelectionDialog(
    currentLanguage: LanguageSupport.Language,
    onLanguageSelected: (LanguageSupport.Language) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.language),
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LanguageSupport.getAvailableLanguages().forEach { language ->
                    LanguageOption(
                        language = language,
                        isSelected = language == currentLanguage,
                        onClick = { onLanguageSelected(language) }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        }
    )
}

/**
 * Individual language option
 */
@Composable
private fun LanguageOption(
    language: LanguageSupport.Language,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Language flag/icon
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = getLanguageFlag(language),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        
        // Language name
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = language.displayName,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            
            Text(
                text = getLanguageDescription(language),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        
        // Selection indicator
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

/**
 * Enhanced language setting with preview
 */
@Composable
fun EnhancedLanguageSetting(
    currentLanguage: LanguageSupport.Language,
    onLanguageChange: (LanguageSupport.Language) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }
    
    if (showDialog) {
        LanguageSelectionDialog(
            currentLanguage = currentLanguage,
            onLanguageSelected = { language ->
                onLanguageChange(language)
                showDialog = false
            },
            onDismiss = { showDialog = false }
        )
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { showDialog = true }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Language flag
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = getLanguageFlag(currentLanguage),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                
                Column {
                    Text(
                        text = stringResource(R.string.language),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Text(
                        text = "${currentLanguage.displayName} (${currentLanguage.code})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Icon(
                imageVector = Icons.Default.Language,
                contentDescription = stringResource(R.string.change_language)
            )
        }
    }
}

/**
 * Get language flag emoji
 */
private fun getLanguageFlag(language: LanguageSupport.Language): String {
    return when (language) {
        LanguageSupport.Language.ENGLISH -> "🇬🇧"
        LanguageSupport.Language.RUSSIAN -> "🇷🇺"
        LanguageSupport.Language.SPANISH -> "🇪🇸"
        LanguageSupport.Language.FRENCH -> "🇫🇷"
        LanguageSupport.Language.GERMAN -> "🇩🇪"
        LanguageSupport.Language.CHINESE -> "🇨🇳"
        LanguageSupport.Language.JAPANESE -> "🇯🇵"
    }
}

/**
 * Get language description
 */
private fun getLanguageDescription(language: LanguageSupport.Language): String {
    return when (language) {
        LanguageSupport.Language.ENGLISH -> "English (International)"
        LanguageSupport.Language.RUSSIAN -> "Русский (Russian)"
        LanguageSupport.Language.SPANISH -> "Español (Spanish)"
        LanguageSupport.Language.FRENCH -> "Français (French)"
        LanguageSupport.Language.GERMAN -> "Deutsch (German)"
        LanguageSupport.Language.CHINESE -> "中文 (Chinese)"
        LanguageSupport.Language.JAPANESE -> "日本語 (Japanese)"
    }
}