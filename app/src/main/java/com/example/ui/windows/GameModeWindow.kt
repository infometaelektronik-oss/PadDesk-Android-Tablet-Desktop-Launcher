package com.example.ui.windows

import android.content.Intent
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
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.ScreenLockLandscape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DesktopShortcut
import com.example.model.PersonalizationSettings
import com.example.model.ShortcutTarget
import com.example.model.SystemStatus
import com.example.model.TelemetrySnapshot
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun GameModeWindow(
    settings: PersonalizationSettings,
    status: SystemStatus,
    telemetry: TelemetrySnapshot,
    installedApps: List<DesktopShortcut>,
    shizukuReady: Boolean,
    onToggleGameMode: (Boolean) -> Unit,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onCleanRamNow: () -> Unit,
    onApplyRefreshRate: (Int) -> Unit,
    onLaunchGame: (DesktopShortcut) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val context = LocalContext.current
    val gm = settings.gameModeConfig
    val games = installedApps.filter { sc ->
        val txt = sc.label.lowercase()
        sc.target is ShortcutTarget.AndroidApp && (
            txt.contains("pubg") || txt.contains("delta") || txt.contains("game") || txt.contains("cod") || txt.contains("genshin")
            )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (settings.gameModeEnabled) style.neonGreen.copy(alpha = 0.16f) else style.panelBg)
                .border(1.5.dp, if (settings.gameModeEnabled) style.neonGreen else style.borderInactive, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.SportsEsports,
                contentDescription = "Oyun Modu",
                tint = if (settings.gameModeEnabled) style.neonGreen else style.accentLight,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (settings.gameModeEnabled) "Oyun Modu AKTİF" else "Oyun Modu KAPALI",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (settings.gameModeEnabled) style.neonGreen else style.textPrimary
                )
                Text(
                    text = "Mi Pad 6 · ${status.refreshRateHz} Hz · ${Build.MODEL}",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.textSecondary
                )
            }
            Switch(checked = settings.gameModeEnabled, onCheckedChange = onToggleGameMode)
        }

        // Live hardware metrics strip
        val ramFreeMb = (telemetry.ramTotalMb - telemetry.ramUsedMb).coerceAtLeast(0L)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GameMetricTile("Boş RAM", "$ramFreeMb MB", "${telemetry.ramUsedMb}/${telemetry.ramTotalMb}", style.accentLight, Modifier.weight(1f))
            GameMetricTile("Ekran Hz", "${status.refreshRateHz} Hz", "Hedef: ${gm.lockRefreshRateHz} Hz", style.neonGreen, Modifier.weight(1f))
            GameMetricTile(
                "Adreno GPU",
                telemetry.gpuPercent?.let { "%${it.toInt()}" } ?: if (shizukuReady) "Hazır" else "Shizuku",
                telemetry.gpuStatusNote,
                style.warningAmber,
                Modifier.weight(1f)
            )
        }

        // Quick actions
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onCleanRamNow,
                colors = ButtonDefaults.buttonColors(containerColor = style.accent),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Filled.CleaningServices, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("RAM Temizle")
            }
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Filled.NotificationsOff, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Rahatsız Etme")
            }
        }

        // Refresh rate lock selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(style.panelBg.copy(alpha = 0.78f))
                .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Speed, null, tint = style.accentLight, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Oyun Modu Yenileme Hızı Kilidi", style = MaterialTheme.typography.labelMedium, color = style.textPrimary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(60, 90, 120, 144).forEach { hz ->
                    val sel = gm.lockRefreshRateHz == hz
                    Text(
                        text = "$hz Hz",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (sel) Color.White else style.textSecondary,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) style.accent else style.windowBg)
                            .border(1.dp, if (sel) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
                            .clickable {
                                onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(lockRefreshRateHz = hz)) }
                                if (settings.gameModeEnabled) onApplyRefreshRate(hz)
                            }
                            .padding(vertical = 10.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Game mode behavior toggles
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(style.panelBg.copy(alpha = 0.78f))
                .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GameToggleRow("Oyun Modunda Cam Efektlerini Kapat", "En düşük GPU/RAM yükü ve maksimum akıcılık", gm.disableGlassEffects) { v ->
                onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(disableGlassEffects = v)) }
            }
            HorizontalDivider(color = style.borderInactive.copy(alpha = 0.4f))
            GameToggleRow("Açılışta Otomatik RAM Temizle", "Arka plan işlemlerini durdurup bellek boşaltır", gm.autoCleanRamOnEnable) { v ->
                onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(autoCleanRamOnEnable = v)) }
            }
            HorizontalDivider(color = style.borderInactive.copy(alpha = 0.4f))
            GameToggleRow("Yatay Ekran Yönünü Kilitle", "Oyun sırasında ekranın yanlışlıkla dönmesini önler", gm.lockLandscape) { v ->
                onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(lockLandscape = v)) }
            }
            HorizontalDivider(color = style.borderInactive.copy(alpha = 0.4f))
            GameToggleRow("Shizuku Hızlı Bilgi İpucu", "Oyun öncesi DND ve sıcaklık kontrolü uyarısı", gm.enableDndHint) { v ->
                onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(enableDndHint = v)) }
            }
        }

        // Quick game launcher list
        if (games.isNotEmpty()) {
            Text("Hızlı Oyun Başlatıcı", style = MaterialTheme.typography.titleMedium, color = style.accentLight)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                games.take(4).forEach { game ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(style.panelBg)
                            .border(1.dp, style.borderActive.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .clickable { onLaunchGame(game) }
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Memory, null, tint = style.neonGreen, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(game.label, style = MaterialTheme.typography.labelSmall, color = style.textPrimary, maxLines = 1)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun GameMetricTile(title: String, value: String, subtitle: String, tint: Color, modifier: Modifier = Modifier) {
    val style = LocalPadDeskStyle.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(style.panelBg)
            .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
            .padding(10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = style.textMuted)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = tint)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = style.textSecondary, maxLines = 1)
    }
}

@Composable
private fun GameToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = style.textMuted)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
