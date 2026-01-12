package com.azimuthai.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azimuthai.backend.models.ModelSettings
import com.azimuthai.backend.models.VoiceSettings
import com.azimuthai.backend.models.PrivacyLevel
import com.azimuthai.backend.repositories.SettingsRepository
import com.azimuthai.utils.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Settings ViewModel for managing app configuration
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _settingsState = MutableStateFlow(SettingsState())
    val settingsState: StateFlow<SettingsState> = _settingsState.asStateFlow()

    init {
        Logger.d("SettingsViewModel", "Initializing SettingsViewModel")
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            try {
                Logger.d("SettingsViewModel", "Loading settings")
                
                // Load settings from repository
                val settings = settingsRepository.getSettings()
                
                _settingsState.value = _settingsState.value.copy(
                    settings = settings,
                    isLoading = false
                )
                
                Logger.d("SettingsViewModel", "Settings loaded successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to load settings", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to load settings: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /**
     * Update theme
     */
    fun updateTheme(theme: String) {
        viewModelScope.launch {
            try {
                Logger.d("SettingsViewModel", "Updating theme to: $theme")
                
                settingsRepository.updateTheme(theme)
                
                val currentSettings = _settingsState.value.settings
                _settingsState.value = _settingsState.value.copy(
                    settings = currentSettings.copy(theme = theme)
                )
                
                Logger.d("SettingsViewModel", "Theme updated successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to update theme", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to update theme: ${e.message}"
                )
            }
        }
    }

    /**
     * Update language
     */
    fun updateLanguage(language: String) {
        viewModelScope.launch {
            try {
                Logger.d("SettingsViewModel", "Updating language to: $language")
                
                settingsRepository.updateLanguage(language)
                
                val currentSettings = _settingsState.value.settings
                _settingsState.value = _settingsState.value.copy(
                    settings = currentSettings.copy(language = language)
                )
                
                Logger.d("SettingsViewModel", "Language updated successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to update language", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to update language: ${e.message}"
                )
            }
        }
    }

    /**
     * Update privacy level
     */
    fun updatePrivacyLevel(level: PrivacyLevel) {
        viewModelScope.launch {
            try {
                Logger.d("SettingsViewModel", "Updating privacy level to: $level")
                
                settingsRepository.updatePrivacyLevel(level)
                
                val currentSettings = _settingsState.value.settings
                _settingsState.value = _settingsState.value.copy(
                    settings = currentSettings.copy(privacyLevel = level)
                )
                
                Logger.d("SettingsViewModel", "Privacy level updated successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to update privacy level", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to update privacy level: ${e.message}"
                )
            }
        }
    }

    /**
     * Update model settings
     */
    fun updateModelSettings(settings: ModelSettings) {
        viewModelScope.launch {
            try {
                Logger.d("SettingsViewModel", "Updating model settings")
                
                settingsRepository.updateModelSettings(settings)
                
                val currentSettings = _settingsState.value.settings
                _settingsState.value = _settingsState.value.copy(
                    settings = currentSettings.copy(modelSettings = settings)
                )
                
                Logger.d("SettingsViewModel", "Model settings updated successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to update model settings", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to update model settings: ${e.message}"
                )
            }
        }
    }

    /**
     * Update voice settings
     */
    fun updateVoiceSettings(settings: VoiceSettings) {
        viewModelScope.launch {
            try {
                Logger.d("SettingsViewModel", "Updating voice settings")
                
                settingsRepository.updateVoiceSettings(settings)
                
                val currentSettings = _settingsState.value.settings
                _settingsState.value = _settingsState.value.copy(
                    settings = currentSettings.copy(voiceSettings = settings)
                )
                
                Logger.d("SettingsViewModel", "Voice settings updated successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to update voice settings", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to update voice settings: ${e.message}"
                )
            }
        }
    }

    /**
     * Toggle encryption
     */
    fun toggleEncryption() {
        viewModelScope.launch {
            try {
                val currentSettings = _settingsState.value.settings
                val newValue = !currentSettings.privacySettings.encryptionEnabled
                
                Logger.d("SettingsViewModel", "Toggling encryption to: $newValue")
                
                settingsRepository.toggleEncryption(newValue)
                
                // Update local state
                val updatedSettings = currentSettings.copy(
                    privacySettings = currentSettings.privacySettings.copy(
                        encryptionEnabled = newValue
                    )
                )
                
                _settingsState.value = _settingsState.value.copy(
                    settings = updatedSettings
                )
                
                Logger.d("SettingsViewModel", "Encryption toggled successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to toggle encryption", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to toggle encryption: ${e.message}"
                )
            }
        }
    }

    /**
     * Toggle local processing
     */
    fun toggleLocalProcessing() {
        viewModelScope.launch {
            try {
                val currentSettings = _settingsState.value.settings
                val newValue = !currentSettings.privacySettings.localProcessingOnly
                
                Logger.d("SettingsViewModel", "Toggling local processing to: $newValue")
                
                settingsRepository.toggleLocalProcessing(newValue)
                
                // Update local state
                val updatedSettings = currentSettings.copy(
                    privacySettings = currentSettings.privacySettings.copy(
                        localProcessingOnly = newValue
                    )
                )
                
                _settingsState.value = _settingsState.value.copy(
                    settings = updatedSettings
                )
                
                Logger.d("SettingsViewModel", "Local processing toggled successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to toggle local processing", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to toggle local processing: ${e.message}"
                )
            }
        }
    }

    /**
     * Toggle MCP
     */
    fun toggleMCP() {
        viewModelScope.launch {
            try {
                val currentSettings = _settingsState.value.settings
                val newValue = !currentSettings.privacySettings.mcpEnabled
                
                Logger.d("SettingsViewModel", "Toggling MCP to: $newValue")
                
                // Update local state (MCP setting would be saved in actual implementation)
                val updatedSettings = currentSettings.copy(
                    privacySettings = currentSettings.privacySettings.copy(
                        mcpEnabled = newValue
                    )
                )
                
                _settingsState.value = _settingsState.value.copy(
                    settings = updatedSettings
                )
                
                Logger.d("SettingsViewModel", "MCP toggled successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to toggle MCP", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to toggle MCP: ${e.message}"
                )
            }
        }
    }

    /**
     * Select memory path
     */
    fun selectMemoryPath() {
        viewModelScope.launch {
            try {
                Logger.d("SettingsViewModel", "Selecting memory path")
                
                // In a real implementation, this would open a file picker
                // For now, we'll use a default path
                val path = "/storage/emulated/0/Azimuth/Memory"
                
                settingsRepository.updateMemoryPath(path)
                
                Logger.d("SettingsViewModel", "Memory path selected: $path")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to select memory path", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to select memory path: ${e.message}"
                )
            }
        }
    }

    /**
     * Show privacy dialog
     */
    fun showPrivacyDialog() {
        _settingsState.value = _settingsState.value.copy(
            showPrivacyDialog = true
        )
    }

    /**
     * Hide privacy dialog
     */
    fun hidePrivacyDialog() {
        _settingsState.value = _settingsState.value.copy(
            showPrivacyDialog = false
        )
    }

    /**
     * Show model settings
     */
    fun showModelSettings() {
        _settingsState.value = _settingsState.value.copy(
            showModelSettings = true
        )
    }

    /**
     * Hide model settings
     */
    fun hideModelSettings() {
        _settingsState.value = _settingsState.value.copy(
            showModelSettings = false
        )
    }

    /**
     * Show voice settings
     */
    fun showVoiceSettings() {
        _settingsState.value = _settingsState.value.copy(
            showVoiceSettings = true
        )
    }

    /**
     * Hide voice settings
     */
    fun hideVoiceSettings() {
        _settingsState.value = _settingsState.value.copy(
            showVoiceSettings = false
        )
    }

    /**
     * Export settings
     */
    fun exportSettings() {
        viewModelScope.launch {
            try {
                Logger.d("SettingsViewModel", "Exporting settings")
                
                val exportedData = settingsRepository.exportSettings()
                
                Logger.d("SettingsViewModel", "Settings exported successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to export settings", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to export settings: ${e.message}"
                )
            }
        }
    }

    /**
     * Import settings
     */
    fun importSettings(data: String) {
        viewModelScope.launch {
            try {
                Logger.d("SettingsViewModel", "Importing settings")
                
                settingsRepository.importSettings(data)
                
                // Reload settings
                loadSettings()
                
                Logger.d("SettingsViewModel", "Settings imported successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to import settings", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to import settings: ${e.message}"
                )
            }
        }
    }

    /**
     * Reset settings
     */
    fun resetSettings() {
        viewModelScope.launch {
            try {
                Logger.d("SettingsViewModel", "Resetting settings")
                
                settingsRepository.resetSettings()
                
                // Reload settings
                loadSettings()
                
                Logger.d("SettingsViewModel", "Settings reset successfully")
                
            } catch (e: Exception) {
                Logger.e("SettingsViewModel", "Failed to reset settings", e)
                _settingsState.value = _settingsState.value.copy(
                    error = "Failed to reset settings: ${e.message}"
                )
            }
        }
    }

    /**
     * Clear error
     */
    fun clearError() {
        _settingsState.value = _settingsState.value.copy(error = null)
    }
}