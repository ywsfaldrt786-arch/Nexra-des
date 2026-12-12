package com.nexra.desktop.ui.desktop

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.nexra.desktop.data.model.WallpaperPreset

fun wallpaperColors(preset: WallpaperPreset): List<Color> = when (preset) {
    WallpaperPreset.NEXRA_AURORA -> listOf(
        Color(0xFF0B1026),
        Color(0xFF1A2957),
        Color(0xFF0F4C5C)
    )
    WallpaperPreset.DESERT_DUSK -> listOf(
        Color(0xFF1E142B),
        Color(0xFF6B2D5C),
        Color(0xFFC85A32)
    )
    WallpaperPreset.OBSIDIAN_SLATE -> listOf(
        Color(0xFF090D16),
        Color(0xFF162032),
        Color(0xFF0F2B3C)
    )
    WallpaperPreset.NORDIC_MIST -> listOf(
        Color(0xFFDCE7F3),
        Color(0xFFB8CCE0),
        Color(0xFF93B5D3)
    )
    WallpaperPreset.EMERALD_HORIZON -> listOf(
        Color(0xFF06211B),
        Color(0xFF0F4438),
        Color(0xFF1C6B58)
    )
}

@Composable
fun WallpaperCanvas(
    preset: WallpaperPreset,
    modifier: Modifier = Modifier
) {
    val colors = wallpaperColors(preset)
    val glowPrimary = when (preset) {
        WallpaperPreset.NEXRA_AURORA -> Color(0x334F8BFF)
        WallpaperPreset.DESERT_DUSK -> Color(0x33F59E0B)
        WallpaperPreset.OBSIDIAN_SLATE -> Color(0x262DD4BF)
        WallpaperPreset.NORDIC_MIST -> Color(0x40FFFFFF)
        WallpaperPreset.EMERALD_HORIZON -> Color(0x332DD4BF)
    }
    val glowSecondary = when (preset) {
        WallpaperPreset.NEXRA_AURORA -> Color(0x2E2DD4BF)
        WallpaperPreset.DESERT_DUSK -> Color(0x2EF43F5E)
        WallpaperPreset.OBSIDIAN_SLATE -> Color(0x246366F1)
        WallpaperPreset.NORDIC_MIST -> Color(0x334F8BFF)
        WallpaperPreset.EMERALD_HORIZON -> Color(0x2610B981)
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = colors,
                start = Offset.Zero,
                end = Offset(size.width, size.height)
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowPrimary, Color.Transparent),
                center = Offset(size.width * 0.25f, size.height * 0.3f),
                radius = size.maxDimension * 0.55f
            ),
            center = Offset(size.width * 0.25f, size.height * 0.3f),
            radius = size.maxDimension * 0.55f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowSecondary, Color.Transparent),
                center = Offset(size.width * 0.8f, size.height * 0.72f),
                radius = size.maxDimension * 0.5f
            ),
            center = Offset(size.width * 0.8f, size.height * 0.72f),
            radius = size.maxDimension * 0.5f
        )
    }
}
