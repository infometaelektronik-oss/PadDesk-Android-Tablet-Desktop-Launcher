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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToQueue
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DesktopShortcut
import com.example.model.ShortcutTarget
import com.example.model.StartMenuTab
import com.example.model.SystemToolType
import com.example.ui.theme.LocalPadDeskStyle

/**
 * Windows 11 Start Menu anchored flush bottom-left right above the taskbar.
 * - NO peeking Android mascot logo (kept strictly on the Start taskbar button).
 * - Same desktop layout in both landscape and portrait (scales smoothly by available width).
 * - Top search, pinned apps grid (with 1-tap Pin-to-Desktop!), recommended apps, user + power row.
 */
@Composable
fun StartMenuOverlay(
    tab: StartMenuTab,
    searchQuery: String,
    installedApps: List<DesktopShortcut>,
    pinnedDesktopIds: Set<String> = emptySet(),
    elevatedReady: Boolean,
    maxAvailableWidthDp: Float = 900f,
    onSelectTab: (StartMenuTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenTool: (SystemToolType) -> Unit,
    onLaunchApp: (DesktopShortcut) -> Unit,
    onTogglePinToDesktop: (String) -> Unit = {},
    onAppContextMenu: (DesktopShortcut, Float, Float) -> Unit,
    onPowerAction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current
    val panelWidth = (maxAvailableWidthDp - 16f).coerceIn(320f, 540f).dp
    val panelHeight = 470.dp

    AeroGlassBox(
        modifier = modifier
            .padding(start = 6.dp, bottom = 4.dp)
            .width(panelWidth)
            .height(panelHeight)
            .testTag("start_menu_overlay"),
        cornerRadius = 14.dp,
        backgroundColor = style.panelBg.copy(alpha = 0.94f),
        borderColor = style.borderActive.copy(alpha = 0.72f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top Search Bar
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
                    Icon(Icons.Filled.Search, stringResource(R.string.cd_search), tint = style.accentLight, modifier = Modifier.size(18.dp))
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = style.borderActive,
                    unfocusedBorderColor = style.borderInactive.copy(alpha = 0.6f),
                    focusedTextColor = style.textPrimary,
                    unfocusedTextColor = style.textPrimary,
                    cursorColor = style.accentLight
                ),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("start_search_input")
            )

            // Main content body
            Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) {
                when (tab) {
                    StartMenuTab.HOME -> {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // Pinned Apps header + "Tümü >"
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Sabitlenmiş", style = MaterialTheme.typography.labelLarge, color = style.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Tüm uygulamalar ›",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = style.accentLight,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onSelectTab(StartMenuTab.APPS) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            // 5-column pinned system + app tiles
                            val pinnedTools = listOf(
                                SystemToolType.COMPUTER to "Bilgisayar",
                                SystemToolType.DOCUMENTS to "Dosyalar",
                                SystemToolType.GAMES_FOLDER to "Oyunlar",
                                SystemToolType.GAME_MODE to "Oyun Modu",
                                SystemToolType.TERMINAL to "Terminal",
                                SystemToolType.TASK_MANAGER to "Görev Y.",
                                SystemToolType.TOOLS_FOLDER to "Araçlar",
                                SystemToolType.SYSTEM_UI to "ADB & UI",
                                SystemToolType.PERSONALIZE to "Tema",
                                SystemToolType.SETTINGS to "Ayarlar"
                            )
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(5),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.height(148.dp)
                            ) {
                                items(pinnedTools, key = { it.first.id }) { (tool, short) ->
                                    Column(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onOpenTool(tool) }
                                            .padding(vertical = 6.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        SystemToolBadge(tool = tool, containerSize = 34.dp, iconSize = 20.dp)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = short,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = style.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            // Recommended / Recent apps with quick "add to desktop" icon
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Önerilenler", style = MaterialTheme.typography.labelLarge, color = style.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text("Masaüstüne eklemek için + dokun", style = MaterialTheme.typography.labelSmall, color = style.textMuted)
                            }
                            val recommended = installedApps.filter { it.target is ShortcutTarget.AndroidApp }.take(6)
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(recommended.distinctBy { it.id }, key = { it.id }) { app ->
                                    StartAppItemRow(
                                        app = app,
                                        isPinned = app.id in pinnedDesktopIds,
                                        onClick = { onLaunchApp(app) },
                                        onPinClick = { onTogglePinToDesktop(app.id) },
                                        onContextMenu = { x, y -> onAppContextMenu(app, x, y) }
                                    )
                                }
                            }
                        }
                    }

                    StartMenuTab.APPS -> {
                        val filtered = installedApps.filter {
                            searchQuery.isBlank() || it.label.contains(searchQuery, ignoreCase = true)
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Tüm Uygulamalar (${filtered.size})", style = MaterialTheme.typography.labelLarge, color = style.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "‹ Geri",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = style.accentLight,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onSelectTab(StartMenuTab.HOME) }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (filtered.isEmpty()) {
                                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text("Eşleşen uygulama bulunamadı.", color = style.textMuted)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    items(filtered.distinctBy { it.id }, key = { it.id }) { app ->
                                        StartAppItemRow(
                                            app = app,
                                            isPinned = app.id in pinnedDesktopIds,
                                            onClick = { onLaunchApp(app) },
                                            onPinClick = { onTogglePinToDesktop(app.id) },
                                            onContextMenu = { x, y -> onAppContextMenu(app, x, y) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    StartMenuTab.POWER -> {
                        StartPowerPane(
                            elevatedReady = elevatedReady,
                            onBack = { onSelectTab(StartMenuTab.HOME) },
                            onPowerAction = onPowerAction
                        )
                    }
                }
            }

            // Bottom User & Power bar (Windows 11 style)
            HorizontalDivider(color = style.borderInactive.copy(alpha = 0.55f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(style.windowBg.copy(alpha = 0.52f))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(style.accent.copy(alpha = 0.25f))
                        .border(1.dp, style.accentLight.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, "Kullanıcı", tint = style.accentLight, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("PadDesk · Mi Pad 6", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, modifier = Modifier.weight(1f))

                IconButton(onClick = { onOpenTool(SystemToolType.DOCUMENTS) }) {
                    Icon(Icons.Filled.Folder, "Dosyalar", tint = style.folderAmber, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onOpenTool(SystemToolType.TERMINAL) }) {
                    Icon(Icons.Filled.Terminal, "Terminal", tint = style.neonGreen, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onOpenTool(SystemToolType.GAME_MODE) }) {
                    Icon(Icons.Filled.SportsEsports, "Oyun Modu", tint = style.accentLight, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { onOpenTool(SystemToolType.SETTINGS) }) {
                    Icon(Icons.Filled.Settings, "Ayarlar", tint = style.textSecondary, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = { onSelectTab(if (tab == StartMenuTab.POWER) StartMenuTab.HOME else StartMenuTab.POWER) },
                    modifier = Modifier.testTag("start_nav_power")
                ) {
                    Icon(Icons.Filled.PowerSettingsNew, stringResource(R.string.start_power), tint = style.closeRed, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun StartAppItemRow(
    app: DesktopShortcut,
    isPinned: Boolean,
    onClick: () -> Unit,
    onPinClick: () -> Unit,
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
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        when (val t = app.target) {
            is ShortcutTarget.SystemTool -> SystemToolBadge(tool = t.tool, containerSize = 30.dp, iconSize = 18.dp)
            is ShortcutTarget.AndroidApp -> {
                app.appIcon?.let {
                    Image(
                        bitmap = it,
                        contentDescription = app.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(30.dp).clip(RoundedCornerShape(7.dp))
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
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = onPinClick) {
            Icon(
                imageVector = Icons.Filled.AddToQueue,
                contentDescription = if (isPinned) "Masaüstünden kaldır" else "Masaüstüne ekle",
                tint = if (isPinned) style.neonGreen else style.textMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun StartPowerPane(
    elevatedReady: Boolean,
    onBack: () -> Unit,
    onPowerAction: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(stringResource(R.string.start_power), style = MaterialTheme.typography.titleMedium, color = style.textPrimary)
            Text(
                text = "‹ Geri",
                style = MaterialTheme.typography.labelSmall,
                color = style.accentLight,
                modifier = Modifier.clickable(onClick = onBack).padding(6.dp)
            )
        }
        Text(
            text = if (elevatedReady) {
                "Kablosuz ADB / Shizuku aktif — kapatma, yeniden başlatma ve kilit komutları doğrudan çalışır."
            } else {
                "Kapatma ve yeniden başlatma için Kablosuz ADB veya Shizuku gerekir. Masaüstü yenileme her zaman çalışır."
            },
            style = MaterialTheme.typography.bodySmall,
            color = if (elevatedReady) style.neonGreen else style.textSecondary
        )
        PowerButton(Icons.Filled.Refresh, stringResource(R.string.power_reload), style.accentLight) { onPowerAction("reload") }
        PowerButton(Icons.Filled.Lock, stringResource(R.string.power_lock), style.accentLight) { onPowerAction("lock") }
        PowerButton(Icons.Filled.RestartAlt, stringResource(R.string.power_restart), style.warningAmber) { onPowerAction("restart") }
        PowerButton(Icons.Filled.PowerSettingsNew, stringResource(R.string.power_shutdown), style.closeRed) { onPowerAction("shutdown") }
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
