package com.example.ui

import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppInfoRepository
import com.example.data.DefaultLauncherHelper
import com.example.data.DesktopRules
import com.example.data.FileRepository
import com.example.data.GameOverlayController
import com.example.data.PadDeskPreferences
import com.example.data.ShellBackend
import com.example.data.ShizukuBridge
import com.example.data.SystemStatusMonitor
import com.example.data.TelemetryMonitor
import com.example.data.TermuxBridge
import com.example.data.TermuxEventBus
import com.example.data.WirelessAdbClient
import com.example.model.ActionCenterTab
import com.example.model.ClipboardPayload
import com.example.model.ClockStylePreset
import com.example.model.ContextMenuState
import com.example.model.ControlPanelCategory
import com.example.model.DesktopShortcut
import com.example.model.DesktopUiState
import com.example.model.DesktopWindow
import com.example.model.FKeyActionType
import com.example.model.FKeyBinding
import com.example.model.NetworkType
import com.example.model.NewItemType
import com.example.model.NotificationItem
import com.example.model.PersonalizationSettings
import com.example.model.ScreenRotationMode
import com.example.model.ShortcutTarget
import com.example.model.SortOrder
import com.example.model.StartMenuTab
import com.example.model.SystemToolType
import com.example.model.TaskbarItem
import com.example.model.TerminalLine
import com.example.model.TerminalMode
import com.example.model.TrashItem
import com.example.model.UndoAction
import com.example.model.Win11SettingsCategory
import com.example.model.WindowSnapMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong

class DesktopViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepo = AppInfoRepository(application)
    val fileRepo = FileRepository(application)
    private val prefs = PadDeskPreferences(application)
    private val statusMonitor = SystemStatusMonitor(application)
    private val telemetryMonitor = TelemetryMonitor(application)

    private val _uiState = MutableStateFlow(DesktopUiState())
    val uiState: StateFlow<DesktopUiState> = _uiState.asStateFlow()

    private val lineSeq = AtomicLong(1L)
    private val notifSeq = AtomicLong(1L)
    private val undoStack = ArrayDeque<UndoAction>()
    private var statusJob: Job? = null
    private var telemetryJob: Job? = null
    private var ramSaverJob: Job? = null
    private var msgJob: Job? = null
    private var zCounter = 10
    private var lastRefreshHz = 60
    private var lastSupportedRates: List<Int> = listOf(60)
    private var lastNeedSeconds = false

    private var preGameGlass: Boolean? = null
    private var preGameRotation: ScreenRotationMode? = null
    private var preGameHz: Int? = null

    private val shizukuPermListener = Shizuku.OnRequestPermissionResultListener { reqCode, grantResult ->
        if (reqCode == ShizukuBridge.REQUEST_CODE_SHIZUKU) {
            val granted = grantResult == PackageManager.PERMISSION_GRANTED
            _uiState.update {
                it.copy(
                    shizukuAvailable = ShizukuBridge.isBinderAvailable(),
                    shizukuPermissionGranted = granted
                )
            }
            if (granted) {
                toast("Shizuku izni verildi.")
                pushInAppNotification("Shizuku", "Yetki Aktif", "Freeform, 144 Hz, bildirim okuma ve Sistem UI araçları hazır.")
                refreshDefaultLauncherAndFreeformStatus()
                refreshNotifications()
            } else {
                toast("Shizuku izni reddedildi.")
            }
        }
    }

    init {
        runCatching { Shizuku.addRequestPermissionResultListener(shizukuPermListener) }
        WirelessAdbClient.ensureInitialized(application)
        appendTerminalLine("PadDesk Komut Penceresi v2.1 · Mi Pad 6", TerminalLine.Kind.SYSTEM)
        appendTerminalLine("Komut girmek için Android Shell, Termux (Gömülü) veya Kablosuz ADB sekmesini seçin.", TerminalLine.Kind.SYSTEM)
        pushInAppNotification("PadDesk", "PadDesk Hazır", "Kablosuz ADB veya Shizuku ile tüm uygulamalar pencere modunda açılabilir.")

        viewModelScope.launch {
            WirelessAdbClient.state.collect { adb ->
                _uiState.update { it.copy(adbState = adb) }
            }
        }

        viewModelScope.launch {
            val initial = runCatching { prefs.settingsFlow.first() }.getOrDefault(PersonalizationSettings())
            _uiState.update { it.copy(settings = initial) }
            updateRamSaverLoop(initial)
            refreshAll()
            if (initial.adbAutoConnect && initial.adbHost.isNotBlank() && initial.adbConnectPort in 1..65535) {
                launch(Dispatchers.IO) {
                    val res = runCatching {
                        WirelessAdbClient.connect(application, initial.adbHost, initial.adbConnectPort)
                    }.getOrNull()
                    if (res?.isSuccess == true) {
                        refreshDefaultLauncherAndFreeformStatus()
                        refreshNotifications()
                    }
                }
            }
        }

        viewModelScope.launch {
            TermuxEventBus.results.collect { res ->
                if (res.stdout.isNotBlank()) appendTerminalLine(res.stdout.trimEnd(), TerminalLine.Kind.OUTPUT)
                if (res.stderr.isNotBlank()) appendTerminalLine(res.stderr.trimEnd(), TerminalLine.Kind.ERROR)
                if (res.errorCode != 0 && !res.errorMessage.isNullOrBlank()) {
                    appendTerminalLine("Termux hata [${res.errorCode}]: ${res.errorMessage}", TerminalLine.Kind.ERROR)
                }
                appendTerminalLine("[Termux çıkış kodu: ${res.exitCode}]", TerminalLine.Kind.SYSTEM)
                _uiState.update { it.copy(isTerminalRunning = false) }
            }
        }
    }

    override fun onCleared() {
        runCatching { Shizuku.removeRequestPermissionResultListener(shizukuPermListener) }
        telemetryJob?.cancel()
        ramSaverJob?.cancel()
        statusJob?.cancel()
        WirelessAdbClient.stopDiscovery(getApplication())
        GameOverlayController.hide(getApplication())
        super.onCleared()
    }

    fun startMonitoring(refreshRateHz: Int, supportedRates: List<Int>) {
        lastRefreshHz = refreshRateHz
        lastSupportedRates = supportedRates
        restartStatusMonitor(needSeconds = _uiState.value.settings.clockStyle == ClockStylePreset.DIGITAL_SECONDS)
        refreshIntegrationsStatus()
        updateTelemetryPollingState()
    }

    fun stopMonitoring() {
        statusJob?.cancel()
        statusJob = null
        telemetryJob?.cancel()
        telemetryJob = null
        WirelessAdbClient.stopDiscovery(getApplication())
        GameOverlayController.hide(getApplication())
    }

    private fun restartStatusMonitor(needSeconds: Boolean) {
        if (statusJob != null && lastNeedSeconds == needSeconds) return
        lastNeedSeconds = needSeconds
        statusJob?.cancel()
        statusJob = viewModelScope.launch {
            var prevWifiConnected = _uiState.value.systemStatus.networkType == NetworkType.WIFI
            var prevWifiEnabled = _uiState.value.systemStatus.isWifiEnabled
            statusMonitor.observeStatus(lastRefreshHz, lastSupportedRates, needSeconds).collect { s ->
                val wifiNow = s.networkType == NetworkType.WIFI
                _uiState.update { it.copy(systemStatus = s) }

                if (wifiNow || s.isWifiEnabled) {
                    if (!prevWifiEnabled && s.isWifiEnabled) {
                        WirelessAdbClient.startDiscovery(getApplication())
                    }
                    if (!prevWifiConnected && wifiNow) {
                        WirelessAdbClient.startDiscovery(getApplication())
                        val st = _uiState.value.settings
                        if (st.adbAutoConnect && !WirelessAdbClient.isConnected() &&
                            st.adbHost.isNotBlank() && st.adbConnectPort in 1..65535
                        ) {
                            launch(Dispatchers.IO) {
                                val res = runCatching {
                                    WirelessAdbClient.connect(getApplication(), st.adbHost, st.adbConnectPort)
                                }.getOrNull()
                                if (res?.isSuccess == true) {
                                    refreshDefaultLauncherAndFreeformStatus()
                                    refreshNotifications()
                                }
                            }
                        }
                    }
                } else if (prevWifiEnabled || prevWifiConnected) {
                    WirelessAdbClient.stopDiscovery(getApplication())
                }
                prevWifiConnected = wifiNow
                prevWifiEnabled = s.isWifiEnabled
            }
        }
    }

    fun refreshIntegrationsStatus() {
        _uiState.update {
            it.copy(
                shizukuAvailable = ShizukuBridge.isBinderAvailable(),
                shizukuPermissionGranted = ShizukuBridge.hasPermission(),
                termuxInstalled = TermuxBridge.isInstalled(getApplication()),
                isDefaultLauncher = DefaultLauncherHelper.isDefaultLauncher(getApplication())
            )
        }
    }

    fun refreshDefaultLauncherAndFreeformStatus() {
        val isHome = DefaultLauncherHelper.isDefaultLauncher(getApplication())
        _uiState.update { it.copy(isDefaultLauncher = isHome) }
        viewModelScope.launch {
            val freeform = ShellBackend.isGlobalFreeformEnabled()
            _uiState.update {
                it.copy(
                    shizukuAvailable = ShizukuBridge.isBinderAvailable(),
                    shizukuPermissionGranted = ShizukuBridge.hasPermission(),
                    adbState = WirelessAdbClient.state.value,
                    isFreeformSystemEnabled = freeform
                )
            }
        }
    }

    fun connectWirelessAdb(host: String, port: Int) {
        val cleanHost = host.trim().ifBlank { "127.0.0.1" }
        updateSettings { it.copy(adbHost = cleanHost, adbConnectPort = port, adbAutoConnect = true) }
        appendTerminalLine("Kablosuz ADB bağlanıyor: $cleanHost:$port…", TerminalLine.Kind.SYSTEM)
        viewModelScope.launch {
            val res = WirelessAdbClient.connect(getApplication(), cleanHost, port)
            res.onSuccess {
                toast("Kablosuz ADB bağlandı: $cleanHost:$port")
                appendTerminalLine("Kablosuz ADB bağlantısı kuruldu ($cleanHost:$port).", TerminalLine.Kind.SYSTEM)
                pushInAppNotification("Kablosuz ADB", "Bağlantı Aktif", "$cleanHost:$port üzerinden pencere, terminal ve güç komutları hazır.")
                refreshDefaultLauncherAndFreeformStatus()
                refreshNotifications()
                updateTelemetryPollingState()
            }.onFailure { err ->
                val msg = err.message ?: "Bağlantı kurulamadı"
                toast(msg)
                appendTerminalLine("Kablosuz ADB hatası: $msg", TerminalLine.Kind.ERROR)
            }
        }
    }

    fun pairWirelessAdb(host: String, pairingPort: Int, pairingCode: String) {
        val cleanHost = host.trim().ifBlank { "127.0.0.1" }
        updateSettings { it.copy(adbHost = cleanHost) }
        appendTerminalLine("Kablosuz ADB eşleştirme deneniyor: $cleanHost:$pairingPort…", TerminalLine.Kind.SYSTEM)
        viewModelScope.launch {
            val res = WirelessAdbClient.pair(getApplication(), cleanHost, pairingPort, pairingCode)
            res.onSuccess { msg ->
                toast(msg)
                appendTerminalLine(msg, TerminalLine.Kind.SYSTEM)
            }.onFailure { err ->
                val msg = err.message ?: "Eşleştirme tamamlanamadı"
                toast(msg)
                appendTerminalLine(msg, TerminalLine.Kind.ERROR)
            }
        }
    }

    fun disconnectWirelessAdb() {
        updateSettings { it.copy(adbAutoConnect = false) }
        viewModelScope.launch {
            WirelessAdbClient.disconnect()
            appendTerminalLine("Kablosuz ADB bağlantısı kesildi.", TerminalLine.Kind.SYSTEM)
            toast("Kablosuz ADB bağlantısı kesildi.")
            refreshDefaultLauncherAndFreeformStatus()
        }
    }

    fun refreshAll() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingApps = true) }
            val apps = runCatching { appRepo.loadSystemAndInstalledShortcuts() }
                .getOrDefault(_uiState.value.installedApps)
            val files = runCatching {
                withContext(Dispatchers.IO) {
                    val desktopDir = fileRepo.getDesktopDirectory()
                    fileRepo.listDirectory(desktopDir).map { entry ->
                        DesktopShortcut(
                            id = "file_${entry.path}",
                            originalLabel = entry.name,
                            label = entry.name,
                            target = ShortcutTarget.DesktopFile(entry.path, entry.isDirectory)
                        )
                    }
                }
            }.getOrDefault(_uiState.value.desktopFiles)

            val customUris = _uiState.value.settings.customAppIconUris.values.distinct()
            customUris.forEach { uri ->
                runCatching { appRepo.loadCustomIconBitmap(uri) }
            }

            val trash = runCatching { fileRepo.listTrash() }.getOrDefault(emptyList())

            _uiState.update { state ->
                val desktop = rebuildDesktopShortcuts(apps, files, state.settings)
                val tools = buildToolsFolderShortcuts(apps, files, state.settings)
                val games = buildGamesFolderShortcuts(apps, files, state.settings)
                state.copy(
                    installedApps = apps.distinctBy { it.id },
                    desktopFiles = files.distinctBy { it.id },
                    desktopShortcuts = desktop,
                    toolsFolderShortcuts = tools,
                    gamesFolderShortcuts = games,
                    trashItems = trash,
                    isLoadingApps = false
                )
            }
            refreshIntegrationsStatus()
            refreshDefaultLauncherAndFreeformStatus()
        }
    }

    private fun enrichShortcuts(
        apps: List<DesktopShortcut>,
        files: List<DesktopShortcut>,
        settings: PersonalizationSettings
    ): List<DesktopShortcut> {
        return (apps + files)
            .distinctBy { it.id }
            .map { sc ->
                val customName = settings.customAppNames[sc.id]
                val customColor = settings.customAppIconColors[sc.id]
                val customUri = settings.customAppIconUris[sc.id]
                val customBmp = customUri?.let { appRepo.getCachedCustomIconBitmap(it) }
                sc.copy(
                    label = if (!customName.isNullOrBlank()) customName else sc.originalLabel,
                    customTintHex = customColor,
                    customIconUri = customUri,
                    appIcon = customBmp ?: sc.appIcon
                )
            }
    }

    private fun sortShortcuts(
        raw: List<DesktopShortcut>,
        settings: PersonalizationSettings
    ): List<DesktopShortcut> {
        return when (settings.sortOrder) {
            SortOrder.NAME -> raw.sortedBy { it.label.lowercase() }
            SortOrder.TYPE -> raw.sortedWith(
                compareBy<DesktopShortcut> {
                    when (it.target) {
                        is ShortcutTarget.SystemTool -> 0
                        is ShortcutTarget.DesktopFile -> 1
                        is ShortcutTarget.AndroidApp -> 2
                    }
                }.thenBy { it.label.lowercase() }
            )
            SortOrder.CUSTOM -> {
                val orderMap = settings.customShortcutOrder.withIndex().associate { it.value to it.index }
                raw.sortedWith(
                    compareBy<DesktopShortcut> { orderMap[it.id] ?: Int.MAX_VALUE }
                        .thenBy { it.label.lowercase() }
                )
            }
        }
    }

    private fun rebuildDesktopShortcuts(
        apps: List<DesktopShortcut>,
        files: List<DesktopShortcut>,
        settings: PersonalizationSettings
    ): List<DesktopShortcut> {
        val enriched = enrichShortcuts(apps, files, settings)
            .filter { settings.showHiddenApps || it.id !in settings.hiddenShortcutIds }
            .filter { sc ->
                when {
                    settings.showAllAppsOnDesktop -> true
                    settings.startWithEmptyDesktop ->
                        sc.id in settings.customDesktopPinnedIds || sc.target is ShortcutTarget.DesktopFile
                    else -> DesktopRules.matchesDesktopPinned(sc) || sc.id in settings.customDesktopPinnedIds
                }
            }
        return sortShortcuts(enriched, settings)
    }

    private fun buildToolsFolderShortcuts(
        apps: List<DesktopShortcut>,
        files: List<DesktopShortcut>,
        settings: PersonalizationSettings
    ): List<DesktopShortcut> {
        val enriched = enrichShortcuts(apps, files, settings)
            .filter { sc ->
                val isDesktopRootTool = sc.target is ShortcutTarget.SystemTool &&
                    sc.target.tool in DesktopRules.DESKTOP_SYSTEM_TOOLS
                !isDesktopRootTool && (DesktopRules.matchesToolsFolder(sc) || sc.id in settings.customToolsFolderIds)
            }
        return sortShortcuts(enriched, settings)
    }

    private fun buildGamesFolderShortcuts(
        apps: List<DesktopShortcut>,
        files: List<DesktopShortcut>,
        settings: PersonalizationSettings
    ): List<DesktopShortcut> {
        val enriched = enrichShortcuts(apps, files, settings)
            .filter { DesktopRules.matchesGamesFolder(it) }
        return sortShortcuts(enriched, settings)
    }

    fun updateSettings(transform: (PersonalizationSettings) -> PersonalizationSettings) {
        val current = _uiState.value.settings
        val updated = transform(current)
        _uiState.update { state ->
            state.copy(
                settings = updated,
                desktopShortcuts = rebuildDesktopShortcuts(state.installedApps, state.desktopFiles, updated),
                toolsFolderShortcuts = buildToolsFolderShortcuts(state.installedApps, state.desktopFiles, updated),
                gamesFolderShortcuts = buildGamesFolderShortcuts(state.installedApps, state.desktopFiles, updated)
            )
        }
        if (updated.clockStyle != current.clockStyle) {
            restartStatusMonitor(needSeconds = updated.clockStyle == ClockStylePreset.DIGITAL_SECONDS)
        }
        if (updated.ramSaverEnabled != current.ramSaverEnabled ||
            updated.ramSaverIntervalMinutes != current.ramSaverIntervalMinutes
        ) {
            updateRamSaverLoop(updated)
        }
        if (updated.gameModeEnabled != current.gameModeEnabled ||
            updated.gameModeConfig.showInGameOverlay != current.gameModeConfig.showInGameOverlay
        ) {
            updateTelemetryPollingState()
            if (!updated.gameModeEnabled || !updated.gameModeConfig.showInGameOverlay) {
                GameOverlayController.hide(getApplication())
            }
        }
        viewModelScope.launch { prefs.save(updated) }
    }

    fun togglePinToDesktop(shortcutId: String) {
        val exists = shortcutId in _uiState.value.settings.customDesktopPinnedIds
        updateSettings { s ->
            val next = if (exists) s.customDesktopPinnedIds - shortcutId else s.customDesktopPinnedIds + shortcutId
            s.copy(customDesktopPinnedIds = next)
        }
        toast(if (exists) "Masaüstünden kaldırıldı." else "Masaüstüne sabitlendi.")
    }

    fun toggleToolsFolderMember(shortcutId: String) {
        val exists = shortcutId in _uiState.value.settings.customToolsFolderIds
        updateSettings { s ->
            val next = if (exists) s.customToolsFolderIds - shortcutId else s.customToolsFolderIds + shortcutId
            s.copy(customToolsFolderIds = next)
        }
        toast(if (exists) "Araçlar klasöründen çıkarıldı." else "Araçlar klasörüne eklendi.")
    }

    // ---- Wireless ADB / Shizuku / System UI / Freeform / Refresh Rate / IME ----

    fun applySystemClockBlacklist(hide: Boolean) {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                toast("Sistem saati için Kablosuz ADB veya Shizuku gerekli. Uygulama içi gizleme aktif.")
                return@launch
            }
            val nextBlacklist = if (hide) {
                _uiState.value.settings.iconBlacklist + "clock"
            } else {
                _uiState.value.settings.iconBlacklist - "clock"
            }
            val res = ShellBackend.setIconBlacklist(nextBlacklist)
            if (res.exitCode == 0) {
                updateSettings { it.copy(hideSystemClockViaBlacklist = hide, iconBlacklist = nextBlacklist) }
                toast(if (hide) "Üst sistem saati gizlendi (${res.backend.label})." else "Üst sistem saati geri getirildi.")
            } else {
                toast("Ayar uygulanamadı: ${res.stderr.ifBlank { "Hata ${res.exitCode}" }}")
            }
        }
    }

    fun enableGlobalFreeform() {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                toast("Tüm uygulamalar için Freeform kilidini açmaya Kablosuz ADB veya Shizuku gerekir.")
                return@launch
            }
            val res = ShellBackend.enableGlobalFreeformSupport()
            if (res.exitCode == 0) {
                _uiState.update { it.copy(isFreeformSystemEnabled = true) }
                toast("Freeform kilidi açıldı (${res.backend.label})!")
                pushInAppNotification("Freeform", "Pencere Modu Etkin", "enable_freeform_support, force_resizable_activities ve multi_window açıldı.")
            } else {
                toast("Freeform etkinleştirilemedi: ${res.stderr.ifBlank { "Hata ${res.exitCode}" }}")
            }
        }
    }

    fun rescanWirelessAdb() {
        val ctx = getApplication<Application>()
        WirelessAdbClient.rescanDiscovery(ctx)
        val savedHost = _uiState.value.settings.adbHost.ifBlank { "127.0.0.1" }
        val savedPort = _uiState.value.settings.adbConnectPort.takeIf { it in 1..65535 } ?: 5555
        toast("Kablosuz ADB portları taranıyor…")
        appendTerminalLine("mDNS + TCP port taraması başlatıldı…", TerminalLine.Kind.SYSTEM)
        viewModelScope.launch {
            val local5555Open = WirelessAdbClient.probeEndpoint("127.0.0.1", 5555)
            val savedOpen = if (savedHost == "127.0.0.1" && savedPort == 5555) {
                local5555Open
            } else {
                WirelessAdbClient.probeEndpoint(savedHost, savedPort)
            }
            val msg = buildString {
                append("Tarama sonucu: 127.0.0.1:5555=")
                append(if (local5555Open) "AÇIK" else "kapalı")
                if (!(savedHost == "127.0.0.1" && savedPort == 5555)) {
                    append(", $savedHost:$savedPort=")
                    append(if (savedOpen) "AÇIK" else "kapalı")
                }
            }
            appendTerminalLine(msg, TerminalLine.Kind.SYSTEM)
            toast(if (local5555Open || savedOpen) "Açık ADB portu bulundu!" else "Açık TCP port bulunamadı. mDNS bekleniyor…")
        }
    }

    fun runFreeformDiagnostics() {
        setTerminalMode(TerminalMode.SHELL)
        openSystemWindow(SystemToolType.TERMINAL)
        viewModelScope.launch {
            val report = ShellBackend.diagnoseFreeformEnvironment()
            report.lines().forEach { line ->
                appendTerminalLine(line, TerminalLine.Kind.OUTPUT)
            }
            toast("Teşhis raporu Komut Penceresinde gösterildi.")
        }
    }

    fun clearVirtualDisplay() {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                toast("Sanal ekranı temizlemek için Kablosuz ADB veya Shizuku gerekli.")
                return@launch
            }
            val res = ShellBackend.clearOverlayDisplays()
            if (res.exitCode == 0) {
                toast("Deneysel sanal ekran temizlendi.")
            } else {
                toast("Temizlenemedi: ${res.stderr.ifBlank { "Hata ${res.exitCode}" }}")
            }
        }
    }

    fun applySystemRefreshRate(hz: Int) {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) return@launch
            val res = ShellBackend.setSystemRefreshRate(hz)
            if (res.exitCode == 0) {
                toast("Sistem yenileme hızı $hz Hz olarak ayarlandı (${res.backend.label}).")
            }
        }
    }

    fun applyIconBlacklist(items: Set<String>) {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                toast("Durum çubuğu kara listesi için Kablosuz ADB veya Shizuku gerekli.")
                return@launch
            }
            val res = ShellBackend.setIconBlacklist(items)
            toast(if (res.exitCode == 0) "Durum çubuğu simgeleri güncellendi." else "Uygulanamadı: ${res.stderr}")
        }
    }

    fun applyAnimScale(scale: Float) {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                toast("Animasyon hızı için Kablosuz ADB veya Shizuku gerekli.")
                return@launch
            }
            val res = ShellBackend.setAnimationScale(scale)
            toast(if (res.exitCode == 0) "Animasyon ölçeği ${scale}x yapıldı." else "Uygulanamadı: ${res.stderr}")
        }
    }

    fun applyNavBarHide(hide: Boolean) {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                toast("Gezinme çubuğu ayarı için Kablosuz ADB veya Shizuku gerekli.")
                return@launch
            }
            val res = ShellBackend.setNavBarGestureHide(hide)
            toast(if (res.exitCode == 0) (if (hide) "Alt gezinme çubuğu gizlendi." else "Alt gezinme çubuğu geri getirildi.") else "Uygulanamadı.")
        }
    }

    fun applyDpi(dpi: Int?) {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                toast("DPI ölçekleme için Kablosuz ADB veya Shizuku gerekli.")
                return@launch
            }
            val res = ShellBackend.setDisplayDensity(dpi)
            toast(if (res.exitCode == 0) (if (dpi == null) "DPI varsayılana sıfırlandı." else "Ekran DPI: $dpi") else "DPI değiştirilemedi.")
        }
    }

    fun restoreStockSystemUi() {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                updateSettings {
                    it.copy(
                        hideTopStatusBar = false,
                        iconBlacklist = emptySet(),
                        animationScale = 1.0f,
                        hideNavBarGestureMode = false,
                        customDpiOverride = null
                    )
                }
                toast("Uygulama içi ayarlar sıfırlandı. Sistem genel sıfırlama için Kablosuz ADB veya Shizuku gerekir.")
                return@launch
            }
            val res = ShellBackend.restoreStockSystemUi()
            if (res.exitCode == 0) {
                updateSettings {
                    it.copy(
                        hideTopStatusBar = false,
                        hideSystemClockViaBlacklist = false,
                        iconBlacklist = emptySet(),
                        animationScale = 1.0f,
                        hideNavBarGestureMode = false,
                        customDpiOverride = null
                    )
                }
                toast("Tüm Sistem UI ayarları varsayılana döndürüldü.")
            } else {
                toast("Sıfırlama başarısız: ${res.stderr}")
            }
        }
    }

    fun setDefaultHomeViaShizuku() {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                toast("Zorla varsayılan yapmak için Kablosuz ADB veya Shizuku gerekir.")
                return@launch
            }
            val comp = DefaultLauncherHelper.getHomeComponentName(getApplication())
            val res = ShellBackend.setDefaultHomeViaShell(comp)
            refreshDefaultLauncherAndFreeformStatus()
            toast(if (res.exitCode == 0) "PadDesk varsayılan başlatıcı olarak ayarlandı!" else "Ayarlanamadı: ${res.stderr}")
        }
    }

    fun enableSystemIme() {
        viewModelScope.launch {
            val pkg = getApplication<Application>().packageName
            val imeId = "$pkg/com.example.ime.PadDeskInputMethodService"
            if (!ShellBackend.isElevatedReady()) {
                toast("Sistem klavyesini otomatik seçmek için Kablosuz ADB veya Shizuku gerekir. Android klavye ayarlarından açabilirsiniz.")
                return@launch
            }
            val res = ShellBackend.enableAndSelectIme(imeId)
            toast(if (res.exitCode == 0) "PadDesk Klavye etkinleştirildi ve seçildi!" else "IME hatası: ${res.stderr}")
        }
    }

    fun expandNotifications() {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                toast("Sistem bildirim panelini açmak için Kablosuz ADB veya Shizuku gerekir.")
                return@launch
            }
            ShellBackend.expandNotifications()
        }
    }

    fun expandQuickSettings() {
        viewModelScope.launch {
            if (!ShellBackend.isElevatedReady()) {
                toast("Hızlı ayarlar panelini açmak için Kablosuz ADB veya Shizuku gerekir.")
                return@launch
            }
            ShellBackend.expandQuickSettings()
        }
    }

    fun requestShizukuPermission() {
        val started = ShizukuBridge.requestPermission()
        if (!started) {
            toast("Shizuku çalışmıyor. Komut Penceresi → Kablosuz ADB sekmesini kullanabilirsiniz.")
        }
    }

    // ---- Notifications ----

    fun selectActionCenterTab(tab: ActionCenterTab) {
        _uiState.update { it.copy(actionCenterTab = tab) }
        if (tab == ActionCenterTab.NOTIFICATIONS) refreshNotifications()
    }

    fun refreshNotifications() {
        viewModelScope.launch {
            val sys = ShellBackend.readActiveNotifications()
            _uiState.update { state ->
                val merged = (state.inAppNotifications + sys)
                    .distinctBy { it.id }
                    .take(50)
                state.copy(notifications = merged)
            }
        }
    }

    fun pushInAppNotification(appName: String, title: String, text: String) {
        val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
        val item = NotificationItem(
            id = "local_${notifSeq.getAndIncrement()}",
            appName = appName,
            title = title,
            text = text,
            timestampText = fmt.format(Date()),
            isSystem = false
        )
        _uiState.update { state ->
            val inApp = (listOf(item) + state.inAppNotifications).take(20)
            val sysOnly = state.notifications.filter { it.isSystem }
            state.copy(inAppNotifications = inApp, notifications = inApp + sysOnly)
        }
    }

    fun clearInAppNotifications() {
        _uiState.update { state ->
            val sysOnly = state.notifications.filter { it.isSystem }
            state.copy(inAppNotifications = emptyList(), notifications = sysOnly)
        }
        toast("PadDesk bildirimleri temizlendi.")
    }

    // ---- Game Mode & RAM Cleanup ----

    fun toggleGameMode(enabled: Boolean) {
        val settings = _uiState.value.settings
        val gm = settings.gameModeConfig
        if (enabled) {
            preGameGlass = settings.glassEnabled
            preGameRotation = settings.rotationMode
            preGameHz = settings.targetRefreshRateHz

            updateSettings { s ->
                s.copy(
                    gameModeEnabled = true,
                    targetRefreshRateHz = gm.lockRefreshRateHz,
                    glassEnabled = if (gm.disableGlassEffects) false else s.glassEnabled,
                    rotationMode = if (gm.lockLandscape) ScreenRotationMode.LANDSCAPE else s.rotationMode
                )
            }
            applySystemRefreshRate(gm.lockRefreshRateHz)
            if (gm.autoCleanRamOnEnable) cleanRamNow()
            pushInAppNotification(
                "Oyun Modu",
                "Oyun Modu Aktif (${gm.lockRefreshRateHz} Hz)",
                if (gm.enableDndHint) "Rahatsız Etme modunu açmanız önerilir." else "Performans profili uygulandı."
            )
            toast("Oyun Modu aktif! (${gm.lockRefreshRateHz} Hz)")
        } else {
            val restoreGlass = preGameGlass ?: true
            val restoreRot = preGameRotation ?: ScreenRotationMode.AUTO
            val restoreHz = preGameHz ?: 120
            updateSettings { s ->
                s.copy(
                    gameModeEnabled = false,
                    glassEnabled = restoreGlass,
                    rotationMode = restoreRot,
                    targetRefreshRateHz = restoreHz
                )
            }
            applySystemRefreshRate(restoreHz)
            preGameGlass = null
            preGameRotation = null
            preGameHz = null
            toast("Oyun Modu kapatıldı.")
        }
    }

    fun cleanRamNow(silent: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return@launch
            val before = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }.availMem
            val settings = _uiState.value.settings
            val protectedPkgs = settings.gameModeConfig.protectedPackages +
                settings.ramSaverExcludedPackages +
                ctx.packageName
            val installedPkgs = _uiState.value.installedApps
                .mapNotNull { (it.target as? ShortcutTarget.AndroidApp)?.packageName }
                .filter { it !in protectedPkgs }
                .distinct()

            installedPkgs.forEach { pkg ->
                runCatching { am.killBackgroundProcesses(pkg) }
            }
            appRepo.clearUnusedIcons()
            delay(250)
            val after = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }.availMem
            val freedMb = ((after - before) / (1024L * 1024L)).coerceAtLeast(0L)
            val snap = telemetryMonitor.sample(
                overheatThresholdC = settings.gameModeConfig.overheatThresholdC,
                measuredFps = _uiState.value.systemStatus.refreshRateHz
            )
            val nowText = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
            val note = if (freedMb > 0) "$nowText · ~$freedMb MB boşaltıldı" else "$nowText · Önbellek temizlendi"
            _uiState.update { it.copy(telemetry = snap, lastRamSaverNote = note) }
            if (!silent) {
                val msg = if (freedMb > 0) "RAM temizlendi: ~$freedMb MB boşaltıldı." else "Arka plan bellek önbelleği temizlendi."
                toast(msg)
                pushInAppNotification("RAM Tasarrufu", "Bellek Temizliği", msg)
            }
        }
    }

    private fun updateRamSaverLoop(settings: PersonalizationSettings) {
        ramSaverJob?.cancel()
        ramSaverJob = null
        if (!settings.ramSaverEnabled) return
        val intervalMs = settings.ramSaverIntervalMinutes.coerceAtLeast(1) * 60_000L
        ramSaverJob = viewModelScope.launch {
            while (true) {
                delay(intervalMs)
                cleanRamNow(silent = true)
            }
        }
    }

    // ---- Trash / Recycle Bin ----

    fun refreshTrash() {
        viewModelScope.launch {
            val trash = runCatching { fileRepo.listTrash() }.getOrDefault(emptyList())
            _uiState.update { it.copy(trashItems = trash) }
        }
    }

    fun moveShortcutToTrash(shortcut: DesktopShortcut) {
        val filePath = (shortcut.target as? ShortcutTarget.DesktopFile)?.path ?: return
        viewModelScope.launch {
            fileRepo.moveToTrash(File(filePath))
                .onSuccess {
                    toast("'${shortcut.label}' Çöp Kutusuna taşındı.")
                    refreshAll()
                }
                .onFailure { toast("Çöp Kutusuna taşınamadı: ${it.message}") }
        }
    }

    fun restoreTrashItem(item: TrashItem) {
        viewModelScope.launch {
            fileRepo.restoreFromTrash(item)
                .onSuccess {
                    toast("'${item.name}' geri yüklendi.")
                    refreshAll()
                }
                .onFailure { toast("Geri yüklenemedi: ${it.message}") }
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            fileRepo.emptyTrash()
                .onSuccess { count ->
                    toast("Çöp Kutusu boşaltıldı ($count öğe silindi).")
                    refreshTrash()
                }
                .onFailure { toast("Boşaltılamadı: ${it.message}") }
        }
    }

    // ---- Keyboard & Ctrl+Alt+Del ----

    fun toggleKeyboard() {
        _uiState.update { it.copy(isKeyboardOpen = !it.isKeyboardOpen, contextMenu = null) }
    }

    fun closeKeyboard() {
        _uiState.update { it.copy(isKeyboardOpen = false) }
    }

    fun openCtrlAltDelDialog() {
        _uiState.update {
            it.copy(
                isCtrlAltDelOpen = true,
                isStartMenuOpen = false,
                isSearchFlyoutOpen = false,
                isActionCenterOpen = false,
                contextMenu = null
            )
        }
    }

    fun closeCtrlAltDelDialog() {
        _uiState.update { it.copy(isCtrlAltDelOpen = false) }
    }

    fun addClipboardHistory(text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        _uiState.update { s ->
            s.copy(clipboardHistory = (listOf(clean) + s.clipboardHistory.filterNot { it == clean }).take(8))
        }
    }

    fun handleFKeyBinding(binding: FKeyBinding) {
        when (binding.actionType) {
            FKeyActionType.LAUNCHER_TOOL -> {
                if (binding.payload == "reload") {
                    refreshAll()
                    toast("Masaüstü yenilendi.")
                } else {
                    val tool = SystemToolType.entries.firstOrNull { it.id == binding.payload }
                    if (tool != null) openSystemWindow(tool)
                }
            }
            FKeyActionType.GO_HOME -> {
                dismissOverlays()
                closeKeyboard()
            }
            FKeyActionType.SHELL_COMMAND -> {
                openSystemWindow(SystemToolType.TERMINAL, initialTerminalCommand = binding.payload)
            }
            FKeyActionType.INSERT_TEXT -> {
                addClipboardHistory(binding.payload)
                toast("Panoya eklendi: ${binding.payload}")
            }
            FKeyActionType.SHORTCUT_COMBO -> {
                when (binding.payload.uppercase()) {
                    "CTRL+C" -> toast("Kopyala kısayolu tetiklendi")
                    "CTRL+V" -> pasteClipboard()
                    "CTRL+Z" -> performUndo()
                    "CTRL+A" -> toast("Tümünü seç kısayolu")
                }
            }
            FKeyActionType.NONE -> Unit
        }
    }

    // ---- Desktop / Start / Action Center / Context Menu ----

    fun toggleStartMenu(tab: StartMenuTab = StartMenuTab.HOME) {
        _uiState.update {
            val opening = !it.isStartMenuOpen || it.startMenuTab != tab
            it.copy(
                isStartMenuOpen = opening,
                startMenuTab = if (opening) tab else StartMenuTab.HOME,
                isSearchFlyoutOpen = false,
                isActionCenterOpen = false,
                contextMenu = null,
                selectedShortcutId = null
            )
        }
    }

    fun setStartMenuTab(tab: StartMenuTab) {
        _uiState.update { it.copy(startMenuTab = tab) }
    }

    fun setStartSearchQuery(query: String) {
        _uiState.update { it.copy(startSearchQuery = query) }
    }

    fun toggleSearchFlyout() {
        _uiState.update {
            val opening = !it.isSearchFlyoutOpen
            it.copy(
                isSearchFlyoutOpen = opening,
                isStartMenuOpen = false,
                isActionCenterOpen = false,
                contextMenu = null,
                selectedShortcutId = null
            )
        }
    }

    fun setGlobalSearchQuery(query: String) {
        _uiState.update { it.copy(globalSearchQuery = query) }
    }

    fun closeSearchFlyout() {
        _uiState.update { it.copy(isSearchFlyoutOpen = false) }
    }

    fun dismissOverlays() {
        _uiState.update {
            it.copy(
                isStartMenuOpen = false,
                isSearchFlyoutOpen = false,
                isActionCenterOpen = false,
                contextMenu = null,
                selectedShortcutId = null
            )
        }
    }

    fun toggleActionCenter(tab: ActionCenterTab? = null) {
        _uiState.update {
            val targetTab = tab ?: it.actionCenterTab
            val opening = !it.isActionCenterOpen || (tab != null && it.actionCenterTab != tab)
            it.copy(
                isActionCenterOpen = opening,
                actionCenterTab = if (opening) targetTab else it.actionCenterTab,
                isStartMenuOpen = false,
                isSearchFlyoutOpen = false,
                contextMenu = null
            )
        }
        if (tab == ActionCenterTab.NOTIFICATIONS || (_uiState.value.isActionCenterOpen && _uiState.value.actionCenterTab == ActionCenterTab.NOTIFICATIONS)) {
            refreshNotifications()
        }
    }

    fun toggleAeroPeek() {
        _uiState.update { it.copy(isAeroPeekActive = !it.isAeroPeekActive) }
    }

    fun showContextMenu(xPx: Float, yPx: Float, target: DesktopShortcut?) {
        _uiState.update {
            it.copy(
                contextMenu = ContextMenuState(xPx, yPx, target),
                selectedShortcutId = target?.id,
                isStartMenuOpen = false,
                isSearchFlyoutOpen = false,
                isActionCenterOpen = false
            )
        }
    }

    fun dismissContextMenu() {
        _uiState.update { it.copy(contextMenu = null) }
    }

    // ---- Shortcuts & App Launching ----

    fun openShortcut(
        shortcut: DesktopShortcut,
        screenWidthPx: Int,
        screenHeightPx: Int,
        forceFreeform: Boolean? = null
    ) {
        _uiState.update {
            it.copy(
                selectedShortcutId = shortcut.id,
                isStartMenuOpen = false,
                isSearchFlyoutOpen = false,
                contextMenu = null,
                isAeroPeekActive = false
            )
        }
        when (val target = shortcut.target) {
            is ShortcutTarget.SystemTool -> openSystemWindow(target.tool)
            is ShortcutTarget.DesktopFile -> {
                val f = File(target.path)
                if (f.isDirectory) {
                    openSystemWindow(SystemToolType.DOCUMENTS)
                } else {
                    if (!fileRepo.openWithSystem(f)) toast("${shortcut.label} açılamadı.")
                }
            }
            is ShortcutTarget.AndroidApp -> {
                val settings = _uiState.value.settings
                val gm = settings.gameModeConfig
                val isGame = DesktopRules.matchesGamesFolder(shortcut)
                if (isGame) {
                    gm.gameProfiles[target.packageName]?.let { profile ->
                        updateSettings { s -> s.copy(targetRefreshRateHz = profile.refreshRateHz) }
                        applySystemRefreshRate(profile.refreshRateHz)
                    }
                    if (gm.autoCleanRamOnEnable) {
                        cleanRamNow(silent = true)
                    }
                }
                val useFreeform = forceFreeform ?: if (settings.globalFreeformEnabled) {
                    target.packageName !in settings.fullscreenExceptionPackages
                } else {
                    target.packageName in settings.freeformAppPackages
                }
                val snapMode = settings.appSnapModes[target.packageName] ?: WindowSnapMode.FREE
                viewModelScope.launch {
                    val launchResult = appRepo.launchAndroidApp(
                        packageName = target.packageName,
                        activityName = target.activityName,
                        useFreeform = useFreeform,
                        snapMode = snapMode,
                        screenWidthPx = screenWidthPx,
                        screenHeightPx = screenHeightPx,
                        tryVirtualDisplay = settings.experimentalVirtualDisplay
                    )
                    if (!launchResult.success) {
                        toast(launchResult.detail.ifBlank { "${shortcut.label} başlatılamadı." })
                    } else {
                        if (launchResult.detail.isNotBlank()) {
                            toast(launchResult.detail)
                        }
                        delay(500L)
                        val snap = telemetryMonitor.sample(
                            overheatThresholdC = gm.overheatThresholdC,
                            measuredFps = _uiState.value.systemStatus.refreshRateHz
                        )
                        val extraRecent = ShellBackend.listRecentPackages()
                        val bgApps = computeBackgroundApps(snap.processes, _uiState.value.installedApps, extraRecent)
                        _uiState.update { s ->
                            s.copy(
                                telemetry = snap,
                                backgroundApps = bgApps,
                                taskbarItems = syncTaskbarItems(s.openWindows, bgApps)
                            )
                        }
                    }
                }
            }
        }
    }

    fun openAppInTerminal(shortcut: DesktopShortcut) {
        val pkg = (shortcut.target as? ShortcutTarget.AndroidApp)?.packageName ?: return
        val cmd = "dumpsys package $pkg | head -n 25"
        openSystemWindow(SystemToolType.TERMINAL, initialTerminalCommand = cmd)
    }

    fun moveShortcutOffset(shortcutId: String, newX: Float, newY: Float) {
        updateSettings { s ->
            val updated = s.desktopCustomOffsets.toMutableMap()
            updated[shortcutId] = newX to newY
            s.copy(desktopCustomOffsets = updated, autoAlignIcons = false)
        }
    }

    fun moveShortcutOrder(fromId: String, toId: String) {
        if (fromId == toId) return
        val ids = _uiState.value.desktopShortcuts.map { it.id }.toMutableList()
        val fromIdx = ids.indexOf(fromId)
        val toIdx = ids.indexOf(toId)
        if (fromIdx < 0 || toIdx < 0) return
        val moved = ids.removeAt(fromIdx)
        ids.add(toIdx, moved)
        updateSettings { it.copy(sortOrder = SortOrder.CUSTOM, customShortcutOrder = ids) }
    }

    // ---- Clipboard / Undo / Create New Items / Rename / Icon Edit ----

    fun copyShortcut(shortcut: DesktopShortcut, isCut: Boolean = false) {
        val filePath = (shortcut.target as? ShortcutTarget.DesktopFile)?.path
        _uiState.update {
            it.copy(
                clipboard = ClipboardPayload(shortcut.label, shortcut, filePath, isCut),
                contextMenu = null
            )
        }
        addClipboardHistory(shortcut.label)
        toast(if (isCut) "'${shortcut.label}' kesildi." else "'${shortcut.label}' kopyalandı.")
    }

    fun pasteClipboard() {
        val clip = _uiState.value.clipboard ?: run {
            toast("Panoda öğe yok.")
            return
        }
        _uiState.update { it.copy(contextMenu = null) }
        val filePath = clip.filePath
        if (filePath != null) {
            viewModelScope.launch {
                val src = File(filePath)
                if (src.exists()) {
                    fileRepo.copyTo(src, fileRepo.getDesktopDirectory())
                        .onSuccess {
                            if (clip.isCut) fileRepo.delete(src)
                            toast("'${clip.label}' yapıştırıldı.")
                            refreshAll()
                        }
                        .onFailure { toast("Yapıştırılamadı: ${it.message}") }
                }
            }
        } else if (clip.shortcut != null) {
            val prevHidden = _uiState.value.settings.hiddenShortcutIds
            if (clip.shortcut.id in prevHidden) {
                updateSettings { it.copy(hiddenShortcutIds = it.hiddenShortcutIds - clip.shortcut.id) }
                toast("'${clip.label}' masaüstüne geri eklendi.")
            } else {
                toast("'${clip.label}' kısayolu zaten masaüstünde.")
            }
        }
    }

    fun pushUndo(action: UndoAction) {
        if (undoStack.size >= 15) undoStack.removeFirst()
        undoStack.addLast(action)
        _uiState.update { it.copy(canUndo = true) }
    }

    fun performUndo() {
        val action = undoStack.removeLastOrNull() ?: return
        action.restore()
        _uiState.update { it.copy(canUndo = undoStack.isNotEmpty(), contextMenu = null) }
        toast("Geri alındı: ${action.description}")
    }

    fun hideShortcut(shortcut: DesktopShortcut) {
        val prev = _uiState.value.settings.hiddenShortcutIds
        pushUndo(UndoAction("'${shortcut.label}' gizleme") {
            updateSettings { it.copy(hiddenShortcutIds = prev) }
        })
        updateSettings { it.copy(hiddenShortcutIds = it.hiddenShortcutIds + shortcut.id) }
        dismissContextMenu()
        toast("'${shortcut.label}' masaüstünden gizlendi.")
    }

    fun openNewItemDialog(type: NewItemType) {
        _uiState.update { it.copy(newItemDialogType = type, contextMenu = null) }
    }

    fun closeNewItemDialog() {
        _uiState.update { it.copy(newItemDialogType = null) }
    }

    fun createDesktopItem(type: NewItemType, name: String) {
        closeNewItemDialog()
        viewModelScope.launch {
            val desktop = fileRepo.getDesktopDirectory()
            val result = when (type) {
                NewItemType.FOLDER -> fileRepo.createFolder(desktop, name)
                NewItemType.TEXT_FILE -> fileRepo.createTextFile(desktop, name, "")
                NewItemType.ARCHIVE -> fileRepo.createZipArchive(desktop, name)
                NewItemType.SHORTCUT -> fileRepo.createTextFile(desktop, "$name.lnk", "PadDesk Shortcut: $name")
            }
            result.onSuccess {
                toast("'${it.name}' masaüstünde oluşturuldu.")
                refreshAll()
            }.onFailure { toast("Oluşturulamadı: ${it.message}") }
        }
    }

    fun openRenameDialog(shortcut: DesktopShortcut) {
        _uiState.update { it.copy(renameDialogTarget = shortcut, contextMenu = null) }
    }

    fun closeRenameDialog() {
        _uiState.update { it.copy(renameDialogTarget = null) }
    }

    fun applyRename(shortcut: DesktopShortcut, newName: String) {
        closeRenameDialog()
        val trimmed = newName.trim()
        if (trimmed.isBlank()) return
        if (shortcut.target is ShortcutTarget.DesktopFile) {
            viewModelScope.launch {
                fileRepo.rename(File(shortcut.target.path), trimmed)
                    .onSuccess {
                        toast("Ad değiştirildi: ${it.name}")
                        refreshAll()
                    }
                    .onFailure { toast("Yeniden adlandırılamadı.") }
            }
        } else {
            val prevMap = _uiState.value.settings.customAppNames
            pushUndo(UndoAction("Ad değişikliği") {
                updateSettings { it.copy(customAppNames = prevMap) }
            })
            updateSettings { it.copy(customAppNames = it.customAppNames + (shortcut.id to trimmed)) }
            toast("Yeni ad kaydedildi: $trimmed")
        }
    }

    fun openIconEditDialog(shortcut: DesktopShortcut) {
        _uiState.update { it.copy(iconEditDialogTarget = shortcut, contextMenu = null) }
    }

    fun closeIconEditDialog() {
        _uiState.update { it.copy(iconEditDialogTarget = null) }
    }

    fun applyIconColor(shortcutId: String, colorHex: Long?) {
        updateSettings { s ->
            val updated = s.customAppIconColors.toMutableMap()
            if (colorHex == null) updated.remove(shortcutId) else updated[shortcutId] = colorHex
            s.copy(customAppIconColors = updated)
        }
    }

    fun applyIconUri(shortcutId: String, uriString: String?) {
        if (uriString == null) {
            updateSettings { s ->
                val updated = s.customAppIconUris.toMutableMap()
                updated.remove(shortcutId)
                s.copy(customAppIconUris = updated)
            }
            return
        }
        viewModelScope.launch {
            runCatching { appRepo.loadCustomIconBitmap(uriString) }
            updateSettings { s ->
                val updated = s.customAppIconUris.toMutableMap()
                updated[shortcutId] = uriString
                s.copy(customAppIconUris = updated)
            }
        }
    }

    fun openWithAppDialog(shortcut: DesktopShortcut) {
        _uiState.update { it.copy(withAppDialogTarget = shortcut, contextMenu = null) }
    }

    fun closeWithAppDialog() {
        _uiState.update { it.copy(withAppDialogTarget = null) }
    }

    fun openAppInfo(pkg: String) = appRepo.openAppInfo(pkg)
    fun uninstallApp(pkg: String) = appRepo.requestUninstall(pkg)
    fun openInStore(pkg: String) = appRepo.openInStore(pkg)
    fun shareApp(label: String, pkg: String) = appRepo.sharePackageText(label, pkg)

    // ---- Internal Window System ----

    fun openSystemWindow(
        tool: SystemToolType,
        initialCategory: ControlPanelCategory? = null,
        initialSettingsCategory: Win11SettingsCategory? = null,
        initialTerminalCommand: String? = null
    ) {
        if (tool == SystemToolType.NOTIFICATIONS) {
            toggleActionCenter(ActionCenterTab.NOTIFICATIONS)
            return
        }
        val effectiveTool = if (tool == SystemToolType.NETWORK) SystemToolType.CONTROL_PANEL else tool
        val effectiveCat = if (tool == SystemToolType.NETWORK) ControlPanelCategory.NETWORK else initialCategory
        val title = getApplication<Application>().getString(effectiveTool.labelRes)
        _uiState.update { state ->
            val existing = state.openWindows.firstOrNull { it.tool == effectiveTool }
            val nextZ = ++zCounter
            val windows = if (existing != null) {
                state.openWindows.map { w ->
                    if (w.id == existing.id) {
                        w.copy(
                            isMinimized = false,
                            zIndex = nextZ,
                            initialCategory = effectiveCat ?: w.initialCategory,
                            initialSettingsCategory = initialSettingsCategory ?: w.initialSettingsCategory,
                            initialTerminalCommand = initialTerminalCommand ?: w.initialTerminalCommand
                        )
                    } else w
                }
            } else {
                val offset = (state.openWindows.size % 5) * 26f
                val defaultW = when (effectiveTool) {
                    SystemToolType.APPS -> 780f
                    SystemToolType.SETTINGS -> 760f
                    SystemToolType.GAMES_FOLDER -> 740f
                    SystemToolType.PERSONALIZE, SystemToolType.CONTROL_PANEL -> 720f
                    SystemToolType.SYSTEM_UI -> 700f
                    SystemToolType.GAME_MODE -> 680f
                    else -> 660f
                }
                val defaultH = when (effectiveTool) {
                    SystemToolType.APPS -> 500f
                    SystemToolType.GAMES_FOLDER -> 470f
                    SystemToolType.SETTINGS, SystemToolType.GAME_MODE, SystemToolType.SYSTEM_UI -> 480f
                    else -> 440f
                }
                state.openWindows + DesktopWindow(
                    id = effectiveTool.id,
                    title = title,
                    tool = effectiveTool,
                    xDp = 56f + offset,
                    yDp = 24f + offset,
                    widthDp = defaultW,
                    heightDp = defaultH,
                    zIndex = nextZ,
                    initialCategory = effectiveCat,
                    initialSettingsCategory = initialSettingsCategory,
                    initialTerminalCommand = initialTerminalCommand
                )
            }
            state.copy(
                openWindows = windows,
                taskbarItems = syncTaskbarItems(windows, state.backgroundApps),
                isStartMenuOpen = false,
                isSearchFlyoutOpen = false,
                isActionCenterOpen = false,
                contextMenu = null,
                isAeroPeekActive = false
            )
        }
        if (effectiveTool == SystemToolType.RECYCLE_BIN) refreshTrash()
        if (effectiveTool == SystemToolType.SETTINGS || effectiveTool == SystemToolType.SYSTEM_UI) {
            refreshDefaultLauncherAndFreeformStatus()
        }
        if (initialTerminalCommand != null) {
            runTerminalCommand(initialTerminalCommand, TerminalMode.SHELL)
        }
        updateTelemetryPollingState()
    }

    fun focusWindow(windowId: String) {
        _uiState.update { state ->
            val nextZ = ++zCounter
            val windows = state.openWindows.map { w ->
                if (w.id == windowId) w.copy(zIndex = nextZ, isMinimized = false) else w
            }
            state.copy(
                openWindows = windows,
                taskbarItems = syncTaskbarItems(windows, state.backgroundApps),
                isStartMenuOpen = false,
                isSearchFlyoutOpen = false,
                isActionCenterOpen = false,
                contextMenu = null
            )
        }
        updateTelemetryPollingState()
    }

    fun minimizeWindow(windowId: String) {
        _uiState.update { state ->
            val windows = state.openWindows.map { w ->
                if (w.id == windowId) w.copy(isMinimized = true) else w
            }
            state.copy(openWindows = windows, taskbarItems = syncTaskbarItems(windows, state.backgroundApps))
        }
        appRepo.clearUnusedIcons()
        updateTelemetryPollingState()
    }

    fun closeWindow(windowId: String) {
        _uiState.update { state ->
            val windows = state.openWindows.filterNot { it.id == windowId }
            state.copy(openWindows = windows, taskbarItems = syncTaskbarItems(windows, state.backgroundApps))
        }
        updateTelemetryPollingState()
    }

    fun setWindowSnap(windowId: String, snapMode: WindowSnapMode) {
        _uiState.update { state ->
            val nextZ = ++zCounter
            val windows = state.openWindows.map { w ->
                if (w.id == windowId) {
                    val target = if (w.snapMode == snapMode && snapMode != WindowSnapMode.FREE) WindowSnapMode.FREE else snapMode
                    w.copy(snapMode = target, isMinimized = false, zIndex = nextZ)
                } else w
            }
            state.copy(openWindows = windows, taskbarItems = syncTaskbarItems(windows, state.backgroundApps))
        }
    }

    fun moveWindowBy(windowId: String, dxDp: Float, dyDp: Float, maxW: Float, maxH: Float) {
        _uiState.update { state ->
            val windows = state.openWindows.map { w ->
                if (w.id == windowId && w.snapMode == WindowSnapMode.FREE) {
                    val clampedX = (w.xDp + dxDp).coerceIn(-w.widthDp * 0.4f, (maxW - 80f).coerceAtLeast(0f))
                    val clampedY = (w.yDp + dyDp).coerceIn(0f, (maxH - 48f).coerceAtLeast(0f))
                    w.copy(xDp = clampedX, yDp = clampedY)
                } else w
            }
            state.copy(openWindows = windows)
        }
    }

    fun resizeWindowBy(windowId: String, dwDp: Float, dhDp: Float, maxW: Float, maxH: Float) {
        _uiState.update { state ->
            val windows = state.openWindows.map { w ->
                if (w.id == windowId && w.snapMode == WindowSnapMode.FREE) {
                    val newW = (w.widthDp + dwDp).coerceIn(300f, maxW.coerceAtLeast(320f))
                    val newH = (w.heightDp + dhDp).coerceIn(220f, maxH.coerceAtLeast(240f))
                    w.copy(widthDp = newW, heightDp = newH)
                } else w
            }
            state.copy(openWindows = windows)
        }
    }

    fun onTaskbarItemClick(itemId: String) {
        if (itemId.startsWith("bg_")) {
            val pkg = itemId.removePrefix("bg_")
            val sc = _uiState.value.installedApps.firstOrNull {
                (it.target as? ShortcutTarget.AndroidApp)?.packageName == pkg
            }
            viewModelScope.launch {
                if (ShellBackend.isElevatedReady()) {
                    val res = ShellBackend.moveTaskToFrontOrStop(pkg, stop = false)
                    if (res.exitCode == 0) return@launch
                }
                if (sc != null) {
                    openShortcut(sc, 1280, 800)
                }
            }
            return
        }
        val win = _uiState.value.openWindows.firstOrNull { it.id == itemId } ?: return
        val topZ = _uiState.value.openWindows.filterNot { it.isMinimized }.maxOfOrNull { it.zIndex } ?: -1
        if (win.isMinimized || win.zIndex != topZ) {
            focusWindow(itemId)
        } else {
            minimizeWindow(itemId)
        }
    }

    fun closeTaskbarItem(item: TaskbarItem) {
        if (item.isBackgroundApp && !item.packageName.isNullOrBlank()) {
            killProcess(item.packageName)
        } else {
            closeWindow(item.id)
        }
    }

    private fun computeBackgroundApps(
        processes: List<com.example.model.ProcessInfoItem>,
        installedApps: List<DesktopShortcut>,
        extraRecentPackages: List<String> = emptyList()
    ): List<DesktopShortcut> {
        val ownPkg = getApplication<Application>().packageName
        val appByPkg = installedApps
            .mapNotNull { sc ->
                val pkg = (sc.target as? ShortcutTarget.AndroidApp)?.packageName ?: return@mapNotNull null
                pkg to sc
            }
            .toMap()
        return (processes.map { it.packageName } + extraRecentPackages)
            .distinct()
            .filter { it != ownPkg }
            .mapNotNull { appByPkg[it] }
            .take(12)
    }

    private fun syncTaskbarItems(
        windows: List<DesktopWindow>,
        backgroundApps: List<DesktopShortcut> = _uiState.value.backgroundApps
    ): List<TaskbarItem> {
        val topZ = windows.filterNot { it.isMinimized }.maxOfOrNull { it.zIndex } ?: -1
        val internalItems = windows.map { w ->
            TaskbarItem(
                id = w.id,
                label = w.title,
                target = ShortcutTarget.SystemTool(w.tool),
                isMinimized = w.isMinimized,
                isFocused = !w.isMinimized && w.zIndex == topZ
            )
        }
        val bgItems = backgroundApps.mapNotNull { sc ->
            val target = sc.target as? ShortcutTarget.AndroidApp ?: return@mapNotNull null
            TaskbarItem(
                id = "bg_${target.packageName}",
                label = sc.label,
                target = target,
                appIcon = sc.appIcon,
                isMinimized = true,
                isFocused = false,
                isBackgroundApp = true,
                packageName = target.packageName
            )
        }
        return internalItems + bgItems
    }

    // ---- Terminal (Shell + Shizuku + Termux) ----

    fun setTerminalMode(mode: TerminalMode) {
        _uiState.update { it.copy(terminalMode = mode) }
    }

    fun clearTerminal() {
        _uiState.update { it.copy(terminalLines = emptyList()) }
    }

    fun runTerminalCommand(rawCommand: String, modeOverride: TerminalMode? = null) {
        val cmd = rawCommand.trim()
        if (cmd.isBlank()) return
        if (cmd.equals("clear", ignoreCase = true) || cmd.equals("cls", ignoreCase = true)) {
            clearTerminal()
            return
        }
        val mode = modeOverride ?: _uiState.value.terminalMode
        _uiState.update {
            it.copy(
                terminalHistory = (it.terminalHistory + cmd).takeLast(40),
                isTerminalRunning = true
            )
        }
        val backend = ShellBackend.activeBackend()
        val prefix = when {
            mode == TerminalMode.TERMUX -> "termux$"
            backend == com.example.data.ShellBackendType.WIRELESS_ADB -> "adb#"
            backend == com.example.data.ShellBackendType.SHIZUKU -> "shizuku#"
            else -> "shell$"
        }
        appendTerminalLine("$prefix $cmd", TerminalLine.Kind.COMMAND)

        if (mode == TerminalMode.TERMUX) {
            if (!TermuxBridge.isInstalled(getApplication())) {
                appendTerminalLine("Termux cihazda yüklü değil. 'Kablosuz ADB' sekmesindeki gömülü kurulum notlarını inceleyin.", TerminalLine.Kind.ERROR)
                _uiState.update { it.copy(isTerminalRunning = false) }
                return
            }
            TermuxBridge.executeInBackground(getApplication(), cmd)
                .onFailure { err ->
                    appendTerminalLine("Termux çağrısı başarısız: ${err.message}", TerminalLine.Kind.ERROR)
                    _uiState.update { it.copy(isTerminalRunning = false) }
                }
        } else {
            viewModelScope.launch {
                val res = ShellBackend.runCommand(cmd)
                if (res.stdout.isNotBlank()) appendTerminalLine(res.stdout, TerminalLine.Kind.OUTPUT)
                if (res.stderr.isNotBlank()) appendTerminalLine(res.stderr, TerminalLine.Kind.ERROR)
                if (res.stdout.isBlank() && res.stderr.isBlank()) {
                    appendTerminalLine("[Çıkış kodu: ${res.exitCode} · ${res.backend.label}]", TerminalLine.Kind.SYSTEM)
                }
                _uiState.update { it.copy(isTerminalRunning = false) }
            }
        }
    }

    private fun appendTerminalLine(text: String, kind: TerminalLine.Kind) {
        _uiState.update { state ->
            val lines = (state.terminalLines + TerminalLine(lineSeq.getAndIncrement(), text, kind)).takeLast(250)
            state.copy(terminalLines = lines)
        }
    }

    // ---- Task Manager / Game Mode Telemetry ----

    private fun updateTelemetryPollingState() {
        val st = _uiState.value
        val active = st.settings.gameModeEnabled || st.openWindows.any {
            (it.tool == SystemToolType.TASK_MANAGER || it.tool == SystemToolType.GAME_MODE || it.tool == SystemToolType.COMPUTER || it.tool == SystemToolType.SETTINGS) && !it.isMinimized
        }
        if (active) {
            if (telemetryJob == null || telemetryJob?.isActive != true) {
                telemetryJob = viewModelScope.launch {
                    while (true) {
                        val cur = _uiState.value
                        val snap = telemetryMonitor.sample(
                            overheatThresholdC = cur.settings.gameModeConfig.overheatThresholdC,
                            measuredFps = cur.systemStatus.refreshRateHz
                        )
                        val extraRecent = ShellBackend.listRecentPackages()
                        val bgApps = computeBackgroundApps(snap.processes, cur.installedApps, extraRecent)
                        _uiState.update { s ->
                            s.copy(
                                telemetry = snap,
                                backgroundApps = bgApps,
                                taskbarItems = syncTaskbarItems(s.openWindows, bgApps)
                            )
                        }
                        val peakTemp = maxOf(snap.batteryTempC, snap.cpuTempC ?: 0f)
                        GameOverlayController.update(
                            context = getApplication(),
                            visible = cur.settings.gameModeEnabled && cur.settings.gameModeConfig.showInGameOverlay,
                            fps = snap.fpsEstimate,
                            tempC = peakTemp,
                            overheat = snap.overheatWarning
                        )
                        delay(1_200L)
                    }
                }
            }
        } else {
            telemetryJob?.cancel()
            telemetryJob = null
            GameOverlayController.hide(getApplication())
        }
    }

    fun killProcess(packageName: String) {
        viewModelScope.launch {
            val msg = telemetryMonitor.killApp(packageName)
            toast(msg)
            val cur = _uiState.value
            val snap = telemetryMonitor.sample(
                overheatThresholdC = cur.settings.gameModeConfig.overheatThresholdC,
                measuredFps = cur.systemStatus.refreshRateHz
            )
            val extraRecent = ShellBackend.listRecentPackages()
            val bgApps = computeBackgroundApps(snap.processes, cur.installedApps, extraRecent)
            _uiState.update { s ->
                s.copy(
                    telemetry = snap,
                    backgroundApps = bgApps,
                    taskbarItems = syncTaskbarItems(s.openWindows, bgApps)
                )
            }
        }
    }

    // ---- Power Options ----

    fun runPowerAction(action: String) {
        dismissOverlays()
        closeCtrlAltDelDialog()
        if (action == "reload") {
            refreshAll()
            toast("Masaüstü yenilendi.")
            return
        }
        viewModelScope.launch {
            if (ShellBackend.isElevatedReady()) {
                val res = ShellBackend.powerAction(action)
                if (res.exitCode != 0) toast("Güç eylemi başarısız: ${res.stderr.ifBlank { "Yetki yok" }}")
            } else {
                toast("Kapatma/yeniden başlatma için Kablosuz ADB veya Shizuku gerekir.")
            }
        }
    }

    fun toast(message: String) {
        msgJob?.cancel()
        _uiState.update { it.copy(statusMessage = message) }
        msgJob = viewModelScope.launch {
            delay(2_600L)
            _uiState.update { it.copy(statusMessage = null) }
        }
    }
}
