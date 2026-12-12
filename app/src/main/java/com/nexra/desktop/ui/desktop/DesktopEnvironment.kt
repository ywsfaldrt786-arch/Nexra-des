package com.nexra.desktop.ui.desktop

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.dp
import com.nexra.desktop.data.model.AppLanguage
import com.nexra.desktop.data.model.NexraAppId
import com.nexra.desktop.engine.DesktopEngine
import com.nexra.desktop.engine.WindowManagerController
import com.nexra.desktop.ui.apps.AboutNexraApp
import com.nexra.desktop.ui.apps.BrowserApp
import com.nexra.desktop.ui.apps.CalculatorApp
import com.nexra.desktop.ui.apps.FileManagerApp
import com.nexra.desktop.ui.apps.NotesApp
import com.nexra.desktop.ui.apps.SettingsApp
import com.nexra.desktop.ui.theme.NexraDesktopTheme
import com.nexra.desktop.ui.window.WindowContainer
import com.nexra.desktop.util.LocaleHelper
import java.util.Locale

@Composable
fun DesktopEnvironment(
    engine: DesktopEngine,
    windowManager: WindowManagerController,
    isExternalDisplay: Boolean,
    onPickSafFolder: () -> Unit,
    onOpenWirelessDisplaySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val settings by engine.settingsRepository.settings.collectAsState()
    val systemStatus by engine.systemStatusMonitor.status.collectAsState()
    val externalDisplay by engine.externalDisplay.collectAsState()
    val windows by windowManager.windows.collectAsState()
    val activeWindowId by windowManager.activeWindowId.collectAsState()
    val notifications by engine.notifications.collectAsState()
    val doNotDisturb by engine.doNotDisturb.collectAsState()
    val isNotificationOpen by engine.isNotificationCenterOpen.collectAsState()
    val isLauncherOpen by engine.isAppLauncherOpen.collectAsState()
    val safRootUri by engine.safRootUri.collectAsState()

    val baseContext = LocalContext.current
    val baseConfig = LocalConfiguration.current

    val resolvedLocale = remember(settings.language) {
        LocaleHelper.resolveLocale(settings.language)
    }
    val localizedContext = remember(baseContext, settings.language) {
        LocaleHelper.createLocalizedContext(baseContext, settings.language)
    }
    val localizedConfig = remember(baseConfig, resolvedLocale) {
        Configuration(baseConfig).apply {
            setLocale(resolvedLocale)
            setLayoutDirection(resolvedLocale)
        }
    }
    val layoutDirection = remember(resolvedLocale) {
        LocaleHelper.resolveLayoutDirection(resolvedLocale)
    }
    val isArabicLocale = resolvedLocale.language == "ar" || settings.language == AppLanguage.ARABIC

    LaunchedEffect(settings.language) {
        Locale.setDefault(resolvedLocale)
        engine.systemStatusMonitor.refreshClock()
    }

    CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedConfig,
        LocalLayoutDirection provides layoutDirection
    ) {
        NexraDesktopTheme(themeMode = settings.themeMode) {
            BoxWithConstraints(
                modifier = modifier
                    .fillMaxSize()
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown) {
                            when {
                                event.isAltPressed && event.key == Key.Tab -> {
                                    windowManager.cycleActiveWindow()
                                    true
                                }
                                event.key == Key.Escape -> {
                                    engine.closeAppLauncher()
                                    engine.closeNotificationCenter()
                                    true
                                }
                                else -> false
                            }
                        } else {
                            false
                        }
                    }
            ) {
                val isCompactPhone = !isExternalDisplay && maxWidth < 600.dp
                val rootWidthDp = maxWidth.value
                val rootHeightDp = maxHeight.value

                // Wallpaper background
                WallpaperCanvas(preset = settings.wallpaper)

                val rootModifier = if (isExternalDisplay) {
                    Modifier.fillMaxSize()
                } else {
                    Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                }

                Column(modifier = rootModifier) {
                    val activeWindow = windows.firstOrNull { it.id == activeWindowId && !it.isMinimized }

                    // Top Menu Bar
                    MenuBar(
                        activeWindow = activeWindow,
                        openWindowCount = windows.size,
                        systemStatus = systemStatus,
                        settings = settings,
                        externalDisplay = externalDisplay,
                        unreadNotifications = notifications.size,
                        isCompactPhone = isCompactPhone,
                        onBrandClick = {
                            val w = rootWidthDp
                            val h = (rootHeightDp - 120f).coerceAtLeast(300f)
                            windowManager.openOrFocusApp(NexraAppId.ABOUT, w, h, isCompactPhone)
                        },
                        onCycleWindow = { windowManager.cycleActiveWindow() },
                        onExternalDisplayClick = {
                            val w = rootWidthDp
                            val h = (rootHeightDp - 120f).coerceAtLeast(300f)
                            windowManager.openOrFocusApp(NexraAppId.SETTINGS, w, h, isCompactPhone)
                        },
                        onNotificationClick = { engine.toggleNotificationCenter() }
                    )

                    // Workspace Area (Desktop Icons + Floating Windows)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        val workspaceWidthDp = rootWidthDp
                        val workspaceHeightDp = rootHeightDp

                        if (settings.showDesktopIcons) {
                            DesktopIconsGrid(
                                isCompactPhone = isCompactPhone,
                                onOpenApp = { appId ->
                                    windowManager.openOrFocusApp(
                                        appId = appId,
                                        desktopWidthDp = workspaceWidthDp,
                                        desktopHeightDp = workspaceHeightDp,
                                        isCompactPhone = isCompactPhone
                                    )
                                }
                            )
                        }

                        // Render non-minimized windows sorted by zIndex
                        val visibleWindows = windows
                            .filterNot { it.isMinimized }
                            .sortedBy { it.zIndex }

                        visibleWindows.forEach { window ->
                            key(window.id) {
                                WindowContainer(
                                    window = window,
                                    isActive = window.id == activeWindowId,
                                    isCompactPhone = isCompactPhone,
                                    desktopWidthDp = workspaceWidthDp,
                                    desktopHeightDp = workspaceHeightDp,
                                    onFocus = { windowManager.focusWindow(window.id) },
                                    onDragDeltaDp = { dx, dy ->
                                        windowManager.moveWindow(
                                            windowId = window.id,
                                            deltaXDp = dx,
                                            deltaYDp = dy,
                                            desktopWidthDp = workspaceWidthDp,
                                            desktopHeightDp = workspaceHeightDp
                                        )
                                    },
                                    onResizeDeltaDp = { dw, dh ->
                                        windowManager.resizeWindow(
                                            windowId = window.id,
                                            deltaWidthDp = dw,
                                            deltaHeightDp = dh,
                                            desktopWidthDp = workspaceWidthDp,
                                            desktopHeightDp = workspaceHeightDp
                                        )
                                    },
                                    onClose = { windowManager.closeWindow(window.id) },
                                    onMinimize = { windowManager.minimizeWindow(window.id) },
                                    onToggleMaximize = { windowManager.toggleMaximize(window.id) }
                                ) {
                                    when (window.appId) {
                                        NexraAppId.FILE_MANAGER -> FileManagerApp(
                                            safFileProvider = engine.safFileProvider,
                                            safRootUri = safRootUri,
                                            onPickFolder = onPickSafFolder,
                                            onNotify = { msg ->
                                                engine.pushNotification("File Manager", msg, NexraAppId.FILE_MANAGER)
                                            }
                                        )
                                        NexraAppId.BROWSER -> BrowserApp()
                                        NexraAppId.NOTES -> NotesApp(
                                            notesRepository = engine.notesRepository,
                                            onNotify = { msg ->
                                                engine.pushNotification("Notes", msg, NexraAppId.NOTES)
                                            }
                                        )
                                        NexraAppId.CALCULATOR -> CalculatorApp()
                                        NexraAppId.SETTINGS -> SettingsApp(
                                            settings = settings,
                                            externalDisplay = externalDisplay,
                                            isArabicLocale = isArabicLocale,
                                            onUpdateSettings = { transform ->
                                                engine.settingsRepository.updateSettings(transform)
                                            },
                                            onOpenWirelessDisplaySettings = onOpenWirelessDisplaySettings
                                        )
                                        NexraAppId.ABOUT -> AboutNexraApp(
                                            externalDisplay = externalDisplay
                                        )
                                    }
                                }
                            }
                        }

                        // Dock at bottom center
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 10.dp, start = 12.dp, end = 12.dp)
                        ) {
                            DockBar(
                                windows = windows,
                                activeWindowId = activeWindowId,
                                showLabels = settings.showDockLabels,
                                isCompactPhone = isCompactPhone,
                                onOpenAppLauncher = { engine.toggleAppLauncher() },
                                onAppClick = { appId ->
                                    windowManager.openOrFocusApp(
                                        appId = appId,
                                        desktopWidthDp = workspaceWidthDp,
                                        desktopHeightDp = workspaceHeightDp,
                                        isCompactPhone = isCompactPhone
                                    )
                                }
                            )
                        }
                    }
                }

                // App Launcher Overlay
                if (settings.reducedMotion) {
                    if (isLauncherOpen) {
                        AppLauncherOverlay(
                            onDismiss = { engine.closeAppLauncher() },
                            onLaunchApp = { appId ->
                                val w = rootWidthDp
                                val h = (rootHeightDp - 120f).coerceAtLeast(300f)
                                windowManager.openOrFocusApp(appId, w, h, isCompactPhone)
                            }
                        )
                    }
                } else {
                    AnimatedVisibility(
                        visible = isLauncherOpen,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        AppLauncherOverlay(
                            onDismiss = { engine.closeAppLauncher() },
                            onLaunchApp = { appId ->
                                val w = rootWidthDp
                                val h = (rootHeightDp - 120f).coerceAtLeast(300f)
                                windowManager.openOrFocusApp(appId, w, h, isCompactPhone)
                            }
                        )
                    }
                }

                // Notification Center Overlay
                if (settings.reducedMotion) {
                    if (isNotificationOpen) {
                        NotificationCenterDrawer(
                            notifications = notifications,
                            doNotDisturb = doNotDisturb,
                            onToggleDnd = { engine.toggleDoNotDisturb() },
                            onDismissItem = { id -> engine.dismissNotification(id) },
                            onClearAll = { engine.clearAllNotifications() },
                            onClose = { engine.closeNotificationCenter() }
                        )
                    }
                } else {
                    AnimatedVisibility(
                        visible = isNotificationOpen,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        NotificationCenterDrawer(
                            notifications = notifications,
                            doNotDisturb = doNotDisturb,
                            onToggleDnd = { engine.toggleDoNotDisturb() },
                            onDismissItem = { id -> engine.dismissNotification(id) },
                            onClearAll = { engine.clearAllNotifications() },
                            onClose = { engine.closeNotificationCenter() }
                        )
                    }
                }
            }
        }
    }
}
