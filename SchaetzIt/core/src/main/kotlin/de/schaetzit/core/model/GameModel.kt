package de.schaetzit.core.model

import kotlinx.serialization.Serializable

/**
 * The nine coloured blocks. Each dealt item of a card is linked to one block.
 * Colour and symbol always belong together (double coding for colour-blind players).
 */
enum class BlockColor(val argb: Long, val symbol: BlockSymbol, val label: L10n) {
    CORAL(0xFFFF5A5F, BlockSymbol.HEART, L10n("Koralle/Herz", "coral/heart")),
    SUN(0xFFFFC93C, BlockSymbol.STAR, L10n("Gelb/Stern", "yellow/star")),
    TURQUOISE(0xFF2EC4B6, BlockSymbol.DROP, L10n("Türkis/Tropfen", "turquoise/drop")),
    SKY(0xFF3FA7FF, BlockSymbol.MOON, L10n("Blau/Mond", "blue/moon")),
    VIOLET(0xFF8E6CFF, BlockSymbol.BOLT, L10n("Violett/Blitz", "violet/bolt")),
    ORANGE(0xFFFF8A2B, BlockSymbol.TRIANGLE, L10n("Orange/Dreieck", "orange/triangle")),
    PINK(0xFFFF6FC8, BlockSymbol.DIAMOND, L10n("Pink/Raute", "pink/diamond")),
    LEAF(0xFF6BBF3F, BlockSymbol.LEAF, L10n("Grün/Blatt", "green/leaf")),
    GRAPHITE(0xFF5D6475, BlockSymbol.CIRCLE, L10n("Grau/Kreis", "grey/circle"));
}

enum class BlockSymbol { HEART, STAR, DROP, MOON, BOLT, TRIANGLE, DIAMOND, LEAF, CIRCLE }

@Serializable
enum class PlayerKind { HUMAN, AI }

@Serializable
enum class AiLevel { EASY, MEDIUM, HARD, EXPERT }

@Serializable
data class Player(
    val id: String,
    val name: String,
    /** Index into the player colour palette of the UI. */
    val color: Int,
    val kind: PlayerKind = PlayerKind.HUMAN,
    val aiPersona: String? = null,
    val aiLevel: AiLevel = AiLevel.MEDIUM,
)

/**
 * Configurable rules. Defaults follow the printed rulebook (moses. Verlag, Art.-Nr. 90152,
 * 2. Auflage 2024). Values marked ANNAHME are not specified by the rulebook (see docs/RULES.md).
 */
@Serializable
data class RuleConfig(
    /** "Habt ihr alle einmal eine Runde begonnen, endet das Spiel. Natürlich könnt ihr euch auch auf mehr Durchgänge einigen." */
    val cycles: Int = 1,
    /** Final doubt after the ninth item ("Ein letztes Mal anzweifeln?"). Rulebook: yes. */
    val finalDoubt: Boolean = true,
    /** ANNAHME: the score track starts at "Start"; by default nobody drops below 0. */
    val allowNegativeScore: Boolean = false,
    /** Wave through: previous player gets these points. Rulebook: 2. */
    val pointsWave: Int = 2,
    /** Justified doubt: doubter gets these points. Rulebook: 1. */
    val pointsCorrectDoubt: Int = 1,
    /** Unjustified doubt: doubter gets these points. Rulebook: −1. */
    val pointsWrongDoubt: Int = -1,
    /** Unjustified doubt: previous player gets these points. Rulebook: 2. */
    val pointsDoubtedButCorrect: Int = 2,
    /** Successful re-sort after the final doubt. Rulebook: 1. */
    val pointsFinalResort: Int = 1,
) {
    fun problems(): List<String> = buildList {
        if (cycles !in 1..MAX_CYCLES) add("bad_cycles")
        listOf(pointsWave, pointsCorrectDoubt, pointsDoubtedButCorrect, pointsFinalResort).forEach { if (it !in 0..5) add("bad_points") }
        if (pointsWrongDoubt !in -5..0) add("bad_points")
    }.distinct()

    companion object {
        const val MIN_PLAYERS = 2
        const val MAX_PLAYERS = 5
        const val MAX_CYCLES = 5
    }
}

@Serializable
data class GameConfig(
    val players: List<Player>,
    val rules: RuleConfig = RuleConfig(),
    val categories: Set<Category> = Category.entries.toSet(),
    /** Allowed difficulties (1..3). All three = "gemischt". */
    val difficulties: Set<Int> = setOf(1, 2, 3),
    /** Index of the player who starts the first round ("wer sich zuletzt gehörig verschätzt hat"). */
    val firstStarter: Int = 0,
    /** All randomness of a game (deck, dealt items, colours) is derived from this seed. */
    val seed: Long = 0L,
    /** Wall clock time of the game start (set by the app; only used for statistics). */
    val createdAt: Long = 0L,
)

/** Physical steps and decisions of a round. */
@Serializable
enum class Phase {
    DRAW_CARD, FLIP_TO_BACK, INSERT_CARD, FLIP_TO_FRONT, CLOSE_WINDOW, REVEAL_FIRST,
    PLACE, DECIDE, CORRECT_BLOCKS, CLOSE_AFTER_WRONG_DOUBT, ADVANCE, FINAL_RESORT,
    ROUND_END, GAME_OVER,
}

@Serializable
enum class ScoreReason { WAVED, CORRECT_DOUBT, WRONG_DOUBT, DOUBTED_BUT_CORRECT, FINAL_RESORT }

@Serializable
data class ScoreEvent(
    val playerId: String,
    /** Points actually applied (may be smaller than the rule value when the score is floored at 0). */
    val delta: Int,
    val reason: ScoreReason,
    val round: Int,
    val seq: Int,
)

@Serializable
data class CategoryStat(val placements: Int = 0, val correct: Int = 0)

/** Per-player counters of one game, used for statistics. */
@Serializable
data class PlayerGameStats(
    val placements: Int = 0,
    val correctPlacements: Int = 0,
    val doubts: Int = 0,
    val correctDoubts: Int = 0,
    val waves: Int = 0,
    /** Waves where the waved row was in fact correct. */
    val correctWaves: Int = 0,
    val finalResorts: Int = 0,
    val correctFinalResorts: Int = 0,
    val byCategory: Map<Category, CategoryStat> = emptyMap(),
)

/** Outcome of the latest doubt (used by the UI for dramatic reveal animations). */
@Serializable
data class DoubtResult(
    val doubterId: String,
    val doubtedId: String,
    val orderWasCorrect: Boolean,
    val final: Boolean,
    val seq: Int,
)

@Serializable
data class GameState(
    val config: GameConfig,
    /** Question ids in draw order (index 0 = bottom of the stack = drawn first). */
    val deck: List<String>,
    val scores: Map<String, Int>,
    /** 0-based round number. */
    val round: Int = 0,
    val totalRounds: Int,
    val starter: Int,
    /** Index of the player whose turn it is. */
    val current: Int,
    val phase: Phase = Phase.DRAW_CARD,
    val questionId: String? = null,
    /** Indices into the question's item pool that were dealt for this card, in reveal order. */
    val cardItems: List<Int> = emptyList(),
    /** Number of items currently visible on the card (0 before the card is pushed up). */
    val revealed: Int = 0,
    /** Block arrangement on the arrow field: dealt item indices (0..8) from left to right. */
    val arrangement: List<Int> = emptyList(),
    /** Items the active player still has to place this turn. */
    val pendingItems: List<Int> = emptyList(),
    /** Items that were placed by the active player during this turn (may still be moved). */
    val placedThisTurn: List<Int> = emptyList(),
    /** Player who made the last placement ("die Person vor dir"). */
    val lastPlacer: Int? = null,
    val windowOpen: Boolean = false,
    /** Holder is turned to its back side. */
    val holderFlipped: Boolean = false,
    val lastDoubt: DoubtResult? = null,
    val events: List<ScoreEvent> = emptyList(),
    val stats: Map<String, PlayerGameStats> = emptyMap(),
    /** Monotonic counter, increases with each accepted action (used for sync and consistency checks). */
    val version: Int = 0,
    /** Colour assignment: dealt item index -> block colour ordinal for the current card. */
    val itemColors: List<Int> = emptyList(),
    /**
     * Items of the current card whose correct relative order was shown to everybody through the
     * open control window after a (non-final) doubt. Public knowledge – the AI may use it.
     */
    val knownOrder: List<Int> = emptyList(),
    /** All doubts of this game in order (public history; used by the AI's opponent model). */
    val doubtLog: List<DoubtResult> = emptyList(),
) {
    val players get() = config.players
    val currentPlayer get() = players[current]
    fun player(id: String) = players.first { it.id == id }
    fun indexOf(id: String) = players.indexOfFirst { it.id == id }

    val isFinalDecision get() = phase == Phase.DECIDE && revealed == Question.CARD_SIZE && pendingItems.isEmpty()

    /** Scores after each round (for "Punkteentwicklung pro Runde"). */
    fun scoresByRound(): List<Map<String, Int>> {
        val result = mutableListOf<Map<String, Int>>()
        val running = players.associate { it.id to 0 }.toMutableMap()
        val lastRound = if (phase == Phase.GAME_OVER) totalRounds - 1 else round
        for (r in 0..lastRound) {
            events.filter { it.round == r }.forEach { running[it.playerId] = (running[it.playerId] ?: 0) + it.delta }
            result += running.toMap()
        }
        return result
    }
}

/** All actions a player can perform. Physical gestures in the UI map 1:1 to these. */
@Serializable
sealed interface GameAction {
    val playerId: String

    @Serializable data class DrawCard(override val playerId: String) : GameAction
    @Serializable data class FlipHolder(override val playerId: String) : GameAction
    @Serializable data class InsertCard(override val playerId: String) : GameAction
    /** Put the wooden beam onto the control window. */
    @Serializable data class CloseWindow(override val playerId: String) : GameAction
    /** Push the card up by one item (also used to reveal the first two items). In DECIDE this means "Alles korrekt!". */
    @Serializable data class AdvanceCard(override val playerId: String) : GameAction
    /** Place a pending block or move a movable block to [position] (0 = leftmost). */
    @Serializable data class PlaceBlock(override val playerId: String, val item: Int, val position: Int) : GameAction
    /** End the placement turn ("Reihe festlegen"). */
    @Serializable data class ConfirmPlacement(override val playerId: String) : GameAction
    /** Remove the wooden beam: "Ich hege Zweifel!" */
    @Serializable data class Doubt(override val playerId: String) : GameAction
    /** In FINAL_RESORT: open the control window for everyone to check the new order. */
    @Serializable data class RevealFinal(override val playerId: String) : GameAction
    /** Pull the finished card out of the holder; starts the next round or ends the game. */
    @Serializable data class PullCard(override val playerId: String) : GameAction
}

class RuleViolation(message: String) : Exception(message)
