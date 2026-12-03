package com.spatialcontacts.ui.theme

import android.app.Activity
import android.os.Build
import android.view.WindowInsetsController
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
fun LiquidGlassTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val colors = provideColorTokens()

    // System bar colors
    androidx.compose.runtime.SideEffect {
        val activity = (context as? Activity) ?: return@SideEffect
        val window = activity.window
        val insetsController = window.insetsController
        if (insetsController != null) {
            val isDark = colors.background.luminance() < 0.5
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.Transparent.toArgb()
        window.navigationBarColor = Color.Transparent.toArgb()
    }

    // Map our custom tokens to M3 color schemes for component compatibility
    val m3ColorScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = colors.background,
            primaryContainer = colors.accentSubtle,
            onPrimaryContainer = colors.accent,
            secondary = colors.accentMuted,
            onSecondary = colors.background,
            surface = colors.surface,
            onSurface = colors.primaryText,
            surfaceContainerHighest = colors.surfaceHighlight,
            outline = colors.surfaceBorder,
            error = colors.destructive,
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = colors.background,
            primaryContainer = colors.accentSubtle,
            onPrimaryContainer = colors.accent,
            secondary = colors.accentMuted,
            onSecondary = colors.background,
            surface = colors.surface,
            onSurface = colors.primaryText,
            surfaceContainerHighest = colors.surfaceHighlight,
            outline = colors.surfaceBorder,
            error = colors.destructive,
        )
    }

    MaterialTheme(
        colorScheme = m3ColorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}

// Helper to get current ColorTokens anywhere in composition
@Composable
fun currentColors(): ColorTokens = provideColorTokens()