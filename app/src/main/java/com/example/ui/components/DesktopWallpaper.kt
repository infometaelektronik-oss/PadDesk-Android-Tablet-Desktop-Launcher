package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import com.example.ui.theme.LocalPadDeskStyle

/**
 * Ultra-lightweight vector desktop wallpaper synced to the active theme preset.
 * Zero decoded bitmap overhead, zero blur shaders — optimal for 144 Hz on Xiaomi Mi Pad 6.
 */
@Composable
fun DesktopWallpaper(modifier: Modifier = Modifier) {
    val style = LocalPadDeskStyle.current
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    style.wallpaperTop,
                    style.wallpaperMid,
                    style.wallpaperBottom
                )
            )
        )

        val w = size.width
        val h = size.height

        val ribbon = Path().apply {
            moveTo(0f, h * 0.72f)
            lineTo(w * 0.56f, h * 0.25f)
            lineTo(w, h * 0.44f)
            lineTo(w, h * 0.56f)
            lineTo(w * 0.56f, h * 0.35f)
            lineTo(0f, h * 0.84f)
            close()
        }
        drawPath(path = ribbon, color = style.wallpaperLine.copy(alpha = if (style.isLight) 0.25f else 0.18f))

        drawLine(
            color = style.accent.copy(alpha = if (style.isLight) 0.25f else 0.35f),
            start = Offset(0f, h * 0.72f),
            end = Offset(w * 0.56f, h * 0.25f),
            strokeWidth = 2f
        )
        drawLine(
            color = style.wallpaperLine.copy(alpha = if (style.isLight) 0.28f else 0.32f),
            start = Offset(w * 0.56f, h * 0.25f),
            end = Offset(w, h * 0.44f),
            strokeWidth = 2f
        )
    }
}
