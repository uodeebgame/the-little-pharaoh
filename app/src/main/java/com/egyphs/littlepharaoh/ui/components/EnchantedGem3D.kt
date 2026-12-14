package com.egyphs.littlepharaoh.ui.components

import android.graphics.RuntimeShader
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.egyphs.littlepharaoh.data.GemPalette
import com.egyphs.littlepharaoh.data.TilePattern
import com.egyphs.littlepharaoh.ui.theme.PharaohColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val GEM_SHIMMER_AGSL = """
    uniform float2 resolution;
    uniform float time;
    uniform float4 baseColor;
    uniform float4 highlightColor;
    half4 main(float2 fragCoord) {
        float2 uv = fragCoord / max(resolution, float2(1.0));
        float sweep = sin((uv.x * 1.4 - uv.y * 0.9) * 3.14159 - time * 2.2);
        float sheen = smoothstep(0.68, 0.98, sweep);
        float bevel = smoothstep(0.0, 0.25, 1.0 - uv.y) * 0.16;
        half4 col = mix(half4(baseColor), half4(highlightColor), half(sheen * 0.35 + bevel));
        return col;
    }
"""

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
 * 3D Study Circle (S-06 / P-10): shows color + permanent accessibility pattern only, zero glyphs.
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

        // Subtle inner facet ring + pattern clipped to circle
        val inset = 4.dp.toPx()
        clipRect(inset, inset, this.size.width - inset, this.size.height - inset) {
            drawTilePattern(
                pattern = palette.pattern,
                patternColor = PharaohColors.Ink100.copy(alpha = 0.52f),
                boxSize = this.size,
                insetPx = inset
            )
        }

        drawCircle(
            color = PharaohColors.Ink100.copy(alpha = 0.45f),
            radius = r - 1.dp.toPx(),
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )
    }
}

/**
 * 3D 8-Facet Beveled Enchanted Gem Tile (S-07 / S-08 / P-12):
 * Combines 3D perspective pitch, multi-facet crystal bevels, AGSL shimmer (API 33+) or gradient fallback,
 * permanent color-blind pattern inset 4dp, and sunken-relief hieroglyph ink.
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
    val baseColor = Color(palette.baseHex)
    val lightColor = Color(palette.facetLightHex)
    val darkColor = Color(palette.facetDarkHex)
    val glyphInk = Color(palette.glyphInkHex)

    val shaderState = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !reduceMotion) {
            runCatching { RuntimeShader(GEM_SHIMMER_AGSL) }.getOrNull()
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            // RuntimeShader reference released when tile leaves composition
        }
    }

    val shimmerTime by if (!reduceMotion && shaderState != null) {
        val inf = rememberInfiniteTransition(label = "gem_sheen")
        inf.animateFloat(
            initialValue = 0f,
            targetValue = 6.283f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
            label = "sheen_t"
        )
    } else {
        remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .graphicsLayer {
                cameraDistance = 12f * density
                rotationX = if (isDragged) 10f else if (isLocked) 0f else 4f
                rotationY = if (isDragged) -6f else 0f
                scaleX = if (isDragged) 1.06f else 1f
                scaleY = if (isDragged) 1.06f else 1f
                shadowElevation = if (isDragged) 18.dp.toPx() else 0f
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val corner = 10.dp.toPx()
            val bevel = 6.dp.toPx()

            // Outer chamfered stone-gem body
            val fallbackBrush = Brush.linearGradient(
                colors = listOf(lightColor, baseColor, darkColor),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
            val fillBrush: Brush = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shaderState != null) {
                runCatching {
                    shaderState.setFloatUniform("resolution", w, h)
                    shaderState.setFloatUniform("time", shimmerTime)
                    shaderState.setFloatUniform("baseColor", baseColor.red, baseColor.green, baseColor.blue, 1f)
                    shaderState.setFloatUniform("highlightColor", lightColor.red, lightColor.green, lightColor.blue, 1f)
                    ShaderBrush(shaderState)
                }.getOrElse { fallbackBrush }
            } else {
                fallbackBrush
            }

            drawRoundRect(
                brush = fillBrush,
                cornerRadius = CornerRadius(corner, corner)
            )

            // 8-facet beveled top & bottom specular planes
            val topFacet = Path().apply {
                moveTo(corner * 0.4f, 0f)
                lineTo(w - corner * 0.4f, 0f)
                lineTo(w - bevel, bevel)
                lineTo(bevel, bevel)
                close()
            }
            drawPath(topFacet, color = Color.White.copy(alpha = 0.28f))

            val bottomFacet = Path().apply {
                moveTo(bevel, h - bevel)
                lineTo(w - bevel, h - bevel)
                lineTo(w - corner * 0.4f, h)
                lineTo(corner * 0.4f, h)
                close()
            }
            drawPath(bottomFacet, color = darkColor.copy(alpha = 0.72f))

            // Permanent color-blind geometric pattern inset 4dp from edge (Design.md §8)
            val inset = 4.dp.toPx()
            drawTilePattern(
                pattern = palette.pattern,
                patternColor = PharaohColors.Ink100.copy(alpha = 0.48f),
                boxSize = this.size,
                insetPx = inset
            )

            // Inner gem table recess
            drawRoundRect(
                color = baseColor.copy(alpha = 0.68f),
                topLeft = Offset(bevel * 1.15f, bevel * 1.15f),
                size = Size(w - bevel * 2.3f, h - bevel * 2.3f),
                cornerRadius = CornerRadius(corner * 0.6f, corner * 0.6f)
            )

            // Crisp metallic rim
            drawRoundRect(
                color = if (isLocked) PharaohColors.Gold400 else PharaohColors.Ink100.copy(alpha = 0.36f),
                cornerRadius = CornerRadius(corner, corner),
                style = Stroke(width = if (isLocked) 2.dp.toPx() else 1.2.dp.toPx())
            )
        }

        if (letter != null) {
            HieroglyphSignCanvas(
                letter = letter,
                tint = glyphInk,
                size = glyphSize,
                sunkenRelief = true
            )
        }
    }
}

private fun DrawScope.drawTilePattern(
    pattern: TilePattern,
    patternColor: Color,
    boxSize: Size,
    insetPx: Float
) {
    val left = insetPx
    val top = insetPx
    val right = boxSize.width - insetPx
    val bottom = boxSize.height - insetPx
    val w = (right - left).coerceAtLeast(1f)
    val h = (bottom - top).coerceAtLeast(1f)

    when (pattern) {
        TilePattern.DOTS4 -> {
            val r = 1.8.dp.toPx()
            drawCircle(patternColor, r, Offset(left + w * 0.16f, top + h * 0.16f))
            drawCircle(patternColor, r, Offset(right - w * 0.16f, top + h * 0.16f))
            drawCircle(patternColor, r, Offset(left + w * 0.16f, bottom - h * 0.16f))
            drawCircle(patternColor, r, Offset(right - w * 0.16f, bottom - h * 0.16f))
        }
        TilePattern.STRIPES45 -> {
            val step = 6.dp.toPx()
            var d = -h
            while (d < w + h) {
                drawLine(
                    color = patternColor,
                    start = Offset((left + d).coerceIn(left, right), top),
                    end = Offset((left + d + h * 0.45f).coerceIn(left, right), bottom),
                    strokeWidth = 1.4.dp.toPx()
                )
                d += step
            }
        }
        TilePattern.STRIPES_H -> {
            val step = 5.5.dp.toPx()
            var y = top + 2.dp.toPx()
            while (y < bottom) {
                drawLine(patternColor, Offset(left, y), Offset(right, y), strokeWidth = 1.4.dp.toPx())
                y += step
            }
        }
        TilePattern.STRIPES_V -> {
            val step = 5.5.dp.toPx()
            var x = left + 2.dp.toPx()
            while (x < right) {
                drawLine(patternColor, Offset(x, top), Offset(x, bottom), strokeWidth = 1.4.dp.toPx())
                x += step
            }
        }
        TilePattern.CROSSHATCH -> {
            val step = 6.5.dp.toPx()
            var x = left + 2.dp.toPx()
            while (x < right) {
                drawLine(patternColor, Offset(x, top), Offset(x, bottom), strokeWidth = 1.1.dp.toPx())
                x += step
            }
            var y = top + 2.dp.toPx()
            while (y < bottom) {
                drawLine(patternColor, Offset(left, y), Offset(right, y), strokeWidth = 1.1.dp.toPx())
                y += step
            }
        }
        TilePattern.RINGS -> {
            val c = Offset(left + w / 2f, top + h / 2f)
            drawCircle(patternColor, radius = w * 0.44f, center = c, style = Stroke(1.3.dp.toPx()))
            drawCircle(patternColor, radius = w * 0.30f, center = c, style = Stroke(1.3.dp.toPx()))
        }
    }
}
