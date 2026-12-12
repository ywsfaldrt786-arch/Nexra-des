package com.nexra.desktop

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.nexra.desktop.data.model.NexraAppId
import com.nexra.desktop.display.ExternalDisplayManager
import com.nexra.desktop.engine.DesktopEngine
import com.nexra.desktop.ui.desktop.DesktopEnvironment

class MainActivity : ComponentActivity() {

    private lateinit var desktopEngine: DesktopEngine
    private lateinit var externalDisplayManager: ExternalDisplayManager

    private val safFolderPicker = registerForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching {
                contentResolver.takePersistableUriPermission(uri, flags)
            }.onFailure {
                runCatching {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
            desktopEngine.setSafRootUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        desktopEngine = DesktopEngine(this)
        desktopEngine.start()

        externalDisplayManager = ExternalDisplayManager(
            activityContext = this,
            engine = desktopEngine,
            onPickSafFolder = { safFolderPicker.launch(null) },
            onOpenWirelessDisplaySettings = { openWirelessDisplaySettings() }
        )

        setContent {
            DesktopEnvironment(
                engine = desktopEngine,
                windowManager = desktopEngine.phoneWindowManager,
                isExternalDisplay = false,
                onPickSafFolder = { safFolderPicker.launch(null) },
                onOpenWirelessDisplaySettings = { openWirelessDisplaySettings() }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        externalDisplayManager.start()
    }

    override fun onStop() {
        externalDisplayManager.stop()
        super.onStop()
    }

    override fun onDestroy() {
        desktopEngine.stop()
        super.onDestroy()
    }

    private fun openWirelessDisplaySettings() {
        val castIntent = Intent(Settings.ACTION_CAST_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val opened = runCatching {
            startActivity(castIntent)
            true
        }.getOrDefault(false)

        if (!opened) {
            val displayFallback = Intent(Settings.ACTION_DISPLAY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val fallbackOpened = runCatching {
                startActivity(displayFallback)
                true
            }.getOrDefault(false)

            if (!fallbackOpened) {
                desktopEngine.pushNotification(
                    title = getString(R.string.settings_external_display),
                    message = getString(R.string.settings_wireless_not_available),
                    appId = NexraAppId.SETTINGS
                )
            }
        }
    }
}
