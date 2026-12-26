package com.example.data

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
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
        val cm = runCatching { context.getSystemService(ConnectivityManager::class.java) }.getOrNull()
        val wm = runCatching { context.applicationContext.getSystemService(WifiManager::class.java) }.getOrNull()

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
            networkType = readNetworkType(cm, wm),
            isWifiEnabled = readIsWifiEnabled(wm),
            wifiSsid = readWifiSsid(wm),
            ipAddress = readLocalIpAddress(cm),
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

        fun refreshNetwork(excluding: Network? = null) {
            val wifiOn = readIsWifiEnabled(wm)
            val netType = readNetworkType(cm, wm, excluding)
            val ip = readLocalIpAddress(cm, excluding)
            val ssid = if (netType == NetworkType.WIFI) readWifiSsid(wm) else ""
            updateAndEmit { prev ->
                prev.copy(
                    networkType = netType,
                    isWifiEnabled = wifiOn,
                    wifiSsid = ssid.ifBlank { if (netType == NetworkType.WIFI) prev.wifiSsid else "" },
                    ipAddress = ip.ifBlank { if (netType == NetworkType.OFFLINE) "" else prev.ipAddress }
                )
            }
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

        // Listen directly to Wi-Fi hardware state changes (ON/OFF/ENABLING/CONNECTING)
        val wifiReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                when (intent?.action) {
                    WifiManager.WIFI_STATE_CHANGED_ACTION -> {
                        val state = intent.getIntExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_UNKNOWN)
                        val enabled = state == WifiManager.WIFI_STATE_ENABLED
                        updateAndEmit { it.copy(isWifiEnabled = enabled) }
                        refreshNetwork()
                    }
                    WifiManager.NETWORK_STATE_CHANGED_ACTION -> {
                        refreshNetwork()
                    }
                }
            }
        }
        runCatching {
            val filter = IntentFilter().apply {
                addAction(WifiManager.WIFI_STATE_CHANGED_ACTION)
                addAction(WifiManager.NETWORK_STATE_CHANGED_ACTION)
            }
            ContextCompat.registerReceiver(
                context,
                wifiReceiver,
                filter,
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
        }

        // Track default internet network changes
        val defaultCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = refreshNetwork()
            override fun onLost(network: Network) {
                refreshNetwork(excluding = network)
                launch {
                    delay(200L)
                    refreshNetwork()
                }
            }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refreshNetwork()
            override fun onLinkPropertiesChanged(network: Network, linkProperties: LinkProperties) {
                val ipv4 = extractIpv4(linkProperties)
                if (ipv4.isNotBlank()) {
                    updateAndEmit { it.copy(ipAddress = ipv4, isWifiEnabled = readIsWifiEnabled(wm)) }
                } else {
                    refreshNetwork()
                }
            }
        }
        runCatching { cm?.registerDefaultNetworkCallback(defaultCallback) }

        // Dedicated Wi-Fi transport callback so local/non-validated Wi-Fi is detected immediately
        val wifiCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = refreshNetwork()
            override fun onLost(network: Network) {
                refreshNetwork(excluding = network)
                launch {
                    delay(200L)
                    refreshNetwork()
                }
            }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refreshNetwork()
            override fun onLinkPropertiesChanged(network: Network, linkProperties: LinkProperties) {
                val ipv4 = extractIpv4(linkProperties)
                if (ipv4.isNotBlank()) {
                    updateAndEmit {
                        it.copy(
                            networkType = NetworkType.WIFI,
                            isWifiEnabled = true,
                            ipAddress = ipv4,
                            wifiSsid = readWifiSsid(wm).ifBlank { it.wifiSsid }
                        )
                    }
                } else {
                    refreshNetwork()
                }
            }
        }
        runCatching {
            val wifiReq = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .build()
            cm?.registerNetworkCallback(wifiReq, wifiCallback)
        }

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
            runCatching { context.unregisterReceiver(wifiReceiver) }
            runCatching { cm?.unregisterNetworkCallback(defaultCallback) }
            runCatching { cm?.unregisterNetworkCallback(wifiCallback) }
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

    private fun readIsWifiEnabled(wm: WifiManager?): Boolean = runCatching {
        wm?.isWifiEnabled == true
    }.getOrDefault(false)

    @Suppress("DEPRECATION")
    private fun readWifiSsid(wm: WifiManager?): String = runCatching {
        val info = wm?.connectionInfo ?: return@runCatching ""
        val raw = info.ssid?.trim()?.removePrefix("\"")?.removeSuffix("\"").orEmpty()
        if (raw.isBlank() || raw.equals("<unknown ssid>", ignoreCase = true) || raw == "0x") "" else raw
    }.getOrDefault("")

    @Suppress("DEPRECATION")
    private fun readNetworkType(
        cm: ConnectivityManager?,
        wm: WifiManager?,
        excluding: Network? = null
    ): NetworkType = runCatching {
        if (cm == null) return@runCatching NetworkType.OFFLINE

        // Prefer active default network unless excluded
        val active = cm.activeNetwork?.takeIf { it != excluding }
        if (active != null) {
            val activeCaps = cm.getNetworkCapabilities(active)
            if (activeCaps != null) {
                val mapped = mapCapabilities(activeCaps)
                if (mapped == NetworkType.WIFI) return@runCatching NetworkType.WIFI
                if (mapped != NetworkType.OFFLINE && !hasConnectedWifiNetwork(cm, excluding)) {
                    return@runCatching mapped
                }
            }
        }

        // Scan all networks so local/unvalidated Wi-Fi is still detected immediately
        val all = cm.allNetworks.filter { it != excluding }
        var fallback = NetworkType.OFFLINE
        for (net in all) {
            val caps = cm.getNetworkCapabilities(net) ?: continue
            val mapped = mapCapabilities(caps)
            if (mapped == NetworkType.WIFI) return@runCatching NetworkType.WIFI
            if (fallback == NetworkType.OFFLINE && mapped != NetworkType.OFFLINE) {
                fallback = mapped
            }
        }
        if (fallback != NetworkType.OFFLINE) return@runCatching fallback
        NetworkType.OFFLINE
    }.getOrDefault(NetworkType.OFFLINE)

    @Suppress("DEPRECATION")
    private fun hasConnectedWifiNetwork(cm: ConnectivityManager, excluding: Network?): Boolean = runCatching {
        cm.allNetworks.any { net ->
            net != excluding && cm.getNetworkCapabilities(net)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }
    }.getOrDefault(false)

    private fun mapCapabilities(caps: NetworkCapabilities): NetworkType = when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
        caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> NetworkType.ETHERNET
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.CELLULAR
        else -> NetworkType.OFFLINE
    }

    @Suppress("DEPRECATION")
    private fun readLocalIpAddress(cm: ConnectivityManager?, excluding: Network? = null): String = runCatching {
        if (cm == null) return@runCatching ""
        // Prefer Wi-Fi IPv4 if connected
        for (net in cm.allNetworks) {
            if (net == excluding) continue
            val caps = cm.getNetworkCapabilities(net) ?: continue
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                val props = cm.getLinkProperties(net) ?: continue
                val ip = extractIpv4(props)
                if (ip.isNotBlank()) return@runCatching ip
            }
        }
        val active = cm.activeNetwork?.takeIf { it != excluding } ?: return@runCatching ""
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
