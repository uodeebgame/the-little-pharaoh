package com.egyphs.littlepharaoh

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.egyphs.littlepharaoh.ui.screens.AboutDialog
import com.egyphs.littlepharaoh.ui.screens.BookOverlayModal
import com.egyphs.littlepharaoh.ui.screens.FailScreen
import com.egyphs.littlepharaoh.ui.screens.GateComposeScreen
import com.egyphs.littlepharaoh.ui.screens.GateOpenScreen
import com.egyphs.littlepharaoh.ui.screens.LetterMapScreen
import com.egyphs.littlepharaoh.ui.screens.LevelIntroScreen
import com.egyphs.littlepharaoh.ui.screens.MotherQueenOverlay
import com.egyphs.littlepharaoh.ui.screens.NameDoorScreen
import com.egyphs.littlepharaoh.ui.screens.PlaceScreen
import com.egyphs.littlepharaoh.ui.screens.RouteMapScreen
import com.egyphs.littlepharaoh.ui.screens.SettingsScreen
import com.egyphs.littlepharaoh.ui.screens.ShenRingAndEndingScreen
import com.egyphs.littlepharaoh.ui.screens.SplashScreen
import com.egyphs.littlepharaoh.ui.screens.StoryScreen
import com.egyphs.littlepharaoh.ui.screens.StudyScreen
import com.egyphs.littlepharaoh.ui.screens.WordOrderScreen
import com.egyphs.littlepharaoh.ui.state.AppScreen
import com.egyphs.littlepharaoh.ui.state.GameUiState
import com.egyphs.littlepharaoh.ui.state.PharaohViewModel
import com.egyphs.littlepharaoh.ui.theme.LittlePharaohTheme
import com.egyphs.littlepharaoh.ui.theme.PharaohColors
import com.egyphs.littlepharaoh.ui.theme.PharaohTextStyles

class MainActivity : ComponentActivity() {

    private val viewModel: PharaohViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Hook hardened AudioTrack PCM mixer and 60s attempt snapshot into lifecycle
        lifecycle.addObserver(viewModel.audioEngine)
        lifecycle.addObserver(LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppBackgrounded()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppForegrounded()
                else -> Unit
            }
        })

        setContent {
            LittlePharaohTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                LittlePharaohRoot(
                    state = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun LittlePharaohRoot(
    state: GameUiState,
    viewModel: PharaohViewModel
) {
    val reduceMotion = state.save.settings.reduceMotion

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.screen,
            transitionSpec = {
                if (reduceMotion) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    (fadeIn(animationSpec = tween(240)) +
                        scaleIn(initialScale = 0.985f, animationSpec = tween(240))) togetherWith
                        fadeOut(animationSpec = tween(180))
                }
            },
            label = "screen_transition"
        ) { screen ->
        when (screen) {
            AppScreen.SPLASH -> {
                SplashScreen(
                    onSkipSplash = { viewModel.advanceFromSplash() },
                    reduceMotion = reduceMotion
                )
            }

            AppScreen.STORY -> {
                StoryScreen(
                    shotIndex = state.storyShotIndex,
                    reduceMotion = reduceMotion,
                    onNext = { viewModel.advanceStoryShot() },
                    onSkip = { viewModel.skipStory() }
                )
            }

            AppScreen.MAP -> {
                RouteMapScreen(
                    save = state.save,
                    all31SlotsSolved = state.all31SlotsSolved,
                    isReadOnlyTour = state.isReadOnlyTour,
                    reduceMotion = reduceMotion,
                    onOpenAbout = { viewModel.openAboutDialog(it) },
                    onOpenGate = { gid -> viewModel.openGateFromMap(gid) },
                    onOpenBook = { viewModel.openBook(true) },
                    onOpenLetterMap = { viewModel.openReadOnlyLetterMap(true) },
                    onOpenSettings = { viewModel.openSettings() },
                    onOpenNameDoor = { viewModel.enterNameDoor() },
                    onOpenRingOrReplayEnding = {
                        if (state.save.ringClosed) viewModel.replayEndingFromMap()
                        else viewModel.enterShenRing()
                    }
                )
            }

            AppScreen.LEVEL_INTRO -> {
                state.levelRun?.let { run ->
                    LevelIntroScreen(
                        run = run,
                        reduceMotion = reduceMotion,
                        onStartStudy = { viewModel.beginStudyPhase() },
                        onBackToMap = { viewModel.navigateToMap() }
                    )
                }
            }

            AppScreen.STUDY -> {
                state.levelRun?.let { run ->
                    StudyScreen(
                        run = run,
                        reduceMotion = reduceMotion,
                        onBackToMap = { viewModel.navigateToMap() }
                    )
                }
            }

            AppScreen.PLACE -> {
                state.levelRun?.let { run ->
                    PlaceScreen(
                        run = run,
                        reduceMotion = reduceMotion,
                        onPlaceTile = { tid, cell -> viewModel.attemptPlaceTile(tid, cell) },
                        onDragStart = { tid -> viewModel.onDragStart(tid) },
                        onDragEnd = { viewModel.onDragEnd() },
                        onPeek = { viewModel.triggerPeek() },
                        onRequestQueenHint = { viewModel.requestManualQueenHint() },
                        onBackToMap = { viewModel.navigateToMap() }
                    )
                }
            }

            AppScreen.LETTERS -> {
                state.levelRun?.let { run ->
                    LetterMapScreen(
                        isReadOnly = false,
                        run = run,
                        reduceMotion = reduceMotion,
                        onPickLetter = { letter -> viewModel.pickLetterForCurrentGlyph(letter) },
                        onRequestQueenHint = { viewModel.requestManualQueenHint() },
                        onClose = { viewModel.navigateToMap() }
                    )
                }
            }

            AppScreen.WORD -> {
                state.levelRun?.let { run ->
                    WordOrderScreen(
                        run = run,
                        reduceMotion = reduceMotion,
                        onTapScrambledLetter = { idx -> viewModel.tapScrambledWordTile(idx) },
                        onUndoLastLetter = { viewModel.removeLastPickedWordLetter() },
                        onRequestQueenHint = { viewModel.requestManualQueenHint() },
                        onBackToMap = { viewModel.navigateToMap() }
                    )
                }
            }

            AppScreen.GATE_COMPOSE -> {
                GateComposeScreen(
                    state = state.gateCompose,
                    reduceMotion = reduceMotion,
                    onPlaceNextWord = { viewModel.placeNextGateWordInCompose() },
                    onPlaceAllWords = { viewModel.placeAllGateWordsInCompose() },
                    onSelectConnector = { c -> viewModel.selectConnectorTileForActiveSlot(c) },
                    onRequestQueenHint = { viewModel.requestManualQueenHint() },
                    onBackToMap = { viewModel.navigateToMap() }
                )
            }

            AppScreen.GATE_OPEN -> {
                GateOpenScreen(
                    gateId = state.lastOpenedGateId,
                    isReplay = state.replayGateMode,
                    reduceMotion = reduceMotion,
                    onContinueToMap = { viewModel.finishGateOpenTransition() }
                )
            }

            AppScreen.NAME_DOOR -> {
                NameDoorScreen(
                    state = state.nameDoor,
                    reduceMotion = reduceMotion,
                    onPlaceSealInSlot = { gid, slot -> viewModel.placeSealInNameDoorSlot(gid, slot) },
                    onEnterRing = { viewModel.enterShenRing() },
                    onRequestQueenHint = { viewModel.requestManualQueenHint() },
                    onBackToMap = { viewModel.navigateToMap() }
                )
            }

            AppScreen.RING_AND_ENDING -> {
                ShenRingAndEndingScreen(
                    state = state.ring,
                    reduceMotion = reduceMotion,
                    onPickLetter = { l -> viewModel.pickRingLetter(l) },
                    onAdvanceEndingShot = { viewModel.advanceEndingShot() },
                    onRequestQueenHint = { viewModel.requestManualQueenHint() },
                    onBackToMap = { viewModel.navigateToMap() }
                )
            }

            AppScreen.FAIL -> {
                FailScreen(
                    reasonKey = state.levelRun?.failReasonKey ?: "level.fail.time",
                    gateId = state.levelRun?.level?.gateId ?: state.save.currentGate,
                    blessingsRemaining = state.blessingsRemaining,
                    reduceMotion = reduceMotion,
                    onRetry = { viewModel.retryFailedLevel() },
                    onUsePharaohBlessing = { viewModel.activatePharaohBlessing() },
                    onBackToMap = { viewModel.navigateToMap() }
                )
            }

            AppScreen.SETTINGS -> {
                SettingsScreen(
                    settings = state.save.settings,
                    catalogEntries = state.catalogEntries,
                    onLoadCatalog = { viewModel.loadCatalogLazily() },
                    onToggleSound = { viewModel.toggleSound(it) },
                    onToggleMusic = { viewModel.toggleMusic(it) },
                    onToggleReduceMotion = { viewModel.toggleReduceMotion(it) },
                    onNewGame = { viewModel.startFreshNewGame() },
                    onBack = { viewModel.closeSettings() }
                )
            }
        }
        }

        // About dialog from the route-map HUD (extracted from the removed Title screen)
        if (state.aboutVisible) {
            AboutDialog(onDismiss = { viewModel.openAboutDialog(false) })
        }

        // Read-only Letter Map overlay from Map (AC-S08-4 / P-49)
        if (state.letterMapReadOnlyVisible) {
            LetterMapScreen(
                isReadOnly = true,
                run = null,
                reduceMotion = reduceMotion,
                onPickLetter = {},
                onRequestQueenHint = {},
                onClose = { viewModel.openReadOnlyLetterMap(false) }
            )
        }

        // S-13 Book overlay from Map (read-only)
        if (state.bookVisible) {
            BookOverlayModal(
                save = state.save,
                all31SlotsSolved = state.all31SlotsSolved,
                onClose = { viewModel.openBook(false) }
            )
        }

        // H-14: Persistent HUD Log Line for Queen's hint so it survives sound-off / missed animation
        AnimatedVisibility(
            visible = state.hudQueenLog != null && state.screen in setOf(
                AppScreen.PLACE, AppScreen.LETTERS, AppScreen.WORD,
                AppScreen.GATE_COMPOSE, AppScreen.NAME_DOOR, AppScreen.RING_AND_ENDING
            ),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .safeDrawingPadding()
                .padding(top = 64.dp, start = 20.dp, end = 20.dp)
        ) {
            state.hudQueenLog?.let { logText ->
                Surface(
                    color = PharaohColors.Teal850.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PharaohColors.Gold400.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = logText,
                        style = PharaohTextStyles.Caption,
                        color = PharaohColors.Gold200,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // O-01 Mother Queen Edge Overlay (never in STUDY/TITLE/MAP/BOOK/FAIL/SETTINGS/ENDING)
        if (state.screen in setOf(
                AppScreen.PLACE, AppScreen.LETTERS, AppScreen.WORD,
                AppScreen.GATE_COMPOSE, AppScreen.NAME_DOOR, AppScreen.RING_AND_ENDING
            )
        ) {
            MotherQueenOverlay(
                queen = state.queen,
                reduceMotion = reduceMotion,
                onAccept = { viewModel.acceptQueenHint() },
                onDecline = { viewModel.declineQueenHint() }
            )
        }
    }
}
