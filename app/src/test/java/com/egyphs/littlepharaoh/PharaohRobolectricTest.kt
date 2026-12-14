package com.egyphs.littlepharaoh

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.egyphs.littlepharaoh.data.GameSettings
import com.egyphs.littlepharaoh.data.LoadSaveResult
import com.egyphs.littlepharaoh.data.SaveRepository
import com.egyphs.littlepharaoh.data.SaveState
import com.egyphs.littlepharaoh.data.SavedSeal
import com.egyphs.littlepharaoh.data.SavedWordRecord
import com.egyphs.littlepharaoh.data.SuspendedAttempt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PharaohRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches Arabic specification and splash launches`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("الفرعون الصغير", appName)

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("splash_screen").assertIsDisplayed()
    }

    @Test
    fun `D-03 to D-07 save migration, newer-schema read-only guard, 60s resume, and new game reset`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = SaveRepository(context)

        // Newer schema refused safely without crashing
        val newerJson = """{"schema": 99, "progress": {"gate": 5}}"""
        val newerResult = repo.parseAndMigrate(newerJson)
        assertTrue(newerResult is LoadSaveResult.NewerSchemaReadOnly)

        // Corrupt JSON recovers cleanly with flag
        val corruptResult = repo.parseAndMigrate("{invalid-json!!!")
        assertTrue(corruptResult is LoadSaveResult.Loaded && corruptResult.corruptRecovered)

        // 60s mid-attempt resume valid at +30s, expired at +90s
        val now = 1_000_000L
        val original = SaveState(
            currentGate = 2,
            currentLevel = 6,
            activeWords = listOf(1, 2, 3, 4),
            bestWords = mapOf(1 to SavedWordRecord(1, 1, "سيده", 3, 1820)),
            seals = listOf(SavedSeal(1, "𓋴", "س")),
            gatesOpen = listOf(1),
            settings = GameSettings(sound = false, music = true, reduceMotion = true),
            suspendedAttempt = SuspendedAttempt(
                levelId = 6,
                phaseName = "PLACE",
                pausedAtEpochMs = now - 30_000L,
                remainingSeconds = 22,
                mistakes = 1,
                score = 300,
                streak = 2,
                usedPeek = false,
                tier1HintUsed = false,
                tier2HintUsed = false,
                circleGridPositions = listOf(0, 1, 2),
                circleColorIds = listOf("red", "blue", "green"),
                placedIndices = listOf(0),
                unlockedLettersCount = 0,
                assembledLetters = emptyList()
            )
        )
        val serialized = repo.serialize(original)
        val within60 = repo.parseAndMigrate(serialized, nowEpochMs = now) as LoadSaveResult.Loaded
        assertNotNull(within60.state.suspendedAttempt)
        assertEquals(22, within60.state.suspendedAttempt?.remainingSeconds)

        val after90 = repo.parseAndMigrate(serialized, nowEpochMs = now + 65_000L) as LoadSaveResult.Loaded
        assertNull(after90.state.suspendedAttempt)
        assertEquals(1, after90.state.gatesOpen.size)

        // D-04 New Game clears route & seals while preserving best scores and settings
        val reset = repo.createNewGameFrom(original)
        assertTrue(reset.activeWords.isEmpty())
        assertTrue(reset.seals.isEmpty())
        assertTrue(reset.gatesOpen.isEmpty())
        assertEquals(3, reset.bestWords[1]?.stars)
        assertEquals(true, reset.settings.reduceMotion)
        assertEquals(false, reset.settings.sound)
    }
}
