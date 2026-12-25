package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DesktopShortcut
import com.example.ui.theme.LocalPadDeskStyle

/**
 * Crisp glossy white/silver Android gamepad controller matching the user's attached icon
 * (`1798239257505_29e497cf.png`):
 * - Pearl-white sculpted chassis with subtle theme-synced ambient glow
 * - Frosted center touchpad with crisp Android head silhouette
 * - Sculpted 4-way rounded D-pad & twin analog thumbsticks
 * - Jewel-toned translucent glass buttons: Δ (amber), X (blue), B (red), A (green)
 */
@Composable
fun AndroidGamepadIcon(
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val style = LocalPadDeskStyle.current
    val accentGlow = style.accentLight

    Canvas(
        modifier = modifier
            .size(size)
            .let { m ->
                if (contentDescription != null) {
                    m.semantics { this.contentDescription = contentDescription }
                } else m
            }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Left & right top shoulder bumpers (L1 / R1)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))),
            topLeft = Offset(w * 0.14f, h * 0.16f),
            size = Size(w * 0.22f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8))),
            topLeft = Offset(w * 0.64f, h * 0.16f),
            size = Size(w * 0.22f, h * 0.12f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        // Sculpted ergonomic white/silver body silhouette
        val body = Path().apply {
            moveTo(w * 0.22f, h * 0.20f)
            lineTo(w * 0.78f, h * 0.20f)
            cubicTo(w * 0.90f, h * 0.20f, w * 0.96f, h * 0.44f, w * 0.94f, h * 0.72f)
            cubicTo(w * 0.92f, h * 0.88f, w * 0.80f, h * 0.91f, w * 0.72f, h * 0.79f)
            lineTo(w * 0.64f, h * 0.68f)
            lineTo(w * 0.36f, h * 0.68f)
            lineTo(w * 0.28f, h * 0.79f)
            cubicTo(w * 0.20f, h * 0.91f, w * 0.08f, h * 0.88f, w * 0.06f, h * 0.72f)
            cubicTo(w * 0.04f, h * 0.44f, w * 0.10f, h * 0.20f, w * 0.22f, h * 0.20f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFECF1F7),
                    Color(0xFFC9D5E4)
                )
            )
        )
        // Subtle theme-synced frosted bottom sheen
        drawPath(
            path = body,
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, Color.Transparent, accentGlow.copy(alpha = 0.20f))
            )
        )
        drawPath(
            path = body,
            color = Color(0xFF94A3B8).copy(alpha = 0.55f),
            style = Stroke(width = w * 0.016f, join = StrokeJoin.Round)
        )

        // Subtle sculpted grip crease lines
        drawLine(Color(0xFF94A3B8).copy(alpha = 0.38f), Offset(w * 0.09f, h * 0.56f), Offset(w * 0.22f, h * 0.46f), w * 0.012f, StrokeCap.Round)
        drawLine(Color(0xFF94A3B8).copy(alpha = 0.38f), Offset(w * 0.91f, h * 0.56f), Offset(w * 0.78f, h * 0.46f), w * 0.012f, StrokeCap.Round)

        // Frosted translucent center touchpad with soft sky/theme glow
        val pad = Path().apply {
            moveTo(w * 0.34f, h * 0.20f)
            lineTo(w * 0.66f, h * 0.20f)
            lineTo(w * 0.61f, h * 0.36f)
            quadraticTo(w * 0.50f, h * 0.39f, w * 0.39f, h * 0.36f)
            close()
        }
        drawPath(
            path = pad,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFFE0ECFA),
                    accentGlow.copy(alpha = 0.32f),
                    Color(0xFFDDE7F5)
                ),
                start = Offset(w * 0.34f, h * 0.20f),
                end = Offset(w * 0.66f, h * 0.38f)
            )
        )
        drawPath(pad, Color(0xFFFFFFFF).copy(alpha = 0.70f), style = Stroke(width = w * 0.012f))

        // Crisp Android head silhouette on the frosted touchpad
        val androidColor = Color(0xFF64748B).copy(alpha = 0.72f)
        drawLine(androidColor, Offset(w * 0.465f, h * 0.265f), Offset(w * 0.448f, h * 0.238f), w * 0.012f, StrokeCap.Round)
        drawLine(androidColor, Offset(w * 0.535f, h * 0.265f), Offset(w * 0.552f, h * 0.238f), w * 0.012f, StrokeCap.Round)
        drawArc(
            color = androidColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(w * 0.435f, h * 0.252f),
            size = Size(w * 0.13f, h * 0.11f)
        )
        drawCircle(Color(0xFFE6EEF8), radius = w * 0.008f, center = Offset(w * 0.474f, h * 0.285f))
        drawCircle(Color(0xFFE6EEF8), radius = w * 0.008f, center = Offset(w * 0.526f, h * 0.285f))

        // Center micro-buttons (View, Menu, Home pill)
        drawCircle(Color(0xFFCBD5E1), radius = w * 0.022f, center = Offset(w * 0.42f, h * 0.425f))
        drawCircle(Color(0xFF64748B).copy(alpha = 0.65f), radius = w * 0.022f, center = Offset(w * 0.42f, h * 0.425f), style = Stroke(w * 0.008f))
        drawCircle(Color(0xFFCBD5E1), radius = w * 0.022f, center = Offset(w * 0.58f, h * 0.425f))
        drawCircle(Color(0xFF64748B).copy(alpha = 0.65f), radius = w * 0.022f, center = Offset(w * 0.58f, h * 0.425f), style = Stroke(w * 0.008f))
        drawRoundRect(
            color = Color(0xFFF1F5F9),
            topLeft = Offset(w * 0.47f, h * 0.46f),
            size = Size(w * 0.06f, h * 0.024f),
            cornerRadius = CornerRadius(w * 0.012f, w * 0.012f)
        )
        drawRoundRect(
            color = Color(0xFF94A3B8).copy(alpha = 0.7f),
            topLeft = Offset(w * 0.47f, h * 0.46f),
            size = Size(w * 0.06f, h * 0.024f),
            cornerRadius = CornerRadius(w * 0.012f, w * 0.012f),
            style = Stroke(w * 0.007f)
        )

        // Left sculpted 4-way rounded D-pad
        drawDPadCap(Offset(w * 0.245f, h * 0.34f), w * 0.055f, h * 0.06f) // Up
        drawDPadCap(Offset(w * 0.245f, h * 0.455f), w * 0.055f, h * 0.06f) // Down
        drawDPadCap(Offset(w * 0.185f, h * 0.398f), w * 0.06f, h * 0.055f) // Left
        drawDPadCap(Offset(w * 0.305f, h * 0.398f), w * 0.06f, h * 0.055f) // Right

        // Twin analog thumbsticks
        drawThumbstick(Offset(w * 0.365f, h * 0.595f), w * 0.072f)
        drawThumbstick(Offset(w * 0.635f, h * 0.595f), w * 0.072f)

        // Jewel-toned translucent ABXY / Δ face buttons (matching reference colors!)
        drawJewelButton(Offset(w * 0.755f, h * 0.335f), w * 0.044f, Color(0xFFFBBF24), Color(0xFFD97706), "triangle")
        drawJewelButton(Offset(w * 0.690f, h * 0.400f), w * 0.044f, Color(0xFF60A5FA), Color(0xFF1D4ED8), "x")
        drawJewelButton(Offset(w * 0.820f, h * 0.400f), w * 0.044f, Color(0xFFF87171), Color(0xFFB91C1C), "b")
        drawJewelButton(Offset(w * 0.755f, h * 0.465f), w * 0.044f, Color(0xFF4ADE80), Color(0xFF15803D), "a")
    }
}

private fun DrawScope.drawDPadCap(center: Offset, cw: Float, ch: Float) {
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFCBD5E1), Color(0xFF94A3B8))),
        topLeft = Offset(center.x - cw / 2f, center.y - ch / 2f),
        size = Size(cw, ch),
        cornerRadius = CornerRadius(cw * 0.28f, cw * 0.28f)
    )
    drawRoundRect(
        color = Color(0xFF64748B).copy(alpha = 0.55f),
        topLeft = Offset(center.x - cw / 2f, center.y - ch / 2f),
        size = Size(cw, ch),
        cornerRadius = CornerRadius(cw * 0.28f, cw * 0.28f),
        style = Stroke(width = cw * 0.08f)
    )
}

private fun DrawScope.drawThumbstick(center: Offset, outerR: Float) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF94A3B8), Color(0xFFCBD5E1), Color(0xFFE2E8F0)),
            center = center,
            radius = outerR * 1.25f
        ),
        radius = outerR * 1.15f,
        center = center
    )
    drawCircle(color = Color(0xFF64748B), radius = outerR * 0.86f, center = center)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFE2E8F0), Color(0xFF94A3B8)),
            center = Offset(center.x - outerR * 0.15f, center.y - outerR * 0.15f),
            radius = outerR * 0.78f
        ),
        radius = outerR * 0.68f,
        center = center
    )
    drawCircle(
        color = Color(0xFF475569).copy(alpha = 0.45f),
        radius = outerR * 0.68f,
        center = center,
        style = Stroke(width = outerR * 0.09f)
    )
}

private fun DrawScope.drawJewelButton(
    center: Offset,
    r: Float,
    light: Color,
    dark: Color,
    glyph: String
) {
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(light, dark),
            center = Offset(center.x - r * 0.22f, center.y - r * 0.22f),
            radius = r * 1.35f
        ),
        radius = r,
        center = center
    )
    // Glossy glass highlight dot
    drawCircle(
        color = Color.White.copy(alpha = 0.48f),
        radius = r * 0.30f,
        center = Offset(center.x - r * 0.22f, center.y - r * 0.28f)
    )
    val sw = r * 0.18f
    when (glyph) {
        "triangle" -> {
            val tri = Path().apply {
                moveTo(center.x, center.y - r * 0.44f)
                lineTo(center.x + r * 0.42f, center.y + r * 0.32f)
                lineTo(center.x - r * 0.42f, center.y + r * 0.32f)
                close()
            }
            drawPath(tri, Color.White, style = Stroke(sw, join = StrokeJoin.Round))
        }
        "x" -> {
            val d = r * 0.32f
            drawLine(Color.White, Offset(center.x - d, center.y - d), Offset(center.x + d, center.y + d), sw, StrokeCap.Round)
            drawLine(Color.White, Offset(center.x + d, center.y - d), Offset(center.x - d, center.y + d), sw, StrokeCap.Round)
        }
        "b" -> {
            drawCircle(Color.White, radius = r * 0.34f, center = center, style = Stroke(sw))
        }
        "a" -> {
            val aPath = Path().apply {
                moveTo(center.x - r * 0.34f, center.y + r * 0.36f)
                lineTo(center.x, center.y - r * 0.38f)
                lineTo(center.x + r * 0.34f, center.y + r * 0.36f)
            }
            drawPath(aPath, Color.White, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawLine(Color.White, Offset(center.x - r * 0.18f, center.y + r * 0.12f), Offset(center.x + r * 0.18f, center.y + r * 0.12f), sw * 0.85f, StrokeCap.Round)
        }
    }
}

/**
 * Theme-synced frosted dark-slate `Oyunlar` folder icon matching `1798239323467_4fa4ab74.png`:
 * - Rounded folder back plate with top-left tab
 * - Up to 4 live fanned game thumbnails peeking out behind the frosted pocket
 * - Translucent front glass pocket with top specular rim, outlined gamepad glyph & "Oyunlar" engraving
 */
@Composable
fun FrostedGamesFolderIcon(
    games: List<DesktopShortcut> = emptyList(),
    size: Dp = 54.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val style = LocalPadDeskStyle.current
    val isTiny = size < 34.dp

    val backColorTop = if (style.isLight) Color(0xFF475C72) else Color(0xFF314459)
    val backColorBottom = if (style.isLight) Color(0xFF283748) else Color(0xFF192432)
    val pocketTop = if (style.isLight) Color(0xFF5D738C).copy(alpha = 0.78f) else Color(0xFF364A61).copy(alpha = 0.76f)
    val pocketBottom = if (style.isLight) Color(0xFF243242).copy(alpha = 0.92f) else Color(0xFF151E2A).copy(alpha = 0.92f)
    val icyTint = if (style.isLight) Color(0xFFEAF4FF) else Color(0xFFCDE6FA)

    BoxWithConstraints(
        modifier = modifier
            .size(size)
            .let { m ->
                if (contentDescription != null) {
                    m.semantics { this.contentDescription = contentDescription }
                } else m
            }
    ) {
        val boxW = maxWidth
        val boxH = maxHeight

        // Back folder plate with top-left tab
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val back = Path().apply {
                moveTo(w * 0.08f, h * 0.16f)
                quadraticTo(w * 0.08f, h * 0.08f, w * 0.16f, h * 0.08f)
                lineTo(w * 0.38f, h * 0.08f)
                lineTo(w * 0.47f, h * 0.18f)
                lineTo(w * 0.84f, h * 0.18f)
                quadraticTo(w * 0.92f, h * 0.18f, w * 0.92f, h * 0.26f)
                lineTo(w * 0.92f, h * 0.84f)
                quadraticTo(w * 0.92f, h * 0.92f, w * 0.84f, h * 0.92f)
                lineTo(w * 0.16f, h * 0.92f)
                quadraticTo(w * 0.08f, h * 0.92f, w * 0.08f, h * 0.84f)
                close()
            }
            drawPath(back, Brush.verticalGradient(listOf(backColorTop, backColorBottom)))
            drawPath(back, Color.White.copy(alpha = 0.16f), style = Stroke(width = w * 0.015f))
        }

        // Peeking fanned game thumbnails behind the frosted glass pocket
        val cardW = boxW * 0.25f
        val cardH = boxH * 0.34f
        val fallbackBrushes = listOf(
            listOf(Color(0xFF38BDF8), Color(0xFF1E3A8A)),
            listOf(Color(0xFF34D399), Color(0xFF065F46)),
            listOf(Color(0xFFF59E0B), Color(0xFF991B1B)),
            listOf(Color(0xFF94A3B8), Color(0xFF1E293B))
        )
        val angles = listOf(-10f, -3f, 3f, 10f)
        val xOffsets = listOf(-0.26f, -0.09f, 0.09f, 0.26f)
        val yOffsets = listOf(-0.18f, -0.22f, -0.22f, -0.18f)

        if (!isTiny) {
            for (i in 0 until 4) {
                val game = games.getOrNull(i)
                val bmp = game?.appIcon
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = boxW * xOffsets[i], y = boxH * yOffsets[i])
                        .width(cardW)
                        .height(cardH)
                        .rotate(angles[i])
                        .clip(RoundedCornerShape(boxW * 0.06f))
                        .background(Brush.verticalGradient(fallbackBrushes[i]))
                        .border(0.6.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(boxW * 0.06f))
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Translucent frosted front glass flap
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val flapTop = if (isTiny) h * 0.34f else h * 0.36f
            val front = Path().apply {
                moveTo(w * 0.04f, flapTop + h * 0.05f)
                quadraticTo(w * 0.04f, flapTop, w * 0.11f, flapTop)
                lineTo(w * 0.89f, flapTop)
                quadraticTo(w * 0.96f, flapTop, w * 0.96f, flapTop + h * 0.05f)
                lineTo(w * 0.91f, h * 0.86f)
                quadraticTo(w * 0.90f, h * 0.93f, w * 0.82f, h * 0.93f)
                lineTo(w * 0.18f, h * 0.93f)
                quadraticTo(w * 0.10f, h * 0.93f, w * 0.09f, h * 0.86f)
                close()
            }
            drawPath(front, Brush.verticalGradient(listOf(pocketTop, pocketBottom)))
            // Glossy glass top rim highlight
            drawLine(
                color = Color.White.copy(alpha = 0.34f),
                start = Offset(w * 0.10f, flapTop + h * 0.012f),
                end = Offset(w * 0.90f, flapTop + h * 0.012f),
                strokeWidth = w * 0.022f,
                cap = StrokeCap.Round
            )
            drawPath(front, style.accentLight.copy(alpha = 0.24f), style = Stroke(width = w * 0.015f))
        }

        // Engraved outlined gamepad icon + "Oyunlar" text inside the frosted flap
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = -(boxH * (if (isTiny) 0.16f else 0.11f))),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (isTiny) 0.dp else 1.dp)
        ) {
            OutlinedGamepadGlyph(
                color = icyTint,
                modifier = Modifier.size(width = boxW * 0.36f, height = boxH * 0.23f)
            )
            if (!isTiny && boxW >= 42.dp) {
                Text(
                    text = "Oyunlar",
                    color = icyTint,
                    fontSize = (boxW.value * 0.135f).coerceIn(6.5f, 11f).sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OutlinedGamepadGlyph(
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = Path().apply {
            moveTo(w * 0.22f, h * 0.16f)
            lineTo(w * 0.78f, h * 0.16f)
            cubicTo(w * 0.92f, h * 0.16f, w * 0.96f, h * 0.56f, w * 0.90f, h * 0.86f)
            cubicTo(w * 0.86f, h * 0.96f, w * 0.76f, h * 0.94f, w * 0.70f, h * 0.76f)
            lineTo(w * 0.64f, h * 0.62f)
            lineTo(w * 0.36f, h * 0.62f)
            lineTo(w * 0.30f, h * 0.76f)
            cubicTo(w * 0.24f, h * 0.94f, w * 0.14f, h * 0.96f, w * 0.10f, h * 0.86f)
            cubicTo(w * 0.04f, h * 0.56f, w * 0.08f, h * 0.16f, w * 0.22f, h * 0.16f)
            close()
        }
        drawPath(pad, color, style = Stroke(width = h * 0.11f, join = StrokeJoin.Round))
        // D-pad plus
        drawLine(color, Offset(w * 0.28f, h * 0.31f), Offset(w * 0.28f, h * 0.53f), h * 0.09f, StrokeCap.Round)
        drawLine(color, Offset(w * 0.20f, h * 0.42f), Offset(w * 0.36f, h * 0.42f), h * 0.09f, StrokeCap.Round)
        // Action buttons
        val r = h * 0.065f
        drawCircle(color, r, Offset(w * 0.72f, h * 0.31f))
        drawCircle(color, r, Offset(w * 0.64f, h * 0.42f))
        drawCircle(color, r, Offset(w * 0.80f, h * 0.42f))
        drawCircle(color, r, Offset(w * 0.72f, h * 0.53f))
    }
}
