package com.example.ui.windows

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
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.PersonalizationSettings
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun SystemUiWindow(
    settings: PersonalizationSettings,
    shizukuReady: Boolean,
    isFreeformSystemEnabled: Boolean,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onRequestShizuku: () -> Unit,
    onApplyBlacklist: (Set<String>) -> Unit,
    onApplyAnimScale: (Float) -> Unit,
    onApplyNavBarHide: (Boolean) -> Unit,
    onApplyDpi: (Int?) -> Unit,
    onEnableGlobalFreeform: () -> Unit,
    onExpandNotifications: () -> Unit,
    onExpandQuickSettings: () -> Unit,
    onRestoreStockSystemUi: () -> Unit,
    onOpenTerminalGuide: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    val blacklistItems = listOf(
        "clock" to "Üst Saat",
        "battery" to "Pil Simgesi",
        "wifi" to "Wi-Fi",
        "bluetooth" to "Bluetooth",
        "volume" to "Ses / Titreşim",
        "alarm_clock" to "Alarm"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Shizuku / Wireless ADB banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (shizukuReady) style.neonGreen.copy(alpha = 0.14f) else style.warningAmber.copy(alpha = 0.14f))
                .border(1.dp, if (shizukuReady) style.neonGreen else style.warningAmber, RoundedCornerShape(12.dp))
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Shield, null, tint = if (shizukuReady) style.neonGreen else style.warningAmber, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (shizukuReady) "Kablosuz ADB / Shizuku Yetkisi Aktif" else "Kablosuz ADB veya Shizuku Gerekli",
                    style = MaterialTheme.typography.titleMedium,
                    color = style.textPrimary
                )
                Text(
                    text = if (shizukuReady) "Sistem UI, Freeform, 144 Hz ve Bildirim okuma kilidi açık." else "Kısıtlamaları kaldırmak için Kablosuz ADB bağlayın veya Shizuku iznini verin.",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.textSecondary
                )
            }
            if (!shizukuReady) {
                Button(onClick = onOpenTerminalGuide) { Text("Kablosuz ADB") }
            }
        }

        // Global Freeform unlock
        SysUiCard("Çoklu Pencere (Freeform) Kilidi") {
            Text(
                text = if (isFreeformSystemEnabled) "Durum: Etkin — Tüm uygulamalar pencere modunda açılabilir." else "Mi Pad 6 HyperOS'ta tüm uygulamaları pencere modunda açmak için etkinleştirin.",
                style = MaterialTheme.typography.labelSmall,
                color = if (isFreeformSystemEnabled) style.neonGreen else style.textSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onEnableGlobalFreeform) { Text("Tüm Uygulamalar İçin Freeform Aç") }
                OutlinedButton(onClick = onRequestShizuku) { Text("Shizuku İzni") }
            }
        }

        // Status bar icons blacklist
        SysUiCard("Üst Durum Çubuğu Simgeleri (Kara Liste)") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Üst durum çubuğunu PadDesk içinde gizle", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
                Switch(
                    checked = settings.hideTopStatusBar,
                    onCheckedChange = { onUpdateSettings { s -> s.copy(hideTopStatusBar = it) } }
                )
            }
            Text("Sistem genelinde gizlemek istediğiniz üst çubuk öğeleri:", style = MaterialTheme.typography.labelSmall, color = style.textMuted)
            blacklistItems.chunked(3).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    rowItems.forEach { (key, label) ->
                        val hidden = key in settings.iconBlacklist
                        Text(
                            text = if (hidden) "✕ $label" else label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hidden) Color.White else style.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (hidden) style.closeRed.copy(alpha = 0.85f) else style.windowBg)
                                .border(1.dp, if (hidden) style.closeRed else style.borderInactive, RoundedCornerShape(8.dp))
                                .clickable {
                                    val next = if (hidden) settings.iconBlacklist - key else settings.iconBlacklist + key
                                    onUpdateSettings { it.copy(iconBlacklist = next) }
                                    onApplyBlacklist(next)
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        // Animation scale + nav bar hide
        SysUiCard("Sistem Animasyon Hızı & Gezinme Çubuğu") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Speed, null, tint = style.accentLight, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Sistem Animasyon Ölçeği (${settings.animationScale}x)", style = MaterialTheme.typography.labelMedium, color = style.textSecondary)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(0f to "0x (Anlık)", 0.5f to "0.5x (Hızlı)", 1.0f to "1.0x (Normal)").forEach { (scale, label) ->
                    val sel = kotlin.math.abs(settings.animationScale - scale) < 0.05f
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sel) Color.White else style.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) style.accent else style.windowBg)
                            .border(1.dp, if (sel) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
                            .clickable {
                                onUpdateSettings { it.copy(animationScale = scale) }
                                onApplyAnimScale(scale)
                            }
                            .padding(vertical = 10.dp)
                    )
                }
            }
            HorizontalDivider(color = style.borderInactive.copy(alpha = 0.4f))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Alt Gezinme Çubuğunu Gizle (HyperOS Tam Ekran)", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
                    Text("Alt tuşlar yerine PadDesk görev çubuğunu tam genişlikte kullanın.", style = MaterialTheme.typography.labelSmall, color = style.textMuted)
                }
                Switch(
                    checked = settings.hideNavBarGestureMode,
                    onCheckedChange = { v ->
                        onUpdateSettings { it.copy(hideNavBarGestureMode = v) }
                        onApplyNavBarHide(v)
                    }
                )
            }
        }

        // DPI / density scaler
        SysUiCard("Ekran Ölçeği (DPI — Masaüstü Yoğunluğu)") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(null to "Varsayılan", 320 to "320 (Geniş)", 360 to "360 (PC)", 400 to "400 (Dengeli)").forEach { (dpi, label) ->
                    val sel = settings.customDpiOverride == dpi
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sel) Color.White else style.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) style.accent else style.windowBg)
                            .border(1.dp, if (sel) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
                            .clickable {
                                onUpdateSettings { it.copy(customDpiOverride = dpi) }
                                onApplyDpi(dpi)
                            }
                            .padding(vertical = 10.dp)
                    )
                }
            }
        }

        // Direct system shade actions & reset
        SysUiCard("Hızlı Sistem Paneli ve Güvenli Sıfırlama") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onExpandNotifications, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Notifications, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Bildirim Paneli")
                }
                OutlinedButton(onClick = onExpandQuickSettings, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Tune, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Hızlı Ayarlar")
                }
            }
            Button(
                onClick = onRestoreStockSystemUi,
                colors = ButtonDefaults.buttonColors(containerColor = style.closeRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.RestartAlt, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Tüm Sistem UI Ayarlarını Varsayılana Döndür")
            }
        }
    }
}

@Composable
private fun SysUiCard(title: String, content: @Composable () -> Unit) {
    val style = LocalPadDeskStyle.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(style.panelBg.copy(alpha = 0.82f))
            .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = style.accentLight)
        content()
    }
}
