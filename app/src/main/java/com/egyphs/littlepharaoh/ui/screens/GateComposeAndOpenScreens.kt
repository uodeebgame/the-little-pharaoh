package com.egyphs.littlepharaoh.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.ui.components.GateEmblemCanvas
import com.egyphs.littlepharaoh.ui.components.HieroglyphSignCanvas
import com.egyphs.littlepharaoh.ui.components.TempleBackdropLayer
import com.egyphs.littlepharaoh.ui.state.GateComposeUiState
import com.egyphs.littlepharaoh.ui.theme.PharaohColors
import com.egyphs.littlepharaoh.ui.theme.PharaohTextStyles
import kotlinx.coroutines.delay

/**
 * S-10 / S-11 Gate Compose & Connector Tray (AC-S10-1..3, AC-S11-1..4, P-24..P-28).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GateComposeScreen(
    state: GateComposeUiState,
    reduceMotion: Boolean,
    onPlaceNextWord: () -> Unit,
    onPlaceAllWords: () -> Unit,
    onSelectConnector: (String) -> Unit,
    onRequestQueenHint: () -> Unit,
    onBackToMap: () -> Unit
) {
    BackHandler { onBackToMap() }
    val gate = ArabicContentPack.gateById(state.gateId)
    val allWordsPlaced = state.placedWordsCount >= gate.words.size
    val activeSlot = gate.slots.firstOrNull { it.index == state.activeSlotIndex }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("gate_compose_screen")
    ) {
        TempleBackdropLayer(backdropRes = gate.bgDrawableRes, reduceMotion = reduceMotion)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar: Back, Gate title, 3 Lamps, Mother Queen button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBackToMap,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "الخريطة",
                        tint = PharaohColors.Ink100
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ArabicContentPack.text("gate.title", name = gate.nameAr),
                        style = PharaohTextStyles.SectionTitle,
                        color = PharaohColors.Gold500
                    )
                    Text(
                        text = ArabicContentPack.text("gate.slots"),
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink300
                    )
                }

                // 3 Lamps (Design.md §6 S-11)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.testTag("gate_lamps_row")
                ) {
                    for (lampIdx in 1..state.maxLamps) {
                        val isLit = lampIdx <= state.lampsRemaining
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "لمبة $lampIdx",
                            tint = if (isLit) PharaohColors.Gold500 else PharaohColors.Teal700,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onRequestQueenHint,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, PharaohColors.Gold400, CircleShape)
                        .testTag("gate_queen_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = "الملكة الأم",
                        tint = PharaohColors.Gold400
                    )
                }
            }

            // Full gate inscription lines in glyphs at top
            GateInscriptionStrip(
                gateId = gate.id,
                modifier = Modifier.widthIn(max = 540.dp)
            )

            // Wall register: gate words + dashed gold open connector slots
            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.5.dp,
                    if (state.wrongReadingActive) PharaohColors.ErrorFill else PharaohColors.Teal600
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!allWordsPlaced) {
                        Text(
                            text = "ثبّت كلمات البوابة في السطر:",
                            style = PharaohTextStyles.Caption,
                            color = PharaohColors.Ink300
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            gate.words.forEachIndexed { idx, w ->
                                val isPlaced = idx < state.placedWordsCount
                                Surface(
                                    color = if (isPlaced) PharaohColors.Gold500.copy(alpha = 0.16f)
                                    else PharaohColors.Teal800,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isPlaced) PharaohColors.Gold500 else PharaohColors.Teal600
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .clickable(enabled = !isPlaced && idx == state.placedWordsCount) {
                                            onPlaceNextWord()
                                        }
                                        .testTag("gate_word_chip_$idx")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = w,
                                            style = PharaohTextStyles.BodyStrong,
                                            color = if (isPlaced) PharaohColors.Gold400 else PharaohColors.Ink100
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onPlaceAllWords,
                            border = BorderStroke(1.dp, PharaohColors.Gold500),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("gate_place_all_words_button")
                        ) {
                            Text("ثبّت كل الكلمات في السطر", color = PharaohColors.Gold400)
                        }
                    } else {
                        // Sentence register with inline connector slots
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            gate.sentenceSegments.forEachIndexed { idx, seg ->
                                if (seg.isNotBlank()) {
                                    Text(
                                        text = seg.trim(),
                                        style = PharaohTextStyles.SectionTitle,
                                        color = PharaohColors.Ink100,
                                        modifier = Modifier.padding(vertical = 6.dp)
                                    )
                                }
                                val slotIdx = idx + 1
                                if (idx < gate.sentenceSegments.lastIndex) {
                                    val chosen = state.chosenConnectors[slotIdx]
                                    val isCurrent = slotIdx == state.activeSlotIndex
                                    val isQueenSlot = state.queenHighlightWrongSlot == slotIdx
                                    val isWrongSlot = state.wrongConnectorFlashSlot == slotIdx

                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .widthIn(min = 72.dp)
                                            .heightIn(min = 42.dp)
                                            .testTag("gate_slot_$slotIdx")
                                    ) {
                                        Canvas(modifier = Modifier.matchParentSize()) {
                                            val dash = if (chosen == null) {
                                                PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                                            } else null
                                            drawRoundRect(
                                                color = when {
                                                    isWrongSlot -> PharaohColors.ErrorFill
                                                    isQueenSlot -> PharaohColors.RoyalGold
                                                    isCurrent -> PharaohColors.Gold500
                                                    chosen != null -> PharaohColors.Success
                                                    else -> PharaohColors.Teal600
                                                },
                                                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                                style = Stroke(
                                                    width = if (isCurrent || isWrongSlot) 2.dp.toPx() else 1.2.dp.toPx(),
                                                    pathEffect = dash
                                                )
                                            )
                                        }
                                        Text(
                                            text = chosen ?: "ــــ",
                                            style = PharaohTextStyles.BodyStrong,
                                            color = when {
                                                chosen != null -> PharaohColors.Gold400
                                                isCurrent -> PharaohColors.Gold500
                                                else -> PharaohColors.Ink500
                                            },
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Legible wrong-reading preview & broken route line (P-26)
                    if (state.wrongReadingActive) {
                        HorizontalDivider(color = PharaohColors.ErrorFill, thickness = 2.dp)
                        Text(
                            text = state.wrongReadingSentence,
                            style = PharaohTextStyles.BodyStrong,
                            color = PharaohColors.ErrorText,
                            modifier = Modifier.testTag("gate_wrong_reading_text")
                        )
                        Text(
                            text = state.statusMessage,
                            style = PharaohTextStyles.Caption,
                            color = PharaohColors.ErrorText
                        )
                    } else if (state.statusMessage.isNotBlank()) {
                        Text(
                            text = state.statusMessage,
                            style = PharaohTextStyles.Caption,
                            color = PharaohColors.Gold400
                        )
                    }
                }
            }

            // 4 plain carved connector tiles under active slot (no color/no numbers: AC-S11-1)
            if (allWordsPlaced && activeSlot != null) {
                Surface(
                    color = PharaohColors.Teal850.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PharaohColors.Teal600),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "اختار الوصل المناسب للخانة ${activeSlot.index}:",
                            style = PharaohTextStyles.Caption,
                            color = PharaohColors.Ink300
                        )
                        // 72x48+ plain tiles in a single row / adaptive flow
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            activeSlot.options.forEach { option ->
                                Surface(
                                    color = PharaohColors.Teal800,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, PharaohColors.Teal600),
                                    modifier = Modifier
                                        .widthIn(min = 76.dp)
                                        .heightIn(min = 52.dp)
                                        .clickable(enabled = !state.wrongReadingActive) {
                                            onSelectConnector(option)
                                        }
                                        .testTag("connector_tile_$option")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = option,
                                            style = PharaohTextStyles.SectionTitle,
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
}

/**
 * S-12 Gate Open Screen (AC-S12-1..3, M-12, M-17):
 * Reads sentence word-by-word, awards gate seal with emblem (no number), and finishes with continuous pull-to-map transition.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GateOpenScreen(
    gateId: Int,
    isReplay: Boolean,
    reduceMotion: Boolean,
    onContinueToMap: () -> Unit
) {
    BackHandler { onContinueToMap() }
    val gate = ArabicContentPack.gateById(gateId)
    val wordsInSentence = remember(gateId) { gate.sentenceDisplay.split(" ") }
    var highlightedWordIdx by remember(gateId) { mutableIntStateOf(0) }
    var skippable by remember(gateId) { mutableStateOf(isReplay) }

    LaunchedEffect(gateId) {
        if (!reduceMotion) {
            for (i in wordsInSentence.indices) {
                highlightedWordIdx = i
                delay(120) // M-12 word-by-word highlight
            }
        } else {
            highlightedWordIdx = wordsInSentence.lastIndex
        }
        delay(320)
        skippable = true // M-17: interruptible after 600ms total
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .clickable(enabled = skippable, onClick = onContinueToMap)
            .testTag("gate_open_screen")
    ) {
        TempleBackdropLayer(backdropRes = gate.bgDrawableRes, reduceMotion = reduceMotion, dimAlpha = 0.62f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = ArabicContentPack.text("gate.open"),
                style = PharaohTextStyles.Display,
                color = PharaohColors.Gold500,
                textAlign = TextAlign.Center
            )

            // Seal in gold frame with carved gate emblem (never a number: AC-S12-2)
            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.94f),
                shape = CircleShape,
                border = BorderStroke(3.dp, PharaohColors.Gold500),
                modifier = Modifier
                    .size(144.dp)
                    .testTag("gate_open_seal_badge")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    GateEmblemCanvas(
                        emblemId = gate.emblemId,
                        tint = PharaohColors.Gold400.copy(alpha = 0.34f),
                        size = 112.dp
                    )
                    HieroglyphSignCanvas(
                        letter = gate.sealLetter,
                        tint = PharaohColors.Gold500,
                        size = 54.dp
                    )
                }
            }

            // Sentence reading itself in gold
            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PharaohColors.Gold500),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = if (isReplay) ArabicContentPack.text("gate.seal") else "${ArabicContentPack.text("gate.seal")} (+٥٠٠)",
                        style = PharaohTextStyles.BodyStrong,
                        color = PharaohColors.Gold400
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        wordsInSentence.forEachIndexed { idx, w ->
                            Text(
                                text = w,
                                style = PharaohTextStyles.SectionTitle,
                                color = if (idx <= highlightedWordIdx) PharaohColors.Gold500 else PharaohColors.Ink300
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onContinueToMap,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PharaohColors.Gold500,
                    contentColor = PharaohColors.Teal900
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .heightIn(min = 56.dp)
                    .testTag("gate_open_continue_button")
            ) {
                Text(
                    text = ArabicContentPack.text("story.next"),
                    style = PharaohTextStyles.SectionTitle
                )
            }
        }
    }
}
