package com.example.data

import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader
import java.lang.reflect.Method

data class ShellExecutionResult(
    val stdout: String,
    val stderr: String,
    val exitCode: Int,
    val usedShizuku: Boolean
)

object ShizukuBridge {

    const val REQUEST_CODE_SHIZUKU = 4102

    fun isBinderAvailable(): Boolean = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    fun hasPermission(): Boolean = runCatching {
        isBinderAvailable() && Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    fun requestPermission(): Boolean = runCatching {
        if (isBinderAvailable() && !Shizuku.shouldShowRequestPermissionRationale()) {
            Shizuku.requestPermission(REQUEST_CODE_SHIZUKU)
            true
        } else if (isBinderAvailable()) {
            Shizuku.requestPermission(REQUEST_CODE_SHIZUKU)
            true
        } else {
            false
        }
    }.getOrDefault(false)

    suspend fun runCommand(command: String): ShellExecutionResult = withContext(Dispatchers.IO) {
        if (hasPermission()) {
            val shizukuRes = runViaShizuku(command)
            if (shizukuRes != null) return@withContext shizukuRes
        }
        runLocalShell(command)
    }

    private fun runViaShizuku(command: String): ShellExecutionResult? {
        return runCatching {
            val method: Method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true
            val process = method.invoke(null, arrayOf("sh", "-c", command), null, null) as Process
            val out = BufferedReader(InputStreamReader(process.inputStream)).readText()
            val err = BufferedReader(InputStreamReader(process.errorStream)).readText()
            val code = process.waitFor()
            ShellExecutionResult(out.trimEnd(), err.trimEnd(), code, usedShizuku = true)
        }.getOrNull()
    }

    private fun runLocalShell(command: String): ShellExecutionResult {
        return try {
            val process = ProcessBuilder("sh", "-c", command).start()
            val out = BufferedReader(InputStreamReader(process.inputStream)).readText()
            val err = BufferedReader(InputStreamReader(process.errorStream)).readText()
            val code = process.waitFor()
            ShellExecutionResult(out.trimEnd(), err.trimEnd(), code, usedShizuku = false)
        } catch (t: Throwable) {
            ShellExecutionResult("", t.message ?: "Komut çalıştırılamadı", -1, usedShizuku = false)
        }
    }

    suspend fun setClockHiddenInStatusBar(hide: Boolean): ShellExecutionResult {
        val cmd = if (hide) {
            "settings put secure icon_blacklist clock"
        } else {
            "settings delete secure icon_blacklist"
        }
        return runCommand(cmd)
    }

    suspend fun forceStopPackage(packageName: String): ShellExecutionResult =
        runCommand("am force-stop ${escapeShellArg(packageName)}")

    suspend fun launchFreeformViaShell(
        packageName: String,
        activityName: String,
        left: Int,
        top: Int,
        right: Int,
        bottom: Int
    ): ShellExecutionResult {
        val component = "${escapeShellArg(packageName)}/${escapeShellArg(activityName)}"
        // --windowingMode 5 = WINDOWING_MODE_FREEFORM
        val cmd = "am start --windowingMode 5 --bounds $left $top $right $bottom -n $component"
        return runCommand(cmd)
    }

    suspend fun readAdrenoGpuBusyPercent(): Float? {
        if (!hasPermission()) return null
        val res = runCommand("cat /sys/class/kgsl/kgsl-3d0/gpu_busy_percentage 2>/dev/null")
        if (res.exitCode != 0) return null
        val cleaned = res.stdout.trim().removeSuffix("%").trim()
        return cleaned.toFloatOrNull()?.coerceIn(0f, 100f)
    }

    suspend fun enableGlobalFreeformSupport(): ShellExecutionResult = runCommand(
        "settings put global enable_freeform_support 1 && " +
            "settings put global force_resizable_activities 1 && " +
            "settings put global enable_non_resizable_multi_window 1"
    )

    suspend fun isGlobalFreeformEnabled(): Boolean {
        if (!hasPermission()) return false
        val res = runCommand("settings get global enable_freeform_support")
        return res.exitCode == 0 && res.stdout.trim() == "1"
    }

    suspend fun setSystemRefreshRate(hz: Int): ShellExecutionResult {
        val safeHz = hz.coerceIn(60, 144)
        return runCommand(
            "settings put system peak_refresh_rate $safeHz.0 && " +
                "settings put system min_refresh_rate $safeHz.0 && " +
                "settings put system user_refresh_rate $safeHz"
        )
    }

    suspend fun setIconBlacklist(items: Set<String>): ShellExecutionResult {
        val cmd = if (items.isEmpty()) {
            "settings delete secure icon_blacklist"
        } else {
            val cleaned = items.map { escapeShellArg(it) }.filter { it.isNotBlank() }.joinToString(",")
            "settings put secure icon_blacklist $cleaned"
        }
        return runCommand(cmd)
    }

    suspend fun setAnimationScale(scale: Float): ShellExecutionResult {
        val s = String.format(java.util.Locale.US, "%.2f", scale.coerceIn(0f, 1.5f))
        return runCommand(
            "settings put global window_animation_scale $s && " +
                "settings put global transition_animation_scale $s && " +
                "settings put global animator_duration_scale $s"
        )
    }

    suspend fun setNavBarGestureHide(hide: Boolean): ShellExecutionResult {
        val v = if (hide) "1" else "0"
        return runCommand("settings put global force_fsg_nav_bar $v")
    }

    suspend fun setDisplayDensity(dpi: Int?): ShellExecutionResult {
        val cmd = if (dpi == null) "wm density reset" else "wm density ${dpi.coerceIn(200, 640)}"
        return runCommand(cmd)
    }

    suspend fun expandNotifications(): ShellExecutionResult =
        runCommand("cmd statusbar expand-notifications")

    suspend fun expandQuickSettings(): ShellExecutionResult =
        runCommand("cmd statusbar expand-settings")

    suspend fun setDefaultHomeViaShell(component: String): ShellExecutionResult =
        runCommand("cmd package set-home-activity ${escapeShellArg(component)}")

    suspend fun enableAndSelectIme(imeId: String): ShellExecutionResult {
        val safeId = escapeShellArg(imeId)
        return runCommand("ime enable $safeId && ime set $safeId")
    }

    suspend fun restoreStockSystemUi(): ShellExecutionResult = runCommand(
        "settings delete secure icon_blacklist && " +
            "settings put global window_animation_scale 1.0 && " +
            "settings put global transition_animation_scale 1.0 && " +
            "settings put global animator_duration_scale 1.0 && " +
            "settings put global force_fsg_nav_bar 0 && " +
            "wm density reset"
    )

    suspend fun readActiveNotifications(): List<com.example.model.NotificationItem> {
        if (!hasPermission()) return emptyList()
        val res = runCommand("dumpsys notification --noredact | head -n 450")
        if (res.exitCode != 0 || res.stdout.isBlank()) return emptyList()
        return parseDumpsysNotifications(res.stdout)
    }

    private fun parseDumpsysNotifications(raw: String): List<com.example.model.NotificationItem> {
        val items = mutableListOf<com.example.model.NotificationItem>()
        val blocks = raw.split("NotificationRecord(")
        val pkgRegex = Regex("pkg=([\\w.]+)")
        val titleRegex = Regex("android\\.title=String \\((.*?)\\)")
        val textRegex = Regex("android\\.text=String \\((.*?)\\)")
        val timeFmt = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        val nowText = timeFmt.format(java.util.Date())

        blocks.drop(1).take(30).forEachIndexed { idx, block ->
            val pkg = pkgRegex.find(block)?.groupValues?.getOrNull(1) ?: return@forEachIndexed
            val title = titleRegex.find(block)?.groupValues?.getOrNull(1).orEmpty().trim()
            val text = textRegex.find(block)?.groupValues?.getOrNull(1).orEmpty().trim()
            if (title.isBlank() && text.isBlank()) return@forEachIndexed
            val shortName = pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
            items += com.example.model.NotificationItem(
                id = "sys_${pkg}_$idx",
                appName = shortName,
                title = title.ifBlank { shortName },
                text = text,
                timestampText = nowText,
                isSystem = true
            )
        }
        return items.distinctBy { "${it.appName}|${it.title}|${it.text}" }
    }

    suspend fun powerAction(action: String): ShellExecutionResult {
        val cmd = when (action) {
            "shutdown" -> "reboot -p"
            "restart" -> "reboot"
            "lock" -> "input keyevent 26"
            else -> return ShellExecutionResult("", "Geçersiz güç eylemi", -1, false)
        }
        return runCommand(cmd)
    }

    private fun escapeShellArg(value: String): String =
        value.replace(Regex("[^a-zA-Z0-9._/\\-$,]"), "")
}
