package com.egyphs.littlepharaoh

import com.egyphs.littlepharaoh.audio.PcmLimiter
import com.egyphs.littlepharaoh.data.ArabicContentPack
import com.egyphs.littlepharaoh.data.ScoringEngine
import com.egyphs.littlepharaoh.ui.state.MotherQueenEngine
import com.egyphs.littlepharaoh.ui.state.QueenPhase
import com.egyphs.littlepharaoh.ui.state.QueenTriggerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PsdRulesAndScoringTest {

    @Test
    fun `P-01 to P-07 gates, 50 unique words, 21 letters, and 237 circles match PSD v8`() {
        assertEquals(10, ArabicContentPack.gates.size)
        assertEquals(50, ArabicContentPack.levels.size)
        assertEquals(21, ArabicContentPack.alphabet.size)
        assertEquals(21, ArabicContentPack.glyphs.size)

        val expectedPerGate = listOf(4, 5, 4, 6, 5, 5, 4, 5, 6, 6)
        val actualPerGate = ArabicContentPack.gates.map { g ->
            ArabicContentPack.levelsForGate(g.id).size
        }
        assertEquals(expectedPerGate, actualPerGate)

        val words = ArabicContentPack.levels.map { it.word }
        assertEquals(50, words.distinct().size)

        val allowedSet = ArabicContentPack.alphabet.toSet()
        val seenLetters = mutableSetOf<String>()
        words.forEach { word ->
            word.forEach { ch ->
                val s = ch.toString()
                assertTrue("Letter $s outside 21 alphabet", s in allowedSet)
                seenLetters += s
            }
        }
        // P-04: All 21 letters appear across the 50 words
        assertEquals(21, seenLetters.size)

        // P-06: Total circles = 237
        assertEquals(237, ArabicContentPack.levels.sumOf { it.letters.size })

        // P-07: Grid cells >= longest word + 2
        ArabicContentPack.gates.forEach { gate ->
            val longest = gate.words.maxOf { it.length }
            assertTrue(gate.cols * gate.rows >= longest + 2)
        }
    }

    @Test
    fun `P-24 P-28 P-33 P-34 31 connector slots, 12 allowed connectors, and 10 paired seals`() {
        assertEquals(12, ArabicContentPack.connectors.size)
        val allowedConnectors = ArabicContentPack.connectors.toSet()
        allowedConnectors.forEach { conn ->
            conn.forEach { ch ->
                if (ch != 'ـ') {
                    assertTrue(
                        "Connector char $ch not in 21 alphabet",
                        ch.toString() in ArabicContentPack.alphabet
                    )
                }
            }
        }

        val allSlots = ArabicContentPack.gates.flatMap { it.slots }
        assertEquals(31, allSlots.size)
        allSlots.forEach { slot ->
            assertEquals(4, slot.options.size)
            assertTrue(slot.correct in slot.options)
            assertTrue(slot.correct in slot.accepted)
            slot.options.forEach { opt ->
                assertTrue("Illegal connector $opt", opt in allowedConnectors)
            }
        }

        // P-34: Seals 1..5 match 6..10 glyph-for-glyph -> سنفرو
        for (i in 0 until 5) {
            val g1 = ArabicContentPack.gates[i]
            val g2 = ArabicContentPack.gates[i + 5]
            assertEquals(g1.sealLetter, g2.sealLetter)
            assertEquals(g1.sealGlyph, g2.sealGlyph)
            assertEquals(ArabicContentPack.pharaohNameLetters[i], g1.sealLetter)
        }
    }

    @Test
    fun `P-41 exact formula totals 100080 and level 3 equals 1520`() {
        val lvl3 = ArabicContentPack.levelById(3)
        assertEquals("امش", lvl3.word)
        assertEquals(6, lvl3.studySeconds)
        assertEquals(27, lvl3.placeSeconds)
        assertEquals(21, lvl3.letterSeconds)
        assertEquals(1520, lvl3.maxScore)

        val grandTotal = ScoringEngine.totalGameMaxScore(ArabicContentPack.levels)
        assertEquals(100080, grandTotal)
    }

    @Test
    fun `P-43 star ceilings and tier-2 score discount follow specification`() {
        assertEquals(
            3,
            ScoringEngine.computeStars(
                mistakes = 0, usedPeek = false, tier1HintUsed = false, tier2HintUsed = false,
                remainingPlaceSeconds = 10, totalPlaceSeconds = 30
            )
        )
        // Peek caps at 2 even with 0 mistakes and >=30% time
        assertEquals(
            2,
            ScoringEngine.computeStars(
                mistakes = 0, usedPeek = true, tier1HintUsed = false, tier2HintUsed = false,
                remainingPlaceSeconds = 20, totalPlaceSeconds = 30
            )
        )
        // Tier 2 hint caps at 1
        assertEquals(
            1,
            ScoringEngine.computeStars(
                mistakes = 0, usedPeek = false, tier1HintUsed = true, tier2HintUsed = true,
                remainingPlaceSeconds = 20, totalPlaceSeconds = 30
            )
        )
        // Tier 2 discount: -10% rounded down to nearest 10 -> 1520 -> -150 = 1370
        assertEquals(1370, ScoringEngine.applyTier2Discount(1520))
    }

    @Test
    fun `PcmLimiter soft-knee tanh bounds prevent clipping under multi-voice overload`() {
        val loud = PcmLimiter.mixAndQuantize(musicSample = 3.0f, sfxSum = 12.0f)
        val negativeLoud = PcmLimiter.mixAndQuantize(musicSample = -3.0f, sfxSum = -12.0f)
        assertTrue(loud <= Short.MAX_VALUE)
        assertTrue(loud > 30000)
        assertTrue(negativeLoud >= Short.MIN_VALUE)
        assertTrue(negativeLoud < -30000)
    }

    @Test
    fun `MotherQueenEngine enforces 5s minimum, 60s hard cooldown, decline rules, and free first intro`() {
        val engine = MotherQueenEngine()
        engine.onEnterLevel()
        engine.onEnterPhase(10_000L)

        // Under 5s -> blocked
        assertFalse(
            engine.canTrigger(
                QueenTriggerType.PLACE_WRONG, QueenPhase.PLACE,
                nowMs = 12_000L, queenIntroSeen = false,
                levelHintsUsed = 0, gateHintsUsed = 0,
                doorHintUsed = false, ringHintUsed = false, isOverlayOrPauseOpen = false
            )
        )

        // At 5s+ -> first appearance free allowed
        assertTrue(
            engine.canTrigger(
                QueenTriggerType.PLACE_WRONG, QueenPhase.PLACE,
                nowMs = 16_000L, queenIntroSeen = false,
                levelHintsUsed = 0, gateHintsUsed = 0,
                doorHintUsed = false, ringHintUsed = false, isOverlayOrPauseOpen = false
            )
        )

        val offer = engine.buildOffer(
            QueenTriggerType.PLACE_WRONG, QueenPhase.PLACE,
            nowMs = 16_000L, queenIntroSeen = false,
            levelHintsUsed = 0, gateHintsUsed = 0, tier1UsedInLevel = false
        )
        assertTrue(offer.isFreeIntro)
        engine.onDeclined(QueenTriggerType.PLACE_WRONG, 16_000L)

        // Same trigger blocked within 60s hard cooldown & without failed action
        assertFalse(
            engine.canTrigger(
                QueenTriggerType.PLACE_IDLE, QueenPhase.PLACE,
                nowMs = 40_000L, queenIntroSeen = true,
                levelHintsUsed = 0, gateHintsUsed = 0,
                doorHintUsed = false, ringHintUsed = false, isOverlayOrPauseOpen = false
            )
        )

        // After 60s another trigger type is allowed
        assertTrue(
            engine.canTrigger(
                QueenTriggerType.PLACE_IDLE, QueenPhase.PLACE,
                nowMs = 80_000L, queenIntroSeen = true,
                levelHintsUsed = 0, gateHintsUsed = 0,
                doorHintUsed = false, ringHintUsed = false, isOverlayOrPauseOpen = false
            )
        )
    }
}
