package com.example.ui.windows

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.model.ControlPanelCategory
import com.example.model.PersonalizationSettings
import com.example.model.ScreenRotationMode
import com.example.model.SystemStatus
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun ControlPanelWindow(
    initialCategory: ControlPanelCategory,
    settings: PersonalizationSettings,
    status: SystemStatus,
    shizukuReady: Boolean,
    gpuPercent: Float?,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onApplyRefreshRate: (Int) -> Unit,
    onSetWindowBrightness: (Float) -> Unit,
    onToggleSystemClock: (Boolean) -> Unit,
    onRunGpuShellCommand: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val context = LocalContext.current
    var category by remember(initialCategory) { mutableStateOf(initialCategory) }

    Row(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        // Left categories rail
        Column(
            modifier = Modifier
                .width(156.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(8.dp))
                .background(style.panelBg.copy(alpha = 0.72f))
                .padding(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ControlPanelCategory.entries.forEach { cat ->
                val selected = cat == category
                val icon = when (cat) {
                    ControlPanelCategory.DISPLAY -> Icons.Filled.DisplaySettings
                    ControlPanelCategory.NETWORK -> Icons.Filled.Wifi
                    ControlPanelCategory.SOUND -> Icons.Filled.VolumeUp
                    ControlPanelCategory.BATTERY -> Icons.Filled.BatteryChargingFull
                    ControlPanelCategory.ADRENO -> Icons.Filled.Memory
                    ControlPanelCategory.SYSTEM_UI -> Icons.Filled.DisplaySettings
                    ControlPanelCategory.APPS -> Icons.Filled.Apps
                    ControlPanelCategory.SYSTEM -> Icons.Filled.Settings
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) style.accent else Color.Transparent)
                        .clickable { category = cat }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, null, tint = if (selected) Color.White else style.accentLight, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = cat.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) Color.White else style.textPrimary,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right category details
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(category.title, style = MaterialTheme.typography.titleMedium, color = style.textPrimary)

            when (category) {
                ControlPanelCategory.DISPLAY -> DisplaySection(settings, status, onUpdateSettings, onApplyRefreshRate, onSetWindowBrightness, onToggleSystemClock, context)
                ControlPanelCategory.NETWORK -> NetworkSection(status, context)
                ControlPanelCategory.SOUND -> SoundSection(context)
                ControlPanelCategory.BATTERY -> BatterySection(settings, status, onUpdateSettings, context)
                ControlPanelCategory.ADRENO -> AdrenoGraphicsSection(settings, status, shizukuReady, gpuPercent, onUpdateSettings, onApplyRefreshRate, onRunGpuShellCommand)
                ControlPanelCategory.SYSTEM_UI -> {
                    Text("Üst durum çubuğu, simge kara listesi, gezinme çubuğu, DPI ve animasyon hızı için Sistem UI aracını kullanın.", style = MaterialTheme.typography.bodyMedium, color = style.textSecondary)
                    Button(onClick = { onRunGpuShellCommand("settings get global enable_freeform_support; settings get system peak_refresh_rate") }) {
                        Text("Sistem UI & Freeform Durumunu Kontrol Et")
                    }
                }
                ControlPanelCategory.APPS -> {
                    Text("Yüklü uygulamalar ve varsayılanlar için sistem ayarlarına geçiş:", style = MaterialTheme.typography.bodyMedium, color = style.textSecondary)
                    Button(onClick = { openSys(context, Settings.ACTION_APPLICATION_SETTINGS) }) { Text("Uygulama Yöneticisini Aç") }
                }
                ControlPanelCategory.SYSTEM -> SystemSection(context)
            }
        }
    }
}

@Composable
private fun DisplaySection(
    settings: PersonalizationSettings,
    status: SystemStatus,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onApplyRefreshRate: (Int) -> Unit,
    onSetWindowBrightness: (Float) -> Unit,
    onToggleSystemClock: (Boolean) -> Unit,
    context: Context
) {
    val style = LocalPadDeskStyle.current
    var brightness by remember { mutableFloatStateOf(0.75f) }
    Text("Pencere Parlaklığı (${(brightness * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium, color = style.textSecondary)
    Slider(value = brightness, onValueChange = { brightness = it; onSetWindowBrightness(it) })

    Text("Yenileme Hızı (Aktif: ${status.refreshRateHz} Hz)", style = MaterialTheme.typography.labelMedium, color = style.textSecondary)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(60, 90, 120, 144).forEach { hz ->
            val sel = settings.targetRefreshRateHz == hz
            OutlinedButton(onClick = {
                onUpdateSettings { it.copy(targetRefreshRateHz = hz) }
                onApplyRefreshRate(hz)
            }) {
                Text(if (sel) "✓ $hz Hz" else "$hz Hz")
            }
        }
    }

    Text("Ekran Yönü", style = MaterialTheme.typography.labelMedium, color = style.textSecondary)
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ScreenRotationMode.entries.forEach { rot ->
            val sel = settings.rotationMode == rot
            Text(
                text = rot.displayName,
                style = MaterialTheme.typography.labelSmall,
                color = if (sel) Color.White else style.textPrimary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (sel) style.accent else style.panelBg)
                    .border(1.dp, style.borderInactive, RoundedCornerShape(8.dp))
                    .clickable { onUpdateSettings { it.copy(rotationMode = rot) } }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Üst Durum Çubuğunu ve Saati Gizle", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
            Text("Saat zaten alttaki görev çubuğunda gösterilir.", style = MaterialTheme.typography.labelSmall, color = style.textMuted)
        }
        Switch(
            checked = settings.hideTopStatusBar,
            onCheckedChange = { checked ->
                onUpdateSettings { it.copy(hideTopStatusBar = checked) }
                onToggleSystemClock(checked)
            }
        )
    }

    OutlinedButton(onClick = { openSys(context, Settings.ACTION_DISPLAY_SETTINGS) }) {
        Text("Android Ekran Ayarlarını Aç")
    }
}

@Composable
private fun NetworkSection(status: SystemStatus, context: Context) {
    val style = LocalPadDeskStyle.current
    InfoCard("Bağlantı Türü", status.networkType.name)
    InfoCard("Yerel IP Adresi", status.ipAddress.ifBlank { "Bağlantı yok" })
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { openSys(context, Settings.ACTION_WIFI_SETTINGS) }) { Text("Wi-Fi Ayarları") }
        OutlinedButton(onClick = { openSys(context, Settings.ACTION_BLUETOOTH_SETTINGS) }) { Text("Bluetooth") }
        OutlinedButton(onClick = { openSys(context, Settings.ACTION_AIRPLANE_MODE_SETTINGS) }) { Text("Uçak Modu") }
    }
    Text("IP ve ağ durumu canlı olarak güncellenir.", style = MaterialTheme.typography.labelSmall, color = style.textMuted)
}

@Composable
private fun SoundSection(context: Context) {
    val style = LocalPadDeskStyle.current
    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    listOf(
        "Medya Sesi" to AudioManager.STREAM_MUSIC,
        "Bildirim Sesi" to AudioManager.STREAM_NOTIFICATION,
        "Alarm Sesi" to AudioManager.STREAM_ALARM
    ).forEach { (label, stream) ->
        val max = remember { audio.getStreamMaxVolume(stream).coerceAtLeast(1) }
        var level by remember { mutableFloatStateOf(audio.getStreamVolume(stream).toFloat() / max) }
        Text("$label (${(level * 100).toInt()}%)", style = MaterialTheme.typography.labelMedium, color = style.textSecondary)
        Slider(value = level, onValueChange = {
            level = it
            audio.setStreamVolume(stream, (it * max).toInt(), 0)
        })
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { audio.ringerMode = AudioManager.RINGER_MODE_NORMAL }) { Text("Normal") }
        OutlinedButton(onClick = { audio.ringerMode = AudioManager.RINGER_MODE_VIBRATE }) { Text("Titreşim") }
        OutlinedButton(onClick = { audio.ringerMode = AudioManager.RINGER_MODE_SILENT }) { Text("Sessiz") }
    }
}

@Composable
private fun BatterySection(
    settings: PersonalizationSettings,
    status: SystemStatus,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    context: Context
) {
    InfoCard("Pil Seviyesi", "%${status.batteryPercent} ${if (status.isCharging) "(Şarj oluyor)" else ""}")
    InfoCard("Pil Sıcaklığı", String.format("%.1f °C", status.batteryTempC))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Oyun & Performans Modu", style = MaterialTheme.typography.bodyMedium)
            Text("Cam efektlerini sadeleştirir ve en yüksek yenileme hızını hedefler.", style = MaterialTheme.typography.labelSmall)
        }
        Switch(
            checked = settings.gameModeEnabled,
            onCheckedChange = { onUpdateSettings { s -> s.copy(gameModeEnabled = it) } }
        )
    }
    OutlinedButton(onClick = { openSys(context, Settings.ACTION_BATTERY_SAVER_SETTINGS) }) {
        Text("Pil Ayarlarını Aç")
    }
}

@Composable
private fun AdrenoGraphicsSection(
    settings: PersonalizationSettings,
    status: SystemStatus,
    shizukuReady: Boolean,
    gpuPercent: Float?,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onApplyRefreshRate: (Int) -> Unit,
    onRunGpuShellCommand: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    InfoCard("GPU / Platform", "Qualcomm Adreno · ${Build.HARDWARE} (${Build.MODEL})")
    InfoCard("Canlı Yenileme Hızı", "${status.refreshRateHz} Hz (Hedef: ${settings.targetRefreshRateHz} Hz)")
    InfoCard(
        "GPU Yükü (kgsl-3d0)",
        when {
            gpuPercent != null -> "${gpuPercent.toInt()}%"
            shizukuReady -> "Okunamadı"
            else -> "Canlı okuma için Shizuku gerekli"
        }
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Oyun Modu (Düşük Gecikme + Düz Çizim)", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
        Switch(
            checked = settings.gameModeEnabled,
            onCheckedChange = { checked ->
                onUpdateSettings { it.copy(gameModeEnabled = checked, targetRefreshRateHz = if (checked) 144 else it.targetRefreshRateHz) }
                if (checked) onApplyRefreshRate(144)
            }
        )
    }

    Text("Hızlı Adreno Terminal Kontrolleri:", style = MaterialTheme.typography.labelMedium, color = style.accentLight)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { onRunGpuShellCommand("cat /sys/class/kgsl/kgsl-3d0/gpu_model /sys/class/kgsl/kgsl-3d0/gpuclk 2>/dev/null || echo 'Shizuku yetkisi gerekli'") }) {
            Text("GPU Frekansı")
        }
        OutlinedButton(onClick = { onRunGpuShellCommand("dumpsys SurfaceFlinger --latency | head -n 10") }) {
            Text("SurfaceFlinger")
        }
    }
}

@Composable
private fun SystemSection(context: Context) {
    InfoCard("Cihaz", "${Build.MANUFACTURER} ${Build.MODEL}")
    InfoCard("Android Sürümü", "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
    InfoCard("Donanım / ABI", Build.SUPPORTED_ABIS.joinToString(", "))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { openSys(context, Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS) }) {
            Text("Geliştirici Seçenekleri")
        }
        OutlinedButton(onClick = { openSys(context, Settings.ACTION_DEVICE_INFO_SETTINGS) }) {
            Text("Cihaz Hakkında")
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String) {
    val style = LocalPadDeskStyle.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(style.panelBg.copy(alpha = 0.72f))
            .border(1.dp, style.borderInactive, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = style.textMuted)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
    }
}

private fun openSys(context: Context, action: String) {
    runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}
