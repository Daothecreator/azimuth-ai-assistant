package com.azimuthai.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azimuthai.R
import com.azimuthai.backend.models.AppState
import com.azimuthai.backend.models.PrivacyLevel
import com.azimuthai.backend.services.LanguageSupport
import com.azimuthai.ui.components.EnhancedCard
import com.azimuthai.ui.components.EnhancedTopAppBar
import com.azimuthai.ui.theme.EnhancedTheme

/**
 * Enhanced Settings Screen with improved design and customization options
 */
@Composable
fun EnhancedSettingsScreen(
    appState: AppState,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val settingsState by viewModel.settingsState.collectAsState()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Enhanced top app bar
        EnhancedTopAppBar(
            title = {
                Text(
                    text = stringResource(R.string.settings),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
            },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        )
        
        // Settings content with enhanced design
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App customization section
            item {
                SettingsSectionHeader(title = stringResource(R.string.customization))
            }
            
            item {
                EnhancedThemeSettings(
                    currentTheme = settingsState.settings.theme,
                    onThemeChange = { theme ->
                        viewModel.updateTheme(theme)
                    }
                )
            }
            
            item {
                EnhancedLanguageSetting(
                    currentLanguage = settingsState.currentLanguage,
                    onLanguageChange = { language ->
                        viewModel.updateLanguage(language.code)
                        LanguageSupport.switchLanguage(language.code)
                    }
                )
            }
            
            // AI Model settings
            item {
                SettingsSectionHeader(title = stringResource(R.string.ai_model))
            }
            
            item {
                EnhancedModelSettingsCard(
                    settings = settingsState.settings.modelSettings,
                    onClick = {
                        viewModel.showModelSettings()
                    }
                )
            }
            
            // Voice settings
            item {
                SettingsSectionHeader(title = stringResource(R.string.voice))
            }
            
            item {
                EnhancedVoiceSettingsCard(
                    settings = appState.voiceSettings,
                    onClick = {
                        viewModel.showVoiceSettings()
                    }
                )
            }
            
            // Privacy settings
            item {
                SettingsSectionHeader(title = stringResource(R.string.privacy_security))
            }
            
            item {
                EnhancedPrivacyLevelSetting(
                    currentLevel = settingsState.settings.privacyLevel,
                    onLevelChange = { level ->
                        viewModel.updatePrivacyLevel(level)
                    }
                )
            }
            
            item {
                EnhancedEncryptionSetting(
                    enabled = appState.privacySettings.encryptionEnabled,
                    onToggle = {
                        viewModel.toggleEncryption()
                    }
                )
            }
            
            item {
                EnhancedLocalProcessingSetting(
                    enabled = appState.privacySettings.localProcessingOnly,
                    onToggle = {
                        viewModel.toggleLocalProcessing()
                    }
                )
            }
            
            // Advanced settings
            item {
                SettingsSectionHeader(title = stringResource(R.string.advanced))
            }
            
            item {
                EnhancedMemorySettingsCard(
                    memoryPath = appState.memoryPath ?: "",
                    onSelectPath = {
                        viewModel.selectMemoryPath()
                    }
                )
            }
            
            item {
                EnhancedMCPSettingsCard(
                    enabled = true, // TODO: Get from settings
                    onToggle = {
                        viewModel.toggleMCP()
                    }
                )
            }
            
            // About section
            item {
                SettingsSectionHeader(title = stringResource(R.string.about))
            }
            
            item {
                EnhancedAboutCard()
            }
        }
    }
    
    // Enhanced dialogs
    if (settingsState.showPrivacyDialog) {
        EnhancedPrivacySettingsDialog(
            onDismiss = { viewModel.hidePrivacyDialog() }
        )
    }
    
    if (settingsState.showModelSettings) {
        EnhancedModelSettingsDialog(
            settings = settingsState.settings.modelSettings,
            onDismiss = { viewModel.hideModelSettings() },
            onSave = { settings ->
                viewModel.updateModelSettings(settings)
            }
        )
    }
    
    if (settingsState.showVoiceSettings) {
        EnhancedVoiceSettingsDialog(
            settings = appState.voiceSettings,
            onDismiss = { viewModel.hideVoiceSettings() },
            onSave = { settings ->
                viewModel.updateVoiceSettings(settings)
            }
        )
    }
}

/**
 * Enhanced theme settings with preview
 */
@Composable
private fun EnhancedThemeSettings(
    currentTheme: String,
    onThemeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    EnhancedCard(
        modifier = modifier.fillMaxWidth(),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.theme),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeOptionCard(
                    name = stringResource(R.string.system),
                    selected = currentTheme == "system",
                    onClick = { onThemeChange("system") },
                    modifier = Modifier.weight(1f)
                )
                
                ThemeOptionCard(
                    name = stringResource(R.string.light),
                    selected = currentTheme == "light",
                    onClick = { onThemeChange("light") },
                    modifier = Modifier.weight(1f)
                )
                
                ThemeOptionCard(
                    name = stringResource(R.string.dark),
                    selected = currentTheme == "dark",
                    onClick = { onThemeChange("dark") },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Theme option card with enhanced styling
 */
@Composable
private fun ThemeOptionCard(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        ),
        border = if (selected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            null
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
            )
        }
    }
}

/**
 * Enhanced model settings card
 */
@Composable
private fun EnhancedModelSettingsCard(
    settings: com.azimuthai.backend.models.ModelSettings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EnhancedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.model_parameters),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Text(
                    text = "Температура: ${settings.temperature} | Макс. токенов: ${settings.maxTokens}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Model performance indicators
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (settings.useGPU) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "GPU",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            
            Icon(
                imageVector = Icons.Default.Tune,
                contentDescription = stringResource(R.string.edit)
            )
        }
    }
}

/**
 * Enhanced voice settings card
 */
@Composable
private fun EnhancedVoiceSettingsCard(
    settings: com.azimuthai.backend.models.VoiceSettings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    EnhancedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.voice_settings),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Text(
                    text = "${settings.voiceName} • ${settings.language}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Voice features
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (settings.noiseSuppression) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = "Шумоподавление",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = stringResource(R.string.edit)
            )
        }
    }
}

/**
 * Enhanced privacy level setting
 */
@Composable
private fun EnhancedPrivacyLevelSetting(
    currentLevel: PrivacyLevel,
    onLevelChange: (PrivacyLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    EnhancedCard(
        modifier = modifier.fillMaxWidth(),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.privacy_level),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            PrivacyLevel.values().forEach { level ->
                EnhancedPrivacyLevelOption(
                    level = level,
                    isSelected = currentLevel == level,
                    onClick = { onLevelChange(level) }
                )
            }
        }
    }
}

/**
 * Enhanced privacy level option
 */
@Composable
private fun EnhancedPrivacyLevelOption(
    level: PrivacyLevel,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) {
        when (level) {
            PrivacyLevel.MINIMAL -> MaterialTheme.colorScheme.surfaceVariant
            PrivacyLevel.STANDARD -> MaterialTheme.colorScheme.secondaryContainer
            PrivacyLevel.ENHANCED -> MaterialTheme.colorScheme.tertiaryContainer
            PrivacyLevel.MAXIMUM -> MaterialTheme.colorScheme.errorContainer
        }
    } else {
        MaterialTheme.colorScheme.surface
    }
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        border = if (isSelected) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = isSelected,
                onClick = onClick
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column {
                Text(
                    text = when (level) {
                        PrivacyLevel.MINIMAL -> stringResource(R.string.privacy_level_minimal)
                        PrivacyLevel.STANDARD -> stringResource(R.string.privacy_level_standard)
                        PrivacyLevel.ENHANCED -> stringResource(R.string.privacy_level_enhanced)
                        PrivacyLevel.MAXIMUM -> stringResource(R.string.privacy_level_maximum)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                
                Text(
                    text = when (level) {
                        PrivacyLevel.MINIMAL -> stringResource(R.string.privacy_level_minimal_desc)
                        PrivacyLevel.STANDARD -> stringResource(R.string.privacy_level_standard_desc)
                        PrivacyLevel.ENHANCED -> stringResource(R.string.privacy_level_enhanced_desc)
                        PrivacyLevel.MAXIMUM -> stringResource(R.string.privacy_level_maximum_desc)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Enhanced encryption setting
 */
@Composable
private fun EnhancedEncryptionSetting(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    EnhancedSettingToggle(
        title = stringResource(R.string.encryption),
        description = stringResource(R.string.encrypt_all_data),
        enabled = enabled,
        onToggle = onToggle,
        icon = Icons.Default.Security,
        modifier = modifier,
        accentColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
    )
}

/**
 * Enhanced local processing setting
 */
@Composable
private fun EnhancedLocalProcessingSetting(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    EnhancedSettingToggle(
        title = stringResource(R.string.local_processing_only),
        description = stringResource(R.string.process_all_data_locally),
        enabled = enabled,
        onToggle = onToggle,
        icon = Icons.Default.Storage,
        modifier = modifier,
        accentColor = MaterialTheme.colorScheme.secondary
    )
}

/**
 * Enhanced memory settings card
 */
@Composable
private fun EnhancedMemorySettingsCard(
    memoryPath: String,
    onSelectPath: () -> Unit,
    modifier: Modifier = Modifier
) {
    EnhancedCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSelectPath),
        elevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = stringResource(R.string.memory_location),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Text(
                    text = memoryPath.ifEmpty { stringResource(R.string.not_set) },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Memory usage indicator
                if (memoryPath.isNotEmpty()) {
                    Row(
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = "Память: 2.3 ГБ",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            
            Icon(
                imageVector = Icons.Default.FolderOpen,
                contentDescription = stringResource(R.string.select_folder)
            )
        }
    }
}

/**
 * Enhanced MCP settings card
 */
@Composable
private fun EnhancedMCPSettingsCard(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    EnhancedSettingToggle(
        title = stringResource(R.string.mcp_enabled),
        description = stringResource(R.string.enable_model_control_protocol),
        enabled = enabled,
        onToggle = onToggle,
        icon = Icons.Default.Tune,
        modifier = modifier,
        accentColor = MaterialTheme.colorScheme.tertiary
    )
}

/**
 * Enhanced about card
 */
@Composable
private fun EnhancedAboutCard(
    modifier: Modifier = Modifier
) {
    EnhancedCard(
        modifier = modifier.fillMaxWidth(),
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // App logo and name
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = null,
                        modifier = Modifier
                            .size(48.dp)
                            .padding(12.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                
                Column {
                    Text(
                        text = stringResource(R.string.azimuth_ai),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Text(
                        text = stringResource(R.string.version_1_0_0),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Divider()
            
            // Description
            Text(
                text = stringResource(R.string.privacy_focused_ai_assistant),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // Features list
            Column(
                modifier = Modifier.padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "Локальная обработка ИИ",
                    "Полная конфиденциальность",
                    "Поддержка русского языка",
                    "Голосовой чат",
                    "Генерация кода и изображений"
                ).forEach { feature ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        
                        Text(
                            text = feature,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

/**
 * Enhanced setting toggle with custom colors
 */
@Composable
private fun EnhancedSettingToggle(
    title: String,
    description: String,
    enabled: Boolean,
    onToggle: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    EnhancedCard(
        modifier = modifier.fillMaxWidth(),
        elevation = 2.dp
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
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor
                )
                
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            Switch(
                checked = enabled,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = accentColor,
                    checkedTrackColor = accentColor.copy(alpha = 0.5f)
                )
            )
        }
    }
}