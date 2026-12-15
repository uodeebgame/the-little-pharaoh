package com.egyphs.littlepharaoh.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.egyphs.littlepharaoh.R
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.data.CatalogAppEntry
import com.egyphs.littlepharaoh.data.GameSettings
import com.egyphs.littlepharaoh.ui.components.TempleBackdropLayer
import com.egyphs.littlepharaoh.ui.state.QueenHintRequest
import com.egyphs.littlepharaoh.ui.state.QueenOverlayState
import com.egyphs.littlepharaoh.ui.state.QueenPose
import com.egyphs.littlepharaoh.ui.theme.PharaohColors
import com.egyphs.littlepharaoh.ui.theme.PharaohTextStyles

/**
 * S-16 Fail Screen (AC-S16-1..3):
 * Names explicit failure cause in words, Retry always enabled, and offline Pharaoh's Blessing (+30s, 5/session cap).
 */
@Composable
fun FailScreen(
    reasonKey: String,
    gateId: Int,
    blessingsRemaining: Int,
    reduceMotion: Boolean,
    onRetry: () -> Unit,
    onUsePharaohBlessing: () -> Unit,
    onBackToMap: () -> Unit
) {
    BackHandler { onBackToMap() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("fail_screen")
    ) {
        // Current gate's exact Stitch background (was hardcoded to gate 4 for every gate).
        TempleBackdropLayer(
            backdropRes = ArabicContentPack.gateById(gateId).bgDrawableRes,
            reduceMotion = reduceMotion,
            dimAlpha = 0.85f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                color = PharaohColors.Teal850,
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, PharaohColors.ErrorFill),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(22.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = PharaohColors.ErrorText,
                        modifier = Modifier.size(40.dp)
                    )

                    Text(
                        text = ArabicContentPack.text(reasonKey),
                        style = PharaohTextStyles.SectionTitle,
                        color = PharaohColors.ErrorText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("fail_reason_text")
                    )

                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PharaohColors.Gold500,
                            contentColor = PharaohColors.Teal900
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("fail_retry_button")
                    ) {
                        Icon(imageVector = Icons.Filled.Refresh, contentDescription = null)
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = ArabicContentPack.text("fail.retry"),
                            style = PharaohTextStyles.SectionTitle
                        )
                    }

                    // Offline Pharaoh's Blessing (+30s, cap 5 per session, never the only way forward)
                    OutlinedButton(
                        onClick = onUsePharaohBlessing,
                        enabled = blessingsRemaining > 0,
                        border = BorderStroke(
                            1.dp,
                            if (blessingsRemaining > 0) PharaohColors.Gold400 else PharaohColors.Teal600
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("fail_blessing_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = if (blessingsRemaining > 0) PharaohColors.Gold400 else PharaohColors.Ink500
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = if (blessingsRemaining > 0) {
                                "${ArabicContentPack.text("fail.blessing")} ($blessingsRemaining/٥)"
                            } else {
                                ArabicContentPack.text("fail.reward.wait")
                            },
                            style = PharaohTextStyles.BodyStrong,
                            color = if (blessingsRemaining > 0) PharaohColors.Ink100 else PharaohColors.Ink500
                        )
                    }

                    TextButton(
                        onClick = onBackToMap,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = "العودة إلى الطريق",
                            style = PharaohTextStyles.Body,
                            color = PharaohColors.Ink300
                        )
                    }
                }
            }
        }
    }
}

/**
 * S-17 Settings and Credits Screen (AC-S17-1..3):
 * Sound, Music, Reduce Motion, Language (Arabic v1), verbatim bilingual glyph note, credits,
 * plus optional offline-safe studio catalog fetch.
 */
@Composable
fun SettingsScreen(
    settings: GameSettings,
    catalogEntries: List<CatalogAppEntry>,
    onLoadCatalog: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleMusic: (Boolean) -> Unit,
    onToggleReduceMotion: (Boolean) -> Unit,
    onNewGame: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    LaunchedEffect(Unit) {
        onLoadCatalog()
    }

    var showNewGameConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("settings_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = PharaohColors.Ink100
                    )
                }
                Text(
                    text = "الإعدادات والمعلومات",
                    style = PharaohTextStyles.ScreenTitle,
                    color = PharaohColors.Gold500
                )
            }

            Surface(
                color = PharaohColors.Teal850,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PharaohColors.Teal600),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsSwitchRow(
                        label = ArabicContentPack.text("settings.sound"),
                        checked = settings.sound,
                        testTag = "settings_sound_switch",
                        onCheckedChange = onToggleSound
                    )
                    HorizontalDivider(color = PharaohColors.Teal700)
                    SettingsSwitchRow(
                        label = ArabicContentPack.text("settings.music"),
                        checked = settings.music,
                        testTag = "settings_music_switch",
                        onCheckedChange = onToggleMusic
                    )
                    HorizontalDivider(color = PharaohColors.Teal700)
                    SettingsSwitchRow(
                        label = ArabicContentPack.text("settings.motion"),
                        checked = settings.reduceMotion,
                        testTag = "settings_motion_switch",
                        onCheckedChange = onToggleReduceMotion
                    )
                    HorizontalDivider(color = PharaohColors.Teal700)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = ArabicContentPack.text("settings.lang"),
                                style = PharaohTextStyles.BodyStrong,
                                color = PharaohColors.Ink300
                            )
                            Text(
                                text = "العربية · ${ArabicContentPack.text("settings.lang.soon")}",
                                style = PharaohTextStyles.Caption,
                                color = PharaohColors.Ink500
                            )
                        }
                    }
                }
            }

            // Verbatim bilingual glyph note (PSD.md §10.3 / AC-S17-2)
            Surface(
                color = PharaohColors.Teal850,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PharaohColors.Gold500.copy(alpha = 0.6f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = ArabicContentPack.GLYPH_NOTE_AR,
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink100
                    )
                    HorizontalDivider(color = PharaohColors.Teal700)
                    Text(
                        text = ArabicContentPack.GLYPH_NOTE_EN,
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink300
                    )
                }
            }

            // Studio credits (AC-S17-3)
            Surface(
                color = PharaohColors.Teal850,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PharaohColors.Teal600),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = PharaohColors.Ink100,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.egyphs_studio_logo),
                            contentDescription = "Egyphs Entertainment",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp)
                        )
                    }
                    Text(
                        text = ArabicContentPack.text("credits.body"),
                        style = PharaohTextStyles.BodyStrong,
                        color = PharaohColors.Gold400
                    )
                    Text(
                        text = ArabicContentPack.text("credits.glyphs"),
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink300,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = ArabicContentPack.text("credits.note"),
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink500,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Optional lazy offline-safe Egyphs catalog showcase
            if (catalogEntries.isNotEmpty()) {
                Surface(
                    color = PharaohColors.Teal850,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PharaohColors.Teal600),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "من أعمال Egyphs",
                            style = PharaohTextStyles.BodyStrong,
                            color = PharaohColors.Gold400
                        )
                        catalogEntries.take(3).forEach { app ->
                            Text(
                                text = "${app.title} — ${app.subtitle}",
                                style = PharaohTextStyles.Caption,
                                color = PharaohColors.Ink300
                            )
                        }
                    }
                }
            }

            // Start-over entry (moved from the removed Title screen; decision D3 follow-up)
            Surface(
                color = PharaohColors.Teal850,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PharaohColors.ErrorFill.copy(alpha = 0.7f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "لعبة جديدة",
                        style = PharaohTextStyles.BodyStrong,
                        color = PharaohColors.Ink100
                    )
                    Text(
                        text = "يمسح كل التقدّم والنقاط والبوابات المفتوحة، ويبدأ المغامرة من البداية.",
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink300
                    )
                    OutlinedButton(
                        onClick = { showNewGameConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("settings_new_game_button")
                    ) {
                        Text("ابدأ لعبة جديدة", color = PharaohColors.ErrorText)
                    }
                }
            }

            if (showNewGameConfirm) {
                AlertDialog(
                    onDismissRequest = { showNewGameConfirm = false },
                    containerColor = PharaohColors.Teal850,
                    titleContentColor = PharaohColors.Gold500,
                    textContentColor = PharaohColors.Ink100,
                    title = {
                        Text("لعبة جديدة؟", style = PharaohTextStyles.SectionTitle)
                    },
                    text = {
                        Text(
                            text = "سيتم حذف كل التقدّم نهائياً والبدء من القصة من جديد. هل أنت متأكد؟",
                            style = PharaohTextStyles.Body,
                            color = PharaohColors.Ink100
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showNewGameConfirm = false
                                onNewGame()
                            },
                            modifier = Modifier.testTag("settings_new_game_confirm_button")
                        ) {
                            Text("ابدأ من جديد", color = PharaohColors.ErrorText)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showNewGameConfirm = false },
                            modifier = Modifier.testTag("settings_new_game_cancel_button")
                        ) {
                            Text("إلغاء", color = PharaohColors.Gold500)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    label: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = PharaohTextStyles.BodyStrong,
            color = PharaohColors.Ink100
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PharaohColors.Teal900,
                checkedTrackColor = PharaohColors.Gold500,
                uncheckedThumbColor = PharaohColors.Ink300,
                uncheckedTrackColor = PharaohColors.Teal700
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

/**
 * O-01 Mother Queen Overlay (Design.md §9 & PSD.md §11 / AC-O01-1..8):
 * Anchored at bottom edge so she never obscures grid center or primary button.
 * Translucent gold relief silhouette in 3 poses + single speech line + Accept (cost stated) / Decline (free).
 */
@Composable
fun MotherQueenOverlay(
    queen: QueenHintRequest,
    reduceMotion: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    AnimatedVisibility(
        visible = queen.overlayState != QueenOverlayState.HIDDEN,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.28f))
                .safeDrawingPadding()
                .padding(12.dp)
                .testTag("mother_queen_overlay"),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.96f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, PharaohColors.Gold400),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Translucent Gold Relief Mother Queen Figure (Design.md §9)
                    MotherQueenReliefPortrait(
                        pose = queen.pose,
                        reduceMotion = reduceMotion,
                        modifier = Modifier.size(width = 76.dp, height = 112.dp)
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "الملكة الأم",
                            style = PharaohTextStyles.Caption,
                            color = PharaohColors.Gold400
                        )
                        Text(
                            text = queen.speechText,
                            style = PharaohTextStyles.BodyStrong,
                            color = PharaohColors.Ink100
                        )
                        if (queen.costText.isNotBlank() && queen.overlayState == QueenOverlayState.ASKING) {
                            Text(
                                text = queen.costText,
                                style = PharaohTextStyles.Caption,
                                color = PharaohColors.ErrorText
                            )
                        }
                        if (queen.budgetRemainingText.isNotBlank() && queen.overlayState == QueenOverlayState.ASKING) {
                            Text(
                                text = queen.budgetRemainingText,
                                style = PharaohTextStyles.Caption,
                                color = PharaohColors.Ink300
                            )
                        }

                        if (queen.overlayState == QueenOverlayState.ASKING) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = onAccept,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = PharaohColors.Gold500,
                                        contentColor = PharaohColors.Teal900
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("queen_accept_button")
                                ) {
                                    Text(
                                        text = ArabicContentPack.text("queen.help"),
                                        style = PharaohTextStyles.BodyStrong
                                    )
                                }

                                OutlinedButton(
                                    onClick = onDecline,
                                    border = BorderStroke(1.dp, PharaohColors.Teal600),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("queen_decline_button")
                                ) {
                                    Text(
                                        text = ArabicContentPack.text("queen.alone"),
                                        style = PharaohTextStyles.Caption,
                                        color = PharaohColors.Ink100
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MotherQueenReliefPortrait(
    pose: QueenPose,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val lineGold = PharaohColors.Gold400
        val fillGold = PharaohColors.Gold200.copy(alpha = 0.14f)
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Square)

        // Vulture headdress + crown silhouette
        val silhouette = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.72f, h * 0.24f)
            lineTo(w * 0.66f, h * 0.48f)
            lineTo(w * 0.86f, h * 0.64f)
            lineTo(w * 0.86f, h * 0.96f)
            lineTo(w * 0.14f, h * 0.96f)
            lineTo(w * 0.14f, h * 0.64f)
            lineTo(w * 0.34f, h * 0.48f)
            lineTo(w * 0.28f, h * 0.24f)
            close()
        }
        drawPath(silhouette, color = fillGold)
        drawPath(silhouette, color = lineGold, style = stroke)

        // Head & uraeus crest
        drawCircle(
            color = lineGold,
            radius = w * 0.14f,
            center = Offset(w * 0.5f, h * 0.34f),
            style = stroke
        )
        drawLine(
            color = lineGold,
            start = Offset(w * 0.5f, h * 0.04f),
            end = Offset(w * 0.5f, h * 0.18f),
            strokeWidth = 2.dp.toPx()
        )

        // Pose-specific hand gesture (Appear / Point / Leave)
        if (pose == QueenPose.POINT) {
            drawLine(
                color = lineGold,
                start = Offset(w * 0.72f, h * 0.62f),
                end = Offset(w * 0.96f, h * 0.34f),
                strokeWidth = 2.dp.toPx()
            )
            if (!reduceMotion) {
                drawCircle(
                    color = PharaohColors.Gold200.copy(alpha = 0.6f),
                    radius = 3.dp.toPx(),
                    center = Offset(w * 0.95f, h * 0.31f)
                )
            }
        }
    }
}
