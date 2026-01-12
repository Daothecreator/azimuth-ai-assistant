package com.azimuthai.ui.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.azimuthai.R
import com.azimuthai.backend.models.AppState
import com.azimuthai.ui.theme.AzimuthColors
import com.azimuthai.ui.theme.AzimuthTheme
import com.azimuthai.utils.Logger

/**
 * Main screen for Azimuth AI
 * Displays the dashboard with quick access to all features
 */
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainScreen(
    appState: AppState,
    onNavigateToChat: () -> Unit,
    onNavigateToModels: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top app bar
        MainTopAppBar(
            appState = appState,
            onSettingsClick = onNavigateToSettings
        )
        
        // Tab selector
        MainTabSelector(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it }
        )
        
        // Content based on selected tab
        when (selectedTab) {
            0 -> DashboardContent(
                appState = appState,
                onNavigateToChat = onNavigateToChat,
                onNavigateToModels = onNavigateToModels,
                onNavigateToVoice = onNavigateToVoice,
                onNavigateToTools = onNavigateToTools
            )
            1 -> ChatQuickAccess(
                appState = appState,
                onNavigateToChat = onNavigateToChat
            )
            2 -> ModelsQuickAccess(
                appState = appState,
                onNavigateToModels = onNavigateToModels
            )
            3 -> VoiceQuickAccess(
                appState = appState,
                onNavigateToVoice = onNavigateToVoice
            )
        }
    }
}

@Composable
private fun MainTopAppBar(
    appState: AppState,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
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
            // Privacy indicator
            PrivacyIndicator(appState = appState)
            
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = stringResource(R.string.settings)
                )
            }
        },
        modifier = modifier
    )
}

@Composable
private fun MainTabSelector(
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
        modifier = modifier.fillMaxWidth()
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
                }
            )
        }
    }
}

@Composable
private fun DashboardContent(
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
        // Welcome section
        item {
            WelcomeSection(appState = appState)
        }
        
        // Quick actions
        item {
            QuickActionsSection(
                onNavigateToChat = onNavigateToChat,
                onNavigateToModels = onNavigateToModels,
                onNavigateToVoice = onNavigateToVoice,
                onNavigateToTools = onNavigateToTools
            )
        }
        
        // Active model info
        item {
            ActiveModelSection(appState = appState)
        }
        
        // Recent activity
        item {
            RecentActivitySection()
        }
        
        // Privacy status
        item {
            PrivacyStatusSection(appState = appState)
        }
    }
}

@Composable
private fun WelcomeSection(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.welcome_back),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold
            )
            
            Text(
                text = stringResource(R.string.azimuth_ready),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            // Model status
            AnimatedVisibility(visible = appState.activeModel != null) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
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
                            text = "${appState.activeModel?.name ?: "No model"} active",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionsSection(
    onNavigateToChat: () -> Unit,
    onNavigateToModels: () -> Unit,
    onNavigateToVoice: () -> Unit,
    onNavigateToTools: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = stringResource(R.string.quick_actions),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionCard(
                title = stringResource(R.string.chat),
                icon = Icons.Default.Chat,
                onClick = onNavigateToChat,
                modifier = Modifier.weight(1f)
            )
            
            QuickActionCard(
                title = stringResource(R.string.voice),
                icon = Icons.Default.Mic,
                onClick = onNavigateToVoice,
                modifier = Modifier.weight(1f)
            )
        }
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionCard(
                title = stringResource(R.string.models),
                icon = Icons.Default.ModelTraining,
                onClick = onNavigateToModels,
                modifier = Modifier.weight(1f)
            )
            
            QuickActionCard(
                title = stringResource(R.string.tools),
                icon = Icons.Default.Build,
                onClick = onNavigateToTools,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ActiveModelSection(
    appState: AppState,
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
                text = stringResource(R.string.active_model),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            
            if (appState.activeModel != null) {
                ModelInfoCard(model = appState.activeModel)
            } else {
                Text(
                    text = stringResource(R.string.no_model_selected),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RecentActivitySection(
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
                text = stringResource(R.string.recent_activity),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            
            Text(
                text = stringResource(R.string.no_recent_activity),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PrivacyStatusSection(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (appState.privacySettings.encryptionEnabled) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.errorContainer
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
                }
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (appState.privacySettings.encryptionEnabled) {
                        stringResource(R.string.privacy_protected)
                    } else {
                        stringResource(R.string.privacy_not_protected)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Text(
                    text = if (appState.privacySettings.encryptionEnabled) {
                        stringResource(R.string.all_data_encrypted)
                    } else {
                        stringResource(R.string.enable_encryption)
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun PrivacyIndicator(
    appState: AppState,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(12.dp)
            .clip(CircleShape)
            .background(
                if (appState.privacySettings.encryptionEnabled) {
                    AzimuthColors.PrivacyEnabled
                } else {
                    AzimuthColors.PrivacyDisabled
                }
            )
    )
}

// Placeholder screens for other tabs
@Composable
private fun ChatQuickAccess(
    appState: AppState,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = onNavigateToChat) {
            Text(text = stringResource(R.string.start_chat))
        }
    }
}

@Composable
private fun ModelsQuickAccess(
    appState: AppState,
    onNavigateToModels: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = onNavigateToModels) {
            Text(text = stringResource(R.string.manage_models))
        }
    }
}

@Composable
private fun VoiceQuickAccess(
    appState: AppState,
    onNavigateToVoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = onNavigateToVoice) {
            Text(text = stringResource(R.string.voice_chat))
        }
    }
}

// Preview
@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    AzimuthTheme {
        MainScreen(
            appState = AppState(),
            onNavigateToChat = {},
            onNavigateToModels = {},
            onNavigateToVoice = {},
            onNavigateToSettings = {},
            onNavigateToTools = {}
        )
    }
}