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
        value.replace(Regex("[^a-zA-Z0-9._/\\-$]"), "")
}
