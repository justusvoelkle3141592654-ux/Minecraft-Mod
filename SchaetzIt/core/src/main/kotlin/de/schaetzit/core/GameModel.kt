package de.schaetzit.core

import kotlinx.serialization.Serializable

/** The nine coloured blocks. Each item on a card is linked to one block colour. */
enum class BlockColor(val argb: Long, val symbol: BlockSymbol) {
    CORAL(0xFFFF5A5F, BlockSymbol.CIRCLE),
    SUN(0xFFFFC93C, BlockSymbol.TRIANGLE),
    MINT(0xFF2BD9A6, BlockSymbol.SQUARE),
    SKY(0xFF3FA9FF, BlockSymbol.DIAMOND),
    GRAPE(0xFF9B5DE5, BlockSymbol.STAR),
    TANGERINE(0xFFFF8A2B, BlockSymbol.PLUS),
    BUBBLEGUM(0xFFFF6FC8, BlockSymbol.HEART),
    LIME(0xFFA4E636, BlockSymbol.HEXAGON),
    SLATE(0xFF8A94A6, BlockSymbol.CROSS);
}

enum class BlockSymbol { CIRCLE, TRIANGLE, SQUARE, DIAMOND, STAR, PLUS, HEART, HEXAGON, CROSS }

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
 * Configurable rules. Defaults follow the printed rulebook (moses. Verlag, 2. Auflage 2024).
 * Values marked ASSUMPTION are not specified by the rulebook.
 */
@Serializable
data class RuleConfig(
    /** "Habt ihr alle einmal eine Runde begonnen, endet das Spiel. Natürlich könnt ihr euch auch auf mehr Durchgänge einigen." */
    val cycles: Int = 1,
    /** Optional final doubt after the ninth item ("Ein letztes Mal anzweifeln?"). Rulebook: on. */
    val finalDoubt: Boolean = true,
    /** ASSUMPTION: the score track starts at "Start"; by default nobody can drop below 0. */
    val allowNegativeScore: Boolean = false,
    val pointsWave: Int = 2,
    val pointsCorrectDoubt: Int = 1,
    val pointsWrongDoubt: Int = -1,
    val pointsDoubtedButCorrect: Int = 2,
    val pointsFinalResort: Int = 1,
) {
    companion object {
        const val MIN_PLAYERS = 2
        const val MAX_PLAYERS = 5
    }
}

@Serializable
data class GameConfig(
    val players: List<Player>,
    val rules: RuleConfig = RuleConfig(),
    val categories: Set<Category> = Category.entries.toSet(),
    /** Allowed difficulties (1..3). */
    val difficulties: Set<Int> = setOf(1, 2, 3),
    /** Index of the player who starts the first round ("wer sich zuletzt gehörig verschätzt hat"). */
    val firstStarter: Int = 0,
    val seed: Long = 0L,
)

/** Physical steps and decisions of a round. */
@Serializable
enum class Phase {
    /** Starter must pull the bottom card from the question stack. */
    DRAW_CARD,
    /** Starter must turn the card holder to its back side. */
    FLIP_TO_BACK,
    /** Starter must slide the card from below into the holder. */
    INSERT_CARD,
    /** Starter must turn the card holder to the front again. */
    FLIP_TO_FRONT,
    /** Starter must close the control window with the wooden beam. */
    CLOSE_WINDOW,
    /** Starter pushes the card up until the question and two items are visible. */
    REVEAL_FIRST,
    /** Active player places the new block(s) on the arrow field. */
    PLACE,
    /** Active player decides: doubt (remove the beam) or wave through (push the card on). */
    DECIDE,
    /** Doubt was justified. Doubter must sort the blocks correctly and close the window. */
    CORRECT_BLOCKS,
    /** Doubt was unjustified. Doubter must close the window again. */
    CLOSE_AFTER_WRONG_DOUBT,
    /** After the doubt has been resolved, the active player pushes the card on to the next item. */
    ADVANCE,
    /** Final doubt was justified: doubter may rearrange any blocks, then opens the window. */
    FINAL_RESORT,
    /** Card is complete; it can be pulled out and the values are shown. */
    ROUND_END,
    GAME_OVER,
}

@Serializable
enum class ScoreReason { WAVED, CORRECT_DOUBT, WRONG_DOUBT, DOUBTED_BUT_CORRECT, FINAL_RESORT }

@Serializable
data class ScoreEvent(
    val playerId: String,
    val delta: Int,
    val reason: ScoreReason,
    val round: Int,
    val seq: Int,
)

/** Per-player counters of one game, used for statistics. */
@Serializable
data class PlayerGameStats(
    val placements: Int = 0,
    val correctPlacements: Int = 0,
    val doubts: Int = 0,
    val correctDoubts: Int = 0,
    val waves: Int = 0,
    val finalResorts: Int = 0,
    val correctFinalResorts: Int = 0,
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
    /** Question ids in draw order (index 0 = bottom of the stack = drawn next). */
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
    /** Number of items currently visible on the card (0 before the card is pushed up). */
    val revealed: Int = 0,
    /** Block arrangement on the arrow field: item indices from left to right. */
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
    /** Monotonic counter, increases with each accepted action (used for sync). */
    val version: Int = 0,
    /** Colour assignment item index -> block colour ordinal for the current card. */
    val itemColors: List<Int> = emptyList(),
) {
    val players get() = config.players
    val currentPlayer get() = players[current]
    fun player(id: String) = players.first { it.id == id }
    fun indexOf(id: String) = players.indexOfFirst { it.id == id }

    /** Items that are visible on the card but whose block is not on the arrow field yet. */
    val isFinalDecision get() = phase == Phase.DECIDE && revealed == Question.CARD_SIZE && pendingItems.isEmpty()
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
    /** Place a pending block or move one of this turn's blocks to [position] (0 = leftmost). */
    @Serializable data class PlaceBlock(override val playerId: String, val item: Int, val position: Int) : GameAction
    /** End the placement turn. */
    @Serializable data class ConfirmPlacement(override val playerId: String) : GameAction
    /** Remove the wooden beam: "Ich hege Zweifel!" */
    @Serializable data class Doubt(override val playerId: String) : GameAction
    /** In FINAL_RESORT: open the control window for everyone to check the new order. */
    @Serializable data class RevealFinal(override val playerId: String) : GameAction
    /** Pull the finished card out of the holder; starts the next round or ends the game. */
    @Serializable data class PullCard(override val playerId: String) : GameAction
}

class RuleViolation(message: String) : Exception(message)
