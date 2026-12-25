package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.model.ControlPanelCategory
import com.example.model.DesktopUiState
import com.example.model.SystemToolType
import com.example.model.TerminalMode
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
import com.example.ui.components.StartMenuOverlay
import com.example.ui.components.Taskbar
import com.example.ui.theme.LocalPadDeskStyle
import com.example.ui.windows.ControlPanelWindow
import com.example.ui.windows.FileManagerWindow
import com.example.ui.windows.PersonalizeWindow
import com.example.ui.windows.SettingsWindow
import com.example.ui.windows.TaskManagerWindow
import com.example.ui.windows.TerminalWindow

@Composable
fun PadDeskDesktopScreen(
    uiState: DesktopUiState,
    viewModel: DesktopViewModel,
    onApplyRefreshRate: (Int) -> Unit,
    onSetWindowBrightness: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current
    val density = LocalDensity.current

    val hasOverlayOpen = uiState.isStartMenuOpen || uiState.isActionCenterOpen || uiState.contextMenu != null
    BackHandler(enabled = hasOverlayOpen || uiState.openWindows.any { !it.isMinimized }) {
        if (hasOverlayOpen) {
            viewModel.dismissOverlays()
        } else {
            val topWin = uiState.openWindows.filterNot { it.isMinimized }.maxByOrNull { it.zIndex }
            if (topWin != null) viewModel.minimizeWindow(topWin.id)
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
                val isCompactPortrait = maxWidth < 680.dp

                // Desktop Icons Layer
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
                    onMoveShortcutOffset = viewModel::moveShortcutOffset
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
                            SystemToolType.DOCUMENTS -> FileManagerWindow(
                                fileRepo = viewModel.fileRepo,
                                onDesktopFilesChanged = viewModel::refreshAll,
                                onToast = viewModel::toast
                            )
                            SystemToolType.CONTROL_PANEL -> ControlPanelWindow(
                                initialCategory = win.initialCategory ?: ControlPanelCategory.DISPLAY,
                                settings = uiState.settings,
                                status = uiState.systemStatus,
                                shizukuReady = uiState.shizukuPermissionGranted,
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
                                shizukuReady = uiState.shizukuPermissionGranted,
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
                                termuxInstalled = uiState.termuxInstalled,
                                onSelectMode = viewModel::setTerminalMode,
                                onRunCommand = { cmd -> viewModel.runTerminalCommand(cmd) },
                                onClear = viewModel::clearTerminal,
                                onRequestShizuku = viewModel::requestShizukuPermission,
                                onRefreshStatus = viewModel::refreshIntegrationsStatus,
                                onToast = viewModel::toast
                            )
                            SystemToolType.TASK_MANAGER -> TaskManagerWindow(
                                telemetry = uiState.telemetry,
                                onKillProcess = viewModel::killProcess
                            )
                            SystemToolType.PERSONALIZE -> PersonalizeWindow(
                                settings = uiState.settings,
                                shizukuReady = uiState.shizukuPermissionGranted,
                                onUpdateSettings = viewModel::updateSettings,
                                onApplySystemClockBlacklist = viewModel::applySystemClockBlacklist
                            )
                            SystemToolType.SETTINGS -> SettingsWindow(
                                settings = uiState.settings,
                                installedApps = uiState.installedApps,
                                shizukuReady = uiState.shizukuPermissionGranted,
                                termuxInstalled = uiState.termuxInstalled,
                                onUpdateSettings = viewModel::updateSettings,
                                onRequestShizuku = viewModel::requestShizukuPermission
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

                // Start Menu matching user's 2nd attached image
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
                        shizukuReady = uiState.shizukuPermissionGranted,
                        isCompactPortrait = isCompactPortrait,
                        onSelectTab = viewModel::setStartMenuTab,
                        onSearchChange = viewModel::setStartSearchQuery,
                        onOpenTool = { tool -> viewModel.openSystemWindow(tool) },
                        onLaunchApp = { app ->
                            viewModel.openShortcut(app, areaWidthPx.toInt(), areaHeightPx.toInt())
                        },
                        onAppContextMenu = { app, x, y ->
                            viewModel.showContextMenu(x + 80f, y + 60f, app)
                        },
                        onPowerAction = viewModel::runPowerAction
                    )
                }

                // Theme-synced Action Center / Quick Settings
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.isActionCenterOpen,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier.align(Alignment.BottomEnd)
                ) {
                    ActionCenterPanel(
                        settings = uiState.settings,
                        onUpdateSettings = viewModel::updateSettings,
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
                        onUninstall = viewModel::uninstallApp
                    )
                }

                // Status toast
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.statusMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 14.dp, start = 16.dp, end = 16.dp)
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
            }

            // Bottom Taskbar with neon Android Start icon, open windows, clock & Aero Peek
            Taskbar(
                isStartMenuOpen = uiState.isStartMenuOpen,
                isActionCenterOpen = uiState.isActionCenterOpen,
                isAeroPeekActive = uiState.isAeroPeekActive,
                settings = uiState.settings,
                items = uiState.taskbarItems,
                systemStatus = uiState.systemStatus,
                onStartClick = { viewModel.toggleStartMenu() },
                onItemClick = viewModel::onTaskbarItemClick,
                onActionCenterClick = viewModel::toggleActionCenter,
                onAeroPeekClick = viewModel::toggleAeroPeek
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
