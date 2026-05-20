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
import com.example.fution.ui.screens.HomeScreen
import com.example.fution.ui.theme.FutionTheme

import com.example.fution.ui.screens.subjects.SubjectsScreen

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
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
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            HomeScreen(
                                onNavigateToSubjects = { navController.navigate("subjects") },
                                onOpenSettings = { showSettingsDialog = true }
                            )
                        }
                        composable("subjects") {
                            SubjectsScreen(
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToSubject = { slug -> /* TODO */ },
                                onOpenSettings = { showSettingsDialog = true }
                            )
                        }
                    }

                    if (showSettingsDialog) {
                        AlertDialog(
                            onDismissRequest = { showSettingsDialog = false },
                            title = { Text(text = "Choose Theme", color = FutionTheme.colors.appText) },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    AppTheme.values().forEach { theme ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { 
                                                    themeController.value = theme
                                                    showSettingsDialog = false
                                                }
                                                .padding(8.dp)
                                        ) {
                                            RadioButton(
                                                selected = themeController.value == theme,
                                                onClick = {
                                                    themeController.value = theme
                                                    showSettingsDialog = false
                                                }
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(text = theme.name, color = FutionTheme.colors.appText)
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { showSettingsDialog = false }) {
                                    Text("Close", color = FutionTheme.colors.ctaBg)
                                }
                            },
                            containerColor = FutionTheme.colors.panelBg,
                            textContentColor = FutionTheme.colors.appText,
                            titleContentColor = FutionTheme.colors.appText
                        )
                    }
                }
            }
        }
    }
}