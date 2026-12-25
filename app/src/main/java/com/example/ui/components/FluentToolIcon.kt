package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.SystemToolType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Multi-layered, crisp vector Fluent 3D Windows 11-style icons matching the user's attached
 * icon sheet (File Explorer yellow folder, Terminal `>_`, Paint 2D palette & brush, Defender
 * 4-quadrant blue shield, Layers isometric stack, metallic blue Settings gear, green game orb).
 * Zero bitmap memory overhead, razor sharp at 144 Hz on Xiaomi Mi Pad 6.
 */
@Composable
fun FluentToolIcon(
    tool: SystemToolType,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(size)
            .let { m ->
                if (contentDescription != null) {
                    m.semantics { this.contentDescription = contentDescription }
                } else m
            }
    ) {
        when (tool) {
            SystemToolType.DOCUMENTS -> drawFluentFolder()
            SystemToolType.TOOLS_FOLDER -> drawFluentLayers()
            SystemToolType.COMPUTER -> drawFluentMonitor()
            SystemToolType.NETWORK -> drawFluentNetworkGlobe()
            SystemToolType.RECYCLE_BIN -> drawFluentRecycleBin()
            SystemToolType.TERMINAL -> drawFluentTerminal()
            SystemToolType.SETTINGS -> drawFluentSettingsGear()
            SystemToolType.CONTROL_PANEL -> drawFluentControlPanel()
            SystemToolType.TASK_MANAGER -> drawFluentTaskManager()
            SystemToolType.ADRENO_GRAPHICS -> drawFluentGpuChip()
            SystemToolType.PERSONALIZE -> drawFluentPaintPalette()
            SystemToolType.GAME_MODE -> drawFluentGameOrb()
            SystemToolType.SYSTEM_UI -> drawFluentDefenderShield()
            SystemToolType.NOTIFICATIONS -> drawFluentBell()
            SystemToolType.APPS -> drawFluentAppsHub()
            SystemToolType.GAMES_FOLDER -> drawFluentGameOrb()
        }
    }
}

@Composable
fun FluentFolderIcon(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(size)
            .let { m ->
                if (contentDescription != null) m.semantics { this.contentDescription = contentDescription } else m
            }
    ) { drawFluentFolder() }
}

@Composable
fun FluentArchiveIcon(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(size)
            .let { m ->
                if (contentDescription != null) m.semantics { this.contentDescription = contentDescription } else m
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        // Rounded amber box with zipper stripe
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFB74D), Color(0xFFEA580C))),
            topLeft = Offset(w * 0.1f, h * 0.12f),
            size = Size(w * 0.8f, h * 0.76f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
        )
        drawRoundRect(
            color = Color(0xFFFFEDD5),
            topLeft = Offset(w * 0.42f, h * 0.12f),
            size = Size(w * 0.16f, h * 0.76f)
        )
        // Zipper teeth
        for (i in 0..4) {
            val y = h * (0.19f + i * 0.13f)
            drawRoundRect(
                color = Color(0xFF7C2D12),
                topLeft = Offset(w * (if (i % 2 == 0) 0.42f else 0.50f), y),
                size = Size(w * 0.08f, h * 0.06f),
                cornerRadius = CornerRadius(2f, 2f)
            )
        }
        drawRoundRect(
            color = Color(0xFFFFFFFF),
            topLeft = Offset(w * 0.40f, h * 0.54f),
            size = Size(w * 0.20f, h * 0.16f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
    }
}

@Composable
fun FluentDocumentIcon(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(size)
            .let { m ->
                if (contentDescription != null) m.semantics { this.contentDescription = contentDescription } else m
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val page = Path().apply {
            moveTo(w * 0.18f, h * 0.08f)
            lineTo(w * 0.66f, h * 0.08f)
            lineTo(w * 0.84f, h * 0.26f)
            lineTo(w * 0.84f, h * 0.90f)
            quadraticTo(w * 0.84f, h * 0.94f, w * 0.78f, h * 0.94f)
            lineTo(w * 0.22f, h * 0.94f)
            quadraticTo(w * 0.16f, h * 0.94f, w * 0.16f, h * 0.88f)
            lineTo(w * 0.16f, h * 0.14f)
            quadraticTo(w * 0.16f, h * 0.08f, w * 0.22f, h * 0.08f)
            close()
        }
        drawPath(
            path = page,
            brush = Brush.verticalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFDBEAFE)))
        )
        // Folded corner
        val fold = Path().apply {
            moveTo(w * 0.66f, h * 0.08f)
            lineTo(w * 0.66f, h * 0.26f)
            lineTo(w * 0.84f, h * 0.26f)
            close()
        }
        drawPath(fold, Color(0xFF93C5FD))
        // Clean lines
        for (i in 0..3) {
            val y = h * (0.42f + i * 0.12f)
            drawLine(
                color = if (i == 0) Color(0xFF0284C7) else Color(0xFF64748B),
                start = Offset(w * 0.28f, y),
                end = Offset(w * (if (i == 3) 0.56f else 0.72f), y),
                strokeWidth = w * 0.055f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Overlapping dual rounded-squares Task View glyph from Image 1 (placed next to the Search pill).
 */
@Composable
fun FluentTaskViewIcon(
    size: Dp = 24.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Canvas(
        modifier = modifier
            .size(size)
            .let { m ->
                if (contentDescription != null) m.semantics { this.contentDescription = contentDescription } else m
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        // Back dark-grey square (bottom-left)
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF94A3B8), Color(0xFF64748B))),
            topLeft = Offset(w * 0.12f, h * 0.26f),
            size = Size(w * 0.56f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
        // Front bright white/silver square (top-right)
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFFFFFFFF), Color(0xFFCBD5E1))),
            topLeft = Offset(w * 0.34f, h * 0.14f),
            size = Size(w * 0.54f, h * 0.58f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )
    }
}

// ---------- Individual Fluent 3D Icon Renderers ----------

private fun DrawScope.drawFluentFolder() {
    val w = size.width
    val h = size.height
    // Back tab plate
    val backTab = Path().apply {
        moveTo(w * 0.08f, h * 0.24f)
        quadraticTo(w * 0.08f, h * 0.16f, w * 0.16f, h * 0.16f)
        lineTo(w * 0.38f, h * 0.16f)
        lineTo(w * 0.46f, h * 0.26f)
        lineTo(w * 0.84f, h * 0.26f)
        quadraticTo(w * 0.92f, h * 0.26f, w * 0.92f, h * 0.34f)
        lineTo(w * 0.92f, h * 0.80f)
        quadraticTo(w * 0.92f, h * 0.88f, w * 0.84f, h * 0.88f)
        lineTo(w * 0.16f, h * 0.88f)
        quadraticTo(w * 0.08f, h * 0.88f, w * 0.08f, h * 0.80f)
        close()
    }
    drawPath(backTab, Brush.verticalGradient(listOf(Color(0xFFF5B718), Color(0xFFD98A00))))

    // Inner sky-blue peeking band (exact File Explorer.ico detail!)
    drawRoundRect(
        color = Color(0xFFF8FAFC),
        topLeft = Offset(w * 0.13f, h * 0.30f),
        size = Size(w * 0.74f, h * 0.14f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF0078D4), Color(0xFF28B5F5))),
        topLeft = Offset(w * 0.18f, h * 0.62f),
        size = Size(w * 0.64f, h * 0.26f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )

    // Front golden rounded flap
    val front = Path().apply {
        moveTo(w * 0.08f, h * 0.42f)
        lineTo(w * 0.42f, h * 0.42f)
        lineTo(w * 0.50f, h * 0.34f)
        lineTo(w * 0.84f, h * 0.34f)
        quadraticTo(w * 0.92f, h * 0.34f, w * 0.92f, h * 0.42f)
        lineTo(w * 0.92f, h * 0.78f)
        quadraticTo(w * 0.92f, h * 0.86f, w * 0.84f, h * 0.86f)
        lineTo(w * 0.16f, h * 0.86f)
        quadraticTo(w * 0.08f, h * 0.86f, w * 0.08f, h * 0.78f)
        close()
    }
    drawPath(front, Brush.verticalGradient(listOf(Color(0xFFFFDE67), Color(0xFFF4B41A))))
    // Soft blue bottom lip (File Explorer.ico handle bar)
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8))),
        topLeft = Offset(w * 0.24f, h * 0.56f),
        size = Size(w * 0.52f, h * 0.30f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawRoundRect(
        color = Color(0xFF0C4A6E).copy(alpha = 0.16f),
        topLeft = Offset(w * 0.08f, h * 0.81f),
        size = Size(w * 0.84f, h * 0.05f),
        cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
    )
}

private fun DrawScope.drawFluentLayers() {
    val w = size.width
    val h = size.height
    fun diamond(cy: Float, colors: List<Color>) {
        val p = Path().apply {
            moveTo(w * 0.5f, h * (cy - 0.17f))
            lineTo(w * 0.88f, h * cy)
            lineTo(w * 0.5f, h * (cy + 0.17f))
            lineTo(w * 0.12f, h * cy)
            close()
        }
        drawPath(p, Brush.linearGradient(colors, start = Offset(w * 0.15f, h * (cy - 0.12f)), end = Offset(w * 0.85f, h * (cy + 0.12f))))
    }
    diamond(0.70f, listOf(Color(0xFF1D4ED8), Color(0xFF0284C7)))
    diamond(0.50f, listOf(Color(0xFF0EA5E9), Color(0xFF22D3EE)))
    diamond(0.30f, listOf(Color(0xFF4ADE80), Color(0xFF10B981)))
}

private fun DrawScope.drawFluentTerminal() {
    val w = size.width
    val h = size.height
    // Main charcoal window
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF3E4145), Color(0xFF232528))),
        topLeft = Offset(w * 0.08f, h * 0.14f),
        size = Size(w * 0.84f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
    )
    // Title bar tab strip (exact Terminal.ico look)
    drawRoundRect(
        color = Color(0xFF5A5E63),
        topLeft = Offset(w * 0.08f, h * 0.14f),
        size = Size(w * 0.84f, h * 0.16f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    drawRect(color = Color(0xFF7D8287), topLeft = Offset(w * 0.08f, h * 0.14f), size = Size(w * 0.28f, h * 0.16f))
    drawRect(color = Color(0xFF4D5156), topLeft = Offset(w * 0.36f, h * 0.14f), size = Size(w * 0.28f, h * 0.16f))
    // Crisp white prompt chevron `>` and underscore `_`
    val chevron = Path().apply {
        moveTo(w * 0.24f, h * 0.44f)
        lineTo(w * 0.44f, h * 0.56f)
        lineTo(w * 0.24f, h * 0.68f)
    }
    drawPath(chevron, Color(0xFFF1F5F9), style = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawLine(
        color = Color(0xFFF1F5F9),
        start = Offset(w * 0.50f, h * 0.69f),
        end = Offset(w * 0.74f, h * 0.69f),
        strokeWidth = w * 0.085f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawFluentSettingsGear() {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val outerR = w * 0.44f
    val innerR = w * 0.32f
    val teeth = 8
    val gearPath = Path()
    for (i in 0 until teeth * 2) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = (i * PI / teeth) - PI / 2
        val angleNext = ((i + 0.62) * PI / teeth) - PI / 2
        val x1 = cx + (cos(angle) * r).toFloat()
        val y1 = cy + (sin(angle) * r).toFloat()
        val x2 = cx + (cos(angleNext) * r).toFloat()
        val y2 = cy + (sin(angleNext) * r).toFloat()
        if (i == 0) gearPath.moveTo(x1, y1) else gearPath.lineTo(x1, y1)
        gearPath.lineTo(x2, y2)
    }
    gearPath.close()
    drawPath(
        gearPath,
        Brush.verticalGradient(listOf(Color(0xFFB6C6DB), Color(0xFF6B809A)))
    )
    // Inner dark bezel ring (Image 1 Windows 11 Settings gear!)
    drawCircle(color = Color(0xFF1E2D45), radius = w * 0.22f, center = Offset(cx, cy))
    // Bright blue core
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF6EC8FF), Color(0xFF0078D4)), center = Offset(cx - w * 0.04f, cy - h * 0.04f), radius = w * 0.16f),
        radius = w * 0.14f,
        center = Offset(cx, cy)
    )
}

private fun DrawScope.drawFluentMonitor() {
    val w = size.width
    val h = size.height
    // Stand stem & base
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF94A3B8), Color(0xFF475569))),
        topLeft = Offset(w * 0.42f, h * 0.66f),
        size = Size(w * 0.16f, h * 0.16f),
        cornerRadius = CornerRadius(4f, 4f)
    )
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(Color(0xFF64748B), Color(0xFFCBD5E1), Color(0xFF64748B))),
        topLeft = Offset(w * 0.24f, h * 0.80f),
        size = Size(w * 0.52f, h * 0.09f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    // Outer bezel
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF475569), Color(0xFF1E293B))),
        topLeft = Offset(w * 0.08f, h * 0.14f),
        size = Size(w * 0.84f, h * 0.56f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    // Glowing blue Windows screen
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(Color(0xFF4FD1FF), Color(0xFF0078D4), Color(0xFF004578)),
            start = Offset(w * 0.14f, h * 0.18f),
            end = Offset(w * 0.86f, h * 0.66f)
        ),
        topLeft = Offset(w * 0.13f, h * 0.19f),
        size = Size(w * 0.74f, h * 0.46f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    // Gloss sheen highlight
    val sheen = Path().apply {
        moveTo(w * 0.13f, h * 0.19f)
        lineTo(w * 0.62f, h * 0.19f)
        lineTo(w * 0.34f, h * 0.65f)
        lineTo(w * 0.13f, h * 0.65f)
        close()
    }
    drawPath(sheen, Color.White.copy(alpha = 0.18f))
}

private fun DrawScope.drawFluentNetworkGlobe() {
    val w = size.width
    val h = size.height
    val c = Offset(w / 2f, h / 2f)
    val r = w * 0.40f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF67E8F9), Color(0xFF0284C7), Color(0xFF075985)),
            center = Offset(w * 0.36f, h * 0.34f),
            radius = r * 1.4f
        ),
        radius = r,
        center = c
    )
    val stroke = Stroke(width = w * 0.045f)
    drawOval(Color.White.copy(alpha = 0.72f), Offset(w * 0.30f, h * 0.10f), Size(w * 0.40f, h * 0.80f), style = stroke)
    drawLine(Color.White.copy(alpha = 0.72f), Offset(w * 0.12f, h * 0.50f), Offset(w * 0.88f, h * 0.50f), strokeWidth = w * 0.045f)
    drawLine(Color.White.copy(alpha = 0.52f), Offset(w * 0.19f, h * 0.30f), Offset(w * 0.81f, h * 0.30f), strokeWidth = w * 0.035f)
    drawLine(Color.White.copy(alpha = 0.52f), Offset(w * 0.19f, h * 0.70f), Offset(w * 0.81f, h * 0.70f), strokeWidth = w * 0.035f)
}

private fun DrawScope.drawFluentRecycleBin() {
    val w = size.width
    val h = size.height
    // Glass bin trapezoid
    val body = Path().apply {
        moveTo(w * 0.22f, h * 0.22f)
        lineTo(w * 0.78f, h * 0.22f)
        lineTo(w * 0.70f, h * 0.86f)
        quadraticTo(w * 0.69f, h * 0.90f, w * 0.63f, h * 0.90f)
        lineTo(w * 0.37f, h * 0.90f)
        quadraticTo(w * 0.31f, h * 0.90f, w * 0.30f, h * 0.86f)
        close()
    }
    drawPath(body, Brush.horizontalGradient(listOf(Color(0xFF94A3B8), Color(0xFFE2E8F0), Color(0xFF64748B))))
    // Vertical frosted ribs
    for (fx in listOf(0.38f, 0.50f, 0.62f)) {
        drawLine(Color(0xFF475569).copy(alpha = 0.45f), Offset(w * fx, h * 0.32f), Offset(w * (0.5f + (fx - 0.5f) * 0.78f), h * 0.82f), strokeWidth = w * 0.045f, cap = StrokeCap.Round)
    }
    // Glossy oval rim
    drawOval(
        brush = Brush.verticalGradient(listOf(Color(0xFFE0F2FE), Color(0xFF93C5FD))),
        topLeft = Offset(w * 0.20f, h * 0.14f),
        size = Size(w * 0.60f, h * 0.16f)
    )
    drawOval(
        color = Color(0xFF1E3A5F).copy(alpha = 0.45f),
        topLeft = Offset(w * 0.27f, h * 0.17f),
        size = Size(w * 0.46f, h * 0.10f)
    )
}

private fun DrawScope.drawFluentControlPanel() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF0369A1))),
        topLeft = Offset(w * 0.10f, h * 0.12f),
        size = Size(w * 0.80f, h * 0.76f),
        cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
    )
    val rows = listOf(0.32f to 0.62f, 0.50f to 0.36f, 0.68f to 0.56f)
    rows.forEach { (ry, kx) ->
        drawLine(Color.White.copy(alpha = 0.42f), Offset(w * 0.22f, h * ry), Offset(w * 0.78f, h * ry), strokeWidth = h * 0.07f, cap = StrokeCap.Round)
        drawCircle(Color.White, radius = w * 0.095f, center = Offset(w * kx, h * ry))
        drawCircle(Color(0xFF0284C7), radius = w * 0.045f, center = Offset(w * kx, h * ry))
    }
}

private fun DrawScope.drawFluentTaskManager() {
    val w = size.width
    val h = size.height
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF1E3A5F), Color(0xFF0F172A))),
        topLeft = Offset(w * 0.08f, h * 0.14f),
        size = Size(w * 0.84f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
    )
    drawRoundRect(
        color = Color(0xFF38BDF8).copy(alpha = 0.35f),
        topLeft = Offset(w * 0.08f, h * 0.14f),
        size = Size(w * 0.84f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
        style = Stroke(width = w * 0.03f)
    )
    val pulse = Path().apply {
        moveTo(w * 0.16f, h * 0.56f)
        lineTo(w * 0.30f, h * 0.56f)
        lineTo(w * 0.40f, h * 0.30f)
        lineTo(w * 0.52f, h * 0.70f)
        lineTo(w * 0.62f, h * 0.44f)
        lineTo(w * 0.70f, h * 0.56f)
        lineTo(w * 0.84f, h * 0.56f)
    }
    drawPath(
        pulse,
        Brush.horizontalGradient(listOf(Color(0xFF38BDF8), Color(0xFF4ADE80))),
        style = Stroke(width = w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawFluentGpuChip() {
    val w = size.width
    val h = size.height
    // Pins
    for (p in listOf(0.30f, 0.50f, 0.70f)) {
        drawLine(Color(0xFF94A3B8), Offset(w * p, h * 0.08f), Offset(w * p, h * 0.92f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
        drawLine(Color(0xFF94A3B8), Offset(w * 0.08f, h * p), Offset(w * 0.92f, h * p), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
    }
    // Chip PCB
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF22C55E), Color(0xFF15803D))),
        topLeft = Offset(w * 0.18f, h * 0.18f),
        size = Size(w * 0.64f, h * 0.64f),
        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
    )
    // Silicon core
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF0EA5E9))),
        topLeft = Offset(w * 0.30f, h * 0.30f),
        size = Size(w * 0.40f, h * 0.40f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
}

private fun DrawScope.drawFluentPaintPalette() {
    val w = size.width
    val h = size.height
    // Sky-blue painter's palette (exact Paint 2D.ico!)
    drawCircle(
        brush = Brush.radialGradient(listOf(Color(0xFF4FC3F7), Color(0xFF0288D1)), center = Offset(w * 0.38f, h * 0.32f), radius = w * 0.65f),
        radius = w * 0.41f,
        center = Offset(w * 0.46f, h * 0.52f)
    )
    // Paint dots
    drawCircle(Color(0xFFFACC15), radius = w * 0.08f, center = Offset(w * 0.24f, h * 0.56f))
    drawCircle(Color(0xFFF97316), radius = w * 0.08f, center = Offset(w * 0.34f, h * 0.30f))
    drawCircle(Color(0xFF4ADE80), radius = w * 0.08f, center = Offset(w * 0.56f, h * 0.28f))
    drawCircle(Color(0xFFEC4899), radius = w * 0.075f, center = Offset(w * 0.38f, h * 0.74f))
    // Diagonal sleek brush
    rotate(degrees = 24f, pivot = Offset(w * 0.74f, h * 0.52f)) {
        drawRoundRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(w * 0.68f, h * 0.14f),
            size = Size(w * 0.13f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF94A3B8), Color(0xFF475569))),
            topLeft = Offset(w * 0.66f, h * 0.64f),
            size = Size(w * 0.17f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
        )
    }
}

private fun DrawScope.drawFluentGameOrb() {
    val w = size.width
    val h = size.height
    val c = Offset(w / 2f, h / 2f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF4ADE80), Color(0xFF16A34A), Color(0xFF14532D)),
            center = Offset(w * 0.35f, h * 0.32f),
            radius = w * 0.58f
        ),
        radius = w * 0.42f,
        center = c
    )
    val arc1 = Path().apply {
        moveTo(w * 0.24f, h * 0.30f)
        quadraticTo(w * 0.50f, h * 0.48f, w * 0.76f, h * 0.70f)
    }
    val arc2 = Path().apply {
        moveTo(w * 0.76f, h * 0.30f)
        quadraticTo(w * 0.50f, h * 0.48f, w * 0.24f, h * 0.70f)
    }
    drawPath(arc1, Color.White, style = Stroke(width = w * 0.085f, cap = StrokeCap.Round))
    drawPath(arc2, Color.White, style = Stroke(width = w * 0.085f, cap = StrokeCap.Round))
}

private fun DrawScope.drawFluentDefenderShield() {
    val w = size.width
    val h = size.height
    // Left-top quadrant
    val tl = Path().apply {
        moveTo(w * 0.50f, h * 0.08f)
        lineTo(w * 0.12f, h * 0.20f)
        lineTo(w * 0.12f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.50f)
        close()
    }
    // Right-top quadrant
    val tr = Path().apply {
        moveTo(w * 0.50f, h * 0.08f)
        lineTo(w * 0.88f, h * 0.20f)
        lineTo(w * 0.88f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.50f)
        close()
    }
    // Left-bottom quadrant
    val bl = Path().apply {
        moveTo(w * 0.12f, h * 0.50f)
        quadraticTo(w * 0.14f, h * 0.78f, w * 0.50f, h * 0.92f)
        lineTo(w * 0.50f, h * 0.50f)
        close()
    }
    // Right-bottom quadrant
    val br = Path().apply {
        moveTo(w * 0.88f, h * 0.50f)
        quadraticTo(w * 0.86f, h * 0.78f, w * 0.50f, h * 0.92f)
        lineTo(w * 0.50f, h * 0.50f)
        close()
    }
    drawPath(tl, Color(0xFF29B6F6))
    drawPath(tr, Color(0xFF81D4FA))
    drawPath(bl, Color(0xFF01579B))
    drawPath(br, Color(0xFF0288D1))
}

private fun DrawScope.drawFluentBell() {
    val w = size.width
    val h = size.height
    drawCircle(Color(0xFFD97706), radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.82f))
    val bell = Path().apply {
        moveTo(w * 0.50f, h * 0.14f)
        quadraticTo(w * 0.78f, h * 0.16f, w * 0.78f, h * 0.50f)
        lineTo(w * 0.86f, h * 0.74f)
        lineTo(w * 0.14f, h * 0.74f)
        lineTo(w * 0.22f, h * 0.50f)
        quadraticTo(w * 0.22f, h * 0.16f, w * 0.50f, h * 0.14f)
        close()
    }
    drawPath(bell, Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFF59E0B))))
    drawCircle(Color(0xFFFEF08A), radius = w * 0.06f, center = Offset(w * 0.50f, h * 0.14f))
}

private fun DrawScope.drawFluentAppsHub() {
    val w = size.width
    val h = size.height
    // Green Android head sitting cleanly above the blue app grid (exact top-left icon in reference!)
    val headColor = Color(0xFF3DDC84)
    val strokeW = w * 0.055f
    drawLine(
        color = headColor,
        start = Offset(w * 0.36f, h * 0.24f),
        end = Offset(w * 0.28f, h * 0.10f),
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )
    drawLine(
        color = headColor,
        start = Offset(w * 0.64f, h * 0.24f),
        end = Offset(w * 0.72f, h * 0.10f),
        strokeWidth = strokeW,
        cap = StrokeCap.Round
    )
    drawArc(
        brush = Brush.verticalGradient(listOf(Color(0xFF5AF0A0), Color(0xFF2CC56F))),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.20f, h * 0.16f),
        size = Size(w * 0.60f, h * 0.44f)
    )
    drawCircle(Color(0xFF0E1D2B), radius = w * 0.042f, center = Offset(w * 0.38f, h * 0.30f))
    drawCircle(Color(0xFF0E1D2B), radius = w * 0.042f, center = Offset(w * 0.62f, h * 0.30f))

    // Blue rounded 3x3 app grid plate underneath
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7))),
        topLeft = Offset(w * 0.14f, h * 0.42f),
        size = Size(w * 0.72f, h * 0.50f),
        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
    )
    val cellW = w * 0.16f
    val cellH = h * 0.10f
    val gapX = w * 0.055f
    val gapY = h * 0.05f
    val startX = w * 0.205f
    val startY = h * 0.475f
    for (row in 0..2) {
        for (col in 0..2) {
            val alpha = if ((row + col) % 2 == 0) 0.36f else 0.22f
            drawRoundRect(
                color = Color(0xFF042642).copy(alpha = alpha),
                topLeft = Offset(startX + col * (cellW + gapX), startY + row * (cellH + gapY)),
                size = Size(cellW, cellH),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
        }
    }
}

