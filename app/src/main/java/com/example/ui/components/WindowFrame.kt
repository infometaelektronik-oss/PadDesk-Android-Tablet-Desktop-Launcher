package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.FilterNone
import androidx.compose.material.icons.filled.HorizontalSplit
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.VerticalSplit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.model.DesktopWindow
import com.example.model.WindowSnapMode
import com.example.ui.theme.LocalPadDeskStyle
import kotlin.math.roundToInt

/**
 * Lightweight 144 Hz window frame with Aero Glass sheen, drag titlebar, resize corner handle,
 * and full snap controls (minimize, snap left, snap right, dock side, maximize/restore, close).
 */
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

    // Dynamically clamp window geometry across landscape <-> portrait rotations without losing windows
    val (xDp, yDp, wDp, hDp) = when (window.snapMode) {
        WindowSnapMode.MAXIMIZED -> Quad(0f, 0f, areaWidthDp, areaHeightDp)
        WindowSnapMode.SNAP_LEFT -> Quad(0f, 0f, areaWidthDp * 0.5f, areaHeightDp)
        WindowSnapMode.SNAP_RIGHT -> Quad(areaWidthDp * 0.5f, 0f, areaWidthDp * 0.5f, areaHeightDp)
        WindowSnapMode.DOCK_SIDE -> {
            val dockW = (areaWidthDp * 0.36f).coerceIn(280f, 440f)
            Quad((areaWidthDp - dockW - 8f).coerceAtLeast(0f), 8f, dockW, (areaHeightDp - 16f).coerceAtLeast(220f))
        }
        WindowSnapMode.FREE -> {
            val cw = window.widthDp.coerceIn(300f, areaWidthDp.coerceAtLeast(300f))
            val ch = window.heightDp.coerceIn(220f, areaHeightDp.coerceAtLeast(220f))
            val cx = window.xDp.coerceIn(0f, (areaWidthDp - cw).coerceAtLeast(0f))
            val cy = window.yDp.coerceIn(0f, (areaHeightDp - ch).coerceAtLeast(0f))
            Quad(cx, cy, cw, ch)
        }
    }

    val xPx = with(density) { xDp.dp.toPx() }
    val yPx = with(density) { yDp.dp.toPx() }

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
        cornerRadius = if (window.snapMode == WindowSnapMode.MAXIMIZED) 0.dp else style.windowCorner,
        backgroundColor = style.windowBg,
        borderColor = if (isFocused) style.borderActive else style.borderInactive
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Draggable Window Title Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .background(if (isFocused) style.windowHeaderActive else style.windowHeaderInactive)
                    .clickable(onClick = onFocus)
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
                    .padding(start = 10.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SystemToolBadge(tool = window.tool, containerSize = 24.dp, iconSize = 15.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = window.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = style.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                val showSnapIcons = wDp >= 420f
                if (showSnapIcons) {
                    TitleActionButton(Icons.Filled.VerticalSplit, "Sola yasla", window.snapMode == WindowSnapMode.SNAP_LEFT) {
                        onSnap(WindowSnapMode.SNAP_LEFT)
                    }
                    TitleActionButton(Icons.Filled.HorizontalSplit, "Sağa yasla", window.snapMode == WindowSnapMode.SNAP_RIGHT) {
                        onSnap(WindowSnapMode.SNAP_RIGHT)
                    }
                    TitleActionButton(Icons.Filled.PushPin, "Yana al", window.snapMode == WindowSnapMode.DOCK_SIDE) {
                        onSnap(WindowSnapMode.DOCK_SIDE)
                    }
                }
                TitleActionButton(Icons.Filled.Minimize, "Küçült", false, onClick = onMinimize)
                TitleActionButton(
                    icon = if (window.snapMode == WindowSnapMode.MAXIMIZED) Icons.Filled.FilterNone else Icons.Filled.CropSquare,
                    desc = "Tam ekran / Geri yükle",
                    active = window.snapMode == WindowSnapMode.MAXIMIZED
                ) {
                    onSnap(WindowSnapMode.MAXIMIZED)
                }
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Transparent)
                        .clickable(onClick = onClose)
                        .testTag("window_close_${window.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Kapat",
                        tint = style.closeRed,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            HorizontalDivider(color = if (isFocused) style.borderActive.copy(alpha = 0.4f) else style.borderInactive)

            // Window Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(enabled = !isFocused, onClick = onFocus)
            ) {
                content()

                // Bottom-right resize grip when in FREE mode
                if (window.snapMode == WindowSnapMode.FREE) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(28.dp)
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
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DragHandle,
                            contentDescription = "Pencereyi yeniden boyutlandır",
                            tint = style.textMuted.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TitleActionButton(
    icon: ImageVector,
    desc: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val style = LocalPadDeskStyle.current
    Box(
        modifier = Modifier
            .size(width = 34.dp, height = 34.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (active) style.accent.copy(alpha = 0.35f) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = desc,
            tint = if (active) style.accentLight else style.textSecondary,
            modifier = Modifier.size(16.dp)
        )
    }
}

private data class Quad(val x: Float, val y: Float, val w: Float, val h: Float)
