package com.nexra.desktop.display

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.Display
import com.nexra.desktop.data.model.ExternalDisplayInfo
import com.nexra.desktop.engine.DesktopEngine

class ExternalDisplayManager(
    private val activityContext: Context,
    private val engine: DesktopEngine,
    private val onPickSafFolder: () -> Unit,
    private val onOpenWirelessDisplaySettings: () -> Unit
) {
    private val displayManager =
        activityContext.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    private val mainHandler = Handler(Looper.getMainLooper())
    private var activePresentation: NexraPresentation? = null
    private var isRegistered = false

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {
            syncExternalDisplay()
        }

        override fun onDisplayRemoved(displayId: Int) {
            syncExternalDisplay()
        }

        override fun onDisplayChanged(displayId: Int) {
            syncExternalDisplay()
        }
    }

    fun start() {
        if (!isRegistered) {
            displayManager.registerDisplayListener(displayListener, mainHandler)
            isRegistered = true
        }
        syncExternalDisplay()
    }

    fun stop() {
        if (isRegistered) {
            displayManager.unregisterDisplayListener(displayListener)
            isRegistered = false
        }
        dismissPresentation()
    }

    fun syncExternalDisplay() {
        val presentationDisplays =
            displayManager.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
        val secondary = presentationDisplays.firstOrNull { it.displayId != Display.DEFAULT_DISPLAY }

        if (secondary == null) {
            dismissPresentation()
            engine.updateExternalDisplay(null)
            return
        }

        val info = buildDisplayInfo(secondary)
        engine.updateExternalDisplay(info)

        val current = activePresentation
        if (current != null && current.display.displayId == secondary.displayId && current.isShowing) {
            return
        }

        dismissPresentation()
        runCatching {
            val presentation = NexraPresentation(
                outerContext = activityContext,
                display = secondary,
                engine = engine,
                onPickSafFolder = onPickSafFolder,
                onOpenWirelessDisplaySettings = onOpenWirelessDisplaySettings
            )
            presentation.show()
            activePresentation = presentation
        }.onFailure {
            activePresentation = null
        }
    }

    private fun dismissPresentation() {
        runCatching {
            activePresentation?.dismiss()
        }
        activePresentation = null
    }

    @Suppress("DEPRECATION")
    private fun buildDisplayInfo(display: Display): ExternalDisplayInfo {
        val mode = display.mode
        val metrics = DisplayMetrics()
        display.getRealMetrics(metrics)
        return ExternalDisplayInfo(
            displayId = display.displayId,
            name = display.name ?: "External Display",
            widthPx = mode?.physicalWidth ?: metrics.widthPixels,
            heightPx = mode?.physicalHeight ?: metrics.heightPixels,
            densityDpi = metrics.densityDpi
        )
    }
}
