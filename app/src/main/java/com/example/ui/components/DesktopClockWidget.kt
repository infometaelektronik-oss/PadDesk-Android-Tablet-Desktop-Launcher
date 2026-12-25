package com.example.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClockStylePreset
import com.example.model.SystemStatus
import com.example.ui.theme.LocalPadDeskStyle

@Composable
fun DesktopClockWidget(
    status: SystemStatus,
    clockStyle: ClockStylePreset,
    modifier: Modifier = Modifier
) {
    val style = LocalPadDeskStyle.current
    val mainTime = when (clockStyle) {
        ClockStylePreset.DIGITAL_SECONDS -> status.time24Sec
        ClockStylePreset.TWELVE_HOUR -> status.time12
        else -> status.time24
    }
    AeroGlassBox(
        modifier = modifier,
        cornerRadius = 14.dp,
        backgroundColor = style.panelBg.copy(alpha = 0.70f),
        borderColor = style.borderActive.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = mainTime,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 36.sp),
                fontWeight = FontWeight.Bold,
                color = if (clockStyle == ClockStylePreset.NEON_DUAL) style.neonGreen else style.textPrimary
            )
            Text(
                text = "${status.dayShort} · ${status.dateText}",
                style = MaterialTheme.typography.labelMedium,
                color = style.accentLight
            )
        }
    }
}
