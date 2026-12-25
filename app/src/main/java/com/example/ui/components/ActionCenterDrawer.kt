package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Brightness6
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.Window
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.IconPackStyle
import com.example.model.PadDeskThemePreset
import com.example.model.PersonalizationSettings
import com.example.model.ScreenRotationMode
import com.example.ui.theme.LocalPadDeskStyle

/**
 * Theme-synced dropdown Action Center / Quick Settings panel that updates its icon pack,
 * accent color, and Aero Glass look live alongside the launcher.
 */
@Composable
fun ActionCenterPanel(
    settings: PersonalizationSettings,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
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
    var brightnessFraction by remember { mutableFloatStateOf(0.7f) }

    AeroGlassBox(
        modifier = modifier
            .width(348.dp)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Eylem Merkezi", style = MaterialTheme.typography.titleMedium, color = style.textPrimary)
                Text(
                    text = "Tüm Temalar →",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.accentLight,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onOpenPersonalize)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }

            // Quick toggles synced with active icon pack & theme
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                QuickTile(Icons.Filled.Wifi, "Wi-Fi", true, Modifier.weight(1f)) {
                    runCatching { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
                QuickTile(Icons.Filled.Bluetooth, "Bluetooth", false, Modifier.weight(1f)) {
                    runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
                QuickTile(Icons.Filled.SportsEsports, "Oyun Modu", settings.gameModeEnabled, Modifier.weight(1f)) {
                    onUpdateSettings { it.copy(gameModeEnabled = !it.gameModeEnabled) }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                QuickTile(Icons.Filled.Window, "Buzlu Cam", settings.glassEnabled, Modifier.weight(1f)) {
                    onUpdateSettings { it.copy(glassEnabled = !it.glassEnabled) }
                }
                QuickTile(Icons.Filled.VisibilityOff, "Üst Saat Gizli", settings.hideTopStatusBar, Modifier.weight(1f)) {
                    val next = !settings.hideTopStatusBar
                    onUpdateSettings { it.copy(hideTopStatusBar = next) }
                    onToggleSystemClock(next)
                }
                QuickTile(Icons.Filled.ScreenRotation, settings.rotationMode.displayName, settings.rotationMode != ScreenRotationMode.AUTO, Modifier.weight(1f)) {
                    val values = ScreenRotationMode.entries
                    val next = values[(values.indexOf(settings.rotationMode) + 1) % values.size]
                    onUpdateSettings { it.copy(rotationMode = next) }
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

            Text("Hızlı Tema & Simge Paketi", style = MaterialTheme.typography.labelMedium, color = style.textSecondary)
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
                        color = if (sel) style.textPrimary else style.textSecondary,
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) style.accent else style.windowHeaderInactive)
                            .clickable { onUpdateSettings { it.copy(themePreset = preset) } }
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(
                    IconPackStyle.PADDESK_NEON to "Neon",
                    IconPackStyle.WIN11_ROUND to "Yuvarlak",
                    IconPackStyle.AERO_GLASS to "Cam"
                ).forEach { (pack, short) ->
                    val sel = settings.iconPack == pack
                    Text(
                        text = short,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (sel) style.textPrimary else style.textSecondary,
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (sel) style.accent.copy(alpha = 0.85f) else style.windowHeaderInactive)
                            .clickable { onUpdateSettings { it.copy(iconPack = pack) } }
                            .padding(vertical = 10.dp, horizontal = 8.dp)
                    )
                }
            }
            Text(
                text = "Not: Xiaomi HyperOS sistem bildirim paneli dış temaları yalnızca Shizuku / Tema Mağazası ile değiştirilebilir.",
                style = MaterialTheme.typography.labelSmall,
                color = style.textMuted
            )
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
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
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) androidx.compose.ui.graphics.Color.White else style.textPrimary,
            modifier = Modifier.size(19.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) androidx.compose.ui.graphics.Color.White else style.textSecondary,
            maxLines = 1
        )
    }
}
