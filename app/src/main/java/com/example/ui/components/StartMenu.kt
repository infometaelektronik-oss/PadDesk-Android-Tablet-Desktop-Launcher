package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DesktopShortcut
import com.example.model.ShortcutTarget
import com.example.model.StartMenuTab
import com.example.model.SystemToolType
import com.example.ui.theme.LocalPadDeskStyle

/**
 * Start Menu styled faithfully after the user's 2nd attached design:
 * Neon green Android mascot peeking from behind the left edge, glowing electric-blue bordered
 * Aero Glass navy panel, bright blue active "Ana Sayfa" row with chevrons, plus embedded
 * Control Panel, Command Window, Files, Task Manager, Personalize, Settings, Apps & Power.
 */
@Composable
fun StartMenuOverlay(
    tab: StartMenuTab,
    searchQuery: String,
    installedApps: List<DesktopShortcut>,
    shizukuReady: Boolean,
    isCompactPortrait: Boolean,
    onSelectTab: (StartMenuTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenTool: (SystemToolType) -> Unit,
    onLaunchApp: (DesktopShortcut) -> Unit,
    onAppContextMenu: (DesktopShortcut, Float, Float) -> Unit,
    onPowerAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current
    val panelWidth = if (isCompactPortrait) 340.dp else 640.dp
    val panelHeight = if (isCompactPortrait) 500.dp else 440.dp

    Box(
        modifier = modifier
            .padding(start = if (isCompactPortrait) 8.dp else 28.dp, bottom = 10.dp)
            .widthIn(max = panelWidth + 56.dp)
            .testTag("start_menu_overlay")
    ) {
        // Peeking neon-green Android mascot behind left edge (only in landscape/wide mode for clarity)
        if (!isCompactPortrait) {
            Image(
                painter = painterResource(id = R.drawable.ic_start_menu_mascot),
                contentDescription = stringResource(R.string.cd_mascot_android),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(190.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = (-18).dp, y = (-12).dp)
            )
        }

        // Main Aero Glass / Neon bordered Start Menu panel
        AeroGlassBox(
            modifier = Modifier
                .padding(start = if (isCompactPortrait) 0.dp else 72.dp)
                .width(panelWidth)
                .height(panelHeight),
            cornerRadius = 16.dp,
            backgroundColor = style.panelBg,
            borderColor = style.borderActive
        ) {
            Row(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
                // Left navigation rail matching Image 2 rows
                Column(
                    modifier = Modifier
                        .width(if (isCompactPortrait) 156.dp else 224.dp)
                        .fillMaxHeight()
                        .padding(vertical = 12.dp, horizontal = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StartMenuRow(
                        label = stringResource(R.string.start_home),
                        icon = Icons.Filled.Home,
                        iconTint = if (tab == StartMenuTab.HOME) Color.White else style.accentLight,
                        isSelected = tab == StartMenuTab.HOME,
                        onClick = { onSelectTab(StartMenuTab.HOME) },
                        testTag = "start_nav_home"
                    )
                    StartMenuRow(
                        label = stringResource(R.string.start_apps),
                        icon = Icons.Filled.Apps,
                        iconTint = style.accentLight,
                        isSelected = tab == StartMenuTab.APPS,
                        onClick = { onSelectTab(StartMenuTab.APPS) },
                        testTag = "start_nav_apps"
                    )
                    StartMenuRow(
                        label = stringResource(R.string.start_files),
                        icon = Icons.Filled.Folder,
                        iconTint = style.folderAmber,
                        isSelected = false,
                        onClick = { onOpenTool(SystemToolType.DOCUMENTS) },
                        testTag = "start_nav_files"
                    )
                    StartMenuRow(
                        label = stringResource(R.string.start_control_panel),
                        icon = Icons.Filled.Tune,
                        iconTint = style.accentLight,
                        isSelected = false,
                        onClick = { onOpenTool(SystemToolType.CONTROL_PANEL) },
                        testTag = "start_nav_control_panel"
                    )
                    StartMenuRow(
                        label = stringResource(R.string.start_terminal),
                        icon = Icons.Filled.Terminal,
                        iconTint = style.neonGreen,
                        isSelected = false,
                        onClick = { onOpenTool(SystemToolType.TERMINAL) },
                        testTag = "start_nav_terminal"
                    )
                    StartMenuRow(
                        label = stringResource(R.string.start_task_manager),
                        icon = Icons.Filled.MonitorHeart,
                        iconTint = style.accentLight,
                        isSelected = false,
                        onClick = { onOpenTool(SystemToolType.TASK_MANAGER) },
                        testTag = "start_nav_task_manager"
                    )

                    Spacer(modifier = Modifier.weight(1f))
                    HorizontalDivider(color = style.borderInactive.copy(alpha = 0.65f))
                    Spacer(modifier = Modifier.height(4.dp))

                    StartMenuRow(
                        label = stringResource(R.string.start_personalize),
                        icon = Icons.Filled.Palette,
                        iconTint = Color(0xFF9C8CFF),
                        isSelected = false,
                        onClick = { onOpenTool(SystemToolType.PERSONALIZE) },
                        testTag = "start_nav_personalize"
                    )
                    StartMenuRow(
                        label = stringResource(R.string.start_settings),
                        icon = Icons.Filled.Settings,
                        iconTint = style.textSecondary,
                        isSelected = false,
                        onClick = { onOpenTool(SystemToolType.SETTINGS) },
                        testTag = "start_nav_settings"
                    )
                    StartMenuRow(
                        label = stringResource(R.string.start_power),
                        icon = Icons.Filled.PowerSettingsNew,
                        iconTint = style.closeRed,
                        isSelected = tab == StartMenuTab.POWER,
                        onClick = { onSelectTab(StartMenuTab.POWER) },
                        testTag = "start_nav_power"
                    )
                }

                // Vertical separator
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(style.borderInactive.copy(alpha = 0.65f))
                )

                // Right dynamic pane: Home / Apps / Power
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(14.dp)
                ) {
                    if (tab != StartMenuTab.POWER) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                onSearchChange(it)
                                if (it.isNotBlank() && tab == StartMenuTab.HOME) onSelectTab(StartMenuTab.APPS)
                            },
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.start_search_hint),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = style.textMuted
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = stringResource(R.string.cd_search),
                                    tint = style.accentLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = style.borderActive,
                                unfocusedBorderColor = style.borderInactive,
                                focusedTextColor = style.textPrimary,
                                unfocusedTextColor = style.textPrimary,
                                cursorColor = style.accentLight
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("start_search_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    when (tab) {
                        StartMenuTab.HOME -> StartHomePane(
                            recentApps = installedApps.filter { it.target is ShortcutTarget.AndroidApp }.take(10),
                            onOpenTool = onOpenTool,
                            onLaunchApp = onLaunchApp,
                            onSeeAll = { onSelectTab(StartMenuTab.APPS) }
                        )
                        StartMenuTab.APPS -> {
                            val filtered = installedApps.filter {
                                searchQuery.isBlank() || it.label.contains(searchQuery, ignoreCase = true)
                            }
                            StartAppsListPane(
                                apps = filtered,
                                onLaunchApp = onLaunchApp,
                                onAppContextMenu = onAppContextMenu
                            )
                        }
                        StartMenuTab.POWER -> StartPowerPane(
                            shizukuReady = shizukuReady,
                            onPowerAction = onPowerAction
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StartMenuRow(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val style = LocalPadDeskStyle.current
    val shape = RoundedCornerShape(10.dp)
    val bg = if (isSelected) style.accent else Color.Transparent
    val textColor = if (isSelected) Color.White else style.textPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(shape)
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = if (isSelected) Color.White else style.textMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun StartHomePane(
    recentApps: List<DesktopShortcut>,
    onOpenTool: (SystemToolType) -> Unit,
    onLaunchApp: (DesktopShortcut) -> Unit,
    onSeeAll: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    Column(modifier = Modifier.fillMaxWidth().fillMaxHeight()) {
        Text(
            text = "Hızlı Sistem Araçları",
            style = MaterialTheme.typography.labelMedium,
            color = style.accentLight
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                SystemToolType.CONTROL_PANEL to "Denetim",
                SystemToolType.TERMINAL to "Terminal",
                SystemToolType.ADRENO_GRAPHICS to "Adreno"
            ).forEach { (tool, short) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(style.windowHeaderInactive.copy(alpha = 0.65f))
                        .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp))
                        .clickable { onOpenTool(tool) }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SystemToolBadge(tool = tool, containerSize = 36.dp, iconSize = 20.dp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(short, style = MaterialTheme.typography.labelSmall, color = style.textPrimary, maxLines = 1)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Yüklü Uygulamalar", style = MaterialTheme.typography.labelMedium, color = style.accentLight)
            Text(
                text = "Tümü →",
                style = MaterialTheme.typography.labelSmall,
                color = style.textSecondary,
                modifier = Modifier
                    .clickable(onClick = onSeeAll)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(recentApps.distinctBy { it.id }, key = { it.id }) { app ->
                StartAppItemRow(app = app, onClick = { onLaunchApp(app) }, onContextMenu = { _, _ -> })
            }
        }
    }
}

@Composable
private fun StartAppsListPane(
    apps: List<DesktopShortcut>,
    onLaunchApp: (DesktopShortcut) -> Unit,
    onAppContextMenu: (DesktopShortcut, Float, Float) -> Unit
) {
    val style = LocalPadDeskStyle.current
    if (apps.isEmpty()) {
        Box(modifier = Modifier.fillMaxWidth().fillMaxHeight(), contentAlignment = Alignment.Center) {
            Text("Eşleşen uygulama bulunamadı.", style = MaterialTheme.typography.bodyMedium, color = style.textMuted)
        }
        return
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        items(apps.distinctBy { it.id }, key = { it.id }) { app ->
            StartAppItemRow(
                app = app,
                onClick = { onLaunchApp(app) },
                onContextMenu = { x, y -> onAppContextMenu(app, x, y) }
            )
        }
    }
}

@Composable
private fun StartAppItemRow(
    app: DesktopShortcut,
    onClick: () -> Unit,
    onContextMenu: (Float, Float) -> Unit
) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .pointerInput(app.id) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent()
                        if (ev.type == PointerEventType.Press && ev.buttons.isSecondaryPressed) {
                            val pos = ev.changes.firstOrNull()?.position
                            if (pos != null) onContextMenu(pos.x, pos.y)
                        }
                    }
                }
            }
            .pointerInput(app.id) {
                detectTapGestures(
                    onTap = { onClick() },
                    onLongPress = { offset -> onContextMenu(offset.x, offset.y) }
                )
            }
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (val t = app.target) {
            is ShortcutTarget.SystemTool -> SystemToolBadge(tool = t.tool, containerSize = 32.dp, iconSize = 18.dp)
            is ShortcutTarget.AndroidApp -> {
                app.appIcon?.let {
                    Image(
                        bitmap = it,
                        contentDescription = app.label,
                        modifier = Modifier.size(32.dp).clip(RoundedCornerShape(7.dp))
                    )
                }
            }
            is ShortcutTarget.DesktopFile -> Unit
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyMedium,
            color = style.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun StartPowerPane(
    shizukuReady: Boolean,
    onPowerAction: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.start_power),
            style = MaterialTheme.typography.titleMedium,
            color = style.textPrimary
        )
        Text(
            text = if (shizukuReady) {
                "Shizuku aktif — kapatma, yeniden başlatma ve kilit komutları doğrudan çalışır."
            } else {
                "Kapatma ve yeniden başlatma için Shizuku izni gerekir. Masaüstü yenileme her zaman çalışır."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (shizukuReady) style.neonGreen else style.textSecondary
        )
        Spacer(modifier = Modifier.height(4.dp))
        PowerButton(Icons.Filled.Refresh, stringResource(R.string.power_reload), style.accentLight) {
            onPowerAction("reload")
        }
        PowerButton(Icons.Filled.Lock, stringResource(R.string.power_lock), style.accentLight) {
            onPowerAction("lock")
        }
        PowerButton(Icons.Filled.RestartAlt, stringResource(R.string.power_restart), style.warningAmber) {
            onPowerAction("restart")
        }
        PowerButton(Icons.Filled.PowerSettingsNew, stringResource(R.string.power_shutdown), style.closeRed) {
            onPowerAction("shutdown")
        }
    }
}

@Composable
private fun PowerButton(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(style.windowHeaderInactive.copy(alpha = 0.72f))
            .border(1.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = style.textPrimary)
    }
}
