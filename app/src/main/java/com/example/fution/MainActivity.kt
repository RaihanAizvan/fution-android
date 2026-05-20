package com.example.fution

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults.cardColors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.fution.ui.screens.content.TopicContentScreen
import com.example.fution.ui.screens.splash.SplashScreen
import com.example.fution.ui.screens.subjects.SubjectsScreen
import com.example.fution.ui.screens.topics.TopicsScreen
import com.example.fution.ui.theme.AppTheme
import com.example.fution.ui.theme.FutionTheme
import com.example.fution.ui.theme.LocalThemeController

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            FutionTheme {

                val navController = rememberNavController()
                val themeController = LocalThemeController.current

                var showSettingsDialog by remember {
                    mutableStateOf(false)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = FutionTheme.colors.appBg
                ) { innerPadding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {

                        NavHost(
                            navController = navController,
                            startDestination = "splash",
                            enterTransition = {
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = tween(
                                        durationMillis = 280,
                                        easing = FastOutSlowInEasing
                                    ),
                                    initialOffset = { it / 5 }
                                )
                            },
                            exitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = tween(
                                        durationMillis = 280,
                                        easing = FastOutSlowInEasing
                                    ),
                                    targetOffset = { -it / 6 }
                                )
                            },
                            popEnterTransition = {
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = tween(
                                        durationMillis = 260,
                                        easing = FastOutSlowInEasing
                                    ),
                                    initialOffset = { -it / 6 }
                                )
                            },
                            popExitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = tween(
                                        durationMillis = 260,
                                        easing = FastOutSlowInEasing
                                    ),
                                    targetOffset = { it / 5 }
                                )
                            }
                        ) {

                            composable("splash") {

                                SplashScreen(
                                    onNavigateToSubjects = {
                                        navController.navigate("subjects") {
                                            popUpTo("splash") {
                                                inclusive = true
                                            }
                                        }
                                    }
                                )
                            }

                            composable("subjects") {

                                SubjectsScreen(
                                    onNavigateBack = {
                                        navController.popBackStack()
                                    },
                                    onNavigateToSubject = { slug ->
                                        navController.navigate("topics/$slug")
                                    },
                                    onOpenSettings = {
                                        showSettingsDialog = true
                                    }
                                )
                            }

                            composable(
                                route = "topics/{subjectSlug}",
                                arguments = listOf(
                                    androidx.navigation.navArgument("subjectSlug") {
                                        type = NavType.StringType
                                    }
                                )
                            ) { backStackEntry ->

                                val slug =
                                    backStackEntry.arguments?.getString("subjectSlug") ?: ""

                                TopicsScreen(
                                    subjectSlug = slug,
                                    onNavigateBack = {
                                        navController.popBackStack()
                                    },
                                    onNavigateToContent = { topicSlug ->
                                        navController.navigate("content/$topicSlug")
                                    },
                                    onOpenSettings = {
                                        showSettingsDialog = true
                                    }
                                )
                            }

                            composable(
                                route = "content/{topicSlug}",
                                arguments = listOf(
                                    androidx.navigation.navArgument("topicSlug") {
                                        type = NavType.StringType
                                    }
                                )
                            ) { backStackEntry ->

                                val slug =
                                    backStackEntry.arguments?.getString("topicSlug") ?: ""

                                TopicContentScreen(
                                    topicSlug = slug,
                                    onNavigateBack = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }

                        if (showSettingsDialog) {

                            ThemeSelectorDialog(
                                currentTheme = themeController.value,
                                onThemeSelected = {
                                    themeController.value = it
                                    showSettingsDialog = false
                                },
                                onDismiss = {
                                    showSettingsDialog = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeSelectorDialog(
    currentTheme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit,
    onDismiss: () -> Unit
) {

    val dialogBg = Color(0xFF111827)

    AlertDialog(
        onDismissRequest = onDismiss,

        containerColor = dialogBg,

        tonalElevation = 0.dp,

        shape = RoundedCornerShape(28.dp),

        title = {

            Column {

                Text(
                    text = "Appearance",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineSmall
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Choose your battlefield colors.",
                    color = Color(0xFF9CA3AF),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

                AppTheme.values().forEach { theme ->

                    val themeColors = when (theme) {

                        AppTheme.DARK -> Triple(
                            Color(0xFF0F172A),
                            Color(0xFF818CF8),
                            Color(0xFF1E293B)
                        )

                        AppTheme.LIGHT -> Triple(
                            Color(0xFFF8FAFC),
                            Color(0xFF2563EB),
                            Color(0xFFE2E8F0)
                        )

                        AppTheme.BLUE -> Triple(
                            Color(0xFF0B1220),
                            Color(0xFF38BDF8),
                            Color(0xFF172554)
                        )

                        AppTheme.PURPLE -> Triple(
                            Color(0xFF140C1C),
                            Color(0xFFC084FC),
                            Color(0xFF3B0764)
                        )

                        AppTheme.GREEN -> Triple(
                            Color(0xFF07130D),
                            Color(0xFF4ADE80),
                            Color(0xFF052E16)
                        )
                    }

                    val borderColor by animateColorAsState(
                        targetValue = if (currentTheme == theme)
                            themeColors.second
                        else
                            Color.Transparent,
                        label = ""
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onThemeSelected(theme)
                            }
                            .border(
                                width = 2.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(22.dp)
                            ),

                        shape = RoundedCornerShape(22.dp),

                        colors = cardColors(
                            containerColor = themeColors.first
                        )
                    ) {

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 18.dp,
                                    vertical = 16.dp
                                ),

                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                themeColors.second,
                                                themeColors.third
                                            )
                                        )
                                    )
                            )

                            Spacer(modifier = Modifier.width(18.dp))

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    text = theme.name.lowercase()
                                        .replaceFirstChar { it.uppercase() },

                                    color = if (theme == AppTheme.LIGHT)
                                        Color.Black
                                    else
                                        Color.White,

                                    fontWeight = FontWeight.Bold,

                                    style = MaterialTheme.typography.titleMedium
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Minimal. Clean. Sharp.",
                                    color = if (theme == AppTheme.LIGHT)
                                        Color.DarkGray
                                    else
                                        Color(0xFFB6BDC9),

                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            if (currentTheme == theme) {

                                Surface(
                                    color = themeColors.second,
                                    shape = CircleShape
                                ) {

                                    Text(
                                        text = "✓",
                                        modifier = Modifier.padding(
                                            horizontal = 10.dp,
                                            vertical = 5.dp
                                        ),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },

        confirmButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text(
                    text = "Close",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}
