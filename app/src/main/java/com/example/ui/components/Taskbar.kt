package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClockStylePreset
import com.example.model.NetworkType
import com.example.model.PersonalizationSettings
import com.example.model.ShortcutTarget
import com.example.model.SystemStatus
import com.example.model.TaskbarItem
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun Taskbar(
    isStartMenuOpen: Boolean,
    isActionCenterOpen: Boolean,
    isAeroPeekActive: Boolean,
    settings: PersonalizationSettings,
    items: List<TaskbarItem>,
    systemStatus: SystemStatus,
    onStartClick: () -> Unit,
    onItemClick: (String) -> Unit,
    onActionCenterClick: () -> Unit,
    onAeroPeekClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(style.taskbarBg)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("taskbar_container")
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = if (style.glassEnabled) style.borderActive.copy(alpha = 0.6f) else style.borderInactive
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 6.dp)
        ) {
            val isCompactPortrait = maxWidth < 620.dp

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left: Start button with user's 3rd attached neon green Android robot icon
                StartTaskbarButton(
                    isActive = isStartMenuOpen,
                    showLabel = !isCompactPortrait,
                    onClick = onStartClick
                )

                // Center: Open windows & apps strip
                LazyRow(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (items.isEmpty() && !isCompactPortrait) {
                        item(key = "empty_hint") {
                            Text(
                                text = stringResource(R.string.taskbar_no_open_windows),
                                style = MaterialTheme.typography.labelSmall,
                                color = style.textMuted,
                                maxLines = 1
                            )
                        }
                    } else {
                        items(items = items, key = { it.id }) { item ->
                            TaskbarAppButton(
                                item = item,
                                compact = isCompactPortrait,
                                onClick = { onItemClick(item.id) }
                            )
                        }
                    }
                }

                // Right: Tray + customizable Clock + Aero Peek strip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    SystemTray(
                        status = systemStatus,
                        clockStyle = settings.clockStyle,
                        gameMode = settings.gameModeEnabled,
                        isActionCenterOpen = isActionCenterOpen,
                        compact = isCompactPortrait,
                        onClick = onActionCenterClick
                    )

                    // Aero Peek / Show Desktop strip (Windows-style far right corner)
                    Box(
                        modifier = Modifier
                            .width(if (isCompactPortrait) 16.dp else 18.dp)
                            .height(48.dp)
                            .padding(vertical = 4.dp, horizontal = 3.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(
                                if (isAeroPeekActive) style.accent.copy(alpha = 0.7f)
                                else style.borderInactive.copy(alpha = 0.45f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (isAeroPeekActive) style.accentLight else style.borderInactive,
                                shape = RoundedCornerShape(3.dp)
                            )
                            .clickable(onClick = onAeroPeekClick)
                            .testTag("aero_peek_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun StartTaskbarButton(
    isActive: Boolean,
    showLabel: Boolean,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    val shape = RoundedCornerShape(style.buttonCorner)
    val bgColor = if (isActive) style.accent.copy(alpha = 0.25f) else Color.Transparent
    val borderColor = if (isActive) style.accentLight else style.borderActive.copy(alpha = 0.42f)

    Row(
        modifier = Modifier
            .height(48.dp)
            .widthIn(min = 48.dp)
            .clip(shape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = if (showLabel) 10.dp else 6.dp)
            .testTag("start_button"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_taskbar_android_start),
            contentDescription = stringResource(R.string.cd_start_button),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(8.dp))
        )
        if (showLabel) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.start_label),
                style = MaterialTheme.typography.labelMedium,
                color = if (isActive) style.neonGreen else style.textPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun TaskbarAppButton(
    item: TaskbarItem,
    compact: Boolean,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    val shape = RoundedCornerShape(style.buttonCorner)
    val bgColor = when {
        item.isFocused -> style.accent.copy(alpha = if (style.isLight) 0.18f else 0.26f)
        !item.isMinimized -> style.windowHeaderInactive.copy(alpha = 0.72f)
        else -> Color.Transparent
    }
    val borderColor = if (item.isFocused) style.borderActive else Color.Transparent

    Box(
        modifier = Modifier
            .height(48.dp)
            .widthIn(min = 48.dp, max = if (compact) 54.dp else 160.dp)
            .clip(shape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
            .testTag("taskbar_item_${item.id}")
    ) {
        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            when (val target = item.target) {
                is ShortcutTarget.SystemTool -> {
                    SystemToolBadge(
                        tool = target.tool,
                        containerSize = 28.dp,
                        iconSize = 18.dp,
                        contentDescription = stringResource(R.string.cd_taskbar_item) + ": " + item.label
                    )
                }
                is ShortcutTarget.AndroidApp -> {
                    val icon = item.appIcon
                    if (icon != null) {
                        Image(
                            bitmap = icon,
                            contentDescription = item.label,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    }
                }
                is ShortcutTarget.DesktopFile -> Unit
            }
            if (!compact) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (item.isMinimized) style.textSecondary else style.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 3.dp)
                .width(if (item.isFocused) 26.dp else 12.dp)
                .height(2.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(if (item.isFocused) style.accentLight else style.textMuted)
        )
    }
}

@Composable
private fun SystemTray(
    status: SystemStatus,
    clockStyle: ClockStylePreset,
    gameMode: Boolean,
    isActionCenterOpen: Boolean,
    compact: Boolean,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    val shape = RoundedCornerShape(style.buttonCorner)

    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(shape)
            .background(if (isActionCenterOpen) style.accent.copy(alpha = 0.24f) else Color.Transparent)
            .border(
                width = if (isActionCenterOpen) 1.dp else 0.dp,
                color = if (isActionCenterOpen) style.borderActive else Color.Transparent,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 6.dp else 10.dp)
            .testTag("system_tray"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
    ) {
        if (gameMode && !compact) {
            Icon(
                imageVector = Icons.Filled.SportsEsports,
                contentDescription = "Oyun Modu",
                tint = style.neonGreen,
                modifier = Modifier.size(16.dp)
            )
        }

        if (!compact) {
            Text(
                text = stringResource(R.string.refresh_rate_format, status.refreshRateHz),
                style = MaterialTheme.typography.labelSmall,
                color = style.accentLight,
                maxLines = 1
            )
        }

        Icon(
            imageVector = Icons.Filled.Tune,
            contentDescription = stringResource(R.string.cd_quick_settings),
            tint = if (isActionCenterOpen) style.accentLight else style.textSecondary,
            modifier = Modifier.size(16.dp)
        )

        val (networkIcon, networkDesc, networkTint) = when (status.networkType) {
            NetworkType.WIFI -> Triple(Icons.Filled.Wifi, stringResource(R.string.cd_network_wifi), style.textPrimary)
            NetworkType.CELLULAR -> Triple(Icons.Filled.SignalCellularAlt, stringResource(R.string.cd_network_cellular), style.textPrimary)
            NetworkType.ETHERNET -> Triple(Icons.Filled.Lan, stringResource(R.string.cd_network_ethernet), style.accentLight)
            NetworkType.OFFLINE -> Triple(Icons.Filled.WifiOff, stringResource(R.string.cd_network_offline), style.warningAmber)
        }
        Icon(
            imageVector = networkIcon,
            contentDescription = networkDesc,
            tint = networkTint,
            modifier = Modifier.size(17.dp)
        )

        val batteryIcon = when {
            status.isCharging -> Icons.Filled.BatteryChargingFull
            status.batteryPercent >= 85 -> Icons.Filled.BatteryFull
            else -> Icons.Filled.BatteryStd
        }
        val batteryTint = when {
            status.isCharging -> style.neonGreen
            status.batteryPercent <= 20 -> style.warningAmber
            else -> style.textPrimary
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = batteryIcon,
                contentDescription = stringResource(R.string.cd_battery_status),
                tint = batteryTint,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
                text = "${status.batteryPercent}%",
                style = MaterialTheme.typography.labelSmall,
                color = batteryTint,
                maxLines = 1
            )
        }

        ClockBlock(status = status, clockStyle = clockStyle, compact = compact)
    }
}

@Composable
private fun ClockBlock(
    status: SystemStatus,
    clockStyle: ClockStylePreset,
    compact: Boolean
) {
    val style = LocalPadDeskStyle.current
    when (clockStyle) {
        ClockStylePreset.COMPACT -> {
            Text(
                text = status.time24,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = style.textPrimary,
                maxLines = 1
            )
        }
        ClockStylePreset.MINIMAL_INLINE -> {
            Text(
                text = if (compact) status.time24 else "${status.dayShort} ${status.time24}",
                style = MaterialTheme.typography.labelMedium,
                color = style.textPrimary,
                maxLines = 1
            )
        }
        ClockStylePreset.DIGITAL_SECONDS -> {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = status.time24Sec,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = style.accentLight,
                    maxLines = 1
                )
                if (!compact) {
                    Text(
                        text = "${status.dayShort} · ${status.dateText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = style.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
        ClockStylePreset.TWELVE_HOUR -> {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = status.time12,
                    style = MaterialTheme.typography.labelMedium,
                    color = style.textPrimary,
                    maxLines = 1
                )
                if (!compact) {
                    Text(
                        text = status.dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = style.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
        ClockStylePreset.NEON_DUAL -> {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = status.time24,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                    fontWeight = FontWeight.Bold,
                    color = style.neonGreen,
                    maxLines = 1
                )
                if (!compact) {
                    Text(
                        text = status.dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = style.accentLight,
                        maxLines = 1
                    )
                }
            }
        }
        ClockStylePreset.WINDOWS_CLASSIC -> {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = status.time24,
                    style = MaterialTheme.typography.labelMedium,
                    color = style.textPrimary,
                    maxLines = 1
                )
                if (!compact) {
                    Text(
                        text = status.dateText,
                        style = MaterialTheme.typography.labelSmall,
                        color = style.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
