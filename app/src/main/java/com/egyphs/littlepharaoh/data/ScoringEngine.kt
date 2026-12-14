package com.egyphs.littlepharaoh.data

object ScoringEngine {

    const val MAX_WRONG_PER_LEVEL = 3
    const val CLEAN_LEVEL_BONUS = 500
    const val CORRECT_LETTER_POINTS = 50
    const val WORD_COMPLETE_POINTS = 200
    const val GATE_OPEN_POINTS = 500
    const val NAME_DOOR_POINTS = 300
    const val NAME_DOOR_HINT_PENALTY = 50
    const val RING_CLOSE_POINTS = 500
    const val RING_HINT_PENALTY = 100
    const val WRONG_CONNECTOR_PENALTY = 25
    const val WRONG_SEAL_PENALTY = 25

    fun studySeconds(levelNumber: Int): Int =
        (6 - ((levelNumber - 1) / 12)).coerceIn(3, 6)

    fun placeSeconds(circles: Int, decoys: Int): Int =
        10 + 5 * circles + 2 * decoys

    fun letterSeconds(circles: Int): Int =
        6 + 5 * circles

    fun maxPlacementScore(circles: Int): Int {
        var sum = 0
        for (i in 1..circles) {
            sum += if (i % 3 == 0 || i == circles) 200 else 100
        }
        return sum
    }

    fun maxLevelScore(circles: Int, decoys: Int): Int {
        val placeSec = placeSeconds(circles, decoys)
        return maxPlacementScore(circles) +
            10 * placeSec +
            CLEAN_LEVEL_BONUS +
            CORRECT_LETTER_POINTS * circles +
            WORD_COMPLETE_POINTS
    }

    /**
     * Points for a single valid tile placement:
     * - Third consecutive correct placement: +200
     * - Final placement of the level: +200
     * - Non-stacking: stays 200 if both hold
     * - Otherwise: +100
     */
    fun placementPoints(newStreak: Int, isFinalPlacement: Boolean): Int {
        val isStreakBonus = newStreak > 0 && newStreak % 3 == 0
        return if (isStreakBonus || isFinalPlacement) 200 else 100
    }

    fun applyTier2Discount(rawScore: Int): Int {
        if (rawScore <= 0) return 0
        val tenPercent = rawScore / 10
        val roundedDownTen = (tenPercent / 10) * 10
        return (rawScore - roundedDownTen).coerceAtLeast(0)
    }

    fun computeStars(
        mistakes: Int,
        usedPeek: Boolean,
        tier1HintUsed: Boolean,
        tier2HintUsed: Boolean,
        remainingPlaceSeconds: Int,
        totalPlaceSeconds: Int
    ): Int {
        val pctRemaining = if (totalPlaceSeconds > 0) {
            (remainingPlaceSeconds * 100f) / totalPlaceSeconds.toFloat()
        } else 0f

        val raw = when {
            mistakes == 0 && !usedPeek && !tier1HintUsed && !tier2HintUsed && pctRemaining >= 30f -> 3
            mistakes <= 2 && pctRemaining >= 10f -> 2
            else -> 1
        }

        val ceiling = when {
            tier2HintUsed -> 1
            tier1HintUsed || usedPeek -> 2
            else -> 3
        }

        return raw.coerceAtMost(ceiling).coerceIn(1, 3)
    }

    fun totalGameMaxScore(levels: List<LevelSpec>): Int =
        levels.sumOf { it.maxScore }
}
