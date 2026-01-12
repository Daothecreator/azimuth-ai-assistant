package com.azimuthai.ui.voice

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.azimuthai.AzimuthApplication
import com.azimuthai.backend.services.AIModelService
import com.azimuthai.utils.Logger
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject

/**
 * Voice ViewModel for managing voice chat functionality
 */
@HiltViewModel
class VoiceViewModel @Inject constructor(
    private val aiModelService: AIModelService
) : ViewModel() {

    private val _voiceState = MutableStateFlow(VoiceChatState())
    val voiceState: StateFlow<VoiceChatState> = _voiceState.asStateFlow()

    private var audioRecord: AudioRecord? = null
    private var isRecording = false
    private val sampleRate = 16000
    private val bufferSize = AudioRecord.getMinBufferSize(
        sampleRate,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )

    init {
        Logger.d("VoiceViewModel", "Initializing VoiceViewModel")
    }

    /**
     * Start recording audio
     */
    fun startRecording() {
        viewModelScope.launch {
            try {
                Logger.d("VoiceViewModel", "Starting audio recording")
                
                val context = AzimuthApplication.appContext
                
                // Check permission
                if (ActivityCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    _voiceState.value = _voiceState.value.copy(
                        error = "Record audio permission not granted"
                    )
                    return@launch
                }

                // Initialize AudioRecord
                audioRecord = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize
                )

                audioRecord?.let { recorder ->
                    if (recorder.state == AudioRecord.STATE_INITIALIZED) {
                        isRecording = true
                        _voiceState.value = _voiceState.value.copy(
                            isRecording = true,
                            error = null
                        )

                        recorder.startRecording()
                        
                        // Start recording thread
                        Thread {
                            recordAudio(recorder)
                        }.start()
                        
                        Logger.d("VoiceViewModel", "Audio recording started")
                    } else {
                        _voiceState.value = _voiceState.value.copy(
                            error = "Failed to initialize audio recorder"
                        )
                    }
                }
                
            } catch (e: Exception) {
                Logger.e("VoiceViewModel", "Failed to start recording", e)
                _voiceState.value = _voiceState.value.copy(
                    error = "Failed to start recording: ${e.message}"
                )
            }
        }
    }

    /**
     * Stop recording audio
     */
    fun stopRecording() {
        viewModelScope.launch {
            try {
                Logger.d("VoiceViewModel", "Stopping audio recording")
                
                isRecording = false
                audioRecord?.let { recorder ->
                    if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                        recorder.stop()
                    }
                    recorder.release()
                }
                audioRecord = null
                
                _voiceState.value = _voiceState.value.copy(
                    isRecording = false,
                    isProcessing = true
                )
                
                // Process the recorded audio
                processRecordedAudio()
                
                Logger.d("VoiceViewModel", "Audio recording stopped")
                
            } catch (e: Exception) {
                Logger.e("VoiceViewModel", "Failed to stop recording", e)
                _voiceState.value = _voiceState.value.copy(
                    error = "Failed to stop recording: ${e.message}"
                )
            }
        }
    }

    /**
     * Process recorded audio - convert to text and get AI response
     */
    private suspend fun processRecordedAudio() {
        try {
            Logger.d("VoiceViewModel", "Processing recorded audio")
            
            // For now, we'll simulate the transcription and AI response
            // In a real implementation, this would:
            // 1. Convert audio to text using speech-to-text
            // 2. Send text to AI model
            // 3. Convert AI response to speech
            
            val simulatedTranscription = "This is a simulated transcription of your speech."
            
            _voiceState.value = _voiceState.value.copy(
                transcription = simulatedTranscription,
                isProcessing = false
            )
            
            // Get AI response
            getAIResponse(simulatedTranscription)
            
        } catch (e: Exception) {
            Logger.e("VoiceViewModel", "Failed to process audio", e)
            _voiceState.value = _voiceState.value.copy(
                error = "Failed to process audio: ${e.message}",
                isProcessing = false
            )
        }
    }

    /**
     * Get AI response for transcribed text
     */
    private suspend fun getAIResponse(text: String) {
        try {
            Logger.d("VoiceViewModel", "Getting AI response for: $text")
            
            // Check if AI model is loaded
            if (aiModelService.getActiveModel() == null) {
                _voiceState.value = _voiceState.value.copy(
                    error = "No AI model is loaded"
                )
                return
            }
            
            // Prepare conversation
            val messages = listOf(
                mapOf(
                    "role" to "user",
                    "content" to text
                )
            )
            
            // Get AI response
            val response = aiModelService.createChatCompletion(
                messages = messages,
                maxTokens = 1024,
                temperature = 0.7f,
                topP = 0.9f
            )
            
            _voiceState.value = _voiceState.value.copy(
                aiResponse = response
            )
            
            Logger.d("VoiceViewModel", "AI response received")
            
        } catch (e: Exception) {
            Logger.e("VoiceViewModel", "Failed to get AI response", e)
            _voiceState.value = _voiceState.value.copy(
                error = "Failed to get AI response: ${e.message}"
            )
        }
    }

    /**
     * Play AI response as speech
     */
    fun playResponse() {
        viewModelScope.launch {
            try {
                Logger.d("VoiceViewModel", "Playing AI response")
                
                if (_voiceState.value.aiResponse.isEmpty()) {
                    _voiceState.value = _voiceState.value.copy(
                        error = "No AI response to play"
                    )
                    return@launch
                }
                
                _voiceState.value = _voiceState.value.copy(
                    isPlaying = true
                )
                
                // Simulate text-to-speech playback
                // In a real implementation, this would convert text to speech
                Thread {
                    Thread.sleep(3000) // Simulate playback duration
                    _voiceState.value = _voiceState.value.copy(
                        isPlaying = false
                    )
                }.start()
                
                Logger.d("VoiceViewModel", "AI response playback started")
                
            } catch (e: Exception) {
                Logger.e("VoiceViewModel", "Failed to play response", e)
                _voiceState.value = _voiceState.value.copy(
                    error = "Failed to play response: ${e.message}",
                    isPlaying = false
                )
            }
        }
    }

    /**
     * Clear all voice chat data
     */
    fun clearAll() {
        viewModelScope.launch {
            try {
                Logger.d("VoiceViewModel", "Clearing voice chat data")
                
                _voiceState.value = VoiceChatState()
                
                Logger.d("VoiceViewModel", "Voice chat data cleared")
                
            } catch (e: Exception) {
                Logger.e("VoiceViewModel", "Failed to clear data", e)
                _voiceState.value = _voiceState.value.copy(
                    error = "Failed to clear data: ${e.message}"
                )
            }
        }
    }

    /**
     * Record audio from microphone
     */
    private fun recordAudio(recorder: AudioRecord) {
        try {
            val buffer = ByteArray(bufferSize)
            val audioData = ByteArrayOutputStream()
            
            while (isRecording) {
                val bytesRead = recorder.read(buffer, 0, buffer.size)
                if (bytesRead > 0) {
                    audioData.write(buffer, 0, bytesRead)
                    
                    // Calculate audio level for visualization
                    val level = calculateAudioLevel(buffer, bytesRead)
                    _voiceState.value = _voiceState.value.copy(
                        audioLevel = level
                    )
                }
            }
            
            // Store recorded audio for processing
            // In a real implementation, you would process this audio data
            
        } catch (e: Exception) {
            Logger.e("VoiceViewModel", "Error during audio recording", e)
        }
    }

    /**
     * Calculate audio level for visualization
     */
    private fun calculateAudioLevel(buffer: ByteArray, bytesRead: Int): Float {
        var sum = 0.0
        var i = 0
        
        while (i < bytesRead - 1) {
            val sample = ByteBuffer.wrap(buffer, i, 2)
                .order(ByteOrder.LITTLE_ENDIAN)
                .short
            sum += (sample * sample).toDouble()
            i += 2
        }
        
        val rms = Math.sqrt(sum / (bytesRead / 2))
        return (rms / 32768.0).toFloat().coerceIn(0f, 1f)
    }

    /**
     * Clear error state
     */
    fun clearError() {
        _voiceState.value = _voiceState.value.copy(error = null)
    }

    override fun onCleared() {
        super.onCleared()
        
        // Clean up resources
        if (isRecording) {
            stopRecording()
        }
        
        audioRecord?.release()
        audioRecord = null
        
        Logger.d("VoiceViewModel", "VoiceViewModel cleared")
    }
}