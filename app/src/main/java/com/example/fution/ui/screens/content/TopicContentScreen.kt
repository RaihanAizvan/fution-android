package com.example.fution.ui.screens.content

import android.text.Html
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fution.network.models.SubjectWithTopics
import com.example.fution.network.models.Topic
import com.example.fution.ui.components.FutionPullRefreshBox
import com.example.fution.ui.theme.FutionColors
import com.example.fution.ui.theme.FutionTheme

private data class TopicContentSection(
    val id: String,
    val title: String,
    val level: Int
)

private data class ContentScrollRequest(
    val sectionId: String,
    val createdAt: Long = System.nanoTime()
)

@Composable
fun TopicContentScreen(
    subjectSlug: String,
    topicSlug: String,
    onNavigateBack: () -> Unit,
    onNavigateToTopic: (String) -> Unit,
    viewModel: TopicContentViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val subjectTopics by viewModel.subjectTopics.collectAsState()
    val futionColors = FutionTheme.colors

    LaunchedEffect(subjectSlug) {
        viewModel.loadSubjectTopics(subjectSlug)
    }

    LaunchedEffect(topicSlug) {
        viewModel.loadContent(topicSlug)
    }

    var tocOpen by rememberSaveable { mutableStateOf(false) }
    var topicsOpen by rememberSaveable { mutableStateOf(false) }
    var selectedSectionId by rememberSaveable { mutableStateOf<String?>(null) }
    var scrollRequest by remember { mutableStateOf<ContentScrollRequest?>(null) }
    var manualRefreshing by remember { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (manualRefreshing && uiState !is TopicContentUiState.Loading) {
            manualRefreshing = false
        }
    }

    val title = if (uiState is TopicContentUiState.Success) {
        (uiState as TopicContentUiState.Success).content.topic.title
    } else {
        "Loading"
    }

    val sections = remember(uiState) {
        val state = uiState as? TopicContentUiState.Success
        state?.content?.html?.let(::extractContentSections).orEmpty()
    }

    FutionPullRefreshBox(
        isRefreshing = manualRefreshing,
        onRefresh = {
            manualRefreshing = true
            viewModel.loadContent(topicSlug)
            viewModel.loadSubjectTopics(subjectSlug)
        },
        modifier = Modifier
            .fillMaxSize()
            .background(futionColors.appBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 10.dp, bottom = 10.dp)
        ) {
            TopicContentTopBar(
                title = title,
                hasTopics = !subjectTopics?.topics.isNullOrEmpty(),
                hasSections = sections.isNotEmpty(),
                topicsOpen = topicsOpen,
                tocOpen = tocOpen,
                onToggleTopics = {
                    topicsOpen = !topicsOpen
                    if (topicsOpen) tocOpen = false
                },
                onToggleToc = {
                    tocOpen = !tocOpen
                    if (tocOpen) topicsOpen = false
                },
                onNavigateBack = onNavigateBack
            )

            Spacer(modifier = Modifier.height(10.dp))

            when (val state = uiState) {
                is TopicContentUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = futionColors.ctaBg)
                    }
                }

                is TopicContentUiState.Error -> {
                    TopicContentStateCard(
                        title = "Unable to open this lesson",
                        message = state.message
                    )
                }

                is TopicContentUiState.Success -> {
                    TopicContentReader(
                        htmlContent = state.content.html,
                        colors = futionColors,
                        sections = sections,
                        subject = subjectTopics,
                        currentTopicSlug = topicSlug,
                        topicsOpen = topicsOpen,
                        tocOpen = tocOpen,
                        selectedSectionId = selectedSectionId,
                        scrollRequest = scrollRequest,
                        onTopicsOpenChange = { topicsOpen = it },
                        onTocOpenChange = { tocOpen = it },
                        onTopicSelected = onNavigateToTopic,
                        onSectionSelected = { section ->
                            selectedSectionId = section.id
                            scrollRequest = ContentScrollRequest(section.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopicContentTopBar(
    title: String,
    hasTopics: Boolean,
    hasSections: Boolean,
    topicsOpen: Boolean,
    tocOpen: Boolean,
    onToggleTopics: () -> Unit,
    onToggleToc: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val colors = FutionTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onNavigateBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = colors.appText
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        ) {
            Text(
                text = "lesson",
                color = colors.appMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )

            Text(
                text = title,
                color = colors.appText,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        ReaderTopAction(
            selected = topicsOpen,
            enabled = hasTopics,
            onClick = onToggleTopics
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                contentDescription = "Open topics",
                tint = if (hasTopics) colors.appText else colors.appMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        ReaderTopAction(
            selected = tocOpen,
            enabled = hasSections,
            onClick = onToggleToc
        ) {
            Icon(
                imageVector = if (tocOpen) Icons.Default.Close else Icons.Default.Menu,
                contentDescription = if (tocOpen) "Close sections" else "Open sections",
                tint = if (hasSections) colors.appText else colors.appMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ReaderTopAction(
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = FutionTheme.colors

    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) colors.sidebarActive else colors.panelBg)
            .border(1.dp, colors.appBorder, RoundedCornerShape(14.dp))
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun TopicContentReader(
    htmlContent: String,
    colors: FutionColors,
    sections: List<TopicContentSection>,
    subject: SubjectWithTopics?,
    currentTopicSlug: String,
    topicsOpen: Boolean,
    tocOpen: Boolean,
    selectedSectionId: String?,
    scrollRequest: ContentScrollRequest?,
    onTopicsOpenChange: (Boolean) -> Unit,
    onTocOpenChange: (Boolean) -> Unit,
    onTopicSelected: (String) -> Unit,
    onSectionSelected: (TopicContentSection) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp)
    ) {
        val wideLayout = maxWidth >= 860.dp
        val hasTopics = !subject?.topics.isNullOrEmpty()
        val hasSections = sections.isNotEmpty()

        BackHandler(enabled = topicsOpen || tocOpen) {
            if (tocOpen) {
                onTocOpenChange(false)
            } else {
                onTopicsOpenChange(false)
            }
        }

        if (wideLayout) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AnimatedVisibility(
                    visible = topicsOpen && hasTopics,
                    enter = slideInHorizontally(initialOffsetX = { -it }),
                    exit = slideOutHorizontally(targetOffsetX = { -it })
                ) {
                    TopicLessonSidebar(
                        subject = subject,
                        currentTopicSlug = currentTopicSlug,
                        onTopicSelected = onTopicSelected,
                        onClose = { onTopicsOpenChange(false) },
                        modifier = Modifier
                            .width(256.dp)
                            .fillMaxHeight()
                    )
                }

                ReaderSurface(
                    htmlContent = htmlContent,
                    colors = colors,
                    scrollRequest = scrollRequest,
                    modifier = Modifier.weight(1f)
                )

                AnimatedVisibility(
                    visible = tocOpen && hasSections,
                    enter = slideInHorizontally(initialOffsetX = { it }),
                    exit = slideOutHorizontally(targetOffsetX = { it })
                ) {
                    TopicSectionSidebar(
                        sections = sections,
                        selectedSectionId = selectedSectionId,
                        onSectionSelected = onSectionSelected,
                        onClose = { onTocOpenChange(false) },
                        modifier = Modifier
                            .width(256.dp)
                            .fillMaxHeight()
                    )
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                ReaderSurface(
                    htmlContent = htmlContent,
                    colors = colors,
                    scrollRequest = scrollRequest,
                    modifier = Modifier.fillMaxSize()
                )

                if ((topicsOpen && hasTopics) || (tocOpen && hasSections)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.34f))
                            .clickable {
                                onTopicsOpenChange(false)
                                onTocOpenChange(false)
                            }
                    )
                }

                AnimatedVisibility(
                    visible = topicsOpen && hasTopics,
                    enter = slideInHorizontally(initialOffsetX = { -it }),
                    exit = slideOutHorizontally(targetOffsetX = { -it })
                ) {
                    TopicLessonSidebar(
                        subject = subject,
                        currentTopicSlug = currentTopicSlug,
                        onTopicSelected = {
                            onTopicSelected(it)
                            onTopicsOpenChange(false)
                        },
                        onClose = { onTopicsOpenChange(false) },
                        modifier = Modifier
                            .width(292.dp)
                            .fillMaxHeight()
                    )
                }

                AnimatedVisibility(
                    visible = tocOpen && hasSections,
                    enter = slideInHorizontally(initialOffsetX = { it }),
                    exit = slideOutHorizontally(targetOffsetX = { it }),
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    TopicSectionSidebar(
                        sections = sections,
                        selectedSectionId = selectedSectionId,
                        onSectionSelected = {
                            onSectionSelected(it)
                            onTocOpenChange(false)
                        },
                        onClose = { onTocOpenChange(false) },
                        modifier = Modifier
                            .width(292.dp)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

@Composable
private fun ReaderSurface(
    htmlContent: String,
    colors: FutionColors,
    scrollRequest: ContentScrollRequest?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(colors.appBg)
            .border(1.dp, colors.appBorder, RoundedCornerShape(22.dp))
    ) {
        WebViewContent(
            htmlContent = htmlContent,
            colors = colors,
            scrollRequest = scrollRequest
        )
    }
}

@Composable
private fun TopicLessonSidebar(
    subject: SubjectWithTopics?,
    currentTopicSlug: String,
    onTopicSelected: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FutionTheme.colors
    val topics = remember(subject) {
        subject?.topics
            ?.sortedWith(
                compareBy<Topic>(
                    { topic -> topic.level.levelSortOrder() },
                    { topic -> topic.orderIndex }
                )
            )
            .orEmpty()
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(colors.sidebarBg)
            .border(1.dp, colors.sidebarBorder, RoundedCornerShape(22.dp))
            .padding(14.dp)
    ) {
        SidebarHeader(
            title = subject?.title ?: "Topics",
            subtitle = "${topics.size} lessons",
            onClose = onClose
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(topics, key = { it.id }) { topic ->
                val selected = topic.slug == currentTopicSlug

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) colors.sidebarActive else Color.Transparent)
                        .clickable { onTopicSelected(topic.slug) }
                        .padding(horizontal = 12.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (selected) 9.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) colors.ctaBg else colors.appMuted)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = topic.title,
                            color = if (selected) colors.appText else colors.appMuted,
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = topic.level,
                            color = colors.appMuted,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicSectionSidebar(
    sections: List<TopicContentSection>,
    selectedSectionId: String?,
    onSectionSelected: (TopicContentSection) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FutionTheme.colors

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(colors.sidebarBg)
            .border(1.dp, colors.sidebarBorder, RoundedCornerShape(22.dp))
            .padding(14.dp)
    ) {
        SidebarHeader(
            title = "Sections",
            subtitle = "${sections.size} anchors",
            onClose = onClose
        )

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sections, key = { it.id }) { section ->
                val selected = selectedSectionId == section.id

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) colors.sidebarActive else Color.Transparent)
                        .clickable { onSectionSelected(section) }
                        .padding(
                            start = if (section.level > 2) 22.dp else 12.dp,
                            end = 12.dp,
                            top = 11.dp,
                            bottom = 11.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (selected) 8.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (selected) colors.ctaBg else colors.appMuted)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = section.title,
                        color = if (selected) colors.appText else colors.appMuted,
                        fontSize = if (section.level == 1) 14.sp else 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarHeader(
    title: String,
    subtitle: String,
    onClose: () -> Unit
) {
    val colors = FutionTheme.colors

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.appText,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                color = colors.appMuted,
                fontSize = 12.sp
            )
        }

        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(colors.appBg)
                .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close sidebar",
                tint = colors.appText,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}

@Composable
private fun TopicContentStateCard(
    title: String,
    message: String
) {
    val colors = FutionTheme.colors

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 220.dp)
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(colors.panelBg)
            .border(1.dp, colors.appBorder, RoundedCornerShape(22.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                color = colors.appText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = message,
                color = colors.appMuted,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun WebViewContent(
    htmlContent: String,
    colors: FutionColors,
    scrollRequest: ContentScrollRequest? = null
) {
    fun colorToHex(color: androidx.compose.ui.graphics.Color): String {
        return String.format("#%06X", 0xFFFFFF and color.toArgb())
    }

    val appBg = colorToHex(colors.appBg)
    val appText = colorToHex(colors.appText)
    val appMuted = colorToHex(colors.appMuted)
    val panelBg = colorToHex(colors.panelBg)
    val appBorder = colorToHex(colors.appBorder)
    val accent = colorToHex(colors.ctaBg)

    val htmlWrapper = remember(htmlContent, colors) {
        """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0" />
                <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
                <style>
                    :root {
                        --app-bg: $appBg;
                        --app-text: $appText;
                        --app-muted: $appMuted;
                        --panel-bg: $panelBg;
                        --app-border: $appBorder;
                        --accent: $accent;
                    }
                    html {
                        background-color: var(--app-bg);
                        scroll-behavior: smooth;
                    }
                    body {
                        background-color: var(--app-bg);
                        color: var(--app-text);
                        font-family: 'Inter', sans-serif;
                        margin: 0;
                        padding: 20px 20px 44px;
                        line-height: 1.65;
                        -webkit-font-smoothing: antialiased;
                    }
                    h1, h2, h3, h4, h5, h6 {
                        color: var(--app-text);
                        font-weight: 750;
                        line-height: 1.2;
                        margin-top: 1.5em;
                        margin-bottom: 0.55em;
                        scroll-margin-top: 18px;
                    }
                    h1:first-child, h2:first-child, h3:first-child {
                        margin-top: 0;
                    }
                    a {
                        color: var(--accent);
                        text-decoration: none;
                    }
                    p, ul, ol {
                        color: var(--app-muted);
                        font-size: 16px;
                    }
                    li {
                        margin: 0.35em 0;
                    }
                    code {
                        font-family: 'JetBrains Mono', monospace;
                        background-color: var(--panel-bg);
                        padding: 2px 6px;
                        border-radius: 6px;
                        font-size: 0.9em;
                    }
                    pre {
                        background-color: var(--panel-bg);
                        padding: 16px;
                        border-radius: 14px;
                        overflow-x: auto;
                        border: 1px solid var(--app-border);
                    }
                    pre code {
                        background-color: transparent;
                        padding: 0;
                    }
                    blockquote {
                        border-left: 4px solid var(--accent);
                        margin-left: 0;
                        padding: 10px 14px;
                        background: var(--panel-bg);
                        border-radius: 12px;
                        color: var(--app-text);
                    }
                    table {
                        width: 100%;
                        border-collapse: collapse;
                        margin-bottom: 1em;
                        overflow: hidden;
                        border-radius: 12px;
                    }
                    th, td {
                        border: 1px solid var(--app-border);
                        padding: 10px;
                        text-align: left;
                    }
                    th {
                        background-color: var(--panel-bg);
                    }
                    img {
                        max-width: 100%;
                        height: auto;
                        border-radius: 12px;
                    }
                </style>
            </head>
            <body>
                <main id="top">
                    $htmlContent
                </main>
                <script>
                    function futionPrepareSections() {
                        document.querySelectorAll('h1, h2, h3').forEach(function(el, index) {
                            if (!el.id) {
                                el.id = 'section-' + index;
                            }
                        });
                    }
                    window.futionScrollToSection = function(id) {
                        futionPrepareSections();
                        var el = document.getElementById(id);
                        if (el) {
                            el.scrollIntoView({ behavior: 'smooth', block: 'start' });
                        }
                    };
                    document.addEventListener('DOMContentLoaded', futionPrepareSections);
                    window.addEventListener('load', futionPrepareSections);
                </script>
            </body>
            </html>
        """.trimIndent()
    }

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
                tag = htmlWrapper
                loadDataWithBaseURL(null, htmlWrapper, "text/html", "UTF-8", null)
            }
        },
        update = { webView ->
            if (webView.tag != htmlWrapper) {
                webView.tag = htmlWrapper
                webView.loadDataWithBaseURL(null, htmlWrapper, "text/html", "UTF-8", null)
            }

            scrollRequest?.let {
                webView.evaluateJavascript(
                    "window.futionScrollToSection('${it.sectionId}')",
                    null
                )
            }
        }
    )
}

private fun extractContentSections(html: String): List<TopicContentSection> {
    val headingRegex = Regex(
        pattern = "<h([1-3])\\b[^>]*>(.*?)</h\\1>",
        options = setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    )
    val tagRegex = Regex("<[^>]+>")
    val spaceRegex = Regex("\\s+")

    return headingRegex.findAll(html)
        .mapIndexedNotNull { index, match ->
            val level = match.groupValues[1].toIntOrNull() ?: return@mapIndexedNotNull null
            val rawTitle = match.groupValues[2].replace(tagRegex, " ")
            val title = Html.fromHtml(rawTitle, Html.FROM_HTML_MODE_LEGACY)
                .toString()
                .replace(spaceRegex, " ")
                .trim()

            if (title.isBlank()) {
                null
            } else {
                TopicContentSection(
                    id = "section-$index",
                    title = title,
                    level = level
                )
            }
        }
        .take(24)
        .toList()
}

private fun String.levelSortOrder(): Int {
    return when (lowercase()) {
        "beginner" -> 0
        "intermediate" -> 1
        "advanced" -> 2
        else -> 3
    }
}
