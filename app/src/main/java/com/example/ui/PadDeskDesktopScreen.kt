package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.model.ControlPanelCategory
import com.example.model.DesktopUiState
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardThemePreset
import com.example.model.StartMenuTab
import com.example.model.SystemToolType
import com.example.model.TerminalMode
import com.example.model.Win11SettingsCategory
import com.example.ui.components.ActionCenterPanel
import com.example.ui.components.DesktopClockWidget
import com.example.ui.components.DesktopGrid
import com.example.ui.components.DesktopWallpaper
import com.example.ui.components.IconEditDialog
import com.example.ui.components.NewItemDialog
import com.example.ui.components.OpenWithDialog
import com.example.ui.components.PadDeskContextMenu
import com.example.ui.components.PadDeskWindowFrame
import com.example.ui.components.RenameShortcutDialog
import com.example.ui.components.SearchFlyout
import com.example.ui.components.StartMenuOverlay
import com.example.ui.components.Taskbar
import com.example.ui.components.WindowsOnScreenKeyboard
import com.example.ui.theme.LocalPadDeskStyle
import com.example.ui.windows.AppsHubWindow
import com.example.ui.windows.ComputerWindow
import com.example.ui.windows.ControlPanelWindow
import com.example.ui.windows.FileManagerWindow
import com.example.ui.windows.GameModeWindow
import com.example.ui.windows.GamesFolderWindow
import com.example.ui.windows.PersonalizeWindow
import com.example.ui.windows.RecycleBinWindow
import com.example.ui.windows.SettingsWindow
import com.example.ui.windows.SystemUiWindow
import com.example.ui.windows.TaskManagerWindow
import com.example.ui.windows.TerminalWindow
import com.example.ui.windows.ToolsFolderWindow

@Composable
fun PadDeskDesktopScreen(
    uiState: DesktopUiState,
    viewModel: DesktopViewModel,
    onApplyRefreshRate: (Int) -> Unit,
    onSetWindowBrightness: (Float) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onOpenImePicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current
    val density = LocalDensity.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current

    val elevatedReady = uiState.adbState.isConnected || uiState.shizukuPermissionGranted
    val hasOverlayOpen = uiState.isStartMenuOpen || uiState.isSearchFlyoutOpen || uiState.isActionCenterOpen || uiState.contextMenu != null
    BackHandler(enabled = uiState.isCtrlAltDelOpen || uiState.isKeyboardOpen || hasOverlayOpen || uiState.openWindows.any { !it.isMinimized }) {
        when {
            uiState.isCtrlAltDelOpen -> viewModel.closeCtrlAltDelDialog()
            uiState.isKeyboardOpen -> viewModel.closeKeyboard()
            hasOverlayOpen -> viewModel.dismissOverlays()
            else -> {
                val topWin = uiState.openWindows.filterNot { it.isMinimized }.maxByOrNull { it.zIndex }
                if (topWin != null) viewModel.minimizeWindow(topWin.id)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        DesktopWallpaper()

        Column(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .windowInsetsPadding(
                        WindowInsets.safeDrawing.only(
                            if (uiState.settings.hideTopStatusBar) WindowInsetsSides.Horizontal
                            else WindowInsetsSides.Top + WindowInsetsSides.Horizontal
                        )
                    )
            ) {
                val areaWidthDp = maxWidth.value
                val areaHeightDp = maxHeight.value
                val areaWidthPx = with(density) { maxWidth.toPx() }
                val areaHeightPx = with(density) { maxHeight.toPx() }

                // Clean Curated Desktop Icons Layer
                DesktopGrid(
                    shortcuts = uiState.desktopShortcuts,
                    selectedShortcutId = uiState.selectedShortcutId,
                    settings = uiState.settings,
                    isLoading = uiState.isLoadingApps,
                    onShortcutOpen = { sc ->
                        viewModel.openShortcut(sc, areaWidthPx.toInt(), areaHeightPx.toInt())
                    },
                    onShortcutContextMenu = { sc, x, y ->
                        viewModel.showContextMenu(x, y, sc)
                    },
                    onDesktopContextMenu = { x, y ->
                        viewModel.showContextMenu(x, y, null)
                    },
                    onDesktopTap = viewModel::dismissOverlays,
                    onMoveShortcutOffset = viewModel::moveShortcutOffset,
                    gamesPreview = uiState.gamesFolderShortcuts
                )

                // Optional floating desktop clock widget
                if (uiState.settings.showDesktopClockWidget) {
                    DesktopClockWidget(
                        status = uiState.systemStatus,
                        clockStyle = uiState.settings.clockStyle,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 18.dp, end = 22.dp)
                    )
                }

                // Internal Multi-Window Layer
                val topZ = uiState.openWindows.filterNot { it.isMinimized }.maxOfOrNull { it.zIndex } ?: -1
                uiState.openWindows.sortedBy { it.zIndex }.forEach { win ->
                    PadDeskWindowFrame(
                        window = win,
                        isFocused = !win.isMinimized && win.zIndex == topZ,
                        isAeroPeek = uiState.isAeroPeekActive,
                        areaWidthDp = areaWidthDp,
                        areaHeightDp = areaHeightDp,
                        onFocus = { viewModel.focusWindow(win.id) },
                        onMinimize = { viewModel.minimizeWindow(win.id) },
                        onClose = { viewModel.closeWindow(win.id) },
                        onSnap = { snap -> viewModel.setWindowSnap(win.id, snap) },
                        onMoveBy = { dx, dy -> viewModel.moveWindowBy(win.id, dx, dy, areaWidthDp, areaHeightDp) },
                        onResizeBy = { dw, dh -> viewModel.resizeWindowBy(win.id, dw, dh, areaWidthDp, areaHeightDp) }
                    ) {
                        when (win.tool) {
                            SystemToolType.APPS -> AppsHubWindow(
                                installedApps = uiState.installedApps,
                                settings = uiState.settings,
                                status = uiState.systemStatus,
                                isDefaultLauncher = uiState.isDefaultLauncher,
                                isFreeformSystemEnabled = uiState.isFreeformSystemEnabled,
                                shizukuReady = elevatedReady,
                                fileRepo = viewModel.fileRepo,
                                onOpenShortcut = { sc ->
                                    viewModel.openShortcut(sc, areaWidthPx.toInt(), areaHeightPx.toInt())
                                },
                                onShortcutContextMenu = { sc, x, y ->
                                    viewModel.showContextMenu(x, y, sc)
                                },
                                onOpenTool = { tool -> viewModel.openSystemWindow(tool) },
                                onOpenSettingsCategory = { cat ->
                                    viewModel.openSystemWindow(
                                        SystemToolType.SETTINGS,
                                        initialSettingsCategory = cat
                                    )
                                },
                                onApplyRefreshRate = onApplyRefreshRate,
                                onRefreshAll = viewModel::refreshAll,
                                onToast = viewModel::toast
                            )
                            SystemToolType.COMPUTER -> ComputerWindow(
                                status = uiState.systemStatus,
                                telemetry = uiState.telemetry,
                                onOpenTool = { tool -> viewModel.openSystemWindow(tool) }
                            )
                            SystemToolType.DOCUMENTS -> FileManagerWindow(
                                fileRepo = viewModel.fileRepo,
                                onDesktopFilesChanged = viewModel::refreshAll,
                                onToast = viewModel::toast
                            )
                            SystemToolType.NETWORK -> ControlPanelWindow(
                                initialCategory = ControlPanelCategory.NETWORK,
                                settings = uiState.settings,
                                status = uiState.systemStatus,
                                shizukuReady = elevatedReady,
                                gpuPercent = uiState.telemetry.gpuPercent,
                                onUpdateSettings = viewModel::updateSettings,
                                onApplyRefreshRate = onApplyRefreshRate,
                                onSetWindowBrightness = onSetWindowBrightness,
                                onToggleSystemClock = viewModel::applySystemClockBlacklist,
                                onRunGpuShellCommand = { cmd ->
                                    viewModel.openSystemWindow(SystemToolType.TERMINAL, initialTerminalCommand = cmd)
                                }
                            )
                            SystemToolType.RECYCLE_BIN -> RecycleBinWindow(
                                items = uiState.trashItems,
                                onRestore = viewModel::restoreTrashItem,
                                onEmptyAll = viewModel::emptyTrash
                            )
                            SystemToolType.TOOLS_FOLDER -> ToolsFolderWindow(
                                items = uiState.toolsFolderShortcuts,
                                onOpenShortcut = { sc ->
                                    viewModel.openShortcut(sc, areaWidthPx.toInt(), areaHeightPx.toInt())
                                },
                                onContextMenu = { sc, x, y ->
                                    viewModel.showContextMenu(x, y, sc)
                                }
                            )
                            SystemToolType.GAMES_FOLDER -> GamesFolderWindow(
                                games = uiState.gamesFolderShortcuts,
                                onOpenShortcut = { sc ->
                                    viewModel.openShortcut(sc, areaWidthPx.toInt(), areaHeightPx.toInt())
                                },
                                onContextMenu = { sc, x, y ->
                                    viewModel.showContextMenu(x, y, sc)
                                },
                                onOpenGameMode = { viewModel.openSystemWindow(SystemToolType.GAME_MODE) },
                                onOpenAppsHub = { viewModel.openSystemWindow(SystemToolType.APPS) }
                            )
                            SystemToolType.GAME_MODE -> GameModeWindow(
                                settings = uiState.settings,
                                status = uiState.systemStatus,
                                telemetry = uiState.telemetry,
                                installedApps = uiState.installedApps,
                                elevatedReady = elevatedReady,
                                onToggleGameMode = viewModel::toggleGameMode,
                                onUpdateSettings = viewModel::updateSettings,
                                onCleanRamNow = { viewModel.cleanRamNow(silent = false) },
                                onApplyRefreshRate = onApplyRefreshRate,
                                onLaunchGame = { game ->
                                    viewModel.openShortcut(game, areaWidthPx.toInt(), areaHeightPx.toInt())
                                }
                            )
                            SystemToolType.SYSTEM_UI -> SystemUiWindow(
                                settings = uiState.settings,
                                shizukuReady = elevatedReady,
                                isFreeformSystemEnabled = uiState.isFreeformSystemEnabled,
                                onUpdateSettings = viewModel::updateSettings,
                                onRequestShizuku = viewModel::requestShizukuPermission,
                                onApplyBlacklist = viewModel::applyIconBlacklist,
                                onApplyAnimScale = viewModel::applyAnimScale,
                                onApplyNavBarHide = viewModel::applyNavBarHide,
                                onApplyDpi = viewModel::applyDpi,
                                onEnableGlobalFreeform = viewModel::enableGlobalFreeform,
                                onExpandNotifications = viewModel::expandNotifications,
                                onExpandQuickSettings = viewModel::expandQuickSettings,
                                onRestoreStockSystemUi = viewModel::restoreStockSystemUi,
                                onOpenTerminalGuide = {
                                    viewModel.setTerminalMode(TerminalMode.GUIDE)
                                    viewModel.openSystemWindow(SystemToolType.TERMINAL)
                                }
                            )
                            SystemToolType.NOTIFICATIONS -> Unit
                            SystemToolType.CONTROL_PANEL -> ControlPanelWindow(
                                initialCategory = win.initialCategory ?: ControlPanelCategory.DISPLAY,
                                settings = uiState.settings,
                                status = uiState.systemStatus,
                                shizukuReady = elevatedReady,
                                gpuPercent = uiState.telemetry.gpuPercent,
                                onUpdateSettings = viewModel::updateSettings,
                                onApplyRefreshRate = onApplyRefreshRate,
                                onSetWindowBrightness = onSetWindowBrightness,
                                onToggleSystemClock = viewModel::applySystemClockBlacklist,
                                onRunGpuShellCommand = { cmd ->
                                    viewModel.openSystemWindow(SystemToolType.TERMINAL, initialTerminalCommand = cmd)
                                }
                            )
                            SystemToolType.ADRENO_GRAPHICS -> ControlPanelWindow(
                                initialCategory = ControlPanelCategory.ADRENO,
                                settings = uiState.settings,
                                status = uiState.systemStatus,
                                shizukuReady = elevatedReady,
                                gpuPercent = uiState.telemetry.gpuPercent,
                                onUpdateSettings = viewModel::updateSettings,
                                onApplyRefreshRate = onApplyRefreshRate,
                                onSetWindowBrightness = onSetWindowBrightness,
                                onToggleSystemClock = viewModel::applySystemClockBlacklist,
                                onRunGpuShellCommand = { cmd ->
                                    viewModel.openSystemWindow(SystemToolType.TERMINAL, initialTerminalCommand = cmd)
                                }
                            )
                            SystemToolType.TERMINAL -> TerminalWindow(
                                mode = uiState.terminalMode,
                                lines = uiState.terminalLines,
                                history = uiState.terminalHistory,
                                isRunning = uiState.isTerminalRunning,
                                shizukuAvailable = uiState.shizukuAvailable,
                                shizukuPermissionGranted = uiState.shizukuPermissionGranted,
                                adbState = uiState.adbState,
                                adbHost = uiState.settings.adbHost,
                                adbConnectPort = uiState.settings.adbConnectPort,
                                termuxInstalled = uiState.termuxInstalled,
                                onSelectMode = viewModel::setTerminalMode,
                                onRunCommand = { cmd -> viewModel.runTerminalCommand(cmd) },
                                onClear = viewModel::clearTerminal,
                                onRequestShizuku = viewModel::requestShizukuPermission,
                                onAdbPair = viewModel::pairWirelessAdb,
                                onAdbConnect = viewModel::connectWirelessAdb,
                                onAdbDisconnect = viewModel::disconnectWirelessAdb,
                                onRescanAdb = viewModel::rescanWirelessAdb,
                                onDiagnoseFreeform = viewModel::runFreeformDiagnostics,
                                onRefreshStatus = viewModel::refreshIntegrationsStatus,
                                onToast = viewModel::toast
                            )
                            SystemToolType.TASK_MANAGER -> TaskManagerWindow(
                                telemetry = uiState.telemetry,
                                backgroundApps = uiState.backgroundApps,
                                settings = uiState.settings,
                                lastRamSaverNote = uiState.lastRamSaverNote,
                                onKillProcess = viewModel::killProcess,
                                onBringAppToFront = { app ->
                                    viewModel.openShortcut(app, areaWidthPx.toInt(), areaHeightPx.toInt())
                                },
                                onUpdateSettings = viewModel::updateSettings,
                                onCleanRamNow = { viewModel.cleanRamNow(silent = false) }
                            )
                            SystemToolType.PERSONALIZE -> PersonalizeWindow(
                                settings = uiState.settings,
                                shizukuReady = elevatedReady,
                                onUpdateSettings = viewModel::updateSettings,
                                onApplySystemClockBlacklist = viewModel::applySystemClockBlacklist
                            )
                            SystemToolType.SETTINGS -> SettingsWindow(
                                initialCategory = win.initialSettingsCategory ?: Win11SettingsCategory.SYSTEM,
                                settings = uiState.settings,
                                status = uiState.systemStatus,
                                telemetry = uiState.telemetry,
                                installedApps = uiState.installedApps,
                                shizukuReady = elevatedReady,
                                adbState = uiState.adbState,
                                termuxInstalled = uiState.termuxInstalled,
                                isDefaultLauncher = uiState.isDefaultLauncher,
                                isFreeformSystemEnabled = uiState.isFreeformSystemEnabled,
                                onUpdateSettings = viewModel::updateSettings,
                                onRequestShizuku = viewModel::requestShizukuPermission,
                                onRequestDefaultLauncher = onRequestDefaultLauncher,
                                onSetDefaultHomeViaShizuku = viewModel::setDefaultHomeViaShizuku,
                                onApplyRefreshRate = onApplyRefreshRate,
                                onEnableGlobalFreeform = viewModel::enableGlobalFreeform,
                                onEnableSystemIme = viewModel::enableSystemIme,
                                onOpenImePicker = onOpenImePicker,
                                onOpenSystemUiWindow = { viewModel.openSystemWindow(SystemToolType.SYSTEM_UI) },
                                onOpenGameModeWindow = { viewModel.openSystemWindow(SystemToolType.GAME_MODE) },
                                onOpenWirelessAdb = {
                                    viewModel.setTerminalMode(TerminalMode.GUIDE)
                                    viewModel.openSystemWindow(SystemToolType.TERMINAL)
                                },
                                onDiagnoseFreeform = viewModel::runFreeformDiagnostics,
                                onClearVirtualDisplay = viewModel::clearVirtualDisplay,
                                onApplySystemClockBlacklist = viewModel::applySystemClockBlacklist
                            )
                        }
                    }
                }

                // Scrim for dismissing Start Menu / Action Center / Context Menu cleanly
                if (hasOverlayOpen) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = viewModel::dismissOverlays
                            )
                    )
                }

                // Start Menu (anchored flush bottom-left above taskbar)
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.isStartMenuOpen,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    StartMenuOverlay(
                        tab = uiState.startMenuTab,
                        searchQuery = uiState.startSearchQuery,
                        installedApps = uiState.installedApps,
                        pinnedDesktopIds = uiState.settings.customDesktopPinnedIds,
                        elevatedReady = elevatedReady,
                        maxAvailableWidthDp = areaWidthDp,
                        onSelectTab = viewModel::setStartMenuTab,
                        onSearchChange = viewModel::setStartSearchQuery,
                        onOpenTool = { tool -> viewModel.openSystemWindow(tool) },
                        onLaunchApp = { app ->
                            viewModel.openShortcut(app, areaWidthPx.toInt(), areaHeightPx.toInt())
                        },
                        onTogglePinToDesktop = viewModel::togglePinToDesktop,
                        onAppContextMenu = { app, x, y ->
                            viewModel.showContextMenu(x + 80f, y + 60f, app)
                        },
                        onPowerAction = viewModel::runPowerAction
                    )
                }

                // Dedicated standalone Search Flyout (opens strictly via Taskbar Search button)
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.isSearchFlyoutOpen,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    SearchFlyout(
                        query = uiState.globalSearchQuery,
                        installedApps = uiState.installedApps,
                        desktopFiles = uiState.desktopFiles,
                        pinnedDesktopIds = uiState.settings.customDesktopPinnedIds,
                        maxAvailableWidthDp = areaWidthDp,
                        onQueryChange = viewModel::setGlobalSearchQuery,
                        onLaunchShortcut = { sc ->
                            viewModel.openShortcut(sc, areaWidthPx.toInt(), areaHeightPx.toInt())
                        },
                        onTogglePinToDesktop = viewModel::togglePinToDesktop,
                        onOpenSettingsCategory = { cat ->
                            viewModel.closeSearchFlyout()
                            viewModel.openSystemWindow(
                                SystemToolType.SETTINGS,
                                initialSettingsCategory = cat
                            )
                        },
                        onDismiss = viewModel::closeSearchFlyout
                    )
                }

                // Theme-synced Action Center with Quick Controls + Notifications Tab
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.isActionCenterOpen,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    ActionCenterPanel(
                        activeTab = uiState.actionCenterTab,
                        settings = uiState.settings,
                        systemStatus = uiState.systemStatus,
                        notifications = uiState.notifications,
                        shizukuReady = elevatedReady,
                        onSelectTab = viewModel::selectActionCenterTab,
                        onRefreshNotifications = viewModel::refreshNotifications,
                        onExpandSystemShade = viewModel::expandNotifications,
                        onClearInAppNotifications = viewModel::clearInAppNotifications,
                        onUpdateSettings = viewModel::updateSettings,
                        onToggleGameMode = viewModel::toggleGameMode,
                        onOpenGameModePanel = { viewModel.openSystemWindow(SystemToolType.GAME_MODE) },
                        onApplyRefreshRate = onApplyRefreshRate,
                        onToggleKeyboard = viewModel::toggleKeyboard,
                        onToggleSystemClock = viewModel::applySystemClockBlacklist,
                        onOpenPersonalize = { viewModel.openSystemWindow(SystemToolType.PERSONALIZE) },
                        onSetWindowBrightness = onSetWindowBrightness
                    )
                }

                // PC-style Right-Click / Long-Press Context Menu
                uiState.contextMenu?.let { ctxMenu ->
                    PadDeskContextMenu(
                        state = ctxMenu,
                        settings = uiState.settings,
                        canPaste = uiState.clipboard != null,
                        canUndo = uiState.canUndo,
                        areaWidthPx = areaWidthPx,
                        areaHeightPx = areaHeightPx,
                        onDismiss = viewModel::dismissContextMenu,
                        onRefresh = viewModel::refreshAll,
                        onPaste = viewModel::pasteClipboard,
                        onUndo = viewModel::performUndo,
                        onUpdateSettings = viewModel::updateSettings,
                        onOpenNewItem = viewModel::openNewItemDialog,
                        onOpenSystemTool = { tool, cat ->
                            viewModel.openSystemWindow(tool, initialCategory = cat)
                        },
                        onPowerAction = viewModel::runPowerAction,
                        onOpenShortcut = { sc, freeform ->
                            viewModel.openShortcut(sc, areaWidthPx.toInt(), areaHeightPx.toInt(), freeform)
                        },
                        onOpenInTerminal = viewModel::openAppInTerminal,
                        onOpenWith = viewModel::openWithAppDialog,
                        onCopy = viewModel::copyShortcut,
                        onRename = viewModel::openRenameDialog,
                        onEditIcon = viewModel::openIconEditDialog,
                        onHide = viewModel::hideShortcut,
                        onAppInfo = viewModel::openAppInfo,
                        onUninstall = viewModel::uninstallApp,
                        onTogglePinDesktop = viewModel::togglePinToDesktop,
                        onToggleToolsFolder = viewModel::toggleToolsFolderMember,
                        onMoveFileToTrash = viewModel::moveShortcutToTrash
                    )
                }

                // Status toast
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.statusMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (uiState.isKeyboardOpen) 290.dp else 14.dp, start = 16.dp, end = 16.dp)
                ) {
                    Text(
                        text = uiState.statusMessage.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = style.textPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(style.panelBg)
                            .border(1.dp, style.borderActive, RoundedCornerShape(8.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                // Floating in-launcher Windows-style On-Screen Keyboard (with F1-F12, Ctrl+Alt+Del, Numpad)
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.isKeyboardOpen,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .testTag("floating_windows_keyboard")
                ) {
                    WindowsOnScreenKeyboard(
                        theme = uiState.settings.keyboardTheme,
                        layout = uiState.settings.keyboardLayout,
                        showNumpad = uiState.settings.keyboardShowNumpad,
                        showFKeys = uiState.settings.keyboardShowFKeys,
                        fKeyBindings = uiState.settings.fKeyBindings,
                        clipboardHistory = uiState.clipboardHistory,
                        onCommitText = { text ->
                            viewModel.setStartSearchQuery(uiState.startSearchQuery + text)
                            if (!uiState.isStartMenuOpen) {
                                viewModel.toggleStartMenu(StartMenuTab.APPS)
                            }
                        },
                        onBackspace = {
                            if (uiState.startSearchQuery.isNotEmpty()) {
                                viewModel.setStartSearchQuery(uiState.startSearchQuery.dropLast(1))
                            }
                        },
                        onDelete = { viewModel.setStartSearchQuery("") },
                        onEnter = {
                            val match = uiState.installedApps.firstOrNull {
                                uiState.startSearchQuery.isNotBlank() &&
                                    it.label.contains(uiState.startSearchQuery, ignoreCase = true)
                            }
                            if (match != null) {
                                viewModel.openShortcut(match, areaWidthPx.toInt(), areaHeightPx.toInt())
                                viewModel.setStartSearchQuery("")
                            } else {
                                viewModel.toast("Arama tamamlandı.")
                            }
                        },
                        onTab = { viewModel.setStartSearchQuery(uiState.startSearchQuery + " ") },
                        onEsc = {
                            viewModel.dismissOverlays()
                            viewModel.closeKeyboard()
                        },
                        onArrow = { dir -> viewModel.toast("Yön tuşu: $dir") },
                        onShortcutCombo = { combo ->
                            when (combo.uppercase()) {
                                "CTRL+C" -> {
                                    val txt = uiState.startSearchQuery
                                    if (txt.isNotBlank()) {
                                        clipboardManager.setText(AnnotatedString(txt))
                                        viewModel.addClipboardHistory(txt)
                                        viewModel.toast("Panoya kopyalandı: $txt")
                                    } else {
                                        viewModel.toast("Kopyalanacak metin yok.")
                                    }
                                }
                                "CTRL+X" -> {
                                    val txt = uiState.startSearchQuery
                                    if (txt.isNotBlank()) {
                                        clipboardManager.setText(AnnotatedString(txt))
                                        viewModel.addClipboardHistory(txt)
                                        viewModel.setStartSearchQuery("")
                                        viewModel.toast("Kesildi.")
                                    }
                                }
                                "CTRL+V" -> {
                                    val txt = clipboardManager.getText()?.text.orEmpty()
                                    if (txt.isNotBlank()) {
                                        viewModel.setStartSearchQuery(uiState.startSearchQuery + txt)
                                        viewModel.toast("Yapıştırıldı.")
                                    } else {
                                        viewModel.pasteClipboard()
                                    }
                                }
                                "CTRL+A" -> viewModel.toast("Tümünü seç")
                                "CTRL+Z" -> viewModel.performUndo()
                                else -> viewModel.toast("Kısayol: $combo")
                            }
                        },
                        onCtrlAltDel = { viewModel.openCtrlAltDelDialog() },
                        onFKeyPressed = { binding -> viewModel.handleFKeyBinding(binding) },
                        onToggleNumpad = {
                            viewModel.updateSettings { it.copy(keyboardShowNumpad = !it.keyboardShowNumpad) }
                        },
                        onToggleLayout = {
                            val next = if (uiState.settings.keyboardLayout == KeyboardLayoutMode.TR_Q) {
                                KeyboardLayoutMode.EN_US
                            } else {
                                KeyboardLayoutMode.TR_Q
                            }
                            viewModel.updateSettings { it.copy(keyboardLayout = next) }
                        },
                        onCycleTheme = {
                            val all = KeyboardThemePreset.entries
                            val next = all[(all.indexOf(uiState.settings.keyboardTheme) + 1) % all.size]
                            viewModel.updateSettings { it.copy(keyboardTheme = next) }
                        },
                        onClose = viewModel::closeKeyboard
                    )
                }
            }

            // Bottom Taskbar with frameless neon Android Start icon, open windows, keyboard, notifications & Aero Peek
            Taskbar(
                isStartMenuOpen = uiState.isStartMenuOpen,
                isSearchOpen = uiState.isSearchFlyoutOpen,
                isActionCenterOpen = uiState.isActionCenterOpen,
                isKeyboardOpen = uiState.isKeyboardOpen,
                isAeroPeekActive = uiState.isAeroPeekActive,
                notificationCount = uiState.notifications.size,
                settings = uiState.settings,
                items = uiState.taskbarItems,
                systemStatus = uiState.systemStatus,
                adbState = uiState.adbState,
                onStartClick = { viewModel.toggleStartMenu() },
                onSearchClick = viewModel::toggleSearchFlyout,
                onPinnedToolClick = { tool -> viewModel.openSystemWindow(tool) },
                onItemClick = viewModel::onTaskbarItemClick,
                onCloseTaskbarItem = viewModel::closeTaskbarItem,
                onToggleSmallButtons = {
                    viewModel.updateSettings { it.copy(taskbarSmallButtons = !it.taskbarSmallButtons) }
                },
                onOpenTaskbarSettings = {
                    viewModel.openSystemWindow(
                        SystemToolType.SETTINGS,
                        initialSettingsCategory = Win11SettingsCategory.DESKTOP
                    )
                },
                onKeyboardClick = viewModel::toggleKeyboard,
                onNotificationsClick = { viewModel.toggleActionCenter(com.example.model.ActionCenterTab.NOTIFICATIONS) },
                onActionCenterClick = { viewModel.toggleActionCenter() },
                onAeroPeekClick = viewModel::toggleAeroPeek
            )
        }

        // Ctrl+Alt+Del Windows Security / Power Dialog
        if (uiState.isCtrlAltDelOpen) {
            CtrlAltDelDialog(
                onDismiss = viewModel::closeCtrlAltDelDialog,
                onOpenTaskManager = {
                    viewModel.closeCtrlAltDelDialog()
                    viewModel.openSystemWindow(SystemToolType.TASK_MANAGER)
                },
                onOpenGameMode = {
                    viewModel.closeCtrlAltDelDialog()
                    viewModel.openSystemWindow(SystemToolType.GAME_MODE)
                },
                onPowerAction = viewModel::runPowerAction
            )
        }

        // Modal Dialogs
        uiState.newItemDialogType?.let { type ->
            NewItemDialog(
                type = type,
                onDismiss = viewModel::closeNewItemDialog,
                onConfirm = { name -> viewModel.createDesktopItem(type, name) }
            )
        }
        uiState.renameDialogTarget?.let { target ->
            RenameShortcutDialog(
                shortcut = target,
                onDismiss = viewModel::closeRenameDialog,
                onConfirm = { newName -> viewModel.applyRename(target, newName) }
            )
        }
        uiState.iconEditDialogTarget?.let { target ->
            IconEditDialog(
                shortcut = target,
                onDismiss = viewModel::closeIconEditDialog,
                onSelectColor = { color -> viewModel.applyIconColor(target.id, color) },
                onSelectImageUri = { uri -> viewModel.applyIconUri(target.id, uri) }
            )
        }
        uiState.withAppDialogTarget?.let { target ->
            OpenWithDialog(
                shortcut = target,
                onDismiss = viewModel::closeWithAppDialog,
                onOpenFreeform = {
                    val wPx = with(density) { 1200.dp.toPx().toInt() }
                    val hPx = with(density) { 750.dp.toPx().toInt() }
                    viewModel.openShortcut(target, wPx, hPx, forceFreeform = true)
                },
                onOpenFullscreen = {
                    viewModel.openShortcut(target, 1280, 800, forceFreeform = false)
                },
                onOpenTerminal = { viewModel.openAppInTerminal(target) },
                onOpenAppInfo = viewModel::openAppInfo,
                onOpenStore = viewModel::openInStore,
                onShare = viewModel::shareApp
            )
        }
    }
}

@Composable
private fun CtrlAltDelDialog(
    onDismiss: () -> Unit,
    onOpenTaskManager: () -> Unit,
    onOpenGameMode: () -> Unit,
    onPowerAction: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = style.panelBg,
        title = { Text("PadDesk Güvenlik (Ctrl+Alt+Del)", color = style.textPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SecurityDialogRow(Icons.Filled.MonitorHeart, "Görev Yöneticisi", style.accentLight, onOpenTaskManager)
                SecurityDialogRow(Icons.Filled.SportsEsports, "Oyun Modu", style.neonGreen, onOpenGameMode)
                SecurityDialogRow(Icons.Filled.Refresh, "Masaüstünü Yenile", style.accentLight) { onPowerAction("reload") }
                SecurityDialogRow(Icons.Filled.Lock, "Ekranı Kilitle", style.textPrimary) { onPowerAction("lock") }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onPowerAction("restart") }, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.RestartAlt, null, tint = style.warningAmber)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Yeniden Başlat")
                    }
                    Button(
                        onClick = { onPowerAction("shutdown") },
                        colors = ButtonDefaults.buttonColors(containerColor = style.closeRed),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.PowerSettingsNew, null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Kapat")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("İptal", color = style.textSecondary) }
        }
    )
}

@Composable
private fun SecurityDialogRow(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(style.windowBg.copy(alpha = 0.78f))
            .border(1.dp, style.borderInactive, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tint)
        Spacer(modifier = Modifier.width(10.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
    }
}
