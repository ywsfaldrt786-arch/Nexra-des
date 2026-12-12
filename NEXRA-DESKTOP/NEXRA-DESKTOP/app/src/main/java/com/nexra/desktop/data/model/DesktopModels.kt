package com.nexra.desktop.data.model

import androidx.annotation.StringRes
import com.nexra.desktop.R

enum class NexraAppId {
    FILE_MANAGER,
    BROWSER,
    NOTES,
    CALCULATOR,
    SETTINGS,
    ABOUT
}

data class NexraAppDescriptor(
    val id: NexraAppId,
    @StringRes val titleRes: Int,
    val defaultWidthDp: Float,
    val defaultHeightDp: Float
)

enum class WallpaperPreset(
    val id: String,
    val labelEn: String,
    val labelAr: String
) {
    NEXRA_AURORA("aurora", "Nexra Aurora", "شفق نيكسرا"),
    DESERT_DUSK("dusk", "Desert Dusk", "غسق الصحراء"),
    OBSIDIAN_SLATE("obsidian", "Obsidian Slate", "سليت داكن"),
    NORDIC_MIST("mist", "Nordic Mist", "ضباب شمالي"),
    EMERALD_HORIZON("emerald", "Emerald Horizon", "أفق زمردي");

    companion object {
        fun fromId(id: String?): WallpaperPreset =
            entries.firstOrNull { it.id == id } ?: NEXRA_AURORA
    }
}

enum class ThemeMode(val id: String) {
    SYSTEM("system"),
    DARK("dark"),
    LIGHT("light");

    companion object {
        fun fromId(id: String?): ThemeMode =
            entries.firstOrNull { it.id == id } ?: DARK
    }
}

enum class AppLanguage(val code: String) {
    SYSTEM("system"),
    ENGLISH("en"),
    ARABIC("ar");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: SYSTEM
    }
}

data class DesktopSettings(
    val wallpaper: WallpaperPreset = WallpaperPreset.NEXRA_AURORA,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val showDesktopIcons: Boolean = true,
    val showDockLabels: Boolean = true,
    val showBatteryInMenuBar: Boolean = true,
    val showNetworkInMenuBar: Boolean = true,
    val reducedMotion: Boolean = false
)

enum class NetworkType {
    WIFI,
    CELLULAR,
    ETHERNET,
    NONE
}

data class SystemStatus(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val hasBatteryInfo: Boolean = false,
    val networkType: NetworkType = NetworkType.NONE,
    val timeText: String = "",
    val dateText: String = ""
)

data class ExternalDisplayInfo(
    val displayId: Int,
    val name: String,
    val widthPx: Int,
    val heightPx: Int,
    val densityDpi: Int
)

object NexraAppRegistry {
    val allApps: List<NexraAppDescriptor> = listOf(
        NexraAppDescriptor(
            id = NexraAppId.FILE_MANAGER,
            titleRes = R.string.app_file_manager,
            defaultWidthDp = 640f,
            defaultHeightDp = 460f
        ),
        NexraAppDescriptor(
            id = NexraAppId.BROWSER,
            titleRes = R.string.app_browser,
            defaultWidthDp = 720f,
            defaultHeightDp = 500f
        ),
        NexraAppDescriptor(
            id = NexraAppId.NOTES,
            titleRes = R.string.app_notes,
            defaultWidthDp = 580f,
            defaultHeightDp = 440f
        ),
        NexraAppDescriptor(
            id = NexraAppId.CALCULATOR,
            titleRes = R.string.app_calculator,
            defaultWidthDp = 340f,
            defaultHeightDp = 480f
        ),
        NexraAppDescriptor(
            id = NexraAppId.SETTINGS,
            titleRes = R.string.app_settings,
            defaultWidthDp = 620f,
            defaultHeightDp = 480f
        ),
        NexraAppDescriptor(
            id = NexraAppId.ABOUT,
            titleRes = R.string.app_about,
            defaultWidthDp = 460f,
            defaultHeightDp = 400f
        )
    )

    fun getDescriptor(appId: NexraAppId): NexraAppDescriptor =
        allApps.first { it.id == appId }
}
