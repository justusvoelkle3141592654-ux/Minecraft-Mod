package de.schaetzit.app.data

import de.schaetzit.core.model.AiLevel
import de.schaetzit.core.model.Category
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.Lang
import de.schaetzit.core.model.Phase
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.RuleConfig
import de.schaetzit.core.questions.QuestionDatabase
import de.schaetzit.core.stats.GameMode
import de.schaetzit.core.stats.StatsData
import de.schaetzit.core.stats.StatsLogic
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Small JSON file store with atomic writes (write temp file, then rename).
 *
 * Decision (documented in docs/ARCHITECTURE.md): plain JSON files instead of DataStore/Room.
 * The data are a handful of small documents that are always read and written as a whole;
 * kotlinx.serialization is already used for the game state and the network protocol, so the
 * same classes are stored without a second mapping layer. Files live in the app's private
 * storage and survive app restarts, process death and app updates.
 */
class JsonStore(private val dir: File) {
    val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    init { dir.mkdirs() }

    fun <T> read(name: String, serializer: KSerializer<T>): T? {
        val f = File(dir, name)
        if (!f.exists()) return null
        return try { json.decodeFromString(serializer, f.readText()) } catch (e: Exception) { null }
    }

    fun raw(name: String): String? = File(dir, name).takeIf { it.exists() }?.readText()

    @Synchronized
    fun <T> write(name: String, serializer: KSerializer<T>, value: T) = writeRaw(name, json.encodeToString(serializer, value))

    @Synchronized
    fun writeRaw(name: String, text: String) {
        val tmp = File(dir, "$name.tmp")
        tmp.writeText(text)
        val target = File(dir, name)
        if (!tmp.renameTo(target)) { target.delete(); tmp.renameTo(target) }
    }

    fun delete(name: String) { File(dir, name).delete() }
}

@Serializable
enum class ThemeMode { SYSTEM, LIGHT, DARK }

@Serializable
data class Settings(
    /** null = follow system language. */
    val lang: Lang? = null,
    val music: Boolean = true,
    val sfx: Boolean = true,
    /** Master volume 0..1. */
    val volume: Float = 0.8f,
    val musicVolume: Float = 0.5f,
    val sfxVolume: Float = 0.9f,
    val haptics: Boolean = true,
    val reduceMotion: Boolean = false,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    /** Show the "pass the device" screen between human players in local games. */
    val passScreen: Boolean = true,
    val serverUrl: String = "",
    /** The privacy note for online games was shown and accepted. */
    val onlinePrivacyAccepted: Boolean = false,
    val playerName: String = "",
    val playerColor: Int = 0,
    /** Accessibility: visible alternative controls (buttons) for the gestures. */
    val altControls: Boolean = false,
    /** Accessibility: larger touch targets on the board. */
    val largeTargets: Boolean = false,
    /** Accessibility: additional text scaling (1.0 = system default). */
    val textScale: Float = 1.0f,
    /** Categories pre-selected in the setup wizard. */
    val defaultCategories: Set<Category> = Category.entries.toSet(),
    /** Last used wizard values (pre-filled next time). */
    val lastAiCount: Int = 2,
    val lastAiLevel: AiLevel = AiLevel.MEDIUM,
    val lastRules: RuleConfig = RuleConfig(),
    val lastDifficulties: Set<Int> = setOf(1, 2, 3),
    val lastLocalPlayers: List<Player> = emptyList(),
    val lastAiPlayers: List<Player> = emptyList(),
    val lastMode: GameMode = GameMode.AI,
    /** Design world and personalisation (V3). */
    val design: DesignSettings = DesignSettings(),
    /** Animation level and individual effects (V3). */
    val anim: AnimSettings = AnimSettings(),
    /** Sorting and play comfort (V3). */
    val play: PlaySettings = PlaySettings(),
)

@Serializable
data class SavedGame(
    val mode: GameMode,
    val state: GameState,
    val savedAt: Long,
    val schemaVersion: Int = SCHEMA_VERSION,
) {
    companion object {
        /** Increase when GameState changes incompatibly; older saves are then discarded with a notice. */
        const val SCHEMA_VERSION = 2
    }
}

/** Exported user data (settings + statistics). */
@Serializable
data class ExportData(val format: String = "schaetzit-export", val version: Int = 1, val settings: Settings, val stats: StatsData)

/** Maps settings of older versions onto the current model (V2 "reduce animations" → V3 level). */
fun migrate(s: Settings): Settings =
    if (s.reduceMotion) s.copy(reduceMotion = false, anim = s.anim.copy(level = AnimLevel.REDUCED)) else s

class Repository(dir: File) {
    private val store = JsonStore(dir)

    var settings: Settings = migrate(store.read("settings.json", Settings.serializer()) ?: Settings())
        private set
    var stats: StatsData = store.read("stats.json", StatsData.serializer()) ?: StatsData()
        private set

    /** Set when an incompatible old save game was discarded (shown once in the menu). */
    var discardedOldSave = false
        private set

    fun updateSettings(f: (Settings) -> Settings) {
        settings = f(settings)
        store.write("settings.json", Settings.serializer(), settings)
    }

    fun recordGame(state: GameState, mode: GameMode, ranking: List<Triple<Int, Player, Int>>) {
        stats = StatsLogic.record(stats, state, mode, System.currentTimeMillis(), ranking) { id -> QuestionDatabase.byId(id)?.category }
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

    /** Loads the save game; incompatible or unreadable saves are discarded (never a crash). */
    fun loadSavedGame(): SavedGame? {
        val raw = store.raw("savegame.json") ?: return null
        val save = try { store.json.decodeFromString(SavedGame.serializer(), raw) } catch (e: Exception) { null }
        if (save == null || save.schemaVersion != SavedGame.SCHEMA_VERSION || save.state.questionId?.let { QuestionDatabase.byId(it) == null } == true ||
            save.state.deck.any { QuestionDatabase.byId(it) == null }) {
            store.delete("savegame.json")
            discardedOldSave = true
            return null
        }
        return save.takeIf { it.state.phase != Phase.GAME_OVER }
    }

    fun saveGame(game: SavedGame) = store.write("savegame.json", SavedGame.serializer(), game)
    fun deleteSavedGame() = store.delete("savegame.json")
    fun hasSavedGame() = loadSavedGame() != null
    fun acknowledgeDiscardNotice() { discardedOldSave = false }

    /** Random token per device, used to reconnect to online rooms. */
    val deviceToken: String by lazy {
        store.read("token.json", String.serializer())
            ?: java.util.UUID.randomUUID().toString().also { store.write("token.json", String.serializer(), it) }
    }

    fun exportJson(): String = store.json.encodeToString(ExportData.serializer(), ExportData(settings = settings, stats = stats))

    /** Imports settings and statistics; returns false if the text is not a valid export. */
    fun importJson(text: String): Boolean {
        val data = try { store.json.decodeFromString(ExportData.serializer(), text) } catch (e: Exception) { return false }
        if (data.format != "schaetzit-export") return false
        settings = migrate(data.settings); stats = data.stats
        store.write("settings.json", Settings.serializer(), settings)
        store.write("stats.json", StatsData.serializer(), stats)
        return true
    }
}
