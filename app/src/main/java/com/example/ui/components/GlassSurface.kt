package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalPadDeskStyle

/**
 * Low-RAM Aero Glass / Win11 Frosted panel container.
 * Uses crisp translucent fills + 1dp specular edge sheen instead of expensive RenderEffect blurs.
 */
@Composable
fun AeroGlassBox(
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    content: @Composable () -> Unit
) {
    val style = LocalPadDeskStyle.current
    val radius = cornerRadius ?: style.windowCorner
    val shape = RoundedCornerShape(radius)
    val bg = backgroundColor ?: style.panelBg
    val border = borderColor ?: style.borderActive

    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(width = 1.dp, color = border, shape = shape)
    ) {
        if (style.glassEnabled) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(style.glassSheenTop, Color.Transparent)
                        )
                    )
            )
        }
        content()
    }
}
