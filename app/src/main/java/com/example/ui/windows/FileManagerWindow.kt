package com.example.ui.windows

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FileEntry
import com.example.data.FileRepository
import com.example.ui.theme.LocalPadDeskStyle
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FileManagerWindow(
    fileRepo: FileRepository,
    onDesktopFilesChanged: () -> Unit,
    onToast: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val scope = rememberCoroutineScope()
    val root = remember { fileRepo.getRootDirectory() }
    var currentDir by remember { mutableStateOf(fileRepo.getDocumentsDirectory()) }
    var entries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var refreshTick by remember { mutableStateOf(0) }
    val dateFmt = remember { SimpleDateFormat("dd.MM.yy HH:mm", Locale.getDefault()) }

    LaunchedEffect(currentDir, refreshTick) {
        entries = fileRepo.listDirectory(currentDir)
    }

    val visibleEntries = entries.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true)
    }

    Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        // Toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = {
                    val parent = currentDir.parentFile
                    if (parent != null && parent.absolutePath.startsWith(root.absolutePath)) {
                        currentDir = parent
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Üst klasör", tint = style.textPrimary)
            }
            Text(
                text = currentDir.absolutePath.removePrefix(root.parent ?: "").ifBlank { "/PadDesk" },
                style = MaterialTheme.typography.labelMedium,
                color = style.accentLight,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(style.panelBg)
                    .border(1.dp, style.borderInactive, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )
            IconButton(onClick = {
                scope.launch {
                    fileRepo.createFolder(currentDir, "Yeni Klasör")
                        .onSuccess {
                            refreshTick++
                            if (currentDir.absolutePath == fileRepo.getDesktopDirectory().absolutePath) onDesktopFilesChanged()
                            onToast("Klasör oluşturuldu: ${it.name}")
                        }
                }
            }) {
                Icon(Icons.Filled.CreateNewFolder, "Yeni klasör", tint = style.folderAmber)
            }
            IconButton(onClick = {
                scope.launch {
                    fileRepo.createTextFile(currentDir, "Belge", "")
                        .onSuccess {
                            refreshTick++
                            if (currentDir.absolutePath == fileRepo.getDesktopDirectory().absolutePath) onDesktopFilesChanged()
                            onToast("Dosya oluşturuldu: ${it.name}")
                        }
                }
            }) {
                Icon(Icons.Filled.NoteAdd, "Yeni metin dosyası", tint = style.accentLight)
            }
            IconButton(onClick = {
                scope.launch {
                    fileRepo.createZipArchive(currentDir, "Arsiv")
                        .onSuccess {
                            refreshTick++
                            if (currentDir.absolutePath == fileRepo.getDesktopDirectory().absolutePath) onDesktopFilesChanged()
                            onToast("ZIP arşivi oluşturuldu: ${it.name}")
                        }
                }
            }) {
                Icon(Icons.Filled.Archive, "ZIP arşivi oluştur", tint = style.warningAmber)
            }
            IconButton(onClick = { refreshTick++ }) {
                Icon(Icons.Filled.Refresh, "Yenile", tint = style.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Left quick-access folders
            Column(
                modifier = Modifier
                    .width(136.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(style.panelBg.copy(alpha = 0.72f))
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(
                    "Ana Dizin" to root,
                    "Masaüstü" to fileRepo.getDesktopDirectory(),
                    "Belgeler" to fileRepo.getDocumentsDirectory(),
                    "İndirilenler" to fileRepo.getDownloadsDirectory()
                ).forEach { (label, dir) ->
                    val selected = currentDir.absolutePath == dir.absolutePath
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(38.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) style.accent else Color.Transparent)
                            .clickable { currentDir = dir }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.Folder,
                            null,
                            tint = if (selected) Color.White else style.folderAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(label, style = MaterialTheme.typography.labelMedium, color = if (selected) Color.White else style.textPrimary, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right file list + search
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Dosyalarda ara…", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))

                if (visibleEntries.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Bu klasör boş. Yukarıdan yeni klasör, belge veya ZIP oluşturabilirsiniz.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = style.textMuted
                        )
                    }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(visibleEntries, key = { it.path }) { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clickable {
                                        val file = File(entry.path)
                                        if (entry.isDirectory) {
                                            currentDir = file
                                        } else if (!fileRepo.openWithSystem(file)) {
                                            onToast("${entry.name} açılamadı.")
                                        }
                                    }
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val (icon, tint) = when {
                                    entry.isDirectory -> Icons.Filled.Folder to style.folderAmber
                                    entry.name.endsWith(".zip", true) -> Icons.Filled.Archive to style.warningAmber
                                    else -> Icons.Filled.Description to style.accentLight
                                }
                                Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.name, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = "${if (entry.isDirectory) "Klasör" else formatSize(entry.sizeBytes)} · ${dateFmt.format(Date(entry.lastModified))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = style.textMuted
                                    )
                                }
                                IconButton(onClick = {
                                    scope.launch {
                                        fileRepo.delete(File(entry.path))
                                            .onSuccess {
                                                refreshTick++
                                                if (currentDir.absolutePath == fileRepo.getDesktopDirectory().absolutePath) onDesktopFilesChanged()
                                                onToast("Silindi: ${entry.name}")
                                            }
                                    }
                                }) {
                                    Icon(Icons.Filled.Delete, "Sil", tint = style.closeRed, modifier = Modifier.size(18.dp))
                                }
                            }
                            HorizontalDivider(color = style.borderInactive.copy(alpha = 0.35f))
                        }
                    }
                }
            }
        }
    }
}

private fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> String.format(Locale.getDefault(), "%.1f MB", bytes / (1024f * 1024f))
}
