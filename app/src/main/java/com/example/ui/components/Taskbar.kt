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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ClockStylePreset
import com.example.model.NetworkType
import com.example.model.PersonalizationSettings
import com.example.model.ShortcutTarget
import com.example.model.SystemStatus
import com.example.model.SystemToolType
import com.example.model.TaskbarItem
import com.example.ui.theme.LocalPadDeskStyle

private val DEFAULT_PINNED_TOOLS = listOf(
    SystemToolType.DOCUMENTS,
    SystemToolType.TOOLS_FOLDER,
    SystemToolType.TERMINAL,
    SystemToolType.GAME_MODE,
    SystemToolType.PERSONALIZE,
    SystemToolType.SYSTEM_UI,
    SystemToolType.SETTINGS
)

private data class TaskbarSlot(
    val id: String,
    val label: String,
    val tool: SystemToolType?,
    val openItem: TaskbarItem?,
    val badgeCount: Int = 0
)

/**
 * Windows 11-inspired translucent dark-navy Taskbar matching the user's attached reference:
 * - Frameless Start button (Android neon logo)
 * - Rounded Search pill ("Ara")
 * - Overlapping Task View icon
 * - Clean icon-only pinned + open apps row with tiny centered pill/dot indicators & badges
 * - Compact right system tray (Keyboard, Notifications, Hz, Wi-Fi, Battery, Clock, Aero Peek)
 */
@Composable
fun Taskbar(
    isStartMenuOpen: Boolean,
    isActionCenterOpen: Boolean,
    isKeyboardOpen: Boolean,
    isAeroPeekActive: Boolean,
    notificationCount: Int,
    settings: PersonalizationSettings,
    items: List<TaskbarItem>,
    systemStatus: SystemStatus,
    onStartClick: () -> Unit,
    onSearchClick: () -> Unit = onStartClick,
    onPinnedToolClick: (SystemToolType) -> Unit = {},
    onItemClick: (String) -> Unit,
    onKeyboardClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onActionCenterClick: () -> Unit,
    onAeroPeekClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current

    val slots = remember(items, notificationCount) {
        val openByTool = items.mapNotNull { item ->
            val tool = (item.target as? ShortcutTarget.SystemTool)?.tool ?: return@mapNotNull null
            tool to item
        }.toMap()
        val pinnedIds = DEFAULT_PINNED_TOOLS.map { it.id }.toSet()
        val pinnedSlots = DEFAULT_PINNED_TOOLS.map { tool ->
            val open = openByTool[tool]
            TaskbarSlot(
                id = tool.id,
                label = open?.label ?: tool.name,
                tool = tool,
                openItem = open,
                badgeCount = 0
            )
        }
        val extraOpenSlots = items
            .filterNot { it.id in pinnedIds }
            .map { open ->
                TaskbarSlot(
                    id = open.id,
                    label = open.label,
                    tool = (open.target as? ShortcutTarget.SystemTool)?.tool,
                    openItem = open
                )
            }
        pinnedSlots + extraOpenSlots
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(style.taskbarBg)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("taskbar_container")
    ) {
        // Crisp 1dp top glass edge sheen matching Image 1
        HorizontalDivider(
            thickness = 1.dp,
            color = if (style.isLight) Color(0xFFCBD5E1) else Color(0xFF3E5A82).copy(alpha = 0.65f)
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp)
        ) {
            val isCompactPortrait = maxWidth < 680.dp

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left/Center-Primary Cluster: Start + Search Pill + Task View + Icon-only Row
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompactPortrait) 4.dp else 6.dp)
                ) {
                    StartTaskbarButton(
                        isActive = isStartMenuOpen,
                        onClick = onStartClick
                    )

                    if (isCompactPortrait) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (style.isLight) Color(0xFFE2E8F0) else Color(0xFF24354F).copy(alpha = 0.85f))
                                .clickable(onClick = onSearchClick)
                                .testTag("taskbar_search_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = style.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    } else {
                        // Windows 11 Search Pill ("Ara") matching Image 1
                        Row(
                            modifier = Modifier
                                .height(36.dp)
                                .widthIn(min = 168.dp, max = 216.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (style.isLight) Color(0xFFFFFFFF).copy(alpha = 0.88f)
                                    else Color(0xFF23344D).copy(alpha = 0.88f)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (style.isLight) Color(0xFFCBD5E1) else Color(0xFF42597A).copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable(onClick = onSearchClick)
                                .padding(horizontal = 13.dp)
                                .testTag("taskbar_search_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = style.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Ara",
                                style = MaterialTheme.typography.bodyMedium,
                                color = style.textSecondary,
                                maxLines = 1
                            )
                        }
                    }

                    // Task View overlapping squares icon matching Image 1
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isAeroPeekActive) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable(onClick = onAeroPeekClick)
                            .testTag("taskbar_task_view_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        FluentTaskViewIcon(
                            size = 24.dp,
                            contentDescription = "Görev Görünümü"
                        )
                    }

                    // Clean icon-only pinned + open apps row with tiny pill/dot indicators
                    LazyRow(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.Start),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(items = slots, key = { it.id }) { slot ->
                            TaskbarFluentIconButton(
                                slot = slot,
                                onClick = {
                                    if (slot.openItem != null) {
                                        onItemClick(slot.openItem.id)
                                    } else if (slot.tool != null) {
                                        onPinnedToolClick(slot.tool)
                                    }
                                }
                            )
                        }
                    }
                }

                // Right Cluster: Keyboard + Notifications + Tray + Clock + Aero Peek strip
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isKeyboardOpen) style.accent.copy(alpha = 0.25f) else Color.Transparent)
                            .clickable(onClick = onKeyboardClick)
                            .testTag("taskbar_keyboard_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Keyboard,
                            contentDescription = stringResource(R.string.cd_keyboard_toggle),
                            tint = if (isKeyboardOpen) style.neonGreen else style.textSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onNotificationsClick)
                            .testTag("taskbar_notifications_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Notifications,
                            contentDescription = stringResource(R.string.cd_notifications),
                            tint = if (notificationCount > 0) style.accentLight else style.textSecondary,
                            modifier = Modifier.size(19.dp)
                        )
                        if (notificationCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 7.dp, end = 6.dp)
                                    .size(17.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF8CD2FF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (notificationCount > 9) "9+" else "$notificationCount",
                                    color = Color(0xFF0A1E33),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    SystemTray(
                        status = systemStatus,
                        clockStyle = settings.clockStyle,
                        gameMode = settings.gameModeEnabled,
                        isActionCenterOpen = isActionCenterOpen,
                        compact = isCompactPortrait,
                        onClick = onActionCenterClick
                    )

                    // Thin right Aero Peek / Show Desktop strip
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(48.dp)
                            .padding(vertical = 8.dp, horizontal = 3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (isAeroPeekActive) style.accentLight
                                else style.borderInactive.copy(alpha = 0.55f)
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
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) Color.White.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag("start_button"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_taskbar_android_start),
            contentDescription = stringResource(R.string.cd_start_button),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(40.dp)
                .scale(if (isActive) 1.07f else 1.0f)
        )
    }
}

@Composable
private fun TaskbarFluentIconButton(
    slot: TaskbarSlot,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    val isFocused = slot.openItem?.isFocused == true
    val isOpen = slot.openItem != null

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isFocused) Color.White.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(if (isOpen) "taskbar_item_${slot.id}" else "taskbar_pin_${slot.id}"),
        contentAlignment = Alignment.Center
    ) {
        if (slot.tool != null) {
            SystemToolBadge(
                tool = slot.tool,
                containerSize = 30.dp,
                iconSize = 20.dp,
                contentDescription = stringResource(R.string.cd_taskbar_item) + ": " + slot.label
            )
        } else {
            val icon = slot.openItem?.appIcon
            if (icon != null) {
                Image(
                    bitmap = icon,
                    contentDescription = slot.label,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                )
            }
        }

        // Notification badge matching Image 1's crisp circular badge style
        if (slot.badgeCount > 0) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF93D5FF)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (slot.badgeCount > 9) "9+" else "${slot.badgeCount}",
                    color = Color(0xFF0A1E33),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Windows 11 tiny centered indicator dot/pill beneath icon (Image 1)
        if (isOpen) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 3.dp)
                    .width(if (isFocused) 16.dp else 6.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (isFocused) Color(0xFF60B2FF)
                        else Color(0xFF8CA4C4).copy(alpha = 0.85f)
                    )
            )
        }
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
    val shape = RoundedCornerShape(8.dp)

    Row(
        modifier = Modifier
            .height(48.dp)
            .clip(shape)
            .background(if (isActionCenterOpen) Color.White.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 6.dp else 9.dp)
            .testTag("system_tray"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 9.dp)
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
            modifier = Modifier.size(16.dp)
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
                modifier = Modifier.size(16.dp)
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
