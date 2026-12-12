package com.nexra.desktop.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.nexra.desktop.data.model.ThemeMode

data class NexraExtendedColors(
    val glassSurface: Color,
    val glassBorder: Color,
    val isDark: Boolean
)

val LocalNexraColors = staticCompositionLocalOf {
    NexraExtendedColors(
        glassSurface = DarkGlassSurface,
        glassBorder = DarkBorder,
        isDark = true
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = NexraBlue,
    secondary = NexraTeal,
    tertiary = NexraIndigo,
    background = DarkBackground,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color(0xFF042F2E),
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = NexraBlue,
    secondary = Color(0xFF0D9488),
    tertiary = NexraIndigo,
    background = LightBackground,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder
)

@Composable
fun NexraDesktopTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val extendedColors = if (isDark) {
        NexraExtendedColors(
            glassSurface = DarkGlassSurface,
            glassBorder = DarkBorder,
            isDark = true
        )
    } else {
        NexraExtendedColors(
            glassSurface = LightGlassSurface,
            glassBorder = LightBorder,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalNexraColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NexraTypography,
            content = content
        )
    }
}
