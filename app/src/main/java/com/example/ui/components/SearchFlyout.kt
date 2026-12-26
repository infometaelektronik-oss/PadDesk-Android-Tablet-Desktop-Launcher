package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToQueue
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DesktopShortcut
import com.example.model.ShortcutTarget
import com.example.model.Win11SettingsCategory
import com.example.ui.theme.LocalPadDeskStyle

/**
 * Dedicated standalone Search flyout opened strictly by the Taskbar Search button.
 * Immediately focuses the text field and opens the keyboard with live grouped results
 * across Uygulamalar, Dosyalar, and Ayarlar.
 */
@Composable
fun SearchFlyout(
    query: String,
    installedApps: List<DesktopShortcut>,
    desktopFiles: List<DesktopShortcut>,
    pinnedDesktopIds: Set<String>,
    maxAvailableWidthDp: Float,
    onQueryChange: (String) -> Unit,
    onLaunchShortcut: (DesktopShortcut) -> Unit,
    onTogglePinToDesktop: (String) -> Unit,
    onOpenSettingsCategory: (Win11SettingsCategory) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        runCatching {
            focusRequester.requestFocus()
            keyboard?.show()
        }
    }

    val panelW = (maxAvailableWidthDp - 16f).coerceIn(310f, 520f).dp
    val q = query.trim()

    val appMatches = remember(installedApps, q) {
        installedApps
            .filter { q.isBlank() || it.label.contains(q, ignoreCase = true) }
            .take(if (q.isBlank()) 6 else 12)
    }
    val fileMatches = remember(desktopFiles, q) {
        if (q.isBlank()) desktopFiles.take(4)
        else desktopFiles.filter { it.label.contains(q, ignoreCase = true) }.take(8)
    }
    val settingMatches = remember(q) {
        Win11SettingsCategory.entries.filter {
            q.isBlank() || it.title.contains(q, ignoreCase = true) || it.id.contains(q, ignoreCase = true)
        }.take(if (q.isBlank()) 5 else 8)
    }

    AeroGlassBox(
        modifier = modifier
            .padding(start = 52.dp, bottom = 4.dp)
            .width(panelW)
            .height(440.dp)
            .testTag("search_flyout_panel"),
        cornerRadius = 14.dp,
        backgroundColor = style.panelBg.copy(alpha = 0.96f),
        borderColor = style.borderActive.copy(alpha = 0.78f)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    placeholder = { Text("Uygulama, dosya veya ayar ara…", color = style.textMuted) },
                    leadingIcon = { Icon(Icons.Filled.Search, "Ara", tint = style.accentLight, modifier = Modifier.size(18.dp)) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Filled.Close, "Temizle", tint = style.textMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = style.borderActive,
                        unfocusedBorderColor = style.borderInactive,
                        focusedTextColor = style.textPrimary,
                        unfocusedTextColor = style.textPrimary,
                        cursorColor = style.accentLight
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .testTag("search_flyout_input")
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (appMatches.isNotEmpty()) {
                    item {
                        SectionHeader("Uygulamalar")
                    }
                    items(appMatches, key = { "s_app_${it.id}" }) { sc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onLaunchShortcut(sc)
                                    onDismiss()
                                }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when (val t = sc.target) {
                                is ShortcutTarget.SystemTool -> SystemToolBadge(t.tool, containerSize = 28.dp, iconSize = 18.dp)
                                is ShortcutTarget.AndroidApp -> sc.appIcon?.let {
                                    Image(it, sc.label, contentScale = ContentScale.Fit, modifier = Modifier.size(28.dp).clip(RoundedCornerShape(6.dp)))
                                }
                                is ShortcutTarget.DesktopFile -> Icon(Icons.Filled.Description, null, tint = style.accentLight, modifier = Modifier.size(22.dp))
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(sc.label, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onTogglePinToDesktop(sc.id) }) {
                                Icon(
                                    Icons.Filled.AddToQueue,
                                    "Masaüstüne ekle",
                                    tint = if (sc.id in pinnedDesktopIds) style.neonGreen else style.textMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                if (fileMatches.isNotEmpty()) {
                    item {
                        SectionHeader("Dosyalar")
                    }
                    items(fileMatches, key = { "s_file_${it.id}" }) { file ->
                        val isDir = (file.target as? ShortcutTarget.DesktopFile)?.isDirectory == true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onLaunchShortcut(file)
                                    onDismiss()
                                }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isDir) Icons.Filled.Folder else Icons.Filled.Description,
                                null,
                                tint = if (isDir) style.folderAmber else style.accentLight,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(file.label, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                if (settingMatches.isNotEmpty()) {
                    item {
                        SectionHeader("Ayarlar")
                    }
                    items(settingMatches, key = { "s_set_${it.id}" }) { cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    onOpenSettingsCategory(cat)
                                    onDismiss()
                                }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Settings, null, tint = style.accentLight, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(cat.title, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary)
                        }
                    }
                }

                if (appMatches.isEmpty() && fileMatches.isEmpty() && settingMatches.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                            Text("Sonuç bulunamadı.", color = style.textMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    val style = LocalPadDeskStyle.current
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = style.accentLight,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp, start = 8.dp)
    )
}
