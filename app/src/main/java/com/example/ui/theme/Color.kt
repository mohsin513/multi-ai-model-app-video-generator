package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Central state tracking current dark/light toggle for the application theme
object AppThemeState {
    var isDark by mutableStateOf(true)
}

// Map existing variables dynamically using getters to achieve professional look and real-time color updates
val SpaceNavy: Color
    get() = if (AppThemeState.isDark) Color(0xFF0C0E17) else Color(0xFFFDFBFF)

val DeepSlateCard: Color
    get() = if (AppThemeState.isDark) Color(0xFF141824) else Color(0xFFFFFFFF)

val DarkBorder: Color
    get() = if (AppThemeState.isDark) Color(0xFF1F2638) else Color(0xFFE2E8F0)

val CyberCyan: Color
    get() = if (AppThemeState.isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)

val CosmicPurple: Color
    get() = if (AppThemeState.isDark) Color(0xFF4F46E5) else Color(0xFFEEF2FF)

val ElectricGold: Color
    get() = if (AppThemeState.isDark) Color(0xFFF59E0B) else Color(0xFF3B82F6)

val TextWhite: Color
    get() = if (AppThemeState.isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)

val TextGray: Color
    get() = if (AppThemeState.isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

val SuccessGreen: Color
    get() = Color(0xFF10B981)

val ErrorRed: Color
    get() = Color(0xFFEF4444)
