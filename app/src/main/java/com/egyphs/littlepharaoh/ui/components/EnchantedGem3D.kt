package com.egyphs.littlepharaoh.ui.components

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.egyphs.littlepharaoh.R
import com.egyphs.littlepharaoh.data.GemColorId
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.data.GemPalette
import com.egyphs.littlepharaoh.ui.theme.PharaohColors
import androidx.compose.material3.Text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.egyphs.littlepharaoh.ui.theme.EgyptianHieroglyphsFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin


/**
 * Full-bleed temple backdrop with subtle 3D camera parallax and dark sanctuary scrim
 * preserving WCAG contrast for all Arabic typography.
 */
@Composable
fun TempleBackdropLayer(
    @DrawableRes backdropRes: Int,
    reduceMotion: Boolean,
    dimAlpha: Float = 0.42f,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "backdrop_parallax")
    val drift by if (reduceMotion) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "parallax_offset"
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = backdropRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.05f
                    scaleY = 1.05f
                    translationX = if (reduceMotion) 0f else drift * 12f
                    translationY = if (reduceMotion) 0f else drift * 6f
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            PharaohColors.Teal900.copy(alpha = (dimAlpha + 0.14f).coerceAtMost(0.78f)),
                            PharaohColors.Teal900.copy(alpha = (dimAlpha * 0.75f).coerceAtMost(0.65f)),
                            PharaohColors.SanctuaryIndigo.copy(alpha = (dimAlpha + 0.18f).coerceAtMost(0.82f))
                        )
                    )
                )
        )
        if (!reduceMotion) {
            FloatingTempleDustLayer(modifier = Modifier.fillMaxSize())
        }
    }
}

/**
 * Ambient volumetric gold dust motes gently rising through the temple light shafts.
 */
@Composable
fun FloatingTempleDustLayer(
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "temple_dust")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dust_phase"
    )

    val particles = remember {
        List(18) { i ->
            val fx = ((i * 37 + 13) % 100) / 100f
            val fy = ((i * 53 + 7) % 100) / 100f
            val radius = 1.5f + (i % 3) * 0.9f
            val speed = 0.6f + (i % 4) * 0.25f
            Triple(fx, fy, Pair(radius, speed))
        }
    }

    Canvas(modifier = modifier) {
        particles.forEachIndexed { idx, (fx, fy, meta) ->
            val (rad, speed) = meta
            val y = ((fy - phase * speed) % 1f + 1f) % 1f
            val x = fx + 0.015f * sin((phase * 2f * PI + idx).toFloat())
            val alpha = 0.18f + 0.16f * sin((y * PI).toFloat())
            drawCircle(
                color = PharaohColors.Gold400.copy(alpha = alpha.coerceIn(0f, 0.35f)),
                radius = rad * density,
                center = Offset(x * size.width, y * size.height)
            )
        }
    }
}

/**
 * 3D Study Circle (S-06): SOLID sampled Stitch color only (decision D1 supersedes
 * the old P-10 pattern mandate for circles), zero glyphs, no stripes/cross-lines.
 */
@Composable
fun StudyGemCircle(
    palette: GemPalette,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val base = Color(palette.baseHex)
    val light = Color(palette.facetLightHex)
    val dark = Color(palette.facetDarkHex)

    Canvas(modifier = modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(light, base, dark),
                center = Offset(center.x - r * 0.28f, center.y - r * 0.28f),
                radius = r * 1.25f
            ),
            radius = r,
            center = center
        )

        // Solid color only (D1): no stripe/crosshatch/dot/ring pattern overlay.

        drawCircle(
            color = PharaohColors.Ink100.copy(alpha = 0.45f),
            radius = r - 1.dp.toPx(),
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

/**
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
