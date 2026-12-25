package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.FontFamilyPreset
import com.example.model.FontScalePreset
import com.example.model.FontWeightPreset

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
    Font(R.font.inter, FontWeight.Bold)
)

val PlusJakartaFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold)
)

val OutfitFontFamily = FontFamily(
    Font(R.font.outfit, FontWeight.Normal),
    Font(R.font.outfit, FontWeight.Medium),
    Font(R.font.outfit, FontWeight.SemiBold),
    Font(R.font.outfit, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

val RobotoMonoFontFamily = FontFamily(
    Font(R.font.roboto_mono, FontWeight.Normal),
    Font(R.font.roboto_mono, FontWeight.Medium),
    Font(R.font.roboto_mono, FontWeight.SemiBold),
    Font(R.font.roboto_mono, FontWeight.Bold)
)

fun resolveFontFamily(preset: FontFamilyPreset): FontFamily = when (preset) {
    FontFamilyPreset.INTER -> InterFontFamily
    FontFamilyPreset.PLUS_JAKARTA -> PlusJakartaFontFamily
    FontFamilyPreset.SPACE_GROTESK -> SpaceGroteskFontFamily
    FontFamilyPreset.OUTFIT -> OutfitFontFamily
    FontFamilyPreset.JETBRAINS_MONO -> JetBrainsMonoFontFamily
    FontFamilyPreset.ROBOTO_MONO -> RobotoMonoFontFamily
}

private fun shiftWeight(base: Int, delta: Int): FontWeight =
    FontWeight((base + delta).coerceIn(300, 800))

fun buildPadDeskTypography(
    fontPreset: FontFamilyPreset = FontFamilyPreset.INTER,
    scalePreset: FontScalePreset = FontScalePreset.NORMAL,
    weightPreset: FontWeightPreset = FontWeightPreset.REGULAR
): Typography {
    val family = resolveFontFamily(fontPreset)
    val s = scalePreset.multiplier
    val d = weightPreset.weightDelta
    return Typography(
        titleLarge = TextStyle(
            fontFamily = family,
            fontWeight = shiftWeight(600, d),
            fontSize = (20f * s).sp,
            lineHeight = (26f * s).sp,
            letterSpacing = (-0.2).sp
        ),
        titleMedium = TextStyle(
            fontFamily = family,
            fontWeight = shiftWeight(600, d),
            fontSize = (15f * s).sp,
            lineHeight = (20f * s).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = family,
            fontWeight = shiftWeight(400, d),
            fontSize = (14f * s).sp,
            lineHeight = (20f * s).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = family,
            fontWeight = shiftWeight(400, d),
            fontSize = (13f * s).sp,
            lineHeight = (18f * s).sp
        ),
        labelMedium = TextStyle(
            fontFamily = family,
            fontWeight = shiftWeight(500, d),
            fontSize = (12f * s).sp,
            lineHeight = (15f * s).sp
        ),
        labelSmall = TextStyle(
            fontFamily = family,
            fontWeight = shiftWeight(400, d),
            fontSize = (11f * s).sp,
            lineHeight = (14f * s).sp
        )
    )
}
