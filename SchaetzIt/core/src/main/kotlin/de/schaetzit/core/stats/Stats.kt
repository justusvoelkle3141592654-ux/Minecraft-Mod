package de.schaetzit.core.stats

import de.schaetzit.core.model.Category
import de.schaetzit.core.model.CategoryStat
import de.schaetzit.core.model.GameState
import de.schaetzit.core.model.Player
import de.schaetzit.core.model.PlayerGameStats
import de.schaetzit.core.model.PlayerKind
import kotlinx.serialization.Serializable

@Serializable
enum class GameMode { LOCAL, ONLINE, AI }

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
    /** Score after each round. */
    val roundScores: List<Int> = emptyList(),
)

/** A finished game in the history. */
@Serializable
data class HistoryEntry(
    val timestamp: Long,
    val mode: GameMode,
    val players: List<HistoryPlayer>,
    val rounds: Int,
    val durationSeconds: Long = 0,
    val categories: List<Category> = emptyList(),
)

/** Accumulated statistics per player name (profile). */
@Serializable
data class Profile(
    val name: String,
    val ai: Boolean = false,
    val games: Int = 0,
    val wins: Int = 0,
    /** Shared first place. */
    val draws: Int = 0,
    val losses: Int = 0,
    val totalPoints: Int = 0,
    val bestScore: Int = 0,
    val placements: Int = 0,
    val correctPlacements: Int = 0,
    val doubts: Int = 0,
    val correctDoubts: Int = 0,
    val waves: Int = 0,
    val correctWaves: Int = 0,
    val finalResorts: Int = 0,
    val correctFinalResorts: Int = 0,
    val byCategory: Map<Category, CategoryStat> = emptyMap(),
) {
    val averagePoints: Double get() = if (games == 0) 0.0 else totalPoints.toDouble() / games
    val failedDoubts: Int get() = doubts - correctDoubts
    val wrongPlacements: Int get() = placements - correctPlacements
    fun rate(part: Int, whole: Int): Double = if (whole == 0) 0.0 else part.toDouble() / whole
}

@Serializable
data class StatsData(
    val version: Int = 2,
    val profiles: Map<String, Profile> = emptyMap(),
    val history: List<HistoryEntry> = emptyList(),
    /** Question ids of recent games, used to avoid repeats. */
    val recentQuestions: List<String> = emptyList(),
)

/** Filter for the statistics screen. */
data class StatsFilter(val sinceMillis: Long = 0, val mode: GameMode? = null)

object StatsLogic {
    const val MAX_HISTORY = 300
    const val MAX_RECENT = 120

    fun profileKey(name: String, ai: Boolean) = (if (ai) "ai:" else "h:") + name.trim().lowercase()

    /** Pure function: adds a finished game to the statistics. */
    fun record(
        data: StatsData,
        state: GameState,
        mode: GameMode,
        now: Long,
        ranking: List<Triple<Int, Player, Int>>,
        categoryOf: (String) -> Category?,
    ): StatsData {
        val profiles = data.profiles.toMutableMap()
        val winners = ranking.count { it.first == 1 }
        val byRound = state.scoresByRound()
        val historyPlayers = ranking.map { (place, p, score) ->
            val st = state.stats[p.id] ?: PlayerGameStats()
            val ai = p.kind == PlayerKind.AI
            val key = profileKey(p.name, ai)
            profiles[key] = addGame(profiles[key] ?: Profile(p.name.trim(), ai), st, place, score, winners)
            HistoryPlayer(p.name, ai, score, place, st.correctPlacements, st.placements, st.correctDoubts, st.doubts, byRound.map { it[p.id] ?: 0 })
        }
        val duration = if (state.config.createdAt > 0) ((now - state.config.createdAt) / 1000).coerceAtLeast(0) else 0
        val entry = HistoryEntry(now, mode, historyPlayers, state.totalRounds, duration, state.deck.mapNotNull(categoryOf).distinct())
        val recent = (state.deck + data.recentQuestions).distinct().take(MAX_RECENT)
        return data.copy(profiles = profiles, history = (listOf(entry) + data.history).take(MAX_HISTORY), recentQuestions = recent)
    }

    private fun addGame(old: Profile, st: PlayerGameStats, place: Int, score: Int, winners: Int): Profile {
        val merged = old.byCategory.toMutableMap()
        st.byCategory.forEach { (c, v) ->
            val o = merged[c] ?: CategoryStat()
            merged[c] = CategoryStat(o.placements + v.placements, o.correct + v.correct)
        }
        return old.copy(
            games = old.games + 1,
            wins = old.wins + if (place == 1 && winners == 1) 1 else 0,
            draws = old.draws + if (place == 1 && winners > 1) 1 else 0,
            losses = old.losses + if (place == 1) 0 else 1,
            totalPoints = old.totalPoints + score,
            bestScore = maxOf(old.bestScore, score),
            placements = old.placements + st.placements,
            correctPlacements = old.correctPlacements + st.correctPlacements,
            doubts = old.doubts + st.doubts,
            correctDoubts = old.correctDoubts + st.correctDoubts,
            waves = old.waves + st.waves,
            correctWaves = old.correctWaves + st.correctWaves,
            finalResorts = old.finalResorts + st.finalResorts,
            correctFinalResorts = old.correctFinalResorts + st.correctFinalResorts,
            byCategory = merged,
        )
    }

    fun filterHistory(data: StatsData, filter: StatsFilter): List<HistoryEntry> =
        data.history.filter { it.timestamp >= filter.sinceMillis && (filter.mode == null || it.mode == filter.mode) }

    /** Profiles recomputed from the (filtered) history (category details are only in the full profiles). */
    fun profilesFrom(history: List<HistoryEntry>): List<Profile> {
        val map = LinkedHashMap<String, Profile>()
        history.forEach { e ->
            val winners = e.players.count { it.place == 1 }
            e.players.forEach { hp ->
                val key = profileKey(hp.name, hp.ai)
                val o = map[key] ?: Profile(hp.name, hp.ai)
                map[key] = o.copy(
                    games = o.games + 1,
                    wins = o.wins + if (hp.place == 1 && winners == 1) 1 else 0,
                    draws = o.draws + if (hp.place == 1 && winners > 1) 1 else 0,
                    losses = o.losses + if (hp.place == 1) 0 else 1,
                    totalPoints = o.totalPoints + hp.score,
                    bestScore = maxOf(o.bestScore, hp.score),
                    placements = o.placements + hp.placements,
                    correctPlacements = o.correctPlacements + hp.correctPlacements,
                    doubts = o.doubts + hp.doubts,
                    correctDoubts = o.correctDoubts + hp.correctDoubts,
                )
            }
        }
        return map.values.toList()
    }

    /** Top results (score) over all games: (name, score, timestamp). */
    fun topScores(history: List<HistoryEntry>, n: Int = 10): List<Triple<String, Int, Long>> =
        history.flatMap { e -> e.players.filter { !it.ai }.map { Triple(it.name, it.score, e.timestamp) } }
            .sortedWith(compareByDescending<Triple<String, Int, Long>> { it.second }.thenBy { it.third }).take(n)

    fun leaderboard(profiles: Collection<Profile>): List<Profile> =
        profiles.sortedWith(compareByDescending<Profile> { it.wins }.thenByDescending { it.draws }.thenByDescending { it.totalPoints })
}
