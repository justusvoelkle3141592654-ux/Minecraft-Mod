package de.schaetzit.core

import de.schaetzit.core.model.*
import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Random sequences of valid and invalid actions. The engine must only ever throw RuleViolation,
 * and every accepted state must satisfy the invariants.
 */
class FuzzTest {
    private val engine = TestFixtures.engine()

    private fun randomAction(s: GameState, rnd: Random): GameAction {
        val who = if (rnd.nextInt(6) == 0) s.players[rnd.nextInt(s.players.size)].id else s.currentPlayer.id
        return when (rnd.nextInt(11)) {
            0 -> GameAction.DrawCard(who)
            1 -> GameAction.FlipHolder(who)
            2 -> GameAction.InsertCard(who)
            3 -> GameAction.CloseWindow(who)
            4 -> GameAction.AdvanceCard(who)
            5, 6 -> GameAction.PlaceBlock(who, rnd.nextInt(11) - 1, rnd.nextInt(11) - 1)
            7 -> GameAction.ConfirmPlacement(who)
            8 -> GameAction.Doubt(who)
            9 -> GameAction.RevealFinal(who)
            else -> GameAction.PullCard(who)
        }
    }

    private fun checkInvariants(s: GameState) {
        assertEquals(s.arrangement.size, s.arrangement.toSet().size, "no block twice on the rail")
        assertTrue(s.arrangement.all { it in 0 until s.revealed.coerceAtLeast(0) }, "only revealed blocks on the rail")
        assertTrue(s.pendingItems.none { it in s.arrangement })
        assertTrue(s.revealed in 0..9)
        if (!s.config.rules.allowNegativeScore) assertTrue(s.scores.values.all { it >= 0 })
        // scores are exactly the sum of score events
        s.players.forEach { p -> assertEquals(s.events.filter { it.playerId == p.id }.sumOf { it.delta }, s.scores[p.id]) }
        assertTrue(s.current in s.players.indices)
        if (s.phase == Phase.ROUND_END || s.phase == Phase.FINAL_RESORT) assertEquals(9, s.arrangement.size)
    }

    @Test fun randomActionsNeverCorruptTheState() {
        val rnd = Random(2024)
        var accepted = 0
        repeat(150) { game ->
            val n = 2 + game % 4
            var s = engine.newGame(GameConfig(TestFixtures.players(n), rules = RuleConfig(allowNegativeScore = game % 2 == 0), seed = game.toLong()), TestFixtures.pool)
            repeat(3000) {
                if (s.phase == Phase.GAME_OVER) return@repeat
                val r = engine.reduce(s, randomAction(s, rnd))
                r.exceptionOrNull()?.let { assertTrue(it is RuleViolation, "unexpected $it") }
                r.getOrNull()?.let { s = it; accepted++; checkInvariants(s) }
            }
        }
        assertTrue(accepted > 10_000, "fuzzing reached deep states ($accepted accepted actions)")
    }
}
