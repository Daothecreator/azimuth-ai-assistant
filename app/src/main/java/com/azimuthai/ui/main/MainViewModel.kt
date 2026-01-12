package com.azimuthai.ui.main

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azimuthai.backend.models.AppState
import com.azimuthai.backend.repositories.AuthRepository
import com.azimuthai.backend.repositories.SettingsRepository
import com.azimuthai.backend.services.AIModelService
import com.azimuthai.backend.services.SecurityService
import com.azimuthai.utils.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Main ViewModel for the Azimuth AI application
 * Manages global app state, initialization, and core functionality
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
    private val aiModelService: AIModelService,
    private val securityService: SecurityService
) : ViewModel() {

    private val _isLoading = mutableStateOf(true)
    val isLoading: State<Boolean> = _isLoading

    private val _appState = MutableStateFlow(AppState())
    val appState: StateFlow<AppState> = _appState.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        Logger.d("MainViewModel", "Initializing MainViewModel")
        initializeApp()
    }

    private fun initializeApp() {
        viewModelScope.launch {
            try {
                // Initialize security first
                initializeSecurity()
                
                // Load user settings
                loadUserSettings()
                
                // Initialize AI models
                initializeAIModels()
                
                // Check authentication
                checkAuthentication()
                
                // Update app state
                updateAppState { it.copy(isInitialized = true) }
                
                Logger.d("MainViewModel", "App initialization completed")
                
            } catch (e: Exception) {
                Logger.e("MainViewModel", "Failed to initialize app", e)
                _errorMessage.value = "Failed to initialize application: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun initializeSecurity() {
        Logger.d("MainViewModel", "Initializing security")
        securityService.initialize()
        
        // Set up privacy protection
        securityService.enablePrivacyProtection()
        
        // Disable monitoring and tracking
        securityService.disableThirdPartyMonitoring()
        
        Logger.d("MainViewModel", "Security initialized")
    }

    private suspend fun loadUserSettings() {
        Logger.d("MainViewModel", "Loading user settings")
        
        val settings = settingsRepository.getSettings()
        updateAppState { 
            it.copy(
                settings = settings,
                theme = settings.theme,
                language = settings.language
            )
        }
        
        Logger.d("MainViewModel", "User settings loaded")
    }

    private suspend fun initializeAIModels() {
        Logger.d("MainViewModel", "Initializing AI models")
        
        try {
            // Initialize model service
            aiModelService.initialize()
            
            // Load available models
            val models = aiModelService.getAvailableModels()
            updateAppState { it.copy(availableModels = models) }
            
            // Load active model if exists
            val activeModel = aiModelService.getActiveModel()
            if (activeModel != null) {
                updateAppState { it.copy(activeModel = activeModel) }
            }
            
            Logger.d("MainViewModel", "AI models initialized")
            
        } catch (e: Exception) {
            Logger.e("MainViewModel", "Failed to initialize AI models", e)
            _errorMessage.value = "AI model initialization failed: ${e.message}"
        }
    }

    private suspend fun checkAuthentication() {
        Logger.d("MainViewModel", "Checking authentication")
        
        val isAuthenticated = authRepository.isAuthenticated()
        updateAppState { it.copy(isAuthenticated = isAuthenticated) }
        
        Logger.d("MainViewModel", "Authentication checked: $isAuthenticated")
    }

    private fun updateAppState(update: (AppState) -> AppState) {
        _appState.value = update(_appState.value)
    }

    // Activity lifecycle callbacks
    fun onActivityStart() {
        Logger.d("MainViewModel", "Activity started")
        viewModelScope.launch {
            // Resume AI services if needed
            if (_appState.value.activeModel != null) {
                aiModelService.resumeModel()
            }
        }
    }

    fun onActivityResume() {
        Logger.d("MainViewModel", "Activity resumed")
        // Security check on resume
        securityService.performSecurityCheck()
    }

    fun onActivityPause() {
        Logger.d("MainViewModel", "Activity paused")
        // Pause non-essential services
        aiModelService.pauseModel()
    }

    fun onActivityStop() {
        Logger.d("MainViewModel", "Activity stopped")
        // Save current state
        viewModelScope.launch {
            settingsRepository.saveSettings(_appState.value.settings)
        }
    }

    fun onActivityDestroy() {
        Logger.d("MainViewModel", "Activity destroyed")
        // Cleanup resources
        aiModelService.cleanup()
    }

    // Public methods for UI interaction
    fun setActiveModel(modelId: String) {
        viewModelScope.launch {
            try {
                val model = aiModelService.loadModel(modelId)
                updateAppState { it.copy(activeModel = model) }
                Logger.d("MainViewModel", "Active model set: $modelId")
            } catch (e: Exception) {
                Logger.e("MainViewModel", "Failed to set active model", e)
                _errorMessage.value = "Failed to load model: ${e.message}"
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun updateTheme(theme: String) {
        updateAppState { it.copy(theme = theme) }
        viewModelScope.launch {
            settingsRepository.updateTheme(theme)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authRepository.signOut()
            updateAppState { it.copy(isAuthenticated = false) }
        }
    }
}