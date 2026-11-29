package de.schaetzit.core

import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AiTest {
    private val pool = QuestionDatabase.all()
    private val engine = GameEngine { id -> pool.first { it.id == id } }
    private val brain = AiBrain(engine)

    private fun aiPlayers(level: AiLevel, n: Int) = (0 until n).map {
        Player("ai$it", "AI $it", it, PlayerKind.AI, AiPersonas.all[it % AiPersonas.all.size].id, level)
    }

    private fun playFullGame(players: List<Player>, seed: Long): GameState {
        var s = engine.newGame(GameConfig(players, seed = seed), pool)
        val rnd = Random(seed)
        var steps = 0
        while (s.phase != Phase.GAME_OVER) {
            val d = brain.next(s, rnd)
            s = engine.apply(s, d.action)
            steps++
            check(steps < 10_000) { "AI got stuck in phase ${s.phase}" }
        }
        return s
    }

    @Test fun aiCompletesGamesWithAllPlayerCounts() {
        for (n in 2..5) for (level in AiLevel.entries) {
            val s = playFullGame(aiPlayers(level, n), seed = n * 100L + level.ordinal)
            assertEquals(Phase.GAME_OVER, s.phase)
            assertEquals(n, s.round)
            assertEquals(9 * n, s.stats.values.sumOf { it.placements })
        }
    }

    @Test fun expertsPlaceMoreAccuratelyThanBeginners() {
        fun accuracy(level: AiLevel): Double {
            var placements = 0
            var correct = 0
            repeat(6) { i ->
                val s = playFullGame(aiPlayers(level, 4), seed = 1000L + i)
                placements += s.stats.values.sumOf { it.placements }
                correct += s.stats.values.sumOf { it.correctPlacements }
            }
            return correct.toDouble() / placements
        }
        val easy = accuracy(AiLevel.EASY)
        val expert = accuracy(AiLevel.EXPERT)
        assertTrue(expert > easy + 0.1, "expert $expert vs easy $easy")
    }

    @Test fun probabilityIsHighForObviousOrders() {
        val q = pool.first { it.id == "sci-planet-size" }
        val p = Player("x", "X", 0, PlayerKind.AI, "professor", AiLevel.EXPERT)
        val correct = q.correctOrder(q.items.indices.toList())
        val pCorrect = brain.probabilityCorrect(p, q, correct.take(3))
        val pWrong = brain.probabilityCorrect(p, q, correct.take(3).reversed())
        assertTrue(pCorrect > pWrong, "$pCorrect vs $pWrong")
    }

    @Test fun personasDifferInDoubting() {
        fun doubts(persona: String): Int {
            var count = 0
            repeat(5) { i ->
                val players = listOf(
                    Player("a", "A", 0, PlayerKind.AI, persona, AiLevel.MEDIUM),
                    Player("b", "B", 1, PlayerKind.AI, persona, AiLevel.MEDIUM),
                    Player("c", "C", 2, PlayerKind.AI, persona, AiLevel.MEDIUM),
                )
                count += playFullGame(players, 500L + i).stats.values.sumOf { it.doubts }
            }
            return count
        }
        assertTrue(doubts("zora") > doubts("professor"))
    }
}
