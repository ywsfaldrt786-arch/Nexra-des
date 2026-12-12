package com.nexra.desktop.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.nexra.desktop.data.model.AppLanguage
import com.nexra.desktop.data.model.DesktopSettings
import com.nexra.desktop.data.model.ThemeMode
import com.nexra.desktop.data.model.WallpaperPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("nexra_desktop_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<DesktopSettings> = _settings.asStateFlow()

    private fun loadSettings(): DesktopSettings {
        return DesktopSettings(
            wallpaper = WallpaperPreset.fromId(prefs.getString(KEY_WALLPAPER, null)),
            themeMode = ThemeMode.fromId(prefs.getString(KEY_THEME, null)),
            language = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, null)),
            showDesktopIcons = prefs.getBoolean(KEY_SHOW_DESKTOP_ICONS, true),
            showDockLabels = prefs.getBoolean(KEY_SHOW_DOCK_LABELS, true),
            showBatteryInMenuBar = prefs.getBoolean(KEY_SHOW_BATTERY, true),
            showNetworkInMenuBar = prefs.getBoolean(KEY_SHOW_NETWORK, true),
            reducedMotion = prefs.getBoolean(KEY_REDUCED_MOTION, false)
        )
    }

    fun updateSettings(transform: (DesktopSettings) -> DesktopSettings) {
        _settings.update { current ->
            val updated = transform(current)
            persist(updated)
            updated
        }
    }

    private fun persist(settings: DesktopSettings) {
        prefs.edit()
            .putString(KEY_WALLPAPER, settings.wallpaper.id)
            .putString(KEY_THEME, settings.themeMode.id)
            .putString(KEY_LANGUAGE, settings.language.code)
            .putBoolean(KEY_SHOW_DESKTOP_ICONS, settings.showDesktopIcons)
            .putBoolean(KEY_SHOW_DOCK_LABELS, settings.showDockLabels)
            .putBoolean(KEY_SHOW_BATTERY, settings.showBatteryInMenuBar)
            .putBoolean(KEY_SHOW_NETWORK, settings.showNetworkInMenuBar)
            .putBoolean(KEY_REDUCED_MOTION, settings.reducedMotion)
            .apply()
    }

    private companion object {
        const val KEY_WALLPAPER = "wallpaper"
        const val KEY_THEME = "theme_mode"
        const val KEY_LANGUAGE = "language"
        const val KEY_SHOW_DESKTOP_ICONS = "show_desktop_icons"
        const val KEY_SHOW_DOCK_LABELS = "show_dock_labels"
        const val KEY_SHOW_BATTERY = "show_battery"
        const val KEY_SHOW_NETWORK = "show_network"
        const val KEY_REDUCED_MOTION = "reduced_motion"
    }
}
