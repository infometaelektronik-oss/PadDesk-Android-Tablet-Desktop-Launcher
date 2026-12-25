package com.example.ui.windows

import android.content.Intent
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DesktopShortcut
import com.example.model.PersonalizationSettings
import com.example.model.ShortcutTarget
import com.example.model.WindowSnapMode
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun SettingsWindow(
    settings: PersonalizationSettings,
    installedApps: List<DesktopShortcut>,
    shizukuReady: Boolean,
    termuxInstalled: Boolean,
    onUpdateSettings: ((PersonalizationSettings) -> PersonalizationSettings) -> Unit,
    onRequestShizuku: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }

    val apps = installedApps.filter {
        val target = it.target as? ShortcutTarget.AndroidApp ?: return@filter false
        query.isBlank() || it.label.contains(query, true) || target.packageName.contains(query, true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text("Uygulama Pencere Modu (Freeform) Tercihleri", style = MaterialTheme.typography.titleMedium, color = style.accentLight)
        Text(
            text = "Seçimleriniz kaydedilir; her uygulama açılışında pencere veya tam ekran olarak uygulanır.",
            style = MaterialTheme.typography.labelSmall,
            color = style.textSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = {
                runCatching { context.startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            }) { Text("Mi Pad 6 Freeform Ayarları") }
            OutlinedButton(onClick = onRequestShizuku) {
                Text(if (shizukuReady) "Shizuku: Aktif" else "Shizuku Bağla")
            }
            Text(
                text = "Termux: ${if (termuxInstalled) "Yüklü" else "Yok"}",
                style = MaterialTheme.typography.labelSmall,
                color = if (termuxInstalled) style.neonGreen else style.textMuted
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Gizlenen masaüstü simgelerini göster (${settings.hiddenShortcutIds.size})", style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
            Switch(checked = settings.showHiddenApps, onCheckedChange = { onUpdateSettings { s -> s.copy(showHiddenApps = it) } })
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = { Text("Uygulama ara…") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(apps.distinctBy { it.id }, key = { it.id }) { app ->
                val pkg = (app.target as ShortcutTarget.AndroidApp).packageName
                val isFreeform = pkg in settings.freeformAppPackages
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
                        Text(pkg, style = MaterialTheme.typography.labelSmall, color = style.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (isFreeform) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(
                                    WindowSnapMode.FREE to "Orta",
                                    WindowSnapMode.SNAP_LEFT to "Sol",
                                    WindowSnapMode.SNAP_RIGHT to "Sağ",
                                    WindowSnapMode.DOCK_SIDE to "Yana Al"
                                ).forEach { (m, label) ->
                                    val sel = snap == m
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (sel) Color.White else style.textSecondary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (sel) style.accent else style.panelBg)
                                            .border(1.dp, style.borderInactive, RoundedCornerShape(6.dp))
                                            .clickable {
                                                onUpdateSettings { s -> s.copy(appSnapModes = s.appSnapModes + (pkg to m)) }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                    Switch(
                        checked = isFreeform,
                        onCheckedChange = { checked ->
                            onUpdateSettings { s ->
                                val nextSet = if (checked) s.freeformAppPackages + pkg else s.freeformAppPackages - pkg
                                s.copy(freeformAppPackages = nextSet)
                            }
                        }
                    )
                }
                HorizontalDivider(color = style.borderInactive.copy(alpha = 0.35f))
            }
        }
    }
}
