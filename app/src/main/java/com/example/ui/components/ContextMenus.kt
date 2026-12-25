package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Window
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.model.ContextMenuState
import com.example.model.ControlPanelCategory
import com.example.model.DesktopShortcut
import com.example.model.IconSizePreset
import com.example.model.NewItemType
import com.example.model.PersonalizationSettings
import com.example.model.ScreenRotationMode
import com.example.model.ShortcutTarget
import com.example.model.SortOrder
import com.example.model.SystemToolType
import com.example.ui.theme.LocalPadDeskStyle
import kotlin.math.roundToInt

private enum class DesktopSubMenu { NONE, VIEW, SORT, NEW, ROTATE, TOOLS, POWER }

@Composable
fun PadDeskContextMenu(
    state: ContextMenuState,
    settings: PersonalizationSettings,
    canPaste: Boolean,
    canUndo: Boolean,
    areaWidthPx: Float,
    areaHeightPx: Float,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit,
    onPaste: () -> Unit,
    onUndo: () -> Unit,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onOpenNewItem: (NewItemType) -> Unit,
    onOpenSystemTool: (SystemToolType, ControlPanelCategory?) -> Unit,
    onPowerAction: (String) -> Unit,
    onOpenShortcut: (DesktopShortcut, Boolean?) -> Unit,
    onOpenInTerminal: (DesktopShortcut) -> Unit,
    onOpenWith: (DesktopShortcut) -> Unit,
    onCopy: (DesktopShortcut, Boolean) -> Unit,
    onRename: (DesktopShortcut) -> Unit,
    onEditIcon: (DesktopShortcut) -> Unit,
    onHide: (DesktopShortcut) -> Unit,
    onAppInfo: (String) -> Unit,
    onUninstall: (String) -> Unit,
    onTogglePinDesktop: (String) -> Unit = {},
    onToggleToolsFolder: (String) -> Unit = {},
    onMoveFileToTrash: (DesktopShortcut) -> Unit = {}
) {
    val style = LocalPadDeskStyle.current
    var subMenu by remember(state) { mutableStateOf(DesktopSubMenu.NONE) }

    val menuWidthPx = 660f
    val clampedX = state.xPx.coerceIn(12f, (areaWidthPx - menuWidthPx).coerceAtLeast(12f))
    val clampedY = state.yPx.coerceIn(12f, (areaHeightPx - 880f).coerceAtLeast(12f))

    Box(
        modifier = Modifier
            .offset { IntOffset(clampedX.roundToInt(), clampedY.roundToInt()) }
            .testTag("pc_context_menu")
    ) {
        AeroGlassBox(
            modifier = Modifier.width(248.dp),
            cornerRadius = 10.dp,
            backgroundColor = style.panelBg.copy(alpha = 0.96f),
            borderColor = style.borderActive
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 6.dp)
            ) {
                val target = state.targetShortcut
                if (target != null) {
                    val isApp = target.target is ShortcutTarget.AndroidApp
                    val isFile = target.target is ShortcutTarget.DesktopFile
                    MenuActionRow(Icons.AutoMirrored.Filled.OpenInNew, "Aç") { onOpenShortcut(target, null) }
                    if (isApp) {
                        MenuActionRow(Icons.Filled.Window, "Pencere Modunda (Freeform) Aç") { onOpenShortcut(target, true) }
                        MenuActionRow(Icons.Filled.Fullscreen, "Tam Ekran Aç") { onOpenShortcut(target, false) }
                        MenuActionRow(Icons.Filled.Terminal, "Terminal ile Aç", style.neonGreen) { onOpenInTerminal(target) }
                        MenuActionRow(Icons.Filled.OpenWith, "Birlikte Aç…") { onOpenWith(target) }
                    }
                    MenuDivider()
                    MenuActionRow(Icons.Filled.ContentCut, "Kes") { onCopy(target, true) }
                    MenuActionRow(Icons.Filled.ContentCopy, "Kopyala") { onCopy(target, false) }
                    MenuActionRow(Icons.Filled.DriveFileRenameOutline, "Adını Değiştir") { onRename(target) }
                    MenuActionRow(Icons.Filled.Image, "Simgesini Değiştir") { onEditIcon(target) }
                    if (isApp) {
                        val isPinned = target.id in settings.customDesktopPinnedIds
                        val isInTools = target.id in settings.customToolsFolderIds
                        MenuActionRow(Icons.Filled.GridView, if (isPinned) "Masaüstünden Kaldır" else "Masaüstüne Sabitle") {
                            onDismiss()
                            onTogglePinDesktop(target.id)
                        }
                        MenuActionRow(Icons.Filled.Folder, if (isInTools) "Araçlar'dan Çıkar" else "Araçlar Klasörüne Ekle") {
                            onDismiss()
                            onToggleToolsFolder(target.id)
                        }
                    }
                    MenuDivider()
                    if (isFile) {
                        MenuActionRow(Icons.Filled.Delete, "Çöp Kutusuna Taşı", style.closeRed) {
                            onDismiss()
                            onMoveFileToTrash(target)
                        }
                    }
                    if (target.target is ShortcutTarget.AndroidApp) {
                        MenuActionRow(Icons.Filled.Info, "Uygulama Bilgisi") {
                            onDismiss()
                            onAppInfo(target.target.packageName)
                        }
                        MenuActionRow(Icons.Filled.Delete, "Kaldır", style.closeRed) {
                            onDismiss()
                            onUninstall(target.target.packageName)
                        }
                    }
                    MenuActionRow(Icons.Filled.VisibilityOff, "Masaüstünden Gizle") { onHide(target) }
                } else {
                    when (subMenu) {
                        DesktopSubMenu.NONE -> {
                            MenuSubRow(Icons.Filled.GridView, "Görünüm") { subMenu = DesktopSubMenu.VIEW }
                            MenuSubRow(Icons.Filled.SortByAlpha, "Sıralama Ölçütü") { subMenu = DesktopSubMenu.SORT }
                            MenuActionRow(Icons.Filled.Refresh, "Yenile") { onDismiss(); onRefresh() }
                            MenuDivider()
                            MenuActionRow(Icons.Filled.ContentPaste, if (canPaste) "Yapıştır / Kısayolu Yapıştır" else "Yapıştır (Pano boş)") { onPaste() }
                            MenuActionRow(Icons.AutoMirrored.Filled.Undo, if (canUndo) "Geri Al" else "Geri Al (Yok)") { onUndo() }
                            MenuDivider()
                            MenuSubRow(Icons.Filled.AddBox, "Yeni") { subMenu = DesktopSubMenu.NEW }
                            MenuDivider()
                            MenuActionRow(Icons.Filled.DisplaySettings, "Görüntü Ayarları") { onOpenSystemTool(SystemToolType.CONTROL_PANEL, ControlPanelCategory.DISPLAY) }
                            MenuSubRow(Icons.Filled.ScreenRotation, "Ekranı Döndür") { subMenu = DesktopSubMenu.ROTATE }
                            MenuActionRow(Icons.Filled.Memory, "Adreno Grafik Özellikleri", style.neonGreen) { onOpenSystemTool(SystemToolType.ADRENO_GRAPHICS, null) }
                            MenuActionRow(
                                Icons.Filled.SportsEsports,
                                if (settings.gameModeEnabled) "Oyun Modu: AÇIK" else "Oyun Modu: KAPALI",
                                if (settings.gameModeEnabled) style.neonGreen else style.textPrimary
                            ) {
                                onUpdateSettings { it.copy(gameModeEnabled = !it.gameModeEnabled) }
                                onDismiss()
                            }
                            MenuSubRow(Icons.Filled.Build, "Sistem Araçları") { subMenu = DesktopSubMenu.TOOLS }
                            MenuDivider()
                            MenuActionRow(Icons.Filled.Palette, "Kişiselleştir (Tema & Simge)", style.accentLight) { onOpenSystemTool(SystemToolType.PERSONALIZE, null) }
                            MenuSubRow(Icons.Filled.PowerSettingsNew, "Kapat Seçenekleri", style.closeRed) { subMenu = DesktopSubMenu.POWER }
                        }
                        DesktopSubMenu.VIEW -> {
                            BackToMainRow { subMenu = DesktopSubMenu.NONE }
                            IconSizePreset.entries.forEach { preset ->
                                MenuActionRow(Icons.Filled.GridView, "${if (settings.iconSize == preset) "✓ " else ""}${preset.displayName} simgeler") {
                                    onUpdateSettings { it.copy(iconSize = preset) }; onDismiss()
                                }
                            }
                            MenuDivider()
                            MenuActionRow(Icons.Filled.GridView, "${if (settings.autoAlignIcons) "✓ " else ""}Otomatik düzenle") {
                                onUpdateSettings { it.copy(autoAlignIcons = !it.autoAlignIcons) }; onDismiss()
                            }
                            MenuActionRow(Icons.Filled.Description, "${if (settings.showDesktopLabels) "✓ " else ""}Masaüstü etiketleri") {
                                onUpdateSettings { it.copy(showDesktopLabels = !it.showDesktopLabels) }; onDismiss()
                            }
                            MenuActionRow(Icons.Filled.Window, "${if (settings.glassEnabled) "✓ " else ""}Aero Glass (Buzlu Cam)") {
                                onUpdateSettings { it.copy(glassEnabled = !it.glassEnabled) }; onDismiss()
                            }
                            MenuActionRow(Icons.Filled.DisplaySettings, "${if (settings.showDesktopClockWidget) "✓ " else ""}Masaüstü saat aracı") {
                                onUpdateSettings { it.copy(showDesktopClockWidget = !it.showDesktopClockWidget) }; onDismiss()
                            }
                        }
                        DesktopSubMenu.SORT -> {
                            BackToMainRow { subMenu = DesktopSubMenu.NONE }
                            SortOrder.entries.forEach { order ->
                                MenuActionRow(Icons.Filled.SortByAlpha, "${if (settings.sortOrder == order) "✓ " else ""}${order.displayName}") {
                                    onUpdateSettings { it.copy(sortOrder = order) }; onDismiss()
                                }
                            }
                        }
                        DesktopSubMenu.NEW -> {
                            BackToMainRow { subMenu = DesktopSubMenu.NONE }
                            MenuActionRow(Icons.Filled.Folder, "Yeni Klasör", style.folderAmber) { onOpenNewItem(NewItemType.FOLDER) }
                            MenuActionRow(Icons.Filled.Description, "Metin Belgesi (.txt)") { onOpenNewItem(NewItemType.TEXT_FILE) }
                            MenuActionRow(Icons.Filled.Archive, "Arşiv (.zip)") { onOpenNewItem(NewItemType.ARCHIVE) }
                            MenuActionRow(Icons.AutoMirrored.Filled.OpenInNew, "Özel Masaüstü Kısayolu") { onOpenNewItem(NewItemType.SHORTCUT) }
                        }
                        DesktopSubMenu.ROTATE -> {
                            BackToMainRow { subMenu = DesktopSubMenu.NONE }
                            ScreenRotationMode.entries.forEach { rot ->
                                MenuActionRow(Icons.Filled.ScreenRotation, "${if (settings.rotationMode == rot) "✓ " else ""}${rot.displayName}") {
                                    onUpdateSettings { it.copy(rotationMode = rot) }; onDismiss()
                                }
                            }
                        }
                        DesktopSubMenu.TOOLS -> {
                            BackToMainRow { subMenu = DesktopSubMenu.NONE }
                            MenuActionRow(Icons.Filled.Folder, "Belgeler (Dosya Yöneticisi)", style.folderAmber) { onOpenSystemTool(SystemToolType.DOCUMENTS, null) }
                            MenuActionRow(Icons.Filled.DisplaySettings, "Denetim Masası") { onOpenSystemTool(SystemToolType.CONTROL_PANEL, null) }
                            MenuActionRow(Icons.Filled.Terminal, "Komut Penceresi (Termux/Shell)", style.neonGreen) { onOpenSystemTool(SystemToolType.TERMINAL, null) }
                            MenuActionRow(Icons.Filled.Memory, "Görev Yöneticisi") { onOpenSystemTool(SystemToolType.TASK_MANAGER, null) }
                            MenuActionRow(Icons.Filled.Palette, "Kişiselleştir") { onOpenSystemTool(SystemToolType.PERSONALIZE, null) }
                        }
                        DesktopSubMenu.POWER -> {
                            BackToMainRow { subMenu = DesktopSubMenu.NONE }
                            MenuActionRow(Icons.Filled.Refresh, "Masaüstünü Yenile") { onPowerAction("reload") }
                            MenuActionRow(Icons.Filled.Window, "Ekranı Kilitle") { onPowerAction("lock") }
                            MenuActionRow(Icons.Filled.Refresh, "Yeniden Başlat", style.warningAmber) { onPowerAction("restart") }
                            MenuActionRow(Icons.Filled.PowerSettingsNew, "Kapat", style.closeRed) { onPowerAction("shutdown") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BackToMainRow(onClick: () -> Unit) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("← Geri", style = MaterialTheme.typography.labelMedium, color = style.accentLight)
    }
    MenuDivider()
}

@Composable
private fun MenuActionRow(
    icon: ImageVector,
    label: String,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint ?: style.textSecondary, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = tint ?: style.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MenuSubRow(
    icon: ImageVector,
    label: String,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint ?: style.textSecondary, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = tint ?: style.textPrimary, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = style.textMuted, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp),
        color = LocalPadDeskStyle.current.borderInactive.copy(alpha = 0.65f)
    )
}
