package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Window
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ActionCenterTab
import com.example.model.IconPackStyle
import com.example.model.NetworkType
import com.example.model.NotificationItem
import com.example.model.PadDeskThemePreset
import com.example.model.PersonalizationSettings
import com.example.model.ScreenRotationMode
import com.example.model.SystemStatus
import com.example.ui.theme.LocalPadDeskStyle

/**
 * Windows 11-style Action Center with Quick Controls AND dedicated Notifications tab,
 * 60/90/120/144 Hz selector, and Game Mode short-tap toggle + long-press full panel.
 */
@Composable
fun ActionCenterPanel(
    activeTab: ActionCenterTab,
    settings: PersonalizationSettings,
    systemStatus: SystemStatus = SystemStatus(),
    notifications: List<NotificationItem>,
    shizukuReady: Boolean,
    onSelectTab: (ActionCenterTab) -> Unit,
    onRefreshNotifications: () -> Unit,
    onExpandSystemShade: () -> Unit,
    onClearInAppNotifications: () -> Unit,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onToggleGameMode: (Boolean) -> Unit,
    onOpenGameModePanel: () -> Unit,
    onApplyRefreshRate: (Int) -> Unit,
    onToggleKeyboard: () -> Unit,
    onToggleSystemClock: (Boolean) -> Unit,
    onOpenPersonalize: () -> Unit,
    onSetWindowBrightness: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current
    val context = LocalContext.current
    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVol = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1) }
    var volumeFraction by remember {
        mutableFloatStateOf(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / maxVol)
    }
    var brightnessFraction by remember { mutableFloatStateOf(0.75f) }

    AeroGlassBox(
        modifier = modifier
            .width(366.dp)
            .padding(end = 10.dp, bottom = 10.dp)
            .testTag("action_center_panel"),
        cornerRadius = 14.dp,
        backgroundColor = style.panelBg,
        borderColor = style.borderActive
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header tabs: Hızlı Ayarlar | Bildirimler
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TabButton(
                    label = "Eylem Merkezi",
                    selected = activeTab == ActionCenterTab.QUICK,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectTab(ActionCenterTab.QUICK) }
                )
                TabButton(
                    label = "Bildirimler (${notifications.size})",
                    selected = activeTab == ActionCenterTab.NOTIFICATIONS,
                    modifier = Modifier.weight(1f),
                    testTag = "action_center_notifications_tab",
                    onClick = {
                        onSelectTab(ActionCenterTab.NOTIFICATIONS)
                        onRefreshNotifications()
                    }
                )
            }

            if (activeTab == ActionCenterTab.NOTIFICATIONS) {
                NotificationsTabContent(
                    notifications = notifications,
                    shizukuReady = shizukuReady,
                    onRefresh = onRefreshNotifications,
                    onExpandSystemShade = onExpandSystemShade,
                    onClearInApp = onClearInAppNotifications
                )
            } else {
                // Quick toggles (Oyun Modu supports LONG PRESS -> full Game Mode panel!)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    val wifiConnected = systemStatus.networkType == NetworkType.WIFI
                    val wifiTileActive = wifiConnected || systemStatus.isWifiEnabled
                    val wifiTileLabel = when {
                        wifiConnected -> "Wi-Fi Bağlı"
                        systemStatus.isWifiEnabled -> "Wi-Fi Açık"
                        else -> "Wi-Fi Kapalı"
                    }
                    QuickTile(Icons.Filled.Wifi, wifiTileLabel, wifiTileActive, Modifier.weight(1f)) {
                        runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }
                    QuickTile(Icons.Filled.Bluetooth, "Bluetooth", false, Modifier.weight(1f)) {
                        runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    }
                    QuickTile(
                        icon = Icons.Filled.SportsEsports,
                        label = if (settings.gameModeEnabled) "Oyun (Açık)" else "Oyun Modu",
                        active = settings.gameModeEnabled,
                        modifier = Modifier.weight(1f),
                        onClick = { onToggleGameMode(!settings.gameModeEnabled) },
                        onLongClick = onOpenGameModePanel
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickTile(Icons.Filled.Window, "Buzlu Cam", settings.glassEnabled, Modifier.weight(1f)) {
                        onUpdateSettings { it.copy(glassEnabled = !it.glassEnabled) }
                    }
                    QuickTile(Icons.Filled.Keyboard, "Klavye", false, Modifier.weight(1f)) {
                        onToggleKeyboard()
                    }
                    QuickTile(Icons.Filled.Notifications, "Bildirimler", notifications.isNotEmpty(), Modifier.weight(1f)) {
                        onSelectTab(ActionCenterTab.NOTIFICATIONS)
                        onRefreshNotifications()
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    QuickTile(Icons.Filled.VisibilityOff, "Üst Saat", settings.hideTopStatusBar, Modifier.weight(1f)) {
                        val next = !settings.hideTopStatusBar
                        onUpdateSettings { it.copy(hideTopStatusBar = next) }
                        onToggleSystemClock(next)
                    }
                    QuickTile(Icons.Filled.ScreenRotation, settings.rotationMode.displayName, settings.rotationMode != ScreenRotationMode.AUTO, Modifier.weight(1f)) {
                        val values = ScreenRotationMode.entries
                        val next = values[(values.indexOf(settings.rotationMode) + 1) % values.size]
                        onUpdateSettings { it.copy(rotationMode = next) }
                    }
                    QuickTile(Icons.Filled.SportsEsports, "Oyun Ayar", false, Modifier.weight(1f)) {
                        onOpenGameModePanel()
                    }
                }

                Text(
                    text = "İpucu: Oyun Modu'na basılı tutarak detay panelini açabilirsiniz.",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.textMuted
                )

                // Quick 60 / 90 / 120 / 144 Hz switcher
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(60, 90, 120, 144).forEach { hz ->
                        val sel = settings.targetRefreshRateHz == hz
                        Text(
                            text = "$hz Hz",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) Color.White else style.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) style.accent else style.windowHeaderInactive)
                                .border(1.dp, if (sel) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
                                .clickable {
                                    onUpdateSettings { it.copy(targetRefreshRateHz = hz) }
                                    onApplyRefreshRate(hz)
                                }
                                .padding(vertical = 10.dp)
                        )
                    }
                }

                // Brightness & Media Volume sliders
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Brightness6, "Parlaklık", tint = style.accentLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = brightnessFraction,
                        onValueChange = {
                            brightnessFraction = it
                            onSetWindowBrightness(it)
                        },
                        colors = SliderDefaults.colors(thumbColor = style.accentLight, activeTrackColor = style.accent),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VolumeUp, "Ses", tint = style.accentLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Slider(
                        value = volumeFraction,
                        onValueChange = {
                            volumeFraction = it
                            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, (it * maxVol).toInt(), 0)
                        },
                        colors = SliderDefaults.colors(thumbColor = style.accentLight, activeTrackColor = style.accent),
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(color = style.borderInactive.copy(alpha = 0.65f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Hızlı Tema & Simge", style = MaterialTheme.typography.labelMedium, color = style.textSecondary)
                    Text(
                        text = "Tümü →",
                        style = MaterialTheme.typography.labelSmall,
                        color = style.accentLight,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenPersonalize)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        PadDeskThemePreset.WIN7_AERO to "Aero",
                        PadDeskThemePreset.WIN11_FROST to "Win11",
                        PadDeskThemePreset.PADDESK_NEON to "Neon"
                    ).forEach { (preset, short) ->
                        val sel = settings.themePreset == preset
                        Text(
                            text = short,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) Color.White else style.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (sel) style.accent else style.windowHeaderInactive)
                                .clickable { onUpdateSettings { it.copy(themePreset = preset) } }
                                .padding(vertical = 8.dp)
                        )
                    }
                }
                val quickPackRows = listOf(
                    listOf(
                        IconPackStyle.FLUENT_3D to "Fluent 3D",
                        IconPackStyle.ALIENWARE_INVADER to "Invader",
                        IconPackStyle.VIVID_GLASS to "Canlı Cam"
                    ),
                    listOf(
                        IconPackStyle.SOFT_FROST to "Yumuşak Buz",
                        IconPackStyle.PADDESK_NEON to "Neon",
                        IconPackStyle.AERO_GLASS to "Cam"
                    )
                )
                quickPackRows.forEach { packRow ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        packRow.forEach { (pack, short) ->
                            val sel = settings.iconPack == pack
                            Text(
                                text = short,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (sel) Color.White else style.textSecondary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) style.accent.copy(alpha = 0.85f) else style.windowHeaderInactive)
                                    .clickable { onUpdateSettings { it.copy(iconPack = pack) } }
                                    .padding(vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsTabContent(
    notifications: List<NotificationItem>,
    shizukuReady: Boolean,
    onRefresh: () -> Unit,
    onExpandSystemShade: () -> Unit,
    onClearInApp: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Button(onClick = onExpandSystemShade, modifier = Modifier.weight(1f)) {
                Text("Sistem Panelini Aç", maxLines = 1)
            }
            OutlinedButton(onClick = onRefresh) {
                Icon(Icons.Filled.Refresh, null, modifier = Modifier.size(16.dp))
            }
            OutlinedButton(onClick = onClearInApp) {
                Text("Temizle")
            }
        }
        if (!shizukuReady) {
            Text(
                text = "Canlı sistem bildirimlerini burada listelemek için Shizuku/Kablosuz ADB iznini açın. Şu an yalnızca PadDesk olayları gösteriliyor.",
                style = MaterialTheme.typography.labelSmall,
                color = style.warningAmber
            )
        }
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(style.windowBg.copy(alpha = 0.6f))
                    .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("Yeni bildirim yok.", style = MaterialTheme.typography.bodyMedium, color = style.textMuted)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(notifications.distinctBy { it.id }, key = { it.id }) { n ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(style.windowBg.copy(alpha = 0.85f))
                            .border(1.dp, if (n.isSystem) style.borderActive.copy(alpha = 0.5f) else style.borderInactive, RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(n.appName, style = MaterialTheme.typography.labelSmall, color = style.accentLight, fontWeight = FontWeight.SemiBold)
                            Text(n.timestampText, style = MaterialTheme.typography.labelSmall, color = style.textMuted)
                        }
                        Text(n.title, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (n.text.isNotBlank()) {
                            Text(n.text, style = MaterialTheme.typography.labelSmall, color = style.textSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) style.accent else style.windowHeaderInactive)
            .border(1.dp, if (selected) style.accentLight else style.borderInactive, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else style.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    Column(
        modifier = modifier
            .height(62.dp)
            .clip(RoundedCornerShape(style.buttonCorner))
            .background(if (active) style.accent else style.windowHeaderInactive.copy(alpha = 0.72f))
            .border(
                1.dp,
                if (active) style.accentLight else style.borderInactive,
                RoundedCornerShape(style.buttonCorner)
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) Color.White else style.textPrimary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) Color.White else style.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
