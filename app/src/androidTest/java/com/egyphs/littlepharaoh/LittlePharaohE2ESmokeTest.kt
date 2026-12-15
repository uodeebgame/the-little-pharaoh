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
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.ui.state.AppScreen
import com.egyphs.littlepharaoh.ui.state.PharaohViewModel
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented E2E test for the real app installed on an emulator/device.
 *
 * Precondition: app data is cleared so `storySeen == false`:
 *   adb shell pm clear com.egyphs.littlepharaoh
 */
@OptIn(ExperimentalTestApi::class)
class LittlePharaohE2ESmokeTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldStart_completesGate1Loop() {
        val rule = composeTestRule

        // Splash auto-advances after 1.2s; on a fresh save it goes straight to
        // Story (Title screen removed — map is home, decision D3).
        rule.waitUntilAtLeastOneExists(hasTestTag("story_screen"), 10_000)
        rule.onNodeWithTag("story_screen").assertIsDisplayed()
        rule.onNodeWithTag("story_skip_button").assertIsDisplayed().performClick()

        rule.waitUntilAtLeastOneExists(hasTestTag("route_map_screen"), 10_000)
        rule.onNodeWithTag("route_map_screen").assertIsDisplayed()

        // S-04 scenic canvas: Gate 1 station sits at the route foot; scroll it into view.
        rule.onNodeWithTag("map_gate_card_1").performScrollTo().assertIsDisplayed().performClick()

        val viewModel = ViewModelProvider(rule.activity)[PharaohViewModel::class.java]
        val gate1Words = ArabicContentPack.gateById(1).words

        repeat(gate1Words.size) { levelIndex ->
            waitForScreen(rule, viewModel, AppScreen.LEVEL_INTRO)
            rule.onNodeWithTag("level_intro_screen").assertIsDisplayed()
            rule.onNodeWithTag("level_intro_start_button").assertIsDisplayed().performClick()

            waitForScreen(rule, viewModel, AppScreen.STUDY)
            rule.onNodeWithTag("study_screen").assertIsDisplayed()

            waitForScreen(rule, viewModel, AppScreen.PLACE, timeoutMillis = 20_000)
            rule.waitUntilAtLeastOneExists(hasTestTag("place_screen"), 10_000)
            rule.onNodeWithTag("place_screen").assertIsDisplayed()
            rule.waitUntil(5_000) { viewModel.uiState.value.levelRun?.veilDropping == false }
            completePlacePhase(rule, viewModel)

            waitForScreen(rule, viewModel, AppScreen.LETTERS, timeoutMillis = 10_000)
            rule.waitUntilAtLeastOneExists(hasTestTag("letter_map_playable"), 10_000)
            rule.onNodeWithTag("letter_map_playable").assertIsDisplayed()
            completeLettersPhase(rule, viewModel)

            waitForScreen(rule, viewModel, AppScreen.WORD, timeoutMillis = 10_000)
            rule.waitUntilAtLeastOneExists(hasTestTag("word_order_screen"), 10_000)
            rule.onNodeWithTag("word_order_screen").assertIsDisplayed()
            completeWordPhase(rule, viewModel)

            val expectedNext = if (levelIndex == gate1Words.lastIndex) {
                AppScreen.GATE_COMPOSE
            } else {
                AppScreen.LEVEL_INTRO
            }
            waitForScreen(rule, viewModel, expectedNext, timeoutMillis = 10_000)
        }

        rule.waitUntilAtLeastOneExists(hasTestTag("gate_compose_screen"), 10_000)
        rule.onNodeWithTag("gate_compose_screen").assertIsDisplayed()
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
        rule.onNodeWithTag("gate_open_screen").assertIsDisplayed()
        // The root is clickable and merges descendants; the badge tag exists only in the unmerged tree.
        rule.onNodeWithTag("gate_open_seal_badge", useUnmergedTree = true).assertIsDisplayed()
        rule.onNodeWithTag("gate_open_continue_button").performScrollTo().performClick()

        waitForScreen(rule, viewModel, AppScreen.MAP, timeoutMillis = 10_000)
        rule.onNodeWithTag("route_map_screen").assertIsDisplayed()
        check(1 in viewModel.uiState.value.save.gatesOpen) {
            "Gate 1 was not recorded as open; save=${viewModel.uiState.value.save.gatesOpen}"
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

    private fun dismissQueenIfVisible(rule: ComposeTestRule) {
        if (rule.onAllNodesWithTag("mother_queen_overlay").fetchSemanticsNodes().isNotEmpty()) {
            rule.onNodeWithTag("queen_decline_button").performClick()
            rule.waitForIdle()
        }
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
