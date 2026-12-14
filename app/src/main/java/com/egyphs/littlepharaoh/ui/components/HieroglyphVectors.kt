package com.egyphs.littlepharaoh.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.ui.theme.PharaohColors

/**
 * Draws any of the 21 Gardiner signs on a normalized 24x24 grid (20x20 live area, 2dp square-cap chisel stroke)
 * with sunken-relief top bevel shadow as specified in Design.md §7 and Glyphs.md.
 */
@Composable
fun HieroglyphSignCanvas(
    letter: String,
    tint: Color,
    size: Dp = 28.dp,
    sunkenRelief: Boolean = true,
    contentDescription: String? = null,
    modifier: Modifier = Modifier
) {
    val label = contentDescription ?: (ArabicContentPack.glyphFor(letter)?.shapeAr ?: letter)
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { this.contentDescription = label }
    ) {
        val scale = this.size.minDimension / 24f
        val strokePx = 2.0f * scale
        val path = buildHieroglyphPath(letter, scale)
        val dotOffset = buildHieroglyphDot(letter, scale)

        if (sunkenRelief) {
            // Sunken chisel shadow along the upper edge (1dp equivalent downward/inward cut)
            translate(left = 0f, top = -0.8f * scale) {
                drawPath(
                    path = path,
                    color = Color.Black.copy(alpha = 0.42f),
                    style = Stroke(
                        width = strokePx,
                        cap = StrokeCap.Square,
                        join = StrokeJoin.Miter
                    )
                )
            }
        }

        drawPath(
            path = path,
            color = tint,
            style = Stroke(
                width = strokePx,
                cap = StrokeCap.Square,
                join = StrokeJoin.Miter
            )
        )

        if (dotOffset != null) {
            drawCircle(
                color = tint,
                radius = 1.15f * scale,
                center = dotOffset
            )
        }
    }
}

private fun buildHieroglyphDot(letter: String, s: Float): Offset? = when (letter) {
    "ا" -> Offset(9.2f * s, 6.0f * s)   // Vulture eye
    "ل" -> Offset(8.2f * s, 7.6f * s)   // Lion eye
    "و" -> Offset(14.5f * s, 6.2f * s)  // Quail chick eye
    else -> null
}

private fun buildHieroglyphPath(letter: String, s: Float): Path {
    val p = Path()
    fun x(v: Float) = v * s
    fun y(v: Float) = v * s

    when (letter) {
        // 1. ا - G1 Vulture in profile
        "ا" -> {
            p.moveTo(x(6f), y(6f))
            p.lineTo(x(9.5f), y(4f))
            p.lineTo(x(12.5f), y(6f))
            p.lineTo(x(15f), y(11f))
            p.lineTo(x(18.5f), y(17.5f))
            p.lineTo(x(13.5f), y(17.5f))
            p.lineTo(x(9.5f), y(13.5f))
            p.lineTo(x(9.5f), y(8.5f))
            p.moveTo(x(12f), y(16f))
            p.lineTo(x(12f), y(20.5f))
            p.lineTo(x(15.5f), y(20.5f))
            p.moveTo(x(9f), y(16.5f))
            p.lineTo(x(8.5f), y(20.5f))
        }
        // 2. ب - D58 Lower leg with foot
        "ب" -> {
            p.moveTo(x(9.5f), y(3.5f))
            p.lineTo(x(9.5f), y(18f))
            p.lineTo(x(17.5f), y(18f))
            p.lineTo(x(17.5f), y(20.5f))
            p.lineTo(x(6.8f), y(20.5f))
            p.lineTo(x(6.8f), y(3.5f))
        }
        // 3. ت - X1 Semicircular bread loaf
        "ت" -> {
            p.moveTo(x(3.5f), y(16.5f))
            p.arcTo(
                rect = Rect(x(3.5f), y(8f), x(20.5f), y(25f)),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            p.close()
        }
        // 4. ج - W11 Jar stand
        "ج" -> {
            p.moveTo(x(5.5f), y(4.5f))
            p.lineTo(x(18.5f), y(4.5f))
            p.lineTo(x(16.5f), y(9.5f))
            p.lineTo(x(18f), y(20f))
            p.lineTo(x(6f), y(20f))
            p.lineTo(x(7.5f), y(9.5f))
            p.close()
            p.moveTo(x(9.5f), y(12.5f))
            p.lineTo(x(14.5f), y(20f))
        }
        // 5. ح - V28 Twisted lamp wick
        "ح" -> {
            p.moveTo(x(12f), y(3.5f))
            p.lineTo(x(15.5f), y(6.8f))
            p.lineTo(x(9f), y(11.2f))
            p.lineTo(x(15.5f), y(15.5f))
            p.lineTo(x(12f), y(20.5f))
            p.lineTo(x(8.5f), y(15.5f))
            p.lineTo(x(15f), y(11.2f))
            p.lineTo(x(8.5f), y(6.8f))
            p.close()
        }
        // 6. خ - Aa1 Canonical barred circle
        "خ" -> {
            p.addOval(Rect(x(4.5f), y(4.5f), x(19.5f), y(19.5f)))
            p.moveTo(x(5.2f), y(9.5f))
            p.lineTo(x(18.8f), y(9.5f))
            p.moveTo(x(5.2f), y(14.5f))
            p.lineTo(x(18.8f), y(14.5f))
        }
        // 7. د - D46 Open hand
        "د" -> {
            p.moveTo(x(4f), y(15.5f))
            p.lineTo(x(11f), y(15.5f))
            p.lineTo(x(19.5f), y(15.5f))
            p.moveTo(x(4f), y(12f))
            p.lineTo(x(10.5f), y(12f))
            p.lineTo(x(17.5f), y(9.5f))
            p.moveTo(x(11f), y(12f))
            p.lineTo(x(11f), y(17.5f))
            p.lineTo(x(4f), y(17.5f))
        }
        // 8. ر - D21 Mouth (pointed oval)
        "ر" -> {
            p.moveTo(x(3.5f), y(12f))
            p.quadraticTo(x(12f), y(6.2f), x(20.5f), y(12f))
            p.quadraticTo(x(12f), y(17.8f), x(3.5f), y(12f))
            p.close()
        }
        // 9. ز - O34 Door bolt
        "ز" -> {
            p.moveTo(x(3.5f), y(12f))
            p.lineTo(x(20.5f), y(12f))
            p.moveTo(x(9.5f), y(8.5f))
            p.lineTo(x(9.5f), y(15.5f))
            p.lineTo(x(14.5f), y(15.5f))
            p.lineTo(x(14.5f), y(8.5f))
            p.close()
        }
        // 10. س - S29 Folded cloth
        "س" -> {
            p.moveTo(x(8.5f), y(19.5f))
            p.lineTo(x(8.5f), y(7.2f))
            p.arcTo(
                rect = Rect(x(8.5f), y(4f), x(15.5f), y(10.5f)),
                startAngleDegrees = 180f,
                sweepAngleDegrees = 180f,
                forceMoveTo = false
            )
            p.lineTo(x(15.5f), y(15f))
            p.lineTo(x(12f), y(15f))
        }
        // 11. ش - N37 Pool of water
        "ش" -> {
            p.addRect(Rect(x(3.8f), y(7.5f), x(20.2f), y(16.5f)))
            p.moveTo(x(6f), y(12f))
            p.lineTo(x(9f), y(10.5f))
            p.lineTo(x(12f), y(13.5f))
            p.lineTo(x(15f), y(10.5f))
            p.lineTo(x(18f), y(12f))
        }
        // 12. ع - D36 Forearm and palm
        "ع" -> {
            p.moveTo(x(4f), y(9f))
            p.lineTo(x(4f), y(16.5f))
            p.lineTo(x(14.5f), y(16.5f))
            p.lineTo(x(19.8f), y(13f))
            p.lineTo(x(15.5f), y(13f))
        }
        // 13. ف - I9 Horned viper
        "ف" -> {
            p.moveTo(x(6f), y(8.5f))
            p.lineTo(x(4.5f), y(5f))
            p.moveTo(x(8.8f), y(8.5f))
            p.lineTo(x(9.5f), y(5f))
            p.moveTo(x(5.5f), y(11f))
            p.lineTo(x(9.5f), y(10f))
            p.lineTo(x(13f), y(15.5f))
            p.lineTo(x(19.5f), y(15.5f))
        }
        // 14. ق - N29 Hill slope
        "ق" -> {
            p.moveTo(x(3.5f), y(18f))
            p.lineTo(x(20.5f), y(18f))
            p.lineTo(x(20.5f), y(7.5f))
            p.quadraticTo(x(11f), y(8.5f), x(3.5f), y(18f))
            p.close()
        }
        // 15. ك - V31 Basket with handle
        "ك" -> {
            p.moveTo(x(4f), y(8.5f))
            p.lineTo(x(17.5f), y(8.5f))
            p.lineTo(x(15.5f), y(17.5f))
            p.lineTo(x(6f), y(17.5f))
            p.close()
            p.moveTo(x(17.2f), y(10f))
            p.lineTo(x(20.2f), y(10f))
            p.lineTo(x(20.2f), y(15f))
            p.lineTo(x(16.2f), y(15f))
        }
        // 16. ل - E23 Recumbent lion
        "ل" -> {
            p.moveTo(x(4f), y(17.5f))
            p.lineTo(x(19.5f), y(17.5f))
            p.moveTo(x(6.5f), y(17.5f))
            p.lineTo(x(7f), y(6f))
            p.lineTo(x(10.5f), y(6f))
            p.lineTo(x(11.5f), y(11f))
            p.lineTo(x(17.5f), y(11f))
            p.lineTo(x(18.5f), y(17.5f))
            p.moveTo(x(18.5f), y(12f))
            p.lineTo(x(20.5f), y(8.5f))
        }
        // 17. م - G17 Owl facing viewer
        "م" -> {
            p.moveTo(x(7.5f), y(6.5f))
            p.lineTo(x(9.5f), y(4.5f))
            p.lineTo(x(14.5f), y(4.5f))
            p.lineTo(x(16.5f), y(6.5f))
            p.lineTo(x(15.5f), y(16.5f))
            p.lineTo(x(8.5f), y(16.5f))
            p.close()
            p.moveTo(x(10f), y(8.5f))
            p.lineTo(x(12f), y(10.5f))
            p.lineTo(x(14f), y(8.5f))
            p.moveTo(x(10.5f), y(16.5f))
            p.lineTo(x(10.5f), y(20f))
            p.moveTo(x(13.5f), y(16.5f))
            p.lineTo(x(13.5f), y(20f))
        }
        // 18. ن - N35 Single zigzag water ripple
        "ن" -> {
            p.moveTo(x(3.5f), y(12f))
            p.lineTo(x(6.3f), y(8.5f))
            p.lineTo(x(9.1f), y(15.5f))
            p.lineTo(x(12f), y(8.5f))
            p.lineTo(x(14.8f), y(15.5f))
            p.lineTo(x(17.7f), y(8.5f))
            p.lineTo(x(20.5f), y(12f))
        }
        // 19. ه - O4 Reed shelter plan (spiral courtyard)
        "ه" -> {
            p.moveTo(x(14.5f), y(19.5f))
            p.lineTo(x(19.5f), y(19.5f))
            p.lineTo(x(19.5f), y(4.5f))
            p.lineTo(x(4.5f), y(4.5f))
            p.lineTo(x(4.5f), y(19.5f))
            p.lineTo(x(10.5f), y(19.5f))
            p.lineTo(x(10.5f), y(10.5f))
            p.lineTo(x(14.5f), y(10.5f))
        }
        // 20. و - G43 Quail chick standing in profile
        "و" -> {
            p.moveTo(x(18f), y(6.5f))
            p.lineTo(x(14.5f), y(5f))
            p.lineTo(x(12.2f), y(7.5f))
            p.lineTo(x(7f), y(11.5f))
            p.lineTo(x(4.8f), y(14.8f))
            p.lineTo(x(13f), y(15.5f))
            p.lineTo(x(15.5f), y(9.5f))
            p.moveTo(x(9.5f), y(15.5f))
            p.lineTo(x(9.5f), y(20f))
            p.moveTo(x(12.5f), y(15.5f))
            p.lineTo(x(13.5f), y(20f))
        }
        // 21. ي - M17A Double reed leaves
        else -> {
            p.moveTo(x(7.5f), y(20f))
            p.lineTo(x(7.5f), y(5f))
            p.lineTo(x(10.8f), y(7.5f))
            p.lineTo(x(10.8f), y(13.5f))
            p.lineTo(x(7.5f), y(13.5f))

            p.moveTo(x(14f), y(20f))
            p.lineTo(x(14f), y(5f))
            p.lineTo(x(17.3f), y(7.5f))
            p.lineTo(x(17.3f), y(13.5f))
            p.lineTo(x(14f), y(13.5f))
        }
    }
    return p
}

/**
 * Draws the carved emblem for each of the 10 gates (Design.md §8 / A-13) around seals and map doors.
 */
@Composable
fun GateEmblemCanvas(
    emblemId: String,
    tint: Color = PharaohColors.Gold400,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val s = this.size.minDimension / 24f
        val stroke = Stroke(width = 1.6f * s, cap = StrokeCap.Square, join = StrokeJoin.Miter)
        drawGateEmblemPath(emblemId, s, tint, stroke)
    }
}

private fun DrawScope.drawGateEmblemPath(
    emblemId: String,
    s: Float,
    tint: Color,
    stroke: Stroke
) {
    val p = Path()
    when (emblemId) {
        "quake" -> { // Zigzag tremor pillars
            p.moveTo(4f * s, 16f * s); p.lineTo(8f * s, 9f * s); p.lineTo(12f * s, 15f * s)
            p.lineTo(16f * s, 8f * s); p.lineTo(20f * s, 16f * s)
        }
        "knives" -> { // Crossed temple blades
            p.moveTo(5f * s, 19f * s); p.lineTo(18f * s, 5f * s)
            p.moveTo(19f * s, 19f * s); p.lineTo(6f * s, 5f * s)
        }
        "flame" -> { // Sacred brazier flame
            p.moveTo(12f * s, 4f * s)
            p.lineTo(17f * s, 12f * s)
            p.lineTo(14.5f * s, 18.5f * s)
            p.lineTo(9.5f * s, 18.5f * s)
            p.lineTo(7f * s, 12f * s)
            p.close()
        }
        "veil" -> { // Draped Osirian arch
            p.moveTo(5f * s, 20f * s); p.lineTo(5f * s, 6f * s)
            p.lineTo(19f * s, 6f * s); p.lineTo(19f * s, 20f * s)
            p.moveTo(5f * s, 10f * s); p.quadraticTo(12f * s, 14f * s, 19f * s, 10f * s)
        }
        "advance" -> { // Pyramid & obelisk spear
            p.moveTo(12f * s, 4f * s); p.lineTo(19f * s, 18f * s); p.lineTo(5f * s, 18f * s); p.close()
        }
        "valiant" -> { // Shield & lance
            p.moveTo(6f * s, 5f * s); p.lineTo(18f * s, 5f * s); p.lineTo(16f * s, 16f * s)
            p.lineTo(12f * s, 20f * s); p.lineTo(8f * s, 16f * s); p.close()
        }
        "awe" -> { // Eye / Horus brow
            p.moveTo(4f * s, 12f * s); p.quadraticTo(12f * s, 6f * s, 20f * s, 12f * s)
            p.quadraticTo(12f * s, 18f * s, 4f * s, 12f * s)
            drawCircle(tint, radius = 2.2f * s, center = Offset(12f * s, 12f * s))
        }
        "horizon" -> { // Akhet twin hills & rising sun
            p.moveTo(3.5f * s, 18f * s); p.lineTo(8.5f * s, 11f * s); p.lineTo(12f * s, 15f * s)
            p.lineTo(15.5f * s, 11f * s); p.lineTo(20.5f * s, 18f * s)
            drawCircle(tint, radius = 2.8f * s, center = Offset(12f * s, 9f * s), style = stroke)
        }
        "heat" -> { // Solar disc & rays
            drawCircle(tint, radius = 4f * s, center = Offset(12f * s, 12f * s), style = stroke)
            for (deg in 0 until 360 step 45) {
                val rad = Math.toRadians(deg.toDouble())
                p.moveTo((12f + 6f * kotlin.math.cos(rad).toFloat()) * s, (12f + 6f * kotlin.math.sin(rad).toFloat()) * s)
                p.lineTo((12f + 8.5f * kotlin.math.cos(rad).toFloat()) * s, (12f + 8.5f * kotlin.math.sin(rad).toFloat()) * s)
            }
        }
        else -> { // Cavern arch & Ished branch
            p.moveTo(5f * s, 19f * s); p.lineTo(5f * s, 11f * s)
            p.arcTo(Rect(5f * s, 4f * s, 19f * s, 18f * s), 180f, 180f, false)
            p.lineTo(19f * s, 19f * s)
            p.moveTo(12f * s, 19f * s); p.lineTo(12f * s, 10f * s)
        }
    }
    drawPath(p, color = tint, style = stroke)
}
