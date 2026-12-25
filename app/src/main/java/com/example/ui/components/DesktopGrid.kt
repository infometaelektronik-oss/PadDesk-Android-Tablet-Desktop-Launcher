package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.DesktopShortcut
import com.example.model.IconPackStyle
import com.example.model.PersonalizationSettings
import com.example.model.ShortcutTarget
import com.example.ui.theme.LocalPadDeskStyle
import kotlin.math.roundToInt

@Composable
fun DesktopGrid(
    shortcuts: List<DesktopShortcut>,
    selectedShortcutId: String?,
    settings: PersonalizationSettings,
    isLoading: Boolean,
    onShortcutOpen: (DesktopShortcut) -> Unit,
    onShortcutContextMenu: (DesktopShortcut, Float, Float) -> Unit,
    onDesktopContextMenu: (Float, Float) -> Unit,
    onDesktopTap: () -> Unit,
    onMoveShortcutOffset: (String, Float, Float) -> Unit,
    gamesPreview: List<DesktopShortcut> = emptyList(),
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                            val change = event.changes.firstOrNull()
                            if (change != null && !change.isConsumed) {
                                onDesktopContextMenu(change.position.x, change.position.y)
                            }
                        }
                    }
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onDesktopTap() },
                    onLongPress = { pos -> onDesktopContextMenu(pos.x, pos.y) }
                )
            }
    ) {
        if (isLoading && shortcuts.isEmpty()) {
            CircularProgressIndicator(
                color = style.accent,
                modifier = Modifier.align(Alignment.Center).size(32.dp)
            )
            return@BoxWithConstraints
        }

        val tileW = settings.iconSize.tileWidthDp.dp
        val iconDp = settings.iconSize.iconDp.dp
        val spacing = if (maxWidth < 640.dp) 6.dp else 10.dp

        if (settings.autoAlignIcons) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = tileW + 8.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalArrangement = Arrangement.spacedBy(spacing),
                modifier = Modifier.fillMaxSize().testTag("desktop_shortcut_grid")
            ) {
                items(items = shortcuts.distinctBy { it.id }, key = { it.id }) { shortcut ->
                    DesktopShortcutTile(
                        shortcut = shortcut,
                        isSelected = shortcut.id == selectedShortcutId,
                        tileWidthDp = settings.iconSize.tileWidthDp,
                        iconDp = settings.iconSize.iconDp,
                        showLabel = settings.showDesktopLabels,
                        freeDragEnabled = false,
                        onOpen = { onShortcutOpen(shortcut) },
                        onContextMenu = { x, y -> onShortcutContextMenu(shortcut, x, y) },
                        onDragCommit = { _, _ -> },
                        gamesPreview = gamesPreview
                    )
                }
            }
        } else {
            // Freeform PC desktop placement: drag any icon immediately anywhere with touch or mouse!
            val areaWPx = with(density) { maxWidth.toPx() }
            val areaHPx = with(density) { maxHeight.toPx() }
            val tileWPx = with(density) { (tileW + 14.dp).toPx() }
            val tileHPx = with(density) { (iconDp + 52.dp).toPx() }
            val maxRows = ((areaHPx - 24f) / tileHPx).toInt().coerceAtLeast(1)

            Box(modifier = Modifier.fillMaxSize().testTag("desktop_free_canvas")) {
                shortcuts.distinctBy { it.id }.forEachIndexed { idx, shortcut ->
                    // Initial Windows-style vertical columns down the left side
                    val defaultX = 16f + (idx / maxRows) * tileWPx
                    val defaultY = 16f + (idx % maxRows) * tileHPx
                    val saved = settings.desktopCustomOffsets[shortcut.id]
                    val startX = (saved?.first ?: defaultX).coerceIn(0f, (areaWPx - tileWPx).coerceAtLeast(0f))
                    val startY = (saved?.second ?: defaultY).coerceIn(0f, (areaHPx - tileHPx).coerceAtLeast(0f))

                    var dragOffset by remember(shortcut.id, startX, startY) {
                        mutableStateOf(Offset(startX, startY))
                    }
                    var isDragging by remember(shortcut.id) { mutableStateOf(false) }

                    Box(
                        modifier = Modifier
                            .offset { IntOffset(dragOffset.x.roundToInt(), dragOffset.y.roundToInt()) }
                            .zIndex(if (isDragging) 20f else 1f)
                            .graphicsLayer {
                                val lift = if (isDragging) 1.07f else 1f
                                scaleX = lift
                                scaleY = lift
                            }
                            .pointerInput(shortcut.id, areaWPx, areaHPx, tileWPx, tileHPx) {
                                detectDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDragCancel = { isDragging = false },
                                    onDragEnd = {
                                        isDragging = false
                                        onMoveShortcutOffset(shortcut.id, dragOffset.x, dragOffset.y)
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffset = Offset(
                                            x = (dragOffset.x + dragAmount.x).coerceIn(0f, (areaWPx - tileWPx).coerceAtLeast(0f)),
                                            y = (dragOffset.y + dragAmount.y).coerceIn(0f, (areaHPx - tileHPx).coerceAtLeast(0f))
                                        )
                                    }
                                )
                            }
                    ) {
                        DesktopShortcutTile(
                            shortcut = shortcut,
                            isSelected = shortcut.id == selectedShortcutId || isDragging,
                            tileWidthDp = settings.iconSize.tileWidthDp,
                            iconDp = settings.iconSize.iconDp,
                            showLabel = settings.showDesktopLabels,
                            freeDragEnabled = true,
                            onOpen = { onShortcutOpen(shortcut) },
                            onContextMenu = { x, y -> onShortcutContextMenu(shortcut, x, y) },
                            onDragCommit = { _, _ -> },
                            gamesPreview = gamesPreview
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DesktopShortcutTile(
    shortcut: DesktopShortcut,
    isSelected: Boolean,
    tileWidthDp: Int,
    iconDp: Int,
    showLabel: Boolean,
    freeDragEnabled: Boolean,
    onOpen: () -> Unit,
    onContextMenu: (Float, Float) -> Unit,
    onDragCommit: (Float, Float) -> Unit,
    gamesPreview: List<DesktopShortcut> = emptyList()
) {
    val style = LocalPadDeskStyle.current
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    val shape = RoundedCornerShape(style.buttonCorner)
    val bgColor = if (isSelected) style.accent.copy(alpha = 0.24f) else Color.Transparent
    val borderColor = if (isSelected) style.accentLight else Color.Transparent

    Column(
        modifier = Modifier
            .width(tileWidthDp.dp)
            .clip(shape)
            .background(bgColor)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .onGloballyPositioned { coords -> rootOrigin = coords.positionInRoot() }
            .pointerInput(shortcut.id) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                            val change = event.changes.firstOrNull()
                            if (change != null) {
                                change.consume()
                                onContextMenu(rootOrigin.x + change.position.x, rootOrigin.y + change.position.y)
                            }
                        }
                    }
                }
            }
            .pointerInput(shortcut.id) {
                detectTapGestures(
                    onTap = { onOpen() },
                    onLongPress = { pos ->
                        onContextMenu(rootOrigin.x + pos.x, rootOrigin.y + pos.y)
                    }
                )
            }
            .padding(horizontal = 4.dp, vertical = 7.dp)
            .testTag("shortcut_${shortcut.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        when (val target = shortcut.target) {
            is ShortcutTarget.SystemTool -> {
                SystemToolBadge(
                    tool = target.tool,
                    containerSize = iconDp.dp,
                    iconSize = (iconDp * 0.56f).dp,
                    tintOverride = shortcut.customTintHex,
                    contentDescription = shortcut.label,
                    gamesPreview = gamesPreview
                )
            }
            is ShortcutTarget.DesktopFile -> {
                if (style.iconPack == IconPackStyle.FLUENT_3D) {
                    Box(modifier = Modifier.size(iconDp.dp), contentAlignment = Alignment.Center) {
                        when {
                            target.isDirectory -> FluentFolderIcon(size = (iconDp * 0.96f).dp, contentDescription = shortcut.label)
                            shortcut.label.endsWith(".zip", ignoreCase = true) -> FluentArchiveIcon(size = (iconDp * 0.92f).dp, contentDescription = shortcut.label)
                            else -> FluentDocumentIcon(size = (iconDp * 0.92f).dp, contentDescription = shortcut.label)
                        }
                    }
                } else if (style.iconPack == IconPackStyle.ALIENWARE_INVADER) {
                    Box(modifier = Modifier.size(iconDp.dp), contentAlignment = Alignment.Center) {
                        when {
                            target.isDirectory -> InvaderFolderIcon(size = (iconDp * 0.96f).dp, contentDescription = shortcut.label)
                            shortcut.label.endsWith(".zip", ignoreCase = true) -> InvaderArchiveIcon(size = (iconDp * 0.92f).dp, contentDescription = shortcut.label)
                            else -> InvaderDocumentIcon(size = (iconDp * 0.92f).dp, contentDescription = shortcut.label)
                        }
                    }
                } else if (style.iconPack == IconPackStyle.VIVID_GLASS || style.iconPack == IconPackStyle.SOFT_FROST) {
                    val variant = if (style.iconPack == IconPackStyle.VIVID_GLASS) GlossyVariant.VIVID_GLASS else GlossyVariant.SOFT_FROST
                    Box(modifier = Modifier.size(iconDp.dp), contentAlignment = Alignment.Center) {
                        when {
                            target.isDirectory -> GlossyFolderIcon(variant = variant, size = (iconDp * 0.96f).dp, contentDescription = shortcut.label)
                            shortcut.label.endsWith(".zip", ignoreCase = true) -> GlossyArchiveIcon(variant = variant, size = (iconDp * 0.92f).dp, contentDescription = shortcut.label)
                            else -> GlossyDocumentIcon(variant = variant, size = (iconDp * 0.92f).dp, contentDescription = shortcut.label)
                        }
                    }
                } else {
                    val (vec, tint) = when {
                        target.isDirectory -> Icons.Filled.Folder to style.folderAmber
                        shortcut.label.endsWith(".zip", ignoreCase = true) -> Icons.Filled.Archive to Color(0xFFFF8F00)
                        else -> Icons.Filled.Description to style.accentLight
                    }
                    Box(
                        modifier = Modifier
                            .size(iconDp.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(style.panelBg.copy(alpha = 0.86f))
                            .border(1.dp, (shortcut.customTintHex?.let { Color(it) } ?: tint).copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = vec,
                            contentDescription = shortcut.label,
                            tint = shortcut.customTintHex?.let { Color(it) } ?: tint,
                            modifier = Modifier.size((iconDp * 0.58f).dp)
                        )
                    }
                }
            }
            is ShortcutTarget.AndroidApp -> {
                StyledAppIcon(
                    bitmap = shortcut.appIcon,
                    label = shortcut.label,
                    iconDp = iconDp,
                    iconPack = style.iconPack,
                    customTintHex = shortcut.customTintHex
                )
            }
        }

        if (showLabel) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = shortcut.label,
                style = MaterialTheme.typography.labelMedium,
                color = style.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun StyledAppIcon(
    bitmap: androidx.compose.ui.graphics.ImageBitmap?,
    label: String,
    iconDp: Int,
    iconPack: IconPackStyle,
    customTintHex: Long?
) {
    val style = LocalPadDeskStyle.current
    val shape = when (iconPack) {
        IconPackStyle.WIN11_ROUND -> CircleShape
        IconPackStyle.WIN10_FLAT -> RoundedCornerShape(3.dp)
        else -> RoundedCornerShape(10.dp)
    }
    val isFrameless = iconPack == IconPackStyle.ORIGINAL ||
        iconPack == IconPackStyle.FLUENT_3D ||
        iconPack == IconPackStyle.VIVID_GLASS ||
        iconPack == IconPackStyle.SOFT_FROST
    val borderColor = customTintHex?.let { Color(it) } ?: when (iconPack) {
        IconPackStyle.ORIGINAL, IconPackStyle.FLUENT_3D -> Color.Transparent
        IconPackStyle.VIVID_GLASS -> Color(0xFF1995FF).copy(alpha = 0.45f)
        IconPackStyle.SOFT_FROST -> Color.White.copy(alpha = 0.48f)
        IconPackStyle.ALIENWARE_INVADER -> Color(0xFF00C2FF).copy(alpha = 0.78f)
        IconPackStyle.AERO_GLASS -> Color.White.copy(alpha = 0.55f)
        IconPackStyle.PADDESK_NEON -> style.borderActive.copy(alpha = 0.65f)
        else -> style.borderInactive.copy(alpha = 0.6f)
    }
    val borderWidth = if (iconPack == IconPackStyle.ORIGINAL || iconPack == IconPackStyle.FLUENT_3D) {
        if (customTintHex == null) 0.dp else 1.2.dp
    } else 1.2.dp
    val backing = when {
        isFrameless -> Color.Transparent
        iconPack == IconPackStyle.ALIENWARE_INVADER -> Color(0xFF070B12).copy(alpha = 0.78f)
        else -> style.panelBg.copy(alpha = 0.5f)
    }

    Box(
        modifier = Modifier
            .size(iconDp.dp)
            .clip(shape)
            .background(backing)
            .border(borderWidth, borderColor, shape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(if (isFrameless) iconDp.dp else (iconDp - 4).dp)
                    .clip(shape)
            )
        }
    }
}
