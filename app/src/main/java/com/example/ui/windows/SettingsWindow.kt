package com.example.ui.windows

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdbConnectionState
import com.example.model.AccentPreset
import com.example.model.ClockStylePreset
import com.example.model.DesktopShortcut
import com.example.model.FKeyActionType
import com.example.model.FKeyBinding
import com.example.model.FontFamilyPreset
import com.example.model.FontScalePreset
import com.example.model.FontWeightPreset
import com.example.model.IconPackStyle
import com.example.model.IconSizePreset
import com.example.model.KeyboardLayoutMode
import com.example.model.KeyboardThemePreset
import com.example.model.PadDeskThemePreset
import com.example.model.PersonalizationSettings
import com.example.model.ScreenRotationMode
import com.example.model.ShortcutTarget
import com.example.model.SystemStatus
import com.example.model.TelemetrySnapshot
import com.example.model.Win11SettingsCategory
import com.example.model.WindowSnapMode
import com.example.ui.theme.LocalPadDeskStyle
import com.example.ui.theme.resolveFontFamily

/**
 * Full Windows 11-themed Settings application running entirely inside PadDesk's window system.
 */
@Composable
fun SettingsWindow(
    initialCategory: Win11SettingsCategory = Win11SettingsCategory.SYSTEM,
    settings: PersonalizationSettings,
    status: SystemStatus,
    telemetry: TelemetrySnapshot,
    installedApps: List<DesktopShortcut>,
    shizukuReady: Boolean,
    adbState: AdbConnectionState = AdbConnectionState(),
    termuxInstalled: Boolean,
    isDefaultLauncher: Boolean,
    isFreeformSystemEnabled: Boolean,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onRequestShizuku: () -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onSetDefaultHomeViaShizuku: () -> Unit,
    onApplyRefreshRate: (Int) -> Unit,
    onEnableGlobalFreeform: () -> Unit,
    onEnableSystemIme: () -> Unit,
    onOpenImePicker: () -> Unit,
    onOpenSystemUiWindow: () -> Unit,
    onOpenGameModeWindow: () -> Unit,
    onOpenWirelessAdb: () -> Unit = {},
    onDiagnoseFreeform: () -> Unit = {},
    onClearVirtualDisplay: () -> Unit = {},
    onApplySystemClockBlacklist: (Boolean) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val context = LocalContext.current
    var category by remember(initialCategory) { mutableStateOf(initialCategory) }

    Row(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        // Windows 11 style left navigation rail
        Column(
            modifier = Modifier
                .width(184.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(10.dp))
                .background(style.panelBg.copy(alpha = 0.72f))
                .verticalScroll(rememberScrollState())
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = "PadDesk Ayarlar",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = style.textPrimary,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
            )
            Win11SettingsCategory.entries.forEach { cat ->
                val selected = cat == category
                val icon = when (cat) {
                    Win11SettingsCategory.SYSTEM -> Icons.Filled.Computer
                    Win11SettingsCategory.DISPLAY -> Icons.Filled.DisplaySettings
                    Win11SettingsCategory.APPEARANCE -> Icons.Filled.Palette
                    Win11SettingsCategory.TYPOGRAPHY -> Icons.Filled.TextFields
                    Win11SettingsCategory.DESKTOP -> Icons.Filled.DesktopWindows
                    Win11SettingsCategory.APPS_WINDOW -> Icons.Filled.Apps
                    Win11SettingsCategory.GAME_MODE -> Icons.Filled.SportsEsports
                    Win11SettingsCategory.SYSTEM_UI -> Icons.Filled.Tune
                    Win11SettingsCategory.KEYBOARD -> Icons.Filled.Keyboard
                    Win11SettingsCategory.LAUNCHER -> Icons.Filled.Home
                    Win11SettingsCategory.ABOUT -> Icons.Filled.Info
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) style.accent.copy(alpha = 0.24f) else Color.Transparent)
                        .clickable { category = cat }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (selected) style.accentLight else Color.Transparent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(icon, null, tint = if (selected) style.accentLight else style.textSecondary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = cat.title,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) style.textPrimary else style.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Right detail pane
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            Text(category.title, style = MaterialTheme.typography.titleLarge, color = style.textPrimary)
            Spacer(modifier = Modifier.height(10.dp))

            when (category) {
                Win11SettingsCategory.SYSTEM -> ScrollPane {
                    Win11Card("Cihaz Bilgisi") {
                        Text("${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
                        Text("RAM: ${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB · Ekran: ${status.refreshRateHz} Hz", style = MaterialTheme.typography.labelSmall, color = style.textSecondary)
                    }
                    Win11Card("Köprüler ve İzinler") {
                        Text(
                            "Kablosuz ADB: ${adbState.statusText} · Termux: ${if (termuxInstalled) "Yüklü (Gömülü)" else "Yok"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (adbState.isConnected || shizukuReady) style.neonGreen else style.textSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onOpenWirelessAdb) { Text(if (adbState.isConnected) "ADB Ayarları" else "Kablosuz ADB Bağla") }
                            OutlinedButton(onClick = onRequestShizuku) { Text("Shizuku Yedek") }
                            OutlinedButton(onClick = onOpenSystemUiWindow) { Text("Sistem UI") }
                        }
                    }
                    Win11Card("Dış Android Ayarları (İsteğe Bağlı)") {
                        OutlinedButton(onClick = {
                            runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        }) { Text("Ham Android Ayarlarını Aç") }
                    }
                }

                Win11SettingsCategory.DISPLAY -> ScrollPane {
                    Win11Card("Yenileme Hızı (60 / 90 / 120 / 144 Hz)") {
                        Text("Aktif yenileme hızı: ${status.refreshRateHz} Hz · Shizuku ile sistem geneline kilitlenir.", style = MaterialTheme.typography.labelSmall, color = style.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(60, 90, 120, 144).forEach { hz ->
                                val sel = settings.targetRefreshRateHz == hz
                                ChoicePill("$hz Hz", sel, Modifier.weight(1f)) {
                                    onUpdateSettings { it.copy(targetRefreshRateHz = hz) }
                                    onApplyRefreshRate(hz)
                                }
                            }
                        }
                    }
                    Win11Card("Ekran Döndürme") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            ScreenRotationMode.entries.forEach { rot ->
                                ChoicePill(rot.displayName, settings.rotationMode == rot, Modifier.weight(1f)) {
                                    onUpdateSettings { it.copy(rotationMode = rot) }
                                }
                            }
                        }
                    }
                    Win11Card("Üst Saat ve Durum Çubuğu") {
                        ToggleRow("Üst durum çubuğunu gizle", settings.hideTopStatusBar) { checked ->
                            onUpdateSettings { it.copy(hideTopStatusBar = checked) }
                            onApplySystemClockBlacklist(checked)
                        }
                    }
                }

                Win11SettingsCategory.APPEARANCE -> ScrollPane {
                    Win11Card("Tema") {
                        PadDeskThemePreset.entries.forEach { preset ->
                            ChoiceRow(preset.displayName, preset.description, settings.themePreset == preset) {
                                onUpdateSettings { it.copy(themePreset = preset) }
                            }
                        }
                    }
                    Win11Card("Simge Paketi") {
                        IconPackStyle.entries.chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                row.forEach { pack ->
                                    ChoicePill(pack.displayName, settings.iconPack == pack, Modifier.weight(1f)) {
                                        onUpdateSettings { it.copy(iconPack = pack) }
                                    }
                                }
                                repeat(3 - row.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    Win11Card("Vurgu Rengi") {
                        AccentPreset.entries.chunked(3).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                row.forEach { acc ->
                                    ChoicePill(acc.displayName, settings.accent == acc, Modifier.weight(1f)) {
                                        onUpdateSettings { it.copy(accent = acc) }
                                    }
                                }
                            }
                        }
                    }
                    Win11Card("Saat Stili") {
                        ClockStylePreset.entries.chunked(2).forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                row.forEach { cs ->
                                    ChoicePill(cs.displayName, settings.clockStyle == cs, Modifier.weight(1f)) {
                                        onUpdateSettings { it.copy(clockStyle = cs) }
                                    }
                                }
                            }
                        }
                    }
                }

                Win11SettingsCategory.TYPOGRAPHY -> ScrollPane {
                    Win11Card("Yazı Tipi Ailesi (Anında Uygulanır)") {
                        FontFamilyPreset.entries.forEach { preset ->
                            val sel = settings.fontFamily == preset
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) style.accent.copy(alpha = 0.2f) else style.windowBg)
                                    .border(1.dp, if (sel) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
                                    .clickable { onUpdateSettings { it.copy(fontFamily = preset) } }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = preset.displayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = resolveFontFamily(preset), fontWeight = FontWeight.SemiBold),
                                        color = if (sel) style.accentLight else style.textPrimary
                                    )
                                    Text(
                                        text = "${preset.previewText} — AaBbCc 0123",
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = resolveFontFamily(preset)),
                                        color = style.textSecondary
                                    )
                                }
                                if (sel) Text("✓", color = style.accentLight, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                    Win11Card("Yazı Boyutu Ölçeği") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            FontScalePreset.entries.forEach { sc ->
                                ChoicePill(sc.displayName, settings.fontScale == sc, Modifier.weight(1f)) {
                                    onUpdateSettings { it.copy(fontScale = sc) }
                                }
                            }
                        }
                    }
                    Win11Card("Yazı Kalınlığı") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            FontWeightPreset.entries.forEach { w ->
                                ChoicePill(w.displayName, settings.fontWeight == w, Modifier.weight(1f)) {
                                    onUpdateSettings { it.copy(fontWeight = w) }
                                }
                            }
                        }
                    }
                }

                Win11SettingsCategory.DESKTOP -> ScrollPane {
                    Win11Card("Masaüstü ve Görev Çubuğu") {
                        ToggleRow("Masaüstü boş başlasın (Başlat menüsünden ekle)", settings.startWithEmptyDesktop) { v ->
                            onUpdateSettings { it.copy(startWithEmptyDesktop = v) }
                        }
                        ToggleRow("Küçük görev çubuğu düğmeleri", settings.taskbarSmallButtons) { v ->
                            onUpdateSettings { it.copy(taskbarSmallButtons = v) }
                        }
                        ToggleRow("Otomatik RAM Tasarrufu (${settings.ramSaverIntervalMinutes} dk)", settings.ramSaverEnabled) { v ->
                            onUpdateSettings { it.copy(ramSaverEnabled = v) }
                        }
                        ToggleRow("Tüm uygulamaları masaüstünde göster", settings.showAllAppsOnDesktop) { v ->
                            onUpdateSettings { it.copy(showAllAppsOnDesktop = v) }
                        }
                        ToggleRow("Simgeleri otomatik hizala", settings.autoAlignIcons) { v ->
                            onUpdateSettings { it.copy(autoAlignIcons = v) }
                        }
                        ToggleRow("Masaüstü etiketlerini göster", settings.showDesktopLabels) { v ->
                            onUpdateSettings { it.copy(showDesktopLabels = v) }
                        }
                        ToggleRow("Gizlenen simgeleri göster (${settings.hiddenShortcutIds.size})", settings.showHiddenApps) { v ->
                            onUpdateSettings { it.copy(showHiddenApps = v) }
                        }
                    }
                    Win11Card("Simge Boyutu") {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            IconSizePreset.entries.forEach { sz ->
                                ChoicePill(sz.displayName, settings.iconSize == sz, Modifier.weight(1f)) {
                                    onUpdateSettings { it.copy(iconSize = sz) }
                                }
                            }
                        }
                    }
                    Win11Card("Boş Masaüstü ve Serbest Konum") {
                        Text(
                            "Varsayılan olarak masaüstü boş başlar. Başlat menüsü veya Arama panelindeki '+' düğmesiyle istediğiniz uygulamayı masaüstüne ekleyebilir ve ızgaraya zorlanmadan serbestçe sürükleyebilirsiniz.",
                            style = MaterialTheme.typography.labelSmall,
                            color = style.textSecondary
                        )
                    }
                }

                Win11SettingsCategory.APPS_WINDOW -> AppsWindowModePane(
                    settings = settings,
                    installedApps = installedApps,
                    isFreeformSystemEnabled = isFreeformSystemEnabled,
                    onUpdateSettings = onUpdateSettings,
                    onEnableGlobalFreeform = onEnableGlobalFreeform,
                    onDiagnoseFreeform = onDiagnoseFreeform,
                    onClearVirtualDisplay = onClearVirtualDisplay
                )

                Win11SettingsCategory.GAME_MODE -> ScrollPane {
                    Win11Card("Oyun Modu Kontrolü") {
                        ToggleRow("Oyun Modu (${settings.gameModeConfig.lockRefreshRateHz} Hz + RAM + Düz Çizim)", settings.gameModeEnabled) { v ->
                            onUpdateSettings { it.copy(gameModeEnabled = v) }
                        }
                        Button(onClick = onOpenGameModeWindow) { Text("Tam Oyun Modu Panelini Aç") }
                    }
                }

                Win11SettingsCategory.SYSTEM_UI -> ScrollPane {
                    Win11Card("Mi Pad 6 Sistem UI ve Kablosuz ADB") {
                        Text("Durum: ${adbState.statusText}", style = MaterialTheme.typography.bodyMedium, color = if (adbState.isConnected) style.neonGreen else style.textSecondary)
                        Text("Üst saat/simge gizleme, gezinme çubuğu, DPI ölçeği, animasyon hızı ve Freeform kilidi için özel panel:", style = MaterialTheme.typography.labelSmall, color = style.textSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onOpenWirelessAdb) { Text("Kablosuz ADB Paneli") }
                            OutlinedButton(onClick = onOpenSystemUiWindow) { Text("Sistem UI Paneli") }
                        }
                    }
                }

                Win11SettingsCategory.KEYBOARD -> KeyboardSettingsPane(
                    settings = settings,
                    onUpdateSettings = onUpdateSettings,
                    onEnableSystemIme = onEnableSystemIme,
                    onOpenImePicker = onOpenImePicker
                )

                Win11SettingsCategory.LAUNCHER -> ScrollPane {
                    Win11Card("Varsayılan Başlatıcı (Ana Ekran) Durumu") {
                        Text(
                            text = if (isDefaultLauncher) "✓ PadDesk şu anda varsayılan başlatıcınız." else "PadDesk henüz varsayılan başlatıcı değil.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isDefaultLauncher) style.neonGreen else style.warningAmber
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = onRequestDefaultLauncher) { Text("Varsayılan Başlatıcı Yap") }
                            OutlinedButton(onClick = onSetDefaultHomeViaShizuku) { Text("ADB / Shizuku ile Ayarla") }
                        }
                        OutlinedButton(onClick = {
                            runCatching { context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                        }) { Text("Android Ana Ekran Uygulaması Ayarları") }
                    }
                }

                Win11SettingsCategory.ABOUT -> ScrollPane {
                    Win11Card("PadDesk v2 — Xiaomi Mi Pad 6") {
                        Text("Native Kotlin + Jetpack Compose masaüstü başlatıcı.", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
                        Text("144 Hz destekli, minimum RAM tüketimli, Shizuku / Kablosuz ADB, gömülü Termux, Windows 11 Ayarlar ve çift modlu F1–F12 Ekran Klavyesi.", style = MaterialTheme.typography.labelSmall, color = style.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun AppsWindowModePane(
    settings: PersonalizationSettings,
    installedApps: List<DesktopShortcut>,
    isFreeformSystemEnabled: Boolean,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onEnableGlobalFreeform: () -> Unit,
    onDiagnoseFreeform: () -> Unit = {},
    onClearVirtualDisplay: () -> Unit = {}
) {
    val style = LocalPadDeskStyle.current
    var query by remember { mutableStateOf("") }
    val apps = installedApps.filter {
        val target = it.target as? ShortcutTarget.AndroidApp ?: return@filter false
        query.isBlank() || it.label.contains(query, true) || target.packageName.contains(query, true)
    }.distinctBy { it.id }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Win11Card("Tüm Uygulamalar İçin Pencere Modu (Freeform)") {
            ToggleRow("Tüm uygulamaları varsayılan olarak pencere modunda aç", settings.globalFreeformEnabled) { v ->
                onUpdateSettings { it.copy(globalFreeformEnabled = v) }
            }
            ToggleRow("Oyunlarda deneysel VirtualDisplay (sanal ekran) dene", settings.experimentalVirtualDisplay) { v ->
                onUpdateSettings { it.copy(experimentalVirtualDisplay = v) }
            }
            Text(
                text = if (isFreeformSystemEnabled) "✓ Sistem Freeform kilidi açık." else "Mi Pad 6 HyperOS'ta pencere modunun tüm uygulamalarda çalışması için aşağıdaki butona basın.",
                style = MaterialTheme.typography.labelSmall,
                color = if (isFreeformSystemEnabled) style.neonGreen else style.warningAmber
            )
            Button(onClick = onEnableGlobalFreeform) { Text("ADB / Shizuku ile Freeform Etkinleştir") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onDiagnoseFreeform,
                    modifier = Modifier.weight(1f).testTag("settings_diagnose_freeform_button")
                ) {
                    Text("Pencere Modu Teşhisi")
                }
                OutlinedButton(
                    onClick = onClearVirtualDisplay,
                    modifier = Modifier.weight(1f).testTag("settings_clear_virtual_display_button")
                ) {
                    Text("Sanal Ekranı Temizle")
                }
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text("Uygulama ara…") },
            modifier = Modifier.fillMaxWidth()
        )

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(apps, key = { it.id }) { app ->
                val pkg = (app.target as ShortcutTarget.AndroidApp).packageName
                val isFreeform = if (settings.globalFreeformEnabled) {
                    pkg !in settings.fullscreenExceptionPackages
                } else {
                    pkg in settings.freeformAppPackages
                }
                val snap = settings.appSnapModes[pkg] ?: WindowSnapMode.FREE

                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    app.appIcon?.let {
                        Image(bitmap = it, contentDescription = app.label, modifier = Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)))
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.label, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (isFreeform) "Pencere (${snap.displayName})" else "Tam Ekran İstisnası", style = MaterialTheme.typography.labelSmall, color = if (isFreeform) style.accentLight else style.textMuted)
                        if (isFreeform) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(
                                    WindowSnapMode.FREE to "Orta",
                                    WindowSnapMode.SNAP_LEFT to "Sol",
                                    WindowSnapMode.SNAP_RIGHT to "Sağ",
                                    WindowSnapMode.DOCK_SIDE to "Yana"
                                ).forEach { (m, label) ->
                                    ChoicePill(label, snap == m, Modifier) {
                                        onUpdateSettings { s -> s.copy(appSnapModes = s.appSnapModes + (pkg to m)) }
                                    }
                                }
                            }
                        }
                    }
                    Switch(
                        checked = isFreeform,
                        onCheckedChange = { checked ->
                            onUpdateSettings { s ->
                                if (s.globalFreeformEnabled) {
                                    val nextEx = if (checked) s.fullscreenExceptionPackages - pkg else s.fullscreenExceptionPackages + pkg
                                    s.copy(fullscreenExceptionPackages = nextEx)
                                } else {
                                    val nextSet = if (checked) s.freeformAppPackages + pkg else s.freeformAppPackages - pkg
                                    s.copy(freeformAppPackages = nextSet)
                                }
                            }
                        }
                    )
                }
                HorizontalDivider(color = style.borderInactive.copy(alpha = 0.35f))
            }
        }
    }
}

@Composable
private fun KeyboardSettingsPane(
    settings: PersonalizationSettings,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onEnableSystemIme: () -> Unit,
    onOpenImePicker: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    var editingKey by remember { mutableStateOf<FKeyBinding?>(null) }

    ScrollPane {
        Win11Card("Android Sistem Klavyesi (Termux / Chrome / WPS)") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onEnableSystemIme) { Text("ADB / Shizuku ile Etkinleştir") }
                OutlinedButton(onClick = onOpenImePicker) { Text("Klavye Seçici") }
            }
        }
        Win11Card("Klavye Teması & Düzen") {
            KeyboardThemePreset.entries.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { t ->
                        ChoicePill(t.displayName, settings.keyboardTheme == t, Modifier.weight(1f)) {
                            onUpdateSettings { it.copy(keyboardTheme = t) }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                KeyboardLayoutMode.entries.forEach { layout ->
                    ChoicePill(layout.displayName, settings.keyboardLayout == layout, Modifier.weight(1f)) {
                        onUpdateSettings { it.copy(keyboardLayout = layout) }
                    }
                }
            }
            ToggleRow("Sağ tarafta Numpad göster", settings.keyboardShowNumpad) { v ->
                onUpdateSettings { it.copy(keyboardShowNumpad = v) }
            }
            ToggleRow("Üstte F1–F12 tuş sırası göster", settings.keyboardShowFKeys) { v ->
                onUpdateSettings { it.copy(keyboardShowFKeys = v) }
            }
            ToggleRow("Esc tuşu Launcher'a geri döndürsün", settings.keyboardEscReturnsToLauncher) { v ->
                onUpdateSettings { it.copy(keyboardEscReturnsToLauncher = v) }
            }
        }
        Win11Card("F1–F12 Tuş Atamaları (Dokun ve Düzenle)") {
            settings.fKeyBindings.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { b ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(style.windowBg)
                                .border(1.dp, style.borderInactive, RoundedCornerShape(8.dp))
                                .clickable { editingKey = b }
                                .padding(8.dp)
                        ) {
                            Text(b.key, style = MaterialTheme.typography.labelMedium, color = style.accentLight, fontWeight = FontWeight.Bold)
                            Text(b.label, style = MaterialTheme.typography.labelSmall, color = style.textPrimary, maxLines = 1)
                        }
                    }
                }
            }
            editingKey?.let { binding ->
                var lbl by remember(binding) { mutableStateOf(binding.label) }
                var payload by remember(binding) { mutableStateOf(binding.payload) }
                var actType by remember(binding) { mutableStateOf(binding.actionType) }
                HorizontalDivider(color = style.borderInactive.copy(alpha = 0.5f))
                Text("${binding.key} Düzenle", style = MaterialTheme.typography.labelMedium, color = style.neonGreen)
                OutlinedTextField(value = lbl, onValueChange = { lbl = it }, label = { Text("Etiket") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                FKeyActionType.entries.chunked(3).forEach { r ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                        r.forEach { t ->
                            ChoicePill(t.displayName, actType == t, Modifier.weight(1f)) { actType = t }
                        }
                    }
                }
                OutlinedTextField(
                    value = payload,
                    onValueChange = { payload = it },
                    label = { Text("Değer (ör: CTRL+C, ls -la, sys_terminal)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        val updated = settings.fKeyBindings.map {
                            if (it.key == binding.key) it.copy(label = lbl.ifBlank { binding.key }, actionType = actType, payload = payload) else it
                        }
                        onUpdateSettings { it.copy(fKeyBindings = updated) }
                        editingKey = null
                    }) { Text("Kaydet") }
                    OutlinedButton(onClick = { editingKey = null }) { Text("İptal") }
                }
            }
        }
    }
}

@Composable
private fun ScrollPane(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        content()
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun Win11Card(title: String, content: @Composable () -> Unit) {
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

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ChoicePill(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val style = LocalPadDeskStyle.current
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = if (selected) Color.White else style.textPrimary,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) style.accent else style.windowBg)
            .border(1.dp, if (selected) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 9.dp)
    )
}

@Composable
private fun ChoiceRow(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
    val style = LocalPadDeskStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) style.accent.copy(alpha = 0.2f) else style.windowBg)
            .border(1.dp, if (selected) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, color = if (selected) style.accentLight else style.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = style.textMuted)
        }
        if (selected) Text("✓", color = style.accentLight, style = MaterialTheme.typography.titleMedium)
    }
}
