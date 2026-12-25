package com.example.ui.windows

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DesktopShortcut
import com.example.model.ShortcutTarget
import com.example.ui.components.SystemToolBadge
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun ToolsFolderWindow(
    items: List<DesktopShortcut>,
    onOpenShortcut: (DesktopShortcut) -> Unit,
    onContextMenu: (DesktopShortcut, Float, Float) -> Unit
) {
    val style = LocalPadDeskStyle.current
    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(style.panelBg.copy(alpha = 0.72f))
                .border(1.dp, style.borderInactive, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.FolderOpen, null, tint = style.folderAmber, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Masaüstü › Araçlar (${items.size} öğe)", style = MaterialTheme.typography.labelMedium, color = style.textPrimary)
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (items.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.FolderOpen, null, tint = style.textMuted, modifier = Modifier.size(48.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Bu klasörde henüz öğe yok.", style = MaterialTheme.typography.bodyMedium, color = style.textMuted)
            }
            return@Column
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 104.dp),
            contentPadding = PaddingValues(6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items.distinctBy { it.id }, key = { it.id }) { shortcut ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(style.panelBg.copy(alpha = 0.55f))
                        .border(1.dp, style.borderInactive.copy(alpha = 0.7f), RoundedCornerShape(10.dp))
                        .combinedClickable(
                            onClick = { onOpenShortcut(shortcut) },
                            onLongClick = { onContextMenu(shortcut, 260f, 180f) }
                        )
                        .padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (val t = shortcut.target) {
                        is ShortcutTarget.SystemTool -> SystemToolBadge(
                            tool = t.tool,
                            containerSize = 46.dp,
                            iconSize = 26.dp,
                            contentDescription = shortcut.label
                        )
                        is ShortcutTarget.AndroidApp -> {
                            shortcut.appIcon?.let {
                                Image(bitmap = it, contentDescription = shortcut.label, modifier = Modifier.size(46.dp).clip(RoundedCornerShape(10.dp)))
                            }
                        }
                        is ShortcutTarget.DesktopFile -> Unit
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = shortcut.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = style.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
