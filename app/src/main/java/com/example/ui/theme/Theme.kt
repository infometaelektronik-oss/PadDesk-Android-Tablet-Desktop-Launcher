package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AccentPreset
import com.example.model.IconPackStyle
import com.example.model.PadDeskThemePreset
import com.example.model.PersonalizationSettings

@Immutable
data class PadDeskStyleTokens(
    val themePreset: PadDeskThemePreset,
    val iconPack: IconPackStyle,
    val isLight: Boolean,
    val accent: Color,
    val accentLight: Color,
    val wallpaperTop: Color,
    val wallpaperMid: Color,
    val wallpaperBottom: Color,
    val wallpaperLine: Color,
    val taskbarBg: Color,
    val panelBg: Color,
    val windowBg: Color,
    val windowHeaderActive: Color,
    val windowHeaderInactive: Color,
    val glassSheenTop: Color,
    val borderActive: Color,
    val borderInactive: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val windowCorner: Dp,
    val buttonCorner: Dp,
    val glassEnabled: Boolean,
    val neonGreen: Color = AndroidNeonGreen,
    val folderAmber: Color = FolderAmber,
    val closeRed: Color = CloseRed,
    val warningAmber: Color = StatusWarningAmber
)

val LocalPadDeskStyle = staticCompositionLocalOf {
    buildPadDeskTokens(PersonalizationSettings())
}

fun buildPadDeskTokens(settings: PersonalizationSettings): PadDeskStyleTokens {
    val accent = Color(settings.accent.colorHex)
    val accentLight = Color(
        red = (accent.red * 0.72f + 0.28f).coerceAtMost(1f),
        green = (accent.green * 0.72f + 0.28f).coerceAtMost(1f),
        blue = (accent.blue * 0.72f + 0.28f).coerceAtMost(1f),
        alpha = 1f
    )
    val alpha = if (settings.glassEnabled && !settings.gameModeEnabled) {
        settings.glassAlpha.coerceIn(0.64f, 0.96f)
    } else {
        0.99f
    }

    return when (settings.themePreset) {
        PadDeskThemePreset.WIN7_AERO -> PadDeskStyleTokens(
            themePreset = settings.themePreset,
            iconPack = settings.iconPack,
            isLight = false,
            accent = accent,
            accentLight = accentLight,
            wallpaperTop = Color(0xFF0A2444),
            wallpaperMid = Color(0xFF144B7A),
            wallpaperBottom = Color(0xFF0A1D36),
            wallpaperLine = Color(0xFF53B4FF),
            taskbarBg = Color(0xFF0B223C).copy(alpha = (alpha * 0.92f).coerceAtLeast(0.70f)),
            panelBg = Color(0xFF0E2A4A).copy(alpha = alpha),
            windowBg = Color(0xFF10243C).copy(alpha = alpha),
            windowHeaderActive = Color(0xFF1E5288).copy(alpha = (alpha + 0.06f).coerceAtMost(1f)),
            windowHeaderInactive = Color(0xFF172C46).copy(alpha = alpha),
            glassSheenTop = Color.White.copy(alpha = 0.24f),
            borderActive = Color(0xFF6EC4FF),
            borderInactive = Color(0xFF3F6890),
            textPrimary = Color(0xFFF6FBFF),
            textSecondary = Color(0xFFC2DDF5),
            textMuted = Color(0xFF8AAEC9),
            windowCorner = 12.dp,
            buttonCorner = 8.dp,
            glassEnabled = settings.glassEnabled && !settings.gameModeEnabled
        )
        PadDeskThemePreset.WIN11_FROST -> PadDeskStyleTokens(
            themePreset = settings.themePreset,
            iconPack = settings.iconPack,
            isLight = false,
            accent = accent,
            accentLight = accentLight,
            wallpaperTop = Color(0xFF0A162B),
            wallpaperMid = Color(0xFF153B75),
            wallpaperBottom = Color(0xFF091324),
            wallpaperLine = Color(0xFF3E95FF),
            taskbarBg = Color(0xFF0F203A).copy(alpha = (alpha * 0.96f).coerceIn(0.84f, 0.96f)),
            panelBg = Color(0xFF132238).copy(alpha = alpha),
            windowBg = Color(0xFF152338).copy(alpha = alpha),
            windowHeaderActive = Color(0xFF1F3352).copy(alpha = (alpha + 0.04f).coerceAtMost(1f)),
            windowHeaderInactive = Color(0xFF152033).copy(alpha = alpha),
            glassSheenTop = Color.White.copy(alpha = 0.16f),
            borderActive = accent.copy(alpha = 0.85f),
            borderInactive = Color(0xFF2E4361),
            textPrimary = Color(0xFFF4F7FB),
            textSecondary = Color(0xFFB3C4DC),
            textMuted = Color(0xFF7B90B0),
            windowCorner = 14.dp,
            buttonCorner = 10.dp,
            glassEnabled = settings.glassEnabled && !settings.gameModeEnabled
        )
        PadDeskThemePreset.WIN10_FLAT -> PadDeskStyleTokens(
            themePreset = settings.themePreset,
            iconPack = settings.iconPack,
            isLight = false,
            accent = accent,
            accentLight = accentLight,
            wallpaperTop = Color(0xFF0B111A),
            wallpaperMid = Color(0xFF111C2C),
            wallpaperBottom = Color(0xFF0A0F17),
            wallpaperLine = Color(0xFF1E3A5F),
            taskbarBg = Color(0xFF10151C),
            panelBg = Color(0xFF171E28),
            windowBg = Color(0xFF151C25),
            windowHeaderActive = Color(0xFF1F2B3B),
            windowHeaderInactive = Color(0xFF181E27),
            glassSheenTop = Color.Transparent,
            borderActive = accent,
            borderInactive = Color(0xFF2B3645),
            textPrimary = Color(0xFFF2F6FC),
            textSecondary = Color(0xFF9FB0C7),
            textMuted = Color(0xFF6B7D96),
            windowCorner = 2.dp,
            buttonCorner = 2.dp,
            glassEnabled = false
        )
        PadDeskThemePreset.CLASSIC_LIGHT -> PadDeskStyleTokens(
            themePreset = settings.themePreset,
            iconPack = settings.iconPack,
            isLight = true,
            accent = accent,
            accentLight = accentLight,
            wallpaperTop = Color(0xFFD7E8FA),
            wallpaperMid = Color(0xFFBDD8F5),
            wallpaperBottom = Color(0xFFCDE2F7),
            wallpaperLine = Color(0xFF7CB4ED),
            taskbarBg = Color(0xFFEDF3FA).copy(alpha = alpha),
            panelBg = Color(0xFFF4F8FC).copy(alpha = alpha),
            windowBg = Color(0xFFF8FAFD).copy(alpha = alpha),
            windowHeaderActive = Color(0xFFE3EEF9),
            windowHeaderInactive = Color(0xFFEAEFF5),
            glassSheenTop = Color.White.copy(alpha = 0.65f),
            borderActive = accent,
            borderInactive = Color(0xFFB8C7D9),
            textPrimary = Color(0xFF102033),
            textSecondary = Color(0xFF3E526B),
            textMuted = Color(0xFF687E99),
            windowCorner = 10.dp,
            buttonCorner = 8.dp,
            glassEnabled = settings.glassEnabled && !settings.gameModeEnabled
        )
        PadDeskThemePreset.PADDESK_NEON -> PadDeskStyleTokens(
            themePreset = settings.themePreset,
            iconPack = settings.iconPack,
            isLight = false,
            accent = accent,
            accentLight = accentLight,
            wallpaperTop = DesktopDeepNavy,
            wallpaperMid = DesktopHorizonBlue,
            wallpaperBottom = DesktopDeepNavy,
            wallpaperLine = DesktopAccentLine,
            taskbarBg = TaskbarSurface.copy(alpha = alpha),
            panelBg = Color(0xFF0C1726).copy(alpha = alpha),
            windowBg = WindowSurface.copy(alpha = alpha),
            windowHeaderActive = WindowTitleActive.copy(alpha = (alpha + 0.05f).coerceAtMost(1f)),
            windowHeaderInactive = Color(0xFF111B28).copy(alpha = alpha),
            glassSheenTop = accentLight.copy(alpha = 0.22f),
            borderActive = accent,
            borderInactive = WindowBorderInactive,
            textPrimary = TextPrimary,
            textSecondary = TextSecondary,
            textMuted = TextMuted,
            windowCorner = 12.dp,
            buttonCorner = 8.dp,
            glassEnabled = settings.glassEnabled && !settings.gameModeEnabled
        )
    }
}

private val PadDeskShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun PadDeskTheme(
    settings: PersonalizationSettings = PersonalizationSettings(),
    content: @Composable () -> Unit
) {
    val tokens = buildPadDeskTokens(settings)
    val colorScheme = if (tokens.isLight) {
        lightColorScheme(
            primary = tokens.accent,
            onPrimary = Color.White,
            primaryContainer = tokens.windowHeaderActive,
            onPrimaryContainer = tokens.textPrimary,
            secondary = AndroidNeonGreen,
            onSecondary = DesktopDeepNavy,
            background = tokens.wallpaperTop,
            onBackground = tokens.textPrimary,
            surface = tokens.windowBg,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.panelBg,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.borderInactive,
            outlineVariant = tokens.borderActive,
            error = CloseRed,
            onError = Color.White
        )
    } else {
        darkColorScheme(
            primary = tokens.accent,
            onPrimary = TextPrimary,
            primaryContainer = tokens.windowHeaderActive,
            onPrimaryContainer = tokens.textPrimary,
            secondary = AndroidNeonGreen,
            onSecondary = DesktopDeepNavy,
            background = tokens.wallpaperTop,
            onBackground = tokens.textPrimary,
            surface = tokens.windowBg,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.panelBg,
            onSurfaceVariant = tokens.textSecondary,
            outline = tokens.borderInactive,
            outlineVariant = tokens.borderActive,
            error = CloseRed,
            onError = TextPrimary
        )
    }

    CompositionLocalProvider(LocalPadDeskStyle provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildPadDeskTypography(
                fontPreset = settings.fontFamily,
                scalePreset = settings.fontScale,
                weightPreset = settings.fontWeight
            ),
            shapes = PadDeskShapes,
            content = content
        )
    }
}
