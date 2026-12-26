package com.example.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import com.example.R

enum class SystemToolType(
    val id: String,
    val labelRes: Int
) {
    COMPUTER(id = "sys_computer", labelRes = R.string.tool_computer),
    DOCUMENTS(id = "sys_documents", labelRes = R.string.tool_documents),
    NETWORK(id = "sys_network", labelRes = R.string.tool_network),
    RECYCLE_BIN(id = "sys_recycle_bin", labelRes = R.string.tool_recycle_bin),
    TOOLS_FOLDER(id = "sys_tools_folder", labelRes = R.string.tool_tools_folder),
    CONTROL_PANEL(id = "sys_control_panel", labelRes = R.string.tool_control_panel),
    TERMINAL(id = "sys_terminal", labelRes = R.string.tool_terminal),
    TASK_MANAGER(id = "sys_task_manager", labelRes = R.string.tool_task_manager),
    ADRENO_GRAPHICS(id = "sys_adreno", labelRes = R.string.tool_adreno),
    PERSONALIZE(id = "sys_personalize", labelRes = R.string.tool_personalize),
    SETTINGS(id = "sys_settings", labelRes = R.string.tool_settings),
    GAME_MODE(id = "sys_game_mode", labelRes = R.string.tool_game_mode),
    SYSTEM_UI(id = "sys_system_ui", labelRes = R.string.tool_system_ui),
    NOTIFICATIONS(id = "sys_notifications", labelRes = R.string.tool_notifications),
    APPS(id = "sys_apps", labelRes = R.string.tool_apps),
    GAMES_FOLDER(id = "sys_games_folder", labelRes = R.string.tool_games_folder)
}

enum class ControlPanelCategory(val title: String) {
    DISPLAY("Ekran"),
    NETWORK("Ağ"),
    SOUND("Ses"),
    BATTERY("Pil"),
    ADRENO("Adreno Grafik"),
    SYSTEM_UI("Sistem UI"),
    APPS("Uygulamalar"),
    SYSTEM("Sistem")
}

enum class Win11SettingsCategory(val id: String, val title: String) {
    SYSTEM("system", "Sistem"),
    DISPLAY("display", "Ekran & Hz"),
    APPEARANCE("appearance", "Tema & Simge"),
    TYPOGRAPHY("typography", "Yazı Tipi"),
    DESKTOP("desktop", "Masaüstü"),
    APPS_WINDOW("apps", "Pencere Modu"),
    GAME_MODE("game", "Oyun Modu"),
    SYSTEM_UI("sysui", "Sistem UI & ADB"),
    KEYBOARD("keyboard", "Ekran Klavyesi"),
    LAUNCHER("launcher", "Varsayılan Başlatıcı"),
    ABOUT("about", "Hakkında")
}

enum class ActionCenterTab {
    QUICK,
    NOTIFICATIONS
}

@Immutable
sealed interface ShortcutTarget {
    data class SystemTool(val tool: SystemToolType) : ShortcutTarget
    data class AndroidApp(val packageName: String, val activityName: String) : ShortcutTarget
    data class DesktopFile(val path: String, val isDirectory: Boolean) : ShortcutTarget
}

@Immutable
data class DesktopShortcut(
    val id: String,
    val originalLabel: String,
    val label: String,
    val target: ShortcutTarget,
    val appIcon: ImageBitmap? = null,
    val customTintHex: Long? = null,
    val customIconUri: String? = null
)

@Immutable
data class DesktopWindow(
    val id: String,
    val title: String,
    val tool: SystemToolType,
    val xDp: Float = 80f,
    val yDp: Float = 40f,
    val widthDp: Float = 720f,
    val heightDp: Float = 450f,
    val snapMode: WindowSnapMode = WindowSnapMode.FREE,
    val isMinimized: Boolean = false,
    val zIndex: Int = 0,
    val initialCategory: ControlPanelCategory? = null,
    val initialSettingsCategory: Win11SettingsCategory? = null,
    val initialTerminalCommand: String? = null
)

@Immutable
data class TaskbarItem(
    val id: String,
    val label: String,
    val target: ShortcutTarget,
    val appIcon: ImageBitmap? = null,
    val isMinimized: Boolean = false,
    val isFocused: Boolean = false,
    val isBackgroundApp: Boolean = false,
    val packageName: String? = null
)

enum class NetworkType {
    WIFI,
    CELLULAR,
    ETHERNET,
    OFFLINE
}

@Immutable
data class SystemStatus(
    val time24: String = "00:00",
    val time24Sec: String = "00:00:00",
    val time12: String = "12:00 AM",
    val dateText: String = "01.01.2026",
    val dayShort: String = "Cum",
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val batteryTempC: Float = 0f,
    val networkType: NetworkType = NetworkType.OFFLINE,
    val isWifiEnabled: Boolean = false,
    val wifiSsid: String = "",
    val ipAddress: String = "",
    val refreshRateHz: Int = 60,
    val supportedRefreshRates: List<Int> = listOf(60, 90, 120, 144)
)

@Immutable
data class NotificationItem(
    val id: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestampText: String,
    val isSystem: Boolean
)

@Immutable
data class TrashItem(
    val path: String,
    val name: String,
    val originalPath: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val deletedAtMs: Long
)

@Immutable
data class ClipboardPayload(
    val label: String,
    val shortcut: DesktopShortcut? = null,
    val filePath: String? = null,
    val isCut: Boolean = false
)

@Immutable
data class UndoAction(
    val description: String,
    val restore: () -> Unit
)

@Immutable
data class ContextMenuState(
    val xPx: Float,
    val yPx: Float,
    val targetShortcut: DesktopShortcut? = null
)

enum class StartMenuTab {
    HOME,
    APPS,
    POWER
}

@Immutable
data class TerminalLine(
    val id: Long,
    val text: String,
    val kind: Kind = Kind.OUTPUT
) {
    enum class Kind { COMMAND, OUTPUT, ERROR, SYSTEM }
}

enum class TerminalMode(val displayName: String) {
    SHELL("Android Shell"),
    TERMUX("Termux (Gömülü)"),
    GUIDE("Kablosuz ADB")
}

@Immutable
data class ProcessInfoItem(
    val packageName: String,
    val label: String,
    val pid: Int,
    val memoryMb: Float,
    val importanceLabel: String
)

@Immutable
data class TelemetrySnapshot(
    val ramUsedMb: Long = 0,
    val ramTotalMb: Long = 1,
    val ramHistory: List<Float> = emptyList(),
    val rxKbps: Float = 0f,
    val txKbps: Float = 0f,
    val netHistory: List<Float> = emptyList(),
    val cpuPercent: Float? = null,
    val cpuFreqSummary: String = "",
    val gpuPercent: Float? = null,
    val gpuStatusNote: String = "ADB / Shizuku bağlı değil",
    val batteryTempC: Float = 0f,
    val cpuTempC: Float? = null,
    val fpsEstimate: Int = 0,
    val overheatWarning: Boolean = false,
    val processes: List<ProcessInfoItem> = emptyList()
)

@Immutable
data class DesktopUiState(
    val settings: PersonalizationSettings = PersonalizationSettings(),
    val installedApps: List<DesktopShortcut> = emptyList(),
    val desktopFiles: List<DesktopShortcut> = emptyList(),
    val desktopShortcuts: List<DesktopShortcut> = emptyList(),
    val toolsFolderShortcuts: List<DesktopShortcut> = emptyList(),
    val gamesFolderShortcuts: List<DesktopShortcut> = emptyList(),
    val trashItems: List<TrashItem> = emptyList(),
    val selectedShortcutId: String? = null,
    val openWindows: List<DesktopWindow> = emptyList(),
    val taskbarItems: List<TaskbarItem> = emptyList(),
    val backgroundApps: List<DesktopShortcut> = emptyList(),
    val isStartMenuOpen: Boolean = false,
    val startMenuTab: StartMenuTab = StartMenuTab.HOME,
    val startSearchQuery: String = "",
    val isSearchFlyoutOpen: Boolean = false,
    val globalSearchQuery: String = "",
    val isActionCenterOpen: Boolean = false,
    val actionCenterTab: ActionCenterTab = ActionCenterTab.QUICK,
    val isAeroPeekActive: Boolean = false,
    val isKeyboardOpen: Boolean = false,
    val isCtrlAltDelOpen: Boolean = false,
    val isDefaultLauncher: Boolean = false,
    val isFreeformSystemEnabled: Boolean = false,
    val notifications: List<NotificationItem> = emptyList(),
    val inAppNotifications: List<NotificationItem> = emptyList(),
    val clipboardHistory: List<String> = emptyList(),
    val contextMenu: ContextMenuState? = null,
    val clipboard: ClipboardPayload? = null,
    val canUndo: Boolean = false,
    val systemStatus: SystemStatus = SystemStatus(),
    val statusMessage: String? = null,
    val isLoadingApps: Boolean = true,
    val shizukuAvailable: Boolean = false,
    val shizukuPermissionGranted: Boolean = false,
    val adbState: com.example.data.AdbConnectionState = com.example.data.AdbConnectionState(),
    val termuxInstalled: Boolean = false,
    val terminalMode: TerminalMode = TerminalMode.SHELL,
    val terminalLines: List<TerminalLine> = emptyList(),
    val terminalHistory: List<String> = emptyList(),
    val isTerminalRunning: Boolean = false,
    val telemetry: TelemetrySnapshot = TelemetrySnapshot(),
    val lastRamSaverNote: String = "Henüz çalışmadı",
    val renameDialogTarget: DesktopShortcut? = null,
    val iconEditDialogTarget: DesktopShortcut? = null,
    val withAppDialogTarget: DesktopShortcut? = null,
    val newItemDialogType: NewItemType? = null
)

enum class NewItemType(val title: String) {
    FOLDER("Yeni Klasör"),
    TEXT_FILE("Metin Belgesi (.txt)"),
    ARCHIVE("Arşiv (.zip)"),
    SHORTCUT("Özel Masaüstü Kısayolu")
}
