package com.example.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.TrafficStats
import android.os.BatteryManager
import com.example.model.ProcessInfoItem
import com.example.model.TelemetrySnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class TelemetryMonitor(private val context: Context) {

    private var lastRxBytes: Long = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
    private var lastTxBytes: Long = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
    private var lastTimestampMs: Long = System.currentTimeMillis()
    private val ramHistory = ArrayDeque<Float>()
    private val netHistory = ArrayDeque<Float>()

    suspend fun sample(
        overheatThresholdC: Int = 42,
        measuredFps: Int = 0
    ): TelemetrySnapshot = withContext(Dispatchers.IO) {
        val elevated = ShellBackend.isElevatedReady()
        val am = context.getSystemService(ActivityManager::class.java)
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)

        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val ramPct = (usedMb.toFloat() / totalMb.toFloat()).coerceIn(0f, 1f)
        pushHistory(ramHistory, ramPct)

        val now = System.currentTimeMillis()
        val dtSec = ((now - lastTimestampMs).coerceAtLeast(200L)) / 1000f
        val curRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
        val curTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
        val rxKbps = ((curRx - lastRxBytes).coerceAtLeast(0L) / 1024f) / dtSec
        val txKbps = ((curTx - lastTxBytes).coerceAtLeast(0L) / 1024f) / dtSec
        lastRxBytes = curRx
        lastTxBytes = curTx
        lastTimestampMs = now
        val combinedNorm = ((rxKbps + txKbps) / 1024f).coerceIn(0f, 1f)
        pushHistory(netHistory, combinedNorm)

        val cpuFreqSummary = readCpuFrequencySummary()
        val cpuPercent = if (elevated) readCpuViaShell() else null
        val gpuPercent = if (elevated) ShellBackend.readAdrenoGpuBusyPercent() else null
        val gpuNote = when {
            gpuPercent != null -> "Adreno GPU (${ShellBackend.activeBackend().label})"
            elevated -> "kgsl-3d0 erişilemedi"
            else -> "Canlı GPU için Kablosuz ADB / Shizuku gerekli"
        }

        val batteryTempC = readBatteryTempC()
        val cpuTempC = if (elevated) ShellBackend.readCpuTempC() else null
        val peakTemp = maxOf(batteryTempC, cpuTempC ?: 0f)
        val overheatWarning = peakTemp >= overheatThresholdC.toFloat()

        val processes = readProcesses(am)

        TelemetrySnapshot(
            ramUsedMb = usedMb,
            ramTotalMb = totalMb,
            ramHistory = ramHistory.toList(),
            rxKbps = rxKbps,
            txKbps = txKbps,
            netHistory = netHistory.toList(),
            cpuPercent = cpuPercent,
            cpuFreqSummary = cpuFreqSummary,
            gpuPercent = gpuPercent,
            gpuStatusNote = gpuNote,
            batteryTempC = batteryTempC,
            cpuTempC = cpuTempC,
            fpsEstimate = measuredFps,
            overheatWarning = overheatWarning,
            processes = processes
        )
    }

    private fun readBatteryTempC(): Float = runCatching {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val tenths = intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0
        tenths / 10f
    }.getOrDefault(0f)

    private fun readCpuFrequencySummary(): String {
        val coreCount = Runtime.getRuntime().availableProcessors()
        val freqs = (0 until coreCount.coerceAtMost(8)).mapNotNull { idx ->
            runCatching {
                val f = File("/sys/devices/system/cpu/cpu$idx/cpufreq/scaling_cur_freq")
                if (f.canRead()) f.readText().trim().toLongOrNull()?.div(1000L) else null
            }.getOrNull()
        }
        return if (freqs.isNotEmpty()) {
            "$coreCount çekirdek · Ort. ${freqs.average().toInt()} MHz"
        } else {
            "$coreCount çekirdek (Frekans kısıtlı)"
        }
    }

    private suspend fun readCpuViaShell(): Float? {
        val res = ShellBackend.runCommand("top -n 1 -b 2>/dev/null | head -n 5")
        if (res.exitCode != 0) return null
        val match = Regex("(\\d+(?:\\.\\d+)?)%idle").find(res.stdout)
        val idle = match?.groupValues?.getOrNull(1)?.toFloatOrNull() ?: return null
        return (100f - idle).coerceIn(0f, 100f)
    }

    private fun readProcesses(am: ActivityManager?): List<ProcessInfoItem> {
        val pm = context.packageManager
        val list = mutableListOf<ProcessInfoItem>()
        val running = runCatching { am?.runningAppProcesses.orEmpty() }.getOrDefault(emptyList())
        running.forEach { proc ->
            val pkg = proc.pkgList?.firstOrNull() ?: proc.processName ?: return@forEach
            val label = runCatching {
                pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
            }.getOrDefault(proc.processName ?: pkg)
            val memMb = runCatching {
                val mi = am?.getProcessMemoryInfo(intArrayOf(proc.pid))
                ((mi?.firstOrNull()?.totalPss ?: 0) / 1024f)
            }.getOrDefault(0f)
            val imp = when (proc.importance) {
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND -> "Ön plan"
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_VISIBLE -> "Görünür"
                ActivityManager.RunningAppProcessInfo.IMPORTANCE_SERVICE -> "Servis"
                else -> "Arka plan"
            }
            list += ProcessInfoItem(
                packageName = pkg,
                label = label,
                pid = proc.pid,
                memoryMb = memMb,
                importanceLabel = imp
            )
        }
        return list
            .distinctBy { "${it.packageName}_${it.pid}" }
            .sortedByDescending { it.memoryMb }
    }

    suspend fun killApp(packageName: String): String {
        if (packageName == context.packageName) return "PadDesk kendisini sonlandıramaz."
        if (ShellBackend.isElevatedReady()) {
            val res = ShellBackend.forceStopPackage(packageName)
            if (res.exitCode == 0) return "$packageName zorla durduruldu (${res.backend.label})."
        }
        val am = context.getSystemService(ActivityManager::class.java)
        runCatching { am?.killBackgroundProcesses(packageName) }
        return "$packageName için arka plan sonlandırma istendi."
    }

    private fun pushHistory(queue: ArrayDeque<Float>, value: Float) {
        if (queue.size >= 30) queue.removeFirst()
        queue.addLast(value)
    }
}
