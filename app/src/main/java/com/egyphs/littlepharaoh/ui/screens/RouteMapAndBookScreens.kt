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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.outlined.Info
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
import com.egyphs.littlepharaoh.data.GemColorId
import com.egyphs.littlepharaoh.data.GemPalette
import com.egyphs.littlepharaoh.data.SaveState
import com.egyphs.littlepharaoh.ui.components.EnchantedGemTile3D
import com.egyphs.littlepharaoh.ui.components.GateEmblemCanvas
import com.egyphs.littlepharaoh.ui.components.HieroglyphSignCanvas
import com.egyphs.littlepharaoh.ui.theme.PharaohColors
import com.egyphs.littlepharaoh.ui.theme.PharaohTextStyles
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.egyphs.littlepharaoh.ui.theme.NotoKufiArabicFamily

@Composable
fun RouteMapScreen(
    save: SaveState,
    all31SlotsSolved: Boolean,
    isReadOnlyTour: Boolean,
    reduceMotion: Boolean,
    onOpenAbout: (Boolean) -> Unit,
    onOpenGate: (Int) -> Unit,
    onOpenBook: () -> Unit,
    onOpenLetterMap: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNameDoor: () -> Unit,
    onOpenRingOrReplayEnding: () -> Unit
) {
    // Map is home (decision D3): no back navigation — system back exits.
    val highestReachableGate = remember(save.gatesOpen, save.currentGate) {
        maxOf(
            save.currentGate,
            (save.gatesOpen.maxOrNull() ?: 0) + 1
        ).coerceIn(1, 10)
    }

    // S-04 scenic layout data (390x2100 canvas): station y-fraction + side.
    data class StationSpec(val gateId: Int, val yFrac: Float, val left: Boolean, val xFrac: Float)
    val stations = listOf(
        StationSpec(10, 270f / 2100f, true, 24f / 390f),
        StationSpec(9, 395f / 2100f, false, 24f / 390f),
        StationSpec(8, 505f / 2100f, true, 32f / 390f),
        StationSpec(7, 595f / 2100f, false, 32f / 390f),
        StationSpec(6, 865f / 2100f, false, 24f / 390f),
        StationSpec(5, 945f / 2100f, true, 24f / 390f),
        StationSpec(4, 1020f / 2100f, false, 20f / 390f),
        StationSpec(3, 1100f / 2100f, true, 20f / 390f),
        StationSpec(2, 1600f / 2100f, false, 20f / 390f),
        StationSpec(1, 1790f / 2100f, false, 24f / 390f)
    )
    val gateById = remember { ArabicContentPack.gates.associateBy { it.id } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("route_map_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            // Slim HUD (score + settings/about). Letter-map & book live on the
            // in-world stone tablets at the route foot, per S-04.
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

                    IconButton(
                        onClick = { onOpenAbout(true) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("map_about_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = ArabicContentPack.text("title.about"),
                            tint = PharaohColors.Ink100
                        )
                    }
                }
            }

            // S-04 scenic canvas: 390x2100 route, scrollable (Gate 1 at the foot).
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                val canvasW = maxWidth
                val canvasH = canvasW * (2100f / 390f)
                Box(
                    modifier = Modifier
                        .width(canvasW)
                        .height(canvasH)
                ) {
                    // 3-region temple stack: summit (10) / pyramids (05) / Nile base (01)
                    Column(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.gate_bg_10),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                        Image(
                            painter = painterResource(id = R.drawable.gate_bg_05),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                        Image(
                            painter = painterResource(id = R.drawable.gate_bg_01),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        )
                    }

                    // Light sanctuary scrim so the temple artwork stays vibrant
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

                    // S-04 winding gold route (lower half, ends at the broken gate)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val sx = size.width / 390f
                        val sy = size.height / 2100f
                        val route = Path().apply {
                            moveTo(225f * sx, 1810f * sy)
                            cubicTo(265f * sx, 1740f * sy, 295f * sx, 1680f * sy, 260f * sx, 1620f * sy)
                            cubicTo(225f * sx, 1560f * sy, 155f * sx, 1470f * sy, 145f * sx, 1350f * sy)
                            cubicTo(135f * sx, 1230f * sy, 80f * sx, 1190f * sy, 96f * sx, 1120f * sy)
                            cubicTo(112f * sx, 1065f * sy, 200f * sx, 1055f * sy, 255f * sx, 1038f * sy)
                        }
                        drawPath(
                            path = route,
                            color = PharaohColors.Gold500.copy(alpha = 0.25f),
                            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = route,
                            color = PharaohColors.Gold500,
                            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Summit block (HTML: top-24 left-8)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = canvasW * 0.082f, top = canvasH * 0.0457f),
                        contentAlignment = AbsoluteAlignment.TopLeft
                    ) {
                        Box(modifier = Modifier.width(canvasW * 0.62f)) {
                            SummitIshedHeader(
                                all31SlotsSolved = all31SlotsSolved,
                                strandsMatched = save.strandsMatched,
                                ringClosed = save.ringClosed,
                                onOpenNameDoor = onOpenNameDoor,
                                onOpenRingOrReplayEnding = onOpenRingOrReplayEnding
                            )
                        }
                    }

                    // Gate stations along the route
                    stations.forEach { st ->
                        val gate = gateById.getValue(st.gateId)
                        val isOpen = gate.id in save.gatesOpen
                        val isCurrent = !isOpen && gate.id == highestReachableGate
                        val isUnlocked = isOpen || gate.id <= highestReachableGate
                        val isNextLocked = !isUnlocked && gate.id == highestReachableGate + 1
                        val gateLevels = ArabicContentPack.levelsForGate(gate.id)
                        val completed = gateLevels.count { it.id in save.activeWords }
                        val earned = gateLevels.sumOf { save.bestWords[it.id]?.stars ?: 0 }
                        val maxStars = gateLevels.size * 3
                        val stars3 = if (maxStars == 0) 0 else
                            kotlin.math.round(earned * 3f / maxStars).toInt().coerceIn(0, 3)
                        val stationState = when {
                            isOpen -> StationState.Open
                            isCurrent -> StationState.Current
                            isNextLocked -> StationState.NextLocked
                            else -> StationState.LockedFar
                        }
                        val label = buildString {
                            append("${toArabicIndic(gate.id)}. ${gate.nameAr}")
                            when (stationState) {
                                StationState.Open -> append(" " + "★".repeat(stars3) + "☆".repeat(3 - stars3))
                                StationState.Current -> append(
                                    " · العب ${toArabicIndic(completed)}/${toArabicIndic(gateLevels.size)}"
                                )
                                StationState.NextLocked -> append(" · مسار مقطوع")
                                StationState.LockedFar -> Unit
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    start = if (st.left) 0.dp else canvasW * st.xFrac,
                                    end = if (st.left) canvasW * st.xFrac else 0.dp,
                                    top = canvasH * st.yFrac
                                ),
                            contentAlignment = if (st.left) AbsoluteAlignment.TopLeft else AbsoluteAlignment.TopRight
                        ) {
                            ScenicStation(
                                gateId = gate.id,
                                stationState = stationState,
                                label = label,
                                reduceMotion = reduceMotion,
                                onClick = { if (isUnlocked) onOpenGate(gate.id) }
                            )
                        }
                    }

                    // Nile label (HTML: top-[1850px] left-6)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(end = canvasW * 0.0615f, top = canvasH * (1850f / 2100f)),
                        contentAlignment = AbsoluteAlignment.TopLeft
                    ) {
                        Surface(
                            color = PharaohColors.Teal850.copy(alpha = 0.9f),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, PharaohColors.Gold500.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "النيل",
                                style = PharaohTextStyles.Caption.copy(
                                    fontFamily = NotoKufiArabicFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                ),
                                color = Color(0xFFA5F3FC),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // In-world stone tablets at the southern base (S-04 bottom bar)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                start = canvasW * 0.0513f,
                                end = canvasW * 0.0513f,
                                bottom = canvasH * 0.0152f
                            ),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StoneTablet(
                                text = ArabicContentPack.text("title.map"),
                                textColor = PharaohColors.Ink100,
                                testTag = "map_letter_map_button",
                                modifier = Modifier.weight(1f),
                                onClick = onOpenLetterMap
                            )
                            StoneTablet(
                                text = "الكتاب",
                                textColor = PharaohColors.Gold500,
                                testTag = "map_book_button",
                                modifier = Modifier.weight(1f),
                                onClick = onOpenBook
                            )
                        }
                    }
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
                    text = "أونو",
                    style = PharaohTextStyles.SectionTitle,
                    color = PharaohColors.Ink300
                )
                Text(
                    text = "شجرة الإشيد (مغلقة · ٣١ وصلة)",
                    style = PharaohTextStyles.Caption,
                    color = PharaohColors.Ink500,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private enum class StationState { LockedFar, NextLocked, Current, Open }

private fun toArabicIndic(value: Int): String =
    value.toString().map { '٠' + (it - '0') }.joinToString("")

private val goldSpecimenPalette: GemPalette
    get() = ArabicContentPack.colours.first { it.colorId == GemColorId.GOLD }

@Composable
private fun StoneTablet(
    text: String,
    textColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = PharaohColors.Teal850.copy(alpha = 0.94f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PharaohColors.Gold500),
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = PharaohTextStyles.Caption.copy(
                    fontFamily = NotoKufiArabicFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = textColor
            )
        }
    }
}

@Composable
private fun ScenicStation(
    gateId: Int,
    stationState: StationState,
    label: String,
    reduceMotion: Boolean,
    onClick: () -> Unit
) {
    val isClickable = stationState == StationState.Current || stationState == StationState.Open
    val chipBorder = when (stationState) {
        StationState.Open, StationState.Current -> PharaohColors.Gold500
        StationState.NextLocked -> PharaohColors.ErrorFill.copy(alpha = 0.7f)
        StationState.LockedFar -> PharaohColors.Gold500.copy(alpha = 0.35f)
    }
    val chipTextColor = when (stationState) {
        StationState.NextLocked -> Color(0xFFFECACA)
        StationState.LockedFar -> PharaohColors.Ink300
        else -> PharaohColors.Ink100
    }

    val pulse by if (!reduceMotion && stationState == StationState.Current) {
        val inf = rememberInfiniteTransition(label = "station_gem_pulse")
        inf.animateFloat(
            initialValue = 1f,
            targetValue = 1.07f,
            animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
            label = "pulse"
        )
    } else {
        mutableFloatStateOf(1f)
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .clickable(enabled = isClickable, onClick = onClick)
            .testTag("map_gate_card_$gateId")
    ) {
        when (stationState) {
            StationState.LockedFar -> {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(PharaohColors.Teal900)
                        .border(1.dp, PharaohColors.Gold500.copy(alpha = 0.45f), CircleShape)
                )
            }
            StationState.NextLocked -> Unit // broken chip only (S-04 stela-broken)
            StationState.Current, StationState.Open -> {
                Box(
                    modifier = Modifier
                        .size(if (stationState == StationState.Current) 44.dp else 36.dp)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                        }
                ) {
                    // Specimen faceted amber gem node (S-04 active-gate node), no glyph.
                    EnchantedGemTile3D(
                        palette = goldSpecimenPalette,
                        letter = null,
                        size = if (stationState == StationState.Current) 44.dp else 36.dp,
                        reduceMotion = reduceMotion
                    )
                }
            }
        }
        Surface(
            color = PharaohColors.Teal850.copy(alpha = 0.92f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(1.dp, chipBorder)
        ) {
            Text(
                text = label,
                style = PharaohTextStyles.Caption.copy(
                    fontFamily = NotoKufiArabicFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = chipTextColor,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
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
