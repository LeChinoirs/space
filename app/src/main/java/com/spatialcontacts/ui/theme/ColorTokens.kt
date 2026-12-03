package com.spatialcontacts.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.LiveData

// Light mode — Terminal Green accent
private val LightColorPalette = ColorTokens(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF).copy(alpha = 0.6f),
    surfaceBorder = Color(0xFFE0E0E0),
    surfaceHighlight = Color(0xFFFFFFFF).copy(alpha = 0.8f),
    primaryText = Color(0xFF0A0A0A),
    secondaryText = Color(0xFF6E6E6E),
    tertiaryText = Color(0xFF9E9E9E),
    accent = Color(0xFF00FF87),           // Terminal Green
    accentSubtle = Color(0xFF00FF87).copy(alpha = 0.12f),
    accentMuted = Color(0xFF00FF87).copy(alpha = 0.3f),
    nodeFill = Color(0xFF0A0A0A).copy(alpha = 0.06f),
    nodeStroke = Color(0xFF0A0A0A).copy(alpha = 0.25f),
    nodeFocusedStroke = Color(0xFF00FF87),
    linkColor = Color(0xFF0A0A0A).copy(alpha = 0.15f),
    linkFocusedColor = Color(0xFF00FF87).copy(alpha = 0.6f),
    destructive = Color(0xFFFF3B30).copy(alpha = 0.9f),
    destructiveSurface = Color(0xFFFF3B30).copy(alpha = 0.12f),
    overlay = Color(0xFF0A0A0A).copy(alpha = 0.4f),
    scrim = Color(0xFF0A0A0A).copy(alpha = 0.6f),
)

// Dark mode — Cyan accent
private val DarkColorPalette = ColorTokens(
    background = Color(0xFF0A0A0A),
    surface = Color(0xFF1C1C1E).copy(alpha = 0.6f),
    surfaceBorder = Color(0xFF3A3A3C),
    surfaceHighlight = Color(0xFF2C2C2E).copy(alpha = 0.8f),
    primaryText = Color(0xFFFFFFFF),
    secondaryText = Color(0xFF9E9E9E),
    tertiaryText = Color(0xFF6E6E6E),
    accent = Color(0xFF00D4FF),           // Cyan
    accentSubtle = Color(0xFF00D4FF).copy(alpha = 0.12f),
    accentMuted = Color(0xFF00D4FF).copy(alpha = 0.3f),
    nodeFill = Color(0xFFFFFFFF).copy(alpha = 0.06f),
    nodeStroke = Color(0xFFFFFFFF).copy(alpha = 0.25f),
    nodeFocusedStroke = Color(0xFF00D4FF),
    linkColor = Color(0xFFFFFFFF).copy(alpha = 0.12f),
    linkFocusedColor = Color(0xFF00D4FF).copy(alpha = 0.6f),
    destructive = Color(0xFFFF453A).copy(alpha = 0.9f),
    destructiveSurface = Color(0xFFFF453A).copy(alpha = 0.12f),
    overlay = Color(0xFF000000).copy(alpha = 0.5f),
    scrim = Color(0xFF000000).copy(alpha = 0.7f),
)

data class ColorTokens(
    val background: Color,
    val surface: Color,
    val surfaceBorder: Color,
    val surfaceHighlight: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val tertiaryText: Color,
    val accent: Color,
    val accentSubtle: Color,
    val accentMuted: Color,
    val nodeFill: Color,
    val nodeStroke: Color,
    val nodeFocusedStroke: Color,
    val linkColor: Color,
    val linkFocusedColor: Color,
    val destructive: Color,
    val destructiveSurface: Color,
    val overlay: Color,
    val scrim: Color,
)

@Composable
fun provideColorTokens(): ColorTokens {
    val context = LocalContext.current
    val isDark = androidx.compose.ui.platform.LocalConfiguration.current.uiMode
        .and(android.content.res.Configuration.UI_MODE_NIGHT_MASK)
        == android.content.res.Configuration.UI_MODE_NIGHT_YES
    return if (isDark) DarkColorPalette else LightColorPalette
}