package com.nexra.desktop.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nexra.desktop.data.model.NexraAppId

data class AppVisualStyle(
    val icon: ImageVector,
    val gradientStart: Color,
    val gradientEnd: Color
)

object AppIconHelper {
    fun getStyle(appId: NexraAppId): AppVisualStyle = when (appId) {
        NexraAppId.FILE_MANAGER -> AppVisualStyle(
            icon = Icons.Rounded.Folder,
            gradientStart = Color(0xFF38BDF8),
            gradientEnd = Color(0xFF2563EB)
        )
        NexraAppId.BROWSER -> AppVisualStyle(
            icon = Icons.Rounded.Language,
            gradientStart = Color(0xFF2DD4BF),
            gradientEnd = Color(0xFF0284C7)
        )
        NexraAppId.NOTES -> AppVisualStyle(
            icon = Icons.Rounded.EditNote,
            gradientStart = Color(0xFFFBBF24),
            gradientEnd = Color(0xFFD97706)
        )
        NexraAppId.CALCULATOR -> AppVisualStyle(
            icon = Icons.Rounded.Calculate,
            gradientStart = Color(0xFFFB923C),
            gradientEnd = Color(0xFFEA580C)
        )
        NexraAppId.SETTINGS -> AppVisualStyle(
            icon = Icons.Rounded.Settings,
            gradientStart = Color(0xFF94A3B8),
            gradientEnd = Color(0xFF475569)
        )
        NexraAppId.ABOUT -> AppVisualStyle(
            icon = Icons.Rounded.Info,
            gradientStart = Color(0xFF818CF8),
            gradientEnd = Color(0xFF4F46E5)
        )
    }
}

@Composable
fun NexraAppIconBadge(
    appId: NexraAppId,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val style = AppIconHelper.getStyle(appId)
    val corner = size * 0.26f
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(
                Brush.linearGradient(
                    colors = listOf(style.gradientStart, style.gradientEnd)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = style.icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}
