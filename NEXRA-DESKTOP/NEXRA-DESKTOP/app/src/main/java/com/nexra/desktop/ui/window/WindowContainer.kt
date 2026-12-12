package com.nexra.desktop.ui.window

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.nexra.desktop.R
import com.nexra.desktop.engine.DesktopWindow
import com.nexra.desktop.ui.theme.LocalNexraColors
import kotlin.math.roundToInt

@Composable
fun WindowContainer(
    window: DesktopWindow,
    isActive: Boolean,
    isCompactPhone: Boolean,
    desktopWidthDp: Float,
    desktopHeightDp: Float,
    onFocus: () -> Unit,
    onDragDeltaDp: (Float, Float) -> Unit,
    onResizeDeltaDp: (Float, Float) -> Unit,
    onClose: () -> Unit,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val nexraColors = LocalNexraColors.current

    val targetX = if (window.isMaximized) 0f else window.xDp
    val targetY = if (window.isMaximized) 0f else window.yDp
    val targetW = if (window.isMaximized) desktopWidthDp else window.widthDp
    val targetH = if (window.isMaximized) desktopHeightDp else window.heightDp

    val shape = if (window.isMaximized) RoundedCornerShape(0.dp) else RoundedCornerShape(16.dp)
    val xPx = with(density) { targetX.dp.toPx().roundToInt() }
    val yPx = with(density) { targetY.dp.toPx().roundToInt() }

    Box(
        modifier = Modifier
            .zIndex(window.zIndex.toFloat())
            .offset { IntOffset(xPx, yPx) }
            .size(width = targetW.dp, height = targetH.dp)
            .shadow(
                elevation = if (isActive) 18.dp else 8.dp,
                shape = shape,
                clip = false
            )
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
            .border(
                width = if (isActive) 1.2.dp else 0.8.dp,
                color = if (isActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else nexraColors.glassBorder,
                shape = shape
            )
            .pointerInput(window.id) {
                detectTapGestures(onPress = { onFocus() })
            }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            WindowTitleBar(
                window = window,
                isActive = isActive,
                onFocus = onFocus,
                onDragDeltaDp = onDragDeltaDp,
                onClose = onClose,
                onMinimize = onMinimize,
                onToggleMaximize = onToggleMaximize
            )

            Surface(
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                content()
            }
        }

        // Resize handle on bottom-end corner for large screens / desktop mode
        if (!isCompactPhone && !window.isMaximized) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(22.dp)
                    .padding(3.dp)
                    .pointerInput(window.id) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val dw = with(density) { dragAmount.x.toDp().value }
                                val dh = with(density) { dragAmount.y.toDp().value }
                                onResizeDeltaDp(dw, dh)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragHandle,
                    contentDescription = stringResource(R.string.window_resize_hint),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}
