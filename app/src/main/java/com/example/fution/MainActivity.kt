package com.example.fution

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

import com.example.fution.ui.screens.subjects.SubjectsScreen
import com.example.fution.ui.screens.splash.SplashScreen
import com.example.fution.ui.screens.topics.TopicsScreen
import com.example.fution.ui.screens.content.TopicContentScreen
import com.example.fution.ui.theme.FutionTheme

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import com.example.fution.ui.theme.AppTheme
import com.example.fution.ui.theme.LocalThemeController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FutionTheme {
                val navController = rememberNavController()
                var showSettingsDialog by remember { mutableStateOf(false) }
                val themeController = LocalThemeController.current
                
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("splash") {
                            SplashScreen(
                                onNavigateToSubjects = {
                                    navController.navigate("subjects") {
                                        popUpTo("splash") { inclusive = true }
                                    }
                                }
                            )
                        }
                        composable("subjects") {
                            SubjectsScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToSubject = { slug -> navController.navigate("topics/$slug") },
                                onOpenSettings = { showSettingsDialog = true }
                            )
                        }
                        composable(
                            route = "topics/{subjectSlug}",
                            arguments = listOf(androidx.navigation.navArgument("subjectSlug") { type = androidx.navigation.NavType.StringType })
                        ) { backStackEntry ->
                            val slug = backStackEntry.arguments?.getString("subjectSlug") ?: ""
                            TopicsScreen(
                                subjectSlug = slug,
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToContent = { topicSlug -> navController.navigate("content/$topicSlug") },
                                onOpenSettings = { showSettingsDialog = true }
                            )
                        }
                        composable(
                            route = "content/{topicSlug}",
                            arguments = listOf(androidx.navigation.navArgument("topicSlug") { type = androidx.navigation.NavType.StringType })
                        ) { backStackEntry ->
                            val slug = backStackEntry.arguments?.getString("topicSlug") ?: ""
                            TopicContentScreen(
                                topicSlug = slug,
                                onNavigateBack = { navController.popBackStack() }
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
                            onDismiss = { showSettingsDialog = false }
                        )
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
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Choose Theme", color = FutionTheme.colors.appText, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AppTheme.values().forEach { theme ->
                    val (bgColor, textColor, accentColor) = when(theme) {
                        AppTheme.DARK -> Triple(androidx.compose.ui.graphics.Color(0xFF1E1E1E), androidx.compose.ui.graphics.Color(0xFFF2F2F2), androidx.compose.ui.graphics.Color(0xFF424AC1))
                        AppTheme.LIGHT -> Triple(androidx.compose.ui.graphics.Color(0xFFF5F6F8), androidx.compose.ui.graphics.Color(0xFF0F172A), androidx.compose.ui.graphics.Color(0xFF2563EB))
                        AppTheme.BLUE -> Triple(androidx.compose.ui.graphics.Color(0xFF0B1220), androidx.compose.ui.graphics.Color(0xFFE2E8F0), androidx.compose.ui.graphics.Color(0xFF38BDF8))
                        AppTheme.PURPLE -> Triple(androidx.compose.ui.graphics.Color(0xFF0F0A1A), androidx.compose.ui.graphics.Color(0xFFE9D5FF), androidx.compose.ui.graphics.Color(0xFFA855F7))
                        AppTheme.GREEN -> Triple(androidx.compose.ui.graphics.Color(0xFF0A1A0F), androidx.compose.ui.graphics.Color(0xFFD1FAE5), androidx.compose.ui.graphics.Color(0xFF22C55E))
                    }
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp))
                            .background(bgColor)
                            .border(
                                width = if (currentTheme == theme) 2.dp else 1.dp,
                                color = if (currentTheme == theme) accentColor else androidx.compose.ui.graphics.Color.Transparent,
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                            )
                            .clickable { onThemeSelected(theme) }
                            .padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                                .background(accentColor)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            text = theme.name,
                            color = textColor,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = FutionTheme.colors.ctaBg)
            }
        },
        containerColor = FutionTheme.colors.panelBg,
    )
}