package com.nexra.desktop.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.nexra.desktop.R
import com.nexra.desktop.data.model.AppLanguage
import com.nexra.desktop.data.model.DesktopSettings
import com.nexra.desktop.data.model.ExternalDisplayInfo
import com.nexra.desktop.data.model.ThemeMode
import com.nexra.desktop.data.model.WallpaperPreset
import com.nexra.desktop.ui.desktop.wallpaperColors

@Composable
fun SettingsApp(
    settings: DesktopSettings,
    externalDisplay: ExternalDisplayInfo?,
    isArabicLocale: Boolean,
    onUpdateSettings: ((DesktopSettings) -> DesktopSettings) -> Unit,
    onOpenWirelessDisplaySettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Wallpaper Section
        item {
            SectionTitle(stringResource(R.string.settings_wallpaper))
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(WallpaperPreset.entries) { preset ->
                    val selected = settings.wallpaper == preset
                    val colors = wallpaperColors(preset)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onUpdateSettings { it.copy(wallpaper = preset) } }
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 72.dp, height = 46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Brush.linearGradient(colors))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isArabicLocale) preset.labelAr else preset.labelEn,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item { HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)) }

        // Theme Section
        item {
            SectionTitle(stringResource(R.string.settings_theme))
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.themeMode == ThemeMode.SYSTEM,
                    onClick = { onUpdateSettings { it.copy(themeMode = ThemeMode.SYSTEM) } },
                    label = { Text(stringResource(R.string.settings_theme_system)) }
                )
                FilterChip(
                    selected = settings.themeMode == ThemeMode.DARK,
                    onClick = { onUpdateSettings { it.copy(themeMode = ThemeMode.DARK) } },
                    label = { Text(stringResource(R.string.settings_theme_dark)) }
                )
                FilterChip(
                    selected = settings.themeMode == ThemeMode.LIGHT,
                    onClick = { onUpdateSettings { it.copy(themeMode = ThemeMode.LIGHT) } },
                    label = { Text(stringResource(R.string.settings_theme_light)) }
                )
            }
        }

        // Language Section
        item {
            SectionTitle(stringResource(R.string.settings_language))
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = settings.language == AppLanguage.SYSTEM,
                    onClick = { onUpdateSettings { it.copy(language = AppLanguage.SYSTEM) } },
                    label = { Text(stringResource(R.string.settings_lang_system)) }
                )
                FilterChip(
                    selected = settings.language == AppLanguage.ENGLISH,
                    onClick = { onUpdateSettings { it.copy(language = AppLanguage.ENGLISH) } },
                    label = { Text(stringResource(R.string.settings_lang_en)) }
                )
                FilterChip(
                    selected = settings.language == AppLanguage.ARABIC,
                    onClick = { onUpdateSettings { it.copy(language = AppLanguage.ARABIC) } },
                    label = { Text(stringResource(R.string.settings_lang_ar)) }
                )
            }
        }

        item { HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)) }

        // Desktop Elements Toggles
        item {
            SectionTitle(stringResource(R.string.settings_desktop_elements))
            Spacer(modifier = Modifier.height(4.dp))
            SettingsToggleRow(
                label = stringResource(R.string.settings_show_desktop_icons),
                checked = settings.showDesktopIcons,
                onCheckedChange = { v -> onUpdateSettings { it.copy(showDesktopIcons = v) } }
            )
            SettingsToggleRow(
                label = stringResource(R.string.settings_show_dock_labels),
                checked = settings.showDockLabels,
                onCheckedChange = { v -> onUpdateSettings { it.copy(showDockLabels = v) } }
            )
            SettingsToggleRow(
                label = stringResource(R.string.settings_show_battery),
                checked = settings.showBatteryInMenuBar,
                onCheckedChange = { v -> onUpdateSettings { it.copy(showBatteryInMenuBar = v) } }
            )
            SettingsToggleRow(
                label = stringResource(R.string.settings_show_network),
                checked = settings.showNetworkInMenuBar,
                onCheckedChange = { v -> onUpdateSettings { it.copy(showNetworkInMenuBar = v) } }
            )
            SettingsToggleRow(
                label = stringResource(R.string.settings_reduced_motion),
                checked = settings.reducedMotion,
                onCheckedChange = { v -> onUpdateSettings { it.copy(reducedMotion = v) } }
            )
        }

        item { HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)) }

        // External Display Section
        item {
            SectionTitle(stringResource(R.string.settings_external_display))
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(if (externalDisplay != null) Color(0xFF10B981) else Color(0xFF94A3B8))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Rounded.Monitor, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (externalDisplay != null) {
                            stringResource(
                                R.string.settings_display_connected,
                                externalDisplay.name,
                                externalDisplay.widthPx,
                                externalDisplay.heightPx
                            )
                        } else {
                            stringResource(R.string.settings_display_disconnected)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                }

                Text(
                    text = stringResource(R.string.settings_display_hardware_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Button(onClick = onOpenWirelessDisplaySettings) {
                    Icon(Icons.Rounded.Cast, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.settings_open_wireless_display))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
