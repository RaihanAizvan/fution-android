package com.example.fution.ui.theme

import androidx.compose.ui.graphics.Color

data class FutionColors(
    val appBg: Color,
    val appText: Color,
    val appMuted: Color,
    val panelBg: Color,
    val sidebarActive: Color,
    val appBorder: Color,
    val heroGlow: Color,
    val heroGlowSecondary: Color,
    val accentGradientStart: Color,
    val accentGradientMiddle: Color,
    val accentGradientEnd: Color,
    val ctaBg: Color,
    val ctaText: Color,
    val isLight: Boolean
)

val DarkFutionColors = FutionColors(
    appBg = Color(0xFF111111),
    appText = Color(0xFFF2F2F2),
    appMuted = Color(0xB3F2F2F2), // 0.7 alpha roughly
    panelBg = Color(0xFF1E1E1E),
    sidebarActive = Color(0xFF333333),
    appBorder = Color(0x14FFFFFF), // 0.08 alpha roughly
    heroGlow = Color(0x266366F1), // 0.15 alpha roughly
    heroGlowSecondary = Color(0x1AA855F7), // 0.1 alpha roughly
    accentGradientStart = Color(0xFF424AC1),
    accentGradientMiddle = Color(0xFF7779BE),
    accentGradientEnd = Color(0xFF3723D0),
    ctaBg = Color(0xFF4F46E5),
    ctaText = Color(0xFFFFFFFF),
    isLight = false
)

val LightFutionColors = FutionColors(
    appBg = Color(0xFFF5F6F8),
    appText = Color(0xFF0F172A),
    appMuted = Color(0xA60F172A), // 0.65 alpha roughly
    panelBg = Color(0xD9FFFFFF), // 0.85 alpha roughly
    sidebarActive = Color(0x0F0F172A), // 0.06 alpha roughly
    appBorder = Color(0x1A0F172A), // 0.1 alpha roughly
    heroGlow = Color(0x143B82F6), // 0.08 alpha roughly
    heroGlowSecondary = Color(0x0D9333EA), // 0.05 alpha roughly
    accentGradientStart = Color(0xFF2563EB),
    accentGradientMiddle = Color(0xFF7C3AED),
    accentGradientEnd = Color(0xFF2563EB),
    ctaBg = Color(0xFF1E293B),
    ctaText = Color(0xFFFFFFFF),
    isLight = true
)

// Other themes can be added similarly (Blue, Purple, Green)