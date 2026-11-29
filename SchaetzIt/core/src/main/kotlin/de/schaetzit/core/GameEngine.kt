package de.schaetzit.core

import kotlin.random.Random

/**
 * Pure rules engine. All functions return a new [GameState]; nothing is mutated.
 * Rules follow the printed rulebook of "Schätz it – if you can!" (moses. Verlag).
 */
class GameEngine(private val lookup: (String) -> Question) {

    companion object {
        /**
         * Builds the question stack. Unused questions are preferred; the stack is sorted by
         * difficulty (easy first), like the pre-sorted original stack.
         */
        fun buildDeck(
            pool: List<Question>,
            config: GameConfig,
            rounds: Int,
            recentlyUsed: Set<String> = emptySet(),
        ): List<String> {
            val rnd = Random(config.seed)
            val candidates = pool.filter { it.category in config.categories && it.difficulty in config.difficulties }
            require(candidates.size >= rounds) { "Not enough questions: ${candidates.size} < $rounds" }
            val fresh = candidates.filter { it.id !in recentlyUsed }.shuffled(rnd)
            val old = candidates.filter { it.id in recentlyUsed }.shuffled(rnd)
            return (fresh + old).take(rounds).sortedBy { it.difficulty }.map { it.id }
        }

        fun availableQuestions(pool: List<Question>, categories: Set<Category>, difficulties: Set<Int>) =
            pool.count { it.category in categories && it.difficulty in difficulties }

        fun validateConfig(config: GameConfig, pool: List<Question>): List<String> {
            val errors = mutableListOf<String>()
            val n = config.players.size
            if (n < RuleConfig.MIN_PLAYERS) errors += "too_few_players"
            if (n > RuleConfig.MAX_PLAYERS) errors += "too_many_players"
            if (config.players.map { it.id }.toSet().size != n) errors += "duplicate_ids"
            if (config.players.any { it.name.isBlank() }) errors += "empty_name"
            if (config.players.map { it.name.trim().lowercase() }.toSet().size != n) errors += "duplicate_names"
            if (config.categories.isEmpty()) errors += "no_categories"
            if (config.difficulties.isEmpty()) errors += "no_difficulty"
            if (config.rules.cycles !in 1..5) errors += "bad_cycles"
            if (config.firstStarter !in 0 until maxOf(n, 1)) errors += "bad_starter"
            if (availableQuestions(pool, config.categories, config.difficulties) < n * config.rules.cycles)
                errors += "not_enough_questions"
            return errors
        }

        /** Random colour assignment for the nine items of a card, stable per card id. */
        fun colorsFor(questionId: String, seed: Long): List<Int> =
            BlockColor.entries.indices.shuffled(Random(questionId.hashCode().toLong() xor seed))
    }

    fun newGame(config: GameConfig, pool: List<Question>, recentlyUsed: Set<String> = emptySet()): GameState {
        val problems = validateConfig(config, pool)
        if (problems.isNotEmpty()) throw RuleViolation("invalid config: $problems")
        val rounds = config.players.size * config.rules.cycles
        val deck = buildDeck(pool, config, rounds, recentlyUsed)
        return GameState(
            config = config,
            deck = deck,
            scores = config.players.associate { it.id to 0 },
            totalRounds = rounds,
            starter = config.firstStarter,
            current = config.firstStarter,
            stats = config.players.associate { it.id to PlayerGameStats() },
        )
    }

    fun question(state: GameState): Question? = state.questionId?.let(lookup)

    /** Returns null if [action] is allowed, otherwise a reason. */
    fun check(state: GameState, action: GameAction): String? =
        try { apply(state, action); null } catch (e: RuleViolation) { e.message }

    fun apply(state: GameState, action: GameAction): GameState {
        if (state.phase == Phase.GAME_OVER) throw RuleViolation("game over")
        if (action.playerId != state.currentPlayer.id) throw RuleViolation("not your turn")
        val next = when (state.phase) {
            Phase.DRAW_CARD -> expect<GameAction.DrawCard>(action) {
                val id = state.deck[state.round]
                state.copy(
                    phase = Phase.FLIP_TO_BACK,
                    questionId = id,
                    itemColors = colorsFor(id, state.config.seed),
                )
            }
            Phase.FLIP_TO_BACK -> expect<GameAction.FlipHolder>(action) {
                state.copy(phase = Phase.INSERT_CARD, holderFlipped = true)
            }
            Phase.INSERT_CARD -> expect<GameAction.InsertCard>(action) {
                state.copy(phase = Phase.FLIP_TO_FRONT)
            }
            Phase.FLIP_TO_FRONT -> expect<GameAction.FlipHolder>(action) {
                // The control window is uncovered until the beam is placed.
                state.copy(phase = Phase.CLOSE_WINDOW, holderFlipped = false, windowOpen = true)
            }
            Phase.CLOSE_WINDOW -> expect<GameAction.CloseWindow>(action) {
                state.copy(phase = Phase.REVEAL_FIRST, windowOpen = false)
            }
            Phase.REVEAL_FIRST -> expect<GameAction.AdvanceCard>(action) {
                state.copy(phase = Phase.PLACE, revealed = 2, pendingItems = listOf(0, 1), placedThisTurn = emptyList())
            }
            Phase.PLACE -> place(state, action)
            Phase.DECIDE -> decide(state, action)
            Phase.CORRECT_BLOCKS -> when (action) {
                is GameAction.PlaceBlock -> moveAny(state, action)
                is GameAction.CloseWindow -> {
                    val q = lookup(state.questionId!!)
                    if (!q.isCorrect(state.arrangement)) throw RuleViolation("blocks are not in the correct order yet")
                    state.copy(phase = Phase.ADVANCE, windowOpen = false)
                }
                else -> throw RuleViolation("unexpected ${action::class.simpleName}")
            }
            Phase.CLOSE_AFTER_WRONG_DOUBT -> expect<GameAction.CloseWindow>(action) {
                state.copy(phase = Phase.ADVANCE, windowOpen = false)
            }
            Phase.ADVANCE -> expect<GameAction.AdvanceCard>(action) { revealNext(state) }
            Phase.FINAL_RESORT -> when (action) {
                is GameAction.PlaceBlock -> moveAny(state, action)
                is GameAction.RevealFinal -> {
                    val q = lookup(state.questionId!!)
                    val me = state.currentPlayer.id
                    var s = state.copy(phase = Phase.ROUND_END, windowOpen = true)
                    val ok = q.isCorrect(state.arrangement)
                    s = s.updateStats(me) { it.copy(finalResorts = it.finalResorts + 1, correctFinalResorts = it.correctFinalResorts + if (ok) 1 else 0) }
                    if (ok) s = score(s, me, s.config.rules.pointsFinalResort, ScoreReason.FINAL_RESORT)
                    s
                }
                else -> throw RuleViolation("unexpected ${action::class.simpleName}")
            }
            Phase.ROUND_END -> expect<GameAction.PullCard>(action) { nextRound(state) }
            Phase.GAME_OVER -> throw RuleViolation("game over")
        }
        return next.copy(version = state.version + 1)
    }

    private inline fun <reified T : GameAction> expect(action: GameAction, block: () -> GameState): GameState {
        if (action !is T) throw RuleViolation("expected ${T::class.simpleName}, got ${action::class.simpleName}")
        return block()
    }

    private fun place(state: GameState, action: GameAction): GameState = when (action) {
        is GameAction.PlaceBlock -> {
            val item = action.item
            val movable = item in state.pendingItems || item in state.placedThisTurn
            if (!movable) throw RuleViolation("block $item cannot be moved now")
            val without = state.arrangement - item
            if (action.position !in 0..without.size) throw RuleViolation("bad position")
            val arr = without.toMutableList().apply { add(action.position, item) }
            state.copy(
                arrangement = arr,
                pendingItems = state.pendingItems - item,
                placedThisTurn = if (item in state.placedThisTurn) state.placedThisTurn else state.placedThisTurn + item,
            )
        }
        is GameAction.ConfirmPlacement -> {
            if (state.pendingItems.isNotEmpty()) throw RuleViolation("place all blocks first")
            val q = lookup(state.questionId!!)
            val me = state.currentPlayer.id
            val correctCount = state.placedThisTurn.count { relativeCorrect(q, state.arrangement, it) }
            var s = state.updateStats(me) {
                it.copy(placements = it.placements + state.placedThisTurn.size, correctPlacements = it.correctPlacements + correctCount)
            }
            val n = state.players.size
            s = s.copy(lastPlacer = state.current, current = (state.current + 1) % n, placedThisTurn = emptyList())
            if (state.revealed == Question.CARD_SIZE && !state.config.rules.finalDoubt) {
                s.copy(phase = Phase.ROUND_END)
            } else s.copy(phase = Phase.DECIDE)
        }
        else -> throw RuleViolation("unexpected ${action::class.simpleName}")
    }

    /** The block of [item] stands correctly relative to all other blocks. */
    fun relativeCorrect(q: Question, arrangement: List<Int>, item: Int): Boolean {
        val pos = arrangement.indexOf(item)
        return arrangement.withIndex().all { (i, other) ->
            when {
                i < pos -> q.before(other, item)
                i > pos -> q.before(item, other)
                else -> true
            }
        }
    }

    private fun decide(state: GameState, action: GameAction): GameState {
        val q = lookup(state.questionId!!)
        val me = state.currentPlayer.id
        val prev = state.players[state.lastPlacer!!].id
        val rules = state.config.rules
        val final = state.revealed == Question.CARD_SIZE
        return when (action) {
            is GameAction.AdvanceCard -> {
                // "Alles korrekt!" – previous player gets two points, the window stays closed.
                var s = score(state, prev, rules.pointsWave, ScoreReason.WAVED)
                s = s.updateStats(me) { it.copy(waves = it.waves + 1) }
                if (final) s.copy(phase = Phase.ROUND_END) else revealNext(s)
            }
            is GameAction.Doubt -> {
                val correct = q.isCorrect(state.arrangement)
                val seq = state.events.size
                var s = state.copy(lastDoubt = DoubtResult(me, prev, correct, final, seq))
                s = s.updateStats(me) { it.copy(doubts = it.doubts + 1, correctDoubts = it.correctDoubts + if (correct) 0 else 1) }
                if (correct) {
                    s = score(s, me, rules.pointsWrongDoubt, ScoreReason.WRONG_DOUBT)
                    s = score(s, prev, rules.pointsDoubtedButCorrect, ScoreReason.DOUBTED_BUT_CORRECT)
                    if (final) s.copy(phase = Phase.ROUND_END, windowOpen = true)
                    else s.copy(phase = Phase.CLOSE_AFTER_WRONG_DOUBT, windowOpen = true)
                } else {
                    s = score(s, me, rules.pointsCorrectDoubt, ScoreReason.CORRECT_DOUBT)
                    // Final doubt: the doubted person checks secretly; the window stays closed.
                    if (final) s.copy(phase = Phase.FINAL_RESORT, windowOpen = false)
                    else s.copy(phase = Phase.CORRECT_BLOCKS, windowOpen = true)
                }
            }
            else -> throw RuleViolation("unexpected ${action::class.simpleName}")
        }
    }

    private fun moveAny(state: GameState, action: GameAction.PlaceBlock): GameState {
        if (action.item !in state.arrangement) throw RuleViolation("block not on the board")
        val without = state.arrangement - action.item
        if (action.position !in 0..without.size) throw RuleViolation("bad position")
        return state.copy(arrangement = without.toMutableList().apply { add(action.position, action.item) })
    }

    private fun revealNext(state: GameState): GameState {
        val nextItem = state.revealed
        return state.copy(
            phase = Phase.PLACE,
            revealed = state.revealed + 1,
            pendingItems = listOf(nextItem),
            placedThisTurn = emptyList(),
        )
    }

    private fun nextRound(state: GameState): GameState {
        val round = state.round + 1
        if (round >= state.totalRounds) {
            return state.copy(phase = Phase.GAME_OVER, round = round)
        }
        val starter = (state.starter + 1) % state.players.size
        return state.copy(
            round = round, starter = starter, current = starter, phase = Phase.DRAW_CARD,
            questionId = null, revealed = 0, arrangement = emptyList(), pendingItems = emptyList(),
            placedThisTurn = emptyList(), lastPlacer = null, windowOpen = false, holderFlipped = false,
            lastDoubt = null, itemColors = emptyList(),
        )
    }

    private fun score(state: GameState, playerId: String, delta: Int, reason: ScoreReason): GameState {
        val old = state.scores.getValue(playerId)
        val newScore = if (state.config.rules.allowNegativeScore) old + delta else maxOf(0, old + delta)
        val event = ScoreEvent(playerId, newScore - old, reason, state.round, state.events.size)
        return state.copy(scores = state.scores + (playerId to newScore), events = state.events + event)
    }

    private fun GameState.updateStats(id: String, f: (PlayerGameStats) -> PlayerGameStats) =
        copy(stats = stats + (id to f(stats[id] ?: PlayerGameStats())))

    /** Players with the highest score (shared victory is possible). */
    fun winners(state: GameState): List<Player> {
        val best = state.scores.values.maxOrNull() ?: return emptyList()
        return state.players.filter { state.scores[it.id] == best }
    }

    /** Ranking with shared places: (place, player, score). */
    fun ranking(state: GameState): List<Triple<Int, Player, Int>> {
        val sorted = state.players.sortedByDescending { state.scores[it.id] ?: 0 }
        var place = 0
        var lastScore: Int? = null
        return sorted.mapIndexed { i, p ->
            val sc = state.scores[p.id] ?: 0
            if (sc != lastScore) { place = i + 1; lastScore = sc }
            Triple(place, p, sc)
        }
    }
}
