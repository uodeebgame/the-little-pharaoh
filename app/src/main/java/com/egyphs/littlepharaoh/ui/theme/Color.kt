package com.egyphs.littlepharaoh.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Upgraded Stitch brand identity (ref_brandidentity, PSD v8.0 sheet) — supersedes
 * the old Design.md §3.1 teal palette. Token names are kept for call-site stability;
 * values now map to the brand "temple world" palette:
 *  - night scale  (#090B1A temple sky / #111633 indigo night / #192454 lapis stone)
 *  - amber gold   (#FFD166 royal gold)
 *  - cream ink    (#FFF8E7) + muted periwinkle (#B8C0E0)
 */
object PharaohColors {
    // Night-indigo ground scale (was teal-900..600 in Design.md §3.1)
    val Teal900 = Color(0xFF090B1A) // سماء المعبد — app background
    val Teal850 = Color(0xFF111633) // ليل نيلي — sheets & dialogs
    val Teal800 = Color(0xFF192454) // حجر لازوردي — cards, HUD chips
    val Teal700 = Color(0xFF1F285C) // raised surfaces
    val Teal600 = Color(0xFF283A7A) // outlines, dividers

    // Kept for 3D sanctuary framing scrims (now aligned with night-950)
    val SanctuaryIndigo = Color(0xFF090B1A)
    val SanctuaryDeep = Color(0xFF0D1428)

    // Amber gold accents (earned progress, primary CTA, stars, route line, ring)
    val Gold700 = Color(0xFFD97714) // pressed/dark amber
    val Gold500 = Color(0xFFFFD166) // ذهب ملكي — the one accent
    val Gold400 = Color(0xFFFFE3A3) // amber tint highlight
    val Gold200 = Color(0xFFFBE0B4)
    val RoyalGold = Color(0xFFFFD166)

    // Ink & muted hierarchy (cream ink / periwinkle muted)
    val Ink100 = Color(0xFFFFF8E7) // حبر كريمي — primary text & studio plate
    val Ink300 = Color(0xFFB8C0E0) // muted — secondary text
    val Ink500 = Color(0xFF7E86AC) // disabled text, captions (derived darker muted)

    // Semantic feedback states (unchanged from Design.md §3.1)
    val Success = Color(0xFF3E9B6B)
    val ErrorFill = Color(0xFFC4453C)
    val ErrorText = Color(0xFFEF7C72)
}
