package com.example.ui.windows

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesktopShortcut
import com.example.ui.components.AndroidGamepadIcon
import com.example.ui.theme.LocalPadDeskStyle

/**
 * Windows 11 Mica/Frost styled `Oyunlar` folder window matching the user's frosted games folder
 * and glossy white Android gamepad aesthetic.
 */
@Composable
fun GamesFolderWindow(
    games: List<DesktopShortcut>,
    onOpenShortcut: (DesktopShortcut) -> Unit,
    onContextMenu: (DesktopShortcut, Float, Float) -> Unit,
    onOpenGameMode: () -> Unit,
    onOpenAppsHub: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    var searchQuery by remember { mutableStateOf("") }

    val filteredGames = remember(games, searchQuery) {
        val unique = games.distinctBy { it.id }
        if (searchQuery.isBlank()) unique
        else unique.filter { it.label.contains(searchQuery.trim(), ignoreCase = true) }
    }

    val paneBg = if (style.isLight) Color.Black.copy(alpha = 0.035f) else Color.White.copy(alpha = 0.055f)
    val paneBorder = if (style.isLight) Color.Black.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.08f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Frosted Header Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            style.accent.copy(alpha = if (style.isLight) 0.14f else 0.18f),
                            paneBg
                        )
                    )
                )
                .border(1.dp, paneBorder, RoundedCornerShape(14.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AndroidGamepadIcon(size = 46.dp, contentDescription = "Oyunlar")

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Oyunlar",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = style.textPrimary
                )
                Text(
                    text = if (games.isEmpty()) "Henüz oyun algılanmadı" else "${games.distinctBy { it.id }.size} oyun hazır",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.textSecondary
                )
            }

            // Sleek Search Pill
            Row(
                modifier = Modifier
                    .width(190.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (style.isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f))
                    .border(1.dp, paneBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Search, null, tint = style.textMuted, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (searchQuery.isEmpty()) {
                        Text("Oyun ara…", style = MaterialTheme.typography.labelSmall, color = style.textMuted)
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = style.textPrimary,
                            fontSize = 12.sp,
                            fontFamily = MaterialTheme.typography.bodySmall.fontFamily
                        ),
                        cursorBrush = SolidColor(style.accentLight),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, "Temizle", tint = style.textSecondary, modifier = Modifier.size(14.dp))
                    }
                }
            }

            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(style.accent.copy(alpha = 0.22f))
                    .border(1.dp, style.accentLight.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenGameMode)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Tune, null, tint = style.accentLight, modifier = Modifier.size(17.dp))
                    Text("Oyun Modu", style = MaterialTheme.typography.labelMedium, color = style.textPrimary)
                }
            }
        }

        // Main Game Grid Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(paneBg)
                .border(1.dp, paneBorder, RoundedCornerShape(14.dp))
        ) {
            if (filteredGames.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AndroidGamepadIcon(size = 64.dp, contentDescription = null)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (searchQuery.isBlank()) "Oyunlar klasöründe henüz uygulama yok."
                        else "“$searchQuery” için oyun bulunamadı.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = style.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    if (searchQuery.isNotBlank()) {
                        OutlinedButton(onClick = { searchQuery = "" }, modifier = Modifier.height(48.dp)) {
                            Text("Aramayı Temizle", color = style.accentLight)
                        }
                    } else {
                        Button(
                            onClick = onOpenAppsHub,
                            colors = ButtonDefaults.buttonColors(containerColor = style.accent),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Filled.SportsEsports, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Uygulamalara Göz At")
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 112.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredGames, key = { it.id }) { game ->
                        GameFolderCard(
                            game = game,
                            onOpen = { onOpenShortcut(game) },
                            onContextMenu = { x, y -> onContextMenu(game, x, y) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GameFolderCard(
    game: DesktopShortcut,
    onOpen: () -> Unit,
    onContextMenu: (Float, Float) -> Unit
) {
    val style = LocalPadDeskStyle.current
    var origin by remember { mutableStateOf(Offset.Zero) }
    val cardBg = if (style.isLight) Color.Black.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.06f)
    val cardBorder = if (style.isLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.10f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBg)
            .border(1.dp, cardBorder, RoundedCornerShape(14.dp))
            .onGloballyPositioned { coords -> origin = coords.positionInWindow() }
            .pointerInput(game.id) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                            val pos = event.changes.firstOrNull()?.position ?: Offset.Zero
                            onContextMenu(origin.x + pos.x, origin.y + pos.y)
                        }
                    }
                }
            }
            .combinedClickable(
                onClick = onOpen,
                onLongClick = { onContextMenu(origin.x + 32f, origin.y + 32f) }
            )
            .padding(vertical = 14.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val bmp = game.appIcon
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = game.label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
            )
        } else {
            AndroidGamepadIcon(size = 56.dp, contentDescription = game.label)
        }

        Text(
            text = game.label,
            style = MaterialTheme.typography.labelMedium,
            color = style.textPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}
