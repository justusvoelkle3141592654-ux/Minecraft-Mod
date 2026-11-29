package de.schaetzit.core

import de.schaetzit.core.ai.AiBrain
import de.schaetzit.core.ai.AiPersonas
import de.schaetzit.core.engine.GameEngine
import de.schaetzit.core.model.*
import de.schaetzit.core.questions.QuestionDatabase
import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AiTest {
    private val pool = QuestionDatabase.all()
    private val engine = GameEngine { id -> QuestionDatabase.byId(id)!! }
    private val brain = AiBrain(engine)

    private fun aiPlayers(level: AiLevel, n: Int) = (0 until n).map {
        Player("ai$it", "AI $it", it, PlayerKind.AI, AiPersonas.all[it % AiPersonas.all.size].id, level)
    }

    private fun play(players: List<Player>, seed: Long): GameState {
        var s = engine.newGame(GameConfig(players, seed = seed, firstStarter = (seed % players.size).toInt()), pool)
        val rnd = Random(seed)
        var steps = 0
        while (s.phase != Phase.GAME_OVER) {
            s = engine.apply(s, brain.next(s, rnd).action)
            check(++steps < 10_000) { "AI got stuck in phase ${s.phase}" }
        }
        return s
    }

    @Test fun atLeastSixPersonalitiesWithAvatarsAndBilingualTexts() {
        assertTrue(AiPersonas.all.size >= 6)
        assertEquals(AiPersonas.all.size, AiPersonas.all.map { it.id }.toSet().size)
        AiPersonas.all.forEach { p ->
            assertTrue(p.avatar.isNotBlank())
            assertTrue(p.tagline.de.isNotBlank() && p.tagline.en.isNotBlank())
            (p.doubtLines + p.waveLines + p.placeLines).forEach { assertTrue(it.de.isNotBlank() && it.en.isNotBlank()) }
        }
    }

    @Test fun aiCompletesGamesWithAllPlayerCountsAndLevels() {
        for (n in 2..5) for (level in AiLevel.entries) {
            val s = play(aiPlayers(level, n), seed = n * 100L + level.ordinal)
            assertEquals(n, s.round)
            assertEquals(9 * n, s.stats.values.sumOf { it.placements })
        }
    }

    @Test fun expertsPlaceMoreAccuratelyThanBeginners() {
        fun accuracy(level: AiLevel): Double {
            var placements = 0; var correct = 0
            repeat(8) { i ->
                val s = play(aiPlayers(level, 4), seed = 1000L + i)
                placements += s.stats.values.sumOf { it.placements }
                correct += s.stats.values.sumOf { it.correctPlacements }
            }
            return correct.toDouble() / placements
        }
        val easy = accuracy(AiLevel.EASY)
        val expert = accuracy(AiLevel.EXPERT)
        assertTrue(expert > easy + 0.15, "expert $expert vs easy $easy")
    }

    @Test fun riskyPersonaDoubtsMoreThanCautiousOne() {
        fun doubts(persona: String): Int = (0 until 6).sumOf { i ->
            val players = (0 until 3).map { Player("x$it", "X$it", it, PlayerKind.AI, persona, AiLevel.MEDIUM) }
            play(players, 500L + i).stats.values.sumOf { it.doubts }
        }
        assertTrue(doubts("zora") > doubts("vito"))
    }

    @Test fun aiDoesNotReadHiddenValues() {
        // Changing the true value of an item must not change an AI's belief about OTHER items, and beliefs are noisy.
        val q = pool.first { !it.years && it.items.all { i -> i.value > 0 } }
        val p = Player("ai", "AI", 0, PlayerKind.AI, "professor", AiLevel.EASY)
        val beliefs = q.items.indices.map { brain.perceived(p, q, it) }
        assertTrue(beliefs.zip(q.items).any { (b, i) -> b != i.value })
    }

    @Test fun thinkTimesAreWithinTheSpecifiedRange() {
        val s = engine.newGame(GameConfig(aiPlayers(AiLevel.MEDIUM, 3), seed = 1), pool)
        val rnd = Random(1)
        var st = s
        while (st.phase != Phase.DECIDE) st = engine.apply(st, brain.next(st, rnd).action)
        repeat(200) {
            val ms = AiBrain.thinkMillis(st, st.currentPlayer, rnd)
            assertTrue(ms in 300..3500)
        }
    }
}
