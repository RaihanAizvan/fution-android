package com.example.fution.ui.screens.topics

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fution.network.models.SubjectWithTopics
import com.example.fution.network.models.Topic
import com.example.fution.ui.components.FutionPullRefreshBox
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
    var manualRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(subjectSlug) {
        viewModel.loadTopics(subjectSlug)
    }

    LaunchedEffect(uiState) {
        if (manualRefreshing && uiState !is TopicsUiState.Loading) {
            manualRefreshing = false
        }
    }

    FutionPullRefreshBox(
        isRefreshing = manualRefreshing,
        onRefresh = {
            manualRefreshing = true
            viewModel.loadTopics(subjectSlug)
        },
        modifier = Modifier
            .fillMaxSize()
            .background(FutionTheme.colors.appBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            TopicsTopBar(
                onNavigateBack = onNavigateBack,
                onOpenSettings = onOpenSettings
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (val state = uiState) {
                is TopicsUiState.Loading -> {
                    TopicsLoadingState()
                }

                is TopicsUiState.Error -> {
                    TopicsStateCard(
                        title = "Curriculum unavailable",
                        message = state.message
                    )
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
}

@Composable
private fun TopicsTopBar(
    onNavigateBack: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onNavigateBack,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(FutionTheme.colors.panelBg)
                .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(14.dp))
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = FutionTheme.colors.appText
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Curriculum",
                color = FutionTheme.colors.appText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )

            Text(
                text = "lesson sequence",
                color = FutionTheme.colors.appMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.1.sp
            )
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(FutionTheme.colors.panelBg)
                .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(14.dp))
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = FutionTheme.colors.appText
            )
        }
    }
}

@Composable
fun TopicsList(
    subject: SubjectWithTopics,
    onNavigateToContent: (String) -> Unit
) {
    val groupedTopics = subject.topics.groupBy { it.level }
    val levels = listOf("beginner", "intermediate", "advanced")

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 28.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            SubjectOverviewCard(subject = subject)
        }

        levels.forEach { level ->
            val topicsInLevel = groupedTopics[level]?.sortedBy { it.orderIndex }.orEmpty()
            if (topicsInLevel.isNotEmpty()) {
                item {
                    LevelHeader(
                        level = level,
                        count = topicsInLevel.size
                    )
                }

                itemsIndexed(
                    items = topicsInLevel,
                    key = { _, topic -> topic.id }
                ) { index, topic ->
                    TopicListItem(
                        topic = topic,
                        index = index + 1,
                        onClick = { onNavigateToContent(topic.slug) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SubjectOverviewCard(
    subject: SubjectWithTopics
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(FutionTheme.colors.panelBg)
            .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FutionTheme.colors.appBg)
                    .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = FutionTheme.colors.ctaBg,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = subject.title,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Black,
                    color = FutionTheme.colors.appText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${subject.topics.size} lessons ready",
                    color = FutionTheme.colors.appMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (!subject.description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = subject.description,
                color = FutionTheme.colors.appMuted,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LevelHeader(
    level: String,
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = level.uppercase(),
            color = FutionTheme.colors.accentGradientMiddle,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.4.sp
        )

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .height(1.dp)
                .weight(1f)
                .background(FutionTheme.colors.appBorder)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = "$count",
            color = FutionTheme.colors.appMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun TopicListItem(
    topic: Topic,
    index: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(FutionTheme.colors.panelBg)
            .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .animateContentSize()
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(FutionTheme.colors.appBg)
                .border(1.dp, FutionTheme.colors.appBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = index.toString().padStart(2, '0'),
                color = FutionTheme.colors.appText,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = topic.title,
                color = FutionTheme.colors.appText,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = topic.level,
                color = FutionTheme.colors.appMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(FutionTheme.colors.appBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = FutionTheme.colors.appText,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun TopicsLoadingState() {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        TopicSkeletonCard(height = 126.dp)
        repeat(6) {
            TopicSkeletonCard(height = 72.dp)
        }
    }
}

@Composable
private fun TopicSkeletonCard(
    height: androidx.compose.ui.unit.Dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "topics_shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.52f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "topics_shimmer_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(20.dp))
            .background(FutionTheme.colors.panelBg)
            .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.66f)
                .height(14.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(Color.Gray.copy(alpha = alpha))
        )
    }
}

@Composable
private fun TopicsStateCard(
    title: String,
    message: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(FutionTheme.colors.panelBg)
            .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(22.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = FutionTheme.colors.ctaBg,
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = title,
                color = FutionTheme.colors.appText,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = message,
                color = FutionTheme.colors.appMuted,
                fontSize = 14.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
