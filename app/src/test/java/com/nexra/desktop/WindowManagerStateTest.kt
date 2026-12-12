package com.nexra.desktop

import com.nexra.desktop.data.model.NexraAppId
import com.nexra.desktop.engine.WindowManagerController
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WindowManagerStateTest {

    @Test
    fun openMultipleWindowsAndFocusMaintainsZOrder() {
        val controller = WindowManagerController()
        controller.openNewWindow(NexraAppId.NOTES, 1280f, 720f, isCompactPhone = false)
        controller.openNewWindow(NexraAppId.CALCULATOR, 1280f, 720f, isCompactPhone = false)

        val windows = controller.windows.value
        assertEquals(2, windows.size)
        val firstId = windows[0].id
        val secondId = windows[1].id
        assertEquals(secondId, controller.activeWindowId.value)

        controller.focusWindow(firstId)
        assertEquals(firstId, controller.activeWindowId.value)
        val updated = controller.windows.value.associateBy { it.id }
        assertTrue(updated.getValue(firstId).zIndex > updated.getValue(secondId).zIndex)
    }

    @Test
    fun minimizeMaximizeAndCloseWorkCorrectly() {
        val controller = WindowManagerController()
        controller.openNewWindow(NexraAppId.BROWSER, 1280f, 720f, isCompactPhone = false)
        val id = controller.windows.value.first().id

        controller.minimizeWindow(id)
        assertTrue(controller.windows.value.first().isMinimized)

        controller.restoreAndFocus(id)
        assertFalse(controller.windows.value.first().isMinimized)

        controller.toggleMaximize(id)
        assertTrue(controller.windows.value.first().isMaximized)

        controller.closeWindow(id)
        assertTrue(controller.windows.value.isEmpty())
    }

    @Test
    fun resizeRespectsMinimumBounds() {
        val controller = WindowManagerController()
        controller.openNewWindow(NexraAppId.NOTES, 1280f, 720f, isCompactPhone = false)
        val win = controller.windows.value.first()
        assertNotNull(win)

        controller.resizeWindow(win.id, -1000f, -1000f, 1280f, 720f)
        val resized = controller.windows.value.first()
        assertEquals(WindowManagerController.MIN_WINDOW_WIDTH_DP, resized.widthDp)
        assertEquals(WindowManagerController.MIN_WINDOW_HEIGHT_DP, resized.heightDp)
    }
}
