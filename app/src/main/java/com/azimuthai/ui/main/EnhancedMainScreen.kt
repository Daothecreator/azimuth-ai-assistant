package com.azimuthai.ui.main

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.azimuthai.R
import com.azimuthai.backend.models.AppState
import com.azimuthai.backend.models.AIModel
import com.azimuthai.backend.models.ModelCapability
import com.azimuthai.backend.models.ModelType
import com.azimuthai.backend.services.LanguageSupport
import com.azimuthai.ui.components.EnhancedCard
import com.azimuthai.ui.components.EnhancedEmptyState
import com.azimuthai.ui.components.EnhancedFloatingActionButton
import com.azimuthai.ui.components.EnhancedTopAppBar
import com.azimuthai.ui.theme.AzimuthColors
import com.azimuthai.ui.theme.AzimuthTheme
import com.azimuthai.ui.theme.EnhancedTheme
import com.azimuthai.utils.Logger

/**
 * Enhanced Main Screen with improved design and animations
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun EnhancedMainScreen(
    appState: AppState,
    onNavigateToChat: () -> Unit,
    onNavigateToModels: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    var showLanguageSelector by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Enhanced top app bar
        EnhancedTopAppBar(
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Android,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            actions = {
                // Language selector
                IconButton(onClick = { showLanguageSelector = !showLanguageSelector }) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = stringResource(R.string.language)
                    )
                }
                
                // Privacy indicator
                PrivacyIndicator(appState = appState)
                
                IconButton(onClick = onNavigateToSettings) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.settings)
                    )
                }
            }
        )
        
        // Language selector dropdown
        AnimatedVisibility(
            visible = showLanguageSelector,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            LanguageQuickSelector(
                currentLanguage = LanguageSupport.getCurrentLanguage(),
                onLanguageSelected = { language ->
                    LanguageSupport.switchLanguage(language.code)
                    showLanguageSelector = false
                },
                onDismiss = { showLanguageSelector = false }
            )
        }
        
        // Enhanced tab selector
        EnhancedMainTabSelector(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it }
        )
        
        // Enhanced content based on selected tab
        when (selectedTab) {
            0 -> EnhancedDashboardContent(
                appState = appState,
                onNavigateToChat = onNavigateToChat,
                onNavigateToModels = onNavigateToModels,
                onNavigateToVoice = onNavigateToVoice,
                onNavigateToTools = onNavigateToTools
            )
            1 -> EnhancedChatQuickAccess(
                appState = appState,
                onNavigateToChat = onNavigateToChat
            )
            2 -> EnhancedModelsQuickAccess(
                appState = appState,
                onNavigateToModels = onNavigateToModels
            )
            3 -> EnhancedVoiceQuickAccess(
                appState = appState,
                onNavigateToVoice = onNavigateToVoice
            )
        }
    }
}

/**
 * Enhanced tab selector with animations
 */
@Composable
private fun EnhancedMainTabSelector(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        stringResource(R.string.dashboard) to Icons.Default.Dashboard,
        stringResource(R.string.chat) to Icons.Default.Chat,
        stringResource(R.string.models) to Icons.Default.ModelTraining,
        stringResource(R.string.voice) to Icons.Default.Mic
    )
    
    ScrollableTabRow(
        selectedTabIndex = selectedTab,
        edgePadding = 16.dp,
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        indicator = { tabPositions ->
            TabRowDefaults.Indicator(
                Modifier
                    .tabIndicatorOffset(tabPositions[selectedTab])
                    .height(3.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }
    ) {
        tabs.forEachIndexed { index, (title, icon) ->
            Tab(
                selected = selectedTab == index,
                onClick = { onTabSelected(index) },
                text = { Text(text = title) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = title
                    )
                },
                selectedContentColor = MaterialTheme.colorScheme.primary,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Enhanced dashboard content
 */
@Composable
private fun EnhancedDashboardContent(
    appState: AppState,
    onNavigateToChat: () -> Unit,
    onNavigateToModels: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onNavigateToTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome section with animation
        item {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically()
            ) {
                EnhancedWelcomeSection(appState = appState)
            }
        }
        
        // Quick actions grid
        item {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 2 }
            ) {
                EnhancedQuickActionsSection(
                    onNavigateToChat = onNavigateToChat,
                    onNavigateToModels = onNavigateToModels,
                    onNavigateToVoice = onNavigateToVoice,
                    onNavigateToTools = onNavigateToTools
                )
            }
        }
        
        // Active model info
        item {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 3 }
            ) {
                EnhancedActiveModelSection(appState = appState)
            }
        }
        
        // Recent activity
        item {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 4 }
            ) {
                EnhancedRecentActivitySection()
            }
        }
        
        // Enhanced privacy status
        item {
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 5 }
            ) {
                EnhancedPrivacyStatusSection(appState = appState)
            }
        }
    }
}

/**
 * Enhanced welcome section with gradient background
 */
@Composable
private fun EnhancedWelcomeSection(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    EnhancedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        backgroundColor = MaterialTheme.colorScheme.primaryContainer
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                )
                .padding(24.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Welcome text based on language
                val welcomeText = when (LanguageSupport.getCurrentLanguage()) {
                    LanguageSupport.Language.RUSSIAN -> stringResource(R.string.welcome_back)
                    else -> stringResource(R.string.welcome_back)
                }
                
                Text(
                    text = welcomeText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                
                val readyText = when (LanguageSupport.getCurrentLanguage()) {
                    LanguageSupport.Language.RUSSIAN -> "Azimuth AI готов помочь вам"
                    else -> stringResource(R.string.azimuth_ready)
                }
                
                Text(
                    text = readyText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
                
                // Model status with animation
                AnimatedVisibility(visible = appState.activeModel != null) {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.3f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = AzimuthColors.PrivacyEnabled
                            )
                            Text(
                                text = "${appState.activeModel?.name ?: "No model"} активна",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Enhanced quick actions with grid layout
 */
@Composable
private fun EnhancedQuickActionsSection(
    onNavigateToChat: () -> Unit,
    onNavigateToModels: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onNavigateToTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.quick_actions),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        
        // First row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EnhancedQuickActionCard(
                title = stringResource(R.string.chat),
                icon = Icons.Default.Chat,
                onClick = onNavigateToChat,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.primary
            )
            
            EnhancedQuickActionCard(
                title = stringResource(R.string.voice),
                icon = Icons.Default.Mic,
                onClick = onNavigateToVoice,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.secondary
            )
        }
        
        // Second row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EnhancedQuickActionCard(
                title = stringResource(R.string.models),
                icon = Icons.Default.ModelTraining,
                onClick = onNavigateToModels,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.tertiary
            )
            
            EnhancedQuickActionCard(
                title = stringResource(R.string.tools),
                icon = Icons.Default.Build,
                onClick = onNavigateToTools,
                modifier = Modifier.weight(1f),
                color = MaterialTheme.colorScheme.primaryContainer
            )
        }
    }
}

/**
 * Enhanced quick action card with animations
 */
@Composable
private fun EnhancedQuickActionCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = EnhancedTheme.LocalAnimationSpecs.current.defaultSpring
    )
    
    val animatedElevation by animateDpAsState(
        targetValue = if (isPressed) 8.dp else 4.dp,
        animationSpec = EnhancedTheme.LocalAnimationSpecs.current.defaultTween
    )
    
    EnhancedCard(
        modifier = modifier
            .scale(animatedScale)
            .clickable(
                onClick = onClick,
                interactionSource = interactionSource,
                indication = LocalIndication.current
            ),
        shape = MaterialTheme.shapes.large,
        backgroundColor = color,
        elevation = animatedElevation
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.surface,
                modifier = Modifier.size(32.dp)
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.surface
            )
        }
    }
}

/**
 * Enhanced active model section
 */
@Composable
private fun EnhancedActiveModelSection(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    EnhancedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(R.string.active_model),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            if (appState.activeModel != null) {
                EnhancedModelInfoCard(model = appState.activeModel)
            } else {
                EnhancedEmptyState(
                    title = stringResource(R.string.no_model_selected),
                    description = "Выберите модель для начала работы с ИИ",
                    icon = Icons.Default.ModelTraining
                )
            }
        }
    }
}

/**
 * Enhanced model info card
 */
@Composable
private fun EnhancedModelInfoCard(
    model: AIModel,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Model type icon
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = when (model.type) {
                        ModelType.LLAMA -> Icons.Default.ModelTraining
                        ModelType.GPT -> Icons.Default.AutoAwesome
                        ModelType.CUSTOM -> Icons.Default.Build
                        ModelType.FINE_TUNED -> Icons.Default.Tune
                    },
                    contentDescription = null,
                    modifier = Modifier
                        .size(48.dp)
                        .padding(12.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            
            // Model info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = model.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Text(
                    text = "${model.size / (1024 * 1024)} МБ • ${model.capabilities.size} возможностей",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // Capabilities
                Row(
                    modifier = Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    model.capabilities.take(3).forEach { capability ->
                        EnhancedCapabilityChip(capability = capability)
                    }
                    if (model.capabilities.size > 3) {
                        Text(
                            text = "+${model.capabilities.size - 3}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            
            // Status indicator
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = stringResource(R.string.active),
                tint = AzimuthColors.PrivacyEnabled
            )
        }
    }
}

/**
 * Enhanced capability chip
 */
@Composable
private fun EnhancedCapabilityChip(
    capability: ModelCapability,
    modifier: Modifier = Modifier
) {
    val label = when (capability) {
        ModelCapability.TEXT_GENERATION -> "Текст"
        ModelCapability.CODE_GENERATION -> "Код"
        ModelCapability.IMAGE_GENERATION -> "Изображения"
        ModelCapability.VOICE_PROCESSING -> "Голос"
        ModelCapability.WEB_SEARCH -> "Поиск"
        ModelCapability.MEMORY_MANAGEMENT -> "Память"
        ModelCapability.FUNCTION_CALLING -> "Функции"
        ModelCapability.MULTILINGUAL -> "Мульти"
    }
    
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

/**
 * Enhanced recent activity section
 */
@Composable
private fun EnhancedRecentActivitySection(
    modifier: Modifier = Modifier
) {
    EnhancedCard(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(R.string.recent_activity),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            
            EnhancedEmptyState(
                title = stringResource(R.string.no_recent_activity),
                description = "Ваша недавняя активность появится здесь",
                icon = Icons.Default.History
            )
        }
    }
}

/**
 * Enhanced privacy status section
 */
@Composable
private fun EnhancedPrivacyStatusSection(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (appState.privacySettings.encryptionEnabled) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.errorContainer
    }
    
    EnhancedCard(
        modifier = modifier.fillMaxWidth(),
        backgroundColor = backgroundColor,
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = if (appState.privacySettings.encryptionEnabled) {
                    Icons.Default.Security
                } else {
                    Icons.Default.Warning
                },
                contentDescription = null,
                tint = if (appState.privacySettings.encryptionEnabled) {
                    AzimuthColors.PrivacyEnabled
                } else {
                    AzimuthColors.PrivacyDisabled
                },
                modifier = Modifier.size(32.dp)
            )
            
            Column(modifier = Modifier.weight(1f)) {
                val title = if (appState.privacySettings.encryptionEnabled) {
                    stringResource(R.string.privacy_protected)
                } else {
                    stringResource(R.string.privacy_not_protected)
                }
                
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                val description = if (appState.privacySettings.encryptionEnabled) {
                    "Все данные зашифрованы и обрабатываются локально"
                } else {
                    "Включите шифрование для защиты данных"
                }
                
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

/**
 * Language quick selector
 */
@Composable
private fun LanguageQuickSelector(
    currentLanguage: LanguageSupport.Language,
    onLanguageSelected: (LanguageSupport.Language) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Выберите язык",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            LanguageSupport.getAvailableLanguages().forEach { language ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onLanguageSelected(language)
                        }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = getLanguageFlag(language),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    
                    Text(
                        text = language.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (language == currentLanguage) FontWeight.Medium else FontWeight.Normal
                    )
                    
                    if (language == currentLanguage) {
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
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

// Placeholder screens for other tabs
@Composable
private fun EnhancedChatQuickAccess(
    appState: AppState,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        EnhancedFloatingActionButton(
            onClick = onNavigateToChat,
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = stringResource(R.string.chat)
            )
        }
    }
}

@Composable
private fun EnhancedModelsQuickAccess(
    appState: AppState,
    onNavigateToModels: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        EnhancedFloatingActionButton(
            onClick = onNavigateToModels,
            containerColor = MaterialTheme.colorScheme.tertiary
        ) {
            Icon(
                imageVector = Icons.Default.ModelTraining,
                contentDescription = stringResource(R.string.models)
            )
        }
    }
}

@Composable
private fun EnhancedVoiceQuickAccess(
    appState: AppState,
    onNavigateToVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        EnhancedFloatingActionButton(
            onClick = onNavigateToVoice,
            containerColor = MaterialTheme.colorScheme.secondary
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = stringResource(R.string.voice)
            )
        }
    }
}

// Preview
@Preview(showBackground = true)
@Composable
fun EnhancedMainScreenPreview() {
    AzimuthTheme {
        EnhancedMainScreen(
            appState = AppState(),
            onNavigateToChat = {},
            onNavigateToModels = {},
            onNavigateToVoice = {},
            onNavigateToSettings = {},
            onNavigateToTools = {}
        )
    }
}