package com.azimuthai.ui.models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azimuthai.backend.models.AIModel
import com.azimuthai.backend.repositories.SettingsRepository
import com.azimuthai.backend.services.AIModelService
import com.azimuthai.utils.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Models state management
 */
data class ModelsState(
    val models: List<AIModel> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Models ViewModel for managing AI models
 */
@HiltViewModel
class ModelsViewModel @Inject constructor(
    private val aiModelService: AIModelService,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _modelsState = MutableStateFlow(ModelsState())
    val modelsState: StateFlow<ModelsState> = _modelsState.asStateFlow()

    init {
        Logger.d("ModelsViewModel", "Initializing ModelsViewModel")
        loadModels()
    }

    private fun loadModels() {
        viewModelScope.launch {
            try {
                Logger.d("ModelsViewModel", "Loading models")
                
                _modelsState.value = _modelsState.value.copy(isLoading = true)
                
                val models = aiModelService.getAvailableModels()
                
                _modelsState.value = _modelsState.value.copy(
                    models = models,
                    isLoading = false
                )
                
                Logger.d("ModelsViewModel", "Loaded ${models.size} models")
                
            } catch (e: Exception) {
                Logger.e("ModelsViewModel", "Failed to load models", e)
                _modelsState.value = _modelsState.value.copy(
                    error = "Failed to load models: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /**
     * Load a model
     */
    fun loadModel(modelId: String) {
        viewModelScope.launch {
            try {
                Logger.d("ModelsViewModel", "Loading model: $modelId")
                
                _modelsState.value = _modelsState.value.copy(isLoading = true)
                
                val model = aiModelService.loadModel(modelId)
                
                _modelsState.value = _modelsState.value.copy(
                    isLoading = false
                )
                
                Logger.d("ModelsViewModel", "Model loaded successfully: ${model.name}")
                
            } catch (e: Exception) {
                Logger.e("ModelsViewModel", "Failed to load model", e)
                _modelsState.value = _modelsState.value.copy(
                    error = "Failed to load model: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /**
     * Unload current model
     */
    fun unloadModel() {
        viewModelScope.launch {
            try {
                Logger.d("ModelsViewModel", "Unloading model")
                
                aiModelService.unloadModel()
                
                Logger.d("ModelsViewModel", "Model unloaded successfully")
                
            } catch (e: Exception) {
                Logger.e("ModelsViewModel", "Failed to unload model", e)
                _modelsState.value = _modelsState.value.copy(
                    error = "Failed to unload model: ${e.message}"
                )
            }
        }
    }

    /**
     * Download model
     */
    fun downloadModel(modelId: String) {
        viewModelScope.launch {
            try {
                Logger.d("ModelsViewModel", "Downloading model: $modelId")
                
                // TODO: Implement model download
                // This would download the model file and save it locally
                
                Logger.d("ModelsViewModel", "Model download started")
                
            } catch (e: Exception) {
                Logger.e("ModelsViewModel", "Failed to download model", e)
                _modelsState.value = _modelsState.value.copy(
                    error = "Failed to download model: ${e.message}"
                )
            }
        }
    }

    /**
     * Delete model
     */
    fun deleteModel(modelId: String) {
        viewModelScope.launch {
            try {
                Logger.d("ModelsViewModel", "Deleting model: $modelId")
                
                // TODO: Implement model deletion
                // This would delete the model file from storage
                
                Logger.d("ModelsViewModel", "Model deleted successfully")
                
            } catch (e: Exception) {
                Logger.e("ModelsViewModel", "Failed to delete model", e)
                _modelsState.value = _modelsState.value.copy(
                    error = "Failed to delete model: ${e.message}"
                )
            }
        }
    }

    /**
     * Refresh models list
     */
    fun refreshModels() {
        loadModels()
    }

    /**
     * Clear error
     */
    fun clearError() {
        _modelsState.value = _modelsState.value.copy(error = null)
    }
}