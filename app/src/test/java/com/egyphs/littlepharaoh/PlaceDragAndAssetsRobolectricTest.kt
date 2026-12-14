package com.egyphs.littlepharaoh

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.ui.screens.PlaceScreen
import com.egyphs.littlepharaoh.ui.state.CircleTarget
import com.egyphs.littlepharaoh.ui.state.LevelRunState
import com.egyphs.littlepharaoh.ui.state.TrayTile
import com.egyphs.littlepharaoh.ui.theme.LittlePharaohTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlaceDragAndAssetsRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `horizontal drag in RTL moves floating gem right on positive dx and left on negative dx`() {
        val level = ArabicContentPack.levelById(1)
        val palettes = ArabicContentPack.colours
        val circles = level.letters.mapIndexed { idx, letter ->
            CircleTarget(index = idx, letter = letter, gridCell = idx, palette = palettes[idx])
        }
        val tile = TrayTile(
            tileId = "test_tile_0",
            targetIndex = 0,
            letter = level.letters.first(),
            palette = palettes.first()
        )
        val run = LevelRunState(
            level = level,
            circles = circles,
            trayTiles = listOf(tile),
            totalPhaseSeconds = level.placeSeconds,
            remainingSeconds = level.placeSeconds
        )

        composeRule.setContent {
            LittlePharaohTheme {
                PlaceScreen(
                    run = run,
                    reduceMotion = true,
                    onPlaceTile = { _, _ -> },
                    onDragStart = {},
                    onDragEnd = {},
                    onPeek = {},
                    onRequestQueenHint = {},
                    onBackToMap = {}
                )
            }
        }

        composeRule.waitForIdle()
        val tileNode = composeRule.onNodeWithTag("tray_tile_test_tile_0")
        tileNode.assertIsDisplayed()

        // Start drag and move slightly upward first to register drag start
        tileNode.performTouchInput {
            down(center)
            moveBy(Offset(0f, -40f))
        }
        composeRule.waitForIdle()

        val floatingNode = composeRule.onNodeWithTag("floating_drag_gem")
        floatingNode.assertIsDisplayed()
        val initialBounds = floatingNode.getUnclippedBoundsInRoot()

        // Move finger RIGHT (+80px): floating gem MUST move physically RIGHT (left increases)
        tileNode.performTouchInput {
            moveBy(Offset(80f, 0f))
        }
        composeRule.waitForIdle()
        val afterRightBounds = floatingNode.getUnclippedBoundsInRoot()
        assertTrue(
            "Expected floating gem to move right (+x): initial=${initialBounds.left}, afterRight=${afterRightBounds.left}",
            afterRightBounds.left > initialBounds.left + 10.dp
        )

        // Move finger LEFT (-140px): floating gem MUST move physically LEFT (left decreases)
        tileNode.performTouchInput {
            moveBy(Offset(-140f, 0f))
        }
        composeRule.waitForIdle()
        val afterLeftBounds = floatingNode.getUnclippedBoundsInRoot()
        assertTrue(
            "Expected floating gem to move left (-x): afterRight=${afterRightBounds.left}, afterLeft=${afterLeftBounds.left}",
            afterLeftBounds.left < afterRightBounds.left - 15.dp
        )

        tileNode.performTouchInput { up() }
    }
}
