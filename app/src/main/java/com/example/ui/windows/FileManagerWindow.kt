package com.example.ui.windows

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TableRows
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.FileEntry
import com.example.data.FileRepository
import com.example.data.StorageVolumeInfo
import com.example.ui.theme.LocalPadDeskStyle
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ExplorerViewMode(val label: String) {
    LARGE_ICONS("Büyük Simge"),
    LIST("Liste"),
    DETAILS("Ayrıntı")
}

private enum class ExplorerSection {
    QUICK_ACCESS,
    THIS_PC,
    FOLDER
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileManagerWindow(
    fileRepo: FileRepository,
    onDesktopFilesChanged: () -> Unit,
    onToast: (String) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val scope = rememberCoroutineScope()
    val root = remember { fileRepo.getRootDirectory() }
    val desktopDir = remember { fileRepo.getDesktopDirectory() }
    val downloadsDir = remember { fileRepo.getDownloadsDirectory() }
    val documentsDir = remember { fileRepo.getDocumentsDirectory() }
    val picturesDir = remember { fileRepo.getPicturesDirectory() }
    val musicDir = remember { fileRepo.getMusicDirectory() }
    val videosDir = remember { fileRepo.getVideosDirectory() }

    var section by remember { mutableStateOf(ExplorerSection.FOLDER) }
    var currentDir by remember { mutableStateOf(documentsDir) }
    var entries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var volumes by remember { mutableStateOf<List<StorageVolumeInfo>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var viewMode by remember { mutableStateOf(ExplorerViewMode.DETAILS) }
    var refreshTick by remember { mutableStateOf(0) }
    var copiedFile by remember { mutableStateOf<File?>(null) }
    var renameTarget by remember { mutableStateOf<FileEntry?>(null) }
    var renameText by remember { mutableStateOf("") }
    var infoTarget by remember { mutableStateOf<FileEntry?>(null) }
    val dateFmt = remember { SimpleDateFormat("dd.MM.yy HH:mm", Locale.getDefault()) }

    LaunchedEffect(section, currentDir, refreshTick) {
        if (section == ExplorerSection.THIS_PC) {
            volumes = fileRepo.getStorageVolumes()
        } else {
            entries = fileRepo.listDirectory(currentDir)
        }
    }

    val visibleEntries = entries.filter {
        query.isBlank() || it.name.contains(query, ignoreCase = true)
    }

    val sidebarItems = listOf(
        Triple("Hızlı erişim", Icons.Filled.Star, ExplorerSection.QUICK_ACCESS to root),
        Triple("Masaüstü", Icons.Filled.Folder, ExplorerSection.FOLDER to desktopDir),
        Triple("İndirilenler", Icons.Filled.Download, ExplorerSection.FOLDER to downloadsDir),
        Triple("Belgeler", Icons.Filled.Description, ExplorerSection.FOLDER to documentsDir),
        Triple("Resimler", Icons.Filled.Image, ExplorerSection.FOLDER to picturesDir),
        Triple("Müzik", Icons.Filled.MusicNote, ExplorerSection.FOLDER to musicDir),
        Triple("Videolar", Icons.Filled.Videocam, ExplorerSection.FOLDER to videosDir),
        Triple("Bu bilgisayar", Icons.Filled.Computer, ExplorerSection.THIS_PC to root)
    )

    Column(modifier = Modifier.fillMaxSize().padding(8.dp)) {
        // Top Explorer command + address bar + search
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = {
                    if (section == ExplorerSection.FOLDER) {
                        val parent = currentDir.parentFile
                        if (parent != null && parent.absolutePath.startsWith(root.absolutePath)) {
                            currentDir = parent
                        } else {
                            section = ExplorerSection.THIS_PC
                        }
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Üst klasör", tint = style.textPrimary)
            }

            // Address bar
            Text(
                text = when (section) {
                    ExplorerSection.THIS_PC -> "Bu bilgisayar"
                    ExplorerSection.QUICK_ACCESS -> "Hızlı erişim"
                    ExplorerSection.FOLDER -> currentDir.absolutePath.removePrefix(root.parent ?: "").ifBlank { "/PadDesk" }
                },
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

            // View mode switchers: Büyük Simge, Liste, Ayrıntı
            IconButton(onClick = { viewMode = ExplorerViewMode.LARGE_ICONS }) {
                Icon(Icons.Filled.GridView, "Büyük simge", tint = if (viewMode == ExplorerViewMode.LARGE_ICONS) style.accentLight else style.textMuted, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { viewMode = ExplorerViewMode.LIST }) {
                Icon(Icons.AutoMirrored.Filled.ViewList, "Liste", tint = if (viewMode == ExplorerViewMode.LIST) style.accentLight else style.textMuted, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = { viewMode = ExplorerViewMode.DETAILS }) {
                Icon(Icons.Filled.TableRows, "Ayrıntı", tint = if (viewMode == ExplorerViewMode.DETAILS) style.accentLight else style.textMuted, modifier = Modifier.size(18.dp))
            }

            IconButton(onClick = {
                scope.launch {
                    fileRepo.createFolder(currentDir, "Yeni Klasör").onSuccess {
                        section = ExplorerSection.FOLDER
                        refreshTick++
                        if (currentDir.absolutePath == desktopDir.absolutePath) onDesktopFilesChanged()
                        onToast("Klasör oluşturuldu: ${it.name}")
                    }
                }
            }) {
                Icon(Icons.Filled.CreateNewFolder, "Yeni klasör", tint = style.folderAmber, modifier = Modifier.size(18.dp))
            }
            IconButton(onClick = {
                scope.launch {
                    fileRepo.createTextFile(currentDir, "Belge", "").onSuccess {
                        section = ExplorerSection.FOLDER
                        refreshTick++
                        if (currentDir.absolutePath == desktopDir.absolutePath) onDesktopFilesChanged()
                        onToast("Belge oluşturuldu: ${it.name}")
                    }
                }
            }) {
                Icon(Icons.Filled.NoteAdd, "Yeni metin", tint = style.accentLight, modifier = Modifier.size(18.dp))
            }
            copiedFile?.let { src ->
                TextButton(onClick = {
                    scope.launch {
                        fileRepo.copyTo(src, currentDir).onSuccess {
                            refreshTick++
                            onToast("Yapıştırıldı: ${it.name}")
                        }
                    }
                }) {
                    Text("Yapıştır", style = MaterialTheme.typography.labelSmall, color = style.neonGreen)
                }
            }
            IconButton(onClick = { refreshTick++ }) {
                Icon(Icons.Filled.Refresh, "Yenile", tint = style.textSecondary, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            // Left Windows Explorer navigation sidebar
            Column(
                modifier = Modifier
                    .width(142.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(8.dp))
                    .background(style.panelBg.copy(alpha = 0.72f))
                    .padding(6.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                sidebarItems.forEach { (label, icon, target) ->
                    val (sec, dir) = target
                    val selected = when (sec) {
                        ExplorerSection.THIS_PC -> section == ExplorerSection.THIS_PC
                        ExplorerSection.QUICK_ACCESS -> section == ExplorerSection.QUICK_ACCESS
                        ExplorerSection.FOLDER -> section == ExplorerSection.FOLDER && currentDir.absolutePath == dir.absolutePath
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (selected) style.accent else Color.Transparent)
                            .clickable {
                                section = sec
                                if (sec != ExplorerSection.THIS_PC) currentDir = dir
                            }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            icon,
                            null,
                            tint = if (selected) Color.White else if (sec == ExplorerSection.THIS_PC) style.accentLight else style.folderAmber,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right Pane
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                if (section == ExplorerSection.THIS_PC) {
                    Text("Cihazlar ve Sürücüler", style = MaterialTheme.typography.titleSmall, color = style.textPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    volumes.forEach { vol ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(style.panelBg)
                                .border(1.dp, style.borderInactive, RoundedCornerShape(10.dp))
                                .clickable {
                                    currentDir = vol.path
                                    section = ExplorerSection.FOLDER
                                }
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Storage, null, tint = style.accentLight, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(vol.name, style = MaterialTheme.typography.bodyMedium, color = style.textPrimary, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                Text("${(vol.usedFraction * 100).toInt()}% dolu", style = MaterialTheme.typography.labelSmall, color = style.textMuted)
                            }
                            LinearProgressIndicator(
                                progress = { vol.usedFraction },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = if (vol.usedFraction > 0.85f) style.closeRed else style.accentLight,
                                trackColor = style.windowBg
                            )
                            Text(
                                text = "${formatSize(vol.freeBytes)} boş / ${formatSize(vol.totalBytes)} toplam",
                                style = MaterialTheme.typography.labelSmall,
                                color = style.textSecondary
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        placeholder = { Text("Klasörde ara…", style = MaterialTheme.typography.bodySmall) },
                        leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    if (visibleEntries.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Bu klasör boş.", style = MaterialTheme.typography.bodyMedium, color = style.textMuted)
                        }
                    } else {
                        val openEntry: (FileEntry) -> Unit = { entry ->
                            val f = File(entry.path)
                            if (entry.isDirectory) {
                                currentDir = f
                                section = ExplorerSection.FOLDER
                            } else if (!fileRepo.openWithSystem(f)) {
                                onToast("${entry.name} açılamadı.")
                            }
                        }
                        when (viewMode) {
                            ExplorerViewMode.LARGE_ICONS -> {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 96.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(visibleEntries, key = { it.path }) { entry ->
                                        ExplorerItemWithMenu(
                                            entry = entry,
                                            onOpen = { openEntry(entry) },
                                            onRename = { renameTarget = entry; renameText = entry.name },
                                            onCopy = { copiedFile = File(entry.path); onToast("Kopyalandı: ${entry.name}") },
                                            onMoveToTrash = {
                                                scope.launch {
                                                    fileRepo.moveToTrash(File(entry.path)).onSuccess {
                                                        refreshTick++
                                                        if (currentDir.absolutePath == desktopDir.absolutePath) onDesktopFilesChanged()
                                                        onToast("Çöp kutusuna taşındı: ${entry.name}")
                                                    }
                                                }
                                            },
                                            onInfo = { infoTarget = entry }
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(style.panelBg.copy(alpha = 0.55f))
                                                    .padding(10.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                val (icon, tint) = entryIcon(entry, style.folderAmber, style.warningAmber, style.accentLight)
                                                Icon(icon, null, tint = tint, modifier = Modifier.size(34.dp))
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(entry.name, style = MaterialTheme.typography.labelSmall, color = style.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                            }
                                        }
                                    }
                                }
                            }
                            ExplorerViewMode.LIST -> {
                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items(visibleEntries, key = { it.path }) { entry ->
                                        ExplorerItemWithMenu(
                                            entry = entry,
                                            onOpen = { openEntry(entry) },
                                            onRename = { renameTarget = entry; renameText = entry.name },
                                            onCopy = { copiedFile = File(entry.path); onToast("Kopyalandı: ${entry.name}") },
                                            onMoveToTrash = {
                                                scope.launch {
                                                    fileRepo.moveToTrash(File(entry.path)).onSuccess {
                                                        refreshTick++
                                                        if (currentDir.absolutePath == desktopDir.absolutePath) onDesktopFilesChanged()
                                                        onToast("Çöp kutusuna taşındı: ${entry.name}")
                                                    }
                                                }
                                            },
                                            onInfo = { infoTarget = entry }
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().height(38.dp).padding(horizontal = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val (icon, tint) = entryIcon(entry, style.folderAmber, style.warningAmber, style.accentLight)
                                                Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(entry.name, style = MaterialTheme.typography.bodySmall, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        HorizontalDivider(color = style.borderInactive.copy(alpha = 0.25f))
                                    }
                                }
                            }
                            ExplorerViewMode.DETAILS -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Ad", style = MaterialTheme.typography.labelSmall, color = style.textMuted, modifier = Modifier.weight(1.8f))
                                    Text("Tarih", style = MaterialTheme.typography.labelSmall, color = style.textMuted, modifier = Modifier.weight(1f))
                                    Text("Boyut", style = MaterialTheme.typography.labelSmall, color = style.textMuted, modifier = Modifier.weight(0.7f), textAlign = TextAlign.End)
                                }
                                HorizontalDivider(color = style.borderInactive.copy(alpha = 0.5f))
                                LazyColumn(modifier = Modifier.fillMaxSize()) {
                                    items(visibleEntries, key = { it.path }) { entry ->
                                        ExplorerItemWithMenu(
                                            entry = entry,
                                            onOpen = { openEntry(entry) },
                                            onRename = { renameTarget = entry; renameText = entry.name },
                                            onCopy = { copiedFile = File(entry.path); onToast("Kopyalandı: ${entry.name}") },
                                            onMoveToTrash = {
                                                scope.launch {
                                                    fileRepo.moveToTrash(File(entry.path)).onSuccess {
                                                        refreshTick++
                                                        if (currentDir.absolutePath == desktopDir.absolutePath) onDesktopFilesChanged()
                                                        onToast("Çöp kutusuna taşındı: ${entry.name}")
                                                    }
                                                }
                                            },
                                            onInfo = { infoTarget = entry }
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().height(42.dp).padding(horizontal = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val (icon, tint) = entryIcon(entry, style.folderAmber, style.warningAmber, style.accentLight)
                                                Row(modifier = Modifier.weight(1.8f), verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(entry.name, style = MaterialTheme.typography.bodySmall, color = style.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                Text(dateFmt.format(Date(entry.lastModified)), style = MaterialTheme.typography.labelSmall, color = style.textMuted, modifier = Modifier.weight(1f))
                                                Text(if (entry.isDirectory) "Klasör" else formatSize(entry.sizeBytes), style = MaterialTheme.typography.labelSmall, color = style.textSecondary, modifier = Modifier.weight(0.7f), textAlign = TextAlign.End)
                                            }
                                        }
                                        HorizontalDivider(color = style.borderInactive.copy(alpha = 0.25f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Rename dialog
    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = style.panelBg,
            title = { Text("Yeniden adlandır", color = style.textPrimary) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val newName = renameText.trim()
                    renameTarget = null
                    if (newName.isNotBlank()) {
                        scope.launch {
                            fileRepo.rename(File(target.path), newName).onSuccess {
                                refreshTick++
                                if (currentDir.absolutePath == desktopDir.absolutePath) onDesktopFilesChanged()
                                onToast("Ad değiştirildi: ${it.name}")
                            }
                        }
                    }
                }) { Text("Kaydet") }
            },
            dismissButton = { TextButton(onClick = { renameTarget = null }) { Text("İptal") } }
        )
    }

    // Properties dialog
    infoTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { infoTarget = null },
            containerColor = style.panelBg,
            title = { Text("Özellikler", color = style.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Ad: ${target.name}", color = style.textPrimary)
                    Text("Tür: ${if (target.isDirectory) "Klasör" else "Dosya"}", color = style.textSecondary)
                    Text("Boyut: ${formatSize(target.sizeBytes)}", color = style.textSecondary)
                    Text("Tarih: ${dateFmt.format(Date(target.lastModified))}", color = style.textSecondary)
                    Text("Konum: ${target.path}", style = MaterialTheme.typography.labelSmall, color = style.textMuted)
                }
            },
            confirmButton = { TextButton(onClick = { infoTarget = null }) { Text("Tamam") } }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExplorerItemWithMenu(
    entry: FileEntry,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onCopy: () -> Unit,
    onMoveToTrash: () -> Unit,
    onInfo: () -> Unit,
    content: @Composable () -> Unit
) {
    val style = LocalPadDeskStyle.current
    var showMenu by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .pointerInput(entry.path) {
                awaitPointerEventScope {
                    while (true) {
                        val ev = awaitPointerEvent()
                        if (ev.type == PointerEventType.Press && ev.buttons.isSecondaryPressed) {
                            showMenu = true
                        }
                    }
                }
            }
            .combinedClickable(
                onClick = onOpen,
                onLongClick = { showMenu = true }
            )
    ) {
        content()
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            containerColor = style.panelBg
        ) {
            DropdownMenuItem(
                text = { Text("Aç", color = style.textPrimary) },
                onClick = { showMenu = false; onOpen() }
            )
            DropdownMenuItem(
                text = { Text("Yeniden adlandır", color = style.textPrimary) },
                leadingIcon = { Icon(Icons.Filled.DriveFileRenameOutline, null, tint = style.accentLight) },
                onClick = { showMenu = false; onRename() }
            )
            DropdownMenuItem(
                text = { Text("Kopyala", color = style.textPrimary) },
                leadingIcon = { Icon(Icons.Filled.ContentCopy, null, tint = style.accentLight) },
                onClick = { showMenu = false; onCopy() }
            )
            DropdownMenuItem(
                text = { Text("Çöp kutusuna taşı", color = style.closeRed) },
                leadingIcon = { Icon(Icons.Filled.Delete, null, tint = style.closeRed) },
                onClick = { showMenu = false; onMoveToTrash() }
            )
            DropdownMenuItem(
                text = { Text("Özellikler", color = style.textPrimary) },
                leadingIcon = { Icon(Icons.Filled.Info, null, tint = style.textSecondary) },
                onClick = { showMenu = false; onInfo() }
            )
        }
    }
}

private fun entryIcon(entry: FileEntry, folderTint: Color, zipTint: Color, fileTint: Color): Pair<ImageVector, Color> = when {
    entry.isDirectory -> Icons.Filled.Folder to folderTint
    entry.name.endsWith(".zip", true) -> Icons.Filled.Archive to zipTint
    else -> Icons.Filled.Description to fileTint
}

private fun formatSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    bytes < 1024L * 1024L * 1024L -> String.format(Locale.getDefault(), "%.1f MB", bytes / (1024f * 1024f))
    else -> String.format(Locale.getDefault(), "%.1f GB", bytes / (1024f * 1024f * 1024f))
}
