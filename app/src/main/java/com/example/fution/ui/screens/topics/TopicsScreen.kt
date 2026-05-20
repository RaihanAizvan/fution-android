package com.example.fution.ui.screens.topics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fution.network.models.SubjectWithTopics
import com.example.fution.network.models.Topic
import com.example.fution.ui.theme.FutionTheme

@Composable
fun TopicsScreen(
    subjectSlug: String,
    onNavigateBack: () -> Unit,
    onNavigateToContent: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: TopicsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(subjectSlug) {
        viewModel.loadTopics(subjectSlug)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FutionTheme.colors.appBg)
            .padding(16.dp)
    ) {
        // App Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = FutionTheme.colors.appText
                )
            }
            Text(
                text = "Curriculum",
                color = FutionTheme.colors.appText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = FutionTheme.colors.appText
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        when (val state = uiState) {
            is TopicsUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = FutionTheme.colors.ctaBg)
                }
            }
            is TopicsUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(FutionTheme.colors.panelBg)
                        .border(1.dp, FutionTheme.colors.panelBorder, RoundedCornerShape(12.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Error: ${state.message}",
                        color = FutionTheme.colors.appText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            is TopicsUiState.Success -> {
                TopicsList(
                    subject = state.subject,
                    onNavigateToContent = onNavigateToContent
                )
            }
        }
    }
}

@Composable
fun TopicsList(
    subject: SubjectWithTopics,
    onNavigateToContent: (String) -> Unit
) {
    val groupedTopics = subject.topics.groupBy { it.level }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 16.dp)) {
                Text(
                    text = subject.title,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = FutionTheme.colors.appText
                )
                if (!subject.description.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = subject.description,
                        color = FutionTheme.colors.appMuted,
                        fontSize = 16.sp
                    )
                }
            }
        }

        val levels = listOf("beginner", "intermediate", "advanced")
        
        levels.forEach { level ->
            val topicsInLevel = groupedTopics[level]?.sortedBy { it.orderIndex } ?: emptyList()
            if (topicsInLevel.isNotEmpty()) {
                item {
                    Text(
                        text = level.uppercase(),
                        color = FutionTheme.colors.accentGradientMiddle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                items(topicsInLevel) { topic ->
                    TopicListItem(
                        topic = topic,
                        onClick = { onNavigateToContent(topic.slug) }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun TopicListItem(
    topic: Topic,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(FutionTheme.colors.panelBg)
            .border(1.dp, FutionTheme.colors.panelBorder, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(FutionTheme.colors.codeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = FutionTheme.colors.ctaBg,
                modifier = Modifier.size(20.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = topic.title,
                color = FutionTheme.colors.appText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp
            )
        }
    }
}
