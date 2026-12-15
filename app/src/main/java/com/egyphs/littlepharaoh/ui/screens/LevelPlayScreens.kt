package com.egyphs.littlepharaoh.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.data.BoardGeometries
import com.egyphs.littlepharaoh.data.ScoringEngine
import com.egyphs.littlepharaoh.ui.components.EnchantedGemTile3D
import com.egyphs.littlepharaoh.ui.components.HieroglyphSignCanvas
import com.egyphs.littlepharaoh.ui.components.StudyGemCircle
import com.egyphs.littlepharaoh.ui.components.TempleBackdropLayer
import com.egyphs.littlepharaoh.ui.state.LevelRunState
import com.egyphs.littlepharaoh.ui.theme.PharaohColors
import com.egyphs.littlepharaoh.ui.theme.PharaohTextStyles
import kotlin.math.roundToInt

/**
 * Shared marked gate glyph inscription strip (P-21 / AC-S05-3 / AC-S09-1).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GateInscriptionStrip(
    gateId: Int,
    highlightWord: String? = null,
    modifier: Modifier = Modifier
) {
    val gate = ArabicContentPack.gateById(gateId)
    Surface(
        color = PharaohColors.Teal850.copy(alpha = 0.92f),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PharaohColors.Teal600),
        modifier = modifier.fillMaxWidth()
    ) {
        FlowRow(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            gate.words.forEach { w ->
                val isMarked = w == highlightWord
                Surface(
                    color = if (isMarked) PharaohColors.Gold500.copy(alpha = 0.14f) else Color.Transparent,
                    shape = RoundedCornerShape(8.dp),
                    border = if (isMarked) BorderStroke(1.5.dp, PharaohColors.Gold500) else null
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        w.forEach { ch ->
                            HieroglyphSignCanvas(
                                letter = ch.toString(),
                                tint = if (isMarked) PharaohColors.Gold400 else PharaohColors.Ink300,
                                size = 22.dp,
                                sunkenRelief = false
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Shared dynamic Stone Board wrapper framing GateBg-XX & exact BoardGrid-XX (480dp max on tablets).
 *
 * Cell placement comes from measured Stitch board geometry (BoardGeometries,
 * generated by tools/asset_prep/03_board_geometry.py): each cell's content is
 * laid out in the art's real empty socket rect, and callers receive the socket
 * size in dp so circles/blocks are sized from the cell — no magic dp tables.
 */
@Composable
fun StoneBoardContainer(
    gateId: Int,
    cols: Int,
    rows: Int,
    modifier: Modifier = Modifier,
    onSocketSize: ((Dp) -> Unit)? = null,
    cellContent: @Composable (cellIndex: Int, socketSize: Dp) -> Unit
) {
    val gate = ArabicContentPack.gateById(gateId)
    val geometry = BoardGeometries.forGate(gateId, cols, rows)
    BoxWithConstraints(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 480.dp)
    ) {
        val boardWidth = maxWidth.coerceAtMost(460.dp)
        Surface(
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(2.dp, PharaohColors.Gold700),
            color = PharaohColors.SanctuaryIndigo,
            modifier = Modifier
                .width(boardWidth)
                .aspectRatio(geometry.aspect)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val boardW = maxWidth
                val boardH = maxHeight
                Image(
                    painter = painterResource(id = gate.boardDrawableRes),
                    contentDescription = null,
                    contentScale = ContentScale.FillBounds,
                    modifier = Modifier.fillMaxSize()
                )
                // Ultra-light vignette so the carved sandstone hieroglyph frame stays vibrant
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PharaohColors.SanctuaryIndigo.copy(alpha = 0.10f))
                )

                val socketW = boardW * geometry.cellW * geometry.socketInCell
                val socketH = boardH * geometry.cellH * geometry.socketInCell
                val socketSize = minOf(socketW, socketH)
                if (onSocketSize != null) {
                    SideEffect { onSocketSize(socketSize) }
                }
                for (r in 0 until rows) {
                    for (c in 0 until cols) {
                        val cellIndex = r * cols + c
                        val centerX = boardW * (geometry.left + (c + 0.5f) * geometry.cellW)
                        val centerY = boardH * (geometry.top + (r + 0.5f) * geometry.cellH)
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .offset(x = centerX - socketW / 2, y = centerY - socketH / 2)
                                .size(socketW, socketH)
                        ) {
                            cellContent(cellIndex, socketSize)
                        }
                    }
                }
            }
        }
    }
}

/**
 * S-05 Level Intro Screen: Empty grid (AC-S05-1), zero timer (AC-S05-2), marked gate inscription (AC-S05-3).
 */
@Composable
fun LevelIntroScreen(
    run: LevelRunState,
    reduceMotion: Boolean,
    onStartStudy: () -> Unit,
    onBackToMap: () -> Unit
) {
    BackHandler { onBackToMap() }
    val gate = ArabicContentPack.gateById(run.level.gateId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("level_intro_screen")
    ) {
        TempleBackdropLayer(backdropRes = gate.bgDrawableRes, reduceMotion = reduceMotion)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onBackToMap,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("level_intro_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "الخريطة",
                        tint = PharaohColors.Ink100
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = ArabicContentPack.text("gate.title", name = gate.nameAr),
                        style = PharaohTextStyles.SectionTitle,
                        color = PharaohColors.Gold500
                    )
                    Text(
                        text = "المرحلة ${run.level.id} من ٥٠ · ${run.level.letters.size} أحجار",
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink300
                    )
                }

                // Mother Queen presence chip (Design.md §9)
                Surface(
                    color = PharaohColors.Teal800,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, PharaohColors.Gold400),
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "الملكة الأم",
                            tint = PharaohColors.Gold400,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            GateInscriptionStrip(
                gateId = gate.id,
                highlightWord = run.level.word,
                modifier = Modifier.widthIn(max = 480.dp)
            )

            // Empty prepared wall grid (recessed sandstone cells visible over BoardGrid-XX)
            StoneBoardContainer(
                gateId = gate.id,
                cols = run.level.cols,
                rows = run.level.rows
            ) { _, _ ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(PharaohColors.SanctuaryIndigo.copy(alpha = 0.24f))
                        .border(1.dp, PharaohColors.Gold700.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                )
            }

            Button(
                onClick = onStartStudy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PharaohColors.Gold500,
                    contentColor = PharaohColors.Teal900
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .heightIn(min = 56.dp)
                    .testTag("level_intro_start_button")
            ) {
                Text(
                    text = ArabicContentPack.text("level.intro.start"),
                    style = PharaohTextStyles.SectionTitle
                )
            }
        }
    }
}

/**
 * S-06 Study Screen: Circles drop at 150ms stagger, counter-clockwise timer, zero glyphs (AC-S06-1..5).
 */
@Composable
fun StudyScreen(
    run: LevelRunState,
    reduceMotion: Boolean,
    onBackToMap: () -> Unit
) {
    BackHandler { onBackToMap() }
    val gate = ArabicContentPack.gateById(run.level.gateId)
    val circleByCell = remember(run.circles) { run.circles.associateBy { it.gridCell } }
    val fraction by animateFloatAsState(
        targetValue = if (run.totalPhaseSeconds > 0) {
            run.remainingSeconds.toFloat() / run.totalPhaseSeconds.toFloat()
        } else 0f,
        animationSpec = tween(250),
        label = "study_timer"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("study_screen")
    ) {
        TempleBackdropLayer(backdropRes = gate.bgDrawableRes, reduceMotion = reduceMotion)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar with CCW circular countdown
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = ArabicContentPack.text("level.study.hint"),
                        style = PharaohTextStyles.SectionTitle,
                        color = PharaohColors.Gold500
                    )
                    Text(
                        text = "المرحلة ${run.level.id} · ${gate.nameAr}",
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink300
                    )
                }

                // Counter-clockwise circular countdown ring
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(56.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = PharaohColors.Teal700,
                            style = Stroke(width = 4.dp.toPx())
                        )
                        drawArc(
                            color = if (run.remainingSeconds <= 2) PharaohColors.ErrorText else PharaohColors.Gold500,
                            startAngle = -90f,
                            sweepAngle = -360f * fraction, // Counter-clockwise drain (AC-S06)
                            useCenter = false,
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Text(
                        text = "${run.remainingSeconds}",
                        style = PharaohTextStyles.HudNumber,
                        color = if (run.remainingSeconds <= 2) PharaohColors.ErrorText else PharaohColors.Ink100
                    )
                }
            }

            StoneBoardContainer(
                gateId = gate.id,
                cols = run.level.cols,
                rows = run.level.rows
            ) { cellIndex, socketSize ->
                val target = circleByCell[cellIndex]
                val isShown = target != null && target.index < run.studyVisibleCount
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(10.dp))
                        .background(PharaohColors.SanctuaryIndigo.copy(alpha = 0.26f))
                        .border(1.dp, PharaohColors.Gold700.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                ) {
                    if (isShown && target != null) {
                        StudyGemCircle(
                            palette = target.palette,
                            size = socketSize * 0.92f
                        )
                    }
                }
            }
        }
    }
}

/**
 * S-07 Place Screen:
 * - 240ms teal veil curtain
 * - Fixed non-scrolling tray of 3D beveled gems + decoys
 * - Drag lifted 24dp above finger OR tap tile then tap cell
 * - 1.5s Peek button + Mother Queen hint chip & Tier 1/2 glow/circle overlay
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlaceScreen(
    run: LevelRunState,
    reduceMotion: Boolean,
    onPlaceTile: (tileId: String, cellIndex: Int) -> Unit,
    onDragStart: (String) -> Unit,
    onDragEnd: () -> Unit,
    onPeek: () -> Unit,
    onRequestQueenHint: () -> Unit,
    onBackToMap: () -> Unit
) {
    BackHandler { onBackToMap() }
    val gate = ArabicContentPack.gateById(run.level.gateId)
    val circleByCell = remember(run.circles) { run.circles.associateBy { it.gridCell } }
    val placedByTargetIdx = remember(run.trayTiles) {
        run.trayTiles.filter { it.isPlaced && it.targetIndex != null }.associateBy { it.targetIndex!! }
    }

    var selectedTileId by remember(run.level.id) { mutableStateOf<String?>(null) }
    var boardSocketSize by remember(run.level.id) { mutableStateOf(56.dp) }
    val cellBounds = remember { mutableStateMapOf<Int, Rect>() }
    var dragTileId by remember { mutableStateOf<String?>(null) }
    var dragPointerRoot by remember { mutableStateOf(Offset.Zero) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }
    var rootSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val lift24Px = with(density) { 24.dp.toPx() }
    val snapGapPx = with(density) { 4.dp.toPx() }
    val hoveredCellIndex = if (dragTileId != null) {
        val dropPoint = Offset(dragPointerRoot.x, dragPointerRoot.y - lift24Px)
        cellBounds.entries.firstOrNull { (_, rect) -> rect.inflate(snapGapPx).contains(dropPoint) }?.key
            ?: cellBounds.entries.firstOrNull { (_, rect) -> rect.contains(dragPointerRoot) }?.key
    } else null

    val veilAlpha by animateFloatAsState(
        targetValue = if (run.veilDropping) 0.92f else 0f,
        animationSpec = tween(240),
        label = "veil_curtain"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .onGloballyPositioned { coords ->
                rootOrigin = coords.positionInRoot()
                rootSize = coords.size
            }
            .testTag("place_screen")
    ) {
        TempleBackdropLayer(backdropRes = gate.bgDrawableRes, reduceMotion = reduceMotion)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top HUD bar: Timer, Mistakes pips, Queen hint & Peek (min 8dp spacing)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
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
                        text = ArabicContentPack.text("level.place.hint"),
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Ink300
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${run.remainingSeconds}ث",
                            style = PharaohTextStyles.HudNumber,
                            color = if (run.remainingSeconds <= 6) PharaohColors.ErrorText else PharaohColors.Gold500
                        )
                        Text(
                            text = "· أخطاء ${run.mistakes}/٣",
                            style = PharaohTextStyles.Caption,
                            color = if (run.mistakes >= 2) PharaohColors.ErrorText else PharaohColors.Ink300
                        )
                        Text(
                            text = "· ${run.currentScore}",
                            style = PharaohTextStyles.Caption,
                            color = PharaohColors.Ink100
                        )
                    }
                }

                OutlinedButton(
                    onClick = onPeek,
                    enabled = !run.usedPeek,
                    border = BorderStroke(
                        1.dp,
                        if (run.usedPeek) PharaohColors.Teal700 else PharaohColors.Gold400
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("place_peek_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Visibility,
                        contentDescription = null,
                        tint = if (run.usedPeek) PharaohColors.Ink500 else PharaohColors.Gold400,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(
                        text = if (run.usedPeek) ArabicContentPack.text("level.peek.used")
                        else ArabicContentPack.text("level.peek"),
                        style = PharaohTextStyles.Caption,
                        color = if (run.usedPeek) PharaohColors.Ink500 else PharaohColors.Ink100
                    )
                }

                IconButton(
                    onClick = onRequestQueenHint,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, PharaohColors.Gold400, CircleShape)
                        .testTag("place_queen_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = "الملكة الأم",
                        tint = PharaohColors.Gold400
                    )
                }
            }

            // Carved Board with drop targets & locked 3D gems
            Box(
                modifier = Modifier.widthIn(max = 480.dp),
                contentAlignment = Alignment.Center
            ) {
                StoneBoardContainer(
                    gateId = gate.id,
                    cols = run.level.cols,
                    rows = run.level.rows,
                    onSocketSize = { boardSocketSize = it }
                ) { cellIndex, socketSize ->
                    val targetCircle = circleByCell[cellIndex]
                    val lockedTile = if (targetCircle != null) placedByTargetIdx[targetCircle.index] else null
                    val isQueenGlow = run.queenRevealCell == cellIndex
                    val isQueenCircle = isQueenGlow && run.queenRevealCircle != null
                    val isWrongCell = run.lastWrongCell == cellIndex
                    val isHovered = hoveredCellIndex == cellIndex && lockedTile == null
                    val cellBorderColor = when {
                        isHovered -> PharaohColors.RoyalGold
                        isQueenGlow -> PharaohColors.RoyalGold
                        isWrongCell -> PharaohColors.ErrorFill
                        dragTileId != null -> PharaohColors.Gold400.copy(alpha = 0.72f)
                        else -> PharaohColors.Gold700.copy(alpha = 0.55f)
                    }
                    val cellGemSize = socketSize * 0.96f
                    val cellGlyphSize = cellGemSize * 0.48f

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isHovered) PharaohColors.Gold500.copy(alpha = 0.22f)
                                else PharaohColors.SanctuaryIndigo.copy(alpha = 0.26f)
                            )
                            .border(
                                width = if (isHovered || isQueenGlow || isWrongCell) 2.5.dp else 1.dp,
                                color = cellBorderColor,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .onGloballyPositioned { coords ->
                                cellBounds[cellIndex] = coords.boundsInRoot()
                            }
                            .clickable(enabled = lockedTile == null && selectedTileId != null) {
                                selectedTileId?.let { tid ->
                                    onPlaceTile(tid, cellIndex)
                                    selectedTileId = null
                                }
                            }
                            .testTag("board_cell_$cellIndex")
                    ) {
                        when {
                            lockedTile != null -> {
                                EnchantedGemTile3D(
                                    palette = lockedTile.palette,
                                    letter = lockedTile.letter,
                                    size = cellGemSize,
                                    glyphSize = cellGlyphSize,
                                    isLocked = true,
                                    reduceMotion = reduceMotion
                                )
                            }
                            run.peekActive && targetCircle != null -> {
                                // P-18: Peek reveals solid colors only, zero glyphs!
                                StudyGemCircle(
                                    palette = targetCircle.palette,
                                    size = socketSize * 0.88f
                                )
                            }
                            isQueenCircle && run.queenRevealCircle != null -> {
                                // Tier 2 Queen Hint: redraws circle (solid color only)
                                StudyGemCircle(
                                    palette = run.queenRevealCircle.palette,
                                    size = socketSize * 0.88f
                                )
                            }
                        }
                    }
                }

                // 240ms Veil Curtain Overlay (M-02)
                if (veilAlpha > 0.01f) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(RoundedCornerShape(16.dp))
                            .background(PharaohColors.Teal900.copy(alpha = veilAlpha))
                            .border(2.dp, PharaohColors.Gold500, RoundedCornerShape(16.dp))
                    )
                }
            }

            // Fixed non-scrolling tray holding all level tiles + decoys (AC-S07-1)
            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.92f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PharaohColors.Teal600),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .testTag("place_tray")
            ) {
                FlowRow(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    run.trayTiles.forEach { tile ->
                        if (tile.isPlaced) {
                            Box(modifier = Modifier.size(52.dp))
                        } else {
                            val isSelected = selectedTileId == tile.tileId
                            var tileOriginRoot by remember(tile.tileId) { mutableStateOf(Offset.Zero) }

                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .onGloballyPositioned { coords ->
                                        tileOriginRoot = coords.positionInRoot()
                                    }
                                    .border(
                                        width = if (isSelected) 2.dp else 0.dp,
                                        color = if (isSelected) PharaohColors.Gold500 else Color.Transparent,
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        selectedTileId = if (isSelected) null else tile.tileId
                                    }
                                    .pointerInput(tile.tileId) {
                                        detectDragGestures(
                                            onDragStart = { startOffset ->
                                                dragTileId = tile.tileId
                                                dragPointerRoot = tileOriginRoot + startOffset
                                                onDragStart(tile.tileId)
                                            },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                val maxX = (rootOrigin.x + rootSize.width.toFloat()).coerceAtLeast(rootOrigin.x)
                                                val maxY = (rootOrigin.y + rootSize.height.toFloat()).coerceAtLeast(rootOrigin.y)
                                                val raw = tileOriginRoot + change.position
                                                dragPointerRoot = Offset(
                                                    x = raw.x.coerceIn(rootOrigin.x, maxX),
                                                    y = raw.y.coerceIn(rootOrigin.y, maxY)
                                                )
                                            },
                                            onDragEnd = {
                                                // Hit-test lifted visual center (24dp above finger) and touch point
                                                val dropPoint = Offset(
                                                    dragPointerRoot.x,
                                                    dragPointerRoot.y - lift24Px
                                                )
                                                val hitCell = cellBounds.entries.firstOrNull { (_, rect) ->
                                                    rect.inflate(snapGapPx).contains(dropPoint)
                                                }?.key ?: cellBounds.entries.firstOrNull { (_, rect) ->
                                                    rect.contains(dragPointerRoot)
                                                }?.key
                                                if (hitCell != null) {
                                                    onPlaceTile(tile.tileId, hitCell)
                                                }
                                                dragTileId = null
                                                onDragEnd()
                                            },
                                            onDragCancel = {
                                                dragTileId = null
                                                onDragEnd()
                                            }
                                        )
                                    }
                                    .alpha(if (dragTileId == tile.tileId) 0.25f else 1f)
                                    .testTag("tray_tile_${tile.tileId}")
                            ) {
                                EnchantedGemTile3D(
                                    palette = tile.palette,
                                    letter = tile.letter,
                                    size = boardSocketSize * 0.92f,
                                    glyphSize = boardSocketSize * 0.46f,
                                    reduceMotion = reduceMotion
                                )
                            }
                        }
                    }
                }
            }
        }

        // Dragged floating 3D gem in physical LTR screen space (never RTL-inverted)
        val activeDragTile = run.trayTiles.firstOrNull { it.tileId == dragTileId }
        if (activeDragTile != null) {
            val floatingSize = boardSocketSize * 1.02f
            val floatingPx = with(density) { floatingSize.toPx() }
            val halfPx = floatingPx / 2f
            val maxLocalX = (rootSize.width.toFloat() - floatingPx).coerceAtLeast(0f)
            val maxLocalY = (rootSize.height.toFloat() - floatingPx).coerceAtLeast(0f)
            val localX = ((dragPointerRoot.x - rootOrigin.x) - halfPx).coerceIn(0f, maxLocalX)
            val localY = ((dragPointerRoot.y - rootOrigin.y) - lift24Px - halfPx).coerceIn(0f, maxLocalY)

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .align(AbsoluteAlignment.TopLeft)
                            .absoluteOffset {
                                IntOffset(localX.roundToInt(), localY.roundToInt())
                            }
                            .testTag("floating_drag_gem")
                    ) {
                        EnchantedGemTile3D(
                            palette = activeDragTile.palette,
                            letter = activeDragTile.letter,
                            size = floatingSize,
                            glyphSize = floatingSize * 0.48f,
                            isDragged = true,
                            reduceMotion = reduceMotion
                        )
                    }
                }
            }
        }
    }
}

/**
 * S-08 Letter Map (Playable inside level OR Read-Only from Title/Map: P-19 / AC-S08-1..4).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LetterMapScreen(
    isReadOnly: Boolean,
    run: LevelRunState?,
    reduceMotion: Boolean,
    onPickLetter: (String) -> Unit,
    onRequestQueenHint: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val gateBackdrop = run?.let { ArabicContentPack.gateById(it.level.gateId).bgDrawableRes }
        ?: com.egyphs.littlepharaoh.R.drawable.gate_bg_01
    val activeTarget = run?.circles?.getOrNull(run.unlockedLettersCount)
    val levelLetterSet = remember(run?.circles) {
        run?.circles?.map { it.letter }?.toSet() ?: emptySet()
    }
    val remainingLetterSet = remember(run?.circles, run?.unlockedLettersCount) {
        run?.circles?.drop(run.unlockedLettersCount)?.map { it.letter }?.toSet() ?: emptySet()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag(if (isReadOnly) "letter_map_readonly" else "letter_map_playable")
    ) {
        TempleBackdropLayer(backdropRes = gateBackdrop, reduceMotion = reduceMotion, dimAlpha = 0.86f)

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
                    onClick = onClose,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "رجوع",
                        tint = PharaohColors.Ink100
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ArabicContentPack.text("letters.title"),
                        style = PharaohTextStyles.SectionTitle,
                        color = PharaohColors.Gold500
                    )
                    if (!isReadOnly && run != null) {
                        Text(
                            text = "${run.remainingSeconds}ث · أخطاء ${run.mistakes}/٣ · ${ArabicContentPack.text("letters.pick")}",
                            style = PharaohTextStyles.Caption,
                            color = if (run.remainingSeconds <= 5) PharaohColors.ErrorText else PharaohColors.Ink300
                        )
                    } else {
                        Text(
                            text = ArabicContentPack.text("letters.note"),
                            style = PharaohTextStyles.Caption,
                            color = PharaohColors.Ink300
                        )
                    }
                }

                if (!isReadOnly) {
                    IconButton(
                        onClick = onRequestQueenHint,
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.dp, PharaohColors.Gold400, CircleShape)
                            .testTag("letters_queen_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = "الملكة الأم",
                            tint = PharaohColors.Gold400
                        )
                    }
                }
            }

            // Waiting tiles bar when inside level
            if (!isReadOnly && run != null && activeTarget != null) {
                Surface(
                    color = PharaohColors.Teal850,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, PharaohColors.Gold500),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EnchantedGemTile3D(
                            palette = activeTarget.palette,
                            letter = activeTarget.letter,
                            size = 54.dp,
                            glyphSize = 28.dp,
                            reduceMotion = reduceMotion
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "الرمز الحالي (${run.unlockedLettersCount + 1}/${run.circles.size})",
                                style = PharaohTextStyles.BodyStrong,
                                color = PharaohColors.Gold400
                            )
                            Text(
                                text = "اضغط على الخانة المطابقة في الجدول",
                                style = PharaohTextStyles.Caption,
                                color = PharaohColors.Ink300
                            )
                        }
                    }
                }
            }

            // Exactly 21 signs in 3 columns (AC-S08-1)
            val rows = remember { ArabicContentPack.glyphs.chunked(3) }
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
            ) {
                rows.forEach { triple ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        triple.forEach { glyph ->
                            val isUsedInLevel = !isReadOnly && glyph.letter in levelLetterSet
                            val isFlashedCorrect = !isReadOnly && (
                                run?.wrongLetterFlash == glyph.letter ||
                                    run?.queenFlashLetter == glyph.letter ||
                                    (run?.queenFlashAllRemainingLetters == true && glyph.letter in remainingLetterSet)
                                )
                            val borderColor = when {
                                isFlashedCorrect -> PharaohColors.Success
                                isUsedInLevel -> PharaohColors.Gold500
                                else -> PharaohColors.Teal600
                            }
                            Surface(
                                color = if (isFlashedCorrect) PharaohColors.Success.copy(alpha = 0.25f)
                                else PharaohColors.Teal800.copy(alpha = 0.90f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(if (isFlashedCorrect || isUsedInLevel) 2.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 78.dp)
                                    .clickable(enabled = !isReadOnly) {
                                        onPickLetter(glyph.letter)
                                    }
                                    .testTag("glyph_map_cell_${glyph.letter}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(6.dp)
                                ) {
                                    HieroglyphSignCanvas(
                                        letter = glyph.letter,
                                        tint = PharaohColors.Gold400,
                                        size = 32.dp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = glyph.letter,
                                        style = PharaohTextStyles.SectionTitle,
                                        color = PharaohColors.Ink100
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Verbatim note (PSD.md §10.3)
            Text(
                text = ArabicContentPack.text("letters.note"),
                style = PharaohTextStyles.Caption,
                color = PharaohColors.Ink300,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/**
 * S-09 Word Order Screen: Gate inscription clue + RTL letter slots + scrambled chips (AC-S09-1..3).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WordOrderScreen(
    run: LevelRunState,
    reduceMotion: Boolean,
    onTapScrambledLetter: (Int) -> Unit,
    onUndoLastLetter: () -> Unit,
    onRequestQueenHint: () -> Unit,
    onBackToMap: () -> Unit
) {
    BackHandler { onBackToMap() }
    val gate = ArabicContentPack.gateById(run.level.gateId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PharaohColors.Teal900)
            .testTag("word_order_screen")
    ) {
        TempleBackdropLayer(backdropRes = gate.bgDrawableRes, reduceMotion = reduceMotion)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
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
                        text = ArabicContentPack.text("word.title"),
                        style = PharaohTextStyles.SectionTitle,
                        color = PharaohColors.Gold500
                    )
                    Text(
                        text = "محاولات خاطئة ${run.wordMistakes}/٣ · اقرأ الترتيب من نقش البوابة",
                        style = PharaohTextStyles.Caption,
                        color = if (run.wordMistakes >= 2) PharaohColors.ErrorText else PharaohColors.Ink300
                    )
                }

                IconButton(
                    onClick = onRequestQueenHint,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, PharaohColors.Gold400, CircleShape)
                        .testTag("word_queen_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = "الملكة الأم",
                        tint = PharaohColors.Gold400
                    )
                }
            }

            // Gate inscription clue marking current level's word (P-21)
            GateInscriptionStrip(
                gateId = gate.id,
                highlightWord = run.level.word,
                modifier = Modifier.widthIn(max = 520.dp)
            )

            // Mother Queen hint banner (Tier 1 first letter / Tier 2 full word flash)
            AnimatedVisibility(visible = run.queenRevealFirstWordLetter != null || run.queenRevealFullWord) {
                Surface(
                    color = PharaohColors.Teal850,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PharaohColors.Gold400)
                ) {
                    Text(
                        text = if (run.queenRevealFullWord) "الترتيب: ${run.level.word}"
                        else "الحرف الأول: ${run.queenRevealFirstWordLetter}",
                        style = PharaohTextStyles.BodyStrong,
                        color = PharaohColors.Gold400,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            // Target RTL letter slots
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                run.level.letters.indices.forEach { slotIdx ->
                    val pickedScrambleIdx = run.pickedWordIndices.getOrNull(slotIdx)
                    val ch = pickedScrambleIdx?.let { run.scrambledLetters.getOrNull(it) }
                    Surface(
                        color = if (run.wordWrongShake) PharaohColors.ErrorFill.copy(alpha = 0.25f)
                        else PharaohColors.Teal800,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.5.dp,
                            when {
                                run.wordWrongShake -> PharaohColors.ErrorFill
                                ch != null -> PharaohColors.Gold500
                                else -> PharaohColors.Teal600
                            }
                        ),
                        modifier = Modifier
                            .size(54.dp)
                            .clickable(enabled = ch != null) { onUndoLastLetter() }
                            .testTag("word_slot_$slotIdx")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = ch ?: "",
                                style = PharaohTextStyles.ScreenTitle,
                                color = PharaohColors.Ink100
                            )
                        }
                    }
                }
            }

            if (run.pickedWordIndices.isNotEmpty()) {
                OutlinedButton(
                    onClick = onUndoLastLetter,
                    border = BorderStroke(1.dp, PharaohColors.Teal600),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("تراجع عن آخر حرف", style = PharaohTextStyles.Caption, color = PharaohColors.Ink300)
                }
            }

            // Scrambled letter tiles
            Surface(
                color = PharaohColors.Teal850.copy(alpha = 0.92f),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, PharaohColors.Teal600),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
            ) {
                FlowRow(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    run.scrambledLetters.forEachIndexed { idx, letter ->
                        val used = idx in run.pickedWordIndices
                        Surface(
                            color = if (used) PharaohColors.Teal900 else PharaohColors.Teal700,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (used) PharaohColors.Teal800 else PharaohColors.Gold400
                            ),
                            modifier = Modifier
                                .size(54.dp)
                                .clickable(enabled = !used) { onTapScrambledLetter(idx) }
                                .testTag("word_chip_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (used) "" else letter,
                                    style = PharaohTextStyles.ScreenTitle,
                                    color = PharaohColors.Ink100
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(visible = run.earnedWordBannerVisible) {
                Surface(
                    color = PharaohColors.Gold500,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("word_done_banner")
                ) {
                    Text(
                        text = "${ArabicContentPack.text("word.done")}: ${run.level.word} (+٢٠٠)",
                        style = PharaohTextStyles.SectionTitle,
                        color = PharaohColors.Teal900,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
