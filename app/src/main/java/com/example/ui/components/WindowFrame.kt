package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.FilterNone
import androidx.compose.material.icons.filled.HorizontalSplit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.VerticalSplit
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.DesktopWindow
import com.example.model.WindowSnapMode
import com.example.ui.theme.LocalPadDeskStyle
import kotlin.math.roundToInt

/**
 * Seamless Windows 11 Mica/Frost dark window frame matching the reference design:
 * - No harsh blue title strip or heavy horizontal divider line below the title bar
 * - Rounded 16.dp outer corners (0.dp when maximized) with a subtle hairline border
 * - Clean minimal hairline controls (—, □ with long-press snap menu, ×)
 * - Double-tap title bar to maximize/restore, drag title bar to move, corner grip to resize
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PadDeskWindowFrame(
    window: DesktopWindow,
    isFocused: Boolean,
    isAeroPeek: Boolean,
    areaWidthDp: Float,
    areaHeightDp: Float,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onClose: () -> Unit,
    onSnap: (WindowSnapMode) -> Unit,
    onMoveBy: (Float, Float) -> Unit,
    onResizeBy: (Float, Float) -> Unit,
    content: @Composable () -> Unit
) {
    if (window.isMinimized) return

    val style = LocalPadDeskStyle.current
    val density = LocalDensity.current
    var showSnapMenu by remember { mutableStateOf(false) }

    // Dynamically clamp window geometry across landscape <-> portrait rotations without losing windows
    val (xDp, yDp, wDp, hDp) = when (window.snapMode) {
        WindowSnapMode.MAXIMIZED -> Quad(0f, 0f, areaWidthDp, areaHeightDp)
        WindowSnapMode.SNAP_LEFT -> Quad(0f, 0f, areaWidthDp * 0.5f, areaHeightDp)
        WindowSnapMode.SNAP_RIGHT -> Quad(areaWidthDp * 0.5f, 0f, areaWidthDp * 0.5f, areaHeightDp)
        WindowSnapMode.DOCK_SIDE -> {
            val dockW = (areaWidthDp * 0.36f).coerceIn(280f, 440f)
            Quad((areaWidthDp - dockW - 8f).coerceAtLeast(0f), 8f, dockW, (areaHeightDp - 16f).coerceAtLeast(220f))
        }
        WindowSnapMode.COMPACT -> {
            val cw = (areaWidthDp * 0.56f).coerceIn(320f, 640f)
            val ch = (areaHeightDp * 0.62f).coerceIn(260f, 480f)
            Quad(((areaWidthDp - cw) / 2f).coerceAtLeast(0f), ((areaHeightDp - ch) / 2f).coerceAtLeast(0f), cw, ch)
        }
        WindowSnapMode.MINI -> {
            val cw = (areaWidthDp * 0.42f).coerceIn(280f, 460f)
            val ch = (areaHeightDp * 0.46f).coerceIn(220f, 360f)
            Quad(((areaWidthDp - cw) / 2f).coerceAtLeast(0f), ((areaHeightDp - ch) / 2f).coerceAtLeast(0f), cw, ch)
        }
        WindowSnapMode.FREE -> {
            val cw = window.widthDp.coerceIn(280f, areaWidthDp.coerceAtLeast(280f))
            val ch = window.heightDp.coerceIn(220f, areaHeightDp.coerceAtLeast(220f))
            val cx = window.xDp.coerceIn(0f, (areaWidthDp - cw).coerceAtLeast(0f))
            val cy = window.yDp.coerceIn(0f, (areaHeightDp - ch).coerceAtLeast(0f))
            Quad(cx, cy, cw, ch)
        }
    }

    val xPx = with(density) { xDp.dp.toPx() }
    val yPx = with(density) { yDp.dp.toPx() }

    val frameCorner = if (window.snapMode == WindowSnapMode.MAXIMIZED) 0.dp else 16.dp
    val shellBg = if (style.isLight) {
        style.windowBg
    } else {
        style.windowBg.copy(alpha = if (style.glassEnabled) 0.90f else 0.98f)
    }
    val frameBorder = when {
        isFocused && !style.isLight -> Color.White.copy(alpha = 0.16f)
        isFocused -> style.borderActive.copy(alpha = 0.45f)
        !style.isLight -> Color.White.copy(alpha = 0.08f)
        else -> style.borderInactive.copy(alpha = 0.55f)
    }

    AeroGlassBox(
        modifier = Modifier
            .offset { IntOffset(xPx.roundToInt(), yPx.roundToInt()) }
            .width(wDp.dp)
            .height(hDp.dp)
            .zIndex(window.zIndex.toFloat())
            .alpha(if (isAeroPeek) 0.10f else 1f)
            .pointerInput(window.id) {
                detectDragGestures(
                    onDragStart = { onFocus() },
                    onDrag = { _, _ -> }
                )
            }
            .testTag("window_${window.id}"),
        cornerRadius = frameCorner,
        backgroundColor = shellBg,
        borderColor = frameBorder
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Seamless Mica Title Bar (no contrasting solid strip or hard divider line)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onFocus,
                        onDoubleClick = { onSnap(WindowSnapMode.MAXIMIZED) }
                    )
                    .pointerInput(window.id, window.snapMode) {
                        detectDragGestures(
                            onDragStart = { onFocus() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val dxDp = with(density) { dragAmount.x.toDp().value }
                                val dyDp = with(density) { dragAmount.y.toDp().value }
                                onMoveBy(dxDp, dyDp)
                            }
                        )
                    }
                    .padding(start = 16.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Crisp full window icon (never clipped or overlapped)
                Box(modifier = Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                    SystemToolBadge(tool = window.tool, containerSize = 24.dp, iconSize = 18.dp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = window.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Medium),
                    color = if (isFocused) style.textPrimary else style.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                // Windows controls: Aşağı indir (—), Küçült (small box), Daha da küçült (mini), Büyüt (□ + snap menu), Kapat (×)
                CaptionGlyphButton(
                    contentDescription = "Aşağı indir",
                    hoverColor = if (style.isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f),
                    onClick = onMinimize
                ) { tint ->
                    Canvas(modifier = Modifier.size(12.dp)) {
                        drawLine(
                            color = tint,
                            start = Offset(0f, size.height / 2f),
                            end = Offset(size.width, size.height / 2f),
                            strokeWidth = 1.4.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                CaptionGlyphButton(
                    contentDescription = "Küçült / Daha da küçült",
                    hoverColor = if (style.isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f),
                    onClick = {
                        val next = when (window.snapMode) {
                            WindowSnapMode.COMPACT -> WindowSnapMode.MINI
                            WindowSnapMode.MINI -> WindowSnapMode.FREE
                            else -> WindowSnapMode.COMPACT
                        }
                        onSnap(next)
                    }
                ) { tint ->
                    val isMini = window.snapMode == WindowSnapMode.MINI
                    Canvas(modifier = Modifier.size(12.dp)) {
                        val inset = if (isMini) size.width * 0.28f else size.width * 0.16f
                        drawRoundRect(
                            color = tint,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - inset * 2f, size.height - inset * 2f),
                            cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                            style = Stroke(width = 1.25.dp.toPx())
                        )
                    }
                }

                Box {
                    CaptionGlyphButton(
                        contentDescription = "Tam ekran / Geri yükle (basılı tut: yasla)",
                        hoverColor = if (style.isLight) Color.Black.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.08f),
                        onClick = { onSnap(WindowSnapMode.MAXIMIZED) },
                        onLongClick = { showSnapMenu = true }
                    ) { tint ->
                        val isMaximized = window.snapMode == WindowSnapMode.MAXIMIZED
                        Canvas(modifier = Modifier.size(11.dp)) {
                            val stroke = Stroke(width = 1.25.dp.toPx())
                            if (isMaximized) {
                                // Overlapping restore squares
                                drawRoundRect(
                                    color = tint,
                                    topLeft = Offset(size.width * 0.22f, 0f),
                                    size = Size(size.width * 0.78f, size.height * 0.78f),
                                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                                    style = stroke
                                )
                                drawRoundRect(
                                    color = shellBg,
                                    topLeft = Offset(0f, size.height * 0.22f),
                                    size = Size(size.width * 0.78f, size.height * 0.78f),
                                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx())
                                )
                                drawRoundRect(
                                    color = tint,
                                    topLeft = Offset(0f, size.height * 0.22f),
                                    size = Size(size.width * 0.78f, size.height * 0.78f),
                                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                                    style = stroke
                                )
                            } else {
                                drawRoundRect(
                                    color = tint,
                                    topLeft = Offset(0f, 0f),
                                    size = size,
                                    cornerRadius = CornerRadius(1.5.dp.toPx(), 1.5.dp.toPx()),
                                    style = stroke
                                )
                            }
                        }
                    }

                    DropdownMenu(
                        expanded = showSnapMenu,
                        onDismissRequest = { showSnapMenu = false },
                        containerColor = style.panelBg
                    ) {
                        DropdownMenuItem(
                            text = { Text("Sola Yasla", color = style.textPrimary) },
                            leadingIcon = { Icon(Icons.Filled.VerticalSplit, null, tint = style.accentLight) },
                            onClick = {
                                showSnapMenu = false
                                onSnap(WindowSnapMode.SNAP_LEFT)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Sağa Yasla", color = style.textPrimary) },
                            leadingIcon = { Icon(Icons.Filled.HorizontalSplit, null, tint = style.accentLight) },
                            onClick = {
                                showSnapMenu = false
                                onSnap(WindowSnapMode.SNAP_RIGHT)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Yana Al", color = style.textPrimary) },
                            leadingIcon = { Icon(Icons.Filled.PushPin, null, tint = style.accentLight) },
                            onClick = {
                                showSnapMenu = false
                                onSnap(WindowSnapMode.DOCK_SIDE)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Küçült", color = style.textPrimary) },
                            onClick = {
                                showSnapMenu = false
                                onSnap(WindowSnapMode.COMPACT)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Daha da küçült", color = style.textPrimary) },
                            onClick = {
                                showSnapMenu = false
                                onSnap(WindowSnapMode.MINI)
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (window.snapMode == WindowSnapMode.MAXIMIZED) "Geri Yükle" else "Tam Ekran",
                                    color = style.textPrimary
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    if (window.snapMode == WindowSnapMode.MAXIMIZED) Icons.Filled.FilterNone else Icons.Filled.CropSquare,
                                    null,
                                    tint = style.accentLight
                                )
                            },
                            onClick = {
                                showSnapMenu = false
                                onSnap(WindowSnapMode.MAXIMIZED)
                            }
                        )
                    }
                }

                CaptionGlyphButton(
                    contentDescription = "Kapat",
                    hoverColor = Color(0xFFC42B1C),
                    isClose = true,
                    modifier = Modifier.testTag("window_close_${window.id}"),
                    onClick = onClose
                ) { tint ->
                    Canvas(modifier = Modifier.size(11.dp)) {
                        val sw = 1.3.dp.toPx()
                        drawLine(tint, Offset(0f, 0f), Offset(size.width, size.height), sw, StrokeCap.Round)
                        drawLine(tint, Offset(size.width, 0f), Offset(0f, size.height), sw, StrokeCap.Round)
                    }
                }
            }

            // Window Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(enabled = !isFocused, onClick = onFocus)
            ) {
                content()

                // Subtle bottom-right diagonal resize grip when in FREE mode
                if (window.snapMode == WindowSnapMode.FREE) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(48.dp)
                            .semantics { contentDescription = "Pencereyi yeniden boyutlandır" }
                            .pointerInput(window.id) {
                                detectDragGestures(
                                    onDragStart = { onFocus() },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val dwDp = with(density) { dragAmount.x.toDp().value }
                                        val dhDp = with(density) { dragAmount.y.toDp().value }
                                        onResizeBy(dwDp, dhDp)
                                    }
                                )
                            },
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Canvas(
                            modifier = Modifier
                                .padding(end = 6.dp, bottom = 6.dp)
                                .size(12.dp)
                        ) {
                            val gripColor = style.textMuted.copy(alpha = 0.45f)
                            val sw = 1.2.dp.toPx()
                            drawLine(
                                gripColor,
                                Offset(size.width * 0.25f, size.height),
                                Offset(size.width, size.height * 0.25f),
                                sw,
                                StrokeCap.Round
                            )
                            drawLine(
                                gripColor,
                                Offset(size.width * 0.65f, size.height),
                                Offset(size.width, size.height * 0.65f),
                                sw,
                                StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CaptionGlyphButton(
    contentDescription: String,
    hoverColor: Color,
    isClose: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    glyph: @Composable (Color) -> Unit
) {
    val style = LocalPadDeskStyle.current
    val interaction = remember { MutableInteractionSource() }
    val isHovered by interaction.collectIsHoveredAsState()
    val isPressed by interaction.collectIsPressedAsState()
    val active = isHovered || isPressed
    val bg = when {
        isPressed && isClose -> Color(0xFFB3261E)
        active -> hoverColor
        else -> Color.Transparent
    }
    val tint = when {
        isClose && active -> Color.White
        else -> style.textPrimary.copy(alpha = if (active) 1f else 0.82f)
    }

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .hoverable(interaction)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClickLabel = contentDescription,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        glyph(tint)
    }
}

private data class Quad(val x: Float, val y: Float, val w: Float, val h: Float)
