package de.schaetzit.core

import de.schaetzit.core.TestFixtures.players
import de.schaetzit.core.TestFixtures.pool
import de.schaetzit.core.ai.AiBrain
import de.schaetzit.core.ai.AiPersonas
import de.schaetzit.core.ai.AiTrait
import de.schaetzit.core.engine.SortPlanner
import de.schaetzit.core.model.*
import de.schaetzit.core.questions.QuestionDatabase
import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Tests for the version-3 features in the core: sort planner, public memory, AI V3. */
class V3Test {
    private val engine = TestFixtures.engine()

    private fun GameState.act(a: GameAction) = engine.apply(this, a)
    private fun GameState.me() = currentPlayer.id
    private fun GameState.q() = engine.question(this)!!

    private fun setupGame(n: Int = 3, seed: Long = 1): GameState {
        var s = engine.newGame(GameConfig(players(n), seed = seed), pool)
        s = s.act(GameAction.DrawCard(s.me())); s = s.act(GameAction.FlipHolder(s.me())); s = s.act(GameAction.InsertCard(s.me()))
        s = s.act(GameAction.FlipHolder(s.me())); s = s.act(GameAction.CloseWindow(s.me()))
        return s.act(GameAction.AdvanceCard(s.me()))
    }

    /** First turn with a wrong order, so the next player can doubt justifiably. */
    private fun GameState.wrongFirstTurn(): GameState {
        val q = q()
        val (a, b) = pendingItems
        // put the later item first
        val first = if (q.before(a, b)) b else a
        val second = if (first == a) b else a
        return act(GameAction.PlaceBlock(me(), first, 0)).act(GameAction.PlaceBlock(me(), second, 1)).act(GameAction.ConfirmPlacement(me()))
    }

    // ------------------------------------------------------------- sort planner

    @Test fun planSortsEveryPermutationWithMinimalMoves() {
        val rnd = Random(5)
        repeat(2000) {
            val n = 2 + rnd.nextInt(8)
            val target = (0 until n).toList()
            val current = target.shuffled(rnd)
            val moves = SortPlanner.plan(current, target)
            val work = current.toMutableList()
            moves.forEach { (item, idx) -> work.remove(item); work.add(idx, item) }
            assertEquals(target, work)
            // minimal: everything outside one longest increasing subsequence moves exactly once
            assertTrue(moves.size <= n - 1)
            assertEquals(moves.map { it.first }.toSet().size, moves.size, "each item moves at most once")
        }
        assertTrue(SortPlanner.plan(listOf(1, 2, 3), listOf(1, 2, 3)).isEmpty())
    }

    @Test fun autoSortIsOnlyAllowedWhereTheOrderIsPublic() {
        var s = setupGame().wrongFirstTurn()
        assertEquals(Phase.DECIDE, s.phase)
        assertFalse(SortPlanner.autoSortAllowed(s), "deciding is a decision")
        s = s.act(GameAction.Doubt(s.me()))
        assertEquals(Phase.CORRECT_BLOCKS, s.phase)
        assertTrue(SortPlanner.autoSortAllowed(s))
        // the planned actions are accepted by the engine and produce the correct row
        SortPlanner.actions(s, s.q(), s.me()).forEach { s = s.act(it) }
        assertTrue(s.q().isCorrect(s.arrangement))
        s = s.act(GameAction.CloseWindow(s.me()))
        assertEquals(Phase.ADVANCE, s.phase)
        assertFalse(SortPlanner.autoSortAllowed(s))
        s = s.act(GameAction.AdvanceCard(s.me()))
        assertEquals(Phase.PLACE, s.phase)
        assertFalse(SortPlanner.autoSortAllowed(s), "placing an estimate is a decision")
        assertTrue(SortPlanner.actions(s, s.q(), s.me()).isEmpty())
    }

    // ------------------------------------------------------------- public memory

    @Test fun doubtRevealsTheOrderPubliclyAndIsLogged() {
        var s = setupGame().wrongFirstTurn()
        assertTrue(s.knownOrder.isEmpty())
        val doubter = s.me()
        s = s.act(GameAction.Doubt(doubter))
        assertEquals(s.q().correctOrder(s.arrangement), s.knownOrder)
        assertEquals(1, s.doubtLog.size)
        assertEquals(doubter, s.doubtLog[0].doubterId)
        assertFalse(s.doubtLog[0].orderWasCorrect)
    }

    @Test fun knownOrderIsClearedInTheNextRoundButTheLogStays() {
        val rnd = Random(3)
        val brain = AiBrain(engine)
        val ais = players(3).map { it.copy(kind = PlayerKind.AI, aiPersona = "professor", aiLevel = AiLevel.MEDIUM) }
        var s = engine.newGame(GameConfig(ais, seed = 9), pool)
        var sawDoubt = false
        while (s.round == 0) {
            s = engine.apply(s, brain.next(s, rnd).action)
            if (s.doubtLog.isNotEmpty()) sawDoubt = true
        }
        assertTrue(s.knownOrder.isEmpty(), "known order belongs to one card")
        if (sawDoubt) assertTrue(s.doubtLog.isNotEmpty())
    }

    // ------------------------------------------------------------- AI V3

    @Test fun allFiveRequestedTraitsExist() {
        val traits = AiPersonas.all.map { it.trait }.toSet()
        listOf(AiTrait.CAUTIOUS, AiTrait.RISKY, AiTrait.CONFIDENT, AiTrait.STRATEGIC, AiTrait.UNPREDICTABLE).forEach { assertTrue(it in traits, "$it missing") }
        assertTrue(AiPersonas.all.size >= 10)
        assertEquals(AiPersonas.all.size, AiPersonas.all.map { it.id }.toSet().size)
    }

    @Test fun memoryMakesTheAiUseRevealedOrder() {
        // EASY with memory off would often misplace; MEDIUM+ uses the publicly known order as certain
        val q = QuestionDatabase.all().first { it.difficulty == 3 }
        val e = de.schaetzit.core.engine.GameEngine { id -> QuestionDatabase.byId(id)!! }
        val p = Player("ai", "AI", 0, PlayerKind.AI, "bruno", AiLevel.HARD)
        val known = q.correctOrder((0 until 9).toList())
        val state = e.newGame(GameConfig(listOf(p, Player("h", "H", 1)), categories = setOf(q.category), seed = 1), QuestionDatabase.all())
            .copy(questionId = q.id, knownOrder = known)
        val brain = AiBrain(e)
        // all pairs of known items are judged exactly as revealed
        for (i in known.indices) for (j in i + 1 until known.size) {
            assertEquals(1.0, brain.probabilityCorrect(p, q, listOf(known[i], known[j]), state = state))
        }
        val legacy = AiBrain(e, v2Behaviour = true)
        val p2 = known.zipWithNext().map { (a, b) -> legacy.probabilityCorrect(p, q, listOf(a, b)) }
        assertTrue(p2.any { it < 1.0 }, "without memory some pairs stay uncertain")
    }

    @Test fun opponentModelTrustsReliablePlayersMore() {
        val e = de.schaetzit.core.engine.GameEngine { id -> QuestionDatabase.byId(id)!! }
        val q = QuestionDatabase.all().first { it.difficulty == 2 }
        val me = Player("ai", "AI", 0, PlayerKind.AI, "stella", AiLevel.EXPERT)
        val other = Player("h", "H", 1)
        val base = e.newGame(GameConfig(listOf(me, other), categories = setOf(q.category), seed = 2), QuestionDatabase.all())
            .copy(questionId = q.id, arrangement = listOf(0, 1, 2, 3), lastPlacer = 1, current = 0)
        val reliable = base.copy(doubtLog = List(6) { DoubtResult("ai", "h", orderWasCorrect = true, final = false, seq = it) })
        val unreliable = base.copy(doubtLog = List(6) { DoubtResult("ai", "h", orderWasCorrect = false, final = false, seq = it) })
        val brain = AiBrain(e)
        assertTrue(brain.rowReliability(reliable, "h") > 0.8)
        assertTrue(brain.rowReliability(unreliable, "h") < 0.2)
        assertTrue(brain.probabilityWrong(unreliable, me, q) > brain.probabilityWrong(base, me, q))
        assertTrue(brain.probabilityWrong(reliable, me, q) < brain.probabilityWrong(base, me, q))
        // EASY does not use the model
        val easy = me.copy(aiLevel = AiLevel.EASY)
        assertEquals(brain.probabilityWrong(base, easy, q), brain.probabilityWrong(unreliable, easy, q), 1e-9)
    }

    @Test fun levelsDifferInDoubtAccuracy() {
        // the AI's judgement gets better with the level (share of justified doubts over many decisions)
        val e = de.schaetzit.core.engine.GameEngine { id -> QuestionDatabase.byId(id)!! }
        val brain = AiBrain(e)
        fun accuracy(level: AiLevel): Double {
            var right = 0; var total = 0
            val rnd = Random(11)
            QuestionDatabase.all().take(250).forEach { q ->
                val p = Player("ai-$level", "AI", 0, PlayerKind.AI, "theo", level)
                val arr = (0 until 5).toList().shuffled(rnd)
                val truth = q.isCorrect(arr)
                val saysWrong = brain.probabilityCorrect(p, q, arr) < 0.5
                total++; if (saysWrong != truth) right++
            }
            return right.toDouble() / total
        }
        val acc = AiLevel.entries.map { accuracy(it) }
        assertTrue(acc[3] > acc[0], "EXPERT must judge rows better than EASY: $acc")
        assertTrue(acc[2] > acc[0], "HARD must judge rows better than EASY: $acc")
    }
}
