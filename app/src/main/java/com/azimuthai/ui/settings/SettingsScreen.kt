package com.azimuthai.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azimuthai.R
import com.azimuthai.backend.models.AppState
import com.azimuthai.backend.models.PrivacyLevel
import com.azimuthai.ui.theme.AzimuthColors
import com.azimuthai.ui.theme.AzimuthTheme

/**
 * Settings state management
 */
data class SettingsState(
    val settings: com.azimuthai.backend.models.UserSettings = com.azimuthai.backend.models.UserSettings(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val showPrivacyDialog: Boolean = false,
    val showModelSettings: Boolean = false,
    val showVoiceSettings: Boolean = false
)

/**
 * Settings screen for Azimuth AI configuration
 */
@Composable
fun SettingsScreen(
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
        // Top app bar
        SettingsTopAppBar(onNavigateBack = onNavigateBack)
        
        // Settings content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // General settings
            item {
                SettingsSectionHeader(title = stringResource(R.string.general))
            }
            
            item {
                ThemeSetting(
                    currentTheme = settingsState.settings.theme,
                    onThemeChange = { theme ->
                        viewModel.updateTheme(theme)
                    }
                )
            }
            
            item {
                LanguageSetting(
                    currentLanguage = settingsState.settings.language,
                    onLanguageChange = { language ->
                        viewModel.updateLanguage(language)
                    }
                )
            }
            
            // AI Model settings
            item {
                SettingsSectionHeader(title = stringResource(R.string.ai_model))
            }
            
            item {
                ModelSettingsCard(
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
                VoiceSettingsCard(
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
                PrivacyLevelSetting(
                    currentLevel = settingsState.settings.privacyLevel,
                    onLevelChange = { level ->
                        viewModel.updatePrivacyLevel(level)
                    }
                )
            }
            
            item {
                EncryptionSetting(
                    enabled = appState.privacySettings.encryptionEnabled,
                    onToggle = {
                        viewModel.toggleEncryption()
                    }
                )
            }
            
            item {
                LocalProcessingSetting(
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
                MemorySettingsCard(
                    memoryPath = appState.memoryPath ?: "",
                    onSelectPath = {
                        viewModel.selectMemoryPath()
                    }
                )
            }
            
            item {
                MCPSettingsCard(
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
                AboutCard()
            }
        }
    }
    
    // Dialogs
    if (settingsState.showPrivacyDialog) {
        PrivacySettingsDialog(
            onDismiss = { viewModel.hidePrivacyDialog() }
        )
    }
    
    if (settingsState.showModelSettings) {
        ModelSettingsDialog(
            settings = settingsState.settings.modelSettings,
            onDismiss = { viewModel.hideModelSettings() },
            onSave = { settings ->
                viewModel.updateModelSettings(settings)
            }
        )
    }
    
    if (settingsState.showVoiceSettings) {
        VoiceSettingsDialog(
            settings = appState.voiceSettings,
            onDismiss = { viewModel.hideVoiceSettings() },
            onSave = { settings ->
                viewModel.updateVoiceSettings(settings)
            }
        )
    }
}

@Composable
private fun SettingsTopAppBar(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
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
        },
        modifier = modifier
    )
}

@Composable
private fun SettingsSectionHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    )
}

@Composable
private fun ThemeSetting(
    currentTheme: String,
    onThemeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.theme),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeOption(
                    name = stringResource(R.string.system),
                    selected = currentTheme == "system",
                    onClick = { onThemeChange("system") }
                )
                
                ThemeOption(
                    name = stringResource(R.string.light),
                    selected = currentTheme == "light",
                    onClick = { onThemeChange("light") }
                )
                
                ThemeOption(
                    name = stringResource(R.string.dark),
                    selected = currentTheme == "dark",
                    onClick = { onThemeChange("dark") }
                )
            }
        }
    }
}

@Composable
private fun ThemeOption(
    name: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        onClick = onClick
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun LanguageSetting(
    currentLanguage: String,
    onLanguageChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Simplified language selection
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Text(
                text = currentLanguage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ModelSettingsCard(
    settings: ModelSettings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
                    text = "Max tokens: ${settings.maxTokens}, Temperature: ${settings.temperature}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = stringResource(R.string.edit)
            )
        }
    }
}

@Composable
private fun VoiceSettingsCard(
    settings: VoiceSettings,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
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
                    text = "Voice: ${settings.voiceName}, Language: ${settings.language}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = stringResource(R.string.edit)
            )
        }
    }
}

@Composable
private fun PrivacyLevelSetting(
    currentLevel: PrivacyLevel,
    onLevelChange: (PrivacyLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = stringResource(R.string.privacy_level),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            PrivacyLevel.values().forEach { level ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLevelChange(level) }
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = currentLevel == level,
                        onClick = { onLevelChange(level) }
                    )
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Column {
                        Text(
                            text = level.name.replace("_", " ").lowercase()
                                .replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        
                        Text(
                            text = getPrivacyLevelDescription(level),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun getPrivacyLevelDescription(level: PrivacyLevel): String {
    return when (level) {
        PrivacyLevel.MINIMAL -> "Basic privacy protection"
        PrivacyLevel.STANDARD -> "Standard privacy with some data collection"
        PrivacyLevel.ENHANCED -> "Enhanced privacy with minimal data collection"
        PrivacyLevel.MAXIMUM -> "Maximum privacy, no data collection, full encryption"
    }
}

@Composable
private fun EncryptionSetting(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingToggle(
        title = stringResource(R.string.encryption),
        description = stringResource(R.string.encrypt_all_data),
        enabled = enabled,
        onToggle = onToggle,
        icon = Icons.Default.Security,
        modifier = modifier
    )
}

@Composable
private fun LocalProcessingSetting(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingToggle(
        title = stringResource(R.string.local_processing_only),
        description = stringResource(R.string.process_all_data_locally),
        enabled = enabled,
        onToggle = onToggle,
        icon = Icons.Default.Storage,
        modifier = modifier
    )
}

@Composable
private fun MemorySettingsCard(
    memoryPath: String,
    onSelectPath: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSelectPath)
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
            }
            
            Icon(
                imageVector = Icons.Default.Folder,
                contentDescription = stringResource(R.string.select_folder)
            )
        }
    }
}

@Composable
private fun MCPSettingsCard(
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    SettingToggle(
        title = stringResource(R.string.mcp_enabled),
        description = stringResource(R.string.enable_model_control_protocol),
        enabled = enabled,
        onToggle = onToggle,
        icon = Icons.Default.Tune,
        modifier = modifier
    )
}

@Composable
private fun AboutCard(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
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
            
            Text(
                text = stringResource(R.string.privacy_focused_ai_assistant),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingToggle(
    title: String,
    description: String,
    enabled: Boolean,
    onToggle: () -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth()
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
                    tint = MaterialTheme.colorScheme.primary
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
                onCheckedChange = { onToggle() }
            )
        }
    }
}

// Dialogs
@Composable
private fun PrivacySettingsDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.privacy_settings))
        },
        text = {
            Text(text = stringResource(R.string.privacy_settings_description))
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text(text = stringResource(R.string.ok))
            }
        }
    )
}

@Composable
private fun ModelSettingsDialog(
    settings: ModelSettings,
    onDismiss: () -> Unit,
    onSave: (ModelSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    // Simplified model settings dialog
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.model_parameters))
        },
        text = {
            Column {
                Text(text = "Temperature: ${settings.temperature}")
                Text(text = "Max Tokens: ${settings.maxTokens}")
                Text(text = "Top P: ${settings.topP}")
            }
        },
        confirmButton = {
            Button(onClick = { onSave(settings) }) {
                Text(text = stringResource(R.string.save))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun VoiceSettingsDialog(
    settings: VoiceSettings,
    onDismiss: () -> Unit,
    onSave: (VoiceSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    // Simplified voice settings dialog
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = stringResource(R.string.voice_settings))
        },
        text = {
            Column {
                Text(text = "Voice: ${settings.voiceName}")
                Text(text = "Language: ${settings.language}")
                Text(text = "Speed: ${settings.speed}")
            }
        },
        confirmButton = {
            Button(onClick = { onSave(settings) }) {
                Text(text = stringResource(R.string.save))
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel))
            }
        }
    )
}

// Preview
@Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    AzimuthTheme {
        SettingsScreen(
            appState = AppState(),
            onNavigateBack = {}
        )
    }
}