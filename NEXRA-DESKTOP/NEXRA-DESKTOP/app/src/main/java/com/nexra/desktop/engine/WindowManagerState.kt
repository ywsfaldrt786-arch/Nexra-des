package com.nexra.desktop.engine

import com.nexra.desktop.data.model.NexraAppId
import com.nexra.desktop.data.model.NexraAppRegistry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class DesktopWindow(
    val id: String,
    val appId: NexraAppId,
    val xDp: Float,
    val yDp: Float,
    val widthDp: Float,
    val heightDp: Float,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = false,
    val zIndex: Int = 0
)

class WindowManagerController {

    private val _windows = MutableStateFlow<List<DesktopWindow>>(emptyList())
    val windows: StateFlow<List<DesktopWindow>> = _windows.asStateFlow()

    private val _activeWindowId = MutableStateFlow<String?>(null)
    val activeWindowId: StateFlow<String?> = _activeWindowId.asStateFlow()

    private var nextZIndex = 1

    fun openOrFocusApp(
        appId: NexraAppId,
        desktopWidthDp: Float,
        desktopHeightDp: Float,
        isCompactPhone: Boolean
    ) {
        val existing = _windows.value.lastOrNull { it.appId == appId }
        if (existing != null) {
            if (existing.isMinimized) {
                restoreAndFocus(existing.id)
            } else {
                focusWindow(existing.id)
            }
            return
        }
        openNewWindow(appId, desktopWidthDp, desktopHeightDp, isCompactPhone)
    }

    fun openNewWindow(
        appId: NexraAppId,
        desktopWidthDp: Float,
        desktopHeightDp: Float,
        isCompactPhone: Boolean
    ) {
        val descriptor = NexraAppRegistry.getDescriptor(appId)
        val safeW = desktopWidthDp.coerceAtLeast(320f)
        val safeH = desktopHeightDp.coerceAtLeast(320f)

        val targetWidth: Float
        val targetHeight: Float
        val startX: Float
        val startY: Float
        val startMaximized: Boolean

        if (isCompactPhone) {
            targetWidth = (safeW - 16f).coerceAtLeast(280f)
            targetHeight = (safeH - 16f).coerceAtLeast(280f)
            startX = 8f
            startY = 8f
            startMaximized = false
        } else {
            targetWidth = descriptor.defaultWidthDp.coerceAtMost(safeW - 32f)
            targetHeight = descriptor.defaultHeightDp.coerceAtMost(safeH - 32f)
            val cascadeOffset = (_windows.value.size % 6) * 28f
            startX = ((safeW - targetWidth) / 2f + cascadeOffset).coerceIn(12f, (safeW - targetWidth).coerceAtLeast(12f))
            startY = ((safeH - targetHeight) / 2f + cascadeOffset).coerceIn(12f, (safeH - targetHeight).coerceAtLeast(12f))
            startMaximized = false
        }

        val newWindow = DesktopWindow(
            id = UUID.randomUUID().toString(),
            appId = appId,
            xDp = startX,
            yDp = startY,
            widthDp = targetWidth,
            heightDp = targetHeight,
            isMinimized = false,
            isMaximized = startMaximized,
            zIndex = nextZIndex++
        )

        _windows.update { it + newWindow }
        _activeWindowId.value = newWindow.id
    }

    fun focusWindow(windowId: String) {
        _windows.update { list ->
            list.map { win ->
                if (win.id == windowId) win.copy(zIndex = nextZIndex++, isMinimized = false) else win
            }
        }
        _activeWindowId.value = windowId
    }

    fun restoreAndFocus(windowId: String) {
        focusWindow(windowId)
    }

    fun moveWindow(
        windowId: String,
        deltaXDp: Float,
        deltaYDp: Float,
        desktopWidthDp: Float,
        desktopHeightDp: Float
    ) {
        _windows.update { list ->
            list.map { win ->
                if (win.id == windowId && !win.isMaximized) {
                    val maxX = (desktopWidthDp - 80f).coerceAtLeast(0f)
                    val maxY = (desktopHeightDp - 44f).coerceAtLeast(0f)
                    val minX = -(win.widthDp - 80f).coerceAtLeast(0f)
                    val newX = (win.xDp + deltaXDp).coerceIn(minX, maxX)
                    val newY = (win.yDp + deltaYDp).coerceIn(0f, maxY)
                    win.copy(xDp = newX, yDp = newY)
                } else {
                    win
                }
            }
        }
    }

    fun resizeWindow(
        windowId: String,
        deltaWidthDp: Float,
        deltaHeightDp: Float,
        desktopWidthDp: Float,
        desktopHeightDp: Float
    ) {
        _windows.update { list ->
            list.map { win ->
                if (win.id == windowId && !win.isMaximized) {
                    val maxW = (desktopWidthDp - win.xDp).coerceAtLeast(MIN_WINDOW_WIDTH_DP)
                    val maxH = (desktopHeightDp - win.yDp).coerceAtLeast(MIN_WINDOW_HEIGHT_DP)
                    val newW = (win.widthDp + deltaWidthDp).coerceIn(MIN_WINDOW_WIDTH_DP, maxW)
                    val newH = (win.heightDp + deltaHeightDp).coerceIn(MIN_WINDOW_HEIGHT_DP, maxH)
                    win.copy(widthDp = newW, heightDp = newH)
                } else {
                    win
                }
            }
        }
    }

    fun minimizeWindow(windowId: String) {
        _windows.update { list ->
            list.map { win ->
                if (win.id == windowId) win.copy(isMinimized = true) else win
            }
        }
        if (_activeWindowId.value == windowId) {
            _activeWindowId.value = _windows.value
                .filter { !it.isMinimized && it.id != windowId }
                .maxByOrNull { it.zIndex }
                ?.id
        }
    }

    fun toggleMaximize(windowId: String) {
        _windows.update { list ->
            list.map { win ->
                if (win.id == windowId) {
                    win.copy(isMaximized = !win.isMaximized, zIndex = nextZIndex++)
                } else {
                    win
                }
            }
        }
        _activeWindowId.value = windowId
    }

    fun closeWindow(windowId: String) {
        val remaining = _windows.value.filterNot { it.id == windowId }
        _windows.value = remaining
        if (_activeWindowId.value == windowId) {
            _activeWindowId.value = remaining
                .filterNot { it.isMinimized }
                .maxByOrNull { it.zIndex }
                ?.id
        }
    }

    fun cycleActiveWindow() {
        val open = _windows.value.sortedBy { it.zIndex }
        if (open.isEmpty()) return
        val currentIdx = open.indexOfFirst { it.id == _activeWindowId.value }
        val next = if (currentIdx < 0 || currentIdx == open.lastIndex) open.first() else open[currentIdx + 1]
        focusWindow(next.id)
    }

    companion object {
        const val MIN_WINDOW_WIDTH_DP = 280f
        const val MIN_WINDOW_HEIGHT_DP = 240f
    }
}
