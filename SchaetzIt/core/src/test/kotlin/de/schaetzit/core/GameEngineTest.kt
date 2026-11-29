package de.schaetzit.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class GameEngineTest {

    /** Card with values 10..90 where item i has value (i+1)*10, ascending. */
    private val q = Question(
        id = "test", category = Category.CURIOUS, difficulty = 1,
        question = L10n("Test", "Test"), from = L10n("a", "a"), to = L10n("b", "b"),
        order = SortOrder.ASC, unit = L10n("x", "x"),
        items = (0 until 9).map { QuestionItem(L10n("I$it", "I$it"), (it + 1) * 10.0) },
        source = "test",
    )
    private val pool = listOf(q) + (1..9).map { q.copy(id = "test$it") }
    private val engine = GameEngine { id -> pool.first { it.id == id } }

    private fun players(n: Int) = (0 until n).map { Player("p$it", "P$it", it) }

    private fun newGame(n: Int = 3, rules: RuleConfig = RuleConfig()) =
        engine.newGame(GameConfig(players(n), rules = rules, seed = 1), pool)

    private fun GameState.act(a: GameAction) = engine.apply(this, a)
    private fun GameState.me() = currentPlayer.id

    /** Runs the physical setup of a round until the first placement. */
    private fun GameState.setup(): GameState {
        var s = this
        s = s.act(GameAction.DrawCard(s.me()))
        s = s.act(GameAction.FlipHolder(s.me()))
        s = s.act(GameAction.InsertCard(s.me()))
        s = s.act(GameAction.FlipHolder(s.me()))
        s = s.act(GameAction.CloseWindow(s.me()))
        s = s.act(GameAction.AdvanceCard(s.me()))
        return s
    }

    @Test fun setupFollowsPhysicalOrder() {
        var s = newGame()
        assertEquals(Phase.DRAW_CARD, s.phase)
        assertFailsWith<RuleViolation> { s.act(GameAction.FlipHolder(s.me())) }
        s = s.act(GameAction.DrawCard(s.me()))
        assertEquals(Phase.FLIP_TO_BACK, s.phase)
        assertEquals(s.deck[0], s.questionId)
        s = s.act(GameAction.FlipHolder(s.me()))
        assertTrue(s.holderFlipped)
        s = s.act(GameAction.InsertCard(s.me()))
        s = s.act(GameAction.FlipHolder(s.me()))
        assertFalse(s.holderFlipped)
        assertTrue(s.windowOpen, "window is uncovered until the beam is placed")
        // Card cannot be pushed up while the window is open.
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
    }

    @Test fun waveGivesPreviousPlayerTwoPoints() {
        var s = newGame().setup()
        s = s.act(GameAction.PlaceBlock("p0", 1, 0))
        s = s.act(GameAction.PlaceBlock("p0", 0, 0)) // wrong order: 0 before 1? arrangement [0,1]
        assertEquals(listOf(0, 1), s.arrangement)
        assertFailsWith<RuleViolation> { s.act(GameAction.PlaceBlock("p0", 2, 0)) }
        s = s.act(GameAction.ConfirmPlacement("p0"))
        assertEquals(Phase.DECIDE, s.phase)
        assertEquals(1, s.current)
        s = s.act(GameAction.AdvanceCard("p1"))
        assertEquals(2, s.scores["p0"])
        assertEquals(0, s.scores["p1"])
        assertEquals(Phase.PLACE, s.phase)
        assertEquals(3, s.revealed)
        assertEquals(listOf(2), s.pendingItems)
    }

    @Test fun waveGivesPointsEvenIfOrderIsWrong() {
        var s = newGame().setup()
        s = s.act(GameAction.PlaceBlock("p0", 1, 0)).act(GameAction.PlaceBlock("p0", 0, 1))
        assertEquals(listOf(1, 0), s.arrangement)
        s = s.act(GameAction.ConfirmPlacement("p0")).act(GameAction.AdvanceCard("p1"))
        assertEquals(2, s.scores["p0"])
    }

    @Test fun justifiedDoubtGivesOnePointAndRequiresCorrection() {
        var s = newGame().setup()
        s = s.act(GameAction.PlaceBlock("p0", 1, 0)).act(GameAction.PlaceBlock("p0", 0, 1))
        s = s.act(GameAction.ConfirmPlacement("p0"))
        s = s.act(GameAction.Doubt("p1"))
        assertEquals(Phase.CORRECT_BLOCKS, s.phase)
        assertTrue(s.windowOpen)
        assertEquals(1, s.scores["p1"])
        assertEquals(0, s.scores["p0"])
        assertNotNull(s.lastDoubt).let { assertFalse(it.orderWasCorrect) }
        // Window cannot be closed before the order is correct.
        assertFailsWith<RuleViolation> { s.act(GameAction.CloseWindow("p1")) }
        s = s.act(GameAction.PlaceBlock("p1", 0, 0))
        assertEquals(listOf(0, 1), s.arrangement)
        s = s.act(GameAction.CloseWindow("p1"))
        assertEquals(Phase.ADVANCE, s.phase)
        s = s.act(GameAction.AdvanceCard("p1"))
        assertEquals(Phase.PLACE, s.phase)
        assertEquals(listOf(2), s.pendingItems)
    }

    @Test fun unjustifiedDoubtCostsAPoint() {
        var s = newGame(rules = RuleConfig(allowNegativeScore = true)).setup()
        s = s.act(GameAction.PlaceBlock("p0", 0, 0)).act(GameAction.PlaceBlock("p0", 1, 1))
        s = s.act(GameAction.ConfirmPlacement("p0")).act(GameAction.Doubt("p1"))
        assertEquals(Phase.CLOSE_AFTER_WRONG_DOUBT, s.phase)
        assertEquals(-1, s.scores["p1"])
        assertEquals(2, s.scores["p0"])
        s = s.act(GameAction.CloseWindow("p1")).act(GameAction.AdvanceCard("p1"))
        assertEquals(Phase.PLACE, s.phase)
    }

    @Test fun scoreDoesNotDropBelowZeroByDefault() {
        var s = newGame().setup()
        s = s.act(GameAction.PlaceBlock("p0", 0, 0)).act(GameAction.PlaceBlock("p0", 1, 1))
        s = s.act(GameAction.ConfirmPlacement("p0")).act(GameAction.Doubt("p1"))
        assertEquals(0, s.scores["p1"])
    }

    @Test fun newPlayerMayOnlyMoveOwnBlock() {
        var s = newGame().setup()
        s = s.act(GameAction.PlaceBlock("p0", 0, 0)).act(GameAction.PlaceBlock("p0", 1, 1))
        s = s.act(GameAction.ConfirmPlacement("p0")).act(GameAction.AdvanceCard("p1"))
        assertFailsWith<RuleViolation> { s.act(GameAction.PlaceBlock("p1", 0, 1)) }
        s = s.act(GameAction.PlaceBlock("p1", 2, 0))
        s = s.act(GameAction.PlaceBlock("p1", 2, 2)) // may still move own block
        assertEquals(listOf(0, 1, 2), s.arrangement)
        s = s.act(GameAction.ConfirmPlacement("p1"))
        assertEquals(2, s.current)
        assertEquals(1, s.stats["p1"]!!.correctPlacements)
    }

    /** Plays a round where everybody places correctly and waves, up to the final decision. */
    private fun playToFinal(start: GameState): GameState {
        var s = start.setup()
        s = s.act(GameAction.PlaceBlock(s.me(), 0, 0)).act(GameAction.PlaceBlock(s.me(), 1, 1))
        s = s.act(GameAction.ConfirmPlacement(s.me()))
        while (s.revealed < 9) {
            s = s.act(GameAction.AdvanceCard(s.me()))
            val item = s.pendingItems.single()
            s = s.act(GameAction.PlaceBlock(s.me(), item, s.arrangement.size))
            s = s.act(GameAction.ConfirmPlacement(s.me()))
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

    @Test fun finalDoubtOnCorrectOrderEndsRound() {
        var s = playToFinal(newGame(rules = RuleConfig(allowNegativeScore = true)))
        val me = s.me()
        s = s.act(GameAction.Doubt(me))
        assertEquals(Phase.ROUND_END, s.phase)
        assertTrue(s.windowOpen)
        assertTrue(s.lastDoubt!!.final)
    }

    @Test fun finalDoubtOnWrongOrderAllowsResort() {
        var s = newGame().setup()
        s = s.act(GameAction.PlaceBlock(s.me(), 0, 0)).act(GameAction.PlaceBlock(s.me(), 1, 1))
        s = s.act(GameAction.ConfirmPlacement(s.me()))
        while (s.revealed < 9) {
            s = s.act(GameAction.AdvanceCard(s.me()))
            val item = s.pendingItems.single()
            // Last item is placed wrongly at the front.
            val pos = if (item == 8) 0 else s.arrangement.size
            s = s.act(GameAction.PlaceBlock(s.me(), item, pos)).act(GameAction.ConfirmPlacement(s.me()))
        }
        val me = s.me()
        val before = s.scores[me]!!
        s = s.act(GameAction.Doubt(me))
        assertEquals(Phase.FINAL_RESORT, s.phase)
        assertFalse(s.windowOpen, "final check is secret")
        assertEquals(before + 1, s.scores[me])
        s = s.act(GameAction.PlaceBlock(me, 8, 8))
        s = s.act(GameAction.RevealFinal(me))
        assertEquals(Phase.ROUND_END, s.phase)
        assertEquals(before + 2, s.scores[me])
        assertEquals(1, s.stats[me]!!.correctFinalResorts)
    }

    @Test fun finalResortWithWrongOrderGivesNoExtraPoint() {
        var s = newGame().setup()
        s = s.act(GameAction.PlaceBlock(s.me(), 0, 0)).act(GameAction.PlaceBlock(s.me(), 1, 1))
        s = s.act(GameAction.ConfirmPlacement(s.me()))
        while (s.revealed < 9) {
            s = s.act(GameAction.AdvanceCard(s.me()))
            val item = s.pendingItems.single()
            val pos = if (item == 8) 0 else s.arrangement.size
            s = s.act(GameAction.PlaceBlock(s.me(), item, pos)).act(GameAction.ConfirmPlacement(s.me()))
        }
        val me = s.me()
        val before = s.scores[me]!!
        s = s.act(GameAction.Doubt(me)).act(GameAction.RevealFinal(me))
        assertEquals(before + 1, s.scores[me])
    }

    @Test fun finalDoubtCanBeDisabled() {
        var s = newGame(rules = RuleConfig(finalDoubt = false)).setup()
        s = s.act(GameAction.PlaceBlock(s.me(), 0, 0)).act(GameAction.PlaceBlock(s.me(), 1, 1))
        s = s.act(GameAction.ConfirmPlacement(s.me()))
        while (s.phase != Phase.ROUND_END) {
            s = s.act(GameAction.AdvanceCard(s.me()))
            val item = s.pendingItems.single()
            s = s.act(GameAction.PlaceBlock(s.me(), item, s.arrangement.size)).act(GameAction.ConfirmPlacement(s.me()))
        }
        assertEquals(9, s.arrangement.size)
    }

    @Test fun roundsRotateStarterAndGameEnds() {
        var s = newGame(n = 2)
        assertEquals(2, s.totalRounds)
        s = playToFinal(s).let { it.act(GameAction.AdvanceCard(it.me())) }
        s = s.act(GameAction.PullCard(s.me()))
        assertEquals(1, s.round)
        assertEquals(1, s.starter)
        assertEquals(1, s.current)
        assertEquals(Phase.DRAW_CARD, s.phase)
        assertEquals(s.deck[1], s.act(GameAction.DrawCard(s.me())).questionId)
        s = playToFinal(s).let { it.act(GameAction.AdvanceCard(it.me())) }
        s = s.act(GameAction.PullCard(s.me()))
        assertEquals(Phase.GAME_OVER, s.phase)
        assertFailsWith<RuleViolation> { s.act(GameAction.DrawCard(s.me())) }
    }

    @Test fun nineItemsNeedEightTurnsAfterTheStarter() {
        // Starter places two, then seven more turns, each one block.
        val s = playToFinal(newGame(n = 5))
        val placements = s.stats.values.sumOf { it.placements }
        assertEquals(9, placements)
    }

    @Test fun versionIncreasesWithEachAction() {
        val s = newGame()
        val s2 = s.act(GameAction.DrawCard(s.me()))
        assertEquals(s.version + 1, s2.version)
    }

    @Test fun configValidation() {
        assertTrue("too_few_players" in GameEngine.validateConfig(GameConfig(players(1)), pool))
        assertTrue("too_many_players" in GameEngine.validateConfig(GameConfig(players(6)), pool))
        val dup = listOf(Player("a", "Anna", 0), Player("b", "anna", 1))
        assertTrue("duplicate_names" in GameEngine.validateConfig(GameConfig(dup), pool))
        assertTrue(GameEngine.validateConfig(GameConfig(players(5)), pool).isEmpty())
        val tooMany = GameConfig(players(5), rules = RuleConfig(cycles = 3))
        assertTrue("not_enough_questions" in GameEngine.validateConfig(tooMany, pool))
    }

    @Test fun rankingSharesPlaces() {
        val s = newGame().copy(scores = mapOf("p0" to 5, "p1" to 5, "p2" to 2))
        val r = engine.ranking(s)
        assertEquals(listOf(1, 1, 3), r.map { it.first })
        assertEquals(2, engine.winners(s).size)
    }

    @Test fun descendingCardsSortCorrectly() {
        val d = q.copy(order = SortOrder.DESC)
        assertEquals(listOf(8, 3, 0), d.correctOrder(listOf(0, 8, 3)))
        assertTrue(d.isCorrect(listOf(5, 2, 1)))
        assertFalse(d.isCorrect(listOf(1, 2)))
    }

    @Test fun deckPrefersUnusedAndSortsByDifficulty() {
        val mixed = pool.mapIndexed { i, x -> x.copy(difficulty = 3 - i % 3) }
        val cfg = GameConfig(players(3), seed = 7)
        val deck = GameEngine.buildDeck(mixed, cfg, 3, recentlyUsed = setOf("test", "test1", "test2", "test3"))
        assertTrue(deck.none { it in setOf("test", "test1", "test2", "test3") })
        val diffs = deck.map { id -> mixed.first { it.id == id }.difficulty }
        assertEquals(diffs.sorted(), diffs)
    }

    @Test fun stateSerializationRoundTrip() {
        val s = newGame().setup()
        val text = Protocol.encodeState(s)
        assertEquals(s, Protocol.decodeState(text))
    }
}
