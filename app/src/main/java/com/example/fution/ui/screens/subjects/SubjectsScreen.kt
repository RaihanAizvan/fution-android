package com.example.fution.ui.screens.subjects

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fution.ui.theme.FutionTheme

@Composable
fun SubjectsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToSubject: (String) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: SubjectsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FutionTheme.colors.appBg)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Header
        Row(
            modifier = Modifier.clickable { onNavigateBack() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = FutionTheme.colors.appMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Back to Home",
                color = FutionTheme.colors.appMuted,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Explore Subjects",
            color = FutionTheme.colors.appText,
            style = FutionTheme.typography.displaySmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Wander through disciplines. Pick a path. Build mastery one layer at a time.",
            color = FutionTheme.colors.appMuted,
            style = FutionTheme.typography.bodyLarge
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search subjects...", color = FutionTheme.colors.appMuted) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = FutionTheme.colors.appMuted
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = FutionTheme.colors.accentGradientStart,
                    unfocusedBorderColor = FutionTheme.colors.panelBorder,
                    focusedContainerColor = FutionTheme.colors.panelBg,
                    unfocusedContainerColor = FutionTheme.colors.panelBg,
                    focusedTextColor = FutionTheme.colors.appText,
                    unfocusedTextColor = FutionTheme.colors.appText
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.width(16.dp))

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(FutionTheme.colors.panelBg)
                    .border(1.dp, FutionTheme.colors.panelBorder, RoundedCornerShape(16.dp))
                    .clickable { onOpenSettings() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = FutionTheme.colors.appMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Stats
        if (uiState is SubjectsUiState.Success) {
            val subjects = (uiState as SubjectsUiState.Success).subjects
            Row(
                modifier = Modifier
                    .wrapContentWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(FutionTheme.colors.panelBg)
                    .border(1.dp, FutionTheme.colors.panelBorder, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF3B82F6).copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search, // Replace with proper layers icon if available
                        contentDescription = null,
                        tint = Color(0xFF60A5FA)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = subjects.size.toString(),
                        color = FutionTheme.colors.appText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp
                    )
                    Text(
                        text = "Subjects Available",
                        color = FutionTheme.colors.appMuted,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // State Rendering
        when (uiState) {
            is SubjectsUiState.Loading -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 300.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(8) {
                        ShimmerCard()
                    }
                }
            }
            is SubjectsUiState.Error -> {
                val errorMsg = (uiState as SubjectsUiState.Error).message
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFFEF4444).copy(alpha = 0.05f))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = Color(0xFFEF4444))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Failed to load subjects", color = FutionTheme.colors.appText, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                        Text(errorMsg, color = FutionTheme.colors.appMuted, fontSize = 14.sp)
                    }
                }
            }
            is SubjectsUiState.Success -> {
                val subjects = (uiState as SubjectsUiState.Success).subjects
                if (subjects.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(FutionTheme.colors.panelBg)
                            .border(1.dp, FutionTheme.colors.panelBorder, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No subjects found", color = FutionTheme.colors.appText, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
                            Text("Your search drifted into empty territory.", color = FutionTheme.colors.appMuted, fontSize = 14.sp)
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 300.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalArrangement = Arrangement.spacedBy(24.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(subjects) { subject ->
                            SubjectListItem(
                                slug = subject.slug,
                                title = subject.title,
                                description = subject.description ?: "No description yet",
                                onClick = { onNavigateToSubject(subject.slug) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShimmerCard() {
    val infiniteTransition = rememberInfiniteTransition()
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(FutionTheme.colors.panelBg)
            .border(1.dp, FutionTheme.colors.panelBorder, RoundedCornerShape(24.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Gray.copy(alpha = alpha))
        )
    }
}
