package com.example.fution

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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

private const val THEME_PREFS_NAME = "fution_theme_prefs"
private const val THEME_PREF_KEY = "selected_theme"
private val FutionNavigationEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val themePreferences = getSharedPreferences(THEME_PREFS_NAME, MODE_PRIVATE)
        val initialTheme = themePreferences.getString(THEME_PREF_KEY, null)
            ?.let { storedTheme ->
                runCatching { AppTheme.valueOf(storedTheme) }.getOrNull()
            }
            ?: AppTheme.BLUE

        setContent {
            FutionTheme(appTheme = initialTheme) {
                val navController = rememberNavController()
                val themeController = LocalThemeController.current
                var showSettingsDialog by remember { mutableStateOf(false) }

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
                                        durationMillis = 240,
                                        easing = FutionNavigationEasing
                                    ),
                                    initialOffset = { it / 4 }
                                )
                            },
                            exitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Left,
                                    animationSpec = tween(
                                        durationMillis = 240,
                                        easing = FutionNavigationEasing
                                    ),
                                    targetOffset = { -it / 5 }
                                )
                            },
                            popEnterTransition = {
                                slideIntoContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = tween(
                                        durationMillis = 240,
                                        easing = FutionNavigationEasing
                                    ),
                                    initialOffset = { -it / 5 }
                                )
                            },
                            popExitTransition = {
                                slideOutOfContainer(
                                    towards = AnimatedContentTransitionScope.SlideDirection.Right,
                                    animationSpec = tween(
                                        durationMillis = 240,
                                        easing = FutionNavigationEasing
                                    ),
                                    targetOffset = { it / 4 }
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
                                val slug = backStackEntry.arguments?.getString("subjectSlug") ?: ""

                                TopicsScreen(
                                    subjectSlug = slug,
                                    onNavigateBack = {
                                        navController.popBackStack()
                                    },
                                    onNavigateToContent = { topicSlug ->
                                        navController.navigate("content/$slug/$topicSlug")
                                    },
                                    onOpenSettings = {
                                        showSettingsDialog = true
                                    }
                                )
                            }

                            composable(
                                route = "content/{subjectSlug}/{topicSlug}",
                                arguments = listOf(
                                    androidx.navigation.navArgument("subjectSlug") {
                                        type = NavType.StringType
                                    },
                                    androidx.navigation.navArgument("topicSlug") {
                                        type = NavType.StringType
                                    }
                                )
                            ) { backStackEntry ->
                                val subjectSlug =
                                    backStackEntry.arguments?.getString("subjectSlug") ?: ""
                                val topicSlug =
                                    backStackEntry.arguments?.getString("topicSlug") ?: ""

                                TopicContentScreen(
                                    subjectSlug = subjectSlug,
                                    topicSlug = topicSlug,
                                    onNavigateBack = {
                                        navController.popBackStack()
                                    },
                                    onNavigateToTopic = { nextTopicSlug ->
                                        navController.navigate("content/$subjectSlug/$nextTopicSlug") {
                                            launchSingleTop = true
                                        }
                                    }
                                )
                            }
                        }

                        if (showSettingsDialog) {
                            ThemeSelectorDialog(
                                currentTheme = themeController.value,
                                onThemeSelected = {
                                    themeController.value = it
                                    themePreferences.edit()
                                        .putString(THEME_PREF_KEY, it.name)
                                        .apply()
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

private enum class SettingsTab(
    val label: String,
    val icon: ImageVector
) {
    PREFERENCES("Preferences", Icons.Default.Palette)
}

@Composable
fun ThemeSelectorDialog(
    currentTheme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(SettingsTab.PREFERENCES) }
    val colors = FutionTheme.colors

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .widthIn(max = 720.dp)
                    .heightIn(max = 640.dp),
                color = colors.panelBg,
                tonalElevation = 0.dp,
                shadowElevation = 18.dp,
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, colors.appBorder)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Settings",
                                color = colors.appText,
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.headlineSmall
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = "Tune how Fution feels while you learn.",
                                color = colors.appMuted,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(colors.appBg)
                                .border(1.dp, colors.appBorder, RoundedCornerShape(13.dp))
                                .clickable { onDismiss() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close settings",
                                tint = colors.appText,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(colors.appBorder)
                    )

                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val compact = maxWidth < 520.dp

                        if (compact) {
                            Column {
                                SettingsTabRail(
                                    selectedTab = selectedTab,
                                    onTabSelected = { selectedTab = it },
                                    compact = true
                                )
                                SettingsPanel(
                                    selectedTab = selectedTab,
                                    currentTheme = currentTheme,
                                    onThemeSelected = onThemeSelected,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 500.dp)
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                SettingsTabRail(
                                    selectedTab = selectedTab,
                                    onTabSelected = { selectedTab = it },
                                    compact = false
                                )

                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .fillMaxHeight()
                                        .background(colors.appBorder)
                                )

                                SettingsPanel(
                                    selectedTab = selectedTab,
                                    currentTheme = currentTheme,
                                    onThemeSelected = onThemeSelected,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(max = 560.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsTabRail(
    selectedTab: SettingsTab,
    onTabSelected: (SettingsTab) -> Unit,
    compact: Boolean
) {
    val colors = FutionTheme.colors

    if (compact) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingsTab.values().forEach { tab ->
                SettingsTabButton(
                    tab = tab,
                    selected = tab == selectedTab,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    } else {
        Column(
            modifier = Modifier
                .width(184.dp)
                .heightIn(min = 420.dp)
                .background(colors.appBg.copy(alpha = 0.34f))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SettingsTab.values().forEach { tab ->
                SettingsTabButton(
                    tab = tab,
                    selected = tab == selectedTab,
                    onClick = { onTabSelected(tab) }
                )
            }
        }
    }
}

@Composable
private fun SettingsTabButton(
    tab: SettingsTab,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FutionTheme.colors

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.sidebarActive else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) colors.appBorder else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = null,
            tint = if (selected) colors.appText else colors.appMuted,
            modifier = Modifier.size(19.dp)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = tab.label,
            color = if (selected) colors.appText else colors.appMuted,
            fontWeight = FontWeight.SemiBold,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun SettingsPanel(
    selectedTab: SettingsTab,
    currentTheme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    when (selectedTab) {
        SettingsTab.PREFERENCES -> PreferencesSettingsPanel(
            currentTheme = currentTheme,
            onThemeSelected = onThemeSelected,
            modifier = modifier
        )
    }
}

@Composable
private fun PreferencesSettingsPanel(
    currentTheme: AppTheme,
    onThemeSelected: (AppTheme) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FutionTheme.colors

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text(
            text = "Preferences",
            color = colors.appText,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Choose the visual mode that keeps your focus sharp.",
            color = colors.appMuted,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(18.dp))

        AppTheme.values().forEach { theme ->
            ThemePreferenceRow(
                theme = theme,
                selected = currentTheme == theme,
                onClick = { onThemeSelected(theme) }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ThemePreferenceRow(
    theme: AppTheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = FutionTheme.colors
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
        targetValue = if (selected) themeColors.second else colors.appBorder,
        label = "theme_preference_border"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.appBg)
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            themeColors.second,
                            themeColors.third
                        )
                    )
                )
                .border(1.dp, colors.appBorder, CircleShape)
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = theme.name.lowercase().replaceFirstChar { it.uppercase() },
                color = colors.appText,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Minimal, clean, and focused.",
                color = colors.appMuted,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (selected) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(themeColors.second),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}
