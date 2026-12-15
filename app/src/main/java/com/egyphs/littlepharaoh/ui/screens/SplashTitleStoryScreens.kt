package com.egyphs.littlepharaoh.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.egyphs.littlepharaoh.R
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.ui.components.FloatingTempleDustLayer
import com.egyphs.littlepharaoh.ui.components.TempleBackdropLayer
import com.egyphs.littlepharaoh.ui.theme.PharaohColors
import com.egyphs.littlepharaoh.ui.theme.PharaohTextStyles

@Composable
fun SplashScreen(
    onSkipSplash: () -> Unit,
    reduceMotion: Boolean = false
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .safeDrawingPadding()
            .clickable(onClick = onSkipSplash)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            // Design.md §1.1: Dark wordmark requires Ink-100 plate for 12.13:1 contrast
            Surface(
                color = PharaohColors.Ink100,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(164.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.egyphs_studio_logo),
                    contentDescription = ArabicContentPack.text("splash.credit"),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .widthIn(max = 180.dp)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(PharaohColors.Gold500)
            )

            // Game logo (pharaoh emblem) — its Title-screen home was removed in P5 (D3);
            // splash is now the brand moment.
            Surface(
                color = PharaohColors.Teal850,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PharaohColors.Gold500.copy(alpha = 0.6f)),
                modifier = Modifier.size(180.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.pharaoh_emblem),
                    contentDescription = "الفرعون الصغير",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Text(
                text = ArabicContentPack.text("splash.credit"),
                style = PharaohTextStyles.Caption,
                color = PharaohColors.Ink300
            )

            // S-01: game title + loading line under the emblem/credit stack.
            Text(
                text = ArabicContentPack.text("app.title"),
                style = PharaohTextStyles.Display,
                color = PharaohColors.Gold500,
                textAlign = TextAlign.Center
            )

            val loadingPulse = if (!reduceMotion) {
                val pulse = rememberInfiniteTransition(label = "splash_loading")
                pulse.animateFloat(
                    initialValue = 0.45f,
                    targetValue = 1f,
                    animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
                    label = "loading_alpha"
                )
            } else {
                remember { mutableFloatStateOf(1f) }
            }
            Text(
                text = ArabicContentPack.text("splash.loading"),
                style = PharaohTextStyles.BodyStrong,
                color = PharaohColors.Ink300.copy(alpha = loadingPulse.value)
            )
        }
    }
}

/**
 * About dialog — extracted from the removed Title screen (decision D3);
 * opened from the route-map HUD and rendered at the app root.
 */
@Composable
fun AboutDialog(onDismiss: () -> Unit) {
    BackHandler { onDismiss() }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PharaohColors.Teal850,
        titleContentColor = PharaohColors.Gold500,
        textContentColor = PharaohColors.Ink100,
        title = {
            Text(
                text = ArabicContentPack.text("title.about"),
                style = PharaohTextStyles.SectionTitle
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = ArabicContentPack.text("credits.body"),
                    style = PharaohTextStyles.BodyStrong,
                    color = PharaohColors.Ink100
                )
                Text(
                    text = ArabicContentPack.GLYPH_NOTE_AR,
                    style = PharaohTextStyles.Caption,
                    color = PharaohColors.Ink300
                )
                Text(
                    text = ArabicContentPack.text("credits.glyphs"),
                    style = PharaohTextStyles.Caption,
                    color = PharaohColors.Ink500
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("حسناً", color = PharaohColors.Gold500)
            }
        }
    )
}

@Composable
fun StoryScreen(
    shotIndex: Int,
    reduceMotion: Boolean,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    BackHandler { onSkip() }

    val backdropRes = when (shotIndex) {
        0 -> R.drawable.gate_bg_01
        1 -> R.drawable.gate_bg_05
        else -> R.drawable.gate_bg_10
    }
    val storyText = when (shotIndex) {
        0 -> ArabicContentPack.text("story.1")
        1 -> ArabicContentPack.text("story.2")
        else -> ArabicContentPack.text("story.3")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .clickable(onClick = onNext)
            .testTag("story_screen")
    ) {
        TempleBackdropLayer(
            backdropRes = backdropRes,
            reduceMotion = reduceMotion,
            dimAlpha = 0.40f
        )

        if (!reduceMotion) {
            FloatingTempleDustLayer(modifier = Modifier.fillMaxSize())
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar: Skippable from shot 1 (AC-S03-1) + Shot indicator pips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 0..2) {
                        Box(
                            modifier = Modifier
                                .size(if (i == shotIndex) 12.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (i == shotIndex) PharaohColors.Gold500 else PharaohColors.Teal600
                                )
                        )
                    }
                }

                TextButton(
                    onClick = onSkip,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("story_skip_button")
                ) {
                    Text(
                        text = ArabicContentPack.text("story.skip"),
                        style = PharaohTextStyles.BodyStrong,
                        color = PharaohColors.Ink300
                    )
                }
            }

            // Center animated lore art for shot 1..3 (M-22)
            AnimatedContent(
                targetState = shotIndex,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "story_art"
            ) { idx ->
                StoryArtworkScene(shotIndex = idx)
            }

            // Bottom carved relief text panel (Design.md §6 S-03) + Next CTA
            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .border(1.dp, PharaohColors.Teal600, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = PharaohColors.Gold500, thickness = 2.dp)
                    Text(
                        text = storyText,
                        style = PharaohTextStyles.Body,
                        color = PharaohColors.Ink100
                    )
                    Button(
                        onClick = onNext,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PharaohColors.Gold500,
                            contentColor = PharaohColors.Teal900
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("story_next_button")
                    ) {
                        Text(
                            text = ArabicContentPack.text("story.next"),
                            style = PharaohTextStyles.BodyStrong
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryArtworkScene(shotIndex: Int) {
    Canvas(
        modifier = Modifier
            .size(210.dp)
            .padding(12.dp)
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension * 0.36f
        when (shotIndex) {
            0 -> {
                // Shot 1: Royal crown & Child Pharaoh mark outline
                drawArc(
                    color = PharaohColors.Gold500,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(c.x - r, c.y - r * 0.7f),
                    size = androidx.compose.ui.geometry.Size(r * 2f, r * 1.4f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Square)
                )
                drawLine(
                    color = PharaohColors.Gold400,
                    start = Offset(c.x - r, c.y + r * 0.2f),
                    end = Offset(c.x + r, c.y + r * 0.2f),
                    strokeWidth = 3.dp.toPx()
                )
                drawCircle(
                    color = PharaohColors.Gold500,
                    radius = 6.dp.toPx(),
                    center = Offset(c.x, c.y - r * 0.75f)
                )
            }
            1 -> {
                // Shot 2: Open Shen ring strands & 10 scattered seals
                drawArc(
                    color = PharaohColors.Gold500,
                    startAngle = -55f,
                    sweepAngle = 290f,
                    useCenter = false,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = androidx.compose.ui.geometry.Size(r * 2f, r * 2f),
                    style = Stroke(width = 3.5.dp.toPx())
                )
                drawArc(
                    color = PharaohColors.Gold400,
                    startAngle = -35f,
                    sweepAngle = 250f,
                    useCenter = false,
                    topLeft = Offset(c.x - r * 0.78f, c.y - r * 0.78f),
                    size = androidx.compose.ui.geometry.Size(r * 1.56f, r * 1.56f),
                    style = Stroke(width = 2.5.dp.toPx())
                )
                for (i in 0 until 10) {
                    val angle = Math.toRadians((i * 36).toDouble())
                    drawCircle(
                        color = PharaohColors.Gold400,
                        radius = 4.dp.toPx(),
                        center = Offset(
                            c.x + (r * 1.15f * kotlin.math.cos(angle)).toFloat(),
                            c.y + (r * 1.15f * kotlin.math.sin(angle)).toFloat()
                        )
                    )
                }
            }
            else -> {
                // Shot 3: 10 doorways climbing toward the thin-line Ished tree
                drawLine(
                    color = PharaohColors.Gold500,
                    start = Offset(c.x, size.height * 0.9f),
                    end = Offset(c.x, size.height * 0.25f),
                    strokeWidth = 2.5.dp.toPx()
                )
                // Thin 1.5dp Ished crown
                drawCircle(
                    color = PharaohColors.Gold400,
                    radius = r * 0.55f,
                    center = Offset(c.x, size.height * 0.24f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
                for (step in 1..5) {
                    val y = size.height * (0.9f - step * 0.11f)
                    drawLine(
                        color = PharaohColors.Gold500,
                        start = Offset(c.x - 16.dp.toPx(), y),
                        end = Offset(c.x + 16.dp.toPx(), y),
                        strokeWidth = 2.dp.toPx()
                    )
                }
            }
        }
    }
}
