package com.example.ui.windows

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdbConnectionState
import com.example.model.TerminalLine
import com.example.model.TerminalMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun TerminalWindow(
    mode: TerminalMode,
    lines: List<TerminalLine>,
    history: List<String>,
    isRunning: Boolean,
    shizukuAvailable: Boolean,
    shizukuPermissionGranted: Boolean,
    adbState: AdbConnectionState = AdbConnectionState(),
    adbHost: String = "127.0.0.1",
    adbConnectPort: Int = 5555,
    termuxInstalled: Boolean,
    onSelectMode: (TerminalMode) -> Unit,
    onRunCommand: (String) -> Unit,
    onClear: () -> Unit,
    onRequestShizuku: () -> Unit,
    onAdbPair: (String, Int, String) -> Unit = { _, _, _ -> },
    onAdbConnect: (String, Int) -> Unit = { _, _ -> },
    onAdbDisconnect: () -> Unit = {},
    onRescanAdb: () -> Unit = {},
    onDiagnoseFreeform: () -> Unit = {},
    onRefreshStatus: () -> Unit,
    onToast: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val clipboard = LocalClipboardManager.current
    var command by remember { mutableStateOf("") }
    var historyIndex by remember { mutableStateOf(-1) }
    val listState = rememberLazyListState()

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) listState.animateScrollToItem(lines.lastIndex)
    }

    Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        // Mode tabs: Android Shell | Termux (Gömülü) | Kablosuz ADB
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TerminalMode.entries.forEach { m ->
                val sel = m == mode
                Text(
                    text = m.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (sel) Color.White else style.textSecondary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (sel) style.accent else style.panelBg)
                        .border(1.dp, if (sel) style.accentLight else style.borderInactive, RoundedCornerShape(6.dp))
                        .clickable { onSelectMode(m) }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = {
                val allText = lines.joinToString("\n") { it.text }
                clipboard.setText(AnnotatedString(allText))
                onToast("Terminal çıktısı kopyalandı.")
            }) {
                Icon(Icons.Filled.ContentCopy, "Çıktıyı kopyala", tint = style.textSecondary)
            }
            IconButton(onClick = onClear) {
                Icon(Icons.Filled.DeleteSweep, "Temizle", tint = style.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (mode == TerminalMode.GUIDE) {
            WirelessAdbSetupPane(
                shizukuAvailable = shizukuAvailable,
                shizukuPermissionGranted = shizukuPermissionGranted,
                adbState = adbState,
                initialHost = adbHost,
                initialConnectPort = adbConnectPort,
                termuxInstalled = termuxInstalled,
                onRequestShizuku = onRequestShizuku,
                onAdbPair = onAdbPair,
                onAdbConnect = onAdbConnect,
                onAdbDisconnect = onAdbDisconnect,
                onRescanAdb = onRescanAdb,
                onDiagnoseFreeform = onDiagnoseFreeform,
                onRefreshStatus = onRefreshStatus,
                onCopy = {
                    clipboard.setText(AnnotatedString(it))
                    onToast("Komut kopyalandı.")
                }
            )
            return@Column
        }

        // Terminal output console
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF070C12))
                .border(1.dp, style.borderInactive, RoundedCornerShape(8.dp))
                .padding(10.dp)
        ) {
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                items(lines, key = { it.id }) { line ->
                    val color = when (line.kind) {
                        TerminalLine.Kind.COMMAND -> style.neonGreen
                        TerminalLine.Kind.ERROR -> style.closeRed
                        TerminalLine.Kind.SYSTEM -> style.accentLight
                        TerminalLine.Kind.OUTPUT -> Color(0xFFE6EEF8)
                    }
                    Text(
                        text = line.text,
                        style = TextStyle(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = color
                        ),
                        modifier = Modifier.padding(vertical = 1.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (history.isNotEmpty()) {
                Text(
                    text = "↑",
                    style = MaterialTheme.typography.titleMedium,
                    color = style.accentLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(style.panelBg)
                        .clickable {
                            historyIndex = if (historyIndex <= 0) history.lastIndex else historyIndex - 1
                            command = history[historyIndex]
                        }
                        .padding(horizontal = 10.dp, vertical = 10.dp)
                )
            }
            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                singleLine = true,
                textStyle = TextStyle(fontFamily = JetBrainsMonoFontFamily, fontSize = 13.sp, color = style.textPrimary),
                placeholder = {
                    Text(
                        text = when {
                            mode == TerminalMode.TERMUX -> "termux$ (gömülü çalışır) komut…"
                            adbState.isConnected -> "adb# komut yazın…"
                            else -> "shell$ komut yazın…"
                        },
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp
                    )
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (command.isNotBlank()) {
                        onRunCommand(command)
                        command = ""
                        historyIndex = -1
                    }
                }),
                modifier = Modifier.weight(1f)
            )
            IconButton(
                enabled = !isRunning && command.isNotBlank(),
                onClick = {
                    onRunCommand(command)
                    command = ""
                    historyIndex = -1
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, "Çalıştır", tint = style.neonGreen)
            }
        }
    }
}

@Composable
private fun WirelessAdbSetupPane(
    shizukuAvailable: Boolean,
    shizukuPermissionGranted: Boolean,
    adbState: AdbConnectionState,
    initialHost: String,
    initialConnectPort: Int,
    termuxInstalled: Boolean,
    onRequestShizuku: () -> Unit,
    onAdbPair: (String, Int, String) -> Unit,
    onAdbConnect: (String, Int) -> Unit,
    onAdbDisconnect: () -> Unit,
    onRescanAdb: () -> Unit,
    onDiagnoseFreeform: () -> Unit,
    onRefreshStatus: () -> Unit,
    onCopy: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    var host by remember(initialHost) { mutableStateOf(initialHost) }
    var pairingPortText by remember { mutableStateOf("") }
    var pairingCode by remember { mutableStateOf("") }
    var connectPortText by remember(initialConnectPort) { mutableStateOf(initialConnectPort.toString()) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Dahili Kablosuz ADB İstemcisi (PadDesk)", style = MaterialTheme.typography.titleMedium, color = style.textPrimary)

        val discoveredLine = buildString {
            if (adbState.discoveredHost != null && adbState.discoveredConnectPort != null) {
                append("\nBulunan Bağlantı Portu: ${adbState.discoveredHost}:${adbState.discoveredConnectPort}")
            }
            if (adbState.discoveredHost != null && adbState.discoveredPairingPort != null) {
                append("\nBulunan Eşleştirme Portu: ${adbState.discoveredHost}:${adbState.discoveredPairingPort}")
            }
        }
        GuideBox(
            title = "Canlı Durum",
            body = "Kablosuz ADB: ${adbState.statusText}\n" +
                "RSA Parmak İzi: ${adbState.keyFingerprint.ifBlank { "—" }}\n" +
                "Shizuku (Yedek): ${if (shizukuPermissionGranted) "Yetkili" else if (shizukuAvailable) "Çalışıyor" else "Kapalı"}\n" +
                "Gömülü Termux: ${if (termuxInstalled) "Yüklü (com.termux)" else "Yüklü değil"}" +
                discoveredLine
        )

        if (adbState.discoveredHost != null && adbState.discoveredConnectPort != null) {
            OutlinedButton(
                onClick = {
                    host = adbState.discoveredHost
                    connectPortText = adbState.discoveredConnectPort.toString()
                    onAdbConnect(adbState.discoveredHost, adbState.discoveredConnectPort)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Bulunan Porta Bağlan (${adbState.discoveredHost}:${adbState.discoveredConnectPort})")
            }
        }

        adbState.lastError?.let { err ->
            Text(err, style = MaterialTheme.typography.labelSmall, color = style.warningAmber)
        }

        // Direct in-app host / connect port / pairing port / code inputs
        GuideBox(title = "1. Bağlantı & Eşleştirme Bilgileri", body = "Sistem eşleştirme penceresi olmadan doğrudan buradan girin:")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = host,
                onValueChange = { host = it },
                label = { Text("IP / Host") },
                singleLine = true,
                modifier = Modifier.weight(1.4f)
            )
            OutlinedTextField(
                value = connectPortText,
                onValueChange = { connectPortText = it.filter { c -> c.isDigit() } },
                label = { Text("Bağlantı Port") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = pairingPortText,
                onValueChange = { pairingPortText = it.filter { c -> c.isDigit() } },
                label = { Text("Eşleştirme Port") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = pairingCode,
                onValueChange = { pairingCode = it.filter { c -> c.isDigit() }.take(6) },
                label = { Text("6 Haneli Kod") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { onAdbConnect(host, connectPortText.toIntOrNull() ?: 5555) },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (adbState.isConnected) "Yeniden Bağlan" else "Bağlan")
            }
            OutlinedButton(
                onClick = { onAdbPair(host, pairingPortText.toIntOrNull() ?: 0, pairingCode) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Eşleştir")
            }
            if (adbState.isConnected) {
                OutlinedButton(onClick = onAdbDisconnect) { Text("Kes") }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onRescanAdb,
                modifier = Modifier.weight(1f).testTag("adb_rescan_button")
            ) {
                Text("Ağ / Port Tara")
            }
            OutlinedButton(
                onClick = onDiagnoseFreeform,
                modifier = Modifier.weight(1f).testTag("adb_diagnose_freeform_button")
            ) {
                Text("Pencere Modu Teşhisi")
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onRequestShizuku) { Text("Shizuku Yedek İzni") }
            OutlinedButton(onClick = onRefreshStatus) { Text("Yenile") }
        }

        GuideBox(
            title = "2. Gömülü Termux Kurulumu",
            body = "Termux komutlarının ayrı açılmadan bu pencere içinde çalışması için bir kez çalıştırın:"
        )
        val termuxSetupCmd = "mkdir -p ~/.termux && echo 'allow-external-apps=true' >> ~/.termux/termux.properties && termux-reload-settings"
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF070C12))
                .border(1.dp, style.borderInactive, RoundedCornerShape(8.dp))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(termuxSetupCmd, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, color = style.neonGreen, modifier = Modifier.weight(1f))
            IconButton(onClick = { onCopy(termuxSetupCmd) }) {
                Icon(Icons.Filled.ContentCopy, "Kopyala", tint = style.accentLight)
            }
        }
    }
}

@Composable
private fun GuideBox(title: String, body: String) {
    val style = LocalPadDeskStyle.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(style.panelBg.copy(alpha = 0.72f))
            .border(1.dp, style.borderInactive, RoundedCornerShape(8.dp))
            .padding(10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium, color = style.accentLight)
        Spacer(modifier = Modifier.height(4.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = style.textSecondary)
    }
}
