#!/usr/bin/env python3
"""Replace EnchantedGemTile3D sprite+overlay rendering with the exact
ref_21glyphspecimen tile construction (faceted SVG gem + relief-carved
font glyph, no separate overlay). Tile is the last function in the file.
"""
from pathlib import Path

P = Path("repo/app/src/main/java/com/egyphs/littlepharaoh/ui/components/EnchantedGem3D.kt")
s = P.read_text(encoding="utf-8")

# imports
for old, new in [
    (
        "import com.egyphs.littlepharaoh.data.GemPalette\n",
        "import com.egyphs.littlepharaoh.data.ArabicContentPack\n"
        "import com.egyphs.littlepharaoh.data.GemPalette\n",
    ),
]:
    assert old in s
    s = s.replace(old, new, 1)

anchor = "import com.egyphs.littlepharaoh.ui.theme.PharaohColors\n"
add = anchor + """import androidx.compose.material3.Text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.egyphs.littlepharaoh.ui.theme.EgyptianHieroglyphsFamily
"""
assert anchor in s
s = s.replace(anchor, add, 1)

start = s.index("/**\n * Enchanted Gem Tile (S-07")
new_tile = r"""/**
 * Specimen tile palette — exact gradient stops & glyph tones from
 * ref_21glyphspecimen SVG defs (ruby/emerald/sapphire/amber/amethyst/turquoise).
 */
private data class SpecimenPalette(
    val baseLight: Color, val baseMid: Color, val baseDark: Color,
    val tableLight: Color, val tableMid: Color, val tableDark: Color,
    val glyphFill: Color, val glyphStroke: Color, val rim: Color
)

private fun specimenPalette(colorId: GemColorId): SpecimenPalette = when (colorId) {
    GemColorId.RED -> SpecimenPalette(
        Color(0xFFFF5E6C), Color(0xFFD91630), Color(0xFF700414),
        Color(0xFFFF6B78), Color(0xFFC9122A), Color(0xFF7A0716),
        Color(0xFF6E0716), Color(0xFF4A020C), Color(0xFFFF8A95)
    )
    GemColorId.GREEN -> SpecimenPalette(
        Color(0xFF70FFAD), Color(0xFF19B54F), Color(0xFF075220),
        Color(0xFF69F59E), Color(0xFF149640), Color(0xFF084F20),
        Color(0xFF074F20), Color(0xFF033313), Color(0xFF7DFFB0)
    )
    GemColorId.BLUE -> SpecimenPalette(
        Color(0xFF75C7FF), Color(0xFF1670FF), Color(0xFF05297A),
        Color(0xFF6BBFFF), Color(0xFF125CD6), Color(0xFF072B78),
        Color(0xFF072C7D), Color(0xFF03194D), Color(0xFF80CEFF)
    )
    GemColorId.GOLD -> SpecimenPalette(
        Color(0xFFFFF08A), Color(0xFFFFA600), Color(0xFF8C4200),
        Color(0xFFFFE675), Color(0xFFE68A00), Color(0xFF8F4300),
        Color(0xFF7D3B00), Color(0xFF542400), Color(0xFFFFE885)
    )
    GemColorId.PURPLE -> SpecimenPalette(
        Color(0xFFEB99FF), Color(0xFF9A26DE), Color(0xFF420570),
        Color(0xFFE080FF), Color(0xFF7F1BC2), Color(0xFF3E066B),
        Color(0xFF40066E), Color(0xFF270245), Color(0xFFEAA3FF)
    )
    GemColorId.TURQUOISE -> SpecimenPalette(
        Color(0xFF94F7FF), Color(0xFF00B4C9), Color(0xFF004E5C),
        Color(0xFF7DF0FA), Color(0xFF0095A8), Color(0xFF004C59),
        Color(0xFF004A57), Color(0xFF002F38), Color(0xFF8CF7FF)
    )
}

/**
 * Enchanted Gem Tile (S-07 / S-08) — faithful recreation of the
 * ref_21glyphspecimen tile: faceted jewel body with the hieroglyph carved INTO
 * it (Noto Sans Egyptian Hieroglyphs relief layers), not an overlay.
 * The photographic Ref_3DGemHierarchy sprites are no longer used here.
 */
@Composable
fun EnchantedGemTile3D(
    palette: GemPalette,
    letter: String?,
    size: Dp = 54.dp,
    glyphSize: Dp = 28.dp,
    isDragged: Boolean = false,
    isLocked: Boolean = false,
    reduceMotion: Boolean = false,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current.density
    val spec = specimenPalette(palette.colorId)

    // Lock pop: placed gem springs into its socket (skipped when reduceMotion).
    val lockScale = remember { Animatable(1f) }
    LaunchedEffect(isLocked) {
        if (isLocked && !reduceMotion) {
            lockScale.snapTo(0.6f)
            lockScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                cameraDistance = 12f * density
                rotationX = if (isDragged) 10f else if (isLocked) 0f else 4f
                rotationY = if (isDragged) -6f else 0f
                scaleX = (if (isDragged) 1.06f else 1f) * lockScale.value
                scaleY = (if (isDragged) 1.06f else 1f) * lockScale.value
                shadowElevation = if (isDragged) 18.dp.toPx() else 0f
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val u = this.size.minDimension / 116f
            fun px(v: Float) = v * u
            fun facet(points: List<Pair<Float, Float>>, color: Color) {
                val path = Path().apply {
                    points.forEachIndexed { idx, (x, y) ->
                        if (idx == 0) moveTo(px(x), px(y)) else lineTo(px(x), px(y))
                    }
                    close()
                }
                drawPath(path, color)
            }

            // Outer jewel base (specimen -base gradient)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(spec.baseLight, spec.baseMid, spec.baseDark),
                    start = Offset(0f, 0f),
                    end = Offset(px(116f), px(116f))
                ),
                topLeft = Offset(px(2f), px(2f)),
                size = Size(px(112f), px(112f)),
                cornerRadius = CornerRadius(px(22f), px(22f))
            )
            // 8 angled bevel facets + 4 corner chamfers (specimen polygons)
            facet(listOf(20f to 4f, 96f to 4f, 86f to 16f, 30f to 16f), Color.White.copy(alpha = 0.46f))
            facet(listOf(4f to 20f, 16f to 30f, 16f to 86f, 4f to 96f), Color.White.copy(alpha = 0.26f))
            facet(listOf(112f to 20f, 112f to 96f, 100f to 86f, 100f to 30f), Color.Black.copy(alpha = 0.26f))
            facet(listOf(20f to 112f, 30f to 100f, 86f to 100f, 96f to 112f), Color.Black.copy(alpha = 0.48f))
            facet(listOf(6f to 18f, 18f to 6f, 30f to 16f, 16f to 30f), Color.White.copy(alpha = 0.62f))
            facet(listOf(98f to 6f, 110f to 18f, 100f to 30f, 86f to 16f), Color.White.copy(alpha = 0.22f))
            facet(listOf(6f to 98f, 16f to 86f, 30f to 100f, 18f to 110f), Color.Black.copy(alpha = 0.20f))
            facet(listOf(110f to 98f, 98f to 110f, 86f to 100f, 100f to 86f), Color.Black.copy(alpha = 0.42f))
            // Crisp facet rim
            drawRoundRect(
                color = spec.rim.copy(alpha = 0.7f),
                topLeft = Offset(px(2.5f), px(2.5f)),
                size = Size(px(111f), px(111f)),
                cornerRadius = CornerRadius(px(21.5f), px(21.5f)),
                style = Stroke(width = px(1.5f))
            )
            // Inner jewel table + glass shine + inner stroke
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(spec.tableLight, spec.tableMid, spec.tableDark),
                    center = Offset(px(48.7f), px(44f)),
                    radius = px(53.4f)
                ),
                topLeft = Offset(px(15f), px(15f)),
                size = Size(px(86f), px(86f)),
                cornerRadius = CornerRadius(px(14f), px(14f))
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.58f),
                        Color.White.copy(alpha = 0.16f),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.22f)
                    ),
                    start = Offset(px(15f), px(15f)),
                    end = Offset(px(101f), px(101f))
                ),
                topLeft = Offset(px(15f), px(15f)),
                size = Size(px(86f), px(86f)),
                cornerRadius = CornerRadius(px(14f), px(14f))
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.48f),
                topLeft = Offset(px(15.5f), px(15.5f)),
                size = Size(px(85f), px(85f)),
                cornerRadius = CornerRadius(px(13.5f), px(13.5f)),
                style = Stroke(width = px(1.2f))
            )
            // Corner starlight sparkles
            val star = Path().apply {
                moveTo(px(96f), px(14f)); lineTo(px(97.5f), px(18.5f)); lineTo(px(102f), px(20f))
                lineTo(px(97.5f), px(21.5f)); lineTo(px(96f), px(26f)); lineTo(px(94.5f), px(21.5f))
                lineTo(px(90f), px(20f)); lineTo(px(94.5f), px(18.5f)); close()
            }
            drawPath(star, Color.White.copy(alpha = 0.92f))
            drawCircle(Color.White.copy(alpha = 0.85f), radius = px(2f), center = Offset(px(20f), px(18f)))
        }

        if (letter != null) {
            // Carved glyph: specimen relief layers (rim light bottom-right,
            // deep shadow top-left, stroke, jewel fill) — no separate overlay art.
            val glyphChar = ArabicContentPack.glyphFor(letter)?.glyphChar ?: letter
            val glyphFontSize = with(LocalDensity.current) { (size * 0.448f).toSp() }
            val glyphStyle = TextStyle(
                fontFamily = EgyptianHieroglyphsFamily,
                fontSize = glyphFontSize,
                lineHeight = glyphFontSize
            )
            Text(
                text = glyphChar,
                style = glyphStyle,
                color = Color.White.copy(alpha = 0.72f),
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(x = size * 0.017f, y = size * 0.019f)
            )
            Text(
                text = glyphChar,
                style = glyphStyle,
                color = Color(0xFF05030A).copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
                modifier = Modifier.offset(x = -size * 0.017f, y = -size * 0.022f)
            )
            Text(
                text = glyphChar,
                style = glyphStyle.copy(
                    drawStyle = Stroke(width = with(LocalDensity.current) { (size * 0.0103f).toPx() })
                ),
                color = spec.glyphStroke,
                textAlign = TextAlign.Center
            )
            Text(
                text = glyphChar,
                style = glyphStyle,
                color = spec.glyphFill,
                textAlign = TextAlign.Center
            )
        }
    }
}
"""
s = s[:start] + new_tile
P.write_text(s, encoding="utf-8")
print("tile rewritten")
