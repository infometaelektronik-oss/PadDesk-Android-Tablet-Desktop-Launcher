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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.SystemToolType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class GlossyVariant {
    /** Attachment 1: Deep saturated royal-blue, navy, emerald-teal & vivid purple glossy 3D */
    VIVID_GLASS,
    /** Attachment 2: Airy pastel sky-blue, pearl-white, soft lavender & matte frosted silver */
    SOFT_FROST
}

private data class GlossyPalette(
    val gearLight: Color,
    val gearDark: Color,
    val gearRing: Color,
    val folderBack: Color,
    val folderFrontTop: Color,
    val folderFrontBot: Color,
    val blueTop: Color,
    val blueBot: Color,
    val cyanAccent: Color,
    val androidTop: Color,
    val androidBot: Color,
    val purpleTop: Color,
    val purpleBot: Color,
    val termBezelTop: Color,
    val termBezelBot: Color,
    val termScreen: Color,
    val termGlyph: Color,
    val checkGreen: Color,
    val paperFill: Color,
    val paperLine: Color,
    val shieldTop: Color,
    val shieldBot: Color,
    val sunTop: Color,
    val sunBot: Color,
    val amberTop: Color,
    val amberBot: Color
)

private fun paletteFor(variant: GlossyVariant): GlossyPalette = when (variant) {
    GlossyVariant.VIVID_GLASS -> GlossyPalette(
        gearLight = Color(0xFFB3C7DC),
        gearDark = Color(0xFF435972),
        gearRing = Color(0xFF1F3248),
        folderBack = Color(0xFF112948),
        folderFrontTop = Color(0xFF28558B),
        folderFrontBot = Color(0xFF0A1D36),
        blueTop = Color(0xFF1995FF),
        blueBot = Color(0xFF0048CC),
        cyanAccent = Color(0xFF1CD4FF),
        androidTop = Color(0xFF1ED6A8),
        androidBot = Color(0xFF059669),
        purpleTop = Color(0xFF9333EA),
        purpleBot = Color(0xFF5B21B6),
        termBezelTop = Color(0xFF94A3B8),
        termBezelBot = Color(0xFF475569),
        termScreen = Color(0xFF0B1626),
        termGlyph = Color(0xFFF8FAFC),
        checkGreen = Color(0xFF16A34A),
        paperFill = Color(0xFFEAF2FC),
        paperLine = Color(0xFF7B95B2),
        shieldTop = Color(0xFF2F8BFF),
        shieldBot = Color(0xFF0046B8),
        sunTop = Color(0xFFFDE047),
        sunBot = Color(0xFFF59E0B),
        amberTop = Color(0xFFFBBF24),
        amberBot = Color(0xFFEA580C)
    )
    GlossyVariant.SOFT_FROST -> GlossyPalette(
        gearLight = Color(0xFFD5E0EC),
        gearDark = Color(0xFF7E92A8),
        gearRing = Color(0xFF4F647B),
        folderBack = Color(0xFF5A799B),
        folderFrontTop = Color(0xFF83A4C8),
        folderFrontBot = Color(0xFF3E5A7B),
        blueTop = Color(0xFF6BB7FF),
        blueBot = Color(0xFF2D76D6),
        cyanAccent = Color(0xFF7FE4F8),
        androidTop = Color(0xFF77C8F6),
        androidBot = Color(0xFF3A84D6),
        purpleTop = Color(0xFFC084FC),
        purpleBot = Color(0xFF818CF8),
        termBezelTop = Color(0xFFD5E0EC),
        termBezelBot = Color(0xFF8EA2B8),
        termScreen = Color(0xFF283A52),
        termGlyph = Color(0xFFF1F5F9),
        checkGreen = Color(0xFF34D399),
        paperFill = Color(0xFFF4F8FD),
        paperLine = Color(0xFF9EB4CC),
        shieldTop = Color(0xFF89C4FF),
        shieldBot = Color(0xFF3B82D6),
        sunTop = Color(0xFFFEF08A),
        sunBot = Color(0xFFFBBF24),
        amberTop = Color(0xFFFDE68A),
        amberBot = Color(0xFFF59E0B)
    )
}

@Composable
fun GlossySuiteIcon(
    tool: SystemToolType,
    variant: GlossyVariant,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val pal = paletteFor(variant)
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
            SystemToolType.SETTINGS -> drawGlossyGear(pal)
            SystemToolType.DOCUMENTS -> drawGlossyOpenFolder(pal, amberTab = false)
            SystemToolType.TOOLS_FOLDER -> drawGlossyClipboard(pal)
            SystemToolType.COMPUTER -> drawGlossyAndroidGear(pal)
            SystemToolType.NETWORK -> drawGlossyWifi(pal)
            SystemToolType.RECYCLE_BIN -> drawGlossyRecycle(pal)
            SystemToolType.CONTROL_PANEL -> drawGlossyAndroidGear(pal)
            SystemToolType.TERMINAL -> drawGlossyTerminal(pal)
            SystemToolType.TASK_MANAGER -> drawGlossyClipboard(pal)
            SystemToolType.ADRENO_GRAPHICS -> drawGlossyOpticalDisc(pal)
            SystemToolType.PERSONALIZE -> drawGlossyGallery(pal)
            SystemToolType.GAME_MODE -> drawGlossyGamepad(pal)
            SystemToolType.GAMES_FOLDER -> drawGlossyOpenFolder(pal, amberTab = true)
            SystemToolType.SYSTEM_UI -> drawGlossyPadlockShield(pal)
            SystemToolType.NOTIFICATIONS -> drawGlossyChatBubbles(pal)
            SystemToolType.APPS -> drawGlossyAndroidSync(pal)
        }
    }
}

@Composable
fun GlossyFolderIcon(
    variant: GlossyVariant,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val pal = paletteFor(variant)
    Canvas(
        modifier = modifier
            .size(size)
            .let { m ->
                if (contentDescription != null) m.semantics { this.contentDescription = contentDescription } else m
            }
    ) { drawGlossyOpenFolder(pal, amberTab = false) }
}

@Composable
fun GlossyArchiveIcon(
    variant: GlossyVariant,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val pal = paletteFor(variant)
    Canvas(
        modifier = modifier
            .size(size)
            .let { m ->
                if (contentDescription != null) m.semantics { this.contentDescription = contentDescription } else m
            }
    ) { drawGlossyUploadCloud(pal) }
}

@Composable
fun GlossyDocumentIcon(
    variant: GlossyVariant,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val pal = paletteFor(variant)
    Canvas(
        modifier = modifier
            .size(size)
            .let { m ->
                if (contentDescription != null) m.semantics { this.contentDescription = contentDescription } else m
            }
    ) { drawGlossyNote(pal) }
}

// ---------- Vector Icon Renderers ----------

private fun DrawScope.drawGlossyGear(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val outerR = w * 0.44f
    val innerR = w * 0.32f
    val teeth = 8
    val gear = Path()
    for (i in 0 until teeth * 2) {
        val r = if (i % 2 == 0) outerR else innerR
        val a1 = (i * PI / teeth) - PI / 2
        val a2 = ((i + 0.58) * PI / teeth) - PI / 2
        val x1 = cx + (cos(a1) * r).toFloat()
        val y1 = cy + (sin(a1) * r).toFloat()
        val x2 = cx + (cos(a2) * r).toFloat()
        val y2 = cy + (sin(a2) * r).toFloat()
        if (i == 0) gear.moveTo(x1, y1) else gear.lineTo(x1, y1)
        gear.lineTo(x2, y2)
    }
    gear.close()
    drawPath(gear, Brush.verticalGradient(listOf(p.gearLight, p.gearDark)))
    drawCircle(p.gearRing, radius = w * 0.25f, center = Offset(cx, cy))
    drawCircle(
        brush = Brush.verticalGradient(listOf(p.gearLight, p.gearDark)),
        radius = w * 0.19f,
        center = Offset(cx, cy)
    )
    drawCircle(Color.White.copy(alpha = 0.85f), radius = w * 0.12f, center = Offset(cx, cy))
}

private fun DrawScope.drawGlossyOpenFolder(p: GlossyPalette, amberTab: Boolean) {
    val w = size.width
    val h = size.height
    // Back plate with tab
    val back = Path().apply {
        moveTo(w * 0.10f, h * 0.22f)
        quadraticTo(w * 0.10f, h * 0.16f, w * 0.18f, h * 0.16f)
        lineTo(w * 0.38f, h * 0.16f)
        lineTo(w * 0.46f, h * 0.26f)
        lineTo(w * 0.80f, h * 0.26f)
        quadraticTo(w * 0.86f, h * 0.26f, w * 0.86f, h * 0.34f)
        lineTo(w * 0.86f, h * 0.80f)
        lineTo(w * 0.10f, h * 0.80f)
        close()
    }
    drawPath(back, p.folderBack)

    // Crisp sheets peeking out inside folder
    drawRoundRect(
        color = p.paperFill,
        topLeft = Offset(w * 0.19f, h * 0.29f),
        size = Size(w * 0.56f, h * 0.32f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawLine(p.paperLine, Offset(w * 0.27f, h * 0.38f), Offset(w * 0.65f, h * 0.38f), w * 0.04f, StrokeCap.Round)
    drawLine(p.paperLine, Offset(w * 0.27f, h * 0.47f), Offset(w * 0.56f, h * 0.47f), w * 0.04f, StrokeCap.Round)

    // Tilted open front flap (exact signature silhouette from sheets!)
    val front = Path().apply {
        moveTo(w * 0.16f, h * 0.44f)
        lineTo(w * 0.90f, h * 0.44f)
        lineTo(w * 0.82f, h * 0.82f)
        quadraticTo(w * 0.80f, h * 0.86f, w * 0.74f, h * 0.86f)
        lineTo(w * 0.14f, h * 0.86f)
        quadraticTo(w * 0.08f, h * 0.86f, w * 0.09f, h * 0.80f)
        close()
    }
    drawPath(front, Brush.verticalGradient(listOf(p.folderFrontTop, p.folderFrontBot)))
    drawLine(
        color = if (amberTab) p.amberTop else Color.White.copy(alpha = 0.28f),
        start = Offset(w * 0.19f, h * 0.455f),
        end = Offset(w * 0.86f, h * 0.455f),
        strokeWidth = w * 0.025f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawGlossyAndroidGear(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    val bodyBrush = Brush.verticalGradient(listOf(p.androidTop, p.androidBot))

    // Antennas
    drawLine(p.androidTop, Offset(w * 0.34f, h * 0.26f), Offset(w * 0.24f, h * 0.12f), w * 0.045f, StrokeCap.Round)
    drawLine(p.androidTop, Offset(w * 0.56f, h * 0.26f), Offset(w * 0.66f, h * 0.12f), w * 0.045f, StrokeCap.Round)
    // Head dome
    drawArc(
        brush = bodyBrush,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(w * 0.22f, h * 0.20f),
        size = Size(w * 0.46f, h * 0.34f)
    )
    drawCircle(Color.White, w * 0.032f, Offset(w * 0.36f, h * 0.30f))
    drawCircle(Color.White, w * 0.032f, Offset(w * 0.54f, h * 0.30f))
    // Body + arms + legs
    drawRoundRect(bodyBrush, Offset(w * 0.22f, h * 0.40f), Size(w * 0.46f, h * 0.32f), CornerRadius(w * 0.08f, w * 0.08f))
    drawRoundRect(bodyBrush, Offset(w * 0.10f, h * 0.41f), Size(w * 0.09f, h * 0.26f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(bodyBrush, Offset(w * 0.71f, h * 0.41f), Size(w * 0.09f, h * 0.26f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(bodyBrush, Offset(w * 0.30f, h * 0.70f), Size(w * 0.10f, h * 0.18f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(bodyBrush, Offset(w * 0.50f, h * 0.70f), Size(w * 0.10f, h * 0.18f), CornerRadius(w * 0.05f, w * 0.05f))

    // Small metallic gear overlay bottom-right
    val gx = w * 0.72f
    val gy = h * 0.72f
    val gr = w * 0.20f
    drawCircle(Brush.verticalGradient(listOf(p.gearLight, p.gearDark)), radius = gr, center = Offset(gx, gy))
    drawCircle(Color.White, radius = gr * 0.42f, center = Offset(gx, gy))
}

private fun DrawScope.drawGlossyWifi(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    val b = Brush.verticalGradient(listOf(p.blueTop, p.blueBot))
    val sw = w * 0.095f
    drawArc(b, 222f, 96f, false, Offset(w * 0.08f, h * 0.18f), Size(w * 0.84f, h * 0.84f), style = Stroke(sw, cap = StrokeCap.Round))
    drawArc(b, 222f, 96f, false, Offset(w * 0.22f, h * 0.34f), Size(w * 0.56f, h * 0.56f), style = Stroke(sw, cap = StrokeCap.Round))
    drawArc(b, 222f, 96f, false, Offset(w * 0.35f, h * 0.50f), Size(w * 0.30f, h * 0.30f), style = Stroke(sw, cap = StrokeCap.Round))
    drawCircle(b, radius = w * 0.08f, center = Offset(w * 0.50f, h * 0.76f))
}

private fun DrawScope.drawGlossyChatBubbles(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    // Back cyan speech bubble
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(p.cyanAccent, p.blueTop)),
        topLeft = Offset(w * 0.34f, h * 0.34f),
        size = Size(w * 0.54f, h * 0.40f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
    )
    // Front blue-purple speech bubble
    drawRoundRect(
        brush = Brush.linearGradient(listOf(p.blueTop, p.purpleTop)),
        topLeft = Offset(w * 0.12f, h * 0.18f),
        size = Size(w * 0.60f, h * 0.42f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
    )
    val tail = Path().apply {
        moveTo(w * 0.24f, h * 0.58f)
        lineTo(w * 0.18f, h * 0.74f)
        lineTo(w * 0.38f, h * 0.58f)
        close()
    }
    drawPath(tail, p.purpleTop)
    drawLine(Color.White.copy(alpha = 0.9f), Offset(w * 0.24f, h * 0.32f), Offset(w * 0.60f, h * 0.32f), w * 0.055f, StrokeCap.Round)
    drawLine(Color.White.copy(alpha = 0.8f), Offset(w * 0.24f, h * 0.45f), Offset(w * 0.48f, h * 0.45f), w * 0.055f, StrokeCap.Round)
}

private fun DrawScope.drawGlossyTerminal(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    // Rounded brushed-steel bezel
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(p.termBezelTop, p.termBezelBot)),
        topLeft = Offset(w * 0.08f, h * 0.14f),
        size = Size(w * 0.84f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.13f, w * 0.13f)
    )
    drawRoundRect(
        color = p.termScreen,
        topLeft = Offset(w * 0.15f, h * 0.21f),
        size = Size(w * 0.70f, h * 0.58f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    val chevron = Path().apply {
        moveTo(w * 0.27f, h * 0.38f)
        lineTo(w * 0.44f, h * 0.50f)
        lineTo(w * 0.27f, h * 0.62f)
    }
    drawPath(chevron, p.termGlyph, style = Stroke(w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawLine(p.termGlyph.copy(alpha = 0.85f), Offset(w * 0.50f, h * 0.63f), Offset(w * 0.70f, h * 0.63f), w * 0.065f, StrokeCap.Round)
}

private fun DrawScope.drawGlossyPadlockShield(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    val shield = Path().apply {
        moveTo(w * 0.50f, h * 0.08f)
        lineTo(w * 0.86f, h * 0.22f)
        quadraticTo(w * 0.84f, h * 0.72f, w * 0.50f, h * 0.92f)
        quadraticTo(w * 0.16f, h * 0.72f, w * 0.14f, h * 0.22f)
        close()
    }
    drawPath(shield, Brush.verticalGradient(listOf(p.shieldTop, p.shieldBot)))
    drawPath(shield, Color.White.copy(alpha = 0.42f), style = Stroke(w * 0.03f, join = StrokeJoin.Round))

    // White padlock shackle + body
    drawArc(
        color = Color.White,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(w * 0.37f, h * 0.28f),
        size = Size(w * 0.26f, h * 0.26f),
        style = Stroke(w * 0.065f, cap = StrokeCap.Round)
    )
    drawRoundRect(
        color = p.paperFill,
        topLeft = Offset(w * 0.32f, h * 0.44f),
        size = Size(w * 0.36f, h * 0.26f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    drawCircle(p.shieldBot, w * 0.042f, Offset(w * 0.50f, h * 0.55f))
    drawLine(p.shieldBot, Offset(w * 0.50f, h * 0.57f), Offset(w * 0.50f, h * 0.64f), w * 0.032f, StrokeCap.Round)
}

private fun DrawScope.drawGlossyClipboard(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(p.gearLight, p.gearRing)),
        topLeft = Offset(w * 0.18f, h * 0.14f),
        size = Size(w * 0.64f, h * 0.78f),
        cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
    )
    drawRoundRect(p.paperFill, Offset(w * 0.24f, h * 0.22f), Size(w * 0.52f, h * 0.62f), CornerRadius(w * 0.05f, w * 0.05f))
    drawRoundRect(Brush.verticalGradient(listOf(p.gearLight, p.gearDark)), Offset(w * 0.36f, h * 0.08f), Size(w * 0.28f, h * 0.14f), CornerRadius(w * 0.05f, w * 0.05f))
    for (i in 0..2) {
        val y = h * (0.36f + i * 0.16f)
        val tick = Path().apply {
            moveTo(w * 0.30f, y)
            lineTo(w * 0.34f, y + h * 0.04f)
            lineTo(w * 0.40f, y - h * 0.03f)
        }
        drawPath(tick, p.checkGreen, style = Stroke(w * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(p.paperLine, Offset(w * 0.46f, y), Offset(w * 0.68f, y), w * 0.042f, StrokeCap.Round)
    }
}

private fun DrawScope.drawGlossyGallery(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(p.paperFill, p.gearLight)),
        topLeft = Offset(w * 0.08f, h * 0.18f),
        size = Size(w * 0.84f, h * 0.64f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
    )
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(p.cyanAccent.copy(alpha = 0.65f), p.blueTop)),
        topLeft = Offset(w * 0.14f, h * 0.24f),
        size = Size(w * 0.72f, h * 0.52f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    val mt1 = Path().apply {
        moveTo(w * 0.14f, h * 0.76f)
        lineTo(w * 0.40f, h * 0.42f)
        lineTo(w * 0.66f, h * 0.76f)
        close()
    }
    val mt2 = Path().apply {
        moveTo(w * 0.42f, h * 0.76f)
        lineTo(w * 0.64f, h * 0.50f)
        lineTo(w * 0.86f, h * 0.76f)
        close()
    }
    drawPath(mt1, Brush.verticalGradient(listOf(p.blueTop, p.blueBot)))
    drawPath(mt2, Brush.verticalGradient(listOf(p.purpleTop, p.purpleBot)))
    drawCircle(Brush.verticalGradient(listOf(p.sunTop, p.sunBot)), w * 0.085f, Offset(w * 0.70f, h * 0.36f))
}

private fun DrawScope.drawGlossyOpticalDisc(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.44f, h * 0.48f)
    drawCircle(Brush.radialGradient(listOf(p.purpleTop, p.purpleBot), center = Offset(w * 0.34f, h * 0.34f), radius = w * 0.55f), w * 0.34f, c)
    drawCircle(p.paperFill.copy(alpha = 0.82f), w * 0.12f, c)
    drawCircle(p.purpleBot.copy(alpha = 0.6f), w * 0.045f, c)
    // Glossy note overlay
    val noteStem = Path().apply {
        moveTo(w * 0.66f, h * 0.78f)
        lineTo(w * 0.66f, h * 0.44f)
        lineTo(w * 0.86f, h * 0.38f)
        lineTo(w * 0.86f, h * 0.70f)
    }
    drawPath(noteStem, p.purpleTop, style = Stroke(w * 0.065f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCircle(p.purpleBot, w * 0.085f, Offset(w * 0.60f, h * 0.79f))
    drawCircle(p.purpleBot, w * 0.085f, Offset(w * 0.80f, h * 0.71f))
}

private fun DrawScope.drawGlossyGamepad(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    val body = Path().apply {
        moveTo(w * 0.24f, h * 0.26f)
        lineTo(w * 0.76f, h * 0.26f)
        cubicTo(w * 0.88f, h * 0.26f, w * 0.94f, h * 0.50f, w * 0.90f, h * 0.74f)
        cubicTo(w * 0.86f, h * 0.86f, w * 0.76f, h * 0.86f, w * 0.68f, h * 0.72f)
        lineTo(w * 0.62f, h * 0.64f)
        lineTo(w * 0.38f, h * 0.64f)
        lineTo(w * 0.32f, h * 0.72f)
        cubicTo(w * 0.24f, h * 0.86f, w * 0.14f, h * 0.86f, w * 0.10f, h * 0.74f)
        cubicTo(w * 0.06f, h * 0.50f, w * 0.12f, h * 0.26f, w * 0.24f, h * 0.26f)
        close()
    }
    drawPath(body, Brush.verticalGradient(listOf(Color.White, p.gearLight)))
    drawPath(body, p.purpleTop.copy(alpha = 0.28f), style = Stroke(w * 0.024f, join = StrokeJoin.Round))
    drawLine(p.gearRing, Offset(w * 0.28f, h * 0.39f), Offset(w * 0.28f, h * 0.55f), w * 0.06f, StrokeCap.Round)
    drawLine(p.gearRing, Offset(w * 0.20f, h * 0.47f), Offset(w * 0.36f, h * 0.47f), w * 0.06f, StrokeCap.Round)
    drawCircle(p.amberTop, w * 0.045f, Offset(w * 0.72f, h * 0.38f))
    drawCircle(p.blueTop, w * 0.045f, Offset(w * 0.64f, h * 0.46f))
    drawCircle(Color(0xFFEF4444), w * 0.045f, Offset(w * 0.80f, h * 0.46f))
    drawCircle(p.checkGreen, w * 0.045f, Offset(w * 0.72f, h * 0.54f))
}

private fun DrawScope.drawGlossyAndroidSync(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    val b = Brush.verticalGradient(listOf(p.blueTop, p.blueBot))
    val sw = w * 0.075f
    drawArc(b, -155f, 130f, false, Offset(w * 0.12f, h * 0.12f), Size(w * 0.76f, h * 0.76f), style = Stroke(sw, cap = StrokeCap.Round))
    drawArc(b, 25f, 130f, false, Offset(w * 0.12f, h * 0.12f), Size(w * 0.76f, h * 0.76f), style = Stroke(sw, cap = StrokeCap.Round))
    // Inner Android head
    drawArc(b, 180f, 180f, true, Offset(w * 0.30f, h * 0.36f), Size(w * 0.40f, h * 0.34f))
    drawLine(p.blueTop, Offset(w * 0.40f, h * 0.42f), Offset(w * 0.33f, h * 0.32f), w * 0.036f, StrokeCap.Round)
    drawLine(p.blueTop, Offset(w * 0.60f, h * 0.42f), Offset(w * 0.67f, h * 0.32f), w * 0.036f, StrokeCap.Round)
    drawCircle(Color.White, w * 0.028f, Offset(w * 0.43f, h * 0.47f))
    drawCircle(Color.White, w * 0.028f, Offset(w * 0.57f, h * 0.47f))
}

private fun DrawScope.drawGlossyRecycle(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    val body = Path().apply {
        moveTo(w * 0.24f, h * 0.28f)
        lineTo(w * 0.76f, h * 0.28f)
        lineTo(w * 0.70f, h * 0.84f)
        quadraticTo(w * 0.50f, h * 0.92f, w * 0.30f, h * 0.84f)
        close()
    }
    drawPath(body, Brush.horizontalGradient(listOf(p.gearDark, p.gearLight, p.gearDark)))
    drawRoundRect(Brush.verticalGradient(listOf(p.blueTop, p.blueBot)), Offset(w * 0.18f, h * 0.18f), Size(w * 0.64f, h * 0.12f), CornerRadius(w * 0.06f, w * 0.06f))
    drawRoundRect(p.gearDark, Offset(w * 0.38f, h * 0.11f), Size(w * 0.24f, h * 0.08f), CornerRadius(w * 0.04f, w * 0.04f))
    for (fx in listOf(0.39f, 0.50f, 0.61f)) {
        drawLine(p.gearRing.copy(alpha = 0.5f), Offset(w * fx, h * 0.38f), Offset(w * (0.5f + (fx - 0.5f) * 0.8f), h * 0.76f), w * 0.045f, StrokeCap.Round)
    }
}

private fun DrawScope.drawGlossyUploadCloud(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    val cloudBrush = Brush.verticalGradient(listOf(p.cyanAccent, p.blueBot))
    drawCircle(cloudBrush, w * 0.20f, Offset(w * 0.30f, h * 0.58f))
    drawCircle(cloudBrush, w * 0.24f, Offset(w * 0.52f, h * 0.44f))
    drawCircle(cloudBrush, w * 0.18f, Offset(w * 0.72f, h * 0.58f))
    drawRoundRect(cloudBrush, Offset(w * 0.20f, h * 0.56f), Size(w * 0.60f, h * 0.22f), CornerRadius(w * 0.10f, w * 0.10f))
    val arrow = Path().apply {
        moveTo(w * 0.50f, h * 0.46f)
        lineTo(w * 0.62f, h * 0.60f)
        lineTo(w * 0.55f, h * 0.60f)
        lineTo(w * 0.55f, h * 0.78f)
        lineTo(w * 0.45f, h * 0.78f)
        lineTo(w * 0.45f, h * 0.60f)
        lineTo(w * 0.38f, h * 0.60f)
        close()
    }
    drawPath(arrow, p.paperFill)
}

private fun DrawScope.drawGlossyNote(p: GlossyPalette) {
    val w = size.width
    val h = size.height
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(p.amberTop, p.amberBot)),
        topLeft = Offset(w * 0.16f, h * 0.12f),
        size = Size(w * 0.68f, h * 0.76f),
        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
    )
    drawRoundRect(
        color = p.paperFill.copy(alpha = 0.88f),
        topLeft = Offset(w * 0.20f, h * 0.28f),
        size = Size(w * 0.60f, h * 0.56f),
        cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
    )
    for (i in 0..2) {
        val y = h * (0.42f + i * 0.14f)
        drawLine(p.amberBot.copy(alpha = 0.7f), Offset(w * 0.30f, y), Offset(w * (if (i == 2) 0.56f else 0.70f), y), w * 0.048f, StrokeCap.Round)
    }
}
