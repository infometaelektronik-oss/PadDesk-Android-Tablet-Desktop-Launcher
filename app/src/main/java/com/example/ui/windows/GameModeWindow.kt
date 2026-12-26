package com.example.ui.windows

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DesktopRules
import com.example.data.GameOverlayController
import com.example.model.DesktopShortcut
import com.example.model.GameProfile
import com.example.model.PersonalizationSettings
import com.example.model.ShortcutTarget
import com.example.model.SystemStatus
import com.example.model.TelemetrySnapshot
import com.example.ui.theme.LocalPadDeskStyle
import java.util.Locale

@Composable
fun GameModeWindow(
    settings: PersonalizationSettings,
    status: SystemStatus,
    telemetry: TelemetrySnapshot,
    installedApps: List<DesktopShortcut>,
    elevatedReady: Boolean,
    onToggleGameMode: (Boolean) -> Unit,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onCleanRamNow: () -> Unit,
    onApplyRefreshRate: (Int) -> Unit,
    onLaunchGame: (DesktopShortcut) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val context = LocalContext.current
    val gm = settings.gameModeConfig
    val games = remember(installedApps) { installedApps.filter { DesktopRules.matchesGamesFolder(it) } }
    var selectedGamePkg by remember { mutableStateOf<String?>(null) }

    val peakTemp = maxOf(telemetry.batteryTempC, telemetry.cpuTempC ?: 0f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Overheat warning banner
        if (telemetry.overheatWarning) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(style.closeRed.copy(alpha = 0.22f))
                    .border(1.dp, style.closeRed, RoundedCornerShape(10.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Warning, null, tint = style.closeRed)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = String.format(Locale.getDefault(), "Aşırı ısınma uyarısı! %.1f°C (Eşik: %d°C). Parlaklığı veya Hz hızını düşürün.", peakTemp, gm.overheatThresholdC),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )
            }
        }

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
                    text = "Mi Pad 6 · ${status.refreshRateHz} Hz · ${Build.MODEL} · ${if (elevatedReady) "ADB/Shizuku Aktif" else "Temel Mod"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.textSecondary
                )
            }
            Switch(checked = settings.gameModeEnabled, onCheckedChange = onToggleGameMode)
        }

        // Live telemetry cards: FPS, Temperature, CPU, GPU, RAM
        val ramFreeMb = (telemetry.ramTotalMb - telemetry.ramUsedMb).coerceAtLeast(0L)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GameMetricTile("FPS", if (telemetry.fpsEstimate > 0) "${telemetry.fpsEstimate}" else "${status.refreshRateHz}", "Anlık kare hızı", style.neonGreen, Modifier.weight(1f))
            GameMetricTile(
                "Sıcaklık",
                String.format(Locale.getDefault(), "%.1f°C", peakTemp),
                telemetry.cpuTempC?.let { "CPU %.1f° · Pil %.1f°".format(it, telemetry.batteryTempC) } ?: "Pil sıcaklığı",
                if (telemetry.overheatWarning) style.closeRed else style.warningAmber,
                Modifier.weight(1f)
            )
            GameMetricTile(
                "CPU / GPU",
                "${telemetry.cpuPercent?.toInt()?.let { "%$it" } ?: "—"} / ${telemetry.gpuPercent?.toInt()?.let { "%$it" } ?: "—"}",
                telemetry.gpuStatusNote,
                style.accentLight,
                Modifier.weight(1f)
            )
            GameMetricTile("Boş RAM", "$ramFreeMb MB", "${telemetry.ramUsedMb}/${telemetry.ramTotalMb}", style.accentLight, Modifier.weight(1f))
        }

        // Actions: RAM clean + DND + Floating Overlay Grant
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onCleanRamNow,
                colors = ButtonDefaults.buttonColors(containerColor = style.accent),
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Icon(Icons.Filled.CleaningServices, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("RAM Temizle", maxLines = 1)
            }
            OutlinedButton(
                onClick = {
                    runCatching {
                        context.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }
                },
                modifier = Modifier.weight(1f).height(46.dp)
            ) {
                Icon(Icons.Filled.NotificationsOff, null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Rahatsız Etme", maxLines = 1)
            }
        }

        // Refresh rate lock + Overlay + Overheat threshold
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
                            .height(38.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) style.accent else style.windowBg)
                            .border(1.dp, if (sel) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
                            .clickable {
                                onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(lockRefreshRateHz = hz)) }
                                if (settings.gameModeEnabled) onApplyRefreshRate(hz)
                            }
                            .padding(vertical = 9.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            HorizontalDivider(color = style.borderInactive.copy(alpha = 0.4f))
            GameToggleRow(
                "Oyun İçi FPS & Sıcaklık Katmanı",
                if (GameOverlayController.canDraw(context)) "Ekranın sağ üstünde küçük FPS ve °C göstergesi" else "Önce 'Üstte göster' izni gerektirir",
                gm.showInGameOverlay
            ) { v ->
                if (v && !GameOverlayController.canDraw(context)) {
                    GameOverlayController.openPermissionSettings(context)
                }
                onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(showInGameOverlay = v)) }
            }
            GameToggleRow("Cam Efektlerini Kapat", "En düşük GPU/RAM yükü", gm.disableGlassEffects) { v ->
                onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(disableGlassEffects = v)) }
            }
            GameToggleRow("Oyun Açılışında RAM Temizle", "Gereksiz arka plan uygulamalarını kapatır", gm.autoCleanRamOnEnable) { v ->
                onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(autoCleanRamOnEnable = v)) }
            }
            GameToggleRow("Yatay Yönü Kilitle", "Oyun sırasında dönmeyi önler", gm.lockLandscape) { v ->
                onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(lockLandscape = v)) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Thermostat, null, tint = style.warningAmber, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Aşırı Isınma Eşiği: ${gm.overheatThresholdC}°C", style = MaterialTheme.typography.labelSmall, color = style.textSecondary)
            }
            Slider(
                value = gm.overheatThresholdC.toFloat(),
                onValueChange = { v -> onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(overheatThresholdC = v.toInt())) } },
                valueRange = 36f..52f
            )
        }

        // Game library with per-game profile cards
        Text("Oyun Kütüphanesi & Özel Profiller (${games.size})", style = MaterialTheme.typography.titleSmall, color = style.accentLight)
        if (games.isEmpty()) {
            Text("Cihazda tanımlanan oyun bulunamadı.", style = MaterialTheme.typography.bodySmall, color = style.textMuted)
        } else {
            games.chunked(2).forEach { rowGames ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    rowGames.forEach { game ->
                        val pkg = (game.target as ShortcutTarget.AndroidApp).packageName
                        val profile = gm.gameProfiles[pkg] ?: GameProfile()
                        val expanded = selectedGamePkg == pkg
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(style.panelBg)
                                .border(1.dp, if (expanded) style.neonGreen else style.borderInactive, RoundedCornerShape(10.dp))
                                .clickable { selectedGamePkg = if (expanded) null else pkg }
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                game.appIcon?.let {
                                    Image(it, game.label, modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)))
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(game.label, style = MaterialTheme.typography.labelMedium, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${profile.refreshRateHz} Hz · ${(profile.brightnessFraction * 100).toInt()}% · DND:${if (profile.enableDnd) "Açık" else "Kapalı"}", style = MaterialTheme.typography.labelSmall, color = style.textMuted, maxLines = 1)
                                }
                                Button(onClick = { onLaunchGame(game) }, modifier = Modifier.height(34.dp)) {
                                    Text("Oyna", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (expanded) {
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    listOf(60, 90, 120, 144).forEach { hz ->
                                        Text(
                                            text = "$hz",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (profile.refreshRateHz == hz) Color.White else style.textSecondary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (profile.refreshRateHz == hz) style.accent else style.windowBg)
                                                .clickable {
                                                    val next = gm.gameProfiles + (pkg to profile.copy(refreshRateHz = hz))
                                                    onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(gameProfiles = next)) }
                                                }
                                                .padding(vertical = 4.dp)
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("DND", style = MaterialTheme.typography.labelSmall, color = style.textSecondary)
                                    Switch(
                                        checked = profile.enableDnd,
                                        onCheckedChange = { d ->
                                            val next = gm.gameProfiles + (pkg to profile.copy(enableDnd = d))
                                            onUpdateSettings { it.copy(gameModeConfig = it.gameModeConfig.copy(gameProfiles = next)) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                    if (rowGames.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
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
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = tint, maxLines = 1)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = style.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun GameToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodySmall, color = style.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = style.textMuted)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
