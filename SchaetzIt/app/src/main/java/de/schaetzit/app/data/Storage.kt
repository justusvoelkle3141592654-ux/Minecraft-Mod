package de.schaetzit.app.data

import de.schaetzit.core.AiLevel
import de.schaetzit.core.Category
import de.schaetzit.core.GameState
import de.schaetzit.core.Lang
import de.schaetzit.core.RuleConfig
import kotlinx.serialization.KSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

/** Small JSON file store with atomic writes (write temp file, then rename). */
class JsonStore(private val dir: File) {
    val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    init { dir.mkdirs() }

    fun <T> read(name: String, serializer: KSerializer<T>): T? {
        val f = File(dir, name)
        if (!f.exists()) return null
        return try { json.decodeFromString(serializer, f.readText()) } catch (e: Exception) { null }
    }

    @Synchronized
    fun <T> write(name: String, serializer: KSerializer<T>, value: T) {
        val tmp = File(dir, "$name.tmp")
        tmp.writeText(json.encodeToString(serializer, value))
        val target = File(dir, name)
        if (!tmp.renameTo(target)) {
            target.delete()
            tmp.renameTo(target)
        }
    }

    fun delete(name: String) { File(dir, name).delete() }
    fun exists(name: String) = File(dir, name).exists()
}

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Serializable
data class Settings(
    /** null = follow system language. */
    val lang: Lang? = null,
    val music: Boolean = true,
    val sfx: Boolean = true,
    val volume: Float = 0.7f,
    val haptics: Boolean = true,
    val reduceMotion: Boolean = false,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    /** Show the "pass the device" curtain between human players in local games. */
    val passScreen: Boolean = true,
    val serverUrl: String = "",
    val playerName: String = "",
    val playerColor: Int = 0,
    /** Categories pre-selected in the setup wizard. */
    val defaultCategories: Set<Category> = Category.entries.toSet(),
    val lastAiCount: Int = 2,
    val lastAiLevel: AiLevel = AiLevel.MEDIUM,
    val lastRules: RuleConfig = RuleConfig(),
    val lastLocalNames: List<String> = emptyList(),
)

@Serializable
enum class GameMode { LOCAL, ONLINE, AI }

/** A finished game in the history. */
@Serializable
data class HistoryEntry(
    val timestamp: Long,
    val mode: GameMode,
    val players: List<HistoryPlayer>,
    val rounds: Int,
)

@Serializable
data class HistoryPlayer(
    val name: String,
    val ai: Boolean,
    val score: Int,
    val place: Int,
    val correctPlacements: Int,
    val placements: Int,
    val correctDoubts: Int,
    val doubts: Int,
)

/** Accumulated statistics per player name. */
@Serializable
data class Profile(
    val name: String,
    val ai: Boolean = false,
    val games: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val totalPoints: Int = 0,
    val bestScore: Int = 0,
    val placements: Int = 0,
    val correctPlacements: Int = 0,
    val doubts: Int = 0,
    val correctDoubts: Int = 0,
    val finalResorts: Int = 0,
    val correctFinalResorts: Int = 0,
)

@Serializable
data class StatsData(
    val profiles: Map<String, Profile> = emptyMap(),
    val history: List<HistoryEntry> = emptyList(),
    /** Question ids of recent games, used to avoid repeats. */
    val recentQuestions: List<String> = emptyList(),
)

@Serializable
data class SavedGame(
    val mode: GameMode,
    val state: GameState,
    val savedAt: Long,
)

object StatsLogic {
    const val MAX_HISTORY = 200
    const val MAX_RECENT = 60

    /** Pure function: adds a finished game to the statistics. */
    fun record(data: StatsData, state: GameState, mode: GameMode, now: Long, ranking: List<Triple<Int, de.schaetzit.core.Player, Int>>): StatsData {
        val profiles = data.profiles.toMutableMap()
        val historyPlayers = ranking.map { (place, p, score) ->
            val st = state.stats[p.id] ?: de.schaetzit.core.PlayerGameStats()
            val ai = p.kind == de.schaetzit.core.PlayerKind.AI
            val key = profileKey(p.name, ai)
            val old = profiles[key] ?: Profile(p.name, ai)
            profiles[key] = old.copy(
                games = old.games + 1,
                wins = old.wins + if (place == 1) 1 else 0,
                losses = old.losses + if (place == 1) 0 else 1,
                totalPoints = old.totalPoints + score,
                bestScore = maxOf(old.bestScore, score),
                placements = old.placements + st.placements,
                correctPlacements = old.correctPlacements + st.correctPlacements,
                doubts = old.doubts + st.doubts,
                correctDoubts = old.correctDoubts + st.correctDoubts,
                finalResorts = old.finalResorts + st.finalResorts,
                correctFinalResorts = old.correctFinalResorts + st.correctFinalResorts,
            )
            HistoryPlayer(p.name, ai, score, place, st.correctPlacements, st.placements, st.correctDoubts, st.doubts)
        }
        val entry = HistoryEntry(now, mode, historyPlayers, state.totalRounds)
        val recent = (state.deck + data.recentQuestions).distinct().take(MAX_RECENT)
        return data.copy(
            profiles = profiles,
            history = (listOf(entry) + data.history).take(MAX_HISTORY),
            recentQuestions = recent,
        )
    }

    fun profileKey(name: String, ai: Boolean) = (if (ai) "ai:" else "h:") + name.trim().lowercase()
}

class Repository(dir: File) {
    private val store = JsonStore(dir)

    var settings: Settings = store.read("settings.json", Settings.serializer()) ?: Settings()
        private set
    var stats: StatsData = store.read("stats.json", StatsData.serializer()) ?: StatsData()
        private set

    fun updateSettings(f: (Settings) -> Settings) {
        settings = f(settings)
        store.write("settings.json", Settings.serializer(), settings)
    }

    fun recordGame(state: GameState, mode: GameMode, ranking: List<Triple<Int, de.schaetzit.core.Player, Int>>) {
        stats = StatsLogic.record(stats, state, mode, System.currentTimeMillis(), ranking)
        store.write("stats.json", StatsData.serializer(), stats)
    }

    fun resetStats() {
        stats = StatsData(recentQuestions = stats.recentQuestions)
        store.write("stats.json", StatsData.serializer(), stats)
    }

    fun resetRecentQuestions() {
        stats = stats.copy(recentQuestions = emptyList())
        store.write("stats.json", StatsData.serializer(), stats)
    }

    fun loadSavedGame(): SavedGame? = store.read("savegame.json", SavedGame.serializer())
        ?.takeIf { it.state.phase != de.schaetzit.core.Phase.GAME_OVER }

    fun saveGame(game: SavedGame) = store.write("savegame.json", SavedGame.serializer(), game)
    fun deleteSavedGame() = store.delete("savegame.json")
    fun hasSavedGame() = loadSavedGame() != null

    /** Random token per device, used to reconnect to online rooms. */
    val deviceToken: String by lazy {
        store.read("token.json", String.serializer())
            ?: java.util.UUID.randomUUID().toString().also { store.write("token.json", String.serializer(), it) }
    }

    fun resetAll() {
        store.delete("stats.json"); store.delete("savegame.json"); store.delete("settings.json")
        settings = Settings(); stats = StatsData()
    }
}
