package com.example.fution.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fution.ui.components.FutionPrimaryButton
import com.example.fution.ui.components.FutionSecondaryButton
import com.example.fution.ui.components.GlowBackground
import com.example.fution.ui.components.PulseDot
import com.example.fution.ui.theme.FutionTheme

@Composable
fun HomeScreen(
    onNavigateToSubjects: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FutionTheme.colors.appBg)
    ) {
        GlowBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(96.dp))
            HeroSection(onNavigateToSubjects, onOpenSettings)
            
            Spacer(modifier = Modifier.height(80.dp))
            BentoGridSection()
            
            Spacer(modifier = Modifier.height(80.dp))
            StatsSection()
            
            Spacer(modifier = Modifier.height(80.dp))
            CTASection(onNavigateToSubjects)
            
            Spacer(modifier = Modifier.height(64.dp))
            FooterSection()
        }
    }
}

@Composable
fun HeroSection(
    onNavigateToSubjects: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // New Badge
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(FutionTheme.colors.panelBg.copy(alpha = 0.5f))
                .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PulseDot()
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "NEW: Interactive Markdown Studio is Live",
                color = FutionTheme.colors.appMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Title
        val gradientBrush = Brush.linearGradient(
            colors = listOf(
                FutionTheme.colors.accentGradientStart,
                FutionTheme.colors.accentGradientMiddle,
                FutionTheme.colors.accentGradientEnd
            )
        )

        val titleText = buildAnnotatedString {
            append("The ")
            withStyle(SpanStyle(brush = gradientBrush)) {
                append("FUT")
            }
            append("ure of Educat")
            withStyle(SpanStyle(brush = gradientBrush)) {
                append("ION")
            }
            append("\nIs Here.")
        }

        Text(
            text = titleText,
            color = FutionTheme.colors.appText,
            style = FutionTheme.typography.displayMedium,
            textAlign = TextAlign.Center,
            lineHeight = 52.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Subtitle
        Text(
            text = "Fution is a high-performance, markdown-driven learning engine designed for the next generation of developers. Experience content that's not just read, but mastered.",
            color = FutionTheme.colors.appMuted,
            style = FutionTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Buttons
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            FutionPrimaryButton(
                text = "Explore Curriculum",
                icon = Icons.AutoMirrored.Filled.ArrowForward,
                onClick = onNavigateToSubjects,
                modifier = Modifier.fillMaxWidth(0.8f)
            )
            
            FutionSecondaryButton(
                text = "Personalize Interface",
                icon = Icons.Default.ColorLens,
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(0.8f)
            )
        }

        Spacer(modifier = Modifier.height(80.dp))

        // Built for modern stacks
        Text(
            text = "BUILT FOR MODERN STACKS",
            color = FutionTheme.colors.appMuted.copy(alpha = 0.6f),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("VUE.JS", color = FutionTheme.colors.appText, fontWeight = FontWeight.Bold)
            Text("VITE", color = FutionTheme.colors.appText, fontWeight = FontWeight.Bold)
            Text("PRISMA", color = FutionTheme.colors.appText, fontWeight = FontWeight.Bold)
            Text("TAILWIND", color = FutionTheme.colors.appText, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BentoGridSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FutionTheme.colors.panelBg.copy(alpha = 0.4f))
            .border(1.dp, FutionTheme.colors.appBorder)
            .padding(vertical = 80.dp, horizontal = 24.dp)
    ) {
        Text(
            text = "Engineered for Mastery.",
            color = FutionTheme.colors.appText,
            style = FutionTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "A learning platform that feels like a professional IDE.",
            color = FutionTheme.colors.appMuted,
            style = FutionTheme.typography.bodyLarge
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Grid Cards (Simplified as Column for mobile)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            // Main Feature Card
            BentoCard(
                icon = Icons.Default.Code,
                title = "Markdown-Driven content",
                description = "Experience high-fidelity learning materials pre-rendered for performance. Our engine handles complex code blocks and typography flawlessly.",
                isGradient = true
            )
            
            // Secondary Cards
            BentoCard(
                icon = Icons.Default.FlashOn,
                title = "Dynamic Themes",
                description = "Tailor your focus with curated themes. Dark, Light, Blue Ocean, or Cyber Purple."
            )
            
            BentoCard(
                icon = Icons.Default.Sync,
                title = "Real-time Sync",
                description = "Your progress and preferences are synced instantly across all your devices."
            )
            
            // Tertiary Card
            BentoCard(
                icon = Icons.Default.Dashboard,
                title = "Premium Content Studio",
                description = "For educators and admins: a split-pane markdown editor with instant preview and versioning support.",
                isGradient = true
            )
        }
    }
}

@Composable
fun BentoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    isGradient: Boolean = false
) {
    val backgroundModifier = if (isGradient) {
        Modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    FutionTheme.colors.panelBg,
                    FutionTheme.colors.appBg
                )
            )
        )
    } else {
        Modifier.background(FutionTheme.colors.panelBg.copy(alpha = 0.3f))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .then(backgroundModifier)
            .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(32.dp))
            .padding(32.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(if (isGradient) FutionTheme.colors.heroGlow else FutionTheme.colors.heroGlowSecondary),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = FutionTheme.colors.appText
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = title,
            color = FutionTheme.colors.appText,
            style = FutionTheme.typography.titleLarge
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = description,
            color = FutionTheme.colors.appMuted,
            style = FutionTheme.typography.bodyMedium,
            lineHeight = 24.sp
        )
    }
}

@Composable
fun StatsSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(48.dp)
    ) {
        StatItem(value = "12+", label = "Primary Subjects")
        StatItem(value = "84%", label = "Completion rate")
        StatItem(value = "0ms", label = "Latency rendering")
    }
}

@Composable
fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = FutionTheme.colors.appText,
            style = FutionTheme.typography.displayLarge
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = label.uppercase(),
            color = FutionTheme.colors.appMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
    }
}

@Composable
fun CTASection(onNavigateToSubjects: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clip(RoundedCornerShape(40.dp))
            .background(FutionTheme.colors.panelBg.copy(alpha = 0.9f))
            .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(40.dp))
            .padding(32.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(FutionTheme.colors.appBg.copy(alpha = 0.5f))
                .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(50))
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Text(
                text = "KNOWLEDGE ENGINEERED BETTER",
                color = FutionTheme.colors.appMuted,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Less clutter.\nMore momentum.",
            color = FutionTheme.colors.appText,
            style = FutionTheme.typography.headlineLarge,
            lineHeight = 40.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "A workspace where lessons breathe, code feels readable, and progress moves like a quiet machine in the dark. No noise. Just depth, structure, and flow.",
            color = FutionTheme.colors.appMuted,
            style = FutionTheme.typography.bodyLarge
        )
        
        Spacer(modifier = Modifier.height(40.dp))
        
        FutionPrimaryButton(
            text = "Start Exploring",
            onClick = onNavigateToSubjects,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        FutionSecondaryButton(
            text = "View Dashboard",
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Mock Charts
        MockCharts()
    }
}

@Composable
fun MockCharts() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Chart 1
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(FutionTheme.colors.appBg.copy(alpha = 0.5f))
                .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Weekly consistency", color = FutionTheme.colors.appMuted, fontSize = 14.sp)
                Text("87%", color = Color(0xFF34D399), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(20.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(50))
                    .background(FutionTheme.colors.sidebarActive)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.87f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF34D399))
                )
            }
        }
        
        // Chart 2
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(FutionTheme.colors.appBg.copy(alpha = 0.5f))
                .border(1.dp, FutionTheme.colors.appBorder, RoundedCornerShape(24.dp))
                .padding(24.dp)
        ) {
            Text("Active learning paths", color = FutionTheme.colors.appMuted, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(96.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                Box(modifier = Modifier.weight(1f).height(48.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF38BDF8)))
                Box(modifier = Modifier.weight(1f).height(80.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFA78BFA)))
                Box(modifier = Modifier.weight(1f).height(64.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFFCD34D)))
                Box(modifier = Modifier.weight(1f).height(96.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF34D399)))
            }
        }
    }
}

@Composable
fun FooterSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "FUTION",
            color = FutionTheme.colors.appText,
            style = FutionTheme.typography.titleLarge
        )
        Text(
            text = "FUTURE OF EDUCATION",
            color = FutionTheme.colors.appMuted,
            fontSize = 10.sp,
            letterSpacing = 2.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "© 2024 Fution Engine. All rights reserved.",
            color = FutionTheme.colors.appMuted,
            fontSize = 14.sp
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Text("Terms", color = FutionTheme.colors.appMuted, fontSize = 14.sp)
            Text("Privacy", color = FutionTheme.colors.appMuted, fontSize = 14.sp)
            Text("Github", color = FutionTheme.colors.appMuted, fontSize = 14.sp)
        }
    }
}
