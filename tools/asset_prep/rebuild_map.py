#!/usr/bin/env python3
"""One-off surgery: rebuild RouteMapScreen as the S-04 scenic canvas layout
and replace GateRouteNodeCard with ScenicStation. Run once, then delete.
"""
from pathlib import Path

P = Path("repo/app/src/main/java/com/egyphs/littlepharaoh/ui/screens/RouteMapAndBookScreens.kt")
s = P.read_text(encoding="utf-8")

s = s.replace("import androidx.compose.foundation.lazy.LazyColumn\n", "")
s = s.replace("import androidx.compose.foundation.lazy.items\n", "")
anchor = "import com.egyphs.littlepharaoh.ui.theme.PharaohTextStyles\n"
add = anchor + """import androidx.compose.animation.core.RepeatMode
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
"""
assert anchor in s
s = s.replace(anchor, add, 1)

new_map = r"""@Composable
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

"""

start = s.index("@Composable\nfun RouteMapScreen(")
end = s.index("@Composable\nprivate fun SummitIshedHeader(")
s = s[:start] + new_map + s[end:]

new_station = r"""private enum class StationState { LockedFar, NextLocked, Current, Open }

private fun toArabicIndic(value: Int): String =
    value.toString().map { '٠' + (it - '0') }.joinToString("")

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
                            scaleX = pulse.value
                            scaleY = pulse.value
                        }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.gem_sprite_gold),
                        contentDescription = null,
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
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

"""

start = s.index("@Composable\nprivate fun GateRouteNodeCard(")
end = s.index("/**\n * S-13 Book Overlay")
s = s[:start] + new_station + s[end:]

for imp in [
    "import androidx.compose.foundation.layout.heightIn\n",
    "import androidx.compose.foundation.shape.CircleShape\n",
]:
    if imp.strip().split(".")[-1] not in s:
        s = s.replace(
            "import androidx.compose.foundation.layout.fillMaxWidth\n",
            "import androidx.compose.foundation.layout.fillMaxWidth\n" + imp,
            1,
        )

P.write_text(s, encoding="utf-8")
print("map rebuilt ok")
