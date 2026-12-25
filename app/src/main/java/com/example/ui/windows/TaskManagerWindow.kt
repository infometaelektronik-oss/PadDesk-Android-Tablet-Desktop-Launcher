package com.example.ui.windows

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.TelemetrySnapshot
import com.example.ui.theme.LocalPadDeskStyle
import java.util.Locale

@Composable
fun TaskManagerWindow(
    telemetry: TelemetrySnapshot,
    onKillProcess: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Performans", "İşlemler (${telemetry.processes.size})").forEachIndexed { idx, label ->
                val sel = selectedTab == idx
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (sel) Color.White else style.textSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (sel) style.accent else style.panelBg)
                        .border(1.dp, if (sel) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
                        .clickable { selectedTab = idx }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedTab == 0) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val ramPct = ((telemetry.ramUsedMb.toFloat() / telemetry.ramTotalMb.coerceAtLeast(1L)) * 100f).toInt()
                MetricGraphCard(
                    title = "Bellek (RAM)",
                    headline = "${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB (%$ramPct)",
                    values = telemetry.ramHistory,
                    lineColor = style.accentLight
                )
                MetricGraphCard(
                    title = "Ağ Trafiği (Canlı)",
                    headline = String.format(Locale.getDefault(), "İndirme: %.1f KB/s · Yükleme: %.1f KB/s", telemetry.rxKbps, telemetry.txKbps),
                    values = telemetry.netHistory,
                    lineColor = style.neonGreen
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(style.panelBg)
                            .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text("İşlemci (CPU)", style = MaterialTheme.typography.labelMedium, color = style.accentLight)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = telemetry.cpuPercent?.let { "%${it.toInt()}" } ?: "Shizuku gerekli",
                            style = MaterialTheme.typography.titleLarge,
                            color = style.textPrimary
                        )
                        Text(telemetry.cpuFreqSummary, style = MaterialTheme.typography.labelSmall, color = style.textMuted)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(style.panelBg)
                            .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp))
                            .padding(12.dp)
                    ) {
                        Text("Adreno GPU", style = MaterialTheme.typography.labelMedium, color = style.neonGreen)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = telemetry.gpuPercent?.let { "%${it.toInt()}" } ?: "—",
                            style = MaterialTheme.typography.titleLarge,
                            color = style.textPrimary
                        )
                        Text(telemetry.gpuStatusNote, style = MaterialTheme.typography.labelSmall, color = style.textMuted)
                    }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(
                    items = telemetry.processes.distinctBy { "${it.packageName}_${it.pid}" },
                    key = { "${it.packageName}_${it.pid}" }
                ) { proc ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(proc.label, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${proc.packageName} · PID ${proc.pid} · ${proc.importanceLabel}", style = MaterialTheme.typography.labelSmall, color = style.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text(
                            text = String.format(Locale.getDefault(), "%.0f MB", proc.memoryMb),
                            style = MaterialTheme.typography.labelMedium,
                            color = style.accentLight,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        Button(
                            onClick = { onKillProcess(proc.packageName) },
                            colors = ButtonDefaults.buttonColors(containerColor = style.closeRed)
                        ) {
                            Text("Sonlandır", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    HorizontalDivider(color = style.borderInactive.copy(alpha = 0.35f))
                }
            }
        }
    }
}

@Composable
private fun MetricGraphCard(
    title: String,
    headline: String,
    values: List<Float>,
    lineColor: Color
) {
    val style = LocalPadDeskStyle.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(style.panelBg)
            .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp))
            .padding(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = style.textSecondary)
            Text(headline, style = MaterialTheme.typography.labelMedium, color = lineColor)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF070C12))
        ) {
            // Grid lines
            for (i in 1..3) {
                val y = size.height * (i / 4f)
                drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, y), Offset(size.width, y), 1f)
            }
            if (values.size >= 2) {
                val step = size.width / (values.size - 1).coerceAtLeast(1)
                val path = Path()
                values.forEachIndexed { idx, v ->
                    val x = idx * step
                    val y = size.height - (v.coerceIn(0f, 1f) * size.height)
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, lineColor, style = Stroke(width = 2.5f))
            }
        }
    }
}
