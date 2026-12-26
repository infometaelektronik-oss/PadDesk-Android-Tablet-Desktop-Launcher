package com.example.data

import com.example.model.NotificationItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class ShellBackendType(val label: String) {
    WIRELESS_ADB("Kablosuz ADB"),
    SHIZUKU("Shizuku"),
    LOCAL_SHELL("Yerel Shell")
}

data class ShellResult(
    val exitCode: Int,
    val stdout: String,
    val stderr: String,
    val usedShizuku: Boolean,
    val backend: ShellBackendType = ShellBackendType.LOCAL_SHELL
)

/**
 * Unified privileged command router for PadDesk.
 * Priority: In-app Wireless ADB -> Shizuku fallback -> local unprivileged `sh`.
 */
object ShellBackend {

    fun activeBackend(): ShellBackendType = when {
        WirelessAdbClient.isConnected() -> ShellBackendType.WIRELESS_ADB
        ShizukuBridge.hasPermission() -> ShellBackendType.SHIZUKU
        else -> ShellBackendType.LOCAL_SHELL
    }

    fun isElevatedReady(): Boolean =
        WirelessAdbClient.isConnected() || ShizukuBridge.hasPermission()

    suspend fun runCommand(command: String): ShellResult = withContext(Dispatchers.IO) {
        if (WirelessAdbClient.isConnected()) {
            val res = WirelessAdbClient.runShell(command)
            if (res.exitCode == 0) return@withContext res
        }
        val fallback = ShizukuBridge.runCommand(command)
        ShellResult(
            exitCode = fallback.exitCode,
            stdout = fallback.stdout,
            stderr = fallback.stderr,
            usedShizuku = fallback.usedShizuku,
            backend = if (fallback.usedShizuku) ShellBackendType.SHIZUKU else ShellBackendType.LOCAL_SHELL
        )
    }

    suspend fun enableGlobalFreeformSupport(): ShellResult = runCommand(
        "settings put global enable_freeform_support 1 && " +
            "settings put global force_resizable_activities 1 && " +
            "settings put global enable_non_resizable_multi_window 1"
    )

    suspend fun isGlobalFreeformEnabled(): Boolean {
        if (!isElevatedReady()) return false
        val res = runCommand("settings get global enable_freeform_support")
        return res.exitCode == 0 && res.stdout.trim() == "1"
    }

    internal fun extractTaskId(dumpOutput: String, packageName: String): Int? {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._]"), "")
        if (safePkg.isBlank() || dumpOutput.isBlank()) return null
        val escaped = Regex.escape(safePkg)
        val patterns = listOf(
            // AOSP `am stack list`: taskId=123: com.example.app/
            Regex("taskId=(\\d+):\\s*$escaped/"),
            // Android 13/14 `dumpsys activity activities`: * Task{... #123 ... A=10234:com.example.app
            Regex("Task\\{[^\\n]*#(\\d+)[^\\n]*(?:A=\\d+:|I=)$escaped(?:[\\s/}]|$)"),
            // Legacy format: id=123 ... com.example.app/
            Regex("id=(\\d+)[^\\n]*$escaped/")
        )
        for (regex in patterns) {
            val id = regex.find(dumpOutput)?.groupValues?.getOrNull(1)?.toIntOrNull()
            if (id != null) return id
        }
        return null
    }

    suspend fun launchFreeformViaShell(
        packageName: String,
        activityName: String,
        displayId: Int? = null
    ): ShellResult {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._]"), "")
        val safeAct = activityName.replace(Regex("[^a-zA-Z0-9._$]"), "")
        val displayFlag = displayId?.let { "--display $it " }.orEmpty()
        // AOSP `am start` does NOT accept `--bounds`; bounds are applied afterwards via `am task resize`.
        val primary = runCommand("am start $displayFlag--windowingMode 5 -n $safePkg/$safeAct")
        if (primary.exitCode == 0 &&
            !primary.stdout.contains("Unknown option", ignoreCase = true) &&
            !primary.stdout.contains("Error type ", ignoreCase = true)
        ) {
            return primary
        }
        return runCommand("cmd activity start-activity $displayFlag--windowingMode 5 -n $safePkg/$safeAct")
    }

    suspend fun resizeTaskForPackage(
        packageName: String,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int
    ): ShellResult {
        if (!isElevatedReady()) return ShellResult(-1, "", "Yetki yok", usedShizuku = false)
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._]"), "")
        val dump = runCommand("am stack list 2>/dev/null || dumpsys activity activities 2>/dev/null | head -n 400")
        if (dump.exitCode != 0 || dump.stdout.isBlank()) {
            return ShellResult(-1, "", "Görev listesi okunamadı", usedShizuku = false)
        }
        val taskId = extractTaskId(dump.stdout, safePkg)
            ?: return ShellResult(-1, "", "$safePkg görev kimliği bulunamadı", usedShizuku = false)
        val primary = runCommand("am task resize $taskId $left $top $right $bottom")
        if (primary.exitCode == 0 && !primary.stdout.contains("Unknown", ignoreCase = true)) {
            return primary
        }
        return runCommand("cmd activity task resize $taskId $left $top $right $bottom")
    }

    suspend fun clearOverlayDisplays(): ShellResult =
        runCommand("settings delete global overlay_display_devices")

    suspend fun diagnoseFreeformEnvironment(): String = withContext(Dispatchers.IO) {
        val backend = activeBackend()
        val adbState = WirelessAdbClient.state.value
        val sb = StringBuilder()
        sb.appendLine("=== PadDesk Pencere Modu & ADB Teşhis Raporu ===")
        sb.appendLine("Aktif Köprü: ${backend.label}")
        sb.appendLine("Kablosuz ADB: ${adbState.statusText}")
        if (adbState.discoveredHost != null) {
            sb.appendLine("mDNS Bulunan: ${adbState.discoveredHost} (bağlantı=${adbState.discoveredConnectPort ?: "-"}, eşleştirme=${adbState.discoveredPairingPort ?: "-"})")
        }
        sb.appendLine("Shizuku: ${if (ShizukuBridge.hasPermission()) "Yetkili" else if (ShizukuBridge.isBinderAvailable()) "Çalışıyor (izin yok)" else "Kapalı"}")
        if (!isElevatedReady()) {
            sb.appendLine("Not: Sistem Freeform bayraklarını okumak ve değiştirmek için Kablosuz ADB veya Shizuku bağlantısı gerekir.")
            return@withContext sb.toString().trimEnd()
        }
        suspend fun readSetting(key: String): String {
            val res = runCommand("settings get global $key")
            return if (res.exitCode == 0) res.stdout.trim().ifBlank { "null" } else "hata(${res.exitCode})"
        }
        sb.appendLine("enable_freeform_support = ${readSetting("enable_freeform_support")}")
        sb.appendLine("force_resizable_activities = ${readSetting("force_resizable_activities")}")
        sb.appendLine("enable_non_resizable_multi_window = ${readSetting("enable_non_resizable_multi_window")}")
        sb.appendLine("overlay_display_devices = ${readSetting("overlay_display_devices")}")
        val displays = runCommand("dumpsys display 2>/dev/null | grep -E 'mDisplayId=' | head -n 10")
        sb.appendLine("Ekranlar:")
        if (displays.exitCode == 0 && displays.stdout.isNotBlank()) {
            displays.stdout.lines().forEach { sb.appendLine("  ${it.trim()}") }
        } else {
            sb.appendLine("  (okunamadı)")
        }
        sb.toString().trimEnd()
    }

    suspend fun listRecentPackages(): List<String> {
        if (!isElevatedReady()) return emptyList()
        val res = runCommand("dumpsys activity recents 2>/dev/null | grep -E 'realActivity=|affinity=' | head -n 40")
        if (res.exitCode != 0 || res.stdout.isBlank()) return emptyList()
        val pkgRegex = Regex("(?:realActivity=|affinity=[^:]*:|A=\\d+:)([a-zA-Z0-9._]+)")
        return pkgRegex.findAll(res.stdout)
            .mapNotNull { it.groupValues.getOrNull(1) }
            .filter { it.contains('.') }
            .distinct()
            .take(15)
            .toList()
    }

    suspend fun forceStopPackage(packageName: String): ShellResult {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._]"), "")
        return runCommand("am force-stop $safePkg")
    }

    suspend fun moveTaskToFrontOrStop(packageName: String, stop: Boolean): ShellResult {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._]"), "")
        return if (stop) {
            runCommand("am force-stop $safePkg")
        } else {
            runCommand("monkey -p $safePkg -c android.intent.category.LAUNCHER 1")
        }
    }

    suspend fun setSystemRefreshRate(hz: Int): ShellResult {
        val clamped = hz.coerceIn(60, 144).toFloat()
        return runCommand(
            "settings put system peak_refresh_rate $clamped && settings put system min_refresh_rate $clamped"
        )
    }

    suspend fun setIconBlacklist(items: Set<String>): ShellResult {
        val value = items.filter { it.matches(Regex("[a-z_]+")) }.joinToString(",")
        return if (value.isBlank()) {
            runCommand("settings delete secure icon_blacklist")
        } else {
            runCommand("settings put secure icon_blacklist $value")
        }
    }

    suspend fun setAnimationScale(scale: Float): ShellResult {
        val s = scale.coerceIn(0f, 1.5f)
        return runCommand(
            "settings put global window_animation_scale $s && " +
                "settings put global transition_animation_scale $s && " +
                "settings put global animator_duration_scale $s"
        )
    }

    suspend fun setNavBarGestureHide(hide: Boolean): ShellResult =
        runCommand("settings put global force_fsg_nav_bar ${if (hide) 1 else 0}")

    suspend fun setDisplayDensity(dpi: Int?): ShellResult =
        if (dpi == null) runCommand("wm density reset")
        else runCommand("wm density ${dpi.coerceIn(220, 560)}")

    suspend fun restoreStockSystemUi(): ShellResult = runCommand(
        "settings delete secure icon_blacklist; " +
            "settings put global window_animation_scale 1.0; " +
            "settings put global transition_animation_scale 1.0; " +
            "settings put global animator_duration_scale 1.0; " +
            "settings put global force_fsg_nav_bar 0; " +
            "wm density reset"
    )

    suspend fun setDefaultHomeViaShell(componentName: String): ShellResult {
        val safe = componentName.replace(Regex("[^a-zA-Z0-9._/$]"), "")
        return runCommand("cmd package set-home-activity $safe")
    }

    suspend fun enableAndSelectIme(imeId: String): ShellResult {
        val safe = imeId.replace(Regex("[^a-zA-Z0-9._/$]"), "")
        return runCommand("ime enable $safe && ime set $safe")
    }

    suspend fun expandNotifications(): ShellResult = runCommand("cmd statusbar expand-notifications")
    suspend fun expandQuickSettings(): ShellResult = runCommand("cmd statusbar expand-settings")

    suspend fun readAdrenoGpuBusyPercent(): Float? {
        if (!isElevatedReady()) return null
        val res = runCommand("cat /sys/class/kgsl/kgsl-3d0/gpubusy 2>/dev/null || cat /sys/class/kgsl/kgsl-3d0/gpu_busy_percentage 2>/dev/null")
        if (res.exitCode != 0 || res.stdout.isBlank()) return null
        val parts = res.stdout.trim().split(Regex("\\s+"))
        return when {
            parts.size >= 2 -> {
                val busy = parts[0].toFloatOrNull() ?: return null
                val total = parts[1].toFloatOrNull() ?: return null
                if (total <= 0f) 0f else ((busy / total) * 100f).coerceIn(0f, 100f)
            }
            parts.size == 1 -> parts[0].replace("%", "").toFloatOrNull()?.coerceIn(0f, 100f)
            else -> null
        }
    }

    suspend fun readCpuTempC(): Float? {
        if (!isElevatedReady()) return null
        val res = runCommand(
            "cat /sys/class/thermal/thermal_zone0/temp 2>/dev/null || cat /sys/devices/virtual/thermal/thermal_zone0/temp 2>/dev/null"
        )
        if (res.exitCode != 0) return null
        val raw = res.stdout.trim().lines().firstOrNull()?.toFloatOrNull() ?: return null
        val c = if (raw > 200f) raw / 1000f else raw
        return if (c in 5f..125f) c else null
    }

    suspend fun readActiveNotifications(): List<NotificationItem> {
        if (!isElevatedReady()) return emptyList()
        val res = runCommand("dumpsys notification --noredact 2>/dev/null | head -n 450")
        if (res.exitCode != 0 || res.stdout.isBlank()) return emptyList()
        val items = mutableListOf<NotificationItem>()
        var currentPkg = ""
        var currentTitle = ""
        var currentText = ""
        var idx = 0
        fun flush() {
            if (currentPkg.isNotBlank() && (currentTitle.isNotBlank() || currentText.isNotBlank())) {
                items += NotificationItem(
                    id = "sys_${idx++}_$currentPkg",
                    appName = currentPkg.substringAfterLast('.'),
                    title = currentTitle.ifBlank { currentPkg.substringAfterLast('.') },
                    text = currentText.ifBlank { "Bildirim" },
                    timestampText = "Sistem",
                    isSystem = true
                )
            }
            currentTitle = ""
            currentText = ""
        }
        res.stdout.lineSequence().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.startsWith("NotificationRecord(")) {
                flush()
                currentPkg = Regex("pkg=([^\\s]+)").find(trimmed)?.groupValues?.getOrNull(1).orEmpty()
            } else if (trimmed.startsWith("android.title=")) {
                currentTitle = trimmed.substringAfter("android.title=").substringAfter("(", "").substringBeforeLast(")").ifBlank {
                    trimmed.substringAfter("android.title=").trim()
                }.take(80)
            } else if (trimmed.startsWith("android.text=")) {
                currentText = trimmed.substringAfter("android.text=").substringAfter("(", "").substringBeforeLast(")").ifBlank {
                    trimmed.substringAfter("android.text=").trim()
                }.take(140)
            }
        }
        flush()
        return items.take(20)
    }

    suspend fun powerAction(action: String): ShellResult = when (action) {
        "shutdown" -> runCommand("svc power shutdown")
        "restart" -> runCommand("svc power reboot")
        "lock" -> runCommand("input keyevent 223")
        else -> ShellResult(1, "", "Bilinmeyen güç eylemi", usedShizuku = false)
    }
}
