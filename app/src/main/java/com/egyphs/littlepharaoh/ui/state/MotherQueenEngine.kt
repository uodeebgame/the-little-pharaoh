package com.egyphs.littlepharaoh.ui.state

import com.egyphs.littlepharaoh.data.ArabicContentPack

enum class QueenPhase {
    PLACE, LETTERS, WORD, GATE, NAME_DOOR, RING
}

enum class QueenTriggerType {
    PLACE_WRONG,
    PLACE_IDLE,
    LETTERS_WRONG,
    WORD_WRONG,
    GATE_LAMP_OUT,
    NAME_DOOR_WRONG,
    RING_LIGHT_OUT
}

enum class QueenOverlayState {
    HIDDEN, ASKING, HELPING, LEAVING
}

enum class QueenPose {
    APPEAR, POINT, LEAVE
}

data class QueenHintRequest(
    val overlayState: QueenOverlayState = QueenOverlayState.HIDDEN,
    val pose: QueenPose = QueenPose.APPEAR,
    val phase: QueenPhase = QueenPhase.PLACE,
    val triggerType: QueenTriggerType = QueenTriggerType.PLACE_WRONG,
    val tier: Int = 1,
    val isFreeIntro: Boolean = false,
    val speechText: String = "",
    val costText: String = "",
    val budgetRemainingText: String = "",
    val anchorNearTop: Boolean = false,
    val targetCellIndex: Int? = null,
    val targetLetter: String? = null,
    val revealAllRemainingLetters: Boolean = false,
    val revealFullWord: Boolean = false,
    val wrongConnectorSlotIndex: Int? = null,
    val targetSealIndex: Int? = null
)

/**
 * Pure domain state machine enforcing H-01..H-16 for the Mother Queen guidance system.
 */
class MotherQueenEngine {
    companion object {
        const val MAX_HINTS_PER_LEVEL = 2
        const val MAX_HINTS_PER_GATE = 3
        const val MAX_HINTS_NAME_DOOR = 1
        const val MAX_HINTS_RING = 1
        const val HARD_COOLDOWN_MS = 60_000L
        const val DECLINE_COOLDOWN_MS = 20_000L
        const val MIN_PHASE_TIME_MS = 5_000L
    }

    private var lastAppearanceMs: Long = -HARD_COOLDOWN_MS
    private var phaseEnteredAtMs: Long = 0L
    private val firedTriggersThisLevel = mutableSetOf<QueenTriggerType>()
    private val declinedTriggerAtMs = mutableMapOf<QueenTriggerType, Long>()
    private val failedActionsSinceDecline = mutableMapOf<QueenTriggerType, Int>()

    fun onEnterLevel() {
        firedTriggersThisLevel.clear()
        declinedTriggerAtMs.clear()
        failedActionsSinceDecline.clear()
    }

    fun onEnterPhase(nowMs: Long) {
        phaseEnteredAtMs = nowMs
    }

    fun recordFailedActionForDeclinedTriggers() {
        declinedTriggerAtMs.keys.forEach { trigger ->
            failedActionsSinceDecline[trigger] = (failedActionsSinceDecline[trigger] ?: 0) + 1
        }
    }

    fun canTrigger(
        trigger: QueenTriggerType,
        phase: QueenPhase,
        nowMs: Long,
        queenIntroSeen: Boolean,
        levelHintsUsed: Int,
        gateHintsUsed: Int,
        doorHintUsed: Boolean,
        ringHintUsed: Boolean,
        isOverlayOrPauseOpen: Boolean
    ): Boolean {
        if (isOverlayOrPauseOpen) return false
        if (nowMs - phaseEnteredAtMs < MIN_PHASE_TIME_MS) return false
        if (lastAppearanceMs >= 0 && nowMs - lastAppearanceMs < HARD_COOLDOWN_MS) return false

        // H-12: Same trigger fires at most once per level (only for level phases)
        if (phase in setOf(QueenPhase.PLACE, QueenPhase.LETTERS, QueenPhase.WORD) &&
            trigger in firedTriggersThisLevel
        ) {
            return false
        }

        // H-11: After a decline, same trigger needs 20s AND >= 1 new failed action
        val declinedAt = declinedTriggerAtMs[trigger]
        if (declinedAt != null) {
            val failsSince = failedActionsSinceDecline[trigger] ?: 0
            if (nowMs - declinedAt < DECLINE_COOLDOWN_MS || failsSince < 1) {
                return false
            }
        }

        // H-10: First appearance in whole game is always allowed and free
        if (!queenIntroSeen) return true

        // H-07 / H-09 budget checks
        return when (phase) {
            QueenPhase.PLACE, QueenPhase.LETTERS, QueenPhase.WORD -> {
                levelHintsUsed < MAX_HINTS_PER_LEVEL && gateHintsUsed < MAX_HINTS_PER_GATE
            }
            QueenPhase.GATE -> {
                gateHintsUsed < MAX_HINTS_PER_GATE
            }
            QueenPhase.NAME_DOOR -> !doorHintUsed
            QueenPhase.RING -> !ringHintUsed
        }
    }

    fun buildOffer(
        trigger: QueenTriggerType,
        phase: QueenPhase,
        nowMs: Long,
        queenIntroSeen: Boolean,
        levelHintsUsed: Int,
        gateHintsUsed: Int,
        tier1UsedInLevel: Boolean,
        wrongConnectorSlotNumber: Int? = null
    ): QueenHintRequest {
        lastAppearanceMs = nowMs
        if (phase in setOf(QueenPhase.PLACE, QueenPhase.LETTERS, QueenPhase.WORD)) {
            firedTriggersThisLevel += trigger
        }

        val isFreeIntro = !queenIntroSeen
        val tier = if (!isFreeIntro && tier1UsedInLevel &&
            phase in setOf(QueenPhase.PLACE, QueenPhase.LETTERS, QueenPhase.WORD)
        ) 2 else 1

        val speech = if (isFreeIntro) {
            ArabicContentPack.text("queen.intro")
        } else {
            when (trigger) {
                QueenTriggerType.PLACE_WRONG ->
                    if (tier == 2) ArabicContentPack.text("queen.place2") else ArabicContentPack.text("queen.place")
                QueenTriggerType.PLACE_IDLE ->
                    if (tier == 2) ArabicContentPack.text("queen.place2") else ArabicContentPack.text("queen.place.idle")
                QueenTriggerType.LETTERS_WRONG ->
                    if (tier == 2) ArabicContentPack.text("queen.letters2") else ArabicContentPack.text("queen.letters")
                QueenTriggerType.WORD_WRONG ->
                    if (tier == 2) ArabicContentPack.text("queen.word2") else ArabicContentPack.text("queen.word")
                QueenTriggerType.GATE_LAMP_OUT -> {
                    if (wrongConnectorSlotNumber != null) {
                        "الوصل رقم $wrongConnectorSlotNumber مش مظبوط"
                    } else {
                        ArabicContentPack.text("queen.gate")
                    }
                }
                QueenTriggerType.NAME_DOOR_WRONG -> ArabicContentPack.text("queen.name")
                QueenTriggerType.RING_LIGHT_OUT -> ArabicContentPack.text("queen.ring")
            }
        }

        val costText = if (isFreeIntro) {
            ""
        } else {
            when (phase) {
                QueenPhase.PLACE, QueenPhase.LETTERS, QueenPhase.WORD ->
                    if (tier == 2) ArabicContentPack.text("queen.cost.star1")
                    else ArabicContentPack.text("queen.cost.star2")
                QueenPhase.GATE -> ArabicContentPack.text("queen.cost.lamp")
                QueenPhase.NAME_DOOR -> ArabicContentPack.text("queen.cost.points", n = 50)
                QueenPhase.RING -> ArabicContentPack.text("queen.cost.points", n = 100)
            }
        }

        val remainingGateBudget = (MAX_HINTS_PER_GATE - gateHintsUsed).coerceAtLeast(0)
        val budgetText = if (phase in setOf(QueenPhase.PLACE, QueenPhase.LETTERS, QueenPhase.WORD, QueenPhase.GATE)) {
            ArabicContentPack.text("queen.budget", n = remainingGateBudget)
        } else ""

        return QueenHintRequest(
            overlayState = QueenOverlayState.ASKING,
            pose = QueenPose.APPEAR,
            phase = phase,
            triggerType = trigger,
            tier = tier,
            isFreeIntro = isFreeIntro,
            speechText = speech,
            costText = costText,
            budgetRemainingText = budgetText
        )
    }

    fun onDeclined(trigger: QueenTriggerType, nowMs: Long) {
        declinedTriggerAtMs[trigger] = nowMs
        failedActionsSinceDecline[trigger] = 0
    }
}
