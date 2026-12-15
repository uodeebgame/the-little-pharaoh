package com.egyphs.littlepharaoh

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.ui.state.AppScreen
import com.egyphs.littlepharaoh.ui.state.PharaohViewModel
import org.junit.Assume
import org.junit.Rule
import org.junit.Test

/**
 * Synchronized screen-capture harness for Stitch S-01..S-18 evidence.
 *
 * This test is skipped unless the instrumentation runner argument
 * `captureScreens=true` is supplied. When enabled, it writes a `<screen>.ready`
 * marker and waits for a host-created `<screen>.go` marker at each screen. The
 * host captures `adb screencap` while the test is paused.
 */
@OptIn(ExperimentalTestApi::class)
class LittlePharaohScreenshotCaptureTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    // Canonical app-specific external dir; raw /sdcard/... mkdirs is denied on targetSdk 36.
    private val syncDir: java.io.File by lazy {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
            .getExternalFilesDir(null) ?: error("getExternalFilesDir(null) returned null")
        java.io.File(base, "e2e_sync")
    }

    @Test
    fun captureAllStitchScreens() {
        Assume.assumeTrue(
            "Screenshot capture is disabled",
            InstrumentationRegistry.getArguments().getString("captureScreens") == "true"
        )

        val rule = composeTestRule
        check(syncDir.exists() || syncDir.mkdirs()) { "Could not create screenshot sync directory" }
        val viewModel = ViewModelProvider(rule.activity)[PharaohViewModel::class.java]

        capture(rule, "S-01_Splash", waitIdle = false)
        // Title screen removed (decision D3): splash goes straight to Story on
        // a fresh save; S-02 is retired from the flow and no longer captured.
        rule.waitUntilAtLeastOneExists(hasTestTag("story_screen"), 10_000)
        capture(rule, "S-03_Story")

        rule.onNodeWithTag("story_skip_button").performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("route_map_screen"), 10_000)
        capture(rule, "S-04_RouteMap")

        // Map header is fixed (no scroll parent), so no performScrollTo here.
        // Book tablet sits at the route foot of the scenic canvas (S-04): scroll to it.
        rule.onNodeWithTag("map_book_button").performScrollTo().performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("book_overlay"), 10_000)
        capture(rule, "S-12_Book")
        rule.onNodeWithTag("book_close_button").performClick()

        rule.onNodeWithTag("map_settings_button").performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("settings_screen"), 10_000)
        capture(rule, "S-17_Settings")
        rule.onNodeWithTag("settings_back_button").performClick()
        rule.waitUntilAtLeastOneExists(hasTestTag("route_map_screen"), 10_000)

        // Endgame captures (S-13/S-14/S-15) run from this fresh-save state:
        // enterNameDoor() seeds all 10 seals only when no seals are earned yet
        // (PharaohViewModel.enterNameDoor). After Gate 1 alone just 1 seal would
        // exist and the Name Door could not be completed. Same public setup as
        // LittlePharaohEndgameE2ETest; all interactions below are real UI clicks.
        rule.activity.runOnUiThread { viewModel.enterNameDoor() }
        waitForScreen(rule, viewModel, AppScreen.NAME_DOOR)
        rule.waitUntilAtLeastOneExists(hasTestTag("name_door_screen"), 10_000)
        capture(rule, "S-13_NameDoor")
        completeNameDoor(rule, viewModel)

        rule.onNodeWithTag("name_door_to_ring_button").performScrollTo().performClick()
        waitForScreen(rule, viewModel, AppScreen.RING_AND_ENDING)
        rule.waitUntilAtLeastOneExists(hasTestTag("shen_ring_screen"), 10_000)
        capture(rule, "S-14_ShenRing")
        completeRing(rule, viewModel)

        rule.waitUntil(10_000) {
            val ring = viewModel.uiState.value.ring
            ring.isClosed && !ring.isClosingAnimation && ring.endingShotIndex == 0
        }
        rule.waitUntilAtLeastOneExists(hasTestTag("ending_screen"), 10_000)
        capture(rule, "S-15_Ending")

        repeat(3) { shot ->
            // Ending screen is a fixed Box with no scroll semantics.
            rule.onNodeWithTag("ending_next_button").performClick()
            if (shot < 2) {
                rule.waitUntil(5_000) {
                    viewModel.uiState.value.ring.endingShotIndex == shot + 1
                }
            }
        }
        waitForScreen(rule, viewModel, AppScreen.MAP, timeoutMillis = 10_000)
        rule.waitUntilAtLeastOneExists(hasTestTag("route_map_screen"), 10_000)

        // S-04 scenic canvas: Gate 1 station sits at the route foot; scroll it into view.
        rule.onNodeWithTag("map_gate_card_1").performScrollTo().assertIsDisplayed().performClick()

        val gate1Words = ArabicContentPack.gateById(1).words
        repeat(gate1Words.size) { levelIndex ->
            waitForScreen(rule, viewModel, AppScreen.LEVEL_INTRO)
            if (levelIndex == 0) capture(rule, "S-05_LevelIntro")
            rule.onNodeWithTag("level_intro_start_button").performClick()

            waitForScreen(rule, viewModel, AppScreen.STUDY)
            if (levelIndex == 0) capture(rule, "S-06_Study")

            waitForScreen(rule, viewModel, AppScreen.PLACE, timeoutMillis = 20_000)
            rule.waitUntilAtLeastOneExists(hasTestTag("place_screen"), 10_000)
            rule.waitUntil(5_000) { viewModel.uiState.value.levelRun?.veilDropping == false }
            if (levelIndex == 0) {
                capture(rule, "S-07_Place")

                rule.onNodeWithTag("place_queen_button").performScrollTo().performClick()
                rule.waitUntilAtLeastOneExists(hasTestTag("mother_queen_overlay"), 10_000)
                capture(rule, "S-18_MotherQueenOverlay")
                dismissQueenIfVisible(rule)

                failFirstPlaceAttempt(rule, viewModel)
                rule.waitUntilAtLeastOneExists(hasTestTag("fail_screen"), 10_000)
                capture(rule, "S-16_Fail")
                rule.onNodeWithTag("fail_retry_button").performScrollTo().performClick()
                waitForScreen(rule, viewModel, AppScreen.LEVEL_INTRO)
                rule.onNodeWithTag("level_intro_start_button").performClick()
                waitForScreen(rule, viewModel, AppScreen.PLACE, timeoutMillis = 20_000)
                rule.waitUntil(5_000) { viewModel.uiState.value.levelRun?.veilDropping == false }
            }
            completePlacePhase(rule, viewModel)

            waitForScreen(rule, viewModel, AppScreen.LETTERS, timeoutMillis = 10_000)
            rule.waitUntilAtLeastOneExists(hasTestTag("letter_map_playable"), 10_000)
            if (levelIndex == 0) capture(rule, "S-08_LetterMap")
            completeLettersPhase(rule, viewModel)

            waitForScreen(rule, viewModel, AppScreen.WORD, timeoutMillis = 10_000)
            rule.waitUntilAtLeastOneExists(hasTestTag("word_order_screen"), 10_000)
            if (levelIndex == 0) capture(rule, "S-09_WordOrder")
            completeWordPhase(rule, viewModel)

            val expectedNext = if (levelIndex == gate1Words.lastIndex) {
                AppScreen.GATE_COMPOSE
            } else {
                AppScreen.LEVEL_INTRO
            }
            waitForScreen(rule, viewModel, expectedNext, timeoutMillis = 10_000)
        }

        rule.waitUntilAtLeastOneExists(hasTestTag("gate_compose_screen"), 10_000)
        capture(rule, "S-10_GateCompose")
        rule.onNodeWithTag("gate_place_all_words_button").performScrollTo().performClick()

        val gate1 = ArabicContentPack.gateById(1)
        repeat(gate1.slots.size) {
            val activeSlot = viewModel.uiState.value.gateCompose.activeSlotIndex
            val slot = gate1.slots.first { it.index == activeSlot }
            val connector = slot.accepted.first()
            dismissQueenIfVisible(rule)
            rule.onNodeWithTag("connector_tile_$connector").performScrollTo().performClick()
            rule.waitForIdle()
        }

        waitForScreen(rule, viewModel, AppScreen.GATE_OPEN, timeoutMillis = 10_000)
        rule.waitUntilAtLeastOneExists(hasTestTag("gate_open_screen"), 10_000)
        capture(rule, "S-11_GateOpen")
        rule.onNodeWithTag("gate_open_continue_button").performScrollTo().performClick()
        waitForScreen(rule, viewModel, AppScreen.MAP, timeoutMillis = 10_000)
    }

    private fun capture(rule: ComposeTestRule, name: String, waitIdle: Boolean = true) {
        val ready = java.io.File(syncDir, "$name.ready")
        val go = java.io.File(syncDir, "$name.go")
        go.delete()
        ready.delete()
        if (waitIdle) rule.waitForIdle()
        ready.writeText(name)

        val deadline = System.currentTimeMillis() + 30_000
        while (!go.exists() && System.currentTimeMillis() < deadline) {
            Thread.sleep(100)
        }
        check(go.exists()) { "Timed out waiting for host capture release: $name" }
        ready.delete()
        go.delete()
    }

    private fun failFirstPlaceAttempt(rule: ComposeTestRule, viewModel: PharaohViewModel) {
        repeat(4) {
            dismissQueenIfVisible(rule)
            val run = viewModel.uiState.value.levelRun
                ?: error("PLACE screen had no levelRun state")
            val tile = run.trayTiles.first { !it.isPlaced }
            val wrongCell = run.circles.first { circle ->
                circle.palette.colorId != tile.palette.colorId ||
                    circle.palette.pattern != tile.palette.pattern
            }
            rule.onNodeWithTag("tray_tile_${tile.tileId}").performScrollTo().performClick()
            rule.onNodeWithTag("board_cell_${wrongCell.gridCell}").performScrollTo().performClick()
            rule.waitForIdle()
        }
    }

    private fun completePlacePhase(rule: ComposeTestRule, viewModel: PharaohViewModel) {
        while (viewModel.uiState.value.screen == AppScreen.PLACE) {
            val run = viewModel.uiState.value.levelRun
                ?: error("PLACE screen had no levelRun state")
            val remainingCircle = run.circles.firstOrNull { circle ->
                run.trayTiles.none { tile -> tile.targetIndex == circle.index && tile.isPlaced }
            } ?: break

            val tile = run.trayTiles.firstOrNull { candidate ->
                !candidate.isPlaced && candidate.targetIndex == remainingCircle.index
            } ?: error("No unplaced tile for circle ${remainingCircle.index}")

            dismissQueenIfVisible(rule)
            rule.onNodeWithTag("tray_tile_${tile.tileId}").performScrollTo().performClick()
            rule.onNodeWithTag("board_cell_${remainingCircle.gridCell}").performScrollTo().performClick()
            rule.waitForIdle()
        }
    }

    private fun completeLettersPhase(rule: ComposeTestRule, viewModel: PharaohViewModel) {
        while (viewModel.uiState.value.screen == AppScreen.LETTERS) {
            val run = viewModel.uiState.value.levelRun
                ?: error("LETTERS screen had no levelRun state")
            if (run.unlockedLettersCount >= run.circles.size) break
            val expectedLetter = run.circles[run.unlockedLettersCount].letter

            dismissQueenIfVisible(rule)
            rule.onNodeWithTag("glyph_map_cell_$expectedLetter").performScrollTo().performClick()
            rule.waitForIdle()
        }
    }

    private fun completeWordPhase(rule: ComposeTestRule, viewModel: PharaohViewModel) {
        val run = viewModel.uiState.value.levelRun
            ?: error("WORD screen had no levelRun state")
        val usedIndices = mutableSetOf<Int>()
        run.level.letters.forEach { expectedLetter ->
            val chipIndex = run.scrambledLetters.indices.first { idx ->
                idx !in usedIndices && run.scrambledLetters[idx] == expectedLetter
            }
            usedIndices += chipIndex

            dismissQueenIfVisible(rule)
            rule.onNodeWithTag("word_chip_$chipIndex").performScrollTo().performClick()
            rule.waitForIdle()
        }
    }

    private fun completeNameDoor(rule: ComposeTestRule, viewModel: PharaohViewModel) {
        (1..10).forEach { slot ->
            val expectedLetter = ArabicContentPack.pharaohNameLetters[(slot - 1) % 5]
            var placed = false
            var attempt = 0
            while (!placed && attempt < 3) {
                attempt++
                val state = viewModel.uiState.value.nameDoor
                if (state.placedSlots.containsKey(slot)) {
                    placed = true
                    break
                }
                // Availability derives from actual placed state only, never from
                // assumed clicks: a click blocked by an overlay must not starve
                // later slots of their seal.
                val availableSeals = state.scatteredSealOrder
                    .ifEmpty { (1..10).toList() }
                    .filterNot { it in state.placedSlots.values }
                val gateId = availableSeals.firstOrNull { gid ->
                    ArabicContentPack.gateById(gid).sealLetter == expectedLetter
                } ?: error(
                    "No available seal for letter '$expectedLetter' at slot $slot; " +
                        "placed=${state.placedSlots}, available=$availableSeals"
                )

                dismissQueenIfVisible(rule)
                rule.onNodeWithTag("door_seal_$gateId").performScrollTo().performClick()
                rule.onNodeWithTag("door_slot_$slot").performScrollTo().performClick()
                rule.waitForIdle()
                placed = viewModel.uiState.value.nameDoor.placedSlots.containsKey(slot)
            }
            check(placed) {
                "Seal for slot $slot (letter '$expectedLetter') not placed after 3 attempts; " +
                    "placed=${viewModel.uiState.value.nameDoor.placedSlots}"
            }
        }
    }

    private fun completeRing(rule: ComposeTestRule, viewModel: PharaohViewModel) {
        (0..4).forEach { slot ->
            val letter = ArabicContentPack.pharaohNameLetters[slot]
            check(viewModel.uiState.value.ring.activeSlot == slot) {
                "Expected ring active slot $slot but was ${viewModel.uiState.value.ring.activeSlot}"
            }
            rule.onNodeWithTag("ring_letter_btn_$letter").performScrollTo().performClick()
            rule.waitForIdle()
        }
    }

    private fun dismissQueenIfVisible(rule: ComposeTestRule) {
        if (rule.onAllNodesWithTag("mother_queen_overlay").fetchSemanticsNodes().isEmpty()) return
        // Accept/decline buttons exist only in the ASKING overlay state; other
        // states show the overlay without buttons (transient or auto-dismissing).
        // Poll until the decline button appears or the overlay clears.
        val deadline = System.currentTimeMillis() + 8_000
        while (System.currentTimeMillis() < deadline) {
            rule.waitForIdle()
            val declineExists = rule.onAllNodesWithTag("queen_decline_button")
                .fetchSemanticsNodes().isNotEmpty()
            if (declineExists) {
                rule.onNodeWithTag("queen_decline_button").performClick()
                rule.waitForIdle()
                return
            }
            val overlayExists = rule.onAllNodesWithTag("mother_queen_overlay")
                .fetchSemanticsNodes().isNotEmpty()
            if (!overlayExists) return
            Thread.sleep(150)
        }
        error("Queen overlay still visible without a decline button after 8s")
    }

    private fun waitForScreen(
        rule: ComposeTestRule,
        viewModel: PharaohViewModel,
        screen: AppScreen,
        timeoutMillis: Long = 15_000
    ) {
        rule.waitUntil(timeoutMillis) { viewModel.uiState.value.screen == screen }
    }
}
