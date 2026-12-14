package com.egyphs.littlepharaoh.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.egyphs.littlepharaoh.R
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.data.GateSpec
import com.egyphs.littlepharaoh.data.SaveState
import com.egyphs.littlepharaoh.ui.components.GateEmblemCanvas
import com.egyphs.littlepharaoh.ui.components.HieroglyphSignCanvas
import com.egyphs.littlepharaoh.ui.theme.PharaohColors
import com.egyphs.littlepharaoh.ui.theme.PharaohTextStyles

@Composable
fun RouteMapScreen(
    save: SaveState,
    all31SlotsSolved: Boolean,
    isReadOnlyTour: Boolean,
    onBackToTitle: () -> Unit,
    onOpenGate: (Int) -> Unit,
    onOpenBook: () -> Unit,
    onOpenLetterMap: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNameDoor: () -> Unit,
    onOpenRingOrReplayEnding: () -> Unit
) {
    BackHandler { onBackToTitle() }

    val highestReachableGate = remember(save.gatesOpen, save.currentGate) {
        maxOf(
            save.currentGate,
            (save.gatesOpen.maxOrNull() ?: 0) + 1
        ).coerceIn(1, 10)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("route_map_screen")
    ) {
        // 3-Region Temple Backdrop stack (GateBg-10 top Iunu, GateBg-05 middle Pyramids, GateBg-01 base Nile)
        Column(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.gate_bg_10),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Image(
                painter = painterResource(id = R.drawable.gate_bg_05),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            Image(
                painter = painterResource(id = R.drawable.gate_bg_01),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }

        // Light sanctuary scrim so the 3-region temple artwork stays vibrant
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            PharaohColors.Teal900.copy(alpha = 0.46f),
                            PharaohColors.Teal900.copy(alpha = 0.32f),
                            PharaohColors.SanctuaryIndigo.copy(alpha = 0.54f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // Top HUD Bar (with 8dp+ spacing between controls)
            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, PharaohColors.Teal600),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBackToTitle,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("map_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة",
                            tint = PharaohColors.Ink100
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ArabicContentPack.text("map.title"),
                            style = PharaohTextStyles.SectionTitle,
                            color = PharaohColors.Gold500
                        )
                        Text(
                            text = "النقاط: ${save.stats.totalScore}" + if (isReadOnlyTour) " (عرض فقط)" else "",
                            style = PharaohTextStyles.Caption,
                            color = PharaohColors.Ink300
                        )
                    }

                    IconButton(
                        onClick = onOpenLetterMap,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("map_letter_map_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MenuBook,
                            contentDescription = ArabicContentPack.text("title.map"),
                            tint = PharaohColors.Ink100
                        )
                    }

                    IconButton(
                        onClick = onOpenBook,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("map_book_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoStories,
                            contentDescription = "الكتاب",
                            tint = PharaohColors.Gold500
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("map_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "الإعدادات",
                            tint = PharaohColors.Ink100
                        )
                    }
                }
            }

            // Scrollable road climbing from bottom (Gate 1) to top (Ished Tree & Gate 10)
            // Note: Gates listed 10 down to 1 so Gate 1 sits at the bottom and road climbs upward!
            val gatesDescending = remember { ArabicContentPack.gates.reversed() }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .align(Alignment.CenterHorizontally),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Summit: Ished Tree & Iunu (Hidden until all 31 connector slots are solved: P-32)
                item(key = "summit_ished") {
                    SummitIshedHeader(
                        all31SlotsSolved = all31SlotsSolved,
                        strandsMatched = save.strandsMatched,
                        ringClosed = save.ringClosed,
                        onOpenNameDoor = onOpenNameDoor,
                        onOpenRingOrReplayEnding = onOpenRingOrReplayEnding
                    )
                }

                items(gatesDescending, key = { it.id }) { gate ->
                    val isOpen = gate.id in save.gatesOpen
                    val isCurrentActive = !isOpen && gate.id == highestReachableGate
                    val isUnlocked = isOpen || gate.id <= highestReachableGate

                    val gateLevels = ArabicContentPack.levelsForGate(gate.id)
                    val completedCount = gateLevels.count { it.id in save.activeWords }
                    val earnedStars = gateLevels.sumOf { save.bestWords[it.id]?.stars ?: 0 }

                    GateRouteNodeCard(
                        gate = gate,
                        isOpen = isOpen,
                        isCurrentActive = isCurrentActive,
                        isUnlocked = isUnlocked,
                        completedWordsCount = completedCount,
                        totalWordsCount = gateLevels.size,
                        earnedStars = earnedStars,
                        maxStars = gateLevels.size * 3,
                        onClick = {
                            if (isUnlocked) onOpenGate(gate.id)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SummitIshedHeader(
    all31SlotsSolved: Boolean,
    strandsMatched: Boolean,
    ringClosed: Boolean,
    onOpenNameDoor: () -> Unit,
    onOpenRingOrReplayEnding: () -> Unit
) {
    Surface(
        color = PharaohColors.Teal850.copy(alpha = 0.92f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = if (all31SlotsSolved) 2.dp else 1.dp,
            color = if (all31SlotsSolved) PharaohColors.Gold500 else PharaohColors.Teal600
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("summit_ished_card")
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            if (all31SlotsSolved) {
                // Thin 1.5dp Ished tree line silhouette (Design.md §8)
                Canvas(modifier = Modifier.size(64.dp)) {
                    val cx = size.width / 2f
                    drawLine(
                        color = PharaohColors.Gold500,
                        start = Offset(cx, size.height * 0.9f),
                        end = Offset(cx, size.height * 0.36f),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawCircle(
                        color = PharaohColors.Gold400,
                        radius = size.minDimension * 0.30f,
                        center = Offset(cx, size.height * 0.35f),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
                Text(
                    text = ArabicContentPack.text("map.reveal"),
                    style = PharaohTextStyles.SectionTitle,
                    color = PharaohColors.Gold500
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenNameDoor,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (strandsMatched) PharaohColors.Teal700 else PharaohColors.Gold500,
                            contentColor = if (strandsMatched) PharaohColors.Ink100 else PharaohColors.Teal900
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("map_name_door_button")
                    ) {
                        Text(
                            text = if (strandsMatched) "باب الاسم ✓" else ArabicContentPack.text("name.title"),
                            style = PharaohTextStyles.BodyStrong
                        )
                    }

                    if (strandsMatched) {
                        Button(
                            onClick = onOpenRingOrReplayEnding,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PharaohColors.Gold500,
                                contentColor = PharaohColors.Teal900
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("map_ring_button")
                        ) {
                            Text(
                                text = if (ringClosed) "إعادة الخاتمة ✓" else ArabicContentPack.text("ring.title"),
                                style = PharaohTextStyles.BodyStrong
                            )
                        }
                    }
                }
            } else {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = PharaohColors.Ink500
                )
                Text(
                    text = "إيونو وشجرة الإشيد",
                    style = PharaohTextStyles.SectionTitle,
                    color = PharaohColors.Ink300
                )
                Text(
                    text = "تظهر الشجرة بعد فتح كل البوابات العشر (٣١ وصلة)",
                    style = PharaohTextStyles.Caption,
                    color = PharaohColors.Ink500,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun GateRouteNodeCard(
    gate: GateSpec,
    isOpen: Boolean,
    isCurrentActive: Boolean,
    isUnlocked: Boolean,
    completedWordsCount: Int,
    totalWordsCount: Int,
    earnedStars: Int,
    maxStars: Int,
    onClick: () -> Unit
) {
    val borderColor = when {
        isOpen -> PharaohColors.Gold500
        isCurrentActive -> PharaohColors.Gold400
        else -> PharaohColors.Teal600
    }
    val lineColor = when {
        isOpen -> PharaohColors.Gold500
        isCurrentActive -> PharaohColors.ErrorText
        else -> PharaohColors.Teal700
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isUnlocked) {
                    PharaohColors.Teal850.copy(alpha = 0.92f)
                } else {
                    PharaohColors.Teal900.copy(alpha = 0.72f)
                }
            ),
            border = BorderStroke(if (isCurrentActive) 2.dp else 1.2.dp, borderColor),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = isUnlocked, onClick = onClick)
                .testTag("map_gate_card_${gate.id}")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // False-door gate emblem badge framed over actual gate temple artwork
                Surface(
                    color = if (isOpen) PharaohColors.Gold500.copy(alpha = 0.16f) else PharaohColors.Teal800,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, borderColor),
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Image(
                            painter = painterResource(id = gate.bgDrawableRes),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = if (isUnlocked) 0.85f else 0.35f,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(PharaohColors.Teal900.copy(alpha = 0.38f))
                        )
                        GateEmblemCanvas(
                            emblemId = gate.emblemId,
                            tint = if (isUnlocked) PharaohColors.Gold400 else PharaohColors.Ink500,
                            size = 32.dp
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${gate.id}. ${gate.nameAr}",
                        style = PharaohTextStyles.SectionTitle,
                        color = if (isUnlocked) PharaohColors.Ink100 else PharaohColors.Ink500
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isOpen) "مفتوحة · $completedWordsCount/$totalWordsCount"
                            else if (isUnlocked) "كلمات: $completedWordsCount/$totalWordsCount"
                            else "مغلقة",
                            style = PharaohTextStyles.Caption,
                            color = if (isOpen) PharaohColors.Gold400 else PharaohColors.Ink300
                        )
                        if (earnedStars > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = PharaohColors.Gold500,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "$earnedStars/$maxStars",
                                    style = PharaohTextStyles.Caption,
                                    color = PharaohColors.Gold400
                                )
                            }
                        }
                    }
                }

                if (isOpen) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "مفتوحة",
                        tint = PharaohColors.Gold500
                    )
                } else if (!isUnlocked) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "مغلقة",
                        tint = PharaohColors.Ink500
                    )
                }
            }
        }

        // 3dp route spine connector below gate card (broken red hairline on active/unopened gate: AC-S04-3)
        if (gate.id > 1) {
            Box(
                modifier = Modifier
                    .width(if (isOpen) 3.dp else 2.dp)
                    .height(14.dp)
                    .background(lineColor)
            )
        }
    }
}

/**
 * S-13 Book Overlay (Words, Seals, Route) — Read-only (AC-S13-1..3).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookOverlayModal(
    save: SaveState,
    all31SlotsSolved: Boolean,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        ArabicContentPack.text("book.words"),
        ArabicContentPack.text("book.seals"),
        ArabicContentPack.text("book.route")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900.copy(alpha = 0.96f))
            .safeDrawingPadding()
            .testTag("book_overlay")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "كتاب الطريق",
                    style = PharaohTextStyles.ScreenTitle,
                    color = PharaohColors.Gold500
                )
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("book_close_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "إغلاق",
                        tint = PharaohColors.Ink100
                    )
                }
            }

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = PharaohColors.Teal850,
                contentColor = PharaohColors.Gold500,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = PharaohColors.Gold500
                    )
                }
            ) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = {
                            Text(
                                text = title,
                                style = PharaohTextStyles.BodyStrong,
                                color = if (selectedTab == idx) PharaohColors.Gold500 else PharaohColors.Ink300
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                // Tab 0: Words by gate
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(ArabicContentPack.gates, key = { it.id }) { gate ->
                            val gateLevels = ArabicContentPack.levelsForGate(gate.id)
                            Card(
                                colors = CardDefaults.cardColors(containerColor = PharaohColors.Teal800),
                                border = BorderStroke(1.dp, PharaohColors.Teal600)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "${gate.id}. ${gate.nameAr}",
                                        style = PharaohTextStyles.BodyStrong,
                                        color = PharaohColors.Gold400
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        gateLevels.forEach { lvl ->
                                            val solved = lvl.id in save.activeWords
                                            val rec = save.bestWords[lvl.id]
                                            Surface(
                                                color = if (solved) PharaohColors.Teal700 else PharaohColors.Teal900,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (solved) PharaohColors.Gold500 else PharaohColors.Teal600
                                                )
                                            ) {
                                                Text(
                                                    text = if (solved) "${lvl.word} ★${rec?.stars ?: 1}" else "—",
                                                    style = PharaohTextStyles.Caption,
                                                    color = if (solved) PharaohColors.Ink100 else PharaohColors.Ink500,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // Tab 1: Ten seal slots in gate order (never numbers: AC-S13-1)
                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ArabicContentPack.gates.forEach { gate ->
                                val hasSeal = save.seals.any { it.gateId == gate.id }
                                Surface(
                                    color = if (hasSeal) PharaohColors.Teal800 else PharaohColors.Teal900,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (hasSeal) PharaohColors.Gold500 else PharaohColors.Teal600
                                    ),
                                    modifier = Modifier.size(88.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        if (hasSeal) {
                                            GateEmblemCanvas(
                                                emblemId = gate.emblemId,
                                                tint = PharaohColors.Gold400.copy(alpha = 0.36f),
                                                size = 70.dp
                                            )
                                            HieroglyphSignCanvas(
                                                letter = gate.sealLetter,
                                                tint = PharaohColors.Gold500,
                                                size = 38.dp
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.Lock,
                                                contentDescription = gate.nameAr,
                                                tint = PharaohColors.Ink500
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                // Tab 2: Route text (full text only when 31/31 solved: AC-S13-2)
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = PharaohColors.Teal800,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, PharaohColors.Gold500)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (all31SlotsSolved) {
                                    Text(
                                        text = ArabicContentPack.FULL_ROUTE_TEXT,
                                        style = PharaohTextStyles.Body,
                                        color = PharaohColors.Ink100
                                    )
                                } else if (save.gatesOpen.isEmpty()) {
                                    Text(
                                        text = "افتح أول بوابة عشان يتكتب سطر الطريق هنا.",
                                        style = PharaohTextStyles.Body,
                                        color = PharaohColors.Ink300
                                    )
                                } else {
                                    save.gatesOpen.sorted().forEach { gid ->
                                        val g = ArabicContentPack.gateById(gid)
                                        Text(
                                            text = "${g.nameAr}: ${g.sentenceDisplay}.",
                                            style = PharaohTextStyles.Body,
                                            color = PharaohColors.Ink100
                                        )
                                        HorizontalDivider(color = PharaohColors.Teal600)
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
