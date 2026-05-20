package com.example.fution.ui.screens.content

import android.webkit.WebSettings
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fution.ui.theme.FutionColors
import com.example.fution.ui.theme.FutionTheme

@Composable
fun TopicContentScreen(
    topicSlug: String,
    onNavigateBack: () -> Unit,
    viewModel: TopicContentViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val futionColors = FutionTheme.colors

    LaunchedEffect(topicSlug) {
        viewModel.loadContent(topicSlug)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(futionColors.appBg)
            .padding(top = 16.dp, bottom = 16.dp)
    ) {
        // App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = futionColors.appText
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            
            val title = if (uiState is TopicContentUiState.Success) {
                (uiState as TopicContentUiState.Success).content.topic.title
            } else "Loading..."
            
            Text(
                text = title,
                color = futionColors.appText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (val state = uiState) {
            is TopicContentUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = futionColors.ctaBg)
                }
            }
            is TopicContentUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Error: ${state.message}",
                        color = futionColors.appText,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            is TopicContentUiState.Success -> {
                WebViewContent(htmlContent = state.content.html, colors = futionColors)
            }
        }
    }
}

@Composable
fun WebViewContent(htmlContent: String, colors: FutionColors) {
    // Convert compose colors to hex strings for CSS
    fun colorToHex(color: androidx.compose.ui.graphics.Color): String {
        return String.format("#%06X", 0xFFFFFF and color.toArgb())
    }

    val appBg = colorToHex(colors.appBg)
    val appText = colorToHex(colors.appText)
    val appMuted = colorToHex(colors.appMuted)
    val panelBg = colorToHex(colors.panelBg)
    val appBorder = colorToHex(colors.appBorder)
    val accent = colorToHex(colors.ctaBg)

    val htmlWrapper = """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
            <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
            <style>
                :root {
                    --app-bg: $appBg;
                    --app-text: $appText;
                    --app-muted: $appMuted;
                    --panel-bg: $panelBg;
                    --app-border: $appBorder;
                    --accent: $accent;
                }
                body {
                    background-color: var(--app-bg);
                    color: var(--app-text);
                    font-family: 'Inter', sans-serif;
                    margin: 0;
                    padding: 16px;
                    line-height: 1.6;
                    -webkit-font-smoothing: antialiased;
                }
                h1, h2, h3, h4, h5, h6 {
                    color: var(--app-text);
                    font-weight: 600;
                    margin-top: 1.5em;
                    margin-bottom: 0.5em;
                }
                a {
                    color: var(--accent);
                    text-decoration: none;
                }
                p, ul, ol {
                    color: var(--app-muted);
                }
                code {
                    font-family: 'JetBrains Mono', monospace;
                    background-color: var(--panel-bg);
                    padding: 2px 4px;
                    border-radius: 4px;
                    font-size: 0.9em;
                }
                pre {
                    background-color: var(--panel-bg);
                    padding: 16px;
                    border-radius: 8px;
                    overflow-x: auto;
                    border: 1px solid var(--app-border);
                }
                pre code {
                    background-color: transparent;
                    padding: 0;
                }
                blockquote {
                    border-left: 4px solid var(--app-border);
                    margin-left: 0;
                    padding-left: 16px;
                    color: var(--app-text);
                }
                table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-bottom: 1em;
                }
                th, td {
                    border: 1px solid var(--app-border);
                    padding: 8px;
                    text-align: left;
                }
                th {
                    background-color: var(--panel-bg);
                }
                img {
                    max-width: 100%;
                    height: auto;
                    border-radius: 8px;
                }
            </style>
        </head>
        <body>
            $htmlContent
        </body>
        </html>
    """.trimIndent()

    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            WebView(context).apply {
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    loadWithOverviewMode = true
                    useWideViewPort = false
                }
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                loadDataWithBaseURL(null, htmlWrapper, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            webView.loadDataWithBaseURL(null, htmlWrapper, "text/html", "UTF-8", null)
        }
    )
}
