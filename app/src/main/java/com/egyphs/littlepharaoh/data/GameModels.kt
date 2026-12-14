package com.egyphs.littlepharaoh.data

import androidx.annotation.DrawableRes

enum class GemColorId(val id: String) {
    RED("red"),
    BLUE("blue"),
    GREEN("green"),
    GOLD("gold"),
    PURPLE("purple"),
    TURQUOISE("turquoise")
}

enum class TilePattern(val id: String) {
    DOTS4("dots4"),
    STRIPES45("stripes45"),
    STRIPES_H("stripesH"),
    CROSSHATCH("crosshatch"),
    RINGS("rings"),
    STRIPES_V("stripesV")
}

data class GemPalette(
    val colorId: GemColorId,
    val baseHex: Long,
    val facetLightHex: Long,
    val facetDarkHex: Long,
    val pattern: TilePattern,
    val nameAr: String,
    val glyphInkHex: Long
)

data class GlyphSpec(
    val letter: String,
    val glyphChar: String,
    val unicode: String,
    val gardiner: String,
    val shapeEn: String,
    val shapeAr: String
)

data class ConnectorSlot(
    val index: Int,
    val correct: String,
    val accepted: List<String>,
    val options: List<String>
)

data class GateSpec(
    val id: Int,
    val nameAr: String,
    val nameRealEn: String,
    val cols: Int,
    val rows: Int,
    val decoys: Int,
    val emblemId: String,
    val sealGlyph: String,
    val sealLetter: String,
    val sealSlot: Int,
    val words: List<String>,
    val sentenceDisplay: String,
    val sentenceSegments: List<String>,
    val slots: List<ConnectorSlot>,
    @DrawableRes val bgDrawableRes: Int,
    @DrawableRes val boardDrawableRes: Int
)

data class LevelSpec(
    val id: Int,
    val gateId: Int,
    val word: String,
    val letters: List<String>,
    val decoys: Int,
    val cols: Int,
    val rows: Int,
    val studySeconds: Int,
    val placeSeconds: Int,
    val letterSeconds: Int,
    val maxScore: Int
)

data class SavedWordRecord(
    val levelId: Int,
    val gateId: Int,
    val word: String,
    val stars: Int,
    val bestScore: Int
)

data class SavedSeal(
    val gateId: Int,
    val glyph: String,
    val letter: String
)

data class GameSettings(
    val sound: Boolean = true,
    val music: Boolean = true,
    val reduceMotion: Boolean = false
)

data class GameFlags(
    val storySeen: Boolean = false,
    val queenIntroSeen: Boolean = false
)

data class GameStats(
    val hintsUsed: Int = 0,
    val levelsFailed: Int = 0,
    val totalScore: Int = 0
)

data class SuspendedAttempt(
    val levelId: Int,
    val phaseName: String,
    val pausedAtEpochMs: Long,
    val remainingSeconds: Int,
    val mistakes: Int,
    val score: Int,
    val streak: Int,
    val usedPeek: Boolean,
    val tier1HintUsed: Boolean,
    val tier2HintUsed: Boolean,
    val circleGridPositions: List<Int>,
    val circleColorIds: List<String>,
    val placedIndices: List<Int>,
    val unlockedLettersCount: Int,
    val assembledLetters: List<String>
)

data class SaveState(
    val schema: Int = 1,
    val currentGate: Int = 1,
    val currentLevel: Int = 1,
    val activePhase: String = "intro",
    val activeWords: List<Int> = emptyList(),
    val bestWords: Map<Int, SavedWordRecord> = emptyMap(),
    val seals: List<SavedSeal> = emptyList(),
    val gatesOpen: List<Int> = emptyList(),
    val strandsMatched: Boolean = false,
    val ringClosed: Boolean = false,
    val ringLockedLetters: List<Int> = emptyList(),
    val gateHintsUsedByGate: Map<Int, Int> = emptyMap(),
    val gateMaxLampsByGate: Map<Int, Int> = emptyMap(),
    val doorHintUsed: Boolean = false,
    val ringHintUsed: Boolean = false,
    val stats: GameStats = GameStats(),
    val settings: GameSettings = GameSettings(),
    val flags: GameFlags = GameFlags(),
    val suspendedAttempt: SuspendedAttempt? = null
)

sealed interface LoadSaveResult {
    data class Loaded(val state: SaveState, val corruptRecovered: Boolean = false) : LoadSaveResult
    data class NewerSchemaReadOnly(val state: SaveState, val foundSchema: Int) : LoadSaveResult
}

data class CatalogAppEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val url: String
)
