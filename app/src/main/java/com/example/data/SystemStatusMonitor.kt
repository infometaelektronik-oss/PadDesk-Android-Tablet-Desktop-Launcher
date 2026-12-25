package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.core.content.ContextCompat
import com.example.model.NetworkType
import com.example.model.SystemStatus
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import java.net.Inet4Address
import java.net.NetworkInterface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SystemStatusMonitor(private val context: Context) {

    private val fmt24 = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val fmt24Sec = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val fmt12 = SimpleDateFormat("hh:mm a", Locale.US)
    private val fmtDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    private val fmtDay = SimpleDateFormat("EEE", Locale.forLanguageTag("tr"))

    fun observeStatus(
        refreshRateHz: Int,
        supportedRates: List<Int>,
        needSeconds: Boolean
    ): Flow<SystemStatus> = callbackFlow {
        val nowDate = Date()
        var current = SystemStatus(
            time24 = fmt24.format(nowDate),
            time24Sec = fmt24Sec.format(nowDate),
            time12 = fmt12.format(nowDate),
            dateText = fmtDate.format(nowDate),
            dayShort = fmtDay.format(nowDate),
            batteryPercent = readBatteryPercent(),
            isCharging = readIsCharging(),
            batteryTempC = readBatteryTempC(),
            networkType = readNetworkType(),
            ipAddress = readLocalIpAddress(),
            refreshRateHz = refreshRateHz,
            supportedRefreshRates = supportedRates
        )
        trySend(current)

        val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent == null) return
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val tempRaw = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
                val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
                val percent = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else current.batteryPercent
                current = current.copy(
                    batteryPercent = percent,
                    isCharging = charging,
                    batteryTempC = tempRaw / 10f
                )
                trySend(current)
            }
        }
        ContextCompat.registerReceiver(
            context,
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )

        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                current = current.copy(
                    networkType = readNetworkType(),
                    ipAddress = readLocalIpAddress()
                )
                trySend(current)
            }

            override fun onLost(network: Network) {
                current = current.copy(
                    networkType = readNetworkType(),
                    ipAddress = readLocalIpAddress()
                )
                trySend(current)
            }

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                current = current.copy(
                    networkType = mapCapabilities(caps),
                    ipAddress = readLocalIpAddress()
                )
                trySend(current)
            }
        }
        runCatching { connectivityManager?.registerDefaultNetworkCallback(networkCallback) }

        val clockJob = launch {
            while (true) {
                val now = System.currentTimeMillis()
                val delayMs = if (needSeconds) {
                    (1_000L - (now % 1_000L)).coerceAtLeast(250L)
                } else {
                    (60_000L - (now % 60_000L)).coerceAtLeast(1_000L)
                }
                delay(delayMs)
                val date = Date()
                current = current.copy(
                    time24 = fmt24.format(date),
                    time24Sec = fmt24Sec.format(date),
                    time12 = fmt12.format(date),
                    dateText = fmtDate.format(date),
                    dayShort = fmtDay.format(date)
                )
                trySend(current)
            }
        }

        awaitClose {
            clockJob.cancel()
            runCatching { context.unregisterReceiver(batteryReceiver) }
            runCatching { connectivityManager?.unregisterNetworkCallback(networkCallback) }
        }
    }

    private fun readBatteryPercent(): Int {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = (intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100).coerceAtLeast(1)
        return if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
    }

    private fun readIsCharging(): Boolean {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        return status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
    }

    private fun readBatteryTempC(): Float {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        return (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
    }

    private fun readNetworkType(): NetworkType {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return NetworkType.OFFLINE
        val active = cm.activeNetwork ?: return NetworkType.OFFLINE
        val caps = cm.getNetworkCapabilities(active) ?: return NetworkType.OFFLINE
        return mapCapabilities(caps)
    }

    private fun mapCapabilities(caps: NetworkCapabilities): NetworkType = when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.CELLULAR
        else -> NetworkType.OFFLINE
    }

    private fun readLocalIpAddress(): String = runCatching {
        NetworkInterface.getNetworkInterfaces().toList()
            .flatMap { it.inetAddresses.toList() }
            .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
            ?.hostAddress
            .orEmpty()
    }.getOrDefault("")
}
