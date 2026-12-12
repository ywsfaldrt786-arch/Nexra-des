package com.nexra.desktop.ui.window

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexra.desktop.R
import com.nexra.desktop.data.model.NexraAppRegistry
import com.nexra.desktop.engine.DesktopWindow
import com.nexra.desktop.ui.apps.NexraAppIconBadge
import com.nexra.desktop.ui.theme.WindowCloseColor
import com.nexra.desktop.ui.theme.WindowMaximizeColor
import com.nexra.desktop.ui.theme.WindowMinimizeColor

@Composable
fun WindowTitleBar(
    window: DesktopWindow,
    isActive: Boolean,
    onFocus: () -> Unit,
    onDragDeltaDp: (Float, Float) -> Unit,
    onClose: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val descriptor = NexraAppRegistry.getDescriptor(window.appId)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(40.dp)
            .background(
                if (isActive) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            )
            .pointerInput(window.id) {
                detectTapGestures(
                    onPress = { onFocus() },
                    onDoubleTap = { onToggleMaximize() }
                )
            }
            .pointerInput(window.id, window.isMaximized) {
                if (!window.isMaximized) {
                    detectDragGestures(
                        onDragStart = { onFocus() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val dxDp = with(density) { dragAmount.x.toDp().value }
                            val dyDp = with(density) { dragAmount.y.toDp().value }
                            onDragDeltaDp(dxDp, dyDp)
                        }
                    )
                }
            }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WindowControlDot(
                color = WindowCloseColor,
                icon = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.window_close),
                onClick = onClose
            )
            WindowControlDot(
                color = WindowMinimizeColor,
                icon = Icons.Rounded.Remove,
                contentDescription = stringResource(R.string.window_minimize),
                onClick = onMinimize
            )
            WindowControlDot(
                color = WindowMaximizeColor,
                icon = if (window.isMaximized) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                contentDescription = stringResource(
                    if (window.isMaximized) R.string.window_restore else R.string.window_maximize
                ),
                onClick = onToggleMaximize
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            NexraAppIconBadge(appId = window.appId, size = 18.dp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(descriptor.titleRes),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isActive) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Balance spacing on trailing side
        Spacer(modifier = Modifier.width(48.dp))
    }
}

@Composable
private fun WindowControlDot(
    color: Color,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(16.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.Black.copy(alpha = 0.65f),
            modifier = Modifier.size(10.dp)
        )
    }
}
