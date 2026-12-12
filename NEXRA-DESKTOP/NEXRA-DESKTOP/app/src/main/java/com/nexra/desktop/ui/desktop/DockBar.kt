package com.nexra.desktop.ui.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexra.desktop.R
import com.nexra.desktop.data.model.NexraAppId
import com.nexra.desktop.data.model.NexraAppRegistry
import com.nexra.desktop.engine.DesktopWindow
import com.nexra.desktop.ui.apps.NexraAppIconBadge
import com.nexra.desktop.ui.theme.LocalNexraColors

@Composable
fun DockBar(
    windows: List<DesktopWindow>,
    activeWindowId: String?,
    showLabels: Boolean,
    isCompactPhone: Boolean,
    onOpenAppLauncher: () -> Unit,
    onAppClick: (NexraAppId) -> Unit,
    modifier: Modifier = Modifier
) {
    val nexraColors = LocalNexraColors.current
    val iconSize = if (isCompactPhone) 40.dp else 46.dp

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(nexraColors.glassSurface)
            .border(width = 0.8.dp, color = nexraColors.glassBorder, shape = RoundedCornerShape(22.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (isCompactPhone) 10.dp else 14.dp)
    ) {
        // App Launcher Button
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenAppLauncher)
                .padding(horizontal = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(RoundedCornerShape(iconSize * 0.26f))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = stringResource(R.string.app_launcher),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(iconSize * 0.56f)
                )
            }
            if (showLabels) {
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.app_launcher),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.width(iconSize + 10.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(6.dp))
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(iconSize * 0.7f)
                .background(nexraColors.glassBorder)
        )

        // Registered Apps
        NexraAppRegistry.allApps.forEach { app ->
            val matchingWindows = windows.filter { it.appId == app.id }
            val isRunning = matchingWindows.isNotEmpty()
            val isFocused = matchingWindows.any { it.id == activeWindowId && !it.isMinimized }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onAppClick(app.id) }
                    .padding(horizontal = 2.dp)
            ) {
                NexraAppIconBadge(appId = app.id, size = iconSize)
                Spacer(modifier = Modifier.height(3.dp))
                if (showLabels) {
                    Text(
                        text = stringResource(app.titleRes),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .size(width = if (isFocused) 12.dp else 5.dp, height = 4.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isFocused -> MaterialTheme.colorScheme.primary
                                isRunning -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> Color.Transparent
                            }
                        )
                )
            }
        }
    }
}
