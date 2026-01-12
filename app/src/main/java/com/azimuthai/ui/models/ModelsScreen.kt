package com.azimuthai.ui.models

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.azimuthai.R
import com.azimuthai.backend.models.AIModel
import com.azimuthai.backend.models.ModelCapability
import com.azimuthai.backend.models.ModelType
import com.azimuthai.backend.models.AppState
import com.azimuthai.ui.theme.AzimuthColors
import com.azimuthai.ui.theme.AzimuthTheme

/**
 * Models management screen
 * Allows users to view, select, and manage AI models
 */
@Composable
fun ModelsScreen(
    appState: AppState,
    selectedModelId: String = "",
    onNavigateBack: () -> Unit,
    onModelSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showModelDetails by remember { mutableStateOf<AIModel?>(null) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top app bar
        ModelsTopAppBar(
            onNavigateBack = onNavigateBack,
            onAddModel = { /* TODO: Implement add model */ }
        )
        
        // Content
        if (appState.availableModels.isEmpty()) {
            EmptyModelsState()
        } else {
            ModelsList(
                models = appState.availableModels,
                activeModel = appState.activeModel,
                onModelClick = { model ->
                    showModelDetails = model
                },
                onModelSelect = onModelSelected
            )
        }
    }
    
    // Model details dialog
    showModelDetails?.let { model ->
        ModelDetailsDialog(
            model = model,
            onDismiss = { showModelDetails = null },
            onSelect = {
                onModelSelected(model.id)
                showModelDetails = null
            }
        )
    }
}

@Composable
private fun ModelsTopAppBar(
    onNavigateBack: () -> Unit,
    onAddModel: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.ai_models),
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
        actions = {
            IconButton(onClick = onAddModel) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_model)
                )
            }
        },
        modifier = modifier
    )
}

@Composable
private fun EmptyModelsState(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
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
                text = stringResource(R.string.no_models_found),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            
            Text(
                text = stringResource(R.string.download_or_import_models),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Button(
                onClick = { /* TODO: Open model download */ }
            ) {
                Text(text = stringResource(R.string.download_models))
            }
        }
    }
}

@Composable
private fun ModelsList(
    models: List<AIModel>,
    activeModel: AIModel?,
    onModelClick: (AIModel) -> Unit,
    onModelSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active model section
        activeModel?.let { model ->
            item {
                Text(
                    text = stringResource(R.string.active_model),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                ActiveModelCard(
                    model = model,
                    onClick = { onModelClick(model) }
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = stringResource(R.string.available_models),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        // Available models
        items(models) { model ->
            ModelCard(
                model = model,
                isActive = model.id == activeModel?.id,
                onClick = { onModelClick(model) },
                onSelect = { onModelSelect(model.id) }
            )
        }
    }
}

@Composable
private fun ActiveModelCard(
    model: AIModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            width = 2.dp,
            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = AzimuthColors.PrivacyEnabled,
                modifier = Modifier.size(24.dp)
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = model.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold
                )
                
                Text(
                    text = "${model.size / (1024 * 1024)} MB • ${model.capabilities.size} capabilities",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = stringResource(R.string.view_details)
            )
        }
    }
}

@Composable
private fun ModelCard(
    model: AIModel,
    isActive: Boolean,
    onClick: () -> Unit,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Model icon based on type
            ModelTypeIcon(model.type)
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = model.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Text(
                    text = model.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Capabilities
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    model.capabilities.take(3).forEach { capability ->
                        ModelCapabilityChip(capability = capability)
                    }
                    if (model.capabilities.size > 3) {
                        Text(
                            text = "+${model.capabilities.size - 3}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Model info
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${model.size / (1024 * 1024)} MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Text(
                        text = "•",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    
                    Text(
                        text = model.version,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            // Action buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isActive) {
                    Button(
                        onClick = onSelect,
                        modifier = Modifier.sizeIn(minWidth = 80.dp, minHeight = 32.dp)
                    ) {
                        Text(text = stringResource(R.string.select))
                    }
                } else {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = stringResource(R.string.active),
                        tint = AzimuthColors.PrivacyEnabled
                    )
                }
            }
        }
    }
}

@Composable
private fun ModelTypeIcon(
    type: ModelType,
    modifier: Modifier = Modifier
) {
    val icon = when (type) {
        ModelType.LLAMA -> Icons.Default.ModelTraining
        ModelType.GPT -> Icons.Default.AutoAwesome
        ModelType.CUSTOM -> Icons.Default.Build
        ModelType.FINE_TUNED -> Icons.Default.Tune
    }
    
    Icon(
        imageVector = icon,
        contentDescription = type.name,
        tint = MaterialTheme.colorScheme.primary,
        modifier = modifier.size(24.dp)
    )
}

@Composable
private fun ModelCapabilityChip(
    capability: ModelCapability,
    modifier: Modifier = Modifier
) {
    val label = when (capability) {
        ModelCapability.TEXT_GENERATION -> "Text"
        ModelCapability.CODE_GENERATION -> "Code"
        ModelCapability.IMAGE_GENERATION -> "Image"
        ModelCapability.VOICE_PROCESSING -> "Voice"
        ModelCapability.WEB_SEARCH -> "Web"
        ModelCapability.MEMORY_MANAGEMENT -> "Memory"
        ModelCapability.FUNCTION_CALLING -> "Tools"
        ModelCapability.MULTILINGUAL -> "Multi"
    }
    
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ModelDetailsDialog(
    model: AIModel,
    onDismiss: () -> Unit,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = model.name,
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = model.description,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Divider()
                
                // Model details
                DetailRow(
                    label = stringResource(R.string.type),
                    value = model.type.name
                )
                
                DetailRow(
                    label = stringResource(R.string.version),
                    value = model.version
                )
                
                DetailRow(
                    label = stringResource(R.string.size),
                    value = "${model.size / (1024 * 1024)} MB"
                )
                
                DetailRow(
                    label = stringResource(R.string.path),
                    value = model.path
                )
                
                Divider()
                
                // Capabilities
                Text(
                    text = stringResource(R.string.capabilities),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    model.capabilities.forEach { capability ->
                        Text(
                            text = "• ${capability.name}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onSelect) {
                Text(text = stringResource(R.string.select_model))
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
private fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

// Preview
@Preview(showBackground = true)
@Composable
fun ModelsScreenPreview() {
    AzimuthTheme {
        ModelsScreen(
            appState = com.azimuthai.backend.models.AppState(
                availableModels = listOf(
                    AIModel(
                        id = "llama-2-7b",
                        name = "Llama 2 7B",
                        description = "Meta's Llama 2 7B model for general purpose AI tasks",
                        version = "2.0",
                        type = ModelType.LLAMA,
                        size = 3_800_000_000L,
                        path = "/models/llama-2-7b.gguf",
                        isDownloaded = true,
                        capabilities = listOf(
                            ModelCapability.TEXT_GENERATION,
                            ModelCapability.CODE_GENERATION,
                            ModelCapability.MEMORY_MANAGEMENT
                        )
                    ),
                    AIModel(
                        id = "codellama-7b",
                        name = "CodeLlama 7B",
                        description = "Specialized model for code generation and programming tasks",
                        version = "1.0",
                        type = ModelType.LLAMA,
                        size = 3_800_000_000L,
                        path = "/models/codellama-7b.gguf",
                        isDownloaded = true,
                        capabilities = listOf(
                            ModelCapability.CODE_GENERATION,
                            ModelCapability.TEXT_GENERATION,
                            ModelCapability.MEMORY_MANAGEMENT
                        )
                    )
                )
            ),
            onNavigateBack = {},
            onModelSelected = {}
        )
    }
}