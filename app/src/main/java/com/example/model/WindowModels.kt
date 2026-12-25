package com.example.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import com.example.R

enum class SystemToolType(
    val id: String,
    val labelRes: Int
) {
    DOCUMENTS(id = "sys_documents", labelRes = R.string.tool_documents),
    CONTROL_PANEL(id = "sys_control_panel", labelRes = R.string.tool_control_panel),
    TERMINAL(id = "sys_terminal", labelRes = R.string.tool_terminal),
    TASK_MANAGER(id = "sys_task_manager", labelRes = R.string.tool_task_manager),
    ADRENO_GRAPHICS(id = "sys_adreno", labelRes = R.string.tool_adreno),
    PERSONALIZE(id = "sys_personalize", labelRes = R.string.tool_personalize),
    SETTINGS(id = "sys_settings", labelRes = R.string.tool_settings)
}

enum class ControlPanelCategory(val title: String) {
    DISPLAY("Ekran"),
    NETWORK("Ağ"),
    SOUND("Ses"),
    BATTERY("Pil"),
    ADRENO("Adreno Grafik"),
    APPS("Uygulamalar"),
    SYSTEM("Sistem")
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
    val widthDp: Float = 660f,
    val heightDp: Float = 430f,
    val snapMode: WindowSnapMode = WindowSnapMode.FREE,
    val isMinimized: Boolean = false,
    val zIndex: Int = 0,
    val initialCategory: ControlPanelCategory? = null,
    val initialTerminalCommand: String? = null
)

@Immutable
data class TaskbarItem(
    val id: String,
    val label: String,
    val target: ShortcutTarget,
    val appIcon: ImageBitmap? = null,
    val isMinimized: Boolean = false,
    val isFocused: Boolean = false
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
    val wifiSsid: String = "",
    val ipAddress: String = "",
    val refreshRateHz: Int = 60,
    val supportedRefreshRates: List<Int> = listOf(60)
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
    GUIDE("Shizuku & Kurulum")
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
    val gpuStatusNote: String = "Shizuku bağlı değil",
    val processes: List<ProcessInfoItem> = emptyList()
)

@Immutable
data class DesktopUiState(
    val settings: PersonalizationSettings = PersonalizationSettings(),
    val installedApps: List<DesktopShortcut> = emptyList(),
    val desktopFiles: List<DesktopShortcut> = emptyList(),
    val desktopShortcuts: List<DesktopShortcut> = emptyList(),
    val selectedShortcutId: String? = null,
    val openWindows: List<DesktopWindow> = emptyList(),
    val taskbarItems: List<TaskbarItem> = emptyList(),
    val isStartMenuOpen: Boolean = false,
    val startMenuTab: StartMenuTab = StartMenuTab.HOME,
    val startSearchQuery: String = "",
    val isActionCenterOpen: Boolean = false,
    val isAeroPeekActive: Boolean = false,
    val contextMenu: ContextMenuState? = null,
    val clipboard: ClipboardPayload? = null,
    val canUndo: Boolean = false,
    val systemStatus: SystemStatus = SystemStatus(),
    val statusMessage: String? = null,
    val isLoadingApps: Boolean = true,
    val shizukuAvailable: Boolean = false,
    val shizukuPermissionGranted: Boolean = false,
    val termuxInstalled: Boolean = false,
    val terminalMode: TerminalMode = TerminalMode.SHELL,
    val terminalLines: List<TerminalLine> = emptyList(),
    val terminalHistory: List<String> = emptyList(),
    val isTerminalRunning: Boolean = false,
    val telemetry: TelemetrySnapshot = TelemetrySnapshot(),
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
