package com.example.ui.windows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.AccentPreset
import com.example.model.ClockStylePreset
import com.example.model.IconPackStyle
import com.example.model.IconSizePreset
import com.example.model.PadDeskThemePreset
import com.example.model.PersonalizationSettings
import com.example.model.SortOrder
import com.example.ui.theme.LocalPadDeskStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PersonalizeWindow(
    settings: PersonalizationSettings,
    shizukuReady: Boolean,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onApplySystemClockBlacklist: (Boolean) -> Unit
) {
    val style = LocalPadDeskStyle.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Tema & Aero Glass (Buzlu Cam)", style = MaterialTheme.typography.titleMedium, color = style.accentLight)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PadDeskThemePreset.entries.forEach { preset ->
                val sel = settings.themePreset == preset
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (sel) style.accent else style.panelBg)
                        .border(1.dp, if (sel) style.accentLight else style.borderInactive, RoundedCornerShape(10.dp))
                        .clickable { onUpdateSettings { it.copy(themePreset = preset) } }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(preset.displayName, style = MaterialTheme.typography.labelMedium, color = if (sel) Color.White else style.textPrimary)
                    Text(preset.description, style = MaterialTheme.typography.labelSmall, color = if (sel) Color.White.copy(alpha = 0.85f) else style.textMuted)
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Buzlu Cam Efekti (Düşük RAM)", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
                Text("Ağır bulanıklık yerine hafif saydamlık ve parlak cam kenarı kullanır.", style = MaterialTheme.typography.labelSmall, color = style.textMuted)
            }
            Switch(checked = settings.glassEnabled, onCheckedChange = { onUpdateSettings { s -> s.copy(glassEnabled = it) } })
        }
        if (settings.glassEnabled) {
            Text("Cam Yoğunluğu (%${(settings.glassAlpha * 100).toInt()})", style = MaterialTheme.typography.labelSmall, color = style.textSecondary)
            Slider(
                value = settings.glassAlpha,
                valueRange = 0.64f..0.98f,
                onValueChange = { onUpdateSettings { s -> s.copy(glassAlpha = it) } }
            )
        }

        HorizontalDivider(color = style.borderInactive.copy(alpha = 0.5f))

        Text("Simge Paketi (Eylem Merkezi & Masaüstü Dahil)", style = MaterialTheme.typography.titleMedium, color = style.accentLight)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            IconPackStyle.entries.forEach { pack ->
                val sel = settings.iconPack == pack
                Text(
                    text = pack.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (sel) Color.White else style.textPrimary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) style.accent else style.panelBg)
                        .border(1.dp, if (sel) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
                        .clickable { onUpdateSettings { it.copy(iconPack = pack) } }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }

        Text("Vurgu Rengi", style = MaterialTheme.typography.labelMedium, color = style.textSecondary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AccentPreset.entries.forEach { acc ->
                val sel = settings.accent == acc
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(acc.colorHex))
                        .border(if (sel) 2.5.dp else 1.dp, style.textPrimary, CircleShape)
                        .clickable { onUpdateSettings { it.copy(accent = acc) } }
                )
            }
        }

        HorizontalDivider(color = style.borderInactive.copy(alpha = 0.5f))

        Text("Saat Modülü & Üst Saat Gizleme", style = MaterialTheme.typography.titleMedium, color = style.accentLight)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ClockStylePreset.entries.forEach { cs ->
                val sel = settings.clockStyle == cs
                Text(
                    text = cs.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (sel) Color.White else style.textPrimary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) style.accent else style.panelBg)
                        .border(1.dp, style.borderInactive, RoundedCornerShape(8.dp))
                        .clickable { onUpdateSettings { it.copy(clockStyle = cs) } }
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Masaüstü Saat Aracını Göster", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
            Switch(checked = settings.showDesktopClockWidget, onCheckedChange = { onUpdateSettings { s -> s.copy(showDesktopClockWidget = it) } })
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("PadDesk İçinde Üst Durum Çubuğunu Gizle", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
            Switch(checked = settings.hideTopStatusBar, onCheckedChange = { onUpdateSettings { s -> s.copy(hideTopStatusBar = it) } })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onApplySystemClockBlacklist(true) }) {
                Text(if (shizukuReady) "Sistem Üst Saatini Gizle" else "Sistem Saat Gizle (Shizuku)")
            }
            OutlinedButton(onClick = { onApplySystemClockBlacklist(false) }) {
                Text("Üst Saati Geri Getir")
            }
        }

        HorizontalDivider(color = style.borderInactive.copy(alpha = 0.5f))

        Text("Masaüstü Simge Düzeni", style = MaterialTheme.typography.titleMedium, color = style.accentLight)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconSizePreset.entries.forEach { sz ->
                val sel = settings.iconSize == sz
                OutlinedButton(onClick = { onUpdateSettings { it.copy(iconSize = sz) } }) {
                    Text(if (sel) "✓ ${sz.displayName}" else sz.displayName)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SortOrder.entries.forEach { order ->
                val sel = settings.sortOrder == order
                OutlinedButton(onClick = { onUpdateSettings { it.copy(sortOrder = order) } }) {
                    Text(if (sel) "✓ ${order.displayName}" else order.displayName)
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Simgeleri Otomatik Hizala (Kapalıysa serbest sürükle)", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
            Switch(checked = settings.autoAlignIcons, onCheckedChange = { onUpdateSettings { s -> s.copy(autoAlignIcons = it) } })
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Masaüstü Simge Etiketlerini Göster", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
            Switch(checked = settings.showDesktopLabels, onCheckedChange = { onUpdateSettings { s -> s.copy(showDesktopLabels = it) } })
        }
        Spacer(modifier = Modifier.height(6.dp))
    }
}
