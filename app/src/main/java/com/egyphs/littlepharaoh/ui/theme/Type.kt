package com.egyphs.littlepharaoh.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.egyphs.littlepharaoh.R

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.FontVariation

@OptIn(ExperimentalTextApi::class)
val NotoKufiArabicFamily = FontFamily(
    Font(
        resId = R.font.noto_kufi_arabic,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.noto_kufi_arabic,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.noto_kufi_arabic,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.noto_kufi_arabic,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

/** Noto Sans Egyptian Hieroglyphs — specimen glyph faces (ref_21glyphspecimen). */
val EgyptianHieroglyphsFamily = FontFamily(
    Font(R.font.noto_sans_egyptian_hieroglyphs, FontWeight.Normal)
)

val IbmPlexSansArabicFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

object PharaohTextStyles {
    val Display = TextStyle(
        fontFamily = NotoKufiArabicFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 44.sp
    )
    val ScreenTitle = TextStyle(
        fontFamily = NotoKufiArabicFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 36.sp
    )
    val SectionTitle = TextStyle(
        fontFamily = NotoKufiArabicFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 32.sp
    )
    val Body = TextStyle(
        fontFamily = IbmPlexSansArabicFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 28.sp
    )
    val BodyStrong = TextStyle(
        fontFamily = IbmPlexSansArabicFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 28.sp
    )
    val Caption = TextStyle(
        fontFamily = IbmPlexSansArabicFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 22.sp
    )
    val HudNumber = TextStyle(
        fontFamily = IbmPlexSansArabicFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontFeatureSettings = "tnum"
    )
    val GlyphLetter = TextStyle(
        fontFamily = NotoKufiArabicFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )
}

val LittlePharaohTypography = Typography(
    displayLarge = PharaohTextStyles.Display,
    headlineMedium = PharaohTextStyles.ScreenTitle,
    titleLarge = PharaohTextStyles.SectionTitle,
    bodyLarge = PharaohTextStyles.Body,
    bodyMedium = PharaohTextStyles.BodyStrong,
    labelLarge = PharaohTextStyles.BodyStrong,
    labelMedium = PharaohTextStyles.Caption,
    labelSmall = PharaohTextStyles.GlyphLetter
)
