package com.example.fution.ui.screens.subjects

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fution.R
import com.example.fution.ui.components.FutionPullRefreshBox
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
    var searchOpen by remember { mutableStateOf(false) }
    var manualRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (manualRefreshing && uiState !is SubjectsUiState.Loading) {
            manualRefreshing = false
        }
    }

    FutionPullRefreshBox(
        isRefreshing = manualRefreshing,
        onRefresh = {
            manualRefreshing = true
            viewModel.loadSubjects()
        },
        modifier = Modifier
            .fillMaxSize()
            .background(FutionTheme.colors.appBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            SubjectsHeader(
                searchActive = searchQuery.isNotBlank(),
                onOpenSearch = { searchOpen = true },
                onClearSearch = { viewModel.updateSearchQuery("") },
                onOpenSettings = onOpenSettings
            )

            Spacer(modifier = Modifier.height(14.dp))

            when (uiState) {
                is SubjectsUiState.Loading -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 280.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 28.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(8) {
                            ShimmerCard()
                        }
                    }
                }
                is SubjectsUiState.Error -> {
                    val errorMsg = (uiState as SubjectsUiState.Error).message
                    SubjectsStateCard(
                        title = "Failed to load subjects",
                        message = errorMsg,
                        isError = true
                    )
                }
                is SubjectsUiState.Success -> {
                    val subjects = (uiState as SubjectsUiState.Success).subjects
                    if (subjects.isEmpty()) {
                        SubjectsStateCard(
                            title = "No subjects found",
                            message = "Try a shorter search or another learning path."
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 280.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            item(
                                span = { GridItemSpan(maxLineSpan) }
                            ) {
                                Text(
                                    text = "choose a path",
                                    color = FutionTheme.colors.appMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.4.sp,
                                    modifier = Modifier.padding(start = 2.dp, bottom = 2.dp)
                                )
                            }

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

    if (searchOpen) {
        SubjectsSearchDialog(
            query = searchQuery,
            onQueryChange = viewModel::updateSearchQuery,
            onDismiss = { searchOpen = false }
        )
    }
}

@Composable
private fun SubjectsHeader(
    searchActive: Boolean,
    onOpenSearch: () -> Unit,
    onClearSearch: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(FutionTheme.colors.panelBg)
                .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = "Fution logo",
                modifier = Modifier.size(31.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "Subjects",
                color = FutionTheme.colors.appText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )

            Text(
                text = "fast routes into useful skills",
                color = FutionTheme.colors.appMuted,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HeaderActionButton(
                selected = searchActive,
                onClick = onOpenSearch
            ) {
                Box(contentAlignment = Alignment.TopEnd) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search subjects",
                        tint = FutionTheme.colors.appText,
                        modifier = Modifier.size(20.dp)
                    )

                    if (searchActive) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(FutionTheme.colors.ctaBg)
                                .clickable { onClearSearch() }
                        )
                    }
                }
            }

            HeaderActionButton(
                onClick = onOpenSettings
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = FutionTheme.colors.appText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun HeaderActionButton(
    selected: Boolean = false,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) FutionTheme.colors.sidebarActive else FutionTheme.colors.panelBg)
            .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(14.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun SubjectsSearchDialog(
    query: String,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 440.dp),
            color = FutionTheme.colors.panelBg,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 0.dp,
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Search subjects",
                            color = FutionTheme.colors.appText,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Filter only when you need it.",
                            color = FutionTheme.colors.appMuted,
                            fontSize = 13.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(FutionTheme.colors.appBg)
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Close search",
                            tint = FutionTheme.colors.appText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Subject name or slug",
                            color = FutionTheme.colors.appMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = FutionTheme.colors.appMuted
                        )
                    },
                    trailingIcon = {
                        if (query.isNotBlank()) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear search",
                                tint = FutionTheme.colors.appMuted,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onQueryChange("") }
                                    .padding(6.dp)
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = FutionTheme.colors.accentGradientStart,
                        unfocusedBorderColor = FutionTheme.colors.appBorder,
                        focusedContainerColor = FutionTheme.colors.appBg,
                        unfocusedContainerColor = FutionTheme.colors.appBg,
                        focusedTextColor = FutionTheme.colors.appText,
                        unfocusedTextColor = FutionTheme.colors.appText,
                        cursorColor = FutionTheme.colors.appText
                    ),
                    singleLine = true
                )
            }
        }
    }
}

@Composable
private fun SubjectsStateCard(
    title: String,
    message: String,
    isError: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (isError) Color(0xFFEF4444).copy(alpha = 0.06f)
                else FutionTheme.colors.panelBg
            )
            .border(
                width = 1.dp,
                color = if (isError) Color(0xFFEF4444).copy(alpha = 0.22f)
                else FutionTheme.colors.appBorder,
                shape = RoundedCornerShape(22.dp)
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(15.dp))
                    .background(FutionTheme.colors.appBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isError) Icons.Default.Warning else Icons.Default.Code,
                    contentDescription = null,
                    tint = if (isError) Color(0xFFEF4444) else FutionTheme.colors.appText
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = title,
                color = FutionTheme.colors.appText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = message,
                color = FutionTheme.colors.appMuted,
                fontSize = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ShimmerCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "subjects_shimmer")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "subjects_shimmer_alpha"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(216.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(FutionTheme.colors.panelBg)
            .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Gray.copy(alpha = alpha))
        )

        Spacer(modifier = Modifier.height(18.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.72f)
                .height(16.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Gray.copy(alpha = alpha))
        )

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Gray.copy(alpha = alpha * 0.65f))
        )

        Spacer(modifier = Modifier.weight(1f))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color.Gray.copy(alpha = alpha))
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .width(82.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color.Gray.copy(alpha = alpha))
            )
        }
    }
}
