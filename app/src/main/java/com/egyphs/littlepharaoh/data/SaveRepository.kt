package com.egyphs.littlepharaoh.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private val Context.littlePharaohDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "little_pharaoh_prefs"
)

class SaveRepository(private val context: Context) {

    companion object {
        const val CURRENT_SCHEMA = 1
        const val SAVE_KEY_NAME = "com.egyphs.littlepharaoh.save_v1"
        const val MAX_SAVE_BYTES = 64 * 1024
        const val RESUME_WINDOW_MS = 60_000L
        private val SAVE_PREF_KEY = stringPreferencesKey(SAVE_KEY_NAME)
    }

    private val preservedUnknownRootFields = mutableMapOf<String, Any?>()

    suspend fun loadSave(nowEpochMs: Long = System.currentTimeMillis()): LoadSaveResult {
        val prefs = context.littlePharaohDataStore.data.first()
        val rawJson = prefs[SAVE_PREF_KEY]
        if (rawJson.isNullOrBlank()) {
            return LoadSaveResult.Loaded(SaveState())
        }
        return parseAndMigrate(rawJson, nowEpochMs)
    }

    fun parseAndMigrate(rawJson: String, nowEpochMs: Long = System.currentTimeMillis()): LoadSaveResult {
        return try {
            val obj = JSONObject(rawJson)
            val schema = obj.optInt("schema", 1)
            if (schema > CURRENT_SCHEMA) {
                return LoadSaveResult.NewerSchemaReadOnly(SaveState(schema = schema), schema)
            }

            // Preserve any unknown fields for forward compatibility (D-06)
            val knownKeys = setOf(
                "schema", "progress", "activeWords", "words", "seals", "route",
                "name", "stats", "settings", "flags", "suspendedAttempt",
                "gateHintsUsed", "gateMaxLamps"
            )
            preservedUnknownRootFields.clear()
            val iter = obj.keys()
            while (iter.hasNext()) {
                val k = iter.next()
                if (k !in knownKeys) {
                    preservedUnknownRootFields[k] = obj.get(k)
                }
            }

            val prog = obj.optJSONObject("progress") ?: JSONObject()
            val currentGate = prog.optInt("gate", 1).coerceIn(1, 10)
            val currentLevel = prog.optInt("level", 1).coerceIn(1, 50)
            val activePhase = prog.optString("phase", "intro")

            val activeWords = mutableListOf<Int>()
            obj.optJSONArray("activeWords")?.let { arr ->
                for (i in 0 until arr.length()) {
                    activeWords += arr.optInt(i)
                }
            }

            val bestWords = mutableMapOf<Int, SavedWordRecord>()
            obj.optJSONArray("words")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val w = arr.optJSONObject(i) ?: continue
                    val lvlId = w.optInt("levelId", 0).takeIf { it in 1..50 } ?: continue
                    val gateId = w.optInt("gate", 1).coerceIn(1, 10)
                    val wordText = w.optString("word", "")
                    val stars = w.optInt("stars", 1).coerceIn(1, 3)
                    val best = w.optInt("best", 0).coerceAtLeast(0)
                    bestWords[lvlId] = SavedWordRecord(lvlId, gateId, wordText, stars, best)
                }
            }

            val seals = mutableListOf<SavedSeal>()
            obj.optJSONArray("seals")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val s = arr.optJSONObject(i) ?: continue
                    val gid = s.optInt("gate", 0).takeIf { it in 1..10 } ?: continue
                    val glyph = s.optString("glyph", "")
                    val letter = s.optString("letter", "")
                    seals += SavedSeal(gid, glyph, letter)
                }
            }

            val routeObj = obj.optJSONObject("route") ?: JSONObject()
            val gatesOpen = mutableListOf<Int>()
            routeObj.optJSONArray("gatesOpen")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val gid = arr.optInt(i, 0)
                    if (gid in 1..10 && gid !in gatesOpen) gatesOpen += gid
                }
            }

            val nameObj = obj.optJSONObject("name") ?: JSONObject()
            val strandsMatched = nameObj.optBoolean("strandsMatched", false)
            val ringClosed = nameObj.optBoolean("ringClosed", false)
            val doorHintUsed = nameObj.optBoolean("doorHintUsed", false)
            val ringHintUsed = nameObj.optBoolean("ringHintUsed", false)
            val ringLockedLetters = mutableListOf<Int>()
            nameObj.optJSONArray("ringLockedLetters")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val idx = arr.optInt(i, -1)
                    if (idx in 0..4 && idx !in ringLockedLetters) ringLockedLetters += idx
                }
            }

            val gateHintsUsedByGate = mutableMapOf<Int, Int>()
            obj.optJSONObject("gateHintsUsed")?.let { gObj ->
                gObj.keys().forEach { k ->
                    k.toIntOrNull()?.let { gid -> gateHintsUsedByGate[gid] = gObj.optInt(k, 0) }
                }
            }

            val gateMaxLampsByGate = mutableMapOf<Int, Int>()
            obj.optJSONObject("gateMaxLamps")?.let { lObj ->
                lObj.keys().forEach { k ->
                    k.toIntOrNull()?.let { gid -> gateMaxLampsByGate[gid] = lObj.optInt(k, 3) }
                }
            }

            val statsObj = obj.optJSONObject("stats") ?: JSONObject()
            val stats = GameStats(
                hintsUsed = statsObj.optInt("hintsUsed", 0).coerceAtLeast(0),
                levelsFailed = statsObj.optInt("levelsFailed", 0).coerceAtLeast(0),
                totalScore = statsObj.optInt("totalScore", 0).coerceAtLeast(0)
            )

            val settingsObj = obj.optJSONObject("settings") ?: JSONObject()
            val settings = GameSettings(
                sound = settingsObj.optBoolean("sound", true),
                music = settingsObj.optBoolean("music", true),
                reduceMotion = settingsObj.optBoolean("reduceMotion", false)
            )

            val flagsObj = obj.optJSONObject("flags") ?: JSONObject()
            val flags = GameFlags(
                storySeen = flagsObj.optBoolean("storySeen", false),
                queenIntroSeen = flagsObj.optBoolean("queenIntroSeen", false)
            )

            val suspended = obj.optJSONObject("suspendedAttempt")?.let { sa ->
                val pausedAt = sa.optLong("pausedAtEpochMs", 0L)
                if (nowEpochMs - pausedAt <= RESUME_WINDOW_MS && pausedAt > 0L) {
                    SuspendedAttempt(
                        levelId = sa.optInt("levelId", currentLevel),
                        phaseName = sa.optString("phaseName", "PLACE"),
                        pausedAtEpochMs = pausedAt,
                        remainingSeconds = sa.optInt("remainingSeconds", 15),
                        mistakes = sa.optInt("mistakes", 0),
                        score = sa.optInt("score", 0),
                        streak = sa.optInt("streak", 0),
                        usedPeek = sa.optBoolean("usedPeek", false),
                        tier1HintUsed = sa.optBoolean("tier1HintUsed", false),
                        tier2HintUsed = sa.optBoolean("tier2HintUsed", false),
                        circleGridPositions = sa.optJSONArray("circleGridPositions").toIntList(),
                        circleColorIds = sa.optJSONArray("circleColorIds").toStringList(),
                        placedIndices = sa.optJSONArray("placedIndices").toIntList(),
                        unlockedLettersCount = sa.optInt("unlockedLettersCount", 0),
                        assembledLetters = sa.optJSONArray("assembledLetters").toStringList()
                    )
                } else {
                    null
                }
            }

            LoadSaveResult.Loaded(
                SaveState(
                    schema = CURRENT_SCHEMA,
                    currentGate = currentGate,
                    currentLevel = currentLevel,
                    activePhase = activePhase,
                    activeWords = activeWords,
                    bestWords = bestWords,
                    seals = seals,
                    gatesOpen = gatesOpen,
                    strandsMatched = strandsMatched,
                    ringClosed = ringClosed,
                    ringLockedLetters = ringLockedLetters,
                    gateHintsUsedByGate = gateHintsUsedByGate,
                    gateMaxLampsByGate = gateMaxLampsByGate,
                    doorHintUsed = doorHintUsed,
                    ringHintUsed = ringHintUsed,
                    stats = stats,
                    settings = settings,
                    flags = flags,
                    suspendedAttempt = suspended
                )
            )
        } catch (_: Exception) {
            LoadSaveResult.Loaded(SaveState(), corruptRecovered = true)
        }
    }

    suspend fun writeSave(state: SaveState, isReadOnlyTour: Boolean) {
        if (isReadOnlyTour) return // D-05: Never overwrite newer schema saves
        val json = serialize(state)
        context.littlePharaohDataStore.edit { prefs ->
            prefs[SAVE_PREF_KEY] = json
        }
    }

    fun serialize(state: SaveState, trimStats: Boolean = false): String {
        val root = JSONObject()
        preservedUnknownRootFields.forEach { (k, v) -> root.put(k, v) }
        root.put("schema", CURRENT_SCHEMA)

        root.put("progress", JSONObject().apply {
            put("gate", state.currentGate)
            put("level", state.currentLevel)
            put("phase", state.activePhase)
        })

        root.put("activeWords", JSONArray(state.activeWords))

        root.put("words", JSONArray().apply {
            state.bestWords.values.sortedBy { it.levelId }.forEach { w ->
                put(JSONObject().apply {
                    put("levelId", w.levelId)
                    put("gate", w.gateId)
                    put("word", w.word)
                    put("stars", w.stars)
                    put("best", w.bestScore)
                })
            }
        })

        root.put("seals", JSONArray().apply {
            state.seals.sortedBy { it.gateId }.forEach { s ->
                put(JSONObject().apply {
                    put("gate", s.gateId)
                    put("glyph", s.glyph)
                    put("letter", s.letter)
                })
            }
        })

        root.put("route", JSONObject().apply {
            put("gatesOpen", JSONArray(state.gatesOpen.distinct().sorted()))
        })

        root.put("name", JSONObject().apply {
            put("strandsMatched", state.strandsMatched)
            put("ringClosed", state.ringClosed)
            put("doorHintUsed", state.doorHintUsed)
            put("ringHintUsed", state.ringHintUsed)
            put("ringLockedLetters", JSONArray(state.ringLockedLetters))
        })

        root.put("gateHintsUsed", JSONObject().apply {
            state.gateHintsUsedByGate.forEach { (k, v) -> put(k.toString(), v) }
        })
        root.put("gateMaxLamps", JSONObject().apply {
            state.gateMaxLampsByGate.forEach { (k, v) -> put(k.toString(), v) }
        })

        if (!trimStats) {
            root.put("stats", JSONObject().apply {
                put("hintsUsed", state.stats.hintsUsed)
                put("levelsFailed", state.stats.levelsFailed)
                put("totalScore", state.stats.totalScore)
            })
        }

        root.put("settings", JSONObject().apply {
            put("sound", state.settings.sound)
            put("music", state.settings.music)
            put("reduceMotion", state.settings.reduceMotion)
        })

        root.put("flags", JSONObject().apply {
            put("storySeen", state.flags.storySeen)
            put("queenIntroSeen", state.flags.queenIntroSeen)
        })

        state.suspendedAttempt?.let { sa ->
            root.put("suspendedAttempt", JSONObject().apply {
                put("levelId", sa.levelId)
                put("phaseName", sa.phaseName)
                put("pausedAtEpochMs", sa.pausedAtEpochMs)
                put("remainingSeconds", sa.remainingSeconds)
                put("mistakes", sa.mistakes)
                put("score", sa.score)
                put("streak", sa.streak)
                put("usedPeek", sa.usedPeek)
                put("tier1HintUsed", sa.tier1HintUsed)
                put("tier2HintUsed", sa.tier2HintUsed)
                put("circleGridPositions", JSONArray(sa.circleGridPositions))
                put("circleColorIds", JSONArray(sa.circleColorIds))
                put("placedIndices", JSONArray(sa.placedIndices))
                put("unlockedLettersCount", sa.unlockedLettersCount)
                put("assembledLetters", JSONArray(sa.assembledLetters))
            })
        }

        val text = root.toString()
        if (!trimStats && text.toByteArray(Charsets.UTF_8).size > MAX_SAVE_BYTES) {
            return serialize(state, trimStats = true) // D-12: trim stats first if >64 KB
        }
        return text
    }

    /**
     * D-04 / P-47: New game clears active words, seals, route and name,
     * while preserving stars, best scores, and settings.
     */
    fun createNewGameFrom(existing: SaveState): SaveState = SaveState(
        schema = CURRENT_SCHEMA,
        currentGate = 1,
        currentLevel = 1,
        activePhase = "intro",
        activeWords = emptyList(),
        bestWords = existing.bestWords,
        seals = emptyList(),
        gatesOpen = emptyList(),
        strandsMatched = false,
        ringClosed = false,
        ringLockedLetters = emptyList(),
        gateHintsUsedByGate = emptyMap(),
        gateMaxLampsByGate = emptyMap(),
        doorHintUsed = false,
        ringHintUsed = false,
        stats = existing.stats.copy(totalScore = 0),
        settings = existing.settings,
        flags = existing.flags,
        suspendedAttempt = null
    )

    private fun JSONArray?.toIntList(): List<Int> {
        if (this == null) return emptyList()
        return List(length()) { optInt(it) }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return List(length()) { optString(it) }
    }
}

object StudioCatalogClient {
    private const val CATALOG_URL = "https://egyphs-entertainment.web.app/catalog.json"

    suspend fun fetchCatalogSafely(): List<CatalogAppEntry> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(CATALOG_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 2500
                readTimeout = 2500
                requestMethod = "GET"
            }
            if (connection.responseCode !in 200..299) return@withContext emptyList()
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val arr = json.optJSONArray("apps") ?: return@withContext emptyList()
            val results = mutableListOf<CatalogAppEntry>()
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val id = item.optString("id", "")
                val title = item.optString("title", "")
                val subtitle = item.optString("subtitle", "")
                val url = item.optString("url", "")
                if (title.isNotBlank() && id != "little-pharaoh") {
                    results += CatalogAppEntry(id, title, subtitle, url)
                }
            }
            results
        } catch (_: Exception) {
            emptyList()
        } finally {
            connection?.disconnect()
        }
    }
}
