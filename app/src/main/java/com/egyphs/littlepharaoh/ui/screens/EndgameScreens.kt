package com.egyphs.littlepharaoh.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.egyphs.littlepharaoh.R
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.ui.components.FloatingTempleDustLayer
import com.egyphs.littlepharaoh.ui.components.GateEmblemCanvas
import com.egyphs.littlepharaoh.ui.components.HieroglyphSignCanvas
import com.egyphs.littlepharaoh.ui.components.TempleBackdropLayer
import com.egyphs.littlepharaoh.ui.state.NameDoorUiState
import com.egyphs.littlepharaoh.ui.state.RingUiState
import com.egyphs.littlepharaoh.ui.theme.PharaohColors
import com.egyphs.littlepharaoh.ui.theme.PharaohTextStyles

/**
 * S-14 Name Door Screen (AC-S14-1..4, P-34..P-37):
 * Two 5-slot strands (1..5 and 6..10) + 10 scattered gate seals (emblem + glyph only, NO numbers).
 * Wrong placement deducts -25 and snaps seal back; matching all 10 strands reveals سنفرو (+300).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NameDoorScreen(
    state: NameDoorUiState,
    reduceMotion: Boolean,
    onPlaceSealInSlot: (sealGateId: Int, targetSlot: Int) -> Unit,
    onEnterRing: () -> Unit,
    onRequestQueenHint: () -> Unit,
    onBackToMap: () -> Unit
) {
    BackHandler { onBackToMap() }

    var selectedSealGateId by remember { mutableStateOf<Int?>(null) }
    var selectedSlotNumber by remember { mutableStateOf<Int?>(null) }
    val allMatched = state.placedSlots.size >= 10

    fun handleSlotTap(slotNumber: Int) {
        if (allMatched || slotNumber in state.placedSlots) return
        val sealId = selectedSealGateId
        if (sealId != null) {
            selectedSealGateId = null
            selectedSlotNumber = null
            onPlaceSealInSlot(sealId, slotNumber)
        } else {
            selectedSlotNumber = if (selectedSlotNumber == slotNumber) null else slotNumber
        }
    }

    fun handleSealTap(sealGateId: Int) {
        if (allMatched || state.placedSlots.containsValue(sealGateId)) return
        val slotNum = selectedSlotNumber
        if (slotNum != null && slotNum !in state.placedSlots) {
            selectedSlotNumber = null
            selectedSealGateId = null
            onPlaceSealInSlot(sealGateId, slotNum)
        } else {
            selectedSealGateId = if (selectedSealGateId == sealGateId) null else sealGateId
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("name_door_screen")
    ) {
        TempleBackdropLayer(
            backdropRes = R.drawable.gate_bg_10,
            reduceMotion = reduceMotion,
            dimAlpha = 0.76f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top bar: Back, Title, Queen button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBackToMap,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = PharaohColors.Ink100
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ArabicContentPack.text("name.title"),
                        style = PharaohTextStyles.ScreenTitle,
                        color = PharaohColors.Gold500
                    )
                    Text(
                        text = "طابق الأختام العشرة على ضفيرتي الاسم (${state.placedSlots.size}/10)",
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink300
                    )
                }

                IconButton(
                    onClick = onRequestQueenHint,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, PharaohColors.Gold400, CircleShape)
                        .testTag("name_door_queen_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_queen),
                        tint = PharaohColors.Gold400
                    )
                }
            }

            // Two 5-slot strands on the Name Door (1..5 and 6..10)
            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.94f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, if (allMatched) PharaohColors.Gold500 else PharaohColors.Teal600),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "الضفيرة الأولى (١ – ٥)",
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Gold400
                    )
                    StrandSlotsRow(
                        slotRange = 1..5,
                        placedSlots = state.placedSlots,
                        selectedSlotNumber = selectedSlotNumber,
                        queenHintSlot = state.queenHintSlot,
                        onSlotTap = ::handleSlotTap
                    )

                    HorizontalDivider(color = PharaohColors.Teal700, thickness = 1.dp)

                    Text(
                        text = "الضفيرة الثانية (٦ – ١٠)",
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Gold400
                    )
                    StrandSlotsRow(
                        slotRange = 6..10,
                        placedSlots = state.placedSlots,
                        selectedSlotNumber = selectedSlotNumber,
                        queenHintSlot = state.queenHintSlot,
                        onSlotTap = ::handleSlotTap
                    )

                    if (state.statusMessage.isNotBlank()) {
                        Text(
                            text = state.statusMessage,
                            style = PharaohTextStyles.BodyStrong,
                            color = if (allMatched) PharaohColors.Gold500 else PharaohColors.ErrorText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (allMatched) {
                // Strands matched celebration -> reveals سنفرو and opens S-15 Ring
                Surface(
                    color = PharaohColors.Teal850.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(2.dp, PharaohColors.Gold500),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = PharaohColors.Gold500,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = ArabicContentPack.PHARAOH_NAME_DISPLAY,
                            style = PharaohTextStyles.Display,
                            color = PharaohColors.Gold500
                        )
                        Text(
                            text = "${ArabicContentPack.text("name.strands")} (+${state.scoreBonusEarned})",
                            style = PharaohTextStyles.BodyStrong,
                            color = PharaohColors.Ink100
                        )
                        Button(
                            onClick = onEnterRing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PharaohColors.Gold500,
                                contentColor = PharaohColors.Teal900
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .testTag("name_door_to_ring_button")
                        ) {
                            Text(
                                text = ArabicContentPack.text("ring.title"),
                                style = PharaohTextStyles.SectionTitle
                            )
                        }
                    }
                }
            } else {
                // 10 scattered seals (carved emblem + glyph ONLY — never gate numbers!)
                Surface(
                    color = PharaohColors.Teal850.copy(alpha = 0.92f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PharaohColors.Teal600),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "الأختام المبعثرة (اضغط ختماً ثم خانته):",
                            style = PharaohTextStyles.Caption,
                            color = PharaohColors.Ink300
                        )

                        val availableSeals = state.scatteredSealOrder
                            .ifEmpty { (1..10).toList() }
                            .filterNot { gid -> state.placedSlots.containsValue(gid) }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            availableSeals.forEach { gid ->
                                val gate = ArabicContentPack.gateById(gid)
                                val isSelected = selectedSealGateId == gid
                                Surface(
                                    color = if (isSelected) PharaohColors.Gold500.copy(alpha = 0.22f)
                                    else PharaohColors.Teal800,
                                    shape = CircleShape,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.5.dp else 1.2.dp,
                                        color = if (isSelected) PharaohColors.Gold500 else PharaohColors.Gold400.copy(alpha = 0.65f)
                                    ),
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clickable { handleSealTap(gid) }
                                        .testTag("door_seal_$gid")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        GateEmblemCanvas(
                                            emblemId = gate.emblemId,
                                            tint = PharaohColors.Gold400.copy(alpha = 0.35f),
                                            size = 48.dp
                                        )
                                        HieroglyphSignCanvas(
                                            letter = gate.sealLetter,
                                            tint = PharaohColors.Gold500,
                                            size = 28.dp,
                                            contentDescription = stringResource(R.string.cd_seal)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StrandSlotsRow(
    slotRange: IntRange,
    placedSlots: Map<Int, Int>,
    selectedSlotNumber: Int?,
    queenHintSlot: Int?,
    onSlotTap: (Int) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        for (slotNum in slotRange) {
            val placedGateId = placedSlots[slotNum]
            val isSelected = selectedSlotNumber == slotNum
            val isQueen = queenHintSlot == slotNum

            Surface(
                color = when {
                    placedGateId != null -> PharaohColors.Gold500.copy(alpha = 0.18f)
                    isSelected -> PharaohColors.Teal700
                    else -> PharaohColors.Teal900.copy(alpha = 0.72f)
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = when {
                        isQueen -> 2.5.dp
                        isSelected -> 2.dp
                        placedGateId != null -> 1.5.dp
                        else -> 1.dp
                    },
                    color = when {
                        isQueen -> PharaohColors.RoyalGold
                        isSelected || placedGateId != null -> PharaohColors.Gold500
                        else -> PharaohColors.Teal600
                    }
                ),
                modifier = Modifier
                    .size(58.dp)
                    .clickable(enabled = placedGateId == null) { onSlotTap(slotNum) }
                    .testTag("door_slot_$slotNum")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (placedGateId != null) {
                        val gate = ArabicContentPack.gateById(placedGateId)
                        GateEmblemCanvas(
                            emblemId = gate.emblemId,
                            tint = PharaohColors.Gold400.copy(alpha = 0.35f),
                            size = 42.dp
                        )
                        HieroglyphSignCanvas(
                            letter = gate.sealLetter,
                            tint = PharaohColors.Gold500,
                            size = 24.dp
                        )
                    } else {
                        Text(
                            text = slotNum.toString(),
                            style = PharaohTextStyles.HudNumber,
                            color = if (isSelected || isQueen) PharaohColors.Gold500 else PharaohColors.Ink300
                        )
                    }
                }
            }
        }
    }
}

/**
 * S-15 Shen Ring & 3-Shot Iunu Ending Screen (AC-S15-1..4, P-38..P-40).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShenRingAndEndingScreen(
    state: RingUiState,
    reduceMotion: Boolean,
    onPickLetter: (String) -> Unit,
    onAdvanceEndingShot: () -> Unit,
    onRequestQueenHint: () -> Unit,
    onBackToMap: () -> Unit
) {
    if (state.endingShotIndex >= 0) {
        IunuEndingShotsView(
            shotIndex = state.endingShotIndex,
            reduceMotion = reduceMotion,
            onNext = onAdvanceEndingShot,
            onSkip = onBackToMap
        )
        return
    }

    BackHandler { onBackToMap() }

    val pulseTransition = rememberInfiniteTransition(label = "ring_glow")
    val ringPulse by if (reduceMotion) {
        remember { androidx.compose.runtime.mutableFloatStateOf(0.8f) }
    } else {
        pulseTransition.animateFloat(
            initialValue = 0.65f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
            label = "ring_pulse"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("shen_ring_screen")
    ) {
        TempleBackdropLayer(
            backdropRes = R.drawable.gate_bg_10,
            reduceMotion = reduceMotion,
            dimAlpha = 0.72f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar: Back, Ring title, 5 Arc lights, Queen button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBackToMap,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = PharaohColors.Ink100
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ArabicContentPack.text("ring.title"),
                        style = PharaohTextStyles.ScreenTitle,
                        color = PharaohColors.Gold500
                    )
                    Text(
                        text = ArabicContentPack.text("ring.letter"),
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink300
                    )
                }

                // 5 Arc Lights
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (lightIdx in 1..5) {
                        val isLit = lightIdx <= state.lightsRemaining
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "نور $lightIdx",
                            tint = if (isLit) PharaohColors.Gold500 else PharaohColors.Teal700,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onRequestQueenHint,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, PharaohColors.Gold400, CircleShape)
                        .testTag("ring_queen_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = stringResource(R.string.cd_queen),
                        tint = PharaohColors.Gold400
                    )
                }
            }

            // 3D Interwoven Golden Shen Ring Hero
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(216.dp)
                    .graphicsLayer {
                        cameraDistance = 14f * density
                        rotationX = if (state.isClosingAnimation || state.isClosed) 0f else 14f
                        scaleX = if (state.isClosingAnimation) 1.08f else 1f
                        scaleY = if (state.isClosingAnimation) 1.08f else 1f
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val outerR = size.minDimension * 0.40f
                    val innerR = size.minDimension * 0.32f
                    val closed = state.isClosingAnimation || state.isClosed

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                PharaohColors.Gold500.copy(alpha = if (closed) 0.34f else 0.14f * ringPulse),
                                PharaohColors.Teal900.copy(alpha = 0f)
                            ),
                            center = c,
                            radius = size.minDimension * 0.50f
                        ),
                        radius = size.minDimension * 0.50f,
                        center = c
                    )

                    // Outer strand of Shen ring (closes completely on 5th letter)
                    drawArc(
                        color = PharaohColors.Gold500,
                        startAngle = if (closed) 0f else -55f,
                        sweepAngle = if (closed) 360f else 290f,
                        useCenter = false,
                        topLeft = Offset(c.x - outerR, c.y - outerR),
                        size = Size(outerR * 2f, outerR * 2f),
                        style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Inner interwoven strand
                    drawArc(
                        color = PharaohColors.Gold400,
                        startAngle = if (closed) 0f else -35f,
                        sweepAngle = if (closed) 360f else 250f,
                        useCenter = false,
                        topLeft = Offset(c.x - innerR, c.y - innerR),
                        size = Size(innerR * 2f, innerR * 2f),
                        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Shen base horizontal bar (cartouche tie)
                    drawLine(
                        color = PharaohColors.Gold500,
                        start = Offset(c.x - outerR * 0.65f, c.y + outerR + 10.dp.toPx()),
                        end = Offset(c.x + outerR * 0.65f, c.y + outerR + 10.dp.toPx()),
                        strokeWidth = 5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (state.isClosingAnimation || state.isClosed) {
                            ArabicContentPack.PHARAOH_NAME_DISPLAY
                        } else {
                            "${state.lockedSlots.size}/5"
                        },
                        style = PharaohTextStyles.ScreenTitle,
                        color = PharaohColors.Gold500
                    )
                }
            }

            // 5 Name Letter Slots inside the Ring
            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PharaohColors.Teal600),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        for (idx in 0 until 5) {
                            val isLocked = idx in state.lockedSlots
                            val isActive = idx == state.activeSlot && !state.isClosingAnimation
                            val letter = ArabicContentPack.pharaohNameLetters[idx]

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(width = 56.dp, height = 64.dp)
                                    .background(
                                        color = if (isLocked) PharaohColors.Gold500.copy(alpha = 0.18f)
                                        else PharaohColors.Teal800,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .testTag("ring_slot_$idx")
                            ) {
                                Canvas(modifier = Modifier.matchParentSize()) {
                                    val dash = if (!isLocked && !isActive) {
                                        PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                    } else null
                                    drawRoundRect(
                                        color = when {
                                            isLocked -> PharaohColors.Gold500
                                            isActive -> PharaohColors.RoyalGold
                                            else -> PharaohColors.Teal600
                                        },
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                                            12.dp.toPx(),
                                            12.dp.toPx()
                                        ),
                                        style = Stroke(
                                            width = if (isActive || isLocked) 2.dp.toPx() else 1.dp.toPx(),
                                            pathEffect = dash
                                        )
                                    )
                                }
                                if (isLocked) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        HieroglyphSignCanvas(
                                            letter = letter,
                                            tint = PharaohColors.Gold500,
                                            size = 26.dp
                                        )
                                        Text(
                                            text = letter,
                                            style = PharaohTextStyles.GlyphLetter,
                                            color = PharaohColors.Gold200
                                        )
                                    }
                                } else {
                                    Text(
                                        text = if (isActive) "؟" else "—",
                                        style = PharaohTextStyles.SectionTitle,
                                        color = if (isActive) PharaohColors.RoyalGold else PharaohColors.Ink500
                                    )
                                }
                            }
                        }
                    }

                    if (state.statusMessage.isNotBlank()) {
                        Text(
                            text = state.statusMessage,
                            style = PharaohTextStyles.BodyStrong,
                            color = if (state.isClosingAnimation || state.isClosed) {
                                PharaohColors.Gold500
                            } else {
                                PharaohColors.ErrorText
                            },
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 21-Letter Hieroglyphic Input Keyboard
            if (!state.isClosingAnimation && !state.isClosed) {
                Surface(
                    color = PharaohColors.Teal850.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, PharaohColors.Teal600),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        ArabicContentPack.alphabet.forEach { letter ->
                            val isHinted = state.queenHintLetter == letter
                            Surface(
                                color = if (isHinted) PharaohColors.Gold500.copy(alpha = 0.24f)
                                else PharaohColors.Teal800,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = if (isHinted) 2.dp else 1.dp,
                                    color = if (isHinted) PharaohColors.RoyalGold else PharaohColors.Teal600
                                ),
                                modifier = Modifier
                                    .size(width = 56.dp, height = 58.dp)
                                    .clickable { onPickLetter(letter) }
                                    .testTag("ring_letter_btn_$letter")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    HieroglyphSignCanvas(
                                        letter = letter,
                                        tint = if (isHinted) PharaohColors.Gold500 else PharaohColors.Ink100,
                                        size = 24.dp
                                    )
                                    Text(
                                        text = letter,
                                        style = PharaohTextStyles.GlyphLetter,
                                        color = if (isHinted) PharaohColors.Gold400 else PharaohColors.Ink300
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

/**
 * 3-Shot Skippable Iunu / Ished Tree Ending (AC-S15-4, replayable from Map).
 */
@Composable
private fun IunuEndingShotsView(
    shotIndex: Int,
    reduceMotion: Boolean,
    onNext: () -> Unit,
    onSkip: () -> Unit
) {
    BackHandler { onSkip() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .clickable(onClick = onNext)
            .testTag("ending_screen")
    ) {
        AnimatedContent(
            targetState = shotIndex,
            transitionSpec = {
                fadeIn(animationSpec = tween(if (reduceMotion) 0 else 600)) togetherWith
                    fadeOut(animationSpec = tween(if (reduceMotion) 0 else 600))
            },
            label = "ending_backdrop"
        ) { idx ->
            TempleBackdropLayer(
                backdropRes = when (idx) {
                    0 -> R.drawable.gate_bg_09
                    1 -> R.drawable.gate_bg_10
                    else -> R.drawable.gate_bg_01
                },
                reduceMotion = reduceMotion,
                dimAlpha = 0.60f
            )
        }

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
                        .testTag("ending_skip_button")
                ) {
                    Text(
                        text = ArabicContentPack.text("story.skip"),
                        style = PharaohTextStyles.BodyStrong,
                        color = PharaohColors.Ink300
                    )
                }
            }

            AnimatedContent(
                targetState = shotIndex,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ending_scene"
            ) { idx ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Canvas(modifier = Modifier.size(220.dp)) {
                        val c = Offset(size.width / 2f, size.height / 2f)
                        val r = size.minDimension * 0.36f
                        when (idx) {
                            0 -> {
                                // Shot 1: Closed glowing Shen Ring
                                drawCircle(
                                    color = PharaohColors.Gold500,
                                    radius = r,
                                    center = c,
                                    style = Stroke(width = 5.dp.toPx())
                                )
                                drawCircle(
                                    color = PharaohColors.Gold400,
                                    radius = r * 0.78f,
                                    center = c,
                                    style = Stroke(width = 3.dp.toPx())
                                )
                            }
                            1 -> {
                                // Shot 2: Thin-line Ished Tree of Iunu
                                drawLine(
                                    color = PharaohColors.Gold500,
                                    start = Offset(c.x, size.height * 0.88f),
                                    end = Offset(c.x, size.height * 0.30f),
                                    strokeWidth = 2.5.dp.toPx()
                                )
                                drawCircle(
                                    color = PharaohColors.Gold400,
                                    radius = r * 0.68f,
                                    center = Offset(c.x, size.height * 0.28f),
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                                drawCircle(
                                    color = PharaohColors.Gold500,
                                    radius = r * 0.42f,
                                    center = Offset(c.x - r * 0.35f, size.height * 0.35f),
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                                drawCircle(
                                    color = PharaohColors.Gold500,
                                    radius = r * 0.42f,
                                    center = Offset(c.x + r * 0.35f, size.height * 0.35f),
                                    style = Stroke(width = 1.5.dp.toPx())
                                )
                            }
                            else -> {
                                // Shot 3: Crown & Sun-disc restored
                                drawArc(
                                    color = PharaohColors.Gold500,
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = Offset(c.x - r, c.y - r * 0.5f),
                                    size = Size(r * 2f, r * 1.4f),
                                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawCircle(
                                    color = PharaohColors.RoyalGold,
                                    radius = 12.dp.toPx(),
                                    center = Offset(c.x, c.y - r * 0.65f)
                                )
                                drawLine(
                                    color = PharaohColors.Gold400,
                                    start = Offset(c.x - r * 1.1f, c.y + r * 0.35f),
                                    end = Offset(c.x + r * 1.1f, c.y + r * 0.35f),
                                    strokeWidth = 3.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }
                    }

                    Text(
                        text = when (idx) {
                            0 -> ArabicContentPack.text("ring.close")
                            1 -> ArabicContentPack.PHARAOH_NAME_DISPLAY
                            else -> ArabicContentPack.text("ending.line")
                        },
                        style = PharaohTextStyles.Display,
                        color = PharaohColors.Gold500,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.94f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PharaohColors.Gold500),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = PharaohColors.Gold500, thickness = 2.dp)
                    AnimatedContent(
                        targetState = shotIndex,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(if (reduceMotion) 0 else 450)) togetherWith
                                fadeOut(animationSpec = tween(if (reduceMotion) 0 else 450))
                        },
                        label = "ending_caption"
                    ) { idx ->
                        Text(
                            text = when (idx) {
                                0 -> "التفّت ضفيرتا الاسم حول حلقة الشن الذهبية وعاد النور إلى الممر."
                                1 -> "تحت شجرة الإشيد في إيونو، نُقش اسم سنفرو على الورق الخالد."
                                else -> "تبدّد السحر القديم؛ استعاد الملك الصغير اسمه وعاد لجسده على عرش مصر."
                            },
                            style = PharaohTextStyles.Body,
                            color = PharaohColors.Ink100
                        )
                    }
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
                            .testTag("ending_next_button")
                    ) {
                        Text(
                            text = if (shotIndex < 2) ArabicContentPack.text("story.next")
                            else ArabicContentPack.text("map.title"),
                            style = PharaohTextStyles.BodyStrong
                        )
                    }
                }
            }
        }
    }
}
