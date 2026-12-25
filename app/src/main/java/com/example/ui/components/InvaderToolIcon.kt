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

// Signature brushed-chrome, obsidian & electric-cyan palette inspired by Alienware Invader
private val InvChromeLight = Color(0xFFF1F5F9)
private val InvChromeMid = Color(0xFF94A3B8)
private val InvChromeDark = Color(0xFF334155)
private val InvObsidianTop = Color(0xFF28303B)
private val InvObsidianDeep = Color(0xFF070A0F)
private val InvCyanGlow = Color(0xFF7CE8FF)
private val InvCyanCore = Color(0xFF00C2FF)
private val InvCyanDeep = Color(0xFF005EB8)

/**
 * Futuristic brushed-chrome, glossy obsidian and electric-cyan vector icon pack
 * inspired by the user's attached Alienware Invader icon sheet.
 * Zero bitmap memory overhead, razor-sharp at 144 Hz.
 */
@Composable
fun InvaderToolIcon(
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
            SystemToolType.DOCUMENTS -> drawInvaderFolder(withGlowPad = true)
            SystemToolType.TOOLS_FOLDER -> drawInvaderTechFolder()
            SystemToolType.COMPUTER -> drawInvaderMonitor()
            SystemToolType.NETWORK -> drawInvaderNetworkOrb()
            SystemToolType.RECYCLE_BIN -> drawInvaderRecycleBin()
            SystemToolType.TERMINAL -> drawInvaderTerminalMonolith()
            SystemToolType.SETTINGS -> drawInvaderSettingsStar()
            SystemToolType.CONTROL_PANEL -> drawInvaderControlPanel()
            SystemToolType.TASK_MANAGER -> drawInvaderDriveBlade()
            SystemToolType.ADRENO_GRAPHICS -> drawInvaderTurbineDisc()
            SystemToolType.PERSONALIZE -> drawInvaderPlasmaFolder()
            SystemToolType.GAME_MODE -> drawInvaderGameVisor()
            SystemToolType.SYSTEM_UI -> drawInvaderShield()
            SystemToolType.NOTIFICATIONS -> drawInvaderScanner()
            SystemToolType.APPS -> drawInvaderAppsCore()
            SystemToolType.GAMES_FOLDER -> drawInvaderTechFolder()
        }
    }
}

@Composable
fun InvaderFolderIcon(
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
    ) { drawInvaderFolder(withGlowPad = false) }
}

@Composable
fun InvaderArchiveIcon(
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
    ) { drawInvaderDriveBlock() }
}

@Composable
fun InvaderDocumentIcon(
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
    ) { drawInvaderDocumentMonolith() }
}

// ---------- Helpers ----------

private fun DrawScope.drawCyanGlowStrip(start: Offset, end: Offset, width: Float) {
    drawLine(InvCyanCore.copy(alpha = 0.42f), start, end, strokeWidth = width * 2.3f, cap = StrokeCap.Round)
    drawLine(InvCyanGlow, start, end, strokeWidth = width, cap = StrokeCap.Round)
}

private fun DrawScope.drawMonolithBase() {
    val w = size.width
    val h = size.height
    val base = Path().apply {
        moveTo(w * 0.14f, h * 0.84f)
        lineTo(w * 0.84f, h * 0.72f)
        lineTo(w * 0.90f, h * 0.80f)
        lineTo(w * 0.22f, h * 0.92f)
        close()
    }
    drawPath(base, Brush.horizontalGradient(listOf(InvChromeMid, InvChromeLight, InvChromeDark)))
}

// ---------- Individual Alienware Invader Vector Icons ----------

/** Signature angled brushed-silver folder with obsidian slash and glowing cyan spine */
private fun DrawScope.drawInvaderFolder(withGlowPad: Boolean) {
    val w = size.width
    val h = size.height

    // Back dark plate
    val back = Path().apply {
        moveTo(w * 0.18f, h * 0.16f)
        lineTo(w * 0.82f, h * 0.28f)
        lineTo(w * 0.82f, h * 0.84f)
        lineTo(w * 0.20f, h * 0.76f)
        close()
    }
    drawPath(back, Brush.verticalGradient(listOf(InvObsidianTop, InvObsidianDeep)))

    // Electric cyan right spine glow (signature Invader detail!)
    drawCyanGlowStrip(Offset(w * 0.81f, h * 0.34f), Offset(w * 0.81f, h * 0.80f), w * 0.042f)

    // Front brushed-silver metallic angled blade
    val front = Path().apply {
        moveTo(w * 0.12f, h * 0.22f)
        lineTo(w * 0.56f, h * 0.28f)
        lineTo(w * 0.70f, h * 0.86f)
        lineTo(w * 0.18f, h * 0.80f)
        close()
    }
    drawPath(front, Brush.linearGradient(listOf(InvChromeLight, InvChromeMid, InvChromeDark)))

    // Sharp diagonal obsidian bevel cut across the silver flap
    val slash = Path().apply {
        moveTo(w * 0.24f, h * 0.24f)
        lineTo(w * 0.32f, h * 0.25f)
        lineTo(w * 0.52f, h * 0.84f)
        lineTo(w * 0.44f, h * 0.83f)
        close()
    }
    drawPath(slash, InvObsidianDeep.copy(alpha = 0.90f))
    drawLine(InvCyanGlow.copy(alpha = 0.85f), Offset(w * 0.24f, h * 0.24f), Offset(w * 0.44f, h * 0.83f), strokeWidth = w * 0.018f)

    // Optional cyan holographic base emitter disc (Documents icon on sheet)
    if (withGlowPad) {
        drawOval(
            brush = Brush.radialGradient(listOf(InvCyanGlow, InvCyanCore, Color.Transparent)),
            topLeft = Offset(w * 0.04f, h * 0.70f),
            size = Size(w * 0.42f, h * 0.18f)
        )
        drawOval(
            color = InvCyanGlow,
            topLeft = Offset(w * 0.10f, h * 0.73f),
            size = Size(w * 0.30f, h * 0.11f),
            style = Stroke(width = w * 0.025f)
        )
    }
}

/** Silver armor folder with electric-cyan tech sheet peeking out (Data/Tools Folder) */
private fun DrawScope.drawInvaderTechFolder() {
    val w = size.width
    val h = size.height

    val back = Path().apply {
        moveTo(w * 0.16f, h * 0.18f)
        lineTo(w * 0.84f, h * 0.26f)
        lineTo(w * 0.84f, h * 0.84f)
        lineTo(w * 0.16f, h * 0.78f)
        close()
    }
    drawPath(back, Brush.verticalGradient(listOf(InvObsidianTop, InvObsidianDeep)))

    // Glowing cyan circuit sheet rising out of folder
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(InvCyanGlow.copy(alpha = 0.85f), InvCyanCore.copy(alpha = 0.35f))),
        topLeft = Offset(w * 0.30f, h * 0.10f),
        size = Size(w * 0.44f, h * 0.56f),
        cornerRadius = CornerRadius(w * 0.04f, w * 0.04f)
    )
    drawLine(InvObsidianDeep.copy(alpha = 0.55f), Offset(w * 0.38f, h * 0.24f), Offset(w * 0.66f, h * 0.24f), w * 0.03f, StrokeCap.Round)
    drawLine(InvObsidianDeep.copy(alpha = 0.55f), Offset(w * 0.38f, h * 0.34f), Offset(w * 0.60f, h * 0.34f), w * 0.03f, StrokeCap.Round)

    // Front brushed-silver blade
    val front = Path().apply {
        moveTo(w * 0.10f, h * 0.28f)
        lineTo(w * 0.60f, h * 0.32f)
        lineTo(w * 0.72f, h * 0.86f)
        lineTo(w * 0.18f, h * 0.82f)
        close()
    }
    drawPath(front, Brush.linearGradient(listOf(InvChromeLight, InvChromeMid, InvChromeDark)))
    drawLine(InvObsidianDeep, Offset(w * 0.24f, h * 0.30f), Offset(w * 0.44f, h * 0.84f), strokeWidth = w * 0.055f)
    drawCyanGlowStrip(Offset(w * 0.83f, h * 0.36f), Offset(w * 0.83f, h * 0.80f), w * 0.04f)
}

/** Sleek obsidian widescreen monitor on brushed-silver stand with cyan visor arc */
private fun DrawScope.drawInvaderMonitor() {
    val w = size.width
    val h = size.height

    // Slanted silver base
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(InvChromeLight, InvChromeDark)),
        topLeft = Offset(w * 0.43f, h * 0.68f),
        size = Size(w * 0.14f, h * 0.16f),
        cornerRadius = CornerRadius(3f, 3f)
    )
    val foot = Path().apply {
        moveTo(w * 0.24f, h * 0.86f)
        lineTo(w * 0.76f, h * 0.80f)
        lineTo(w * 0.80f, h * 0.88f)
        lineTo(w * 0.26f, h * 0.92f)
        close()
    }
    drawPath(foot, Brush.horizontalGradient(listOf(InvChromeDark, InvChromeLight, InvChromeMid)))

    // Outer chrome rim + obsidian panel
    val frame = Path().apply {
        moveTo(w * 0.08f, h * 0.18f)
        lineTo(w * 0.92f, h * 0.12f)
        lineTo(w * 0.92f, h * 0.68f)
        lineTo(w * 0.08f, h * 0.72f)
        close()
    }
    drawPath(frame, Brush.verticalGradient(listOf(InvObsidianTop, InvObsidianDeep)))
    drawPath(frame, InvChromeMid.copy(alpha = 0.7f), style = Stroke(width = w * 0.03f, join = StrokeJoin.Round))

    // Glowing cyan energy line & visor eyes inside display
    drawCyanGlowStrip(Offset(w * 0.18f, h * 0.46f), Offset(w * 0.82f, h * 0.40f), w * 0.035f)
    drawOval(
        brush = Brush.radialGradient(listOf(InvCyanGlow, InvCyanCore, Color.Transparent)),
        topLeft = Offset(w * 0.34f, h * 0.26f),
        size = Size(w * 0.32f, h * 0.28f)
    )
    drawCircle(InvCyanGlow, radius = w * 0.045f, center = Offset(w * 0.42f, h * 0.34f))
    drawCircle(InvCyanGlow, radius = w * 0.045f, center = Offset(w * 0.58f, h * 0.32f))
}

/** Glossy obsidian sphere cradled by brushed-silver brackets with cyan plasma web */
private fun DrawScope.drawInvaderNetworkOrb() {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * 0.5f)
    val r = w * 0.36f

    // Obsidian sphere core
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF0A2A4A), InvObsidianDeep),
            center = Offset(w * 0.42f, h * 0.40f),
            radius = r * 1.2f
        ),
        radius = r,
        center = c
    )

    // Electric cyan plasma / network arcs inside sphere
    drawOval(InvCyanCore.copy(alpha = 0.75f), Offset(w * 0.26f, h * 0.16f), Size(w * 0.48f, h * 0.68f), style = Stroke(w * 0.03f))
    drawLine(InvCyanGlow, Offset(w * 0.16f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), strokeWidth = w * 0.032f)
    drawOval(InvCyanGlow.copy(alpha = 0.85f), Offset(w * 0.34f, h * 0.30f), Size(w * 0.32f, h * 0.40f), style = Stroke(w * 0.025f))
    drawCircle(InvCyanGlow, radius = w * 0.055f, center = c)

    // Brushed-silver metallic side clamps (iconic Invader Network orb!)
    val clampStroke = Stroke(width = w * 0.09f, cap = StrokeCap.Round)
    drawArc(
        brush = Brush.verticalGradient(listOf(InvChromeLight, InvChromeDark)),
        startAngle = 128f,
        sweepAngle = 104f,
        useCenter = false,
        topLeft = Offset(w * 0.10f, h * 0.10f),
        size = Size(w * 0.80f, h * 0.80f),
        style = clampStroke
    )
    drawArc(
        brush = Brush.verticalGradient(listOf(InvChromeLight, InvChromeDark)),
        startAngle = -52f,
        sweepAngle = 104f,
        useCenter = false,
        topLeft = Offset(w * 0.10f, h * 0.10f),
        size = Size(w * 0.80f, h * 0.80f),
        style = clampStroke
    )
}

/** Cylindrical brushed-steel ribbed trash canister with glowing cyan energy rim */
private fun DrawScope.drawInvaderRecycleBin() {
    val w = size.width
    val h = size.height

    // Soft cyan top halo
    drawOval(
        brush = Brush.radialGradient(listOf(InvCyanCore.copy(alpha = 0.55f), Color.Transparent)),
        topLeft = Offset(w * 0.14f, h * 0.04f),
        size = Size(w * 0.72f, h * 0.28f)
    )

    // Metallic cylinder body
    val body = Path().apply {
        moveTo(w * 0.20f, h * 0.24f)
        lineTo(w * 0.80f, h * 0.24f)
        lineTo(w * 0.74f, h * 0.82f)
        quadraticTo(w * 0.50f, h * 0.94f, w * 0.26f, h * 0.82f)
        close()
    }
    drawPath(body, Brush.horizontalGradient(listOf(InvChromeDark, InvChromeLight, InvChromeMid, InvChromeDark)))

    // Ribbed metallic armor slots
    for (fx in listOf(0.36f, 0.50f, 0.64f)) {
        drawLine(
            color = InvObsidianDeep.copy(alpha = 0.72f),
            start = Offset(w * fx, h * 0.38f),
            end = Offset(w * (0.5f + (fx - 0.5f) * 0.82f), h * 0.78f),
            strokeWidth = w * 0.055f,
            cap = StrokeCap.Round
        )
    }

    // Bottom glowing cyan slot
    drawCyanGlowStrip(Offset(w * 0.44f, h * 0.81f), Offset(w * 0.56f, h * 0.81f), w * 0.03f)

    // Rim & glowing cyan inner well
    drawOval(
        brush = Brush.horizontalGradient(listOf(InvObsidianDeep, InvChromeMid, InvObsidianDeep)),
        topLeft = Offset(w * 0.18f, h * 0.16f),
        size = Size(w * 0.64f, h * 0.18f)
    )
    drawOval(
        brush = Brush.radialGradient(listOf(InvCyanGlow, InvCyanCore, InvCyanDeep)),
        topLeft = Offset(w * 0.26f, h * 0.19f),
        size = Size(w * 0.48f, h * 0.11f)
    )
}

/** Standing obsidian monolith on slanted silver base with glowing cyan `>_` */
private fun DrawScope.drawInvaderTerminalMonolith() {
    val w = size.width
    val h = size.height
    drawMonolithBase()

    val slab = Path().apply {
        moveTo(w * 0.18f, h * 0.20f)
        lineTo(w * 0.82f, h * 0.10f)
        lineTo(w * 0.82f, h * 0.74f)
        lineTo(w * 0.18f, h * 0.84f)
        close()
    }
    drawPath(slab, Brush.verticalGradient(listOf(InvObsidianTop, InvObsidianDeep)))
    drawPath(slab, InvChromeMid.copy(alpha = 0.55f), style = Stroke(w * 0.025f))

    val chevron = Path().apply {
        moveTo(w * 0.30f, h * 0.38f)
        lineTo(w * 0.48f, h * 0.47f)
        lineTo(w * 0.30f, h * 0.59f)
    }
    drawPath(chevron, InvCyanGlow, style = Stroke(w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawCyanGlowStrip(Offset(w * 0.54f, h * 0.56f), Offset(w * 0.72f, h * 0.53f), w * 0.055f)
}

/** Angular 4-blade brushed-silver & obsidian star emblem with cyan energy core */
private fun DrawScope.drawInvaderSettingsStar() {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    // 4 sharp futuristic shuriken/turbine blades (inspired by Favourites / gear)
    val outer = w * 0.44f
    val inner = w * 0.18f
    val blade = Path()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) outer else inner
        val angle = (i * PI / 4.0) - PI / 4.0
        val x = cx + (cos(angle) * r).toFloat()
        val y = cy + (sin(angle) * r).toFloat()
        if (i == 0) blade.moveTo(x, y) else blade.lineTo(x, y)
    }
    blade.close()
    drawPath(blade, Brush.linearGradient(listOf(InvChromeLight, InvObsidianTop, InvObsidianDeep)))
    drawPath(blade, InvChromeMid.copy(alpha = 0.8f), style = Stroke(w * 0.028f, join = StrokeJoin.Round))

    // Glowing electric-cyan core ring
    drawCircle(InvCyanCore.copy(alpha = 0.38f), radius = w * 0.22f, center = Offset(cx, cy))
    drawCircle(InvObsidianDeep, radius = w * 0.17f, center = Offset(cx, cy))
    drawCircle(InvCyanGlow, radius = w * 0.11f, center = Offset(cx, cy), style = Stroke(w * 0.045f))
    drawCircle(InvCyanGlow, radius = w * 0.045f, center = Offset(cx, cy))
}

/** Tilted obsidian-and-silver console slab with electric-cyan circuit screen */
private fun DrawScope.drawInvaderControlPanel() {
    val w = size.width
    val h = size.height

    val slab = Path().apply {
        moveTo(w * 0.10f, h * 0.24f)
        lineTo(w * 0.88f, h * 0.14f)
        lineTo(w * 0.90f, h * 0.72f)
        lineTo(w * 0.12f, h * 0.82f)
        close()
    }
    drawPath(slab, Brush.verticalGradient(listOf(InvChromeLight, InvChromeDark, InvObsidianDeep)))

    val screen = Path().apply {
        moveTo(w * 0.16f, h * 0.30f)
        lineTo(w * 0.82f, h * 0.22f)
        lineTo(w * 0.83f, h * 0.66f)
        lineTo(w * 0.17f, h * 0.74f)
        close()
    }
    drawPath(screen, Brush.linearGradient(listOf(InvObsidianDeep, Color(0xFF062C4E), InvObsidianDeep)))

    // Glowing cyan sliders / matrix nodes
    drawCyanGlowStrip(Offset(w * 0.25f, h * 0.42f), Offset(w * 0.74f, h * 0.36f), w * 0.03f)
    drawCyanGlowStrip(Offset(w * 0.25f, h * 0.56f), Offset(w * 0.74f, h * 0.50f), w * 0.03f)
    drawCircle(InvCyanGlow, radius = w * 0.065f, center = Offset(w * 0.42f, h * 0.40f))
    drawCircle(InvCyanGlow, radius = w * 0.065f, center = Offset(w * 0.62f, h * 0.51f))
}

/** High-tech brushed-chrome blade with glowing electric-cyan telemetry pulse */
private fun DrawScope.drawInvaderDriveBlade() {
    val w = size.width
    val h = size.height

    val plate = Path().apply {
        moveTo(w * 0.10f, h * 0.22f)
        lineTo(w * 0.88f, h * 0.28f)
        lineTo(w * 0.88f, h * 0.80f)
        lineTo(w * 0.10f, h * 0.74f)
        close()
    }
    drawPath(plate, Brush.verticalGradient(listOf(InvObsidianTop, InvObsidianDeep)))
    drawPath(plate, InvChromeLight.copy(alpha = 0.65f), style = Stroke(w * 0.03f))

    val pulse = Path().apply {
        moveTo(w * 0.18f, h * 0.52f)
        lineTo(w * 0.32f, h * 0.52f)
        lineTo(w * 0.42f, h * 0.32f)
        lineTo(w * 0.54f, h * 0.66f)
        lineTo(w * 0.64f, h * 0.46f)
        lineTo(w * 0.72f, h * 0.56f)
        lineTo(w * 0.82f, h * 0.56f)
    }
    drawPath(pulse, InvCyanCore.copy(alpha = 0.4f), style = Stroke(w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(pulse, InvCyanGlow, style = Stroke(w * 0.055f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

/** Glossy chrome-armored circular disc turbine with cyan energy vortex (CD Drive style) */
private fun DrawScope.drawInvaderTurbineDisc() {
    val w = size.width
    val h = size.height
    val c = Offset(w * 0.5f, h * 0.5f)

    // Outer chrome armored ring
    drawCircle(
        brush = Brush.linearGradient(listOf(InvChromeLight, InvChromeMid, InvChromeDark)),
        radius = w * 0.42f,
        center = c
    )
    // Obsidian recessed groove
    drawCircle(InvObsidianDeep, radius = w * 0.33f, center = c)
    // Glowing electric-cyan vortex arcs
    drawArc(
        color = InvCyanGlow,
        startAngle = 15f,
        sweepAngle = 135f,
        useCenter = false,
        topLeft = Offset(w * 0.23f, h * 0.23f),
        size = Size(w * 0.54f, h * 0.54f),
        style = Stroke(w * 0.06f, cap = StrokeCap.Round)
    )
    drawArc(
        color = InvCyanCore,
        startAngle = 195f,
        sweepAngle = 135f,
        useCenter = false,
        topLeft = Offset(w * 0.23f, h * 0.23f),
        size = Size(w * 0.54f, h * 0.54f),
        style = Stroke(w * 0.06f, cap = StrokeCap.Round)
    )
    // Center bright hub
    drawCircle(InvChromeLight, radius = w * 0.11f, center = c)
    drawCircle(InvCyanGlow, radius = w * 0.06f, center = c)
}

/** Brushed-silver folder frame with glowing cyan plasma wave art (Pictures style) */
private fun DrawScope.drawInvaderPlasmaFolder() {
    val w = size.width
    val h = size.height

    val frame = Path().apply {
        moveTo(w * 0.14f, h * 0.20f)
        lineTo(w * 0.86f, h * 0.16f)
        lineTo(w * 0.86f, h * 0.78f)
        lineTo(w * 0.14f, h * 0.82f)
        close()
    }
    drawPath(frame, Brush.linearGradient(listOf(InvObsidianDeep, Color(0xFF0A2E52), InvObsidianDeep)))
    drawPath(frame, InvChromeLight.copy(alpha = 0.72f), style = Stroke(w * 0.035f))

    // Glowing plasma swirl
    val swirl = Path().apply {
        moveTo(w * 0.24f, h * 0.68f)
        cubicTo(w * 0.34f, h * 0.24f, w * 0.64f, h * 0.74f, w * 0.76f, h * 0.30f)
    }
    drawPath(swirl, InvCyanCore.copy(alpha = 0.45f), style = Stroke(w * 0.13f, cap = StrokeCap.Round))
    drawPath(swirl, InvCyanGlow, style = Stroke(w * 0.055f, cap = StrokeCap.Round))
    drawCircle(InvCyanGlow, radius = w * 0.065f, center = Offset(w * 0.34f, h * 0.36f))
}

/** Iconic glossy obsidian oval visor pod with dual glowing electric-cyan angled eyes */
private fun DrawScope.drawInvaderGameVisor() {
    val w = size.width
    val h = size.height

    // Outer subtle cyan halo
    drawOval(
        brush = Brush.radialGradient(listOf(InvCyanCore.copy(alpha = 0.40f), Color.Transparent)),
        topLeft = Offset(w * 0.08f, h * 0.10f),
        size = Size(w * 0.84f, h * 0.80f)
    )
    // Glossy obsidian shield head silhouette
    val pod = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        cubicTo(w * 0.88f, h * 0.12f, w * 0.90f, h * 0.56f, w * 0.50f, h * 0.88f)
        cubicTo(w * 0.10f, h * 0.56f, w * 0.12f, h * 0.12f, w * 0.50f, h * 0.12f)
        close()
    }
    drawPath(pod, Brush.verticalGradient(listOf(InvObsidianTop, InvObsidianDeep)))
    drawPath(pod, InvChromeMid.copy(alpha = 0.7f), style = Stroke(w * 0.03f))

    // Left glowing angled eye
    val leftEye = Path().apply {
        moveTo(w * 0.24f, h * 0.42f)
        quadraticTo(w * 0.42f, h * 0.44f, w * 0.44f, h * 0.62f)
        quadraticTo(w * 0.28f, h * 0.58f, w * 0.24f, h * 0.42f)
        close()
    }
    // Right glowing angled eye
    val rightEye = Path().apply {
        moveTo(w * 0.76f, h * 0.42f)
        quadraticTo(w * 0.58f, h * 0.44f, w * 0.56f, h * 0.62f)
        quadraticTo(w * 0.72f, h * 0.58f, w * 0.76f, h * 0.42f)
        close()
    }
    drawPath(leftEye, Brush.linearGradient(listOf(InvCyanGlow, InvCyanCore)))
    drawPath(rightEye, Brush.linearGradient(listOf(InvCyanGlow, InvCyanCore)))
}

/** Metallic beveled chrome armor shield with glowing cyan core strip */
private fun DrawScope.drawInvaderShield() {
    val w = size.width
    val h = size.height

    val shield = Path().apply {
        moveTo(w * 0.50f, h * 0.08f)
        lineTo(w * 0.86f, h * 0.22f)
        quadraticTo(w * 0.84f, h * 0.72f, w * 0.50f, h * 0.92f)
        quadraticTo(w * 0.16f, h * 0.72f, w * 0.14f, h * 0.22f)
        close()
    }
    drawPath(shield, Brush.verticalGradient(listOf(InvChromeLight, InvObsidianTop, InvObsidianDeep)))
    drawPath(shield, InvCyanCore, style = Stroke(w * 0.038f, join = StrokeJoin.Round))

    // Inner glowing energy core chevron
    drawCyanGlowStrip(Offset(w * 0.50f, h * 0.24f), Offset(w * 0.50f, h * 0.74f), w * 0.048f)
    drawCircle(InvCyanGlow, radius = w * 0.085f, center = Offset(w * 0.50f, h * 0.46f))
}

/** Vertical brushed-chrome scanner bar emitting glowing cyan radar waves (Search style) */
private fun DrawScope.drawInvaderScanner() {
    val w = size.width
    val h = size.height

    // Chrome standing sensor pillar
    drawRoundRect(
        brush = Brush.horizontalGradient(listOf(InvChromeDark, InvChromeLight, InvChromeMid)),
        topLeft = Offset(w * 0.20f, h * 0.14f),
        size = Size(w * 0.26f, h * 0.74f),
        cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
    )
    drawRoundRect(
        color = InvObsidianDeep,
        topLeft = Offset(w * 0.25f, h * 0.22f),
        size = Size(w * 0.16f, h * 0.58f),
        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
    )
    drawCyanGlowStrip(Offset(w * 0.33f, h * 0.30f), Offset(w * 0.33f, h * 0.72f), w * 0.05f)

    // Emitted cyan sonar waves
    for (i in 1..2) {
        val r = w * (0.20f + i * 0.14f)
        drawArc(
            color = InvCyanGlow.copy(alpha = if (i == 1) 0.9f else 0.5f),
            startAngle = -52f,
            sweepAngle = 104f,
            useCenter = false,
            topLeft = Offset(w * 0.34f - r * 0.2f, h * 0.50f - r * 0.7f),
            size = Size(r * 1.1f, r * 1.4f),
            style = Stroke(w * 0.045f, cap = StrokeCap.Round)
        )
    }
}

/** Dark chrome 3x3 matrix panel with glowing cyan energy cells */
private fun DrawScope.drawInvaderAppsCore() {
    val w = size.width
    val h = size.height

    drawRoundRect(
        brush = Brush.verticalGradient(listOf(InvObsidianTop, InvObsidianDeep)),
        topLeft = Offset(w * 0.14f, h * 0.14f),
        size = Size(w * 0.72f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
    )
    drawRoundRect(
        color = InvChromeMid.copy(alpha = 0.72f),
        topLeft = Offset(w * 0.14f, h * 0.14f),
        size = Size(w * 0.72f, h * 0.72f),
        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
        style = Stroke(w * 0.032f)
    )

    val cell = w * 0.13f
    val gap = w * 0.06f
    val start = w * 0.245f
    for (r in 0..2) {
        for (c in 0..2) {
            val active = (r == 1 && c == 1) || (r + c) % 2 == 0
            drawRoundRect(
                brush = if (active) {
                    Brush.verticalGradient(listOf(InvCyanGlow, InvCyanCore))
                } else {
                    Brush.verticalGradient(listOf(InvChromeLight.copy(alpha = 0.65f), InvChromeDark))
                },
                topLeft = Offset(start + c * (cell + gap), start + r * (cell + gap)),
                size = Size(cell, cell),
                cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
            )
        }
    }
}

/** Sleek obsidian removable drive chassis with silver edge and cyan LED slot */
private fun DrawScope.drawInvaderDriveBlock() {
    val w = size.width
    val h = size.height

    val body = Path().apply {
        moveTo(w * 0.12f, h * 0.34f)
        lineTo(w * 0.86f, h * 0.26f)
        lineTo(w * 0.90f, h * 0.70f)
        lineTo(w * 0.16f, h * 0.78f)
        close()
    }
    drawPath(body, Brush.verticalGradient(listOf(InvObsidianTop, InvObsidianDeep)))
    drawPath(body, InvChromeLight.copy(alpha = 0.65f), style = Stroke(w * 0.032f))
    drawCyanGlowStrip(Offset(w * 0.26f, h * 0.66f), Offset(w * 0.74f, h * 0.60f), w * 0.042f)
    drawLine(InvChromeLight.copy(alpha = 0.55f), Offset(w * 0.24f, h * 0.44f), Offset(w * 0.76f, h * 0.38f), w * 0.032f, StrokeCap.Round)
}

/** Standing obsidian glass document plate on slanted brushed-silver base (`TXT`/`DOC` style) */
private fun DrawScope.drawInvaderDocumentMonolith() {
    val w = size.width
    val h = size.height
    drawMonolithBase()

    val slab = Path().apply {
        moveTo(w * 0.22f, h * 0.16f)
        lineTo(w * 0.78f, h * 0.08f)
        lineTo(w * 0.78f, h * 0.74f)
        lineTo(w * 0.22f, h * 0.82f)
        close()
    }
    drawPath(slab, Brush.verticalGradient(listOf(InvObsidianTop, InvObsidianDeep)))
    drawPath(slab, InvChromeMid.copy(alpha = 0.6f), style = Stroke(w * 0.025f))

    // Glowing cyan document text lines
    for (i in 0..3) {
        val yLeft = h * (0.28f + i * 0.12f)
        val yRight = yLeft - h * 0.045f
        val endX = if (i == 3) w * 0.56f else w * 0.68f
        drawCyanGlowStrip(Offset(w * 0.32f, yLeft), Offset(endX, yRight), w * 0.032f)
    }
}
