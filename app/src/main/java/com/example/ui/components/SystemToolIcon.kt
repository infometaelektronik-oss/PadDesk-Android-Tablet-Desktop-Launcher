package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.IconPackStyle
import com.example.model.SystemToolType
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun SystemToolBadge(
    tool: SystemToolType,
    modifier: Modifier = Modifier,
    containerSize: Dp = 44.dp,
    iconSize: Dp = 24.dp,
    tintOverride: Long? = null,
    contentDescription: String? = null
) {
    val style = LocalPadDeskStyle.current
    val (vector, defaultTint) = toolVisuals(tool, style.accentLight, style.neonGreen, style.folderAmber, style.textPrimary)
    val tint = tintOverride?.let { Color(it) } ?: defaultTint

    when (style.iconPack) {
        IconPackStyle.ORIGINAL -> {
            Box(modifier = modifier.size(containerSize), contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = vector,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(iconSize * 1.15f)
                )
            }
        }
        IconPackStyle.WIN11_ROUND -> {
            Box(
                modifier = modifier
                    .size(containerSize)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = if (style.isLight) 0.18f else 0.22f))
                    .border(1.dp, tint.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = vector,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        IconPackStyle.WIN10_FLAT -> {
            val shape = RoundedCornerShape(2.dp)
            Box(
                modifier = modifier
                    .size(containerSize)
                    .clip(shape)
                    .background(style.panelBg)
                    .border(1.dp, tint.copy(alpha = 0.7f), shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = vector,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        IconPackStyle.AERO_GLASS -> {
            val shape = RoundedCornerShape(10.dp)
            Box(
                modifier = modifier
                    .size(containerSize)
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.24f),
                                tint.copy(alpha = 0.22f),
                                style.windowBg.copy(alpha = 0.75f)
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.45f), shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = vector,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        IconPackStyle.PADDESK_NEON -> {
            val shape = RoundedCornerShape(10.dp)
            Box(
                modifier = modifier
                    .size(containerSize)
                    .clip(shape)
                    .background(style.panelBg.copy(alpha = 0.92f))
                    .border(1.dp, tint.copy(alpha = 0.75f), shape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = vector,
                    contentDescription = contentDescription,
                    tint = tint,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
    }
}

private fun toolVisuals(
    tool: SystemToolType,
    accentLight: Color,
    neonGreen: Color,
    folderAmber: Color,
    textPrimary: Color
): Pair<ImageVector, Color> = when (tool) {
    SystemToolType.DOCUMENTS -> Icons.Filled.Folder to folderAmber
    SystemToolType.CONTROL_PANEL -> Icons.Filled.Tune to accentLight
    SystemToolType.TERMINAL -> Icons.Filled.Terminal to neonGreen
    SystemToolType.TASK_MANAGER -> Icons.Filled.MonitorHeart to accentLight
    SystemToolType.ADRENO_GRAPHICS -> Icons.Filled.Memory to neonGreen
    SystemToolType.PERSONALIZE -> Icons.Filled.Palette to Color(0xFF8C7DFF)
    SystemToolType.SETTINGS -> Icons.Filled.Settings to textPrimary
}
