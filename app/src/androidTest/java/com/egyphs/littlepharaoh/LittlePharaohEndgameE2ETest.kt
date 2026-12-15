package com.egyphs.littlepharaoh

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.ui.state.AppScreen
import com.egyphs.littlepharaoh.ui.state.PharaohViewModel
import org.junit.Rule
import org.junit.Test

/**
 * Instrumented E2E for the endgame screens.
 *
 * Setup uses the app's public ViewModel entry point to skip the 50-level prerequisite;
 * every endgame interaction below is a real UI click.
 */
@OptIn(ExperimentalTestApi::class)
class LittlePharaohEndgameE2ETest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun nameDoor_ring_threeShotEnding_reachMap() {
        val rule = composeTestRule

        // Title screen removed (D3): splash goes to Story/Map; enterNameDoor()
        // sets NAME_DOOR from any screen, so only idle-sync is needed here.
        rule.waitForIdle()
        val viewModel = ViewModelProvider(rule.activity)[PharaohViewModel::class.java]

        rule.activity.runOnUiThread { viewModel.enterNameDoor() }

        waitForScreen(rule, viewModel, AppScreen.NAME_DOOR)
        rule.waitUntilAtLeastOneExists(hasTestTag("name_door_screen"), 10_000)
        rule.onNodeWithTag("name_door_screen").assertIsDisplayed()
        completeNameDoor(rule, viewModel)

        rule.waitUntilAtLeastOneExists(hasTestTag("name_door_to_ring_button"), 5_000)
        rule.onNodeWithTag("name_door_to_ring_button").performScrollTo().performClick()

        waitForScreen(rule, viewModel, AppScreen.RING_AND_ENDING)
        rule.waitUntilAtLeastOneExists(hasTestTag("shen_ring_screen"), 10_000)
        rule.onNodeWithTag("shen_ring_screen").assertIsDisplayed()
        completeRing(rule, viewModel)

        rule.waitUntil(5_000) {
            val ring = viewModel.uiState.value.ring
            ring.isClosed && !ring.isClosingAnimation && ring.endingShotIndex == 0
        }
        rule.waitUntilAtLeastOneExists(hasTestTag("ending_screen"), 10_000)

        for (expectedShot in 0..2) {
            val ring = viewModel.uiState.value.ring
            check(ring.endingShotIndex == expectedShot) {
                "Expected ending shot $expectedShot but state was ${ring.endingShotIndex}"
            }
            rule.onNodeWithTag("ending_screen").assertIsDisplayed()
            // Ending screen is a fixed Box with no scroll semantics.
            rule.onNodeWithTag("ending_next_button").performClick()
            if (expectedShot < 2) {
                rule.waitUntil(5_000) {
                    viewModel.uiState.value.ring.endingShotIndex == expectedShot + 1
                }
            }
        }

        waitForScreen(rule, viewModel, AppScreen.MAP, timeoutMillis = 10_000)
        rule.onNodeWithTag("route_map_screen").assertIsDisplayed()
        check(viewModel.uiState.value.save.strandsMatched) {
            "Name Door strands were not marked matched"
        }
        check(viewModel.uiState.value.save.ringClosed) {
            "Shen Ring was not marked closed"
        }
    }

    private fun completeNameDoor(rule: ComposeTestRule, viewModel: PharaohViewModel) {
        val usedSeals = mutableSetOf<Int>()
        (1..10).forEach { slot ->
            val expectedLetter = ArabicContentPack.pharaohNameLetters[(slot - 1) % 5]
            val state = viewModel.uiState.value.nameDoor
            val availableSeals = state.scatteredSealOrder
                .ifEmpty { (1..10).toList() }
                .filterNot { it in usedSeals || it in state.placedSlots.values }
            val gateId = availableSeals.first { gid ->
                ArabicContentPack.gateById(gid).sealLetter == expectedLetter
            }
            usedSeals += gateId

            rule.onNodeWithTag("door_seal_$gateId").performScrollTo().performClick()
            rule.onNodeWithTag("door_slot_$slot").performScrollTo().performClick()
            rule.waitForIdle()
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

    private fun waitForScreen(
        rule: ComposeTestRule,
        viewModel: PharaohViewModel,
        screen: AppScreen,
        timeoutMillis: Long = 15_000
    ) {
        rule.waitUntil(timeoutMillis) { viewModel.uiState.value.screen == screen }
    }
}
