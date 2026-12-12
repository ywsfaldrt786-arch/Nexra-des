package com.nexra.desktop.ui.desktop

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.nexra.desktop.R
import com.nexra.desktop.data.model.DesktopSettings
import com.nexra.desktop.data.model.ExternalDisplayInfo
import com.nexra.desktop.data.model.NetworkType
import com.nexra.desktop.data.model.NexraAppRegistry
import com.nexra.desktop.data.model.SystemStatus
import com.nexra.desktop.engine.DesktopWindow
import com.nexra.desktop.ui.theme.LocalNexraColors
import com.nexra.desktop.ui.theme.NexraEmerald

@Composable
fun MenuBar(
    activeWindow: DesktopWindow?,
    openWindowCount: Int,
    systemStatus: SystemStatus,
    settings: DesktopSettings,
    externalDisplay: ExternalDisplayInfo?,
    unreadNotifications: Int,
    isCompactPhone: Boolean,
    onBrandClick: () -> Unit,
    onCycleWindow: () -> Unit,
    onExternalDisplayClick: () -> Unit,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val nexraColors = LocalNexraColors.current
    val activeTitle = if (activeWindow != null) {
        stringResource(NexraAppRegistry.getDescriptor(activeWindow.appId).titleRes)
    } else {
        stringResource(R.string.menu_desktop)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(nexraColors.glassSurface)
            .border(width = 0.5.dp, color = nexraColors.glassBorder)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Leading: NEXRA Logo + Brand + Active App + Window Switcher
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onBrandClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_nexra_logo),
                    contentDescription = stringResource(R.string.nexra_brand),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.nexra_brand),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = activeTitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (openWindowCount > 1) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                        .clickable(onClick = onCycleWindow)
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.menu_windows_open, openWindowCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Trailing: External Display, Network, Battery, Clock, Notifications
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (externalDisplay != null) {
                Icon(
                    imageVector = Icons.Rounded.Monitor,
                    contentDescription = stringResource(R.string.external_display_active),
                    tint = NexraEmerald,
                    modifier = Modifier
                        .size(16.dp)
                        .clickable(onClick = onExternalDisplayClick)
                )
            }

            if (settings.showNetworkInMenuBar) {
                val netIcon = when (systemStatus.networkType) {
                    NetworkType.WIFI -> Icons.Rounded.Wifi
                    NetworkType.CELLULAR -> Icons.Rounded.SignalCellularAlt
                    NetworkType.ETHERNET -> Icons.Rounded.Lan
                    NetworkType.NONE -> Icons.Rounded.WifiOff
                }
                Icon(
                    imageVector = netIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(15.dp)
                )
            }

            if (settings.showBatteryInMenuBar && systemStatus.hasBatteryInfo) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (systemStatus.isCharging) Icons.Rounded.BatteryChargingFull
                        else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = if (systemStatus.isCharging) NexraEmerald else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${systemStatus.batteryPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (!isCompactPhone && systemStatus.dateText.isNotEmpty()) {
                Text(
                    text = systemStatus.dateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (systemStatus.timeText.isNotEmpty()) {
                Text(
                    text = systemStatus.timeText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onNotificationClick)
                    .padding(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = stringResource(R.string.notification_center),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(16.dp)
                )
                if (unreadNotifications > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }
    }
}
