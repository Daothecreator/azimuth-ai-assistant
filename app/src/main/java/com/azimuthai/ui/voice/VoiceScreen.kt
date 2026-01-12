package com.azimuthai.ui.voice

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.azimuthai.R
import com.azimuthai.backend.models.AppState
import com.azimuthai.backend.models.VoiceSettings
import com.azimuthai.ui.theme.AzimuthColors
import com.azimuthai.ui.theme.AzimuthTheme
import kotlinx.coroutines.flow.StateFlow

/**
 * Voice chat state management
 */
data class VoiceChatState(
    val isRecording: Boolean = false,
    val isProcessing: Boolean = false,
    val isPlaying: Boolean = false,
    val transcription: String = "",
    val aiResponse: String = "",
    val audioLevel: Float = 0f,
    val error: String? = null
)

/**
 * Voice chat screen for live voice conversation with AI
 */
@Composable
fun VoiceScreen(
    appState: AppState,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: VoiceViewModel = hiltViewModel()
) {
    val voiceState by viewModel.voiceState.collectAsState()
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top app bar
        VoiceTopAppBar(
            onNavigateBack = onNavigateBack,
            onSettingsClick = { /* TODO: Open voice settings */ }
        )
        
        // Main content
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when {
                appState.activeModel == null -> NoModelState()
                else -> VoiceChatContent(
                    voiceState = voiceState,
                    voiceSettings = appState.voiceSettings,
                    onStartRecording = { viewModel.startRecording() },
                    onStopRecording = { viewModel.stopRecording() },
                    onPlayResponse = { viewModel.playResponse() },
                    onClear = { viewModel.clearAll() }
                )
            }
        }
        
        // Voice control panel
        VoiceControlPanel(
            voiceState = voiceState,
            onToggleRecording = {
                if (voiceState.isRecording) {
                    viewModel.stopRecording()
                } else {
                    viewModel.startRecording()
                }
            }
        )
    }
}

@Composable
private fun VoiceTopAppBar(
    onNavigateBack: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = stringResource(R.string.voice_chat),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.tap_to_talk),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )
            }
        },
        actions = {
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.voice_settings)
                )
            }
        },
        modifier = modifier
    )
}

@Composable
private fun NoModelState(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = Icons.Default.ModelTraining,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Text(
            text = stringResource(R.string.no_model_for_voice),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        
        Text(
            text = stringResource(R.string.select_model_for_voice_chat),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun VoiceChatContent(
    voiceState: VoiceChatState,
    voiceSettings: VoiceSettings,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPlayResponse: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Audio level indicator
        AnimatedVisibility(visible = voiceState.isRecording) {
            AudioLevelIndicator(
                level = voiceState.audioLevel,
                modifier = Modifier.size(200.dp)
            )
        }
        
        // Transcription area
        TranscriptionArea(
            transcription = voiceState.transcription,
            isRecording = voiceState.isRecording,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
        )
        
        // AI response area
        AIResponseArea(
            response = voiceState.aiResponse,
            isProcessing = voiceState.isProcessing,
            onPlayResponse = onPlayResponse,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
        )
        
        // Action buttons
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = stringResource(R.string.clear)
                )
            }
        }
    }
}

@Composable
private fun AudioLevelIndicator(
    level: Float,
    modifier: Modifier = Modifier
) {
    val animatedLevel by animateFloatAsState(
        targetValue = level,
        animationSpec = tween(durationMillis = 100)
    )
    
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Outer circle
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        
        // Level indicator
        Box(
            modifier = Modifier
                .fillMaxSize(animatedLevel)
                .clip(CircleShape)
                .background(
                    when {
                        animatedLevel > 0.7f -> AzimuthColors.VoiceRecording
                        animatedLevel > 0.3f -> AzimuthColors.VoiceProcessing
                        else -> AzimuthColors.VoiceIdle
                    }
                )
        )
        
        // Center icon
        Icon(
            imageVector = Icons.Default.Mic,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(48.dp)
        )
    }
}

@Composable
private fun TranscriptionArea(
    transcription: String,
    isRecording: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                
                Text(
                    text = stringResource(R.string.your_speech),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                if (isRecording) {
                    Spacer(modifier = Modifier.weight(1f))
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (transcription.isEmpty() && !isRecording) {
                Text(
                    text = stringResource(R.string.no_speech_yet),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            } else if (transcription.isEmpty() && isRecording) {
                Text(
                    text = stringResource(R.string.listening),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = transcription,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun AIResponseArea(
    response: String,
    isProcessing: Boolean,
    onPlayResponse: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Android,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                Text(
                    text = stringResource(R.string.ai_response),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                if (isProcessing) {
                    Spacer(modifier = Modifier.weight(1f))
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                } else if (response.isNotEmpty()) {
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(
                        onClick = onPlayResponse,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VolumeUp,
                            contentDescription = stringResource(R.string.play_response),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            if (response.isEmpty() && !isProcessing) {
                Text(
                    text = stringResource(R.string.no_response_yet),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            } else if (response.isEmpty() && isProcessing) {
                Text(
                    text = stringResource(R.string.thinking),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                Text(
                    text = response,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun VoiceControlPanel(
    voiceState: VoiceChatState,
    onToggleRecording: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Main voice button
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(
                        if (voiceState.isRecording) {
                            AzimuthColors.VoiceRecording
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                    .clickable(
                        enabled = !voiceState.isProcessing,
                        onClick = onToggleRecording
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (voiceState.isProcessing) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(
                        imageVector = if (voiceState.isRecording) {
                            Icons.Default.Stop
                        } else {
                            Icons.Default.Mic
                        },
                        contentDescription = if (voiceState.isRecording) {
                            stringResource(R.string.stop_recording)
                        } else {
                            stringResource(R.string.start_recording)
                        },
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            // Status text
            Text(
                text = when {
                    voiceState.isProcessing -> stringResource(R.string.processing_audio)
                    voiceState.isRecording -> stringResource(R.string.recording_tap_to_stop)
                    else -> stringResource(R.string.tap_to_start_talking)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Preview
@Preview(showBackground = true)
@Composable
fun VoiceScreenPreview() {
    AzimuthTheme {
        VoiceScreen(
            appState = AppState(
                activeModel = AIModel(
                    id = "llama-2-7b",
                    name = "Llama 2 7B",
                    description = "Meta's Llama 2 model",
                    version = "2.0",
                    type = ModelType.LLAMA,
                    size = 3800000000L,
                    path = "/models/llama-2-7b.gguf",
                    isDownloaded = true,
                    capabilities = listOf(ModelCapability.VOICE_PROCESSING)
                )
            ),
            onNavigateBack = {}
        )
    }
}