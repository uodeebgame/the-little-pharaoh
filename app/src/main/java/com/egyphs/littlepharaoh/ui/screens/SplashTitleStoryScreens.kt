package com.egyphs.littlepharaoh.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
    onSkipSplash: () -> Unit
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

            Text(
                text = ArabicContentPack.text("splash.credit"),
                style = PharaohTextStyles.Caption,
                color = PharaohColors.Ink300
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TitleScreen(
    hasResumableProgress: Boolean,
    resumeGateNumber: Int,
    reduceMotion: Boolean,
    aboutVisible: Boolean,
    startupBanner: String?,
    onDismissBanner: () -> Unit,
    onPrimaryStartOrContinue: () -> Unit,
    onNewGame: () -> Unit,
    onOpenLetterMap: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("title_screen")
    ) {
        TempleBackdropLayer(
            backdropRes = R.drawable.gate_bg_01,
            reduceMotion = reduceMotion,
            dimAlpha = 0.44f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Optional non-blocking notice banner (save.newer / save.corrupt)
            if (startupBanner != null) {
                Surface(
                    color = PharaohColors.Teal800,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PharaohColors.Gold500),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .padding(bottom = 12.dp)
                        .testTag("startup_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = startupBanner,
                            style = PharaohTextStyles.Caption,
                            color = PharaohColors.Ink100,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismissBanner) {
                            Text("حسناً", color = PharaohColors.Gold500)
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Top/Center Game Lockup (AC-S02: no gameplay colors on title)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.widthIn(max = 480.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(2.dp, PharaohColors.Gold500),
                    color = PharaohColors.SanctuaryIndigo,
                    modifier = Modifier
                        .size(168.dp)
                        .graphicsLayer {
                            rotationX = 4f
                            cameraDistance = 12f * density
                        }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.pharaoh_emblem),
                        contentDescription = ArabicContentPack.PHARAOH_NAME_DISPLAY,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = "الفرعون الصغير",
                    style = PharaohTextStyles.Display,
                    color = PharaohColors.Gold500,
                    textAlign = TextAlign.Center
                )
            }

            // Center CTA block: Exact ONE primary gold button (AC-S02-1)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .padding(vertical = 24.dp)
            ) {
                val primaryLabel = if (hasResumableProgress) {
                    ArabicContentPack.text("title.continue", n = resumeGateNumber)
                } else {
                    ArabicContentPack.text("title.start")
                }

                Button(
                    onClick = onPrimaryStartOrContinue,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PharaohColors.Gold500,
                        contentColor = PharaohColors.Teal900
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("title_primary_cta")
                ) {
                    Text(
                        text = primaryLabel,
                        style = PharaohTextStyles.SectionTitle
                    )
                }

                if (hasResumableProgress) {
                    OutlinedButton(
                        onClick = onNewGame,
                        border = BorderStroke(1.dp, PharaohColors.Teal600),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PharaohColors.Ink100),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("title_new_game_button")
                    ) {
                        Text(
                            text = "رحلة جديدة (البوابة ١)",
                            style = PharaohTextStyles.BodyStrong
                        )
                    }
                }

                // Three quiet secondary links with 8dp+ gap (AC-S02)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = onOpenLetterMap,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("title_letter_map_link")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = PharaohColors.Ink300,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = ArabicContentPack.text("title.map"),
                            style = PharaohTextStyles.Body,
                            color = PharaohColors.Ink300
                        )
                    }

                    TextButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("title_settings_link")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = null,
                            tint = PharaohColors.Ink300,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "الإعدادات",
                            style = PharaohTextStyles.Body,
                            color = PharaohColors.Ink300
                        )
                    }

                    TextButton(
                        onClick = { onOpenAbout(true) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("title_about_link")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = null,
                            tint = PharaohColors.Ink300,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = ArabicContentPack.text("title.about"),
                            style = PharaohTextStyles.Body,
                            color = PharaohColors.Ink300
                        )
                    }
                }
            }

            // Lower third Studio Credit at 60% alpha (Design.md §1.3 Lockup B/plate)
            Surface(
                color = PharaohColors.Ink100.copy(alpha = 0.92f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .alpha(0.60f)
                    .padding(bottom = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.egyphs_studio_logo),
                        contentDescription = ArabicContentPack.text("credits.body"),
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = ArabicContentPack.text("splash.credit"),
                        style = PharaohTextStyles.Caption,
                        color = Color(0xFF362517)
                    )
                }
            }
        }

        if (aboutVisible) {
            BackHandler { onOpenAbout(false) }
            AlertDialog(
                onDismissRequest = { onOpenAbout(false) },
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
                    TextButton(onClick = { onOpenAbout(false) }) {
                        Text("حسناً", color = PharaohColors.Gold500)
                    }
                }
            )
        }
    }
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
