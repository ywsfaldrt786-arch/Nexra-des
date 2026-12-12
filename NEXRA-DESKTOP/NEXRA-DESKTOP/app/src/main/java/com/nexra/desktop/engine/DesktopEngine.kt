package com.nexra.desktop.engine

import android.content.Context
import android.net.Uri
import com.nexra.desktop.data.model.ExternalDisplayInfo
import com.nexra.desktop.data.model.NexraAppId
import com.nexra.desktop.data.model.NotificationItem
import com.nexra.desktop.data.repository.NotesRepository
import com.nexra.desktop.data.repository.SettingsRepository
import com.nexra.desktop.data.storage.LocalNotesStorage
import com.nexra.desktop.data.storage.SafFileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

class DesktopEngine(context: Context) {

    private val appContext = context.applicationContext
    private val engineScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    val settingsRepository = SettingsRepository(appContext)
    val notesRepository = NotesRepository(LocalNotesStorage(appContext))
    val safFileProvider = SafFileProvider(appContext)
    val systemStatusMonitor = SystemStatusMonitor(appContext, engineScope)

    // Independent window controllers for Phone Desktop and External Display Desktop
    val phoneWindowManager = WindowManagerController()
    val externalWindowManager = WindowManagerController()

    private val _safRootUri = MutableStateFlow<Uri?>(null)
    val safRootUri: StateFlow<Uri?> = _safRootUri.asStateFlow()

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _doNotDisturb = MutableStateFlow(false)
    val doNotDisturb: StateFlow<Boolean> = _doNotDisturb.asStateFlow()

    private val _externalDisplay = MutableStateFlow<ExternalDisplayInfo?>(null)
    val externalDisplay: StateFlow<ExternalDisplayInfo?> = _externalDisplay.asStateFlow()

    private val _isNotificationCenterOpen = MutableStateFlow(false)
    val isNotificationCenterOpen: StateFlow<Boolean> = _isNotificationCenterOpen.asStateFlow()

    private val _isAppLauncherOpen = MutableStateFlow(false)
    val isAppLauncherOpen: StateFlow<Boolean> = _isAppLauncherOpen.asStateFlow()

    fun start() {
        systemStatusMonitor.start()
    }

    fun stop() {
        systemStatusMonitor.stop()
        engineScope.cancel()
    }

    fun setSafRootUri(uri: Uri?) {
        _safRootUri.value = uri
    }

    fun toggleNotificationCenter() {
        _isNotificationCenterOpen.update { !it }
        if (_isNotificationCenterOpen.value) {
            _isAppLauncherOpen.value = false
        }
    }

    fun closeNotificationCenter() {
        _isNotificationCenterOpen.value = false
    }

    fun toggleAppLauncher() {
        _isAppLauncherOpen.update { !it }
        if (_isAppLauncherOpen.value) {
            _isNotificationCenterOpen.value = false
        }
    }

    fun closeAppLauncher() {
        _isAppLauncherOpen.value = false
    }

    fun toggleDoNotDisturb() {
        _doNotDisturb.update { !it }
    }

    fun pushNotification(title: String, message: String, appId: NexraAppId? = null) {
        if (_doNotDisturb.value) return
        val item = NotificationItem(
            id = UUID.randomUUID().toString(),
            title = title,
            message = message,
            timestampMillis = System.currentTimeMillis(),
            appId = appId
        )
        _notifications.update { current ->
            (listOf(item) + current).take(20)
        }
    }

    fun dismissNotification(id: String) {
        _notifications.update { list -> list.filterNot { it.id == id } }
    }

    fun clearAllNotifications() {
        _notifications.value = emptyList()
    }

    fun updateExternalDisplay(info: ExternalDisplayInfo?) {
        val previous = _externalDisplay.value
        _externalDisplay.value = info
        if (previous == null && info != null) {
            pushNotification(
                title = "NEXRA Display",
                message = "${info.name} (${info.widthPx}x${info.heightPx})",
                appId = NexraAppId.SETTINGS
            )
        } else if (previous != null && info == null) {
            pushNotification(
                title = "NEXRA Display",
                message = "External display disconnected (${previous.name})",
                appId = NexraAppId.SETTINGS
            )
        }
    }
}
