package com.azimuthai.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.azimuthai.R
import com.azimuthai.backend.models.AppState
import com.azimuthai.ui.theme.AzimuthTheme

/**
 * Tools screen for AI-powered tools and utilities
 */
@Composable
fun ToolsScreen(
    appState: AppState,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top app bar
        ToolsTopAppBar(onNavigateBack = onNavigateBack)
        
        // Tools grid
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(toolsList) { tool ->
                ToolCard(
                    tool = tool,
                    onClick = { /* TODO: Handle tool click */ }
                )
            }
        }
    }
}

@Composable
private fun ToolsTopAppBar(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.ai_tools),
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
private fun ToolCard(
    tool: ToolItem,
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
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = tool.icon,
                contentDescription = tool.name,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tool.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                
                Text(
                    text = tool.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = stringResource(R.string.open)
            )
        }
    }
}

// Tool items data
private val toolsList = listOf(
    ToolItem(
        name = "Code Generator",
        description = "Generate code in various programming languages",
        icon = Icons.Default.Code
    ),
    ToolItem(
        name = "Image Generator",
        description = "Create images from text descriptions",
        icon = Icons.Default.Image
    ),
    ToolItem(
        name = "Web Search",
        description = "Search the web for information",
        icon = Icons.Default.Search
    ),
    ToolItem(
        name = "Document Summarizer",
        description = "Summarize long documents and texts",
        icon = Icons.Default.Summarize
    ),
    ToolItem(
        name = "Language Translator",
        description = "Translate text between different languages",
        icon = Icons.Default.Translate
    ),
    ToolItem(
        name = "Creative Writer",
        description = "Generate creative stories and content",
        icon = Icons.Default.AutoStories
    ),
    ToolItem(
        name = "Data Analysis",
        description = "Analyze data and generate insights",
        icon = Icons.Default.Analytics
    ),
    ToolItem(
        name = "Agent Builder",
        description = "Create custom AI agents for specific tasks",
        icon = Icons.Default.Build
    )
)

data class ToolItem(
    val name: String,
    val description: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

// Preview
@Preview(showBackground = true)
@Composable
fun ToolsScreenPreview() {
    AzimuthTheme {
        ToolsScreen(
            appState = AppState(),
            onNavigateBack = {}
        )
    }
}