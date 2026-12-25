package com.example.ui.windows

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsEthernet
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FileRepository
import com.example.model.DesktopShortcut
import com.example.model.NetworkType
import com.example.model.PersonalizationSettings
import com.example.model.ShortcutTarget
import com.example.model.SystemStatus
import com.example.model.SystemToolType
import com.example.model.Win11SettingsCategory
import com.example.ui.components.SystemToolBadge
import com.example.ui.theme.LocalPadDeskStyle

private enum class HubSection(val label: String) {
    APPS("Uygulamalar"),
    FILES("Dosyalar"),
    NETWORK("Ağ"),
    SETTINGS("Ayarlar")
}

private enum class AppsFilter(val label: String) {
    ALL("Tümü"),
    ANDROID("Uygulamalar"),
    SYSTEM("Sistem")
}

private val CORE_HUB_TOOLS = listOf(
    SystemToolType.DOCUMENTS,
    SystemToolType.COMPUTER,
    SystemToolType.TERMINAL,
    SystemToolType.TASK_MANAGER,
    SystemToolType.PERSONALIZE,
    SystemToolType.GAME_MODE,
    SystemToolType.ADRENO_GRAPHICS,
    SystemToolType.CONTROL_PANEL,
    SystemToolType.SYSTEM_UI,
    SystemToolType.TOOLS_FOLDER
)

@Composable
fun AppsHubWindow(
    installedApps: List<DesktopShortcut>,
    settings: PersonalizationSettings,
    status: SystemStatus,
    isDefaultLauncher: Boolean,
    isFreeformSystemEnabled: Boolean,
    shizukuReady: Boolean,
    fileRepo: FileRepository,
    onOpenShortcut: (DesktopShortcut) -> Unit,
    onShortcutContextMenu: (DesktopShortcut, Float, Float) -> Unit,
    onOpenTool: (SystemToolType) -> Unit,
    onOpenSettingsCategory: (Win11SettingsCategory) -> Unit,
    onApplyRefreshRate: (Int) -> Unit,
    onRefreshAll: () -> Unit,
    onToast: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    var activeSection by remember { mutableStateOf(HubSection.APPS) }

    val paneBg = if (style.isLight) {
        Color.Black.copy(alpha = 0.035f)
    } else {
        Color.White.copy(alpha = 0.055f)
    }
    val paneBorder = if (style.isLight) {
        Color.Black.copy(alpha = 0.07f)
    } else {
        Color.White.copy(alpha = 0.08f)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isCompact = maxWidth < 540.dp
        val railWidth = if (isCompact) 136.dp else 188.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Left seamless translucent navigation rail (matching reference screenshot)
            Column(
                modifier = Modifier
                    .width(railWidth)
                    .fillMaxHeight()
                    .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HubRailItem(
                    label = HubSection.APPS.label,
                    icon = if (activeSection == HubSection.APPS) Icons.Filled.GridView else Icons.Outlined.GridView,
                    selected = activeSection == HubSection.APPS,
                    modifier = Modifier.testTag("apps_hub_tab_apps"),
                    onClick = { activeSection = HubSection.APPS }
                )
                HubRailItem(
                    label = HubSection.FILES.label,
                    icon = Icons.Outlined.Folder,
                    selected = activeSection == HubSection.FILES,
                    modifier = Modifier.testTag("apps_hub_tab_files"),
                    onClick = { activeSection = HubSection.FILES }
                )
                HubRailItem(
                    label = HubSection.NETWORK.label,
                    icon = if (activeSection == HubSection.NETWORK) Icons.Filled.Language else Icons.Outlined.Language,
                    selected = activeSection == HubSection.NETWORK,
                    modifier = Modifier.testTag("apps_hub_tab_network"),
                    onClick = { activeSection = HubSection.NETWORK }
                )
                HubRailItem(
                    label = HubSection.SETTINGS.label,
                    icon = if (activeSection == HubSection.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                    selected = activeSection == HubSection.SETTINGS,
                    modifier = Modifier.testTag("apps_hub_tab_settings"),
                    onClick = { activeSection = HubSection.SETTINGS }
                )

                Spacer(modifier = Modifier.weight(1f))

                HorizontalDivider(
                    color = if (style.isLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.08f),
                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 6.dp)
                )

                HubRailItem(
                    label = "Araçlar",
                    icon = Icons.Outlined.Layers,
                    selected = false,
                    onClick = { onOpenTool(SystemToolType.TOOLS_FOLDER) }
                )
                HubRailItem(
                    label = "Çöp Kutusu",
                    icon = Icons.Outlined.Delete,
                    selected = false,
                    onClick = { onOpenTool(SystemToolType.RECYCLE_BIN) }
                )
            }

            // Right rounded frosted content pane nested inside the dark Mica frame
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topStart = 14.dp))
                    .background(paneBg)
                    .border(
                        width = 1.dp,
                        color = paneBorder,
                        shape = RoundedCornerShape(topStart = 14.dp)
                    )
            ) {
                when (activeSection) {
                    HubSection.APPS -> AppsGridPane(
                        installedApps = installedApps,
                        isCompact = isCompact,
                        onOpenShortcut = onOpenShortcut,
                        onShortcutContextMenu = onShortcutContextMenu,
                        onRefresh = onRefreshAll
                    )
                    HubSection.FILES -> FileManagerWindow(
                        fileRepo = fileRepo,
                        onDesktopFilesChanged = onRefreshAll,
                        onToast = onToast
                    )
                    HubSection.NETWORK -> NetworkQuickPane(
                        status = status,
                        onOpenFullNetwork = { onOpenTool(SystemToolType.NETWORK) },
                        onRefresh = onRefreshAll,
                        onToast = onToast
                    )
                    HubSection.SETTINGS -> SettingsQuickPane(
                        settings = settings,
                        status = status,
                        isDefaultLauncher = isDefaultLauncher,
                        isFreeformSystemEnabled = isFreeformSystemEnabled,
                        shizukuReady = shizukuReady,
                        onApplyRefreshRate = onApplyRefreshRate,
                        onOpenSettingsCategory = onOpenSettingsCategory,
                        onOpenFullSettings = { onOpenTool(SystemToolType.SETTINGS) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HubRailItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    val activeBg = if (style.isLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.09f)
    val indicatorColor = if (style.isLight) style.accent else Color(0xFF4FC3F7)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) activeBg else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.CenterStart
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 2.dp)
                    .width(3.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(indicatorColor)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) style.textPrimary else style.textSecondary,
                modifier = Modifier.size(19.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal
                ),
                color = if (selected) style.textPrimary else style.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AppsGridPane(
    installedApps: List<DesktopShortcut>,
    isCompact: Boolean,
    onOpenShortcut: (DesktopShortcut) -> Unit,
    onShortcutContextMenu: (DesktopShortcut, Float, Float) -> Unit,
    onRefresh: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    var searchQuery by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(AppsFilter.ALL) }
    var sortAscending by remember { mutableStateOf(true) }

    val systemShortcuts = remember(installedApps) {
        CORE_HUB_TOOLS.map { tool ->
            DesktopShortcut(
                id = tool.id,
                originalLabel = "",
                label = "",
                target = ShortcutTarget.SystemTool(tool)
            )
        }
    }

    // Resolve localized labels cleanly once per recomposition
    val resolvedSystemShortcuts = systemShortcuts.map { sc ->
        val tool = (sc.target as ShortcutTarget.SystemTool).tool
        val text = stringResource(tool.labelRes)
        sc.copy(originalLabel = text, label = text)
    }

    val displayedItems = remember(resolvedSystemShortcuts, installedApps, searchQuery, filter, sortAscending) {
        val base = when (filter) {
            AppsFilter.ALL -> resolvedSystemShortcuts + installedApps
            AppsFilter.ANDROID -> installedApps
            AppsFilter.SYSTEM -> resolvedSystemShortcuts
        }
        val filtered = if (searchQuery.isBlank()) {
            base
        } else {
            val q = searchQuery.trim()
            base.filter { it.label.contains(q, ignoreCase = true) }
        }
        if (sortAscending) {
            filtered.sortedBy { it.label.lowercase() }
        } else {
            filtered.sortedByDescending { it.label.lowercase() }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Compact Windows 11 toolbar: search pill + filters + sort + refresh
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Rounded translucent search pill
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (style.isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f))
                    .border(
                        width = 1.dp,
                        color = if (style.isLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Ara",
                    tint = style.textMuted,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Uygulama ara…",
                            style = MaterialTheme.typography.bodySmall,
                            color = style.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = style.textPrimary,
                            fontSize = 13.sp,
                            fontFamily = MaterialTheme.typography.bodySmall.fontFamily
                        ),
                        cursorBrush = SolidColor(style.accentLight),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("apps_hub_search_input")
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { searchQuery = "" },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Aramayı temizle",
                            tint = style.textSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (!isCompact) {
                AppsFilter.entries.forEach { entry ->
                    val selected = filter == entry
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { filter = entry },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(32.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        selected && style.isLight -> style.accent.copy(alpha = 0.16f)
                                        selected -> Color(0xFF4FC3F7).copy(alpha = 0.18f)
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) Color(0xFF4FC3F7).copy(alpha = 0.45f)
                                    else Color.White.copy(alpha = if (style.isLight) 0f else 0.08f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = entry.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (selected) style.textPrimary else style.textSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            IconButton(
                onClick = { sortAscending = !sortAscending },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.SortByAlpha,
                    contentDescription = if (sortAscending) "Z-A sırala" else "A-Z sırala",
                    tint = if (sortAscending) style.textSecondary else style.accentLight,
                    modifier = Modifier.size(19.dp)
                )
            }

            IconButton(
                onClick = onRefresh,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Yenile",
                    tint = style.textSecondary,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // Compact filter row when window is narrow
        if (isCompact) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppsFilter.entries.forEach { entry ->
                    val selected = filter == entry
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { filter = entry },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    if (selected) Color(0xFF4FC3F7).copy(alpha = 0.20f)
                                    else Color.White.copy(alpha = if (style.isLight) 0.0f else 0.06f)
                                )
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = entry.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) style.textPrimary else style.textSecondary
                            )
                        }
                    }
                }
            }
        }

        if (displayedItems.isEmpty()) {
            // Clean empty state with clear button
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = style.textMuted.copy(alpha = 0.6f),
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "“$searchQuery” için sonuç bulunamadı",
                    style = MaterialTheme.typography.bodyMedium,
                    color = style.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        searchQuery = ""
                        filter = AppsFilter.ALL
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Aramayı Temizle", color = style.accentLight)
                }
            }
        } else {
            // Airy spacious adaptive grid matching the reference screenshot
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 100.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(displayedItems, key = { it.id }) { item ->
                    HubAppTile(
                        shortcut = item,
                        onOpen = { onOpenShortcut(item) },
                        onContextMenu = { x, y -> onShortcutContextMenu(item, x, y) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HubAppTile(
    shortcut: DesktopShortcut,
    onOpen: () -> Unit,
    onContextMenu: (Float, Float) -> Unit
) {
    val style = LocalPadDeskStyle.current
    var tileOrigin by remember { mutableStateOf(Offset.Zero) }
    val hoverBg = if (style.isLight) Color.Black.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.06f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .onGloballyPositioned { coords ->
                tileOrigin = coords.positionInWindow()
            }
            .pointerInput(shortcut.id) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                            val pos = event.changes.firstOrNull()?.position ?: Offset.Zero
                            onContextMenu(tileOrigin.x + pos.x, tileOrigin.y + pos.y)
                        }
                    }
                }
            }
            .combinedClickable(
                onClick = onOpen,
                onLongClick = { onContextMenu(tileOrigin.x + 28f, tileOrigin.y + 28f) }
            )
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (val target = shortcut.target) {
            is ShortcutTarget.SystemTool -> {
                SystemToolBadge(
                    tool = target.tool,
                    containerSize = 52.dp,
                    iconSize = 28.dp,
                    tintOverride = shortcut.customTintHex,
                    contentDescription = shortcut.label
                )
            }
            is ShortcutTarget.AndroidApp -> {
                val bmp = shortcut.appIcon
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = shortcut.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(hoverBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shortcut.label.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = style.accentLight
                        )
                    }
                }
            }
            is ShortcutTarget.DesktopFile -> {
                SystemToolBadge(
                    tool = SystemToolType.DOCUMENTS,
                    containerSize = 52.dp,
                    iconSize = 28.dp,
                    contentDescription = shortcut.label
                )
            }
        }

        Text(
            text = shortcut.label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, lineHeight = 15.sp),
            color = style.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun NetworkQuickPane(
    status: SystemStatus,
    onOpenFullNetwork: () -> Unit,
    onRefresh: () -> Unit,
    onToast: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val context = LocalContext.current

    fun openAndroidAction(action: String, fallbackLabel: String) {
        try {
            val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            onToast("$fallbackLabel açılamadı.")
        }
    }

    val (icon, title, subtitle, tint) = when (status.networkType) {
        NetworkType.WIFI -> QuadNet(
            Icons.Filled.Wifi,
            status.wifiSsid.ifBlank { "Wi-Fi Bağlı" },
            "Kablosuz ağ bağlantısı etkin",
            Color(0xFF4FC3F7)
        )
        NetworkType.CELLULAR -> QuadNet(
            Icons.Filled.SignalCellularAlt,
            "Mobil Veri",
            "Hücresel bağlantı etkin",
            style.neonGreen
        )
        NetworkType.ETHERNET -> QuadNet(
            Icons.Filled.SettingsEthernet,
            "Ethernet",
            "Kablolu bağlantı etkin",
            Color(0xFF4FC3F7)
        )
        NetworkType.OFFLINE -> QuadNet(
            Icons.Filled.WifiOff,
            "Çevrimdışı",
            "Aktif ağ bağlantısı bulunamadı",
            style.warningAmber
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ağ & Bağlantı",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = style.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onRefresh, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Refresh, "Yenile", tint = style.textSecondary)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (style.isLight) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.06f))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = if (style.isLight) 0.1f else 0.08f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, null, tint = tint, modifier = Modifier.size(24.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(title, style = MaterialTheme.typography.titleSmall, color = style.textPrimary)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = style.textSecondary)
                    if (status.ipAddress.isNotBlank()) {
                        Text(
                            text = "IP: ${status.ipAddress}",
                            style = MaterialTheme.typography.labelSmall,
                            color = style.textMuted
                        )
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickActionTile(
                    title = "Wi-Fi Ayarları",
                    subtitle = "Ağları yönet",
                    icon = Icons.Filled.Wifi,
                    modifier = Modifier.weight(1f)
                ) { openAndroidAction(Settings.ACTION_WIFI_SETTINGS, "Wi-Fi ayarları") }

                QuickActionTile(
                    title = "Ağ & İnternet",
                    subtitle = "Sistem ayarları",
                    icon = Icons.Filled.Tune,
                    modifier = Modifier.weight(1f)
                ) { openAndroidAction(Settings.ACTION_WIRELESS_SETTINGS, "Ağ ayarları") }
            }
        }

        item {
            Button(
                onClick = onOpenFullNetwork,
                colors = ButtonDefaults.buttonColors(containerColor = style.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Gelişmiş Ağ Panelini Aç")
            }
        }
    }
}

@Composable
private fun SettingsQuickPane(
    settings: PersonalizationSettings,
    status: SystemStatus,
    isDefaultLauncher: Boolean,
    isFreeformSystemEnabled: Boolean,
    shizukuReady: Boolean,
    onApplyRefreshRate: (Int) -> Unit,
    onOpenSettingsCategory: (Win11SettingsCategory) -> Unit,
    onOpenFullSettings: () -> Unit
) {
    val style = LocalPadDeskStyle.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Hızlı Ayarlar",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = style.textPrimary
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickStatusCard(
                    title = "Varsayılan Başlatıcı",
                    value = if (isDefaultLauncher) "Etkin" else "Ayarla",
                    ok = isDefaultLauncher,
                    modifier = Modifier.weight(1f)
                ) { onOpenSettingsCategory(Win11SettingsCategory.LAUNCHER) }

                QuickStatusCard(
                    title = "Pencere Modu",
                    value = if (isFreeformSystemEnabled) "Freeform Açık" else "Yapılandır",
                    ok = isFreeformSystemEnabled,
                    modifier = Modifier.weight(1f)
                ) { onOpenSettingsCategory(Win11SettingsCategory.APPS_WINDOW) }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (style.isLight) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.06f))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = if (style.isLight) 0.1f else 0.08f),
                        RoundedCornerShape(14.dp)
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Speed, null, tint = Color(0xFF4FC3F7), modifier = Modifier.size(18.dp))
                    Text(
                        text = "Ekran Yenileme Hızı (${status.refreshRateHz} Hz)",
                        style = MaterialTheme.typography.titleSmall,
                        color = style.textPrimary
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    status.supportedRefreshRates.forEach { hz ->
                        val active = status.refreshRateHz == hz
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) Color(0xFF4FC3F7).copy(alpha = 0.22f)
                                    else Color.White.copy(alpha = if (style.isLight) 0.05f else 0.06f)
                                )
                                .border(
                                    1.dp,
                                    if (active) Color(0xFF4FC3F7) else Color.White.copy(alpha = 0.08f),
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onApplyRefreshRate(hz) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$hz Hz",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (active) style.textPrimary else style.textSecondary
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                QuickActionTile(
                    title = "Tema & Simge",
                    subtitle = settings.themePreset.displayName,
                    icon = Icons.Filled.Tune,
                    modifier = Modifier.weight(1f)
                ) { onOpenSettingsCategory(Win11SettingsCategory.APPEARANCE) }

                QuickActionTile(
                    title = "Sistem UI",
                    subtitle = if (shizukuReady) "Shizuku bağlı" else "İzin gerekli",
                    icon = Icons.Filled.Settings,
                    modifier = Modifier.weight(1f)
                ) { onOpenSettingsCategory(Win11SettingsCategory.SYSTEM_UI) }
            }
        }

        item {
            Button(
                onClick = onOpenFullSettings,
                colors = ButtonDefaults.buttonColors(containerColor = style.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Filled.Settings, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tüm Ayarları Aç")
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (style.isLight) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.06f))
            .border(
                1.dp,
                Color.White.copy(alpha = if (style.isLight) 0.1f else 0.08f),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, null, tint = Color(0xFF4FC3F7), modifier = Modifier.size(20.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = style.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun QuickStatusCard(
    title: String,
    value: String,
    ok: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = modifier
            .height(68.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (style.isLight) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.06f))
            .border(
                1.dp,
                Color.White.copy(alpha = if (style.isLight) 0.1f else 0.08f),
                RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = if (ok) Icons.Filled.CheckCircle else Icons.Filled.Warning,
            contentDescription = null,
            tint = if (ok) style.neonGreen else style.warningAmber,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = style.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

private data class QuadNet(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val tint: Color
)
