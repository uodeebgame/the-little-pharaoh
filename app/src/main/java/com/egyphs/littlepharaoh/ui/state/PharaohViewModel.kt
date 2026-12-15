package com.egyphs.littlepharaoh.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.egyphs.littlepharaoh.audio.TempleAudioEngine
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.data.CatalogAppEntry
import com.egyphs.littlepharaoh.data.GemPalette
import com.egyphs.littlepharaoh.data.LevelSpec
import com.egyphs.littlepharaoh.data.LoadSaveResult
import com.egyphs.littlepharaoh.data.SaveRepository
import com.egyphs.littlepharaoh.data.SaveState
import com.egyphs.littlepharaoh.data.SavedSeal
import com.egyphs.littlepharaoh.data.SavedWordRecord
import com.egyphs.littlepharaoh.data.ScoringEngine
import com.egyphs.littlepharaoh.data.StudioCatalogClient
import com.egyphs.littlepharaoh.data.SuspendedAttempt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    SPLASH,
    STORY,
    MAP,
    LEVEL_INTRO,
    STUDY,
    PLACE,
    LETTERS,
    WORD,
    GATE_COMPOSE,
    GATE_OPEN,
    NAME_DOOR,
    RING_AND_ENDING,
    FAIL,
    SETTINGS
}

data class CircleTarget(
    val index: Int,
    val letter: String,
    val gridCell: Int,
    val palette: GemPalette
)

data class TrayTile(
    val tileId: String,
    val targetIndex: Int?, // null for decoy tiles
    val letter: String,
    val palette: GemPalette,
    val isPlaced: Boolean = false
)

data class GateComposeUiState(
    val gateId: Int = 1,
    val placedWordsCount: Int = 0,
    val activeSlotIndex: Int = 1,
    val chosenConnectors: Map<Int, String> = emptyMap(),
    val lampsRemaining: Int = 3,
    val maxLamps: Int = 3,
    val wrongReadingActive: Boolean = false,
    val wrongReadingSentence: String = "",
    val statusMessage: String = "",
    val wrongConnectorFlashSlot: Int? = null,
    val queenHighlightWrongSlot: Int? = null
)

data class NameDoorUiState(
    val placedSlots: Map<Int, Int> = emptyMap(), // slot (1..10) -> gateId seal placed
    val scatteredSealOrder: List<Int> = emptyList(), // gateIds in shuffled display order
    val wrongCount: Int = 0,
    val scoreBonusEarned: Int = 0,
    val statusMessage: String = "",
    val queenHintSlot: Int? = null
)

data class RingUiState(
    val lockedSlots: Set<Int> = emptySet(), // 0..4
    val activeSlot: Int = 0,
    val lightsRemaining: Int = 5,
    val isClosingAnimation: Boolean = false,
    val isClosed: Boolean = false,
    val endingShotIndex: Int = -1, // 0..2 during 3-shot ending
    val statusMessage: String = "",
    val queenHintLetter: String? = null
)

data class LevelRunState(
    val level: LevelSpec,
    val circles: List<CircleTarget> = emptyList(),
    val trayTiles: List<TrayTile> = emptyList(),
    val studyVisibleCount: Int = 0,
    val veilDropping: Boolean = false,
    val totalPhaseSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val mistakes: Int = 0,
    val streak: Int = 0,
    val currentScore: Int = 0,
    val usedPeek: Boolean = false,
    val peekActive: Boolean = false,
    val lastLockedCell: Int? = null,
    val lastWrongCell: Int? = null,
    val draggedTileId: String? = null,
    // Letters phase
    val unlockedLettersCount: Int = 0,
    val wrongLetterFlash: String? = null,
    // Word order phase
    val scrambledLetters: List<String> = emptyList(),
    val pickedWordIndices: List<Int> = emptyList(),
    val wordMistakes: Int = 0,
    val wordWrongShake: Boolean = false,
    val earnedWordBannerVisible: Boolean = false,
    // Hints & Queen visual reveals
    val hintsUsedInLevel: Int = 0,
    val tier1UsedInLevel: Boolean = false,
    val tier2UsedInLevel: Boolean = false,
    val queenRevealCell: Int? = null,
    val queenRevealCircle: CircleTarget? = null,
    val queenFlashLetter: String? = null,
    val queenFlashAllRemainingLetters: Boolean = false,
    val queenRevealFirstWordLetter: String? = null,
    val queenRevealFullWord: Boolean = false,
    // Fail info
    val failReasonKey: String = "level.fail.time",
    val failedFromScreen: AppScreen = AppScreen.PLACE
)

data class GameUiState(
    val screen: AppScreen = AppScreen.SPLASH,
    val previousNonLevelScreen: AppScreen = AppScreen.MAP,
    val save: SaveState = SaveState(),
    val isReadOnlyTour: Boolean = false,
    val startupBanner: String? = null,
    val storyShotIndex: Int = 0,
    val bookVisible: Boolean = false,
    val letterMapReadOnlyVisible: Boolean = false,
    val aboutVisible: Boolean = false,
    val levelRun: LevelRunState? = null,
    val gateCompose: GateComposeUiState = GateComposeUiState(),
    val lastOpenedGateId: Int = 1,
    val replayGateMode: Boolean = false,
    val nameDoor: NameDoorUiState = NameDoorUiState(),
    val ring: RingUiState = RingUiState(),
    val queen: QueenHintRequest = QueenHintRequest(),
    val hudQueenLog: String? = null,
    val blessingsUsedThisSession: Int = 0,
    val catalogEntries: List<CatalogAppEntry> = emptyList(),
    val catalogLoading: Boolean = false
) {
    val maxBlessingsPerSession: Int get() = 5
    val blessingsRemaining: Int get() = (maxBlessingsPerSession - blessingsUsedThisSession).coerceAtLeast(0)
    val all31SlotsSolved: Boolean get() = save.gatesOpen.size >= 10
}

class PharaohViewModel(application: Application) : AndroidViewModel(application) {

    val audioEngine = TempleAudioEngine()
    private val saveRepo = SaveRepository(application)
    private val queenEngine = MotherQueenEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var splashJob: Job? = null
    private var studyJob: Job? = null
    private var timerJob: Job? = null
    private var peekJob: Job? = null
    private var queenIdleSeconds: Int = 0
    private var isPaused: Boolean = false

    init {
        loadInitialSave()
        startSplashCountdown()
    }

    private fun loadInitialSave() {
        viewModelScope.launch {
            val result = saveRepo.loadSave()
            when (result) {
                is LoadSaveResult.NewerSchemaReadOnly -> {
                    _uiState.update {
                        it.copy(
                            save = result.state,
                            isReadOnlyTour = true,
                            startupBanner = ArabicContentPack.text("save.newer")
                        )
                    }
                }
                is LoadSaveResult.Loaded -> {
                    val s = result.state
                    audioEngine.soundEnabled = s.settings.sound
                    audioEngine.musicEnabled = s.settings.music
                    audioEngine.startIfNeeded()
                    val banner = if (result.corruptRecovered) ArabicContentPack.text("save.corrupt") else null
                    _uiState.update {
                        it.copy(
                            save = s,
                            startupBanner = banner
                        )
                    }
                }
            }
        }
    }

    fun dismissStartupBanner() {
        _uiState.update { it.copy(startupBanner = null) }
    }

    private fun startSplashCountdown() {
        splashJob?.cancel()
        splashJob = viewModelScope.launch {
            delay(1200)
            advanceFromSplash()
        }
    }

    fun advanceFromSplash() {
        // Map is home (decision D3): splash goes straight to Story (first run)
        // or the route map; a fresh suspended attempt resumes instead.
        splashJob?.cancel()
        val state = _uiState.value
        if (state.screen != AppScreen.SPLASH) return
        val s = state.save
        val suspended = s.suspendedAttempt
        if (suspended != null && System.currentTimeMillis() - suspended.pausedAtEpochMs <= SaveRepository.RESUME_WINDOW_MS) {
            resumeSuspendedAttempt(suspended)
            return
        }
        if (!s.flags.storySeen) {
            _uiState.update { it.copy(screen = AppScreen.STORY, storyShotIndex = 0) }
        } else {
            _uiState.update { it.copy(screen = AppScreen.MAP) }
        }
    }

    fun onStartOrContinueClicked() {
        val state = _uiState.value
        val s = state.save
        // Check 60s mid-attempt resume (D-03)
        val suspended = s.suspendedAttempt
        if (suspended != null && System.currentTimeMillis() - suspended.pausedAtEpochMs <= SaveRepository.RESUME_WINDOW_MS) {
            resumeSuspendedAttempt(suspended)
            return
        }
        if (!s.flags.storySeen) {
            _uiState.update { it.copy(screen = AppScreen.STORY, storyShotIndex = 0) }
        } else {
            _uiState.update { it.copy(screen = AppScreen.MAP) }
        }
    }

    fun startFreshNewGame() {
        val current = _uiState.value.save
        val resetSave = saveRepo.createNewGameFrom(current)
        persistSave(resetSave)
        _uiState.update {
            it.copy(
                save = resetSave,
                levelRun = null,
                screen = if (resetSave.flags.storySeen) AppScreen.MAP else AppScreen.STORY,
                storyShotIndex = 0,
                hudQueenLog = null
            )
        }
    }

    fun advanceStoryShot() {
        val idx = _uiState.value.storyShotIndex
        if (idx < 2) {
            _uiState.update { it.copy(storyShotIndex = idx + 1) }
        } else {
            skipStory()
        }
    }

    fun skipStory() {
        val updated = _uiState.value.save.let {
            it.copy(flags = it.flags.copy(storySeen = true))
        }
        persistSave(updated)
        _uiState.update { it.copy(save = updated, screen = AppScreen.MAP) }
    }

    fun openSettings() {
        val current = _uiState.value.screen
        val returnTo = if (current == AppScreen.SETTINGS) _uiState.value.previousNonLevelScreen else current
        _uiState.update {
            it.copy(
                screen = AppScreen.SETTINGS,
                previousNonLevelScreen = returnTo,
                aboutVisible = false
            )
        }
    }

    fun closeSettings() {
        val backTo = _uiState.value.previousNonLevelScreen
        _uiState.update { it.copy(screen = backTo) }
    }

    fun openBook(open: Boolean) {
        _uiState.update { it.copy(bookVisible = open) }
    }

    fun openReadOnlyLetterMap(open: Boolean) {
        // AC-S08-4 / P-49: Read-only from Title or Map, never pauses a level timer
        _uiState.update { it.copy(letterMapReadOnlyVisible = open) }
    }

    fun openAboutDialog(open: Boolean) {
        _uiState.update { it.copy(aboutVisible = open) }
    }

    fun toggleSound(enabled: Boolean) {
        audioEngine.soundEnabled = enabled
        val updated = _uiState.value.save.let { it.copy(settings = it.settings.copy(sound = enabled)) }
        persistSave(updated)
        _uiState.update { it.copy(save = updated) }
    }

    fun toggleMusic(enabled: Boolean) {
        audioEngine.musicEnabled = enabled
        val updated = _uiState.value.save.let { it.copy(settings = it.settings.copy(music = enabled)) }
        persistSave(updated)
        _uiState.update { it.copy(save = updated) }
    }

    fun toggleReduceMotion(enabled: Boolean) {
        val updated = _uiState.value.save.let { it.copy(settings = it.settings.copy(reduceMotion = enabled)) }
        persistSave(updated)
        _uiState.update { it.copy(save = updated) }
    }

    fun loadCatalogLazily() {
        if (_uiState.value.catalogLoading || _uiState.value.catalogEntries.isNotEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(catalogLoading = true) }
            val entries = StudioCatalogClient.fetchCatalogSafely()
            _uiState.update { it.copy(catalogEntries = entries, catalogLoading = false) }
        }
    }

    fun navigateToMap() {
        stopActiveJobs()
        _uiState.update {
            it.copy(
                screen = AppScreen.MAP,
                levelRun = null,
                queen = QueenHintRequest(),
                hudQueenLog = null
            )
        }
    }

    fun openGateFromMap(gateId: Int) {
        val save = _uiState.value.save
        if (gateId in save.gatesOpen) {
            // AC-S04-4: Open gate replays its completed Gate Open showcase without re-awarding points
            _uiState.update {
                it.copy(
                    lastOpenedGateId = gateId,
                    replayGateMode = true,
                    screen = AppScreen.GATE_OPEN
                )
            }
            return
        }

        val gateLevels = ArabicContentPack.levelsForGate(gateId)
        val completedActiveWords = save.activeWords.toSet()
        val nextUnfinished = gateLevels.firstOrNull { it.id !in completedActiveWords }
        if (nextUnfinished == null) {
            // All words for this gate are complete -> open Gate Compose!
            startGateCompose(gateId)
        } else {
            enterLevelIntro(nextUnfinished.id)
        }
    }

    fun enterLevelIntro(levelId: Int) {
        stopActiveJobs()
        queenEngine.onEnterLevel()
        val level = ArabicContentPack.levelById(levelId)
        val run = LevelRunState(level = level)
        _uiState.update {
            it.copy(
                screen = AppScreen.LEVEL_INTRO,
                levelRun = run,
                queen = QueenHintRequest(),
                hudQueenLog = null
            )
        }
    }

    fun beginStudyPhase() {
        val run = _uiState.value.levelRun ?: return
        val level = run.level
        val totalCells = level.cols * level.rows
        val shuffledCells = (0 until totalCells).shuffled().take(level.letters.size)
        val palettes = ArabicContentPack.colours
        val chosenCirclePalettes = MutableList(level.letters.size) { idx ->
            palettes[(idx + level.id) % palettes.size]
        }.shuffled()

        val circles = level.letters.mapIndexed { idx, letter ->
            CircleTarget(
                index = idx,
                letter = letter,
                gridCell = shuffledCells[idx],
                palette = chosenCirclePalettes[idx]
            )
        }

        // P-13: Decoy tiles use palette colours NOT used on any circle in this attempt
        val usedColorIds = circles.map { it.palette.colorId }.toSet()
        val unusedPalettes = palettes.filter { it.colorId !in usedColorIds }
        val decoyPalettes = if (unusedPalettes.isNotEmpty()) unusedPalettes else palettes
        val decoyLetters = ArabicContentPack.alphabet.filter { it !in level.letters }.shuffled()

        val realTiles = circles.map { c ->
            TrayTile(
                tileId = "real_${c.index}_${c.letter}",
                targetIndex = c.index,
                letter = c.letter,
                palette = c.palette
            )
        }
        val decoyTiles = List(level.decoys) { dIdx ->
            val p = decoyPalettes[dIdx % decoyPalettes.size]
            val l = decoyLetters.getOrElse(dIdx) { ArabicContentPack.alphabet[dIdx] }
            TrayTile(
                tileId = "decoy_$dIdx",
                targetIndex = null,
                letter = l,
                palette = p
            )
        }

        val allTiles = (realTiles + decoyTiles).shuffled()
        val updatedRun = run.copy(
            circles = circles,
            trayTiles = allTiles,
            studyVisibleCount = 0,
            totalPhaseSeconds = level.studySeconds,
            remainingSeconds = level.studySeconds
        )

        _uiState.update {
            it.copy(
                screen = AppScreen.STUDY,
                levelRun = updatedRun,
                queen = QueenHintRequest() // AC-S06-5: Never in STUDY
            )
        }

        studyJob?.cancel()
        studyJob = viewModelScope.launch {
            val circleCount = circles.size
            // Drop circles 150ms apart simultaneously with countdown starting
            launch {
                for (i in 1..circleCount) {
                    while (isPaused) delay(50)
                    _uiState.update { st ->
                        val r = st.levelRun ?: return@update st
                        st.copy(levelRun = r.copy(studyVisibleCount = i))
                    }
                    audioEngine.playCircleDrop(i - 1)
                    if (i < circleCount) delay(150)
                }
            }
            for (sec in level.studySeconds downTo 1) {
                delay(1000)
                while (isPaused) delay(50)
                _uiState.update { st ->
                    val r = st.levelRun ?: return@update st
                    st.copy(levelRun = r.copy(remainingSeconds = (sec - 1).coerceAtLeast(0)))
                }
            }
            transitionStudyToPlace()
        }
    }

    private fun transitionStudyToPlace() {
        val run = _uiState.value.levelRun ?: return
        audioEngine.playVeilDrop()
        queenIdleSeconds = 0
        queenEngine.onEnterPhase(System.currentTimeMillis())

        val placeRun = run.copy(
            veilDropping = true,
            totalPhaseSeconds = run.level.placeSeconds,
            remainingSeconds = run.level.placeSeconds
        )
        _uiState.update {
            it.copy(
                screen = AppScreen.PLACE,
                levelRun = placeRun
            )
        }
        viewModelScope.launch {
            delay(240) // M-02 veil curtain duration
            _uiState.update { st ->
                val r = st.levelRun ?: return@update st
                st.copy(levelRun = r.copy(veilDropping = false))
            }
            startActivePhaseTimer()
        }
    }

    private fun startActivePhaseTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val st = _uiState.value
                if (isPaused || st.queen.overlayState == QueenOverlayState.ASKING || st.queen.overlayState == QueenOverlayState.HELPING) {
                    continue
                }
                val screen = st.screen
                if (screen != AppScreen.PLACE && screen != AppScreen.LETTERS && screen != AppScreen.WORD) {
                    break
                }
                val run = st.levelRun ?: break

                if (screen == AppScreen.PLACE) {
                    queenIdleSeconds++
                    if (queenIdleSeconds >= 20) {
                        maybeTriggerQueen(QueenTriggerType.PLACE_IDLE, QueenPhase.PLACE)
                    }
                }

                // Timer tick runs AFTER input handler; if remainingSeconds hits 0 and not yet completed -> Fail (P-46)
                if (screen == AppScreen.PLACE || screen == AppScreen.LETTERS) {
                    val nextSec = run.remainingSeconds - 1
                    if (nextSec <= 0) {
                        // Last moment check: if all tiles were placed on this frame, lock wins (P-46)
                        if (screen == AppScreen.PLACE && run.circles.indices.all { idx ->
                                run.trayTiles.any { it.targetIndex == idx && it.isPlaced }
                            }) {
                            enterLettersPhase()
                        } else {
                            triggerLevelFailure("level.fail.time", screen)
                        }
                        break
                    } else {
                        _uiState.update { cur ->
                            val r = cur.levelRun ?: return@update cur
                            cur.copy(levelRun = r.copy(remainingSeconds = nextSec))
                        }
                    }
                }
            }
        }
    }

    fun onDragStart(tileId: String) {
        audioEngine.playGemLift()
        _uiState.update { st ->
            val r = st.levelRun ?: return@update st
            st.copy(levelRun = r.copy(draggedTileId = tileId))
        }
    }

    fun onDragEnd() {
        _uiState.update { st ->
            val r = st.levelRun ?: return@update st
            st.copy(levelRun = r.copy(draggedTileId = null))
        }
    }

    fun attemptPlaceTile(tileId: String, cellIndex: Int) {
        val st = _uiState.value
        if (st.screen != AppScreen.PLACE) return
        if (st.queen.overlayState != QueenOverlayState.HIDDEN) return
        val run = st.levelRun ?: return
        val tile = run.trayTiles.firstOrNull { it.tileId == tileId && !it.isPlaced } ?: return

        val circleAtCell = run.circles.firstOrNull { it.gridCell == cellIndex }
        val isMatch = circleAtCell != null &&
            circleAtCell.palette.colorId == tile.palette.colorId &&
            circleAtCell.palette.pattern == tile.palette.pattern

        if (isMatch && circleAtCell != null) {
            queenIdleSeconds = 0
            // Also find an unplaced real tile matching this circle so we lock cleanly even if duplicate color existed
            val placedRealTile = run.trayTiles.firstOrNull {
                !it.isPlaced && it.targetIndex == circleAtCell.index
            } ?: tile

            val updatedTiles = run.trayTiles.map { t ->
                if (t.tileId == placedRealTile.tileId) t.copy(isPlaced = true) else t
            }
            val placedCount = updatedTiles.count { it.isPlaced && it.targetIndex != null }
            val allPlaced = placedCount >= run.circles.size
            val newStreak = run.streak + 1
            val points = ScoringEngine.placementPoints(newStreak, isFinalPlacement = allPlaced)
            audioEngine.playGemLock(newStreak)

            val updatedRun = run.copy(
                trayTiles = updatedTiles,
                streak = newStreak,
                currentScore = run.currentScore + points,
                lastLockedCell = cellIndex,
                lastWrongCell = null,
                draggedTileId = null
            )

            _uiState.update { it.copy(levelRun = updatedRun) }

            if (allPlaced) {
                // P-46: Lock wins on same frame; award remaining time x10 & advance to Letters
                val timeBonus = updatedRun.remainingSeconds * 10
                _uiState.update { cur ->
                    val r = cur.levelRun ?: return@update cur
                    cur.copy(levelRun = r.copy(currentScore = r.currentScore + timeBonus))
                }
                enterLettersPhase()
            }
        } else {
            // Wrong placement: return tile, -5s, mistakes++, reset streak, 4th fails (P-14, P-17)
            audioEngine.playWrongMove()
            queenEngine.recordFailedActionForDeclinedTriggers()
            val newMistakes = run.mistakes + 1
            val newRemaining = (run.remainingSeconds - 5).coerceAtLeast(0)
            val updatedRun = run.copy(
                mistakes = newMistakes,
                streak = 0,
                remainingSeconds = newRemaining,
                lastWrongCell = cellIndex,
                draggedTileId = null
            )
            _uiState.update { it.copy(levelRun = updatedRun) }

            if (newMistakes > ScoringEngine.MAX_WRONG_PER_LEVEL || newRemaining <= 0) {
                val reason = if (newMistakes > ScoringEngine.MAX_WRONG_PER_LEVEL) {
                    "level.fail.mistakes"
                } else {
                    "level.fail.time"
                }
                triggerLevelFailure(reason, AppScreen.PLACE)
            } else if (newMistakes >= 2) {
                maybeTriggerQueen(QueenTriggerType.PLACE_WRONG, QueenPhase.PLACE)
            }
        }
    }

    fun triggerPeek() {
        val st = _uiState.value
        if (st.screen != AppScreen.PLACE) return
        val run = st.levelRun ?: return
        if (run.usedPeek) return

        // P-18: One peek per level reveals colours for 1.5s only, caps stars at 2, resets streak
        _uiState.update { cur ->
            val r = cur.levelRun ?: return@update cur
            cur.copy(levelRun = r.copy(usedPeek = true, peekActive = true, streak = 0))
        }
        peekJob?.cancel()
        peekJob = viewModelScope.launch {
            delay(1500)
            _uiState.update { cur ->
                val r = cur.levelRun ?: return@update cur
                cur.copy(levelRun = r.copy(peekActive = false))
            }
        }
    }

    private fun enterLettersPhase() {
        timerJob?.cancel()
        peekJob?.cancel()
        val run = _uiState.value.levelRun ?: return
        queenEngine.onEnterPhase(System.currentTimeMillis())

        val letterRun = run.copy(
            totalPhaseSeconds = run.level.letterSeconds,
            remainingSeconds = run.level.letterSeconds,
            unlockedLettersCount = 0,
            wrongLetterFlash = null,
            queenRevealCell = null,
            queenRevealCircle = null
        )
        _uiState.update {
            it.copy(
                screen = AppScreen.LETTERS,
                levelRun = letterRun
            )
        }
        startActivePhaseTimer()
    }

    fun pickLetterForCurrentGlyph(pickedLetter: String) {
        val st = _uiState.value
        if (st.screen != AppScreen.LETTERS) return
        if (st.queen.overlayState != QueenOverlayState.HIDDEN) return
        val run = st.levelRun ?: return
        val idx = run.unlockedLettersCount
        if (idx >= run.circles.size) return

        val expectedLetter = run.circles[idx].letter
        if (pickedLetter == expectedLetter) {
            audioEngine.playLetterMatch()
            val nextUnlocked = idx + 1
            val updatedRun = run.copy(
                unlockedLettersCount = nextUnlocked,
                currentScore = run.currentScore + ScoringEngine.CORRECT_LETTER_POINTS,
                wrongLetterFlash = null
            )
            _uiState.update { it.copy(levelRun = updatedRun) }

            if (nextUnlocked >= run.circles.size) {
                enterWordOrderPhase()
            }
        } else {
            // P-20: -3s, flash correct letter 800ms, mistakes++
            audioEngine.playWrongMove()
            queenEngine.recordFailedActionForDeclinedTriggers()
            val newMistakes = run.mistakes + 1
            val newSec = (run.remainingSeconds - 3).coerceAtLeast(0)
            val updatedRun = run.copy(
                mistakes = newMistakes,
                remainingSeconds = newSec,
                wrongLetterFlash = expectedLetter
            )
            _uiState.update { it.copy(levelRun = updatedRun) }

            viewModelScope.launch {
                delay(800)
                _uiState.update { cur ->
                    val r = cur.levelRun ?: return@update cur
                    cur.copy(levelRun = r.copy(wrongLetterFlash = null))
                }
            }

            if (newMistakes > ScoringEngine.MAX_WRONG_PER_LEVEL || newSec <= 0) {
                val reason = if (newMistakes > ScoringEngine.MAX_WRONG_PER_LEVEL) {
                    "level.fail.mistakes"
                } else {
                    "level.fail.time"
                }
                triggerLevelFailure(reason, AppScreen.LETTERS)
            } else if (newMistakes >= 2) {
                maybeTriggerQueen(QueenTriggerType.LETTERS_WRONG, QueenPhase.LETTERS)
            }
        }
    }

    private fun enterWordOrderPhase() {
        timerJob?.cancel()
        val run = _uiState.value.levelRun ?: return
        queenEngine.onEnterPhase(System.currentTimeMillis())

        val original = run.level.letters
        var scrambled = original.shuffled()
        if (scrambled == original && original.size > 1) {
            scrambled = original.reversed()
        }
        val wordRun = run.copy(
            scrambledLetters = scrambled,
            pickedWordIndices = emptyList(),
            wordMistakes = 0,
            wordWrongShake = false,
            queenFlashLetter = null,
            queenFlashAllRemainingLetters = false
        )
        _uiState.update {
            it.copy(
                screen = AppScreen.WORD,
                levelRun = wordRun
            )
        }
    }

    fun tapScrambledWordTile(scrambleIdx: Int) {
        val st = _uiState.value
        if (st.screen != AppScreen.WORD) return
        if (st.queen.overlayState != QueenOverlayState.HIDDEN) return
        val run = st.levelRun ?: return
        if (scrambleIdx in run.pickedWordIndices) return

        val nextPicked = run.pickedWordIndices + scrambleIdx
        _uiState.update { it.copy(levelRun = run.copy(pickedWordIndices = nextPicked)) }

        if (nextPicked.size == run.level.letters.size) {
            val assembled = nextPicked.joinToString("") { run.scrambledLetters[it] }
            if (assembled == run.level.word) {
                completeWordAndLevel(run)
            } else {
                // AC-S09-3: 3 wrong submissions fail the level
                audioEngine.playWrongMove()
                queenEngine.recordFailedActionForDeclinedTriggers()
                val newWordMistakes = run.wordMistakes + 1
                _uiState.update {
                    it.copy(
                        levelRun = run.copy(
                            wordMistakes = newWordMistakes,
                            pickedWordIndices = emptyList(),
                            wordWrongShake = true
                        )
                    )
                }
                viewModelScope.launch {
                    delay(260)
                    _uiState.update { cur ->
                        val r = cur.levelRun ?: return@update cur
                        cur.copy(levelRun = r.copy(wordWrongShake = false))
                    }
                }
                if (newWordMistakes >= ScoringEngine.MAX_WRONG_PER_LEVEL) {
                    triggerLevelFailure("level.fail.mistakes", AppScreen.WORD)
                } else if (newWordMistakes >= 2) {
                    maybeTriggerQueen(QueenTriggerType.WORD_WRONG, QueenPhase.WORD)
                }
            }
        }
    }

    fun removeLastPickedWordLetter() {
        val run = _uiState.value.levelRun ?: return
        if (run.pickedWordIndices.isEmpty()) return
        _uiState.update {
            it.copy(levelRun = run.copy(pickedWordIndices = run.pickedWordIndices.dropLast(1)))
        }
    }

    private fun completeWordAndLevel(run: LevelRunState) {
        audioEngine.playWordEarned()
        stopActiveJobs()

        val cleanBonus = if (run.mistakes == 0 && !run.usedPeek && !run.tier1UsedInLevel && !run.tier2UsedInLevel) {
            ScoringEngine.CLEAN_LEVEL_BONUS
        } else 0

        var finalScore = run.currentScore + cleanBonus + ScoringEngine.WORD_COMPLETE_POINTS
        if (run.tier2UsedInLevel) {
            finalScore = ScoringEngine.applyTier2Discount(finalScore)
        }
        finalScore = finalScore.coerceAtLeast(0)

        val stars = ScoringEngine.computeStars(
            mistakes = run.mistakes,
            usedPeek = run.usedPeek,
            tier1HintUsed = run.tier1UsedInLevel,
            tier2HintUsed = run.tier2UsedInLevel,
            remainingPlaceSeconds = run.remainingSeconds,
            totalPlaceSeconds = run.level.placeSeconds
        )

        val curSave = _uiState.value.save
        val prevBest = curSave.bestWords[run.level.id]
        val mergedBest = if (prevBest == null) {
            SavedWordRecord(run.level.id, run.level.gateId, run.level.word, stars, finalScore)
        } else {
            prevBest.copy(
                stars = maxOf(prevBest.stars, stars),
                bestScore = maxOf(prevBest.bestScore, finalScore)
            )
        }

        val updatedActiveWords = (curSave.activeWords + run.level.id).distinct()
        val updatedBestWords = curSave.bestWords + (run.level.id to mergedBest)
        val deltaTotal = if (prevBest == null) finalScore else (mergedBest.bestScore - prevBest.bestScore).coerceAtLeast(0)

        val gateLevels = ArabicContentPack.levelsForGate(run.level.gateId)
        val allGateWordsDone = gateLevels.all { it.id in updatedActiveWords }

        val updatedSave = curSave.copy(
            currentGate = run.level.gateId,
            currentLevel = (run.level.id + 1).coerceAtMost(50),
            activeWords = updatedActiveWords,
            bestWords = updatedBestWords,
            stats = curSave.stats.copy(totalScore = curSave.stats.totalScore + deltaTotal),
            suspendedAttempt = null
        )
        persistSave(updatedSave)

        _uiState.update {
            it.copy(
                save = updatedSave,
                levelRun = run.copy(earnedWordBannerVisible = true)
            )
        }

        viewModelScope.launch {
            delay(750)
            if (allGateWordsDone) {
                startGateCompose(run.level.gateId)
            } else {
                val nextLvl = gateLevels.first { it.id !in updatedActiveWords }
                enterLevelIntro(nextLvl.id)
            }
        }
    }

    private fun triggerLevelFailure(reasonKey: String, fromScreen: AppScreen) {
        stopActiveJobs()
        audioEngine.playWrongMove()
        val curSave = _uiState.value.save
        val updatedSave = curSave.copy(
            stats = curSave.stats.copy(levelsFailed = curSave.stats.levelsFailed + 1),
            suspendedAttempt = null
        )
        persistSave(updatedSave)
        _uiState.update { st ->
            val r = st.levelRun ?: return@update st.copy(screen = AppScreen.FAIL, save = updatedSave)
            st.copy(
                save = updatedSave,
                screen = AppScreen.FAIL,
                queen = QueenHintRequest(),
                levelRun = r.copy(failReasonKey = reasonKey, failedFromScreen = fromScreen)
            )
        }
    }

    fun retryFailedLevel() {
        val levelId = _uiState.value.levelRun?.level?.id ?: _uiState.value.save.currentLevel
        enterLevelIntro(levelId)
    }

    fun activatePharaohBlessing() {
        val st = _uiState.value
        if (st.blessingsRemaining <= 0) return
        val run = st.levelRun ?: return
        val resumeScreen = when (run.failedFromScreen) {
            AppScreen.LETTERS -> AppScreen.LETTERS
            else -> AppScreen.PLACE
        }
        val extraRun = run.copy(
            remainingSeconds = run.remainingSeconds + 30,
            mistakes = (run.mistakes - 1).coerceAtLeast(0),
            wordMistakes = 0
        )
        _uiState.update {
            it.copy(
                blessingsUsedThisSession = it.blessingsUsedThisSession + 1,
                screen = resumeScreen,
                levelRun = extraRun
            )
        }
        startActivePhaseTimer()
    }

    // ---- S-10 / S-11 Gate Compose ----

    private fun startGateCompose(gateId: Int) {
        stopActiveJobs()
        queenEngine.onEnterPhase(System.currentTimeMillis())
        val save = _uiState.value.save
        val maxLamps = save.gateMaxLampsByGate[gateId] ?: 3
        _uiState.update {
            it.copy(
                screen = AppScreen.GATE_COMPOSE,
                levelRun = null,
                queen = QueenHintRequest(),
                gateCompose = GateComposeUiState(
                    gateId = gateId,
                    placedWordsCount = 0,
                    activeSlotIndex = 1,
                    lampsRemaining = maxLamps,
                    maxLamps = maxLamps
                )
            )
        }
    }

    fun placeNextGateWordInCompose() {
        val gc = _uiState.value.gateCompose
        val gate = ArabicContentPack.gateById(gc.gateId)
        if (gc.placedWordsCount < gate.words.size) {
            audioEngine.playLetterMatch()
            _uiState.update {
                it.copy(gateCompose = gc.copy(placedWordsCount = gc.placedWordsCount + 1))
            }
        }
    }

    fun placeAllGateWordsInCompose() {
        val gc = _uiState.value.gateCompose
        val gate = ArabicContentPack.gateById(gc.gateId)
        audioEngine.playLetterMatch()
        _uiState.update {
            it.copy(gateCompose = gc.copy(placedWordsCount = gate.words.size))
        }
    }

    fun selectConnectorTileForActiveSlot(chosenConnector: String) {
        val gc = _uiState.value.gateCompose
        if (gc.wrongReadingActive || _uiState.value.queen.overlayState != QueenOverlayState.HIDDEN) return
        val gate = ArabicContentPack.gateById(gc.gateId)
        if (gc.placedWordsCount < gate.words.size) return

        val slot = gate.slots.firstOrNull { it.index == gc.activeSlotIndex } ?: return
        if (chosenConnector in slot.accepted) {
            audioEngine.playGemLock(gc.activeSlotIndex)
            val newChosen = gc.chosenConnectors + (slot.index to chosenConnector)
            val nextSlot = gate.slots.firstOrNull { it.index !in newChosen }?.index ?: -1
            _uiState.update {
                it.copy(
                    gateCompose = gc.copy(
                        chosenConnectors = newChosen,
                        activeSlotIndex = nextSlot,
                        statusMessage = "",
                        queenHighlightWrongSlot = null
                    )
                )
            }
            if (newChosen.size >= gate.slots.size) {
                completeGateOpen(gate.id)
            }
        } else {
            // P-26: Wrong connector renders misread sentence, breaks route, removes lamp after 240ms hold
            audioEngine.playLampOut()
            queenEngine.recordFailedActionForDeclinedTriggers()
            val badSentence = buildRenderedGateSentence(
                gate.sentenceSegments,
                gc.chosenConnectors + (slot.index to chosenConnector)
            )
            val newLamps = (gc.lampsRemaining - 1).coerceAtLeast(0)
            val curSave = _uiState.value.save
            val deductedSave = curSave.copy(
                stats = curSave.stats.copy(
                    totalScore = (curSave.stats.totalScore - ScoringEngine.WRONG_CONNECTOR_PENALTY).coerceAtLeast(0)
                )
            )
            persistSave(deductedSave)

            _uiState.update {
                it.copy(
                    save = deductedSave,
                    gateCompose = gc.copy(
                        wrongReadingActive = true,
                        wrongReadingSentence = badSentence,
                        lampsRemaining = newLamps,
                        wrongConnectorFlashSlot = slot.index,
                        statusMessage = ArabicContentPack.text("gate.wrong.read")
                    )
                )
            }

            viewModelScope.launch {
                delay(240)
                if (newLamps <= 0) {
                    // P-27: Lamps at zero -> connectors return, words stay, lamps restore to gate max
                    _uiState.update { st ->
                        st.copy(
                            gateCompose = st.gateCompose.copy(
                                chosenConnectors = emptyMap(),
                                activeSlotIndex = 1,
                                lampsRemaining = st.gateCompose.maxLamps,
                                wrongReadingActive = false,
                                wrongReadingSentence = "",
                                wrongConnectorFlashSlot = null,
                                statusMessage = ArabicContentPack.text("gate.reset")
                            )
                        )
                    }
                } else {
                    _uiState.update { st ->
                        st.copy(
                            gateCompose = st.gateCompose.copy(
                                wrongReadingActive = false,
                                wrongReadingSentence = "",
                                wrongConnectorFlashSlot = null,
                                statusMessage = ArabicContentPack.text("gate.lamp.out")
                            )
                        )
                    }
                    maybeTriggerQueen(QueenTriggerType.GATE_LAMP_OUT, QueenPhase.GATE)
                }
            }
        }
    }

    private fun buildRenderedGateSentence(segments: List<String>, chosen: Map<Int, String>): String {
        val sb = StringBuilder()
        segments.forEachIndexed { idx, seg ->
            sb.append(seg)
            val slotNumber = idx + 1
            if (idx < segments.lastIndex) {
                sb.append(chosen[slotNumber] ?: " [ ... ] ")
            }
        }
        return sb.toString().trim()
    }

    private fun completeGateOpen(gateId: Int) {
        audioEngine.playGateOpen()
        val gate = ArabicContentPack.gateById(gateId)
        val cur = _uiState.value.save
        val newGatesOpen = (cur.gatesOpen + gateId).distinct().sorted()
        val newSeals = if (cur.seals.any { it.gateId == gateId }) {
            cur.seals
        } else {
            cur.seals + SavedSeal(gateId, gate.sealGlyph, gate.sealLetter)
        }
        val nextGate = (gateId + 1).coerceAtMost(10)
        val updated = cur.copy(
            gatesOpen = newGatesOpen,
            seals = newSeals,
            currentGate = nextGate,
            stats = cur.stats.copy(totalScore = cur.stats.totalScore + ScoringEngine.GATE_OPEN_POINTS)
        )
        persistSave(updated)
        _uiState.update {
            it.copy(
                save = updated,
                lastOpenedGateId = gateId,
                replayGateMode = false,
                screen = AppScreen.GATE_OPEN
            )
        }
    }

    fun finishGateOpenTransition() {
        val st = _uiState.value
        if (st.save.gatesOpen.size >= 10 && !st.replayGateMode && !st.save.strandsMatched) {
            enterNameDoor()
        } else {
            _uiState.update { it.copy(screen = AppScreen.MAP, replayGateMode = false) }
        }
    }

    // ---- S-14 Name Door ----

    fun enterNameDoor() {
        stopActiveJobs()
        queenEngine.onEnterPhase(System.currentTimeMillis())
        val seals = _uiState.value.save.seals.map { it.gateId }.ifEmpty { (1..10).toList() }
        _uiState.update {
            it.copy(
                screen = AppScreen.NAME_DOOR,
                queen = QueenHintRequest(),
                nameDoor = NameDoorUiState(
                    placedSlots = emptyMap(),
                    scatteredSealOrder = seals.shuffled()
                )
            )
        }
    }

    fun placeSealInNameDoorSlot(sealGateId: Int, targetSlot: Int) {
        val nd = _uiState.value.nameDoor
        if (targetSlot in nd.placedSlots) return
        if (nd.placedSlots.containsValue(sealGateId)) return

        val sealLetter = ArabicContentPack.gateById(sealGateId).sealLetter
        val expectedLetterForSlot = ArabicContentPack.pharaohNameLetters[(targetSlot - 1) % 5]
        // P-34 / AC-S14-3: Seals 1..5 equal 6..10 glyph-for-glyph; slot 1..5 / 6..10 accept matching glyph!
        val isMatch = sealLetter == expectedLetterForSlot

        if (isMatch) {
            audioEngine.playGemLock(nd.placedSlots.size + 1)
            val newPlaced = nd.placedSlots + (targetSlot to sealGateId)
            val allMatched = newPlaced.size >= 10
            val cur = _uiState.value.save
            var updatedSave = cur
            var earnedBonus = 0
            if (allMatched) {
                audioEngine.playGateOpen()
                val basePoints = if (cur.doorHintUsed) {
                    ScoringEngine.NAME_DOOR_POINTS - ScoringEngine.NAME_DOOR_HINT_PENALTY
                } else {
                    ScoringEngine.NAME_DOOR_POINTS
                }
                earnedBonus = basePoints
                updatedSave = cur.copy(
                    strandsMatched = true,
                    stats = cur.stats.copy(totalScore = cur.stats.totalScore + basePoints)
                )
                persistSave(updatedSave)
            }
            _uiState.update {
                it.copy(
                    save = updatedSave,
                    nameDoor = nd.copy(
                        placedSlots = newPlaced,
                        scoreBonusEarned = earnedBonus,
                        statusMessage = if (allMatched) ArabicContentPack.text("name.strands") else "",
                        queenHintSlot = null
                    )
                )
            }
        } else {
            // P-36: Wrong seal -> -25, seal returns, no timer
            audioEngine.playWrongMove()
            queenEngine.recordFailedActionForDeclinedTriggers()
            val cur = _uiState.value.save
            val newWrong = nd.wrongCount + 1
            val updated = cur.copy(
                stats = cur.stats.copy(
                    totalScore = (cur.stats.totalScore - ScoringEngine.WRONG_SEAL_PENALTY).coerceAtLeast(0)
                )
            )
            persistSave(updated)
            _uiState.update {
                it.copy(
                    save = updated,
                    nameDoor = nd.copy(
                        wrongCount = newWrong,
                        statusMessage = ArabicContentPack.text("name.wrong")
                    )
                )
            }
            if (newWrong >= 2) {
                maybeTriggerQueen(QueenTriggerType.NAME_DOOR_WRONG, QueenPhase.NAME_DOOR)
            }
        }
    }

    // ---- S-15 Ring & 3-Shot Ending ----

    fun enterShenRing() {
        stopActiveJobs()
        queenEngine.onEnterPhase(System.currentTimeMillis())
        val save = _uiState.value.save
        val locked = save.ringLockedLetters.toSet()
        val firstOpen = (0..4).firstOrNull { it !in locked } ?: 0
        _uiState.update {
            it.copy(
                screen = AppScreen.RING_AND_ENDING,
                queen = QueenHintRequest(),
                ring = RingUiState(
                    lockedSlots = locked,
                    activeSlot = firstOpen,
                    lightsRemaining = 5,
                    isClosed = save.ringClosed,
                    endingShotIndex = if (save.ringClosed) 0 else -1
                )
            )
        }
    }

    fun replayEndingFromMap() {
        _uiState.update {
            it.copy(
                screen = AppScreen.RING_AND_ENDING,
                ring = RingUiState(
                    lockedSlots = setOf(0, 1, 2, 3, 4),
                    activeSlot = 4,
                    lightsRemaining = 5,
                    isClosed = true,
                    endingShotIndex = 0
                )
            )
        }
    }

    fun pickRingLetter(letter: String) {
        val ring = _uiState.value.ring
        if (ring.isClosed || ring.isClosingAnimation) return
        val slot = ring.activeSlot
        val expected = ArabicContentPack.pharaohNameLetters[slot]

        if (letter == expected) {
            val newLocked = ring.lockedSlots + slot
            audioEngine.playRingLight(slot)
            val cur = _uiState.value.save
            val updatedSave = cur.copy(ringLockedLetters = newLocked.sorted())
            persistSave(updatedSave)

            if (newLocked.size >= 5) {
                // P-40: Ring closes! +500, no fail afterwards, 3-shot ending plays
                audioEngine.playRingClosed()
                val ringBonus = if (updatedSave.ringHintUsed) {
                    ScoringEngine.RING_CLOSE_POINTS - ScoringEngine.RING_HINT_PENALTY
                } else {
                    ScoringEngine.RING_CLOSE_POINTS
                }
                val finalSave = updatedSave.copy(
                    ringClosed = true,
                    stats = updatedSave.stats.copy(totalScore = updatedSave.stats.totalScore + ringBonus)
                )
                persistSave(finalSave)

                _uiState.update {
                    it.copy(
                        save = finalSave,
                        ring = ring.copy(
                            lockedSlots = newLocked,
                            isClosingAnimation = true,
                            statusMessage = ArabicContentPack.text("ring.close"),
                            queenHintLetter = null
                        )
                    )
                }
                viewModelScope.launch {
                    delay(1200)
                    _uiState.update { curSt ->
                        curSt.copy(
                            ring = curSt.ring.copy(
                                isClosingAnimation = false,
                                isClosed = true,
                                endingShotIndex = 0
                            )
                        )
                    }
                }
            } else {
                val nextSlot = (0..4).first { it !in newLocked }
                _uiState.update {
                    it.copy(
                        save = updatedSave,
                        ring = ring.copy(
                            lockedSlots = newLocked,
                            activeSlot = nextSlot,
                            statusMessage = "",
                            queenHintLetter = null
                        )
                    )
                }
            }
        } else {
            // P-39: Wrong letter puts one light out; if all 5 lights out, restart keeping locked letters!
            audioEngine.playLampOut()
            queenEngine.recordFailedActionForDeclinedTriggers()
            val newLights = ring.lightsRemaining - 1
            if (newLights <= 0) {
                _uiState.update {
                    it.copy(
                        ring = ring.copy(
                            lightsRemaining = 5,
                            statusMessage = ArabicContentPack.text("ring.restart")
                        )
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        ring = ring.copy(
                            lightsRemaining = newLights,
                            statusMessage = ArabicContentPack.text("ring.light.out")
                        )
                    )
                }
                maybeTriggerQueen(QueenTriggerType.RING_LIGHT_OUT, QueenPhase.RING)
            }
        }
    }

    fun advanceEndingShot() {
        val ring = _uiState.value.ring
        if (ring.endingShotIndex < 2) {
            _uiState.update { it.copy(ring = ring.copy(endingShotIndex = ring.endingShotIndex + 1)) }
        } else {
            navigateToMap()
        }
    }

    // ---- O-01 Mother Queen ----

    fun requestManualQueenHint() {
        val st = _uiState.value
        val phase = when (st.screen) {
            AppScreen.PLACE -> QueenPhase.PLACE
            AppScreen.LETTERS -> QueenPhase.LETTERS
            AppScreen.WORD -> QueenPhase.WORD
            AppScreen.GATE_COMPOSE -> QueenPhase.GATE
            AppScreen.NAME_DOOR -> QueenPhase.NAME_DOOR
            AppScreen.RING_AND_ENDING -> QueenPhase.RING
            else -> return
        }
        val trigger = when (phase) {
            QueenPhase.PLACE -> QueenTriggerType.PLACE_WRONG
            QueenPhase.LETTERS -> QueenTriggerType.LETTERS_WRONG
            QueenPhase.WORD -> QueenTriggerType.WORD_WRONG
            QueenPhase.GATE -> QueenTriggerType.GATE_LAMP_OUT
            QueenPhase.NAME_DOOR -> QueenTriggerType.NAME_DOOR_WRONG
            QueenPhase.RING -> QueenTriggerType.RING_LIGHT_OUT
        }
        val gateId = st.levelRun?.level?.gateId ?: st.gateCompose.gateId
        val gateHintsUsed = st.save.gateHintsUsedByGate[gateId] ?: 0
        val levelHintsUsed = st.levelRun?.hintsUsedInLevel ?: 0
        val tier1Used = st.levelRun?.tier1UsedInLevel ?: false

        // Check budget strictly (H-07 / H-09)
        val hasBudget = when (phase) {
            QueenPhase.PLACE, QueenPhase.LETTERS, QueenPhase.WORD ->
                levelHintsUsed < MotherQueenEngine.MAX_HINTS_PER_LEVEL && gateHintsUsed < MotherQueenEngine.MAX_HINTS_PER_GATE
            QueenPhase.GATE -> gateHintsUsed < MotherQueenEngine.MAX_HINTS_PER_GATE
            QueenPhase.NAME_DOOR -> !st.save.doorHintUsed
            QueenPhase.RING -> !st.save.ringHintUsed
        }
        if (!st.save.flags.queenIntroSeen || hasBudget) {
            presentQueenOffer(trigger, phase)
        }
    }

    private fun maybeTriggerQueen(trigger: QueenTriggerType, phase: QueenPhase) {
        val st = _uiState.value
        val gateId = st.levelRun?.level?.gateId ?: st.gateCompose.gateId
        val can = queenEngine.canTrigger(
            trigger = trigger,
            phase = phase,
            nowMs = System.currentTimeMillis(),
            queenIntroSeen = st.save.flags.queenIntroSeen,
            levelHintsUsed = st.levelRun?.hintsUsedInLevel ?: 0,
            gateHintsUsed = st.save.gateHintsUsedByGate[gateId] ?: 0,
            doorHintUsed = st.save.doorHintUsed,
            ringHintUsed = st.save.ringHintUsed,
            isOverlayOrPauseOpen = st.queen.overlayState != QueenOverlayState.HIDDEN || st.bookVisible || st.letterMapReadOnlyVisible
        )
        if (can) {
            presentQueenOffer(trigger, phase)
        }
    }

    private fun presentQueenOffer(trigger: QueenTriggerType, phase: QueenPhase) {
        val st = _uiState.value
        val gateId = st.levelRun?.level?.gateId ?: st.gateCompose.gateId
        val offer = queenEngine.buildOffer(
            trigger = trigger,
            phase = phase,
            nowMs = System.currentTimeMillis(),
            queenIntroSeen = st.save.flags.queenIntroSeen,
            levelHintsUsed = st.levelRun?.hintsUsedInLevel ?: 0,
            gateHintsUsed = st.save.gateHintsUsedByGate[gateId] ?: 0,
            tier1UsedInLevel = st.levelRun?.tier1UsedInLevel ?: false,
            wrongConnectorSlotNumber = st.gateCompose.activeSlotIndex.takeIf { it > 0 }
        )
        audioEngine.playQueenAppear()
        _uiState.update { it.copy(queen = offer, hudQueenLog = offer.speechText) }
    }

    fun acceptQueenHint() {
        val st = _uiState.value
        val q = st.queen
        if (q.overlayState != QueenOverlayState.ASKING) return

        var updatedSave = st.save
        val gateId = st.levelRun?.level?.gateId ?: st.gateCompose.gateId
        if (q.isFreeIntro) {
            // H-10: Free first intro costs nothing and spends no budget
            updatedSave = updatedSave.copy(flags = updatedSave.flags.copy(queenIntroSeen = true))
        } else {
            updatedSave = updatedSave.copy(
                stats = updatedSave.stats.copy(hintsUsed = updatedSave.stats.hintsUsed + 1)
            )
            when (q.phase) {
                QueenPhase.PLACE, QueenPhase.LETTERS, QueenPhase.WORD -> {
                    val prevGateHints = updatedSave.gateHintsUsedByGate[gateId] ?: 0
                    updatedSave = updatedSave.copy(
                        gateHintsUsedByGate = updatedSave.gateHintsUsedByGate + (gateId to prevGateHints + 1)
                    )
                }
                QueenPhase.GATE -> {
                    val prevGateHints = updatedSave.gateHintsUsedByGate[gateId] ?: 0
                    // Gate hint drops max lamps from 3 to 2 for rest of gate
                    updatedSave = updatedSave.copy(
                        gateHintsUsedByGate = updatedSave.gateHintsUsedByGate + (gateId to prevGateHints + 1),
                        gateMaxLampsByGate = updatedSave.gateMaxLampsByGate + (gateId to 2)
                    )
                    _uiState.update { cur ->
                        cur.copy(
                            gateCompose = cur.gateCompose.copy(
                                maxLamps = 2,
                                lampsRemaining = cur.gateCompose.lampsRemaining.coerceAtMost(2)
                            )
                        )
                    }
                }
                QueenPhase.NAME_DOOR -> {
                    updatedSave = updatedSave.copy(doorHintUsed = true)
                }
                QueenPhase.RING -> {
                    updatedSave = updatedSave.copy(ringHintUsed = true)
                }
            }
        }
        persistSave(updatedSave)

        // Apply hint reveal to active phase (§11.2) without placing tiles for the player!
        var updatedRun = st.levelRun
        var updatedGate = _uiState.value.gateCompose
        var updatedDoor = st.nameDoor
        var updatedRing = st.ring
        var revealNote = q.speechText

        if (!q.isFreeIntro) {
            when (q.phase) {
                QueenPhase.PLACE -> {
                    val r = updatedRun
                    if (r != null) {
                        val unplaced = r.circles.firstOrNull { c ->
                            r.trayTiles.none { it.targetIndex == c.index && it.isPlaced }
                        }
                        updatedRun = r.copy(
                            hintsUsedInLevel = r.hintsUsedInLevel + 1,
                            tier1UsedInLevel = true,
                            tier2UsedInLevel = r.tier2UsedInLevel || (q.tier == 2),
                            queenRevealCell = unplaced?.gridCell,
                            queenRevealCircle = if (q.tier == 2) unplaced else null
                        )
                    }
                }
                QueenPhase.LETTERS -> {
                    val r = updatedRun
                    if (r != null) {
                        val nextLetter = r.circles.getOrNull(r.unlockedLettersCount)?.letter
                        updatedRun = r.copy(
                            hintsUsedInLevel = r.hintsUsedInLevel + 1,
                            tier1UsedInLevel = true,
                            tier2UsedInLevel = r.tier2UsedInLevel || (q.tier == 2),
                            queenFlashLetter = if (q.tier == 1) nextLetter else null,
                            queenFlashAllRemainingLetters = (q.tier == 2)
                        )
                    }
                }
                QueenPhase.WORD -> {
                    val r = updatedRun
                    if (r != null) {
                        updatedRun = r.copy(
                            hintsUsedInLevel = r.hintsUsedInLevel + 1,
                            tier1UsedInLevel = true,
                            tier2UsedInLevel = r.tier2UsedInLevel || (q.tier == 2),
                            queenRevealFirstWordLetter = r.level.letters.firstOrNull(),
                            queenRevealFullWord = (q.tier == 2)
                        )
                    }
                }
                QueenPhase.GATE -> {
                    val slotIdx = updatedGate.activeSlotIndex.takeIf { it > 0 } ?: 1
                    updatedGate = updatedGate.copy(queenHighlightWrongSlot = slotIdx)
                    revealNote = "ركّزي على الوصل رقم $slotIdx"
                }
                QueenPhase.NAME_DOOR -> {
                    val emptySlot = (1..10).firstOrNull { it !in updatedDoor.placedSlots } ?: 1
                    updatedDoor = updatedDoor.copy(queenHintSlot = emptySlot)
                    revealNote = "الخانة رقم $emptySlot تنتظر ختمها"
                }
                QueenPhase.RING -> {
                    val expected = ArabicContentPack.pharaohNameLetters[updatedRing.activeSlot]
                    updatedRing = updatedRing.copy(queenHintLetter = expected)
                    revealNote = "حرف الخانة هو «$expected»"
                }
            }
        }

        _uiState.update {
            it.copy(
                save = updatedSave,
                levelRun = updatedRun,
                gateCompose = updatedGate,
                nameDoor = updatedDoor,
                ring = updatedRing,
                hudQueenLog = revealNote,
                queen = q.copy(
                    overlayState = QueenOverlayState.HELPING,
                    pose = QueenPose.POINT,
                    speechText = revealNote
                )
            )
        }

        viewModelScope.launch {
            delay(1600)
            dismissQueenOverlay()
            delay(1500)
            // Clear temporary visual flashes
            _uiState.update { cur ->
                cur.copy(
                    levelRun = cur.levelRun?.copy(
                        queenRevealCell = null,
                        queenRevealCircle = null,
                        queenFlashLetter = null,
                        queenFlashAllRemainingLetters = false,
                        queenRevealFirstWordLetter = null,
                        queenRevealFullWord = false
                    )
                )
            }
        }
    }

    fun declineQueenHint() {
        val q = _uiState.value.queen
        if (q.overlayState == QueenOverlayState.ASKING) {
            queenEngine.onDeclined(q.triggerType, System.currentTimeMillis())
        }
        dismissQueenOverlay()
    }

    private fun dismissQueenOverlay() {
        val cur = _uiState.value.queen
        if (cur.overlayState == QueenOverlayState.HIDDEN) return
        _uiState.update {
            it.copy(
                queen = cur.copy(
                    overlayState = QueenOverlayState.LEAVING,
                    pose = QueenPose.LEAVE,
                    speechText = ArabicContentPack.text("queen.leave")
                )
            )
        }
        viewModelScope.launch {
            delay(180)
            _uiState.update { it.copy(queen = QueenHintRequest(overlayState = QueenOverlayState.HIDDEN)) }
        }
    }

    // ---- Lifecycle & 60s Background Resume (D-03) ----

    fun onAppBackgrounded() {
        isPaused = true
        val st = _uiState.value
        val run = st.levelRun
        if (run != null && st.screen in setOf(AppScreen.PLACE, AppScreen.LETTERS, AppScreen.WORD)) {
            val suspended = SuspendedAttempt(
                levelId = run.level.id,
                phaseName = st.screen.name,
                pausedAtEpochMs = System.currentTimeMillis(),
                remainingSeconds = run.remainingSeconds,
                mistakes = run.mistakes,
                score = run.currentScore,
                streak = run.streak,
                usedPeek = run.usedPeek,
                tier1HintUsed = run.tier1UsedInLevel,
                tier2HintUsed = run.tier2UsedInLevel,
                circleGridPositions = run.circles.map { it.gridCell },
                circleColorIds = run.circles.map { it.palette.colorId.id },
                placedIndices = run.trayTiles.mapNotNull { t -> if (t.isPlaced) t.targetIndex else null },
                unlockedLettersCount = run.unlockedLettersCount,
                assembledLetters = run.pickedWordIndices.map { run.scrambledLetters[it] }
            )
            val updated = st.save.copy(suspendedAttempt = suspended)
            persistSave(updated)
            _uiState.update { it.copy(save = updated) }
        }
    }

    fun onAppForegrounded() {
        isPaused = false
    }

    private fun resumeSuspendedAttempt(sa: SuspendedAttempt) {
        val level = ArabicContentPack.levelById(sa.levelId)
        val paletteMap = ArabicContentPack.colours.associateBy { it.colorId.id }
        val circles = level.letters.mapIndexed { idx, letter ->
            val cell = sa.circleGridPositions.getOrElse(idx) { idx }
            val pal = paletteMap[sa.circleColorIds.getOrNull(idx)] ?: ArabicContentPack.colours.first()
            CircleTarget(idx, letter, cell, pal)
        }
        val placedSet = sa.placedIndices.toSet()
        val usedColorIds = circles.map { it.palette.colorId }.toSet()
        val decoyPalettes = ArabicContentPack.colours.filter { it.colorId !in usedColorIds }
            .ifEmpty { ArabicContentPack.colours }
        val decoyLetters = ArabicContentPack.alphabet.filter { it !in level.letters }
        val tiles = (circles.map { c ->
            TrayTile("real_${c.index}_${c.letter}", c.index, c.letter, c.palette, isPlaced = c.index in placedSet)
        } + List(level.decoys) { d ->
            TrayTile("decoy_$d", null, decoyLetters.getOrElse(d) { "ا" }, decoyPalettes[d % decoyPalettes.size])
        }).shuffled()

        val targetScreen = runCatching { AppScreen.valueOf(sa.phaseName) }.getOrDefault(AppScreen.PLACE)
        val run = LevelRunState(
            level = level,
            circles = circles,
            trayTiles = tiles,
            totalPhaseSeconds = if (targetScreen == AppScreen.LETTERS) level.letterSeconds else level.placeSeconds,
            remainingSeconds = sa.remainingSeconds,
            mistakes = sa.mistakes,
            streak = sa.streak,
            currentScore = sa.score,
            usedPeek = sa.usedPeek,
            tier1UsedInLevel = sa.tier1HintUsed,
            tier2UsedInLevel = sa.tier2HintUsed,
            unlockedLettersCount = sa.unlockedLettersCount,
            scrambledLetters = level.letters.shuffled()
        )
        val clearedSave = _uiState.value.save.copy(suspendedAttempt = null)
        persistSave(clearedSave)
        _uiState.update { it.copy(save = clearedSave, screen = targetScreen, levelRun = run) }
        startActivePhaseTimer()
    }

    private fun persistSave(save: SaveState) {
        viewModelScope.launch {
            saveRepo.writeSave(save, _uiState.value.isReadOnlyTour)
        }
    }

    private fun stopActiveJobs() {
        studyJob?.cancel()
        timerJob?.cancel()
        peekJob?.cancel()
    }

    override fun onCleared() {
        stopActiveJobs()
        audioEngine.shutdown()
        super.onCleared()
    }
}
