package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewCompact
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AdbConnectionPhase
import com.example.data.AdbConnectionState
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
    SystemToolType.TERMINAL,
    SystemToolType.GAME_MODE,
    SystemToolType.TASK_MANAGER,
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
 * Slim Windows 11-style Taskbar preserving the exact desktop layout across landscape and portrait:
 * - Larger frameless transparent Android Start logo (only place with a large Android logo)
 * - Dedicated Search pill ("Ara") that launches the standalone SearchFlyout
 * - Overlapping Task View icon
 * - Pinned + ALL open & running background apps (tap to focus, right-click/long-press to close)
 * - System tray with live Wireless ADB status dot, Hz, Wi-Fi, battery, clock/date, Aero Peek
 * - Right-click / long-press on taskbar opens Taskbar Settings + Small Taskbar Buttons toggle
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Taskbar(
    isStartMenuOpen: Boolean,
    isSearchOpen: Boolean = false,
    isActionCenterOpen: Boolean,
    isKeyboardOpen: Boolean,
    isAeroPeekActive: Boolean,
    notificationCount: Int,
    settings: PersonalizationSettings,
    items: List<TaskbarItem>,
    systemStatus: SystemStatus,
    adbState: AdbConnectionState = AdbConnectionState(),
    onStartClick: () -> Unit,
    onSearchClick: () -> Unit = onStartClick,
    onPinnedToolClick: (SystemToolType) -> Unit = {},
    onItemClick: (String) -> Unit,
    onCloseTaskbarItem: (TaskbarItem) -> Unit = {},
    onToggleSmallButtons: () -> Unit = {},
    onOpenTaskbarSettings: () -> Unit = {},
    onKeyboardClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onActionCenterClick: () -> Unit,
    onAeroPeekClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current
    var showTaskbarMenu by remember { mutableStateOf(false) }

    val small = settings.taskbarSmallButtons
    val barHeight: Dp = if (small) 38.dp else 44.dp
    val startLogoSize: Dp = if (small) 35.dp else 42.dp
    val itemIconSize: Dp = if (small) 22.dp else 26.dp

    val slots = remember(items, notificationCount) {
        val openByTool = items.mapNotNull { item ->
            if (item.isBackgroundApp) return@mapNotNull null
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
                openItem = open
            )
        }
        val extraOpenSlots = items
            .filterNot { !it.isBackgroundApp && it.id in pinnedIds }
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
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent()
                        if (ev.type == PointerEventType.Press && ev.buttons.isSecondaryPressed) {
                            showTaskbarMenu = true
                        }
                    }
                }
            }
            .combinedClickable(
                onClick = {},
                onLongClick = { showTaskbarMenu = true }
            )
            .testTag("taskbar_container")
    ) {
        HorizontalDivider(
            thickness = 1.dp,
            color = if (style.isLight) Color(0xFFCBD5E1) else Color(0xFF3E5A82).copy(alpha = 0.65f)
        )

        Box(modifier = Modifier.fillMaxWidth()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight)
                    .padding(horizontal = 6.dp)
            ) {
                // Keep exact Windows layout in both portrait and landscape by scaling pill width only
                val searchPillWidth = (maxWidth * 0.20f).coerceIn(88.dp, 196.dp)

                Row(
                    modifier = Modifier.fillMaxWidth().height(barHeight),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left cluster: Big transparent Start logo + Search pill + Task View + open/background apps
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(if (small) 3.dp else 5.dp)
                    ) {
                        StartTaskbarButton(
                            isActive = isStartMenuOpen,
                            logoSize = startLogoSize,
                            barHeight = barHeight,
                            onClick = onStartClick
                        )

                        // Windows 11 Search Pill ("Ara") — opens dedicated SearchFlyout
                        Row(
                            modifier = Modifier
                                .height(if (small) 28.dp else 32.dp)
                                .width(searchPillWidth)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        isSearchOpen -> style.accent.copy(alpha = 0.28f)
                                        style.isLight -> Color(0xFFFFFFFF).copy(alpha = 0.88f)
                                        else -> Color(0xFF23344D).copy(alpha = 0.88f)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSearchOpen) style.accentLight else if (style.isLight) Color(0xFFCBD5E1) else Color(0xFF42597A).copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable(onClick = onSearchClick)
                                .padding(horizontal = 10.dp)
                                .testTag("taskbar_search_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = stringResource(R.string.cd_search),
                                tint = if (isSearchOpen) style.accentLight else style.textSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Ara",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSearchOpen) style.textPrimary else style.textSecondary,
                                maxLines = 1
                            )
                        }

                        // Task View button
                        Box(
                            modifier = Modifier
                                .width(if (small) 34.dp else 40.dp)
                                .height(barHeight)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isAeroPeekActive) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                                .clickable(onClick = onAeroPeekClick)
                                .testTag("taskbar_task_view_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            FluentTaskViewIcon(
                                size = if (small) 18.dp else 21.dp,
                                contentDescription = "Görev Görünümü"
                            )
                        }

                        // Pinned + ALL open & running background apps
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.Start),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            items(items = slots, key = { it.id }) { slot ->
                                TaskbarFluentIconButton(
                                    slot = slot,
                                    barHeight = barHeight,
                                    iconSize = itemIconSize,
                                    onClick = {
                                        if (slot.openItem != null) {
                                            onItemClick(slot.openItem.id)
                                        } else if (slot.tool != null) {
                                            onPinnedToolClick(slot.tool)
                                        }
                                    },
                                    onClose = {
                                        slot.openItem?.let { onCloseTaskbarItem(it) }
                                    }
                                )
                            }
                        }
                    }

                    // Right cluster: Keyboard + Notifications + Wireless ADB dot + System Tray + Aero Peek
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(if (small) 32.dp else 38.dp)
                                .height(barHeight)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isKeyboardOpen) style.accent.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable(onClick = onKeyboardClick)
                                .testTag("taskbar_keyboard_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Keyboard,
                                contentDescription = stringResource(R.string.cd_keyboard_toggle),
                                tint = if (isKeyboardOpen) style.neonGreen else style.textSecondary,
                                modifier = Modifier.size(if (small) 16.dp else 18.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(if (small) 32.dp else 38.dp)
                                .height(barHeight)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onNotificationsClick)
                                .testTag("taskbar_notifications_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Notifications,
                                contentDescription = stringResource(R.string.cd_notifications),
                                tint = if (notificationCount > 0) style.accentLight else style.textSecondary,
                                modifier = Modifier.size(if (small) 15.dp else 17.dp)
                            )
                            if (notificationCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(top = 5.dp, end = 4.dp)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF8CD2FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (notificationCount > 9) "9+" else "$notificationCount",
                                        color = Color(0xFF0A1E33),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        SystemTray(
                            status = systemStatus,
                            clockStyle = settings.clockStyle,
                            gameMode = settings.gameModeEnabled,
                            adbState = adbState,
                            isActionCenterOpen = isActionCenterOpen,
                            small = small,
                            barHeight = barHeight,
                            onClick = onActionCenterClick
                        )

                        // Aero Peek / Show Desktop strip
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(barHeight)
                                .padding(vertical = 8.dp, horizontal = 2.dp)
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

            // Right-click / long-press Taskbar Context Menu
            DropdownMenu(
                expanded = showTaskbarMenu,
                onDismissRequest = { showTaskbarMenu = false },
                containerColor = style.panelBg
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            if (settings.taskbarSmallButtons) "Küçük görev çubuğu düğmeleri: Açık" else "Küçük görev çubuğu düğmeleri: Kapalı",
                            color = style.textPrimary
                        )
                    },
                    leadingIcon = { Icon(Icons.Filled.ViewCompact, null, tint = style.accentLight) },
                    onClick = {
                        showTaskbarMenu = false
                        onToggleSmallButtons()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Görev çubuğu ayarları", color = style.textPrimary) },
                    leadingIcon = { Icon(Icons.Filled.Settings, null, tint = style.accentLight) },
                    onClick = {
                        showTaskbarMenu = false
                        onOpenTaskbarSettings()
                    }
                )
            }
        }
    }
}

@Composable
private fun StartTaskbarButton(
    isActive: Boolean,
    logoSize: Dp,
    barHeight: Dp,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(logoSize + 8.dp)
            .height(barHeight)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isActive) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag("start_button"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_taskbar_android_start),
            contentDescription = stringResource(R.string.cd_start_button),
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(logoSize)
                .scale(if (isActive) 1.06f else 1.0f)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskbarFluentIconButton(
    slot: TaskbarSlot,
    barHeight: Dp,
    iconSize: Dp,
    onClick: () -> Unit,
    onClose: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    val isFocused = slot.openItem?.isFocused == true
    val isOpen = slot.openItem != null
    val isBgApp = slot.openItem?.isBackgroundApp == true
    var showMenu by remember { mutableStateOf(false) }

    Box {
        Box(
            modifier = Modifier
                .width(iconSize + 14.dp)
                .height(barHeight)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isFocused) Color.White.copy(alpha = 0.14f) else Color.Transparent)
                .pointerInput(slot.id, isOpen) {
                    if (!isOpen) return@pointerInput
                    awaitPointerEventScope {
                        while (true) {
                            val ev = awaitPointerEvent()
                            if (ev.type == PointerEventType.Press && ev.buttons.isSecondaryPressed) {
                                showMenu = true
                            }
                        }
                    }
                }
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { if (isOpen) showMenu = true }
                )
                .testTag(if (isOpen) "taskbar_item_${slot.id}" else "taskbar_pin_${slot.id}"),
            contentAlignment = Alignment.Center
        ) {
            if (slot.tool != null) {
                SystemToolBadge(
                    tool = slot.tool,
                    containerSize = iconSize,
                    iconSize = (iconSize * 0.68f),
                    contentDescription = stringResource(R.string.cd_taskbar_item) + ": " + slot.label
                )
            } else {
                val icon = slot.openItem?.appIcon
                if (icon != null) {
                    Image(
                        bitmap = icon,
                        contentDescription = slot.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(iconSize)
                            .clip(RoundedCornerShape(6.dp))
                    )
                }
            }

            if (isOpen) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 2.dp)
                        .width(if (isFocused) 16.dp else if (isBgApp) 8.dp else 6.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            when {
                                isFocused -> Color(0xFF60B2FF)
                                isBgApp -> style.neonGreen.copy(alpha = 0.85f)
                                else -> Color(0xFF8CA4C4).copy(alpha = 0.85f)
                            }
                        )
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            containerColor = style.panelBg
        ) {
            DropdownMenuItem(
                text = { Text("${slot.label} öne getir", color = style.textPrimary) },
                leadingIcon = { Icon(Icons.Filled.OpenInNew, null, tint = style.accentLight) },
                onClick = {
                    showMenu = false
                    onClick()
                }
            )
            DropdownMenuItem(
                text = { Text(if (isBgApp) "Zorla durdur / kapat" else "Pencereyi kapat", color = style.closeRed) },
                leadingIcon = { Icon(Icons.Filled.Close, null, tint = style.closeRed) },
                onClick = {
                    showMenu = false
                    onClose()
                }
            )
        }
    }
}

@Composable
private fun SystemTray(
    status: SystemStatus,
    clockStyle: ClockStylePreset,
    gameMode: Boolean,
    adbState: AdbConnectionState,
    isActionCenterOpen: Boolean,
    small: Boolean,
    barHeight: Dp,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    val shape = RoundedCornerShape(6.dp)
    val adbDotColor = when (adbState.phase) {
        AdbConnectionPhase.CONNECTED -> style.neonGreen
        AdbConnectionPhase.CONNECTING, AdbConnectionPhase.PAIRING, AdbConnectionPhase.AWAITING_AUTH -> style.warningAmber
        AdbConnectionPhase.ERROR -> style.closeRed
        AdbConnectionPhase.DISCONNECTED -> style.textMuted.copy(alpha = 0.55f)
    }

    Row(
        modifier = Modifier
            .height(barHeight)
            .clip(shape)
            .background(if (isActionCenterOpen) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = if (small) 5.dp else 7.dp)
            .testTag("system_tray"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (small) 5.dp else 7.dp)
    ) {
        // Live Wireless ADB status indicator dot
        Box(
            modifier = Modifier
                .size(if (small) 7.dp else 8.dp)
                .clip(CircleShape)
                .background(adbDotColor)
                .testTag("taskbar_adb_status_dot")
        )

        if (gameMode) {
            Icon(
                imageVector = Icons.Filled.SportsEsports,
                contentDescription = "Oyun Modu",
                tint = style.neonGreen,
                modifier = Modifier.size(if (small) 13.dp else 15.dp)
            )
        }

        Text(
            text = stringResource(R.string.refresh_rate_format, status.refreshRateHz),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = if (small) 9.sp else 10.sp),
            color = style.accentLight,
            maxLines = 1
        )

        Icon(
            imageVector = Icons.Filled.Tune,
            contentDescription = stringResource(R.string.cd_quick_settings),
            tint = if (isActionCenterOpen) style.accentLight else style.textSecondary,
            modifier = Modifier.size(if (small) 13.dp else 15.dp)
        )

        val (networkIcon, networkDesc, networkTint) = when {
            status.networkType == NetworkType.WIFI -> Triple(Icons.Filled.Wifi, stringResource(R.string.cd_network_wifi), style.textPrimary)
            status.networkType == NetworkType.CELLULAR -> Triple(Icons.Filled.SignalCellularAlt, stringResource(R.string.cd_network_cellular), style.textPrimary)
            status.networkType == NetworkType.ETHERNET -> Triple(Icons.Filled.Lan, stringResource(R.string.cd_network_ethernet), style.accentLight)
            status.isWifiEnabled -> Triple(Icons.Filled.Wifi, "Wi-Fi Açık (Bağlanıyor)", style.accentLight)
            else -> Triple(Icons.Filled.WifiOff, stringResource(R.string.cd_network_offline), style.warningAmber)
        }
        Icon(
            imageVector = networkIcon,
            contentDescription = networkDesc,
            tint = networkTint,
            modifier = Modifier.size(if (small) 13.dp else 15.dp)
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
                modifier = Modifier.size(if (small) 13.dp else 15.dp)
            )
            Spacer(modifier = Modifier.width(1.dp))
            Text(
                text = "${status.batteryPercent}%",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = if (small) 9.sp else 10.sp),
                color = batteryTint,
                maxLines = 1
            )
        }

        ClockBlock(status = status, clockStyle = clockStyle, small = small)
    }
}

@Composable
private fun ClockBlock(
    status: SystemStatus,
    clockStyle: ClockStylePreset,
    small: Boolean
) {
    val style = LocalPadDeskStyle.current
    val timeSize = if (small) 10.sp else 11.sp
    val dateSize = if (small) 8.sp else 9.sp
    when (clockStyle) {
        ClockStylePreset.COMPACT -> {
            Text(
                text = status.time24,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = timeSize),
                fontWeight = FontWeight.SemiBold,
                color = style.textPrimary,
                maxLines = 1
            )
        }
        ClockStylePreset.MINIMAL_INLINE -> {
            Text(
                text = "${status.dayShort} ${status.time24}",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = timeSize),
                color = style.textPrimary,
                maxLines = 1
            )
        }
        ClockStylePreset.DIGITAL_SECONDS -> {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = status.time24Sec,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = timeSize),
                    fontWeight = FontWeight.SemiBold,
                    color = style.accentLight,
                    maxLines = 1
                )
                Text(
                    text = status.dateText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = dateSize),
                    color = style.textSecondary,
                    maxLines = 1
                )
            }
        }
        ClockStylePreset.TWELVE_HOUR -> {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = status.time12,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = timeSize),
                    color = style.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = status.dateText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = dateSize),
                    color = style.textSecondary,
                    maxLines = 1
                )
            }
        }
        ClockStylePreset.NEON_DUAL -> {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = status.time24,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = (timeSize.value + 1f).sp),
                    fontWeight = FontWeight.Bold,
                    color = style.neonGreen,
                    maxLines = 1
                )
                Text(
                    text = status.dateText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = dateSize),
                    color = style.accentLight,
                    maxLines = 1
                )
            }
        }
        ClockStylePreset.WINDOWS_CLASSIC -> {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = status.time24,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = timeSize),
                    color = style.textPrimary,
                    maxLines = 1
                )
                Text(
                    text = status.dateText,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = dateSize),
                    color = style.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}
