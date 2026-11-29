package de.schaetzit.core

import de.schaetzit.core.TestFixtures.card
import de.schaetzit.core.TestFixtures.players
import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.model.*
import de.schaetzit.core.protocol.Protocol
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class GameEngineTest {
    private val pool = TestFixtures.pool
    private val engine = TestFixtures.engine()

    private fun newGame(n: Int = 3, rules: RuleConfig = RuleConfig(), seed: Long = 1) =
        engine.newGame(GameConfig(players(n), rules = rules, seed = seed), pool)

    private fun GameState.act(a: GameAction) = engine.apply(this, a)
    private fun GameState.me() = currentPlayer.id
    private fun GameState.q() = engine.question(this)!!

    /** Physical setup of a round until the first placement. */
    private fun GameState.setup(): GameState {
        var s = this
        s = s.act(GameAction.DrawCard(s.me()))
        s = s.act(GameAction.FlipHolder(s.me()))
        s = s.act(GameAction.InsertCard(s.me()))
        s = s.act(GameAction.FlipHolder(s.me()))
        s = s.act(GameAction.CloseWindow(s.me()))
        return s.act(GameAction.AdvanceCard(s.me()))
    }

    /** Places [item] at its correct position. */
    private fun GameState.placeCorrect(item: Int): GameState {
        val q = q()
        val pos = (arrangement - item).count { q.before(it, item) }
        return act(GameAction.PlaceBlock(me(), item, pos))
    }

    /** Places [item] at a wrong position (if possible). */
    private fun GameState.placeWrong(item: Int): GameState {
        val q = q()
        val others = arrangement - item
        val correct = others.count { q.before(it, item) }
        val pos = if (correct == 0) others.size else 0
        return act(GameAction.PlaceBlock(me(), item, pos))
    }

    private fun GameState.firstTurnCorrect() = placeCorrect(0).placeCorrect(1).act(GameAction.ConfirmPlacement(me()))
    private fun GameState.firstTurnWrong() = placeCorrect(0).placeWrong(1).act(GameAction.ConfirmPlacement(me()))

    // ------------------------------------------------------------- setup and phases

    @Test fun setupFollowsPhysicalOrder() {
        var s = newGame()
        assertEquals(Phase.DRAW_CARD, s.phase)
        assertFailsWith<RuleViolation> { s.act(GameAction.FlipHolder(s.me())) }
        s = s.act(GameAction.DrawCard(s.me()))
        assertEquals(Phase.FLIP_TO_BACK, s.phase)
        assertEquals(s.deck[0], s.questionId)
        assertEquals(9, s.cardItems.size)
        s = s.act(GameAction.FlipHolder(s.me()))
        assertTrue(s.holderFlipped)
        s = s.act(GameAction.InsertCard(s.me()))
        s = s.act(GameAction.FlipHolder(s.me()))
        assertFalse(s.holderFlipped)
        assertTrue(s.windowOpen, "window is uncovered until the beam is placed")
        assertFailsWith<RuleViolation> { s.act(GameAction.AdvanceCard(s.me())) }
        s = s.act(GameAction.CloseWindow(s.me()))
        s = s.act(GameAction.AdvanceCard(s.me()))
        assertEquals(Phase.PLACE, s.phase)
        assertEquals(2, s.revealed)
        assertEquals(listOf(0, 1), s.pendingItems)
        assertEquals(9, s.itemColors.toSet().size)
    }

    @Test fun onlyCurrentPlayerMayAct() {
        val s = newGame()
        assertFailsWith<RuleViolation> { s.act(GameAction.DrawCard("p1")) }
        assertFailsWith<RuleViolation> { s.act(GameAction.DrawCard("nobody")) }
    }

    /** Every action type in every reachable phase: valid ones change the phase, invalid ones throw RuleViolation – never anything else. */
    @Test fun everyInvalidActionIsRejectedInEveryPhase() {
        val seen = mutableSetOf<Phase>()
        var s = newGame(2, RuleConfig(allowNegativeScore = true))
        val rnd = java.util.Random(4)
        val brain = de.schaetzit.core.ai.AiBrain(engine)
        var guard = 0
        while (s.phase != Phase.GAME_OVER && guard++ < 2000) {
            seen += s.phase
            val me = s.me()
            val all = listOf(
                GameAction.DrawCard(me), GameAction.FlipHolder(me), GameAction.InsertCard(me), GameAction.CloseWindow(me),
                GameAction.AdvanceCard(me), GameAction.PlaceBlock(me, 0, 0), GameAction.PlaceBlock(me, 8, 5), GameAction.PlaceBlock(me, -1, 0),
                GameAction.PlaceBlock(me, 3, 99), GameAction.ConfirmPlacement(me), GameAction.Doubt(me), GameAction.RevealFinal(me), GameAction.PullCard(me),
                GameAction.Doubt("intruder"),
            )
            all.forEach { a ->
                val r = engine.reduce(s, a)
                r.exceptionOrNull()?.let { assertTrue(it is RuleViolation, "unexpected ${it::class} for $a in ${s.phase}") }
            }
            s = s.act(brain.next(s, rnd).action)
        }
        assertEquals(Phase.GAME_OVER, s.phase)
        assertTrue(seen.containsAll(listOf(Phase.DRAW_CARD, Phase.FLIP_TO_BACK, Phase.INSERT_CARD, Phase.FLIP_TO_FRONT, Phase.CLOSE_WINDOW, Phase.REVEAL_FIRST, Phase.PLACE, Phase.DECIDE, Phase.ADVANCE, Phase.ROUND_END)))
    }

    // ------------------------------------------------------------- scoring

    @Test fun waveGivesPreviousPlayerTwoPoints() {
        var s = newGame().setup().firstTurnCorrect()
        assertEquals(Phase.DECIDE, s.phase)
        assertEquals(1, s.current)
        s = s.act(GameAction.AdvanceCard("p1"))
        assertEquals(2, s.scores["p0"]); assertEquals(0, s.scores["p1"])
        assertEquals(Phase.PLACE, s.phase); assertEquals(3, s.revealed); assertEquals(listOf(2), s.pendingItems)
        assertEquals(1, s.stats["p1"]!!.correctWaves)
    }

    @Test fun waveGivesPointsEvenIfOrderIsWrong() {
        var s = newGame().setup().firstTurnWrong()
        s = s.act(GameAction.AdvanceCard("p1"))
        assertEquals(2, s.scores["p0"])
        assertEquals(0, s.stats["p1"]!!.correctWaves)
        assertEquals(1, s.stats["p1"]!!.waves)
    }

    @Test fun justifiedDoubtGivesOnePointAndRequiresCorrection() {
        var s = newGame().setup().firstTurnWrong()
        s = s.act(GameAction.Doubt("p1"))
        assertEquals(Phase.CORRECT_BLOCKS, s.phase)
        assertTrue(s.windowOpen)
        assertEquals(1, s.scores["p1"]); assertEquals(0, s.scores["p0"])
        assertFalse(assertNotNull(s.lastDoubt).orderWasCorrect)
        assertFailsWith<RuleViolation> { s.act(GameAction.CloseWindow("p1")) }
        val target = s.q().correctOrder(s.arrangement)
        s = s.act(GameAction.PlaceBlock("p1", target[0], 0))
        assertTrue(s.q().isCorrect(s.arrangement))
        s = s.act(GameAction.CloseWindow("p1"))
        assertEquals(Phase.ADVANCE, s.phase)
        s = s.act(GameAction.AdvanceCard("p1"))
        assertEquals(Phase.PLACE, s.phase)
    }

    @Test fun unjustifiedDoubtCostsAPointAndRewardsPrevious() {
        var s = newGame(rules = RuleConfig(allowNegativeScore = true)).setup().firstTurnCorrect()
        s = s.act(GameAction.Doubt("p1"))
        assertEquals(Phase.CLOSE_AFTER_WRONG_DOUBT, s.phase)
        assertEquals(-1, s.scores["p1"]); assertEquals(2, s.scores["p0"])
        s = s.act(GameAction.CloseWindow("p1")).act(GameAction.AdvanceCard("p1"))
        assertEquals(Phase.PLACE, s.phase)
    }

    @Test fun scoreIsFlooredAtZeroByDefault() {
        var s = newGame().setup().firstTurnCorrect().act(GameAction.Doubt("p1"))
        assertEquals(0, s.scores["p1"])
        assertEquals(0, s.events.first { it.playerId == "p1" }.delta, "event records the applied delta")
    }

    @Test fun customPointValuesAreUsed() {
        val rules = RuleConfig(pointsWave = 3, pointsCorrectDoubt = 2, pointsWrongDoubt = -2, pointsDoubtedButCorrect = 4, allowNegativeScore = true)
        val a = newGame(rules = rules).setup().firstTurnCorrect().act(GameAction.AdvanceCard("p1"))
        assertEquals(3, a.scores["p0"])
        val b = newGame(rules = rules).setup().firstTurnWrong().act(GameAction.Doubt("p1"))
        assertEquals(2, b.scores["p1"])
        val c = newGame(rules = rules).setup().firstTurnCorrect().act(GameAction.Doubt("p1"))
        assertEquals(-2, c.scores["p1"]); assertEquals(4, c.scores["p0"])
    }

    @Test fun twoPlayersAlternateAndPreviousIsTheOpponent() {
        var s = newGame(2).setup().firstTurnCorrect()
        assertEquals(1, s.current)
        s = s.act(GameAction.AdvanceCard("p1")).placeCorrect(2).act(GameAction.ConfirmPlacement("p1"))
        assertEquals(0, s.current)
        s = s.act(GameAction.AdvanceCard("p0"))
        assertEquals(2, s.scores["p0"]); assertEquals(2, s.scores["p1"])
    }

    @Test fun doubtAtTheFirstPossibleMoment() {
        val s = newGame(2).setup().firstTurnWrong().act(GameAction.Doubt("p1"))
        assertEquals(Phase.CORRECT_BLOCKS, s.phase)
        assertEquals(1, s.scores["p1"])
    }

    @Test fun newPlayerMayOnlyMoveOwnBlock() {
        var s = newGame().setup().firstTurnCorrect().act(GameAction.AdvanceCard("p1"))
        val fixed = s.arrangement.first()
        assertFailsWith<RuleViolation> { s.act(GameAction.PlaceBlock("p1", fixed, 1)) }
        s = s.act(GameAction.PlaceBlock("p1", 2, 0))
        s = s.placeCorrect(2) // may still move own block
        s = s.act(GameAction.ConfirmPlacement("p1"))
        assertEquals(2, s.current)
        assertEquals(1, s.stats["p1"]!!.correctPlacements)
        assertEquals(1, s.stats["p1"]!!.byCategory[Category.CURIOUS]!!.correct)
    }

    @Test fun confirmRequiresAllBlocks() {
        val s = newGame().setup().placeCorrect(0)
        assertFailsWith<RuleViolation> { s.act(GameAction.ConfirmPlacement(s.me())) }
    }

    // ------------------------------------------------------------- final doubt

    private fun playToFinal(start: GameState, lastWrong: Boolean = false): GameState {
        var s = start.setup().firstTurnCorrect()
        while (s.revealed < 9) {
            s = s.act(GameAction.AdvanceCard(s.me()))
            val item = s.pendingItems.single()
            s = (if (lastWrong && item == 8) s.placeWrong(item) else s.placeCorrect(item)).act(GameAction.ConfirmPlacement(s.me()))
        }
        assertTrue(s.isFinalDecision)
        return s
    }

    @Test fun finalWaveEndsRound() {
        var s = playToFinal(newGame())
        val prev = s.players[s.lastPlacer!!].id
        val before = s.scores[prev]!!
        s = s.act(GameAction.AdvanceCard(s.me()))
        assertEquals(Phase.ROUND_END, s.phase)
        assertEquals(before + 2, s.scores[prev])
    }

    @Test fun finalDoubtOnCorrectOrder() {
        var s = playToFinal(newGame(rules = RuleConfig(allowNegativeScore = true)))
        val me = s.me(); val prev = s.players[s.lastPlacer!!].id
        val bm = s.scores[me]!!; val bp = s.scores[prev]!!
        s = s.act(GameAction.Doubt(me))
        assertEquals(Phase.ROUND_END, s.phase)
        assertTrue(s.windowOpen); assertTrue(s.lastDoubt!!.final)
        assertEquals(bm - 1, s.scores[me]); assertEquals(bp + 2, s.scores[prev])
    }

    @Test fun finalDoubtOnWrongOrderWithCorrectResort() {
        var s = playToFinal(newGame(), lastWrong = true)
        val me = s.me()
        val before = s.scores[me]!!
        s = s.act(GameAction.Doubt(me))
        assertEquals(Phase.FINAL_RESORT, s.phase)
        assertFalse(s.windowOpen, "final check is secret")
        assertEquals(before + 1, s.scores[me])
        val target = s.q().correctOrder(s.arrangement)
        while (s.arrangement != target) {
            val i = s.arrangement.indices.first { s.arrangement[it] != target[it] }
            s = s.act(GameAction.PlaceBlock(me, target[i], i))
        }
        s = s.act(GameAction.RevealFinal(me))
        assertEquals(Phase.ROUND_END, s.phase)
        assertEquals(before + 2, s.scores[me])
        assertEquals(1, s.stats[me]!!.correctFinalResorts)
    }

    @Test fun finalResortWithWrongOrderGivesNoExtraPoint() {
        var s = playToFinal(newGame(), lastWrong = true)
        val me = s.me()
        val before = s.scores[me]!!
        s = s.act(GameAction.Doubt(me)).act(GameAction.RevealFinal(me))
        assertEquals(before + 1, s.scores[me])
    }

    @Test fun finalDoubtCanBeDisabled() {
        var s = newGame(rules = RuleConfig(finalDoubt = false)).setup().firstTurnCorrect()
        while (s.phase != Phase.ROUND_END) {
            s = s.act(GameAction.AdvanceCard(s.me()))
            s = s.placeCorrect(s.pendingItems.single()).act(GameAction.ConfirmPlacement(s.me()))
        }
        assertEquals(9, s.arrangement.size)
    }

    // ------------------------------------------------------------- rounds and end

    @Test fun roundsRotateStarterAndGameEnds() {
        var s = newGame(2)
        assertEquals(2, s.totalRounds)
        s = playToFinal(s).let { it.act(GameAction.AdvanceCard(it.me())) }.let { it.act(GameAction.PullCard(it.me())) }
        assertEquals(1, s.round); assertEquals(1, s.starter); assertEquals(1, s.current)
        assertEquals(Phase.DRAW_CARD, s.phase)
        assertTrue(s.cardItems.isEmpty())
        s = playToFinal(s).let { it.act(GameAction.AdvanceCard(it.me())) }.let { it.act(GameAction.PullCard(it.me())) }
        assertEquals(Phase.GAME_OVER, s.phase)
        assertTrue(engine.reduce(s, GameAction.DrawCard(s.me())).isFailure)
        assertEquals(2, s.scoresByRound().size)
    }

    @Test fun nineItemsNeedEightTurnsAfterTheStarter() {
        val s = playToFinal(newGame(5))
        assertEquals(9, s.stats.values.sumOf { it.placements })
    }

    @Test fun rankingSharesPlaces() {
        val s = newGame().copy(scores = mapOf("p0" to 5, "p1" to 5, "p2" to 2))
        assertEquals(listOf(1, 1, 3), engine.ranking(s).map { it.first })
        assertEquals(2, engine.winners(s).size)
    }

    // ------------------------------------------------------------- sorting

    @Test fun ascendingAndDescendingSort() {
        val d = card(order = SortOrder.DESC)
        assertEquals(listOf(8, 3, 0), d.correctOrder(listOf(0, 8, 3)))
        assertTrue(d.isCorrect(listOf(5, 2, 1)))
        assertFalse(d.isCorrect(listOf(1, 2)))
        val a = card()
        assertTrue(a.isCorrect(listOf(0, 4, 8)))
        assertFalse(a.isCorrect(listOf(4, 0)))
    }

    @Test fun tiesAreAcceptedInAnyOrderAndEngineStaysStable() {
        val tie = card(values = listOf(10.0, 10.0, 20.0, 30.0, 40.0, 50.0, 60.0, 70.0, 80.0))
        assertTrue(tie.isCorrect(listOf(0, 1, 2)))
        assertTrue(tie.isCorrect(listOf(1, 0, 2)))
        val e = TestFixtures.engine(listOf(tie) + pool)
        assertTrue(e.relativeCorrect(tie, listOf(1, 0), 0))
    }

    @Test fun dealingIsSeededAndUsesThePool() {
        val big = card("tst-big", poolSize = 12)
        val a = GameEngine.dealItems(big, 7)
        assertEquals(a, GameEngine.dealItems(big, 7))
        assertEquals(9, a.toSet().size)
        assertTrue(a.all { it in 0 until 12 })
        val variants = (1L..20L).map { GameEngine.dealItems(big, it).toSet() }.toSet()
        assertTrue(variants.size > 1, "different games deal different subsets")
        val dealt = big.dealt(a)
        assertEquals(9, dealt.items.size)
    }

    // ------------------------------------------------------------- deck

    @Test fun deckIsSeededNoRepeatsFilteredAndSortedByDifficulty() {
        val mixed = pool.mapIndexed { i, x -> x.copy(difficulty = 1 + i % 3, category = if (i % 2 == 0) Category.SPORT else Category.FOOD) }
        val cfg = GameConfig(players(3), seed = 7, categories = setOf(Category.SPORT), difficulties = setOf(1, 2))
        val deck = GameEngine.buildDeck(mixed, cfg, 6)
        assertEquals(deck, GameEngine.buildDeck(mixed, cfg, 6), "same seed, same deck")
        assertNotEquals(deck, GameEngine.buildDeck(mixed, cfg.copy(seed = 8), 6).also { })
        assertEquals(deck.size, deck.toSet().size)
        val qs = deck.map { id -> mixed.first { it.id == id } }
        assertTrue(qs.all { it.category == Category.SPORT && it.difficulty in setOf(1, 2) })
        assertEquals(qs.map { it.difficulty }.sorted(), qs.map { it.difficulty })
        val recent = setOf(deck[0], deck[1])
        assertTrue(GameEngine.buildDeck(mixed, cfg, 3, recent).none { it in recent })
    }

    @Test fun emptyOrTooSmallStackIsRejectedUpFront() {
        val cfg = GameConfig(players(5), rules = RuleConfig(cycles = 5), categories = setOf(Category.CURIOUS))
        assertTrue("not_enough_questions" in GameEngine.validateConfig(cfg, pool.take(10)))
        assertFailsWith<RuleViolation> { engine.newGame(cfg, pool.take(10)) }
    }

    // ------------------------------------------------------------- configuration

    @Test fun configValidation() {
        assertTrue("too_few_players" in GameEngine.validateConfig(GameConfig(players(1)), pool))
        assertTrue("too_many_players" in GameEngine.validateConfig(GameConfig(players(6)), pool))
        assertTrue("duplicate_names" in GameEngine.validateConfig(GameConfig(listOf(Player("a", "Anna", 0), Player("b", "anna ", 1))), pool))
        assertTrue("duplicate_colors" in GameEngine.validateConfig(GameConfig(listOf(Player("a", "A", 0), Player("b", "B", 0))), pool))
        assertTrue("empty_name" in GameEngine.validateConfig(GameConfig(listOf(Player("a", " ", 0), Player("b", "B", 1))), pool))
        assertTrue("no_categories" in GameEngine.validateConfig(GameConfig(players(2), categories = emptySet()), pool))
        assertTrue("bad_starter" in GameEngine.validateConfig(GameConfig(players(2), firstStarter = 4), pool))
        assertTrue(GameEngine.validateConfig(GameConfig(players(5)), pool).isEmpty())
    }

    @Test fun ruleConfigBounds() {
        assertTrue(RuleConfig().problems().isEmpty())
        assertTrue("bad_cycles" in RuleConfig(cycles = 0).problems())
        assertTrue("bad_cycles" in RuleConfig(cycles = 6).problems())
        assertTrue("bad_points" in RuleConfig(pointsWave = 9).problems())
        assertTrue("bad_points" in RuleConfig(pointsWrongDoubt = 1).problems())
    }

    // ------------------------------------------------------------- serialisation

    @Test fun stateSerializationRoundTripInEveryPhase() {
        var s = newGame(3)
        val brain = de.schaetzit.core.ai.AiBrain(engine)
        val rnd = java.util.Random(9)
        while (s.phase != Phase.GAME_OVER) {
            assertEquals(s, Protocol.decodeState(Protocol.encodeState(s)))
            s = s.act(brain.next(s, rnd).action)
        }
        assertEquals(s, Protocol.decodeState(Protocol.encodeState(s)))
    }

    @Test fun versionIncreasesWithEachAction() {
        val s = newGame()
        assertEquals(s.version + 1, s.act(GameAction.DrawCard(s.me())).version)
    }
}
