package com.example.ui.windows

import android.os.Build
import android.os.Environment
import android.os.StatFs
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.model.SystemStatus
import com.example.model.SystemToolType
import com.example.model.TelemetrySnapshot
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun ComputerWindow(
    status: SystemStatus,
    telemetry: TelemetrySnapshot,
    onOpenTool: (SystemToolType) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val (usedGb, totalGb) = remember {
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes / (1024.0 * 1024.0 * 1024.0)
            val free = stat.availableBytes / (1024.0 * 1024.0 * 1024.0)
            (total - free).coerceAtLeast(0.0) to total.coerceAtLeast(1.0)
        }.getOrDefault(0.0 to 1.0)
    }
    val pct = (usedGb / totalGb).toFloat().coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(style.panelBg)
                .border(1.dp, style.borderActive.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Computer, null, tint = style.accentLight, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Bu Bilgisayar · ${Build.MANUFACTURER} ${Build.MODEL}", style = MaterialTheme.typography.titleMedium, color = style.textPrimary)
                Text("Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) · ${status.refreshRateHz} Hz", style = MaterialTheme.typography.labelSmall, color = style.textSecondary)
            }
        }

        // Storage drive card (Local Disk C:)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(style.panelBg.copy(alpha = 0.8f))
                .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp))
                .clickable { onOpenTool(SystemToolType.DOCUMENTS) }
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Storage, null, tint = style.accentLight, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Yerel Disk (C:) — Dahili Depolama", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(style.windowBg)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(pct)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(5.dp))
                        .background(if (pct > 0.85f) style.closeRed else style.accent)
                )
            }
            Text(
                text = String.format("%.1f GB boş / Toplam %.1f GB", (totalGb - usedGb).coerceAtLeast(0.0), totalGb),
                style = MaterialTheme.typography.labelSmall,
                color = style.textSecondary
            )
        }

        Text("Klasörler ve Sistem Araçları", style = MaterialTheme.typography.labelMedium, color = style.accentLight)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            QuickComputerCard(Icons.Filled.Folder, "Belgelerim", "Dosya Yöneticisi", Modifier.weight(1f)) { onOpenTool(SystemToolType.DOCUMENTS) }
            QuickComputerCard(Icons.Filled.Memory, "Görev Yöneticisi", "${telemetry.ramUsedMb}/${telemetry.ramTotalMb} MB", Modifier.weight(1f)) { onOpenTool(SystemToolType.TASK_MANAGER) }
            QuickComputerCard(Icons.Filled.Tune, "Sistem UI", "Shizuku & ADB", Modifier.weight(1f)) { onOpenTool(SystemToolType.SYSTEM_UI) }
        }
    }
}

@Composable
private fun QuickComputerCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val style = LocalPadDeskStyle.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(style.panelBg)
            .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, null, tint = style.accentLight, modifier = Modifier.size(26.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(title, style = MaterialTheme.typography.labelMedium, color = style.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = style.textMuted)
    }
}
