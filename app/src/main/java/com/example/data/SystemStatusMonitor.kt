package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.LinkProperties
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SystemStatusMonitor(private val context: Context) {

    private val fmt24 = SimpleDateFormat("HH:mm", Locale.getDefault())
    private val fmt24Sec = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val fmt12 = SimpleDateFormat("hh:mm a", Locale.US)
    private val fmtDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
    private val fmtDay = SimpleDateFormat("EEE", Locale.forLanguageTag("tr"))

    private val stateLock = Any()

    private fun formatTimeFields(date: Date): Array<String> = synchronized(stateLock) {
        arrayOf(
            fmt24.format(date),
            fmt24Sec.format(date),
            fmt12.format(date),
            fmtDate.format(date),
            fmtDay.format(date)
        )
    }

    fun observeStatus(
        refreshRateHz: Int,
        supportedRates: List<Int>,
        needSeconds: Boolean
    ): Flow<SystemStatus> = callbackFlow {
        val t0 = formatTimeFields(Date())
        var current = SystemStatus(
            time24 = t0[0],
            time24Sec = t0[1],
            time12 = t0[2],
            dateText = t0[3],
            dayShort = t0[4],
            batteryPercent = readBatteryPercent(),
            isCharging = readIsCharging(),
            batteryTempC = readBatteryTempC(),
            networkType = readNetworkType(),
            ipAddress = readLocalIpAddress(),
            refreshRateHz = refreshRateHz,
            supportedRefreshRates = supportedRates
        )
        fun updateAndEmit(transform: (SystemStatus) -> SystemStatus) {
            val next = synchronized(stateLock) {
                current = transform(current)
                current
            }
            trySend(next)
        }
        trySend(current)

        val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                if (intent == null) return
                runCatching {
                    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).coerceAtLeast(1)
                    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                    val tempRaw = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0)
                    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
                    updateAndEmit { prev ->
                        val percent = if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else prev.batteryPercent
                        prev.copy(
                            batteryPercent = percent,
                            isCharging = charging,
                            batteryTempC = tempRaw / 10f
                        )
                    }
                }
            }
        }
        runCatching {
            ContextCompat.registerReceiver(
                context,
                batteryReceiver,
                IntentFilter(Intent.ACTION_BATTERY_CHANGED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }

        val connectivityManager = runCatching {
            context.getSystemService(ConnectivityManager::class.java)
        }.getOrNull()
        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                updateAndEmit {
                    it.copy(networkType = readNetworkType(), ipAddress = readLocalIpAddress())
                }
            }

            override fun onLost(network: Network) {
                updateAndEmit {
                    it.copy(networkType = readNetworkType(), ipAddress = readLocalIpAddress())
                }
            }

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                updateAndEmit {
                    it.copy(networkType = mapCapabilities(caps), ipAddress = readLocalIpAddress())
                }
            }

            override fun onLinkPropertiesChanged(network: Network, linkProperties: LinkProperties) {
                updateAndEmit {
                    it.copy(ipAddress = extractIpv4(linkProperties))
                }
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
                val t = formatTimeFields(Date())
                updateAndEmit {
                    it.copy(
                        time24 = t[0],
                        time24Sec = t[1],
                        time12 = t[2],
                        dateText = t[3],
                        dayShort = t[4]
                    )
                }
            }
        }

        awaitClose {
            clockJob.cancel()
            runCatching { context.unregisterReceiver(batteryReceiver) }
            runCatching { connectivityManager?.unregisterNetworkCallback(networkCallback) }
        }
    }

    private fun readBatteryPercent(): Int = runCatching {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = (intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100).coerceAtLeast(1)
        if (level >= 0) ((level * 100f) / scale).toInt().coerceIn(0, 100) else 100
    }.getOrDefault(100)

    private fun readIsCharging(): Boolean = runCatching {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
    }.getOrDefault(false)

    private fun readBatteryTempC(): Float = runCatching {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        (intent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
    }.getOrDefault(0f)

    private fun readNetworkType(): NetworkType = runCatching {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return@runCatching NetworkType.OFFLINE
        val active = cm.activeNetwork ?: return@runCatching NetworkType.OFFLINE
        val caps = cm.getNetworkCapabilities(active) ?: return@runCatching NetworkType.OFFLINE
        mapCapabilities(caps)
    }.getOrDefault(NetworkType.OFFLINE)

    private fun mapCapabilities(caps: NetworkCapabilities): NetworkType = when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.CELLULAR
        else -> NetworkType.OFFLINE
    }

    private fun readLocalIpAddress(): String = runCatching {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return@runCatching ""
        val active = cm.activeNetwork ?: return@runCatching ""
        val props = cm.getLinkProperties(active) ?: return@runCatching ""
        extractIpv4(props)
    }.getOrDefault("")

    private fun extractIpv4(linkProperties: LinkProperties): String = runCatching {
        linkProperties.linkAddresses
            .mapNotNull { it.address }
            .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
            ?.hostAddress
            .orEmpty()
    }.getOrDefault("")
}
